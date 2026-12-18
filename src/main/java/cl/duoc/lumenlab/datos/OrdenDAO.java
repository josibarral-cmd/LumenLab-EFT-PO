package cl.duoc.lumenlab.datos;

import cl.duoc.lumenlab.modelo.Orden;
import java.util.List;

public interface OrdenDAO {
    List<Orden> listar();
    Orden buscar(String codigo);
    void insertar(Orden orden);
    void actualizar(Orden orden);
    void eliminar(String codigo);
}
