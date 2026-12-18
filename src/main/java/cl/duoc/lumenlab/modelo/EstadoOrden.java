package cl.duoc.lumenlab.modelo;

public enum EstadoOrden {
    RECIBIDA("Recibida"),
    EN_PRODUCCION("En producción"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) { this.etiqueta = etiqueta; }

    public EstadoOrden siguiente() {
        return switch (this) {
            case RECIBIDA -> EN_PRODUCCION;
            case EN_PRODUCCION -> FINALIZADA;
            case FINALIZADA -> FINALIZADA;
        };
    }

    @Override
    public String toString() { return etiqueta; }
}
