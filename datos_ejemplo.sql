/*
 Datos de ejemplo para probar la aplicación. Se cargan desde el menú Archivo > Crear datos de ejemplo,
 o en phpMyAdmin después de ejecutar ferreteria.sql.
 Igual que en ferreteria.sql, las líneas con dos guiones separan las sentencias.
*/

USE ferreteria;
--

/* categorías */

INSERT INTO categoria (nombre, descripcion) VALUES
('Herramienta eléctrica', 'Taladros, amoladoras, sierras y demás herramientas con motor'),
('Herramienta manual',    'Martillos, destornilladores, llaves, alicates...'),
('Herramienta neumática', 'Herramientas que funcionan con compresor de aire'),
('Tornillería',           'Tornillos, tuercas, arandelas y tacos'),
('Pintura',               'Pinturas, barnices, esmaltes e imprimaciones'),
('Adhesivos',             'Pegamentos, siliconas y cintas adhesivas'),
('Fontanería',            'Tuberías, grifos, juntas y accesorios'),
('Electricidad',          'Cable, enchufes, interruptores y bombillas'),
('Jardín',                'Mangueras, tijeras de podar y riego'),
('Seguridad',             'Guantes, gafas, mascarillas y candados');
--

/* proveedores (hacen falta porque cada producto tiene uno) */

INSERT INTO proveedor (cif, nombre, email, activo) VALUES
('B50123456', 'Suministros Ebro SL',        'pedidos@suministrosebro.es', TRUE),
('A28987654', 'Herramientas Profesionales SA', 'ventas@herrapro.es',      TRUE),
('B46111222', 'Pinturas Levante SL',        'comercial@pinturaslevante.es', TRUE),
('B08333444', 'Electro Material Barcelona SL', 'info@electromaterial.es', TRUE),
('B31555666', 'Ferretería Mayorista Navarra SL', NULL,                   FALSE);
--

/* productos */
/* id_categoria e id_proveedor son los id de los INSERT de arriba (empiezan en 1) */

INSERT INTO producto (nombre, descripcion, id_categoria, id_proveedor, marca,
                      unidad_medida, contenido, material, color, medidas, peso_kg,
                      precio_compra, precio_venta, porcentaje_oferta, stock, stock_minimo,
                      observaciones, activo) VALUES
/* herramientas eléctricas */
('Taladro percutor',         '750 W, 230 V, con maletín y juego de brocas', 1, 2, 'Bosch',
 'unidad', NULL, NULL, 'Verde', NULL, 2.10,
 65.00, 109.90, 0, 5, 2, 'Muy vendido', TRUE),
('Amoladora angular',        '900 W, disco de 125 mm', 1, 2, 'Black and Decker',
 'unidad', NULL, NULL, 'Naranja', '125 mm', 2.40,
 28.00, 45.50, 10, 3, 1, NULL, TRUE),
('Atornillador inalámbrico', '18 V, 2 baterías incluidas', 1, 2, 'Makita',
 'unidad', NULL, NULL, 'Azul', NULL, 1.30,
 55.00, 89.00, 15, 4, 2, NULL, TRUE),
/* herramientas manuales */
('Martillo de carpintero',   'Mango antideslizante', 2, 1, 'Stanley',
 'unidad', NULL, 'Acero', NULL, NULL, 0.60,
 6.50, 12.50, 0, 20, 5, NULL, TRUE),
('Juego de destornilladores', '6 piezas, planos y de estrella', 2, 1, 'Bellota',
 'caja', 6, 'Cromo vanadio', 'Rojo', NULL, 0.45,
 8.00, 15.95, 0, 12, 3, NULL, TRUE),
('Serrucho',                 'Dentado universal para madera', 2, 1, 'Bahco',
 'unidad', NULL, 'Acero templado', NULL, '550 mm', 0.80,
 9.00, 18.00, 0, 6, 2, 'Pedir más antes de verano', TRUE),
/* herramienta neumática */
('Pistola de impacto neumática', 'Necesita compresor de al menos 50 litros', 3, 2, 'Makita',
 'unidad', NULL, NULL, NULL, '1/2"', 2.00,
 52.00, 89.90, 0, 4, 1, NULL, TRUE),
/* tornillería */
('Tornillo para madera',     'Cabeza avellanada, rosca total', 4, 1, 'Fischer',
 'caja', 100, 'Acero inoxidable', NULL, '4x40 mm', 0.35,
 2.10, 4.50, 0, 30, 10, NULL, TRUE),
('Taco de nylon',            'Para pared de ladrillo y hormigón', 4, 1, 'Fischer',
 'paquete', 50, 'Nylon', 'Gris', '8 mm', 0.10,
 1.20, 2.95, 20, 25, 10, NULL, TRUE),
('Tuerca hexagonal',         'Métrica 8, zincada', 4, 5, NULL,
 'paquete', 50, 'Acero zincado', NULL, 'M8', 0.25,
 4.00, 7.80, 0, 4, 1, NULL, TRUE),
