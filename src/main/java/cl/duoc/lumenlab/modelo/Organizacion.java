package cl.duoc.lumenlab.modelo;

public class Organizacion {
    private int id;
    private String nombre;
    private String contacto;

    public Organizacion(int id, String nombre, String contacto) {
        this.id = id;
        setNombre(nombre);
        setContacto(contacto);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public String getContacto() { return contacto; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("La organización debe tener un nombre.");
        }
        this.nombre = nombre.trim();
    }

    public void setContacto(String contacto) {
        if (contacto == null || contacto.isBlank()) {
            throw new ValidacionException("Debes escribir un contacto para la organización.");
        }
        this.contacto = contacto.trim();
    }

    @Override
    public String toString() { return nombre; }
}
