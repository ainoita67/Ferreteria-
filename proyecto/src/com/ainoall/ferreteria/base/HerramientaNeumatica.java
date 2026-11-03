package com.ainoall.ferreteria.base;

public class HerramientaNeumatica extends Herramienta {
    private float presionTrabajo;
    private float consumoAire;
    private boolean inalambrica;

    public HerramientaNeumatica() {
        super();
    }

    public HerramientaNeumatica(String nombre, String codigo, float precio, int stock, String marca, float presionTrabajo, float consumoAire, boolean inalambrica) {
        super(nombre, codigo, precio, stock, marca);
        this.presionTrabajo = presionTrabajo;
        this.consumoAire = consumoAire;
        this.inalambrica = inalambrica;
    }

    public float getPresionTrabajo() {
        return presionTrabajo;
    }

    public void setPresionTrabajo(float presionTrabajo) {
        this.presionTrabajo = presionTrabajo;
    }

    public float getConsumoAire() {
        return consumoAire;
    }

    public void setConsumoAire(float consumoAire) {
        this.consumoAire = consumoAire;
    }

    public boolean isInalambrica() {
        return inalambrica;
    }

    public void setInalambrica(boolean inalambrica) {
        this.inalambrica = inalambrica;
    }

    public String cable(){
        if (this.inalambrica){
            return "no lleva cables";
        } else {
            return "lleva cable";
        }
    }

    @Override
    public String toString() {
        return "Herramienta Neumatica: " + getNombre() + " " + getMarca() + " " + getPresionTrabajo() + "bar " + getConsumoAire() + "l/min " + cable() + "  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
