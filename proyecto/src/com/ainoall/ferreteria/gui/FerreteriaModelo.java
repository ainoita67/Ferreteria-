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

public class FerreteriaModelo {

    private ArrayList<Herramienta> listaHerramientas;

    public FerreteriaModelo() {
        listaHerramientas = new ArrayList<>();
    }

    public ArrayList<Herramienta> obtenerHerramientas() {
        return listaHerramientas;
    }

    public void altaHerramientaElectrica(String nombre, String codigo, float precio, int stock, String marca, LocalDate fechaUltCompra, String observaciones, int potencia, int voltaje, boolean inalambrica) {
        HerramientaElectrica nuevaElectrica = new HerramientaElectrica(nombre, codigo, precio, stock, marca, potencia, voltaje, inalambrica);
        nuevaElectrica.setFechaUltComprra(fechaUltCompra);
        nuevaElectrica.setObservaciones(observaciones);
        listaHerramientas.add(nuevaElectrica);
    }

    public void altaHerramientaManual(String nombre, String codigo, float precio,
                                      int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                      String material, float peso) {
        HerramientaManual nuevaManual = new HerramientaManual(nombre, codigo, precio, stock, marca, material, peso);
        nuevaManual.setFechaUltComprra(fechaUltCompra);
        nuevaManual.setObservaciones(observaciones);
        listaHerramientas.add(nuevaManual);
    }

    public void altaHerramientaNeumatica(String nombre, String codigo, float precio,
                                         int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                         float presionTrabajo, float consumoAire, boolean inalambrica) {
        HerramientaNeumatica nuevaNeumatica = new HerramientaNeumatica(nombre, codigo, precio, stock, marca, presionTrabajo, consumoAire, inalambrica);
        nuevaNeumatica.setFechaUltComprra(fechaUltCompra);
        nuevaNeumatica.setObservaciones(observaciones);
        listaHerramientas.add(nuevaNeumatica);
    }

    //cambia la herramienta que esta en la posicion indicada por una nueva con los datos modificados
    public void modificarHerramientaElectrica(int posicion, String nombre, String codigo, float precio, int stock, String marca, LocalDate fechaUltCompra, String observaciones, int potencia, int voltaje, boolean inalambrica) {
        HerramientaElectrica electricaModificada = new HerramientaElectrica(nombre, codigo, precio, stock, marca, potencia, voltaje, inalambrica);
        electricaModificada.setFechaUltComprra(fechaUltCompra);
        electricaModificada.setObservaciones(observaciones);
        listaHerramientas.set(posicion, electricaModificada);
    }

    public void modificarHerramientaManual(int posicion, String nombre, String codigo, float precio,
                                           int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                           String material, float peso) {
        HerramientaManual manualModificada = new HerramientaManual(nombre, codigo, precio, stock, marca, material, peso);
        manualModificada.setFechaUltComprra(fechaUltCompra);
        manualModificada.setObservaciones(observaciones);
        listaHerramientas.set(posicion, manualModificada);
    }

    public void modificarHerramientaNeumatica(int posicion, String nombre, String codigo, float precio,
                                              int stock, String marca, LocalDate fechaUltCompra, String observaciones,
                                              float presionTrabajo, float consumoAire, boolean inalambrica) {
        HerramientaNeumatica neumaticaModificada = new HerramientaNeumatica(nombre, codigo, precio, stock, marca, presionTrabajo, consumoAire, inalambrica);
        neumaticaModificada.setFechaUltComprra(fechaUltCompra);
        neumaticaModificada.setObservaciones(observaciones);
        listaHerramientas.set(posicion, neumaticaModificada);
    }

    //resta las unidades vendidas del stock y pone la fecha de hoy como ultima compra
    //devuelve false si no hay stock suficiente y entonces no cambia nada
    public boolean venderHerramienta(int posicion, int unidades) {
        Herramienta herramientaVendida = listaHerramientas.get(posicion);
        if (unidades > herramientaVendida.getStock()) {
            return false;
        }
        herramientaVendida.setStock(herramientaVendida.getStock() - unidades);
        herramientaVendida.setFechaUltComprra(LocalDate.now());
        return true;
    }

