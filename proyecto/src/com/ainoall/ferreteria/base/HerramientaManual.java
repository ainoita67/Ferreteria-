package com.ainoall.ferreteria.base;

public class HerramientaManual extends Herramienta {
    private String material;
    private float peso;

    public HerramientaManual() {
        super();
    }

    public HerramientaManual(String nombre, String codigo, float precio, int stock, String marca, String material, float peso) {
        super(nombre, codigo, precio, stock, marca);
        this.material = material;
        this.peso = peso;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public float getPeso() {
        return peso;
    }

    public void setPeso(float peso) {
        this.peso = peso;
    }

    @Override
    public String toString() {
        return "Herramienta Manual: " + getNombre() + " " + getMarca() + " " + getMaterial() + " " + getPeso() + "kg  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
