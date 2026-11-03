package com.ainoall.ferreteria.base;

/**
 * Herramienta que funciona con electricidad,.
 *
 * @author ainoa lopez lizana
 */
public class HerramientaElectrica extends Herramienta {
    /**
     * Potencia en vatios (W).
     */
    private int potencia;
    /**
     * Voltaje de funcionamiento en voltios (V).
     */
    private int voltaje;
    /**
     * Indica si funciona con batería ({@code true}) o con cable ({@code false}).
     */
    private boolean inalambrica;

    /**
     * Crea una herramienta eléctrica vacía. Se usa al importar desde XML.
     */
    public HerramientaElectrica() {
        super();
    }

    /**
     * Crea una herramienta eléctrica con todos sus datos.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param potencia potencia en vatios
     * @param voltaje voltaje en voltios
     * @param inalambrica {@code true} si funciona con batería
     */
    public HerramientaElectrica(String nombre, String codigo, float precio, int stock, String marca, int potencia, int voltaje, boolean inalambrica) {
        super(nombre, codigo, precio, stock, marca);
        this.potencia = potencia;
        this.voltaje = voltaje;
        this.inalambrica = inalambrica;
    }

    /**
     * Devuelve la potencia.
     *
     * @return la potencia en vatios
     */
    public int getPotencia() {
        return potencia;
    }

    /**
     * Cambia la potencia.
     *
     * @param potencia la nueva potencia en vatios
     */
    public void setPotencia(int potencia) {
        this.potencia = potencia;
    }

    /**
     * Devuelve el voltaje.
     *
     * @return el voltaje en voltios
     */
    public int getVoltaje() {
        return voltaje;
    }

    /**
     * Cambia el voltaje.
     *
     * @param voltaje el nuevo voltaje en voltios
     */
    public void setVoltaje(int voltaje) {
        this.voltaje = voltaje;
    }

    /**
     * Indica si la herramienta es inalámbrica.
     *
     * @return {@code true} si funciona sin cable
     */
    public boolean isInalambrica() {
        return inalambrica;
    }

    /**
     * Cambia si la herramienta es inalámbrica.
     *
     * @param inalambrica {@code true} si funciona sin cable
     */
    public void setInalambrica(boolean inalambrica) {
        this.inalambrica = inalambrica;
    }

    /**
     * Devuelve un texto que dice si la herramienta lleva cable, para mostrarlo en la tabla.
     *
     * @return "no lleva cables" si es inalámbrica, "lleva cable" si no
     */
    public String cable(){
        if (this.inalambrica){
            return "no lleva cables";
        } else {
            return "lleva cable";
        }
    }

    /**
     * Devuelve los datos principales de la herramienta eléctrica en una línea.
     *
     * @return texto con nombre, marca, potencia, voltaje, cable, precio y stock
     */
    @Override
    public String toString() {
        return "Herramienta Electrica: " + getNombre() + " " + getMarca() + " " + getPotencia() + "W " + getVoltaje() + "V " + cable() + "  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
