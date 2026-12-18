package cl.duoc.lumenlab.modelo;

public class OrdenLaser extends Orden {
    private double centimetros;
    private double espesor;

    public OrdenLaser(String codigo, Organizacion organizacion, String descripcion,
                      EstadoOrden estado, double centimetros, double espesor) {
        super(codigo, organizacion, descripcion, estado);
        setCentimetros(centimetros);
        setEspesor(espesor);
    }

    public double getCentimetros() { return centimetros; }
    public double getEspesor() { return espesor; }
    public void setCentimetros(double centimetros) {
        if (!Double.isFinite(centimetros) || centimetros < 1 || centimetros > 20000) {
            throw new ValidacionException("Los centímetros de corte deben estar entre 1 y 20000.");
        }
        this.centimetros = centimetros;
    }
    public void setEspesor(double espesor) {
        if (!Double.isFinite(espesor) || espesor < 0.5 || espesor > 30) {
            throw new ValidacionException("El espesor debe estar entre 0,5 y 30 mm.");
        }
        this.espesor = espesor;
    }
    @Override
    public double calcularCosto() { return centimetros * 85 + espesor * 1800; }
    @Override
    public String getTipo() { return "Corte láser"; }
    @Override
    public String getDetalle() { return centimetros + " cm, " + espesor + " mm"; }
}
