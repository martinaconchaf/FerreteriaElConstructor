DROP DATABASE IF EXISTS ferreteria;
CREATE DATABASE ferreteria CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE ferreteria;

CREATE TABLE tipo_producto (
                               id_tipo      INT          NOT NULL,
                               descripcion  VARCHAR(40)  NOT NULL,
                               CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
);

CREATE TABLE proveedor (
                           id                   INT           NOT NULL AUTO_INCREMENT,
                           num_rut              INT           NOT NULL,
                           dv_rut               CHAR(1)       NOT NULL,
                           nombre_razon_social  VARCHAR(120)  NOT NULL,
                           telefono             INT           NOT NULL,
                           correo               VARCHAR(100)  NOT NULL,
                           direccion            VARCHAR(150)  NOT NULL,
                           CONSTRAINT pk_proveedor PRIMARY KEY (id),
                           CONSTRAINT uq_proveedor_rut UNIQUE (num_rut, dv_rut),
                           CONSTRAINT ck_proveedor_num_rut CHECK (num_rut BETWEEN 1000000 AND 99999999),
                           CONSTRAINT ck_proveedor_telefono CHECK (telefono BETWEEN 100000000 AND 999999999)
);

-- id_tipo: 1 = HerElectrica, 2 = HerManual, 3 = MtConstru
CREATE TABLE producto (
                          id             INT            NOT NULL AUTO_INCREMENT,
                          id_tipo        INT            NOT NULL,
                          id_proveedor   INT            NOT NULL,
                          codigo         VARCHAR(50)    NOT NULL,
                          nombre         VARCHAR(100)   NOT NULL,
                          marca          VARCHAR(80)    NOT NULL,
                          precio_compra  DECIMAL(12,2)  NOT NULL,
                          stock          INT            NOT NULL DEFAULT 0,
                          estado         BOOLEAN        NOT NULL DEFAULT TRUE,
                          potencia       INT            NULL,
                          voltaje        INT            NULL,
                          fabricacion    VARCHAR(80)    NULL,
                          mango          VARCHAR(80)    NULL,
                          unidad         VARCHAR(40)    NULL,
                          peso           DECIMAL(8,2)   NULL,
                          CONSTRAINT pk_producto PRIMARY KEY (id),
                          CONSTRAINT uq_producto_codigo UNIQUE (codigo),
                          CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_producto (id_tipo),
                          CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor (id),
                          CONSTRAINT ck_producto_precio CHECK (precio_compra > 0),
                          CONSTRAINT ck_producto_stock CHECK (stock BETWEEN 0 AND 10000),
                          CONSTRAINT ck_producto_potencia CHECK (potencia IS NULL OR (potencia >= 100 AND potencia <= 300)),
                          CONSTRAINT ck_producto_voltaje CHECK (voltaje IS NULL OR (voltaje >= 110 AND voltaje <= 220)),
                          CONSTRAINT ck_producto_peso CHECK (peso IS NULL OR (peso >= 0 AND peso <= 50))
);

INSERT INTO tipo_producto (id_tipo, descripcion) VALUES
                                                     (1, 'Herramienta eléctrica'),
                                                     (2, 'Herramienta manual'),
                                                     (3, 'Material de construcción');

INSERT INTO proveedor (rut, nombre_razon_social, telefono, correo_electronico, direccion)
VALUES ('76.123.456-7', 'Distribuidora Ferretera Sur SpA', '+56 9 8765 4321', 'contacto@ferreterasur.cl', 'Av. Concha y Toro 1234, Puente Alto');

INSERT INTO producto (
    id_tipo, id_proveedor, codigo, nombre, marca, precio_compra, stock, estado,
    potencia, voltaje, fabricacion, mango, unidad, peso
)
VALUES
    (1, 1, 'HE-001', 'Taladro Percutor', 'Bosch', 85000.00, 10, TRUE, 250, 220, NULL, NULL, NULL, NULL),
    (2, 1, 'HM-001', 'Martillo Carpintero', 'Stanley', 12000.00, 25, TRUE, NULL, NULL, 'Acero forjado', 'Fibra de vidrio', NULL, NULL),
    (3, 1, 'MC-001', 'Cemento Especial', 'Polpaico', 6500.00, 80, TRUE, NULL, NULL, NULL, NULL, 'Saco', 25.00);