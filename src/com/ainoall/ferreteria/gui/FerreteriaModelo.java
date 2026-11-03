package com.ainoall.ferreteria.gui;

import com.ainoall.ferreteria.base.Herramienta;
import com.ainoall.ferreteria.base.HerramientaManual;
import com.ainoall.ferreteria.base.HerramientaElectrica;
import com.ainoall.ferreteria.base.HerramientaNeumatica;

import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Modelo de la aplicación: guarda la lista de herramientas y las operaciones sobre ella.
 * <p>
 * Permite dar de alta, modificar, eliminar y vender herramientas, y guardarlas o cargarlas desde un fichero XML.
 * Las herramientas están en el mismo orden que las filas de la tabla de la ventana.
 *
 * @author ainoa lopez lizana
 */
public class FerreteriaModelo {

    /**
     * Herramientas de la ferretería.
     */
    private ArrayList<Herramienta> listaHerramientas;

    /**
     * Crea el modelo con la lista de herramientas vacía.
     */
    public FerreteriaModelo() {
        listaHerramientas = new ArrayList<>();
    }

    /**
     * Devuelve la lista de herramientas.
     *
     * @return la lista de herramientas, en el mismo orden que la tabla
     */
    public ArrayList<Herramienta> obtenerHerramientas() {
        return listaHerramientas;
    }

    /**
     * Añade una herramienta eléctrica nueva al final de la lista.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param fechaUltCompra fecha de la última compra
     * @param observaciones notas sobre la herramienta
     * @param potencia potencia en vatios
     * @param voltaje voltaje en voltios
     * @param inalambrica {@code true} si funciona con batería
     */
    public void altaHerramientaElectrica(String nombre, String codigo, float precio, int stock, String marca, LocalDate fechaUltCompra, String observaciones, int potencia, int voltaje, boolean inalambrica) {
        HerramientaElectrica nuevaElectrica = new HerramientaElectrica(nombre, codigo, precio, stock, marca, potencia, voltaje, inalambrica);
        nuevaElectrica.setFechaUltComprra(fechaUltCompra);
        nuevaElectrica.setObservaciones(observaciones);
        listaHerramientas.add(nuevaElectrica);
    }

    /**
     * Añade una herramienta manual nueva al final de la lista.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param fechaUltCompra fecha de la última compra
     * @param observaciones notas sobre la herramienta
     * @param material material principal
     * @param peso peso en kilogramos
     */
    public void altaHerramientaManual(String nombre, String codigo, float precio,
                                      int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                      String material, float peso) {
        HerramientaManual nuevaManual = new HerramientaManual(nombre, codigo, precio, stock, marca, material, peso);
        nuevaManual.setFechaUltComprra(fechaUltCompra);
        nuevaManual.setObservaciones(observaciones);
        listaHerramientas.add(nuevaManual);
    }

    /**
     * Añade una herramienta neumática nueva al final de la lista.
     *
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param fechaUltCompra fecha de la última compra
     * @param observaciones notas sobre la herramienta
     * @param presionTrabajo presión de trabajo en bares
     * @param consumoAire consumo de aire en litros por minuto
     * @param inalambrica {@code true} si funciona con batería
     */
    public void altaHerramientaNeumatica(String nombre, String codigo, float precio,
                                         int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                         float presionTrabajo, float consumoAire, boolean inalambrica) {
        HerramientaNeumatica nuevaNeumatica = new HerramientaNeumatica(nombre, codigo, precio, stock, marca, presionTrabajo, consumoAire, inalambrica);
        nuevaNeumatica.setFechaUltComprra(fechaUltCompra);
        nuevaNeumatica.setObservaciones(observaciones);
        listaHerramientas.add(nuevaNeumatica);
    }

    /**
     * Cambia la herramienta que está en la posición indicada por una eléctrica nueva con los datos modificados.
     * Así también se puede cambiar el tipo de una herramienta.
     *
     * @param posicion posición de la herramienta en la lista (la misma que su fila en la tabla)
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param fechaUltCompra fecha de la última compra
     * @param observaciones notas sobre la herramienta
     * @param potencia potencia en vatios
     * @param voltaje voltaje en voltios
     * @param inalambrica {@code true} si funciona con batería
     */
    public void modificarHerramientaElectrica(int posicion, String nombre, String codigo, float precio, int stock, String marca, LocalDate fechaUltCompra, String observaciones, int potencia, int voltaje, boolean inalambrica) {
        HerramientaElectrica electricaModificada = new HerramientaElectrica(nombre, codigo, precio, stock, marca, potencia, voltaje, inalambrica);
        electricaModificada.setFechaUltComprra(fechaUltCompra);
        electricaModificada.setObservaciones(observaciones);
        listaHerramientas.set(posicion, electricaModificada);
    }

