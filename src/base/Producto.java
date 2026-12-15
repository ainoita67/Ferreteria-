package base;

//se parece a la tabla producto, pero en vez del id de la categoría y del proveedor
//guarda los objetos Categoria y Proveedor enteros
public class Producto {
    private int id;
    private String nombre;
    private String descripcion;
    private Categoria categoria;
    private Proveedor proveedor;
    private String marca;
    private String unidadMedida;
    private Integer contenido;
    private String material;
    private String color;
    private String medidas;
    private Float peso;
    private float precioCompra;
    private float precioVenta;
    private int oferta;
    private int stock;
    private int stockMinimo;
    private String observaciones;
    private boolean activo;

    //no lleva id porque lo pone la base de datos al guardarlo
    public Producto(String nombre, String descripcion, Categoria categoria, Proveedor proveedor, String marca,
                    String unidadMedida, Integer contenido, String material, String color, String medidas,
                    Float peso, float precioCompra, float precioVenta, int oferta, int stock, int stockMinimo,
                    String observaciones, boolean activo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.proveedor = proveedor;
        this.marca = marca;
        this.unidadMedida = unidadMedida;
        this.contenido = contenido;
        this.material = material;
        this.color = color;
        this.medidas = medidas;
        this.peso = peso;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.oferta = oferta;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.observaciones = observaciones;
        this.activo = activo;
    }

    //precio que paga el cliente, con la oferta ya descontada
    public float precioConOferta() {
        return precioVenta * (100 - oferta) / 100;
    }

    //true si el stock ha llegado al mínimo y hay que pedir más al proveedor
    public boolean hayQueReponer() {
        return stock <= stockMinimo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public Integer getContenido() {
        return contenido;
    }

    public void setContenido(Integer contenido) {
        this.contenido = contenido;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getMedidas() {
        return medidas;
    }

    public void setMedidas(String medidas) {
        this.medidas = medidas;
    }

    public Float getPeso() {
        return peso;
    }

    public void setPeso(Float peso) {
        this.peso = peso;
    }

    public float getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(float precioCompra) {
        this.precioCompra = precioCompra;
    }

    public float getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(float precioVenta) {
        this.precioVenta = precioVenta;
    }

    public int getOferta() {
        return oferta;
    }

    public void setOferta(int oferta) {
        this.oferta = oferta;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