    //borra la herramienta que esta en la posicion indicada
    public void eliminarHerramienta(int posicion) {
        listaHerramientas.remove(posicion);
    }

    //igual que existeCodigo pero sin mirar la herramienta que estamos modificando
    public boolean existeCodigoEnOtraHerramienta(String codigo, int posicion) {
        for (int i = 0; i < listaHerramientas.size(); i++) {
            if (i != posicion && listaHerramientas.get(i).getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    public boolean existeCodigo(String codigo) {
        for (Herramienta unaHerramienta : listaHerramientas) {
            if (unaHerramienta.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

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

        for (Herramienta unaHerramienta : listaHerramientas) {
            //añadimos dentro de herramientas, electricas, manuales o neumaticas
            if (unaHerramienta instanceof HerramientaElectrica) {
                nodoHerramienta = documento.createElement("HerramientaElectrica");
            } else if (unaHerramienta instanceof HerramientaManual) {
                nodoHerramienta = documento.createElement("HerramientaManual");
            } else {
                nodoHerramienta = documento.createElement("HerramientaNeumatica");
            }
            raiz.appendChild(nodoHerramienta);

            //dentro de la etiqueta herramienta -> nombre, codigo ....
            nodoDatos = documento.createElement("nombre");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(unaHerramienta.getNombre());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("codigo");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(unaHerramienta.getCodigo());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("precio");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(String.valueOf(unaHerramienta.getPrecio()));
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("stock");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(String.valueOf(unaHerramienta.getStock()));
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("marca");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(unaHerramienta.getMarca());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("fechaultcompra");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(unaHerramienta.getFechaUltComprra().toString());
            nodoDatos.appendChild(texto);

            nodoDatos = documento.createElement("observaciones");
            nodoHerramienta.appendChild(nodoDatos);
            texto = documento.createTextNode(unaHerramienta.getObservaciones());
            nodoDatos.appendChild(texto);

            //ponemos los campos diferentes
            if (unaHerramienta instanceof HerramientaElectrica) {
                nodoDatos = documento.createElement("potencia");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaElectrica) unaHerramienta).getPotencia()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("voltaje");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaElectrica) unaHerramienta).getVoltaje()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("inalambrica");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaElectrica) unaHerramienta).isInalambrica()));
                nodoDatos.appendChild(texto);
            } else if (unaHerramienta instanceof HerramientaManual) {
                nodoDatos = documento.createElement("material");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(((HerramientaManual) unaHerramienta).getMaterial());
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("peso");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaManual) unaHerramienta).getPeso()));
                nodoDatos.appendChild(texto);
            } else {
                nodoDatos = documento.createElement("presiontrabajo");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaNeumatica) unaHerramienta).getPresionTrabajo()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("consumoaire");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaNeumatica) unaHerramienta).getConsumoAire()));
                nodoDatos.appendChild(texto);

                nodoDatos = documento.createElement("inalambrica");
                nodoHerramienta.appendChild(nodoDatos);
                texto = documento.createTextNode(String.valueOf(((HerramientaNeumatica) unaHerramienta).isInalambrica()));
                nodoDatos.appendChild(texto);
            }
        }
        //guardo en fichero
        Source source = new DOMSource(documento);
        Result resultado = new StreamResult(fichero);

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.transform(source, resultado);
    }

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

    //devuelve el texto de la etiqueta que esta dentro de la herramienta, por ejemplo <nombre>Taladro</nombre> -> "Taladro"
    //si la etiqueta no existe (por ejemplo un xml antiguo sin observaciones) devuelve un texto vacio
    private String leerDato(Element nodoHerramienta, String etiqueta) {
        if (nodoHerramienta.getElementsByTagName(etiqueta).getLength() == 0) {
            return "";
        }
        return nodoHerramienta.getElementsByTagName(etiqueta).item(0).getTextContent();
    }
}
