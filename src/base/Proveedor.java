package base;

public class Proveedor {
    private int id;
    private String cif;
    private String nombre;
    private String email;
    private boolean activo;

    public Proveedor(int id, String cif, String nombre, String email, boolean activo) {
        this.id = id;
        this.cif = cif;
        this.nombre = nombre;
        this.email = email;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCif() {
        return cif;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    //texto que se ve en el combo de proveedores; si no está activo se avisa entre paréntesis
    @Override
    public String toString() {
        if (!activo) {
            return nombre + " (no activo)";
        }
        return nombre;
    }
}
