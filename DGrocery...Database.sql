Create database DGrocery
use DGrocery;




create table Admin(
adminId int identity(1,1),
adminUserName nvarchar(20) not null,
adminPassword nvarchar(50) not null,

);

CREATE TABLE Customer (
    customerID INT IDENTITY(1,1) PRIMARY KEY,
    customerUserName VARCHAR(50) UNIQUE NOT NULL,
    CustomerPassword NVARCHAR(50) NOT NULL,
    phoneNumber VARCHAR(15),
    homeAddress TEXT,
    initialBalance DECIMAL(10, 2),
    registrationDate DATETIME
);



-- Agent Table

CREATE TABLE Agent (
    agentID INT IDENTITY(1,1) PRIMARY KEY,
    agentName NVARCHAR(100) NOT NULL,         -- Full name
    address NVARCHAR(255),                    -- Address
    phoneNumber NVARCHAR(20),                 -- Phone number
    contactInfo TEXT,                         -- Optional extra info
    agentUserName NVARCHAR(50) UNIQUE NOT NULL,
    agentPassword NVARCHAR(50) NOT NULL,
    Balance DECIMAL(10, 2) DEFAULT 0,
    status NVARCHAR(20)   Default 'Available' ,CHECK(status IN ('Available','Unavailable')),
);


CREATE TABLE Invoice (
    invoiceID INT PRIMARY KEY IDENTITY,
    customerID INT NOT NULL,
    orderID INT NOT NULL,
    itemTotal FLOAT CHECK (itemTotal >= 0),
    deliveryFee FLOAT CHECK (deliveryFee >= 0),
    totalAmount FLOAT CHECK (totalAmount >= 0),
    invoiceDate DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (customerID) REFERENCES Customer(customerID),
    FOREIGN KEY (orderID) REFERENCES Orders(orderID)
);

CREATE TABLE Manager (
    managerID INT IDENTITY(1,1) PRIMARY KEY,
    managerUserName VARCHAR(50) UNIQUE NOT NULL,
    managerName VARCHAR(100) NOT NULL,
    password VARCHAR(50) NOT NULL,
    phoneNumber VARCHAR(15)
);


CREATE TABLE Supermarket (
    supermarketID INT IDENTITY(1,1) PRIMARY KEY,
    managerID INT NOT NULL,
    supermarketName NVARCHAR(100) NOT NULL,
    location TEXT,
    Balance DECIMAL(10, 2),
    status BIT DEFAULT 0, -- 0 for not approved, 1 for approved
    FOREIGN KEY (managerID) REFERENCES manager(managerID)
);

CREATE TABLE Orders (
    orderID INT PRIMARY KEY IDENTITY,
    customerID INT NOT NULL,
    orderDate DATETIME DEFAULT GETDATE(),
    orderStatus VARCHAR(50) DEFAULT 'Pending',
    deliveryAddress NVARCHAR(255),
    FOREIGN KEY (customerID) REFERENCES Customer(customerID)
);


ALTER TABLE Orders
ADD agentID INT NULL;

-- Add totalAmount column
ALTER TABLE Orders
ADD totalAmount DECIMAL(10, 2) DEFAULT 0;


CREATE TABLE Item (
    itemID INT PRIMARY KEY IDENTITY,
    supermarketID INT,
    itemName NVARCHAR(100),
    quantity INT,
    price DECIMAL(10,2),
    FOREIGN KEY (supermarketID) REFERENCES Supermarket(supermarketID)
);

CREATE TABLE OrderItem (
    orderItemID INT IDENTITY(1,1) PRIMARY KEY,
    orderID INT,
    itemID INT,
    quantity INT,
    FOREIGN KEY (orderID) REFERENCES Orders(orderID),
    FOREIGN KEY (itemID) REFERENCES Item(itemID)
);


SELECT 
    o.orderID, 
    c.customerUserName, 
    s.supermarketName, 
    s.location, 
    o.deliveryAddress, 
    o.orderStatus 
FROM Orders o 
JOIN Customer c ON o.customerID = c.customerID
JOIN OrderItem oi ON o.orderID = oi.orderID
JOIN Item i ON oi.itemID = i.itemID
JOIN Supermarket s ON i.supermarketID = s.supermarketID
WHERE o.agentID = 3 AND o.orderStatus != 'Delivered';

     



select *from Agent
INSERT INTO Agent (agentName, address, phoneNumber,  agentUserName, agentPassword)
VALUES 
('Agent One', 'Addis Ababa', '0911111111',  'agent1', 'agent1'),
('Agent Two', 'Addis Ababa', '0922222222', 'agent2', 'agent2'),
('Agent Three', 'Addis Ababa', '0933333333',  'agent3', 'agent3'),
('Agent Four', 'Addis Ababa', '0944444444',  'agent4', 'agent4'),
('Agent Five', 'Addis Ababa', '0955555555',  'agent5', 'agent5');

select *from Agent
drop table Agent
delete from Orders where totalamount=0

update Agent set status='Available' where agentid=1


select * From Customer;


INSERT INTO Admin (adminUserName, adminPassword)
VALUES ('admin', '0000');




select *from Orders;
select * from SuperMarket
           



select *from invoice
select *from Orders 
select *from Supermarket
select *from Item
select * from Orderitem

delete from OrderItem
delete from orders
delete from Invoice