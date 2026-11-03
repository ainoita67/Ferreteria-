package com.ainoall.ferreteria.base;

import java.time.LocalDate;

/**
 * Herramienta que se vende en la ferreteria.
 * <p>
 * Guarda los datos comunes a todos los tipos de herramienta. Cada tipo concreto
 * ({@link HerramientaElectrica}, {@link HerramientaManual} y {@link HerramientaNeumatica})
 * hereda de esta clase y añade sus propios atributos.
 *
 * @author ainoa lopez lizana
 */
public class Herramienta {
    /**
     * Nombre de la herramienta.
     */
    private String nombre;
    /**
     * Código que identifica a la herramienta. No puede repetirse.
     */
    private String codigo;
    /**
     * Precio de venta en euros.
     */
    private float precio;
    /**
     * Unidades disponibles en la tienda.
     */
    private int stock;
    /**
     * Marca o fabricante.
     */
    private String marca;
    /**
     * Fecha de la última compra. Se actualiza también al vender.
     */
    private LocalDate fechaUltComprra;
    /**
     * Notas libres sobre la herramienta.
     */
    private String observaciones;

    /**
     * Crea una herramienta vacía. Se usa al importar desde XML, rellenando después los datos con los setters.
     */
    public Herramienta(){

    }

    /**
     * Crea una herramienta con sus datos básicos.
     * La fecha de última compra y las observaciones se asignan después con sus setters.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     */
    public Herramienta(String nombre, String codigo, float precio, int stock, String marca) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.precio = precio;
        this.stock = stock;
        this.marca = marca;
    }


    /**
     * Devuelve el nombre.
     *
     * @return el nombre de la herramienta
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre.
     *
     * @param nombre el nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve el código.
     *
     * @return el código de la herramienta
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Cambia el código.
     *
     * @param codigo el nuevo código
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Devuelve el precio.
     *
     * @return el precio en euros
     */
    public float getPrecio() {
        return precio;
    }

    /**
     * Cambia el precio.
     *
     * @param precio el nuevo precio en euros
     */
    public void setPrecio(float precio) {
        this.precio = precio;
    }

    /**
     * Devuelve las unidades disponibles.
     *
     * @return el stock actual
     */
    public int getStock() {
        return stock;
    }

    /**
     * Cambia las unidades disponibles.
     *
     * @param stock el nuevo stock
     */
    public void setStock(int stock) {
        this.stock = stock;
    }

    /**
     * Devuelve la marca.
     *
     * @return la marca de la herramienta
     */
    public String getMarca() {
        return marca;
    }

    /**
     * Cambia la marca.
     *
     * @param marca la nueva marca
     */
    public void setMarca(String marca) {
        this.marca = marca;
    }

    /**
     * Devuelve la fecha de la última compra.
     *
     * @return la fecha de la última compra
     */
    public LocalDate getFechaUltComprra() {
        return fechaUltComprra;
    }

    /**
     * Cambia la fecha de la última compra.
     *
     * @param fechaUltComprra la nueva fecha
     */
    public void setFechaUltComprra(LocalDate fechaUltComprra) {
        this.fechaUltComprra = fechaUltComprra;
    }

    /**
     * Devuelve las observaciones.
     *
     * @return las observaciones, puede ser un texto vacío
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * Cambia las observaciones.
     *
     * @param observaciones el nuevo texto de observaciones
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