    /**
     * Cambia la herramienta que está en la posición indicada por una manual nueva con los datos modificados.
     *
     * @param posicion posición de la herramienta en la lista (la misma que su fila en la tabla)
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param fechaUltCompra fecha de la última compra
     * @param observaciones notas sobre la herramienta
     * @param material material principal
     * @param peso peso en kilogramos
     */
    public void modificarHerramientaManual(int posicion, String nombre, String codigo, float precio,
                                           int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                           String material, float peso) {
        HerramientaManual manualModificada = new HerramientaManual(nombre, codigo, precio, stock, marca, material, peso);
        manualModificada.setFechaUltComprra(fechaUltCompra);
        manualModificada.setObservaciones(observaciones);
        listaHerramientas.set(posicion, manualModificada);
    }

    /**
     * Cambia la herramienta que está en la posición indicada por una neumática nueva con los datos modificados.
     *
     * @param posicion posición de la herramienta en la lista (la misma que su fila en la tabla)
     * @param nombre nombre de la herramienta
     * @param codigo código único de la herramienta
     * @param precio precio de venta en euros
     * @param stock unidades disponibles
     * @param marca marca o fabricante
     * @param fechaUltCompra fecha de la última compra
     * @param observaciones notas sobre la herramienta
     * @param presionTrabajo presión de trabajo en bares
     * @param consumoAire consumo de aire en litros por minuto
     * @param inalambrica {@code true} si funciona con batería
     */
    public void modificarHerramientaNeumatica(int posicion, String nombre, String codigo, float precio,
                                              int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                              float presionTrabajo, float consumoAire, boolean inalambrica) {
        HerramientaNeumatica neumaticaModificada = new HerramientaNeumatica(nombre, codigo, precio, stock, marca, presionTrabajo, consumoAire, inalambrica);
        neumaticaModificada.setFechaUltComprra(fechaUltCompra);
        neumaticaModificada.setObservaciones(observaciones);
        listaHerramientas.set(posicion, neumaticaModificada);
    }

    /**
     * Resta las unidades vendidas del stock y pone la fecha de hoy como fecha de última compra.
     * Si no hay stock suficiente no cambia nada.
     *
     * @param posicion posición de la herramienta en la lista (la misma que su fila en la tabla)
     * @param unidades unidades vendidas, mayor que 0
     * @return {@code true} si se ha hecho la venta, {@code false} si no había stock suficiente
     */
    public boolean venderHerramienta(int posicion, int unidades) {
        Herramienta herramientaVendida = listaHerramientas.get(posicion);
        if (unidades > herramientaVendida.getStock()) {
            return false;
        }
        herramientaVendida.setStock(herramientaVendida.getStock() - unidades);
        herramientaVendida.setFechaUltComprra(LocalDate.now());
        return true;
    }

    /**
     * Borra la herramienta que está en la posición indicada.
     *
     * @param posicion posición de la herramienta en la lista (la misma que su fila en la tabla)
     */
    public void eliminarHerramienta(int posicion) {
        listaHerramientas.remove(posicion);
    }

