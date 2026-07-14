# Warehouse Management System

A console application for tracking goods through warehouses and shops: products,
suppliers, deliveries, sales, payments and stock reports, backed by MySQL.

Coursework for *Modern Java Technologies*, Technical University of Sofia —
Plovdiv Branch (March 2025).

> **Team project** — built with Hristiana Petkova.
>
> We worked jointly across the whole system rather than splitting it by module:
> the schema, the reporting queries, the payment logic and the transaction rework
> were all designed and written in pairs. I'm equally familiar with every part of
> it and happy to walk through any of them.

**Stack:** Java · MySQL 8 · JDBC · Maven

---

## Domain

Goods arrive from a **distributor** into a **warehouse** (a *delivery*), get moved
from a warehouse into a **shop** (a *charging*), and are then **sold** to a
**client**. Money flows against deliveries and sales as **payments**, either in
one lump sum or in instalments.

```
Distributor → Delivery → Warehouse → Charging → Shop
                                                  ↓
                                       Sale → Client
                                        ↓
                                     Payment
```

Thirteen tables. Stock in any location is never stored — it's *derived*: what came
in, minus what went out. That's what makes the reporting queries the most
interesting part of the schema.

## Schema decisions worth defending

**A sale comes from a shop or a warehouse, never both, never neither.** Rather
than trusting the application layer, the database enforces it:

```sql
CONSTRAINT CHK_Sale_ShopXorWarehouse CHECK (
  (IDWarehouse IS NULL     AND IDShop IS NOT NULL) OR
  (IDWarehouse IS NOT NULL AND IDShop IS NULL)
)
```

**One-off payments carry no amount; instalments must.** Same idea — the invariant
lives where it can't be bypassed:

```sql
CONSTRAINT CHK_Payment_ValueByType CHECK (
  (Type = 'o' AND Value IS NULL) OR
  (Type = 'm' AND Value IS NOT NULL)
)
```

Both are the sort of rule that's tempting to leave to an `if` in the service
layer. Putting it in the schema means it holds no matter what writes to the
database — including a future web front-end, or someone at a `mysql` prompt.

## Architecture

Three layers:

- **Console UI** — menu-driven and role-aware; `AdminActions`, `UserActions`
- **Business logic** — one manager per entity: `SaleManagment`,
  `DeliveryManagment`, `ChargingManagment`, `PaymentRegistration`, …
- **Data** — `DatabaseConnection` plus JDBC `PreparedStatement` throughout, so
  every value is bound rather than concatenated into SQL

Access is role-based. `AccessControl.hasPermission(user, operation, table)` gates
writes: `ADMIN` does anything; `USER` can register sales, deliveries, payments and
clients and read everything, but cannot delete or run reports.

## Transactions

Registering a sale is not one write — it inserts into `Sale`, then loops over the
basket inserting into `Sale_Product`. A failure halfway through would otherwise
leave a sale with no products attached, and stock reports that quietly
under-count.

Every multi-step write therefore runs as a unit of work:

```java
connection.setAutoCommit(false);
try {
    // insert the sale, then each of its products
    connection.commit();
} catch (SQLException e) {
    connection.rollback();
}
```

The first version of this project committed each statement on its own, which is
how the orphaned-record problem showed up. Nine of the manager classes were
reworked to hold a transaction across the whole operation.

## Reporting

Stock is computed, not stored. Per warehouse it's deliveries in, minus sales out,
minus transfers to shops:

```sql
SUM(Product_Delivery.Quantity)
  - COALESCE(SUM(Sale_Product.Quantity), 0)
  - COALESCE(SUM(Charging_Product.Quantity), 0)
```

The `COALESCE` is load-bearing. A product that has been delivered but never sold
has no matching rows on the outer joins, so `SUM` returns `NULL`, and `x - NULL`
is `NULL` in SQL — the product would vanish from the report entirely rather than
showing its full stock. Outstanding balances work the same way: goods value minus
payments received.

## Running it

```bash
mysql -u root -p < sql/schema.sql

cp .env.example .env       # then fill in your database credentials
mvn clean install
mvn exec:java -Dexec.mainClass="org.example.Main"
```

Requires JDK 17+, MySQL 8+, Maven 3.6+.

## What I'd change

- **Passwords are stored and compared in plain text.** `loginUser` runs
  `WHERE username = ? AND password = ?` against the raw string. It should be
  BCrypt: hash on registration, verify on login, never store the original. The
  `password` column is already `VARCHAR(255)`, so this is a code change only.
- **Credentials were hardcoded** in `DatabaseConnection`. They belong in the
  environment — the connection string, user and password should never enter the
  repository.
- **`Scanner` is constructed per method**, and four of them call `scanner.close()`,
  which closes `System.in` for the whole JVM. After the first such call, every
  subsequent read fails. One injected `Scanner`, closed once in `Main`, removes
  the whole class of bug.
- **`pom.xml` targets Java 8** while the design assumes 17, and it pulls the
  retired `mysql:mysql-connector-java` coordinate instead of
  `com.mysql:mysql-connector-j`.
- **No DAO layer.** The managers open connections themselves, so the SQL and the
  console prompts live in the same method. Splitting them would make the business
  logic testable — which it currently isn't, since there are no tests at all.
- **No connection pool.** Every operation opens and tears down a fresh connection.

## Documentation

The full write-up — ER model, relational mapping, class-by-class listing and a
user manual — is in [`docs/`](docs/) (Bulgarian).