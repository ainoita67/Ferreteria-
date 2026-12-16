package gui;

import base.Categoria;
import base.Cliente;
import base.Compra;
import base.DetalleCompra;
import base.Producto;
import base.Proveedor;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.Properties;

//se conecta a la base de datos y pasa los datos de las tablas a objetos y al revés
public class Modelo {
    private String ip;
    private String user;
    private String password;
    private Connection conexion;

    public Modelo() {
        getPropValues();
    }

    //  CONEXION

    //lee la ip, el usuario y la contraseña de config.properties, que está en la carpeta del proyecto
    //es util tener la informacion real aparte para cambiarlo mas rapido y no subirlo a git con .gitignore
    void getPropValues() {
        InputStream inputStream = null;
        try {
            Properties prop = new Properties();
            String propFileName = "config.properties";
            inputStream = new FileInputStream(propFileName);

            prop.load(inputStream);
            ip = prop.getProperty("ip");
            user = prop.getProperty("user");
            password = prop.getProperty("pass");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            //el fichero se cierra siempre, haya ido bien o mal
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    void conectar() throws SQLException {
        conexion = DriverManager.getConnection("jdbc:mariadb://" + ip + ":3306/ferreteria", user, password);
    }

    void desconectar() throws SQLException {
        //puede que ya estuviera desconectado desde el menú
        if (conexion != null) {
            conexion.close();
            conexion = null;
        }
    }

    //true solo si están las 6 tablas de la aplicación y ninguna más; si no, hay que crearla desde cero
    boolean esBaseDatosCorrecta() throws SQLException {
        //information_schema es una base de datos de MariaDB que guarda la lista de todas las tablas.
        //cuento todas las tablas de ferreteria que a demas tienen que ser las que usa la aplicación
        String sentenciaSql = "SELECT count(*), " +
                "sum(table_name IN ('categoria', 'proveedor', 'producto', 'cliente', 'compra', 'detalle_compra')) " +
                "FROM information_schema.tables WHERE table_schema = 'ferreteria'";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        ResultSet resultado = sentencia.executeQuery();
        resultado.next();
        int totalTablas = resultado.getInt(1);
        int tablasCorrectas = resultado.getInt(2);
        sentencia.close();
        return totalTablas == 6 && tablasCorrectas == 6;
    }

    //borra la base de datos si existe, la crea desde cero con ferreteria.sql y deja la conexión abierta
    void crearBaseDatos() throws SQLException, IOException {
        //si estaba conectado a la base de datos antigua cierro esa conexión, porque se va a borrar
        desconectar();
        ejecutarFichero("ferreteria.sql");
        conectar();
    }

    //se crea desde cero porque si ya hubiera datos, al meter los de ejemplo se repetirían
    void crearDatosEjemplo() throws SQLException, IOException {
        crearBaseDatos();
        ejecutarFichero("datos_ejemplo.sql");
    }

    //se conecta al servidor sin elegir base de datos porque puede que todavía no exista
    //los ficheros a ejecutar dicen con USE la bdd que quiere
    private void ejecutarFichero(String nombreFichero) throws SQLException, IOException {
        Connection conexionServidor = DriverManager.getConnection("jdbc:mariadb://" + ip + ":3306/", user, password);
        //leo el fichero y lo guardo  en un solo String
        String codigo = leerFichero(nombreFichero);
        //construyo un vector que tiene en cada componente una sentencia,
        //porque en el fichero las sentencias están separadas con --
        String[] sentencias = codigo.split("--");
        //una a una ejecutamos las sentencias
        for (String sentenciaSql : sentencias) {
            PreparedStatement sentencia = conexionServidor.prepareStatement(sentenciaSql);
            sentencia.executeUpdate();
            sentencia.close();
        }
        conexionServidor.close();
    }

    //junta el fichero en un solo texto, con un espacio entre línea y línea
    private String leerFichero(String nombreFichero) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(nombreFichero));
        String linea;
        StringBuilder stringBuilder = new StringBuilder();
        while ((linea = reader.readLine()) != null) {
            stringBuilder.append(linea);
            stringBuilder.append(" ");
        }
        reader.close();
        return stringBuilder.toString();
    }


    // PRODUCTOS

    //de la categoría y el proveedor solo se guarda su id, que es lo que tiene la tabla
    void insertarProducto(Producto producto) throws SQLException {
        String sentenciaSql = "INSERT INTO producto(nombre, descripcion, id_categoria, id_proveedor, marca, " +
                "unidad_medida, contenido, material, color, medidas, peso_kg, precio_compra, precio_venta, " +
                "porcentaje_oferta, stock, stock_minimo, observaciones, activo) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        sentencia.setString(1, producto.getNombre());
        sentencia.setString(2, producto.getDescripcion());
        sentencia.setInt(3, producto.getCategoria().getId());
        sentencia.setInt(4, producto.getProveedor().getId());
        sentencia.setString(5, producto.getMarca());
        sentencia.setString(6, producto.getUnidadMedida());
        //setObject en vez de setInt/setFloat porque el contenido y el peso pueden ser null (se guarda NULL)
        sentencia.setObject(7, producto.getContenido());
        sentencia.setString(8, producto.getMaterial());
        sentencia.setString(9, producto.getColor());
        sentencia.setString(10, producto.getMedidas());
        sentencia.setObject(11, producto.getPeso());
        sentencia.setFloat(12, producto.getPrecioCompra());
        sentencia.setFloat(13, producto.getPrecioVenta());
        sentencia.setInt(14, producto.getOferta());
        sentencia.setInt(15, producto.getStock());
        sentencia.setInt(16, producto.getStockMinimo());
        sentencia.setString(17, producto.getObservaciones());
        sentencia.setBoolean(18, producto.isActivo());
        sentencia.executeUpdate();
        sentencia.close();
    }

    void modificarProducto(Producto producto) throws SQLException {
        String sentenciaSql = "UPDATE producto SET nombre = ?, descripcion = ?, id_categoria = ?, id_proveedor = ?, " +
                "marca = ?, unidad_medida = ?, contenido = ?, material = ?, color = ?, medidas = ?, peso_kg = ?, " +
                "precio_compra = ?, precio_venta = ?, porcentaje_oferta = ?, stock = ?, stock_minimo = ?, " +
                "observaciones = ?, activo = ? WHERE id = ?";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        sentencia.setString(1, producto.getNombre());
        sentencia.setString(2, producto.getDescripcion());
        sentencia.setInt(3, producto.getCategoria().getId());
        sentencia.setInt(4, producto.getProveedor().getId());
        sentencia.setString(5, producto.getMarca());
        sentencia.setString(6, producto.getUnidadMedida());
        sentencia.setObject(7, producto.getContenido());
        sentencia.setString(8, producto.getMaterial());
        sentencia.setString(9, producto.getColor());
        sentencia.setString(10, producto.getMedidas());
        sentencia.setObject(11, producto.getPeso());
        sentencia.setFloat(12, producto.getPrecioCompra());
        sentencia.setFloat(13, producto.getPrecioVenta());
        sentencia.setInt(14, producto.getOferta());
        sentencia.setInt(15, producto.getStock());
        sentencia.setInt(16, producto.getStockMinimo());
        sentencia.setString(17, producto.getObservaciones());
        sentencia.setBoolean(18, producto.isActivo());
        sentencia.setInt(19, producto.getId());
        sentencia.executeUpdate();
        sentencia.close();
    }

    //el producto no se borra, se marca como no activo: así las compras antiguas siguen sabiendo qué se vendió
    void darDeBajaProducto(int idProducto) throws SQLException {
        String sentenciaSql = "UPDATE producto SET activo = FALSE WHERE id = ?";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        sentencia.setInt(1, idProducto);
        sentencia.executeUpdate();
        sentencia.close();
    }

    //los productos guardan las mismas categorías y proveedores de las listas, que se leen antes
    //solo salen los productos cuyo nombre contiene el texto buscado; con el texto vacío salen todos.
    //si soloActivos es true no salen los dados de baja
    ArrayList<Producto> consultarProductos(ArrayList<Categoria> listaCategorias,
                                           ArrayList<Proveedor> listaProveedores,
                                           String textoBuscado, boolean soloActivos) throws SQLException {
        String sentenciaSql = "SELECT * FROM producto WHERE nombre LIKE ?";
        if (soloActivos) {
            sentenciaSql = sentenciaSql + " AND activo = TRUE";
        }
        sentenciaSql = sentenciaSql + " ORDER BY id";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        //los % de LIKE significan "cualquier texto": así vale que el nombre lo contenga en cualquier parte
        sentencia.setString(1, "%" + textoBuscado + "%");
        ResultSet resultado = sentencia.executeQuery();

        ArrayList<Producto> listaProductos = new ArrayList<>();
        while (resultado.next()) {
            //no se crean categorías ni proveedores nuevos: se usa el objeto que ya existe en la lista
            Categoria categoria = buscarCategoria(listaCategorias, resultado.getInt("id_categoria"));
            Proveedor proveedor = buscarProveedor(listaProveedores, resultado.getInt("id_proveedor"));
            //getObject con Integer.class y Float.class devuelve null si en la base de datos hay NULL
            Producto producto = new Producto(
                    resultado.getString("nombre"),
                    resultado.getString("descripcion"),
                    categoria,
                    proveedor,
                    resultado.getString("marca"),
                    resultado.getString("unidad_medida"),
                    resultado.getObject("contenido", Integer.class),
                    resultado.getString("material"),
                    resultado.getString("color"),
                    resultado.getString("medidas"),
                    resultado.getObject("peso_kg", Float.class),
                    resultado.getFloat("precio_compra"),
                    resultado.getFloat("precio_venta"),
                    resultado.getInt("porcentaje_oferta"),
                    resultado.getInt("stock"),
                    resultado.getInt("stock_minimo"),
                    resultado.getString("observaciones"),
                    resultado.getBoolean("activo"));
            producto.setId(resultado.getInt("id")); //el constructor no tiene id por eso se añade despues
            listaProductos.add(producto);
        }
        sentencia.close();
        return listaProductos;
    }


    // CATEGORIAS (no vamos a hacerle crud)

    //devuelve la categoría de la lista que tiene ese id
    private Categoria buscarCategoria(ArrayList<Categoria> listaCategorias, int id) {
        for (Categoria categoria : listaCategorias) {
            if (categoria.getId() == id) {
                return categoria;
            }
        }
        return null;
    }

    ArrayList<Categoria> consultarCategorias() throws SQLException {
        String sentenciaSql = "SELECT id, nombre, descripcion FROM categoria ORDER BY nombre";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        ResultSet resultado = sentencia.executeQuery();

        ArrayList<Categoria> listaCategorias = new ArrayList<>();
        while (resultado.next()) {
            listaCategorias.add(new Categoria(resultado.getInt("id"), resultado.getString("nombre"),
                    resultado.getString("descripcion")));
        }
        sentencia.close();
        return listaCategorias;
    }


    //PROVEEDORES

    //devuelve el proveedor de la lista que tiene ese id
    private Proveedor buscarProveedor(ArrayList<Proveedor> listaProveedores, int id) {
        for (Proveedor proveedor : listaProveedores) {
            if (proveedor.getId() == id) {
                return proveedor;
            }
        }
        return null;
    }

    //salen también los no activos, porque puede haber productos antiguos que los tengan
    ArrayList<Proveedor> consultarProveedores() throws SQLException {
        String sentenciaSql = "SELECT id, cif, nombre, email, activo FROM proveedor ORDER BY nombre";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        ResultSet resultado = sentencia.executeQuery();

        ArrayList<Proveedor> listaProveedores = new ArrayList<>();
        while (resultado.next()) {
            listaProveedores.add(new Proveedor(resultado.getInt("id"), resultado.getString("cif"),
                    resultado.getString("nombre"), resultado.getString("email"), resultado.getBoolean("activo")));
        }
        sentencia.close();
        return listaProveedores;
    }

    // CLIENTES

    void insertarCliente(Cliente cliente) throws SQLException {
        String sentenciaSql = "INSERT INTO cliente(nif, nombre, apellidos, telefono, email, direccion, socio, fecha_alta, activo) " +
                "VALUES (?,?,?,?,?,?,?,?,?)";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        //si el nif es null se guarda NULL
        sentencia.setString(1, cliente.getNif());
        sentencia.setString(2, cliente.getNombre());
        sentencia.setString(3, cliente.getApellidos());
        sentencia.setString(4, cliente.getTelefono());
        sentencia.setString(5, cliente.getEmail());
        sentencia.setString(6, cliente.getDireccion());
        sentencia.setBoolean(7, cliente.isSocio());
        sentencia.setDate(8, Date.valueOf(cliente.getFechaAlta()));
        sentencia.setBoolean(9, cliente.isActivo());
        sentencia.executeUpdate();
        sentencia.close();
    }

    void modificarCliente(Cliente cliente) throws SQLException {
        String sentenciaSql = "UPDATE cliente SET nif = ?, nombre = ?, apellidos = ?, telefono = ?, email = ?, " +
                "direccion = ?, socio = ?, fecha_alta = ?, activo = ? WHERE id = ?";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        sentencia.setString(1, cliente.getNif());
        sentencia.setString(2, cliente.getNombre());
        sentencia.setString(3, cliente.getApellidos());
        sentencia.setString(4, cliente.getTelefono());
        sentencia.setString(5, cliente.getEmail());
        sentencia.setString(6, cliente.getDireccion());
        sentencia.setBoolean(7, cliente.isSocio());
        sentencia.setDate(8, Date.valueOf(cliente.getFechaAlta()));
        sentencia.setBoolean(9, cliente.isActivo());
        sentencia.setInt(10, cliente.getId());
        sentencia.executeUpdate();
        sentencia.close();
    }

    //el cliente no se borra, se marca como no activo: así sus compras siguen sabiendo de quién son
    void darDeBajaCliente(int idCliente) throws SQLException {
        String sentenciaSql = "UPDATE cliente SET activo = FALSE WHERE id = ?";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        sentencia.setInt(1, idCliente);
        sentencia.executeUpdate();
        sentencia.close();
    }

    //salen los clientes cuyo nombre o apellidos contienen el texto buscado; con el texto vacío salen todos.
    //si soloActivos es true no salen los dados de baja
    ArrayList<Cliente> consultarClientes(String textoBuscado, boolean soloActivos) throws SQLException {
        //los paréntesis hacen falta para que el AND se aplique a las dos condiciones del OR
        String sentenciaSql = "SELECT * FROM cliente WHERE (nombre LIKE ? OR apellidos LIKE ?)";
        if (soloActivos) {
            sentenciaSql = sentenciaSql + " AND activo = TRUE";
        }
        sentenciaSql = sentenciaSql + " ORDER BY id";
        PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql);
        sentencia.setString(1, "%" + textoBuscado + "%");
        sentencia.setString(2, "%" + textoBuscado + "%");
        ResultSet resultado = sentencia.executeQuery();

        ArrayList<Cliente> listaClientes = new ArrayList<>();
        while (resultado.next()) {
            Cliente cliente = new Cliente(resultado.getString("nif"), resultado.getString("nombre"),
                    resultado.getString("apellidos"), resultado.getString("telefono"),
                    resultado.getString("email"), resultado.getString("direccion"),
                    resultado.getBoolean("socio"), resultado.getDate("fecha_alta").toLocalDate(),
                    resultado.getBoolean("activo"));
            cliente.setId(resultado.getInt("id"));
            listaClientes.add(cliente);
        }
        sentencia.close();
        return listaClientes;
    }

    // VENTAS

    //guarda la compra, sus líneas y resta del stock lo que se ha vendido.
    //se hace en una transacción: o se guarda todo o, si algo falla, no se guarda nada
    void guardarCompra(Compra compra) throws SQLException {
        //con autocommit cada sentencia se guarda sola; lo quito para guardarlas todas juntas con commit
        conexion.setAutoCommit(false);
        try {
            String sentenciaSql = "INSERT INTO compra(id_cliente, metodo_pago, total) VALUES (?,?,?)";
            //RETURN_GENERATED_KEYS hace falta para saber qué id le ha puesto la base de datos a la compra
            PreparedStatement sentencia = conexion.prepareStatement(sentenciaSql, Statement.RETURN_GENERATED_KEYS);
            //setObject porque el cliente puede ser null (se guarda NULL)
            Integer idCliente = null;
            if (compra.getCliente() != null) {
                idCliente = compra.getCliente().getId();
            }
            sentencia.setObject(1, idCliente);
            sentencia.setString(2, compra.getMetodoPago());
            sentencia.setFloat(3, compra.total());
            sentencia.executeUpdate();
            ResultSet claves = sentencia.getGeneratedKeys();
            claves.next();
            int idCompra = claves.getInt(1);
            sentencia.close();

            for (DetalleCompra linea : compra.getLineas()) {
                //el subtotal no se guarda: lo calcula la base de datos
                String sentenciaLinea = "INSERT INTO detalle_compra(id_compra, id_producto, cantidad, " +
                        "precio_unitario, porcentaje_oferta) VALUES (?,?,?,?,?)";
                PreparedStatement sentencia2 = conexion.prepareStatement(sentenciaLinea);
                sentencia2.setInt(1, idCompra);
                sentencia2.setInt(2, linea.getProducto().getId());
                sentencia2.setInt(3, linea.getCantidad());
                sentencia2.setFloat(4, linea.getPrecioUnitario());
                sentencia2.setInt(5, linea.getOferta());
                sentencia2.executeUpdate();
                sentencia2.close();

                //si no hubiera stock suficiente la base de datos da error (chk_producto_stock) y no se guarda nada
                String sentenciaStock = "UPDATE producto SET stock = stock - ? WHERE id = ?";
                PreparedStatement sentencia3 = conexion.prepareStatement(sentenciaStock);
                sentencia3.setInt(1, linea.getCantidad());
                sentencia3.setInt(2, linea.getProducto().getId());
                sentencia3.executeUpdate();
                sentencia3.close();
            }
            //todo ha ido bien: se guarda todo de golpe
            conexion.commit();
            compra.setId(idCompra);
        } catch (SQLException e) {
            //algo ha fallado: se deshace lo que se hubiera hecho y se avisa al controlador
            conexion.rollback();
            throw e;
        } finally {
            //se deja como estaba para el resto de métodos
            conexion.setAutoCommit(true);
        }
    }
}
