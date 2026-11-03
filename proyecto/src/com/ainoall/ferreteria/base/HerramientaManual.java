package com.ainoall.ferreteria.base;

public class HerramientaManual extends Herramienta {
    private String material;

    public HerramientaManual() {
        super();
    }

    public HerramientaManual(String nombre, String codigo, float precio, int stock, String marca, String material) {
        super(nombre, codigo, precio, stock, marca);
        this.material = material;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public String toString() {
        return "Herramienta Manual: " + getNombre() + " " + getMarca() + " " + getMaterial() + "  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
