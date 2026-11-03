package com.ainoall.ferreteria.base;

/**
 * Herramienta que funciona con aire comprimido, por ejemplo una pistola de impacto o una grapadora neumática.
 *
 * @author ainoa lopez lizana
 */
public class HerramientaNeumatica extends Herramienta {
    /**
     * Presión de trabajo en bares (bar).
     */
    private float presionTrabajo;
    /**
     * Consumo de aire en litros por minuto (l/min).
     */
    private float consumoAire;
    /**
     * Indica si funciona con batería ({@code true}) o con cable ({@code false}).
     */
    private boolean inalambrica;

    /**
     * Crea una herramienta neumática vacía. Se usa al importar desde XML.
     */
    public HerramientaNeumatica() {
        super();
    }

    /**
     * Crea una herramienta neumática con todos sus datos.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param presionTrabajo presión de trabajo en bares
     * @param consumoAire consumo de aire en litros por minuto
     * @param inalambrica {@code true} si funciona con batería
     */
    public HerramientaNeumatica(String nombre, String codigo, float precio, int stock, String marca, float presionTrabajo, float consumoAire, boolean inalambrica) {
        super(nombre, codigo, precio, stock, marca);
        this.presionTrabajo = presionTrabajo;
        this.consumoAire = consumoAire;
        this.inalambrica = inalambrica;
    }

    /**
     * Devuelve la presión de trabajo.
     *
     * @return la presión en bares
     */
    public float getPresionTrabajo() {
        return presionTrabajo;
    }

    /**
     * Cambia la presión de trabajo.
     *
     * @param presionTrabajo la nueva presión en bares
     */
    public void setPresionTrabajo(float presionTrabajo) {
        this.presionTrabajo = presionTrabajo;
    }

    /**
     * Devuelve el consumo de aire.
     *
     * @return el consumo en litros por minuto
     */
    public float getConsumoAire() {
        return consumoAire;
    }

    /**
     * Cambia el consumo de aire.
     *
     * @param consumoAire el nuevo consumo en litros por minuto
     */
    public void setConsumoAire(float consumoAire) {
        this.consumoAire = consumoAire;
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
     * Devuelve los datos principales de la herramienta neumática en una línea.
     *
     * @return texto con nombre, marca, presión, consumo de aire, cable, precio y stock
     */
    @Override
    public String toString() {
        return "Herramienta Neumatica: " + getNombre() + " " + getMarca() + " " + getPresionTrabajo() + "bar " + getConsumoAire() + "l/min " + cable() + "  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