/* pintura */
('Pintura plástica interior', 'Acabado mate, alta cubrición', 5, 3, 'Titanlux',
 'unidad', NULL, NULL, 'Blanco', '4 l', 5.60,
 14.00, 24.90, 10, 15, 5, NULL, TRUE),
('Esmalte sintético',        'Brillante, para metal y madera', 5, 3, 'Bruguer',
 'unidad', NULL, NULL, 'Rojo', '750 ml', 1.00,
 6.50, 11.95, 0, 8, 3, NULL, TRUE),
('Barniz para exterior',     'Protege la madera del sol y la lluvia', 5, 3, 'Xylazel',
 'unidad', NULL, NULL, 'Incoloro', '750 ml', 0.90,
 7.20, 13.50, 0, 0, 2, 'Agotado, pedido hecho', TRUE),
/* adhesivos */
('Silicona neutra',          'Para baños y cocinas, antimoho', 6, 1, 'Ceys',
 'unidad', NULL, NULL, 'Transparente', '280 ml', 0.32,
 3.10, 5.95, 0, 18, 6, NULL, TRUE),
('Pegamento instantáneo',    'Gel, no gotea', 6, 1, 'Loctite',
 'unidad', NULL, NULL, NULL, '3 g', 0.02,
 1.80, 3.75, 0, 40, 10, NULL, TRUE),
('Cinta americana',          'Muy resistente, uso exterior', 6, 1, 'Tesa',
 'unidad', NULL, NULL, 'Gris', '50 mm x 25 m', 0.25,
 3.40, 6.50, 0, 10, 4, NULL, TRUE),
/* fontanería */
('Grifo de lavabo monomando', 'Cartucho cerámico', 7, 5, 'Roca',
 'unidad', NULL, 'Latón cromado', 'Cromo', NULL, 1.20,
 24.00, 42.00, 5, 3, 1, NULL, TRUE),
/* electricidad */
('Cable eléctrico',          'Unipolar flexible', 8, 4, 'General Cable',
 'metro', NULL, 'Cobre', 'Azul', '2,5 mm²', NULL,
 0.35, 0.85, 0, 150, 50, 'Se corta a medida', TRUE),
('Bombilla LED',             '10 W equivalente a 60 W, luz cálida', 8, 4, 'Philips',
 'unidad', NULL, NULL, NULL, 'E27', 0.05,
 1.90, 3.99, 25, 60, 20, NULL, TRUE),
/* jardín */
('Manguera de riego',        'Antitorsión, con accesorios', 9, 1, 'Gardena',
 'unidad', NULL, 'PVC', 'Verde', '15 m', 2.30,
 18.00, 32.50, 0, 5, 2, NULL, TRUE),
/* seguridad */
('Guantes de trabajo',       'Protección mecánica, talla 9', 10, 1, 'Juba',
 'paquete', 2, 'Piel y algodón', NULL, 'Talla 9', 0.15,
 2.20, 4.95, 0, 35, 10, NULL, TRUE),
('Gafas de protección',      'Antiempañantes', 10, 1, '3M',
 'unidad', NULL, 'Policarbonato', 'Transparente', NULL, 0.05,
 3.00, 6.90, 0, 0, 5, 'Descatalogado por el proveedor', FALSE);
--
/* clientes: unos son socios y otros no; algunos no han dado el NIF ni el email */
INSERT INTO cliente (nif, nombre, apellidos, telefono, email, direccion, socio, fecha_alta) VALUES
('12345678Z', 'María',     'García López',      '600111222', 'maria.garcia@correo.es',  'C/ Mayor 12, Zaragoza',          TRUE,  '2024-03-15'),
('23456789D', 'Javier',    'Martínez Ruiz',     '611222333', 'javi.martinez@correo.es', 'Av. Madrid 45, 3ºB, Zaragoza',   TRUE,  '2024-06-02'),
(NULL,        'Carmen',    'Sánchez',           '622333444', NULL,                      NULL,                             FALSE, '2025-01-20'),
('34567890V', 'Construcciones Ebro SL', NULL,   '976555666', 'compras@construebro.es',  'Pol. Ind. Cogullada, nave 7',    TRUE,  '2023-11-08'),
(NULL,        'Luis',      'Fernández Gil',     '633444555', 'luisfg@correo.es',        NULL,                             FALSE, '2025-05-11'),
('45678901G', 'Ana',       'Romero Blasco',     '644555666', NULL,                      'C/ San Vicente 3, Utebo',        FALSE, '2025-09-30'),
(NULL,        'Pedro',     'Navarro',           '655666777', NULL,                      NULL,                             FALSE, '2026-02-14'),
('56789012B', 'Lucía',     'Torres Pérez',      '666777888', 'lucia.torres@correo.es',  'C/ Delicias 88, 1ºA, Zaragoza',  TRUE,  '2026-07-01');
