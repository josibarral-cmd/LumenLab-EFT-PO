package cl.duoc.lumenlab.modelo;

public class Orden3D extends Orden {
    private double gramos;
    private int horas;

    public Orden3D(String codigo, Organizacion organizacion, String descripcion,
                   EstadoOrden estado, double gramos, int horas) {
        super(codigo, organizacion, descripcion, estado);
        setGramos(gramos);
        setHoras(horas);
    }

    public double getGramos() { return gramos; }
    public int getHoras() { return horas; }
    public void setGramos(double gramos) {
        if (!Double.isFinite(gramos) || gramos < 1 || gramos > 5000) {
            throw new ValidacionException("Los gramos deben estar entre 1 y 5000.");
        }
        this.gramos = gramos;
    }
    public void setHoras(int horas) {
        if (horas < 1 || horas > 500) {
            throw new ValidacionException("Las horas deben estar entre 1 y 500.");
        }
        this.horas = horas;
    }
    @Override
    public double calcularCosto() { return gramos * 120 + horas * 2500; }
    @Override
    public String getTipo() { return "Impresión 3D"; }
    @Override
    public String getDetalle() { return gramos + " g, " + horas + " horas"; }
}
