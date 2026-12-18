package cl.duoc.lumenlab.repositorio;

import cl.duoc.lumenlab.datos.OrdenDAO;
import cl.duoc.lumenlab.datos.OrganizacionDAO;
import cl.duoc.lumenlab.modelo.EstadoOrden;
import cl.duoc.lumenlab.modelo.Orden;
import cl.duoc.lumenlab.modelo.Organizacion;
import cl.duoc.lumenlab.modelo.ValidacionException;
import java.util.List;

public class OrdenRepository {
    private final OrdenDAO ordenDao;
    private final OrganizacionDAO organizacionDao;

    public OrdenRepository(OrdenDAO ordenDao, OrganizacionDAO organizacionDao) {
        this.ordenDao = ordenDao;
        this.organizacionDao = organizacionDao;
    }

    public List<Orden> listar() { return ordenDao.listar(); }
    public List<Organizacion> listarOrganizaciones() { return organizacionDao.listar(); }

    public Organizacion nuevaOrganizacion(String nombre, String contacto) {
        return organizacionDao.insertar(new Organizacion(0, nombre, contacto));
    }

    public boolean existe(String codigo) { return ordenDao.buscar(codigo) != null; }

    public void registrar(Orden orden) {
        if (orden.getEstado() != EstadoOrden.RECIBIDA) {
            throw new ValidacionException("Una orden nueva debe iniciar en Recibida.");
        }
        if (existe(orden.getCodigo())) {
            throw new ValidacionException("Ya existe una orden con ese código.");
        }
        ordenDao.insertar(orden);
    }

    // Variante de práctica R1: solo se avanza un estado cada vez.
    public void actualizar(Orden orden) {
        Orden anterior = ordenDao.buscar(orden.getCodigo());
        if (anterior == null) throw new ValidacionException("La orden ya no existe.");
        if (anterior.getEstado() == EstadoOrden.FINALIZADA) {
            throw new ValidacionException("Una orden finalizada no se puede editar.");
        }
        if (orden.getEstado() != anterior.getEstado() &&
            orden.getEstado() != anterior.getEstado().siguiente()) {
            throw new ValidacionException("Solo puedes avanzar al estado siguiente.");
        }
        ordenDao.actualizar(orden);
    }

    public void eliminar(String codigo) {
        Orden anterior = ordenDao.buscar(codigo);
        if (anterior == null) throw new ValidacionException("La orden ya no existe.");
        if (anterior.getEstado() == EstadoOrden.FINALIZADA) {
            throw new ValidacionException("Una orden finalizada no se puede eliminar.");
        }
        ordenDao.eliminar(codigo);
    }
}
