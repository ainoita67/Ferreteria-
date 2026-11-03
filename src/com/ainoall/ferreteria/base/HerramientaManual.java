package com.ainoall.ferreteria.base;

/**
 * Herramienta que se usa a mano, sin electricidad ni aire, por ejemplo un martillo o un serrucho.
 *
 * @author ainoa lopez lizana
 */
public class HerramientaManual extends Herramienta {
    /**
     * Material principal de la herramienta.
     */
    private String material;
    /**
     * Peso en kilogramos (kg).
     */
    private float peso;

    /**
     * Crea una herramienta manual vacía. Se usa al importar desde XML.
     */
    public HerramientaManual() {
        super();
    }

    /**
     * Crea una herramienta manual con todos sus datos.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param material material principal
     * @param peso peso en kilogramos
     */
    public HerramientaManual(String nombre, String codigo, float precio, int stock, String marca, String material, float peso) {
        super(nombre, codigo, precio, stock, marca);
        this.material = material;
        this.peso = peso;
    }

    /**
     * Devuelve el material.
     *
     * @return el material principal
     */
    public String getMaterial() {
        return material;
    }

    /**
     * Cambia el material.
     *
     * @param material el nuevo material
     */
    public void setMaterial(String material) {
        this.material = material;
    }

    /**
     * Devuelve el peso.
     *
     * @return el peso en kilogramos
     */
    public float getPeso() {
        return peso;
    }

    /**
     * Cambia el peso.
     *
     * @param peso el nuevo peso en kilogramos
     */
    public void setPeso(float peso) {
        this.peso = peso;
    }

    /**
     * Devuelve los datos principales de la herramienta manual en una línea.
     *
     * @return texto con nombre, marca, material, peso, precio y stock
     */
    @Override
    public String toString() {
        return "Herramienta Manual: " + getNombre() + " " + getMarca() + " " + getMaterial() + " " + getPeso() + "kg  Precio: " + getPrecio() + " Cantidad: " + getStock();
    }
}