    /**
     * Comprueba si el código lo usa otra herramienta distinta de la que se está modificando.
     * Es igual que {@link #existeCodigo(String)} pero sin mirar la herramienta de la posición indicada.
     *
     * @param codigo código que se quiere comprobar
     * @param posicion posición de la herramienta que se está modificando
     * @return {@code true} si otra herramienta ya tiene ese código
     */
    public boolean existeCodigoEnOtraHerramienta(String codigo, int posicion) {
        for (int i = 0; i < listaHerramientas.size(); i++) {
            if (i != posicion && listaHerramientas.get(i).getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Comprueba si alguna herramienta tiene ya ese código.
     *
     * @param codigo código que se quiere comprobar
     * @return {@code true} si el código ya existe
     */
    public boolean existeCodigo(String codigo) {
        for (Herramienta herramienta : listaHerramientas) {
            if (herramienta.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Guarda todas las herramientas en un fichero XML.
     * <p>
     * Cada herramienta se guarda en una etiqueta según su tipo ({@code HerramientaElectrica},
     * {@code HerramientaManual} o {@code HerramientaNeumatica}) con sus datos comunes y los de su tipo.
     *
     * @param fichero fichero en el que se guarda, si existe se sobrescribe
     * @throws ParserConfigurationException si no se puede crear el documento XML
     * @throws TransformerException si no se puede escribir el fichero
     */
    public void exportarXML(File fichero) throws ParserConfigurationException, TransformerException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        DOMImplementation dom = builder.getDOMImplementation();
        Document documento = dom.createDocument(null, "xml", null);

        //añado el nodo raiz
        Element raiz = documento.createElement("herramientas");
        documento.getDocumentElement().appendChild(raiz);

        Element nodoHerramienta = null;
        Element nodoDatos = null;
        Text texto = null;

        for (Herramienta herramienta : listaHerramientas) {
            //añadimos dentro de herramientas, electricas, manuales o neumaticas
            if (herramienta instanceof HerramientaElectrica) {
                nodoHerramienta = documento.createElement("HerramientaElectrica");
            } else if (herramienta instanceof HerramientaManual) {
                nodoHerramienta = documento.createElement("HerramientaManual");
            } else {
                nodoHerramienta = documento.createElement("HerramientaNeumatica");
            }
            raiz.appendChild(nodoHerramienta);

            //dentro de la etiqueta herramienta -> nombre, codigo ....
            nodoDatos = documento.createElement("nombre");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(herramienta.getNombre());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("codigo");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(herramienta.getCodigo());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("precio");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(String.valueOf(herramienta.getPrecio()));
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("stock");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(String.valueOf(herramienta.getStock()));
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("marca");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(herramienta.getMarca());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("fechaultcompra");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(herramienta.getFechaUltComprra().toString());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("observaciones");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(herramienta.getObservaciones());
            nodoDatos.appendChild(texto);

            //ponemos los campos diferentes
            if (herramienta instanceof HerramientaElectrica) {
                nodoDatos = documento.createElement("potencia");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaElectrica) herramienta).getPotencia()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("voltaje");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaElectrica) herramienta).getVoltaje()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("inalambrica");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaElectrica) herramienta).isInalambrica()));
                nodoDatos.appendChild(texto);
            } else if (herramienta instanceof HerramientaManual) {
                nodoDatos = documento.createElement("material");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(((HerramientaManual) herramienta).getMaterial());
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("peso");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaManual) herramienta).getPeso()));
                nodoDatos.appendChild(texto);
            } else {
                nodoDatos = documento.createElement("presiontrabajo");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaNeumatica) herramienta).getPresionTrabajo()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("consumoaire");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaNeumatica) herramienta).getConsumoAire()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("inalambrica");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaNeumatica) herramienta).isInalambrica()));
                nodoDatos.appendChild(texto);
            }
        }
        //guardo en fichero
        Source source = new DOMSource(documento);
        Result resultado = new StreamResult(fichero);

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.transform(source, resultado);
    }

    /**
     * Carga las herramientas de un fichero XML creado con {@link #exportarXML(File)}.
     * La lista actual se sustituye por la del fichero.
     *
     * @param fichero fichero XML que se lee
     * @throws ParserConfigurationException si no se puede crear el lector de XML
     * @throws IOException si no se puede leer el fichero
     * @throws SAXException si el fichero no es un XML válido
     */
    public void importarXML(File fichero) throws ParserConfigurationException, IOException, SAXException {
        listaHerramientas = new ArrayList<Herramienta>();
        HerramientaElectrica nuevaElectrica = null;
        HerramientaManual nuevaManual = null;
        HerramientaNeumatica nuevaNeumatica = null;

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document documento = builder.parse(fichero);

        NodeList listaElementos = documento.getElementsByTagName("*");

        for (int i = 0; i < listaElementos.getLength(); i++) {
            Element nodoHerramienta = (Element) listaElementos.item(i);

            if (nodoHerramienta.getTagName().equals("HerramientaElectrica")) {
                nuevaElectrica = new HerramientaElectrica();
                nuevaElectrica.setNombre(leerDato(nodoHerramienta, "nombre"));
                nuevaElectrica.setCodigo(leerDato(nodoHerramienta, "codigo"));
                nuevaElectrica.setPrecio(Float.parseFloat(leerDato(nodoHerramienta, "precio")));
                nuevaElectrica.setStock(Integer.parseInt(leerDato(nodoHerramienta, "stock")));
                nuevaElectrica.setMarca(leerDato(nodoHerramienta, "marca"));
                nuevaElectrica.setFechaUltComprra(LocalDate.parse(leerDato(nodoHerramienta, "fechaultcompra")));
                nuevaElectrica.setObservaciones(leerDato(nodoHerramienta, "observaciones"));
                nuevaElectrica.setPotencia(Integer.parseInt(leerDato(nodoHerramienta, "potencia")));
                nuevaElectrica.setVoltaje(Integer.parseInt(leerDato(nodoHerramienta, "voltaje")));
                nuevaElectrica.setInalambrica(Boolean.parseBoolean(leerDato(nodoHerramienta, "inalambrica")));
                listaHerramientas.add(nuevaElectrica);
            } else {
                if (nodoHerramienta.getTagName().equals("HerramientaManual")) {
                    nuevaManual = new HerramientaManual();
                    nuevaManual.setNombre(leerDato(nodoHerramienta, "nombre"));
                    nuevaManual.setCodigo(leerDato(nodoHerramienta, "codigo"));
                    nuevaManual.setPrecio(Float.parseFloat(leerDato(nodoHerramienta, "precio")));
                    nuevaManual.setStock(Integer.parseInt(leerDato(nodoHerramienta, "stock")));
                    nuevaManual.setMarca(leerDato(nodoHerramienta, "marca"));
                    nuevaManual.setFechaUltComprra(LocalDate.parse(leerDato(nodoHerramienta, "fechaultcompra")));
                    nuevaManual.setObservaciones(leerDato(nodoHerramienta, "observaciones"));
                    nuevaManual.setMaterial(leerDato(nodoHerramienta, "material"));
                    nuevaManual.setPeso(Float.parseFloat(leerDato(nodoHerramienta, "peso")));
                    listaHerramientas.add(nuevaManual);
                } else {
                    if (nodoHerramienta.getTagName().equals("HerramientaNeumatica")) {
                        nuevaNeumatica = new HerramientaNeumatica();
                        nuevaNeumatica.setNombre(leerDato(nodoHerramienta, "nombre"));
                        nuevaNeumatica.setCodigo(leerDato(nodoHerramienta, "codigo"));
                        nuevaNeumatica.setPrecio(Float.parseFloat(leerDato(nodoHerramienta, "precio")));
                        nuevaNeumatica.setStock(Integer.parseInt(leerDato(nodoHerramienta, "stock")));
                        nuevaNeumatica.setMarca(leerDato(nodoHerramienta, "marca"));
                        nuevaNeumatica.setFechaUltComprra(LocalDate.parse(leerDato(nodoHerramienta, "fechaultcompra")));
                        nuevaNeumatica.setObservaciones(leerDato(nodoHerramienta, "observaciones"));
                        nuevaNeumatica.setPresionTrabajo(Float.parseFloat(leerDato(nodoHerramienta, "presiontrabajo")));
                        nuevaNeumatica.setConsumoAire(Float.parseFloat(leerDato(nodoHerramienta, "consumoaire")));
                        nuevaNeumatica.setInalambrica(Boolean.parseBoolean(leerDato(nodoHerramienta, "inalambrica")));
                        listaHerramientas.add(nuevaNeumatica);
                    }
                }
            }

        }
    }

    /**
     * Devuelve el texto de una etiqueta que está dentro de la herramienta,
     * por ejemplo {@code <nombre>Taladro</nombre>} devuelve "Taladro".
     * Si la etiqueta no existe (por ejemplo un XML antiguo sin observaciones) devuelve un texto vacío.
     *
     * @param nodoHerramienta elemento XML de la herramienta
     * @param etiqueta nombre de la etiqueta que se busca
     * @return el texto de la etiqueta, o un texto vacío si no existe
     */
    private String leerDato(Element nodoHerramienta, String etiqueta) {
        if (nodoHerramienta.getElementsByTagName(etiqueta).getLength() == 0) {
            return "";
        }
        return nodoHerramienta.getElementsByTagName(etiqueta).item(0).getTextContent();
    }
}
