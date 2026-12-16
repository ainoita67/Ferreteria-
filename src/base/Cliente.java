package base;

import java.time.LocalDate;

//se parece a la tabla cliente; el nif es null cuando el cliente no lo ha dado
public class Cliente {
    private int id;
    private String nif;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String email;
    private String direccion;
    private boolean socio;
    private LocalDate fechaAlta;
    private boolean activo;

    //no lleva id porque lo pone la base de datos al guardarlo
    public Cliente(String nif, String nombre, String apellidos, String telefono, String email,
                   String direccion, boolean socio, LocalDate fechaAlta, boolean activo) {
        this.nif = nif;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.socio = socio;
        this.fechaAlta = fechaAlta;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public boolean isSocio() {
        return socio;
    }

    public void setSocio(boolean socio) {
        this.socio = socio;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    //texto que se verá en el combo de clientes de las ventas; si no está activo se avisa entre paréntesis
    @Override
    public String toString() {
        String texto = nombre;
        //los apellidos son opcionales: pueden ser null o estar vacíos
        if (apellidos != null && !apellidos.isEmpty()) {
            texto = texto + " " + apellidos;
        }
        if (!activo) {
            texto = texto + " (no activo)";
        }
        return texto;
    }
}
