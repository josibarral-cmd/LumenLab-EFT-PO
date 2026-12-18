package cl.duoc.lumenlab.modelo;

import java.util.regex.Pattern;

public abstract class Orden implements Cotizable {
    private static final Pattern FORMATO = Pattern.compile("ORD-[0-9]{4}");
    private final String codigo;
    private Organizacion organizacion;
    private String descripcion;
    private EstadoOrden estado;

    protected Orden(String codigo, Organizacion organizacion, String descripcion, EstadoOrden estado) {
        if (codigo == null || !FORMATO.matcher(codigo).matches()) {
            throw new ValidacionException("El código debe tener el formato ORD-0001.");
        }
        this.codigo = codigo; // No existe setCodigo(): es inmutable.
        setOrganizacion(organizacion);
        setDescripcion(descripcion);
        setEstado(estado);
    }

    public String getCodigo() { return codigo; }
    public Organizacion getOrganizacion() { return organizacion; }
    public String getDescripcion() { return descripcion; }
    public EstadoOrden getEstado() { return estado; }

    public void setOrganizacion(Organizacion organizacion) {
        if (organizacion == null) throw new ValidacionException("Selecciona una organización.");
        this.organizacion = organizacion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionException("La descripción es obligatoria.");
        }
        this.descripcion = descripcion.trim();
    }

    public void setEstado(EstadoOrden estado) {
        if (estado == null) throw new ValidacionException("Selecciona un estado.");
        this.estado = estado;
    }

    public abstract String getTipo();
    public abstract String getDetalle();
}
