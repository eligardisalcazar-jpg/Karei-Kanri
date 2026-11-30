IF DB_ID('karei_kanri') IS NULL CREATE DATABASE karei_kanri;
GO
USE karei_kanri;
GO
IF OBJECT_ID('lavadora') IS NULL
CREATE TABLE lavadora (
  id BIGINT IDENTITY(1,1) PRIMARY KEY,
  codigo VARCHAR(10) NOT NULL UNIQUE,
  modelo VARCHAR(60) NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE'
);
IF OBJECT_ID('reserva') IS NULL
CREATE TABLE reserva (
  id BIGINT IDENTITY(1,1) PRIMARY KEY,
  lavadora_id BIGINT NOT NULL REFERENCES lavadora(id),
  nombre_cliente VARCHAR(100) NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE NOT NULL,
  creada_en DATETIME2 NOT NULL
);
GO
