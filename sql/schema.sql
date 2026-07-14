-- Warehouse Management System — database schema
-- MySQL 8.0+
--
-- Извадено от документацията на проекта. Две поправки спрямо оригиналния листинг:
--   1. Имената на foreign key constraint-ите са направени уникални. В оригинала
--      FK_Warehouse се използваше и в Delivery, и в Sale, а MySQL изисква имената
--      на constraint-ите да са уникални за цялата база — иначе CREATE TABLE Sale
--      се проваля с "Duplicate foreign key constraint name".
--   2. DECIMAL(10,2) вместо DOUBLE за пари — DOUBLE носи грешки при закръгляне,
--      а сумите по плащанията се сравняват за точно съвпадение.

CREATE DATABASE IF NOT EXISTS WarehouseManagment
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE WarehouseManagment;

-- ---------------------------------------------------------------- каталог

CREATE TABLE Category (
    ID   INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(50) NOT NULL
);

CREATE TABLE Product (
    ID              INT AUTO_INCREMENT PRIMARY KEY,
    Model           VARCHAR(50)    NOT NULL,
    Characteristics VARCHAR(100)   NOT NULL,
    DeliveryPrice   DECIMAL(10,2)  NOT NULL,
    SalePrice       DECIMAL(10,2)  NOT NULL,
    IDCategory      INT            NOT NULL,
    CONSTRAINT FK_Product_Category
        FOREIGN KEY (IDCategory) REFERENCES Category(ID)
);

-- ------------------------------------------------------------- контрагенти

CREATE TABLE Distributor (
    ID           INT AUTO_INCREMENT PRIMARY KEY,
    Name         VARCHAR(100) NOT NULL,
    Bullstat     VARCHAR(15)  NOT NULL,
    Headquarters VARCHAR(100) NOT NULL
);

CREATE TABLE Client (
    ID   INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(50) NOT NULL
);

-- --------------------------------------------------------------- локации

CREATE TABLE Warehouse (
    ID      INT AUTO_INCREMENT PRIMARY KEY,
    Name    VARCHAR(50)  NOT NULL,
    Address VARCHAR(100) NOT NULL
);

CREATE TABLE Shop (
    ID      INT AUTO_INCREMENT PRIMARY KEY,
    Name    VARCHAR(50)  NOT NULL,
    Address VARCHAR(100) NOT NULL
);

-- ------------------------------------------------------- движение на стоки

CREATE TABLE Delivery (
    ID            INT AUTO_INCREMENT PRIMARY KEY,
    Date          DATE,
    IDDistributor INT NOT NULL,
    IDWarehouse   INT NOT NULL,
    CONSTRAINT FK_Delivery_Distributor
        FOREIGN KEY (IDDistributor) REFERENCES Distributor(ID),
    CONSTRAINT FK_Delivery_Warehouse
        FOREIGN KEY (IDWarehouse) REFERENCES Warehouse(ID)
);

-- Зареждане на магазин от склад.
CREATE TABLE Charging (
    ID          INT AUTO_INCREMENT PRIMARY KEY,
    Date        DATE,
    IDShop      INT NOT NULL,
    IDWarehouse INT NOT NULL,
    CONSTRAINT FK_Charging_Shop
        FOREIGN KEY (IDShop) REFERENCES Shop(ID),
    CONSTRAINT FK_Charging_Warehouse
        FOREIGN KEY (IDWarehouse) REFERENCES Warehouse(ID)
);

-- Продажбата е ИЛИ от магазин, ИЛИ от склад — никога и двете, никога нито едно.
-- Правилото живее в схемата, а не в приложния слой, за да важи независимо
-- от това какво пише в базата.
CREATE TABLE Sale (
    ID          INT AUTO_INCREMENT PRIMARY KEY,
    IDShop      INT,
    IDWarehouse INT,
    Date        DATE,
    IDClient    INT NOT NULL,
    CONSTRAINT FK_Sale_Client
        FOREIGN KEY (IDClient) REFERENCES Client(ID),
    CONSTRAINT FK_Sale_Shop
        FOREIGN KEY (IDShop) REFERENCES Shop(ID),
    CONSTRAINT FK_Sale_Warehouse
        FOREIGN KEY (IDWarehouse) REFERENCES Warehouse(ID),
    CONSTRAINT CHK_Sale_ShopXorWarehouse CHECK (
        (IDWarehouse IS NULL     AND IDShop IS NOT NULL) OR
        (IDWarehouse IS NOT NULL AND IDShop IS NULL)
    )
);

-- --------------------------------------------------------------- плащания

-- Type 'o' = еднократно (сумата се подразбира: цялата остатъчна стойност).
-- Type 'm' = разсрочено  (сумата на вноската е задължителна).
CREATE TABLE Payment (
    ID         INT AUTO_INCREMENT PRIMARY KEY,
    Type       ENUM('o','m') NOT NULL,
    Date       DATE,
    Value      DECIMAL(10,2),
    IDSale     INT,
    IDDelivery INT,
    CONSTRAINT FK_Payment_Sale
        FOREIGN KEY (IDSale) REFERENCES Sale(ID),
    CONSTRAINT FK_Payment_Delivery
        FOREIGN KEY (IDDelivery) REFERENCES Delivery(ID),
    CONSTRAINT CHK_Payment_ValueByType CHECK (
        (Type = 'o' AND Value IS NULL) OR
        (Type = 'm' AND Value IS NOT NULL)
    )
);

-- ------------------------------------------------- връзки продукт ↔ движение

CREATE TABLE Sale_Product (
    IDSale    INT NOT NULL,
    IDProduct INT NOT NULL,
    Quantity  INT NOT NULL,
    CONSTRAINT FK_SaleProduct_Sale
        FOREIGN KEY (IDSale) REFERENCES Sale(ID),
    CONSTRAINT FK_SaleProduct_Product
        FOREIGN KEY (IDProduct) REFERENCES Product(ID)
);

CREATE TABLE Product_Delivery (
    IDProduct  INT NOT NULL,
    Quantity   INT NOT NULL,
    IDDelivery INT NOT NULL,
    CONSTRAINT FK_ProductDelivery_Product
        FOREIGN KEY (IDProduct) REFERENCES Product(ID),
    CONSTRAINT FK_ProductDelivery_Delivery
        FOREIGN KEY (IDDelivery) REFERENCES Delivery(ID)
);

CREATE TABLE Charging_Product (
    IDCharging INT NOT NULL,
    IDProduct  INT NOT NULL,
    Quantity   INT NOT NULL,
    CONSTRAINT FK_ChargingProduct_Charging
        FOREIGN KEY (IDCharging) REFERENCES Charging(ID),
    CONSTRAINT FK_ChargingProduct_Product
        FOREIGN KEY (IDProduct) REFERENCES Product(ID)
);

-- ------------------------------------------------------------ потребители

-- ВНИМАНИЕ: приложението в момента записва и сравнява паролите в чист текст.
-- Колоната е с дължина 255, за да поеме BCrypt хеш ($2a$… е 60 символа) —
-- миграцията не изисква промяна на схемата, само на кода.
CREATE TABLE Users (
    ID       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)          NOT NULL UNIQUE,
    password VARCHAR(255)         NOT NULL,
    role     ENUM('ADMIN','USER') NOT NULL
);