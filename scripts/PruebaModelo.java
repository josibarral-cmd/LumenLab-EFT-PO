import cl.duoc.lumenlab.modelo.*;

public class PruebaModelo {
    public static void main(String[] args) {
        Organizacion org = new Organizacion(1, "Centro Ficticio", "contacto@ejemplo.invalid");
        Orden a = new Orden3D("ORD-0001", org, "Prototipo", EstadoOrden.RECIBIDA, 100, 3);
        Orden b = new OrdenLaser("ORD-0002", org, "Panel", EstadoOrden.RECIBIDA, 200, 2);
        if (a.calcularCosto() != 19500.0) throw new AssertionError("Costo 3D incorrecto");
        if (b.calcularCosto() != 20600.0) throw new AssertionError("Costo láser incorrecto");
        if (!a.getCodigo().equals("ORD-0001")) throw new AssertionError("Código incorrecto");
        try {
            new Orden3D("MAL", org, "Prototipo", EstadoOrden.RECIBIDA, 100, 3);
            throw new AssertionError("Falta validar el formato");
        } catch (ValidacionException esperada) {
            System.out.println("Validación de formato: OK");
        }
        System.out.println("Polimorfismo y cálculos: OK");
        System.out.println("PRUEBA DE MODELO: OK");
    }
}
