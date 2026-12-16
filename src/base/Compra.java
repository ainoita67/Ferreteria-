package base;

import java.util.ArrayList;

//se parece a la tabla compra, pero guarda el objeto Cliente y además sus líneas (la tabla detalle_compra).
//el cliente es null si la venta se hace sin dar los datos
public class Compra {
    public final static int DESCUENTO_SOCIO = 10;
    private int id;
    private Cliente cliente;
    private String metodoPago;
    private ArrayList<DetalleCompra> lineas;

    //no lleva id porque lo pone la base de datos al guardarla; la fecha también la pone la base de datos
    public Compra(Cliente cliente, String metodoPago, ArrayList<DetalleCompra> lineas) {
        this.cliente = cliente;
        this.metodoPago = metodoPago;
        this.lineas = lineas;
    }

    //suma de las líneas con su precio normal, como si no hubiera ofertas
    public float totalSinOfertas() {
        float total = 0;
        for (DetalleCompra linea : lineas) {
            total = total + linea.getCantidad() * linea.getPrecioUnitario();
        }
        return Math.round(total * 100) / 100f;
    }

    //suma de los subtotales de las líneas, que ya tienen la oferta descontada
    public float totalConOfertas() {
        float total = 0;
        for (DetalleCompra linea : lineas) {
            total = total + linea.subtotal();
        }
        return total;
    }

    public boolean tieneDescuentoSocio() {
        return cliente != null && cliente.isSocio();
    }

    //lo que se paga: el total con ofertas y, si el cliente es socio, además el descuento de socio
    public float total() {
        float total = totalConOfertas();
        if (tieneDescuentoSocio()) {
            total = total * (100 - DESCUENTO_SOCIO) / 100;
        }
        return Math.round(total * 100) / 100f;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public ArrayList<DetalleCompra> getLineas() {
        return lineas;
    }

    public void setLineas(ArrayList<DetalleCompra> lineas) {
        this.lineas = lineas;
    }
}
