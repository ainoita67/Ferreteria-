package com.ainoall.ferreteria.base;

public class HerramientaElectrica extends Herramienta {
    private int potencia;
    private int voltaje;
    private boolean inalambrica;

    public HerramientaElectrica() {
        super();
    }

    public HerramientaElectrica(String nombre, String codigo, float precio, int stock, String marca, int potencia, int voltaje, boolean inalambrica) {
        super(nombre, codigo, precio, stock, marca);
        this.potencia = potencia;
        this.voltaje = voltaje;
        this.inalambrica = inalambrica;
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) {
        this.potencia = potencia;
    }

    public int getVoltaje() {
        return voltaje;
    }

    public void setVoltaje(int voltaje) {
        this.voltaje = voltaje;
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
        return "Herramienta Electrica: " + getNombre() + " " + getMarca() + " " + getPotencia() + "W " + getVoltaje() + "V " + cable() + "  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
