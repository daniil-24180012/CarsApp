CREATE DATABASE CarDealer;
GO
USE CarDealer;
GO
CREATE TABLE Cars (
    Id    INT IDENTITY(1,1) PRIMARY KEY,
    Brand NVARCHAR(50)  NOT NULL,
    Model NVARCHAR(50)  NOT NULL,
    Year  INT           NOT NULL,
    Price DECIMAL(10,2) NOT NULL
);
GO
INSERT INTO Cars (Brand, Model, Year, Price) VALUES
 (N'BMW', N'320d', 2019, 21500),
 (N'Toyota', N'Corolla', 2021, 18900),
 (N'Volkswagen', N'Golf 7', 2017, 12400);
GO
