package base.enums;

//el valor de cada una tiene que ser igual que en el ENUM de la columna unidad_medida
//de la tabla producto, si no la base de datos no lo acepta
public enum UnidadesMedida {
    UNIDAD("unidad"),
    CAJA("caja"),
    PAQUETE("paquete"),
    METRO("metro");

    private String valor;

    UnidadesMedida(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
