CREATE DATABASE IF NOT EXISTS sistema_ventas
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sistema_ventas;

CREATE TABLE IF NOT EXISTS clientes (
                                        id INT AUTO_INCREMENT PRIMARY KEY,
                                        nombre VARCHAR(100) NOT NULL,
    documento VARCHAR(20) NOT NULL UNIQUE,
    correo VARCHAR(120),
    telefono VARCHAR(20)
    );

CREATE TABLE IF NOT EXISTS productos (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         nombre VARCHAR(120) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    descripcion VARCHAR(255),
    CHECK (precio >= 0),
    CHECK (stock >= 0)
    );

CREATE TABLE IF NOT EXISTS ventas (
                                      id INT AUTO_INCREMENT PRIMARY KEY,
                                      cliente_id INT NOT NULL,
                                      fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      subtotal DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_venta_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
    );

CREATE TABLE IF NOT EXISTS detalle_venta (
                                             id INT AUTO_INCREMENT PRIMARY KEY,
                                             venta_id INT NOT NULL,
                                             producto_id INT NOT NULL,
                                             cantidad INT NOT NULL,
                                             precio_unitario DECIMAL(10,2) NOT NULL,
    importe DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_detalle_venta FOREIGN KEY (venta_id) REFERENCES ventas(id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
    );

-- Datos de demostración opcionales
INSERT INTO clientes(nombre, documento, correo, telefono)
VALUES ('Cliente de prueba', '00000001', 'prueba@correo.com', '999999999')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO productos(nombre, tipo, precio, stock, descripcion)
SELECT 'Cuaderno A4', 'FISICO', 12.50, 30, 'Cuaderno de 100 hojas'
    WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Cuaderno A4');

INSERT INTO productos(nombre, tipo, precio, stock, descripcion)
SELECT 'Membresía digital', 'DIGITAL', 8.00, 100, 'Producto digital descargable'
    WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Plantilla digital');
