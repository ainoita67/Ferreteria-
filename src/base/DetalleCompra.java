package base;

//una línea de la venta; se parece a la tabla detalle_compra, pero guarda el objeto Producto entero.
//el precio y la oferta se copian del producto al añadirlo, así la venta guarda lo que costaba ese día
public class DetalleCompra {
    private Producto producto;
    private int cantidad;
    private float precioUnitario;
    private int oferta;

    public DetalleCompra(Producto producto, int cantidad, float precioUnitario, int oferta) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.oferta = oferta;
    }

    //importe de la línea con la oferta descontada, redondeado a céntimos
    //igual que la columna subtotal de la base de datos, para que el total cuadre
    public float subtotal() {
        float importe = cantidad * precioUnitario * (100 - oferta) / 100;
        return Math.round(importe * 100) / 100f;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public float getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(float precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getOferta() {
        return oferta;
    }

    public void setOferta(int oferta) {
        this.oferta = oferta;
    }
}
