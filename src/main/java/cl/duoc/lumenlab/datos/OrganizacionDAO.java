package cl.duoc.lumenlab.datos;

import cl.duoc.lumenlab.modelo.Organizacion;
import java.util.List;

public interface OrganizacionDAO {
    List<Organizacion> listar();
    Organizacion insertar(Organizacion organizacion);
}
