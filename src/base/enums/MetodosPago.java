package base.enums;

//el valor de cada uno tiene que ser igual que en el ENUM de la columna metodo_pago
//de la tabla compra, si no la base de datos no lo acepta
public enum MetodosPago {
    EFECTIVO("efectivo"),
    TARJETA("tarjeta"),
    TRANSFERENCIA("transferencia"),
    BIZUM("bizum");

    private String valor;

    MetodosPago(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
