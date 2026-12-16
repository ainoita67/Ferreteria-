/*
 Base de datos de la ferretería.
 Se puede ejecutar en phpMyAdmin (pestaña SQL) y también lo usa la aplicación para crear la base de datos.

 ATENCIÓN: borra la base de datos entera y la crea de nuevo.

 Las líneas que solo tienen dos guiones separan las sentencias: la aplicación parte el fichero
 por ahí y las ejecuta una a una. Por eso los comentarios van entre barra-asterisco y no con
 dos guiones, y en ningún otro sitio del fichero puede haber dos guiones seguidos.
*/
DROP DATABASE IF EXISTS ferreteria;
--
CREATE DATABASE ferreteria
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
--
USE ferreteria;
--
/*
 categoria: familias de productos (herramienta eléctrica, tornillería,
 pintura, adhesivos, fontanería...)
*/
CREATE TABLE categoria (
    id          INT          NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(255),
    PRIMARY KEY (id),
    UNIQUE KEY uq_categoria_nombre (nombre)
);
--
/*
 proveedor
*/
CREATE TABLE proveedor (
    id               INT          NOT NULL AUTO_INCREMENT,
    cif              VARCHAR(9)   NOT NULL,
    nombre           VARCHAR(100) NOT NULL,
    email            VARCHAR(100),
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uq_proveedor_cif (cif)
);
--
/*
 producto: cualquier cosa que se vende (herramientas, tornillos, pintura...).
 Se clasifica solo por categoría; los atributos son genéricos para que sirvan a todos:
   taladro      -> marca, potencia en descripcion, unidad_medida 'unidad'
   tornillos    -> material 'acero inoxidable', medidas '4x40 mm', contenido 100, unidad_medida 'caja'
   pintura      -> color 'blanco', medidas '750 ml', unidad_medida 'unidad'
   cable        -> unidad_medida 'metro' (se vende por metros enteros, stock en metros)
 Las cantidades son enteras; solo los precios y el peso llevan decimales.
*/
CREATE TABLE producto (
    id                INT           NOT NULL AUTO_INCREMENT,
    nombre            VARCHAR(100)  NOT NULL,
    descripcion       VARCHAR(255),
    id_categoria      INT           NOT NULL,
    id_proveedor      INT           NOT NULL,
    marca             VARCHAR(50),
    /* atributos genéricos */
    unidad_medida     ENUM('unidad', 'caja', 'paquete', 'metro') NOT NULL DEFAULT 'unidad',
    contenido         INT,                                   /* piezas que trae cada caja o paquete: 100 tornillos */
    material          VARCHAR(50),
    color             VARCHAR(30),
    medidas           VARCHAR(50),                           /* '4x40 mm', '750 ml', 'M8'... */
    peso_kg           DECIMAL(6, 2),
    /* precio, oferta y stock */
    precio_compra     DECIMAL(10, 2) NOT NULL,               /* lo que nos cuesta al proveedor */
    precio_venta      DECIMAL(10, 2) NOT NULL,               /* precio al público */
    porcentaje_oferta INT            NOT NULL DEFAULT 0,      /* 0 = sin oferta */
    stock             INT            NOT NULL DEFAULT 0,
    stock_minimo      INT            NOT NULL DEFAULT 0,      /* por debajo de esto hay que pedir al proveedor */
    observaciones     VARCHAR(255),
    activo            BOOLEAN       NOT NULL DEFAULT TRUE,    /* en vez de borrar, se da de baja */
    PRIMARY KEY (id),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedor (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_producto_precios CHECK (precio_compra >= 0 AND precio_venta >= 0),
    CONSTRAINT chk_producto_oferta  CHECK (porcentaje_oferta >= 0 AND porcentaje_oferta <= 100),
    CONSTRAINT chk_producto_stock   CHECK (stock >= 0 AND stock_minimo >= 0),
    CONSTRAINT chk_producto_contenido CHECK (contenido > 0)
);
--
/*
 cliente
*/
CREATE TABLE cliente (
    id               INT          NOT NULL AUTO_INCREMENT,
    nif              VARCHAR(9),                              /* solo hace falta si pide factura */
    nombre           VARCHAR(50)  NOT NULL,
    apellidos        VARCHAR(100),
    telefono         VARCHAR(15)  NOT NULL,
    email            VARCHAR(100),
    direccion        VARCHAR(150),
    socio            BOOLEAN      NOT NULL DEFAULT FALSE,     /* los socios tienen descuento */
    fecha_alta       DATE         NOT NULL DEFAULT (CURRENT_DATE),
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,      /* en vez de borrarlo, se da de baja */
    PRIMARY KEY (id),
    UNIQUE KEY uq_cliente_nif (nif)
);
--
/*
 compra: cabecera de cada venta del mostrador.
 El cliente es opcional: en una ferretería mucha gente paga sin dar sus datos.
*/
CREATE TABLE compra (
    id            INT           NOT NULL AUTO_INCREMENT,
    id_cliente    INT,
    fecha         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metodo_pago   ENUM('efectivo', 'tarjeta', 'transferencia', 'bizum') NOT NULL DEFAULT 'efectivo',
    total         DECIMAL(10, 2) NOT NULL DEFAULT 0,          /* lo guarda la aplicación */
    observaciones VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_compra_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_compra_total CHECK (total >= 0)
);
--
/*
 detalle_compra: cada línea de una compra.
 Precio y oferta se copian del producto en el momento de la venta,
 así las compras antiguas no cambian si luego cambia el producto.
*/
CREATE TABLE detalle_compra (
    id                INT            NOT NULL AUTO_INCREMENT,
    id_compra         INT            NOT NULL,
    id_producto       INT            NOT NULL,
    cantidad          INT            NOT NULL,
    precio_unitario   DECIMAL(10, 2) NOT NULL,
    porcentaje_oferta INT            NOT NULL DEFAULT 0,
    /* importe de la línea, ya con la oferta aplicada */
    subtotal          DECIMAL(10, 2) AS (ROUND(cantidad * precio_unitario * (1 - porcentaje_oferta / 100), 2)) STORED,
    PRIMARY KEY (id),
    UNIQUE KEY uq_detalle_compra_producto (id_compra, id_producto),
    CONSTRAINT fk_detalle_compra FOREIGN KEY (id_compra)
        REFERENCES compra (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio   CHECK (precio_unitario >= 0),
    CONSTRAINT chk_detalle_oferta   CHECK (porcentaje_oferta >= 0 AND porcentaje_oferta <= 100)
);
