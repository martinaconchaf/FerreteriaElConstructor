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
-- estado: REGISTRADO, DISPONIBLE, SUSPENDIDO, DESCONTINUADO
CREATE TABLE producto (
                          id             INT            NOT NULL AUTO_INCREMENT,
                          id_tipo        INT            NOT NULL,
                          id_proveedor   INT            NOT NULL,
                          codigo         VARCHAR(20)    NOT NULL,
                          nombre         VARCHAR(100)   NOT NULL,
                          marca          VARCHAR(80)    NOT NULL,
                          precio_compra  DECIMAL(12,2)  NOT NULL,
                          stock          INT            NOT NULL DEFAULT 0,
                          estado         VARCHAR(20)    NOT NULL DEFAULT 'REGISTRADO',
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
                          CONSTRAINT ck_producto_codigo_formato CHECK (codigo REGEXP '^FER-[A-Z]{3}-[0-9]{4}$'),
                          CONSTRAINT ck_producto_precio CHECK (precio_compra > 0),
                          CONSTRAINT ck_producto_stock CHECK (stock BETWEEN 0 AND 10000),
                          CONSTRAINT ck_producto_estado CHECK (estado IN ('REGISTRADO', 'DISPONIBLE', 'SUSPENDIDO', 'DESCONTINUADO')),
                          CONSTRAINT ck_producto_potencia CHECK (potencia IS NULL OR (potencia BETWEEN 100 AND 3000)),
                          CONSTRAINT ck_producto_voltaje CHECK (voltaje IS NULL OR (voltaje IN (110, 220))),
                          CONSTRAINT ck_producto_peso CHECK (peso IS NULL OR (peso BETWEEN 1 AND 50))
);

INSERT INTO tipo_producto (id_tipo, descripcion) VALUES
                                                     (1, 'Herramienta eléctrica'),
                                                     (2, 'Herramienta manual'),
                                                     (3, 'Material de construcción');

INSERT INTO proveedor (num_rut, dv_rut, nombre_razon_social, telefono, correo, direccion)
VALUES
    (76123456, '7', 'Distribuidora Ferretera Sur SpA', 987654321, 'contacto@ferreterasur.cl', 'Av. Concha y Toro 1234, Puente Alto'),
    (77482910, '5', 'Importadora Herramientas Andes Ltda.', 954321876, 'ventas@herramientasandes.cl', 'Av. Vicuña Mackenna 4580, La Florida'),
    (78910234, 'K', 'Materiales y Áridos Cordillera SpA', 961234987, 'contacto@aridoscordillera.cl', 'Camino El Volcán 2190, Puente Alto');

INSERT INTO producto (
    id_tipo, id_proveedor, codigo, nombre, marca, precio_compra, stock, estado,
    potencia, voltaje, fabricacion, mango, unidad, peso
)
VALUES
    (1, 1, 'FER-HEE-0001', 'Taladro Percutor', 'Bosch', 85000.00, 10, 'REGISTRADO', 800, 220, NULL, NULL, NULL, NULL),
    (2, 1, 'FER-HMA-0001', 'Martillo Carpintero', 'Stanley', 12000.00, 25, 'DISPONIBLE', NULL, NULL, 'Acero', 'Madera', NULL, NULL),
    (3, 1, 'FER-MCO-0001', 'Cemento Especial', 'Polpaico', 6500.00, 80, 'SUSPENDIDO', NULL, NULL, NULL, NULL, 'Saco', 25.00);