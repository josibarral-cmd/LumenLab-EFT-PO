package cl.duoc.lumenlab.datos;

import cl.duoc.lumenlab.modelo.EstadoOrden;
import cl.duoc.lumenlab.modelo.Orden;
import cl.duoc.lumenlab.modelo.Orden3D;
import cl.duoc.lumenlab.modelo.OrdenLaser;
import cl.duoc.lumenlab.modelo.Organizacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrdenDaoMySQL implements OrdenDAO {
    private static final String CAMPOS = "SELECT o.codigo, o.id_organizacion, g.nombre, g.contacto, "
        + "o.tipo, o.descripcion, o.estado, o.gramos, o.horas, o.centimetros, o.espesor "
        + "FROM orden o JOIN organizacion g ON g.id = o.id_organizacion ";

    @Override
    public List<Orden> listar() {
        List<Orden> resultado = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(CAMPOS + "ORDER BY o.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) resultado.add(mapear(rs));
            return resultado;
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible listar las órdenes.", ex);
        }
    }

    @Override
    public Orden buscar(String codigo) {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(CAMPOS + "WHERE o.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible buscar la orden.", ex);
        }
    }

    @Override
    public void insertar(Orden orden) {
        String sql = "INSERT INTO orden(codigo, id_organizacion, tipo, descripcion, estado, "
                   + "gramos, horas, centimetros, espesor) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ponerDatos(ps, orden);
            if (ps.executeUpdate() != 1) throw new SQLException("No se insertó la orden.");
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible registrar la orden (revisa el código y la conexión).", ex);
        }
    }

    @Override
    public void actualizar(Orden orden) {
        String sql = "UPDATE orden SET id_organizacion=?, tipo=?, descripcion=?, estado=?, "
                   + "gramos=?, horas=?, centimetros=?, espesor=? WHERE codigo=?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ponerDatosActualizacion(ps, orden);
            ps.setString(9, orden.getCodigo());
            if (ps.executeUpdate() != 1) throw new SQLException("La orden no existe o no se modificó.");
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible actualizar la orden.", ex);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM orden WHERE codigo=?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) throw new SQLException("No se encontró la orden.");
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible eliminar la orden.", ex);
        }
    }

    private Orden mapear(ResultSet rs) throws SQLException {
        Organizacion org = new Organizacion(rs.getInt("id_organizacion"),
                                          rs.getString("nombre"), rs.getString("contacto"));
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        if ("IMPRESION_3D".equals(rs.getString("tipo"))) {
            return new Orden3D(codigo, org, descripcion, estado,
                               rs.getDouble("gramos"), rs.getInt("horas"));
        }
        if ("CORTE_LASER".equals(rs.getString("tipo"))) {
            return new OrdenLaser(codigo, org, descripcion, estado,
                                  rs.getDouble("centimetros"), rs.getDouble("espesor"));
        }
        throw new SQLException("Tipo no reconocido en la base de datos.");
    }

    private void ponerDatos(PreparedStatement ps, Orden orden) throws SQLException {
        ps.setString(1, orden.getCodigo());
        ps.setInt(2, orden.getOrganizacion().getId());
        ps.setString(3, tipoBD(orden));
        ps.setString(4, orden.getDescripcion());
        ps.setString(5, orden.getEstado().name());
        ponerCamposTipo(ps, 6, orden);
    }

    private void ponerDatosActualizacion(PreparedStatement ps, Orden orden) throws SQLException {
        ps.setInt(1, orden.getOrganizacion().getId());
        ps.setString(2, tipoBD(orden));
        ps.setString(3, orden.getDescripcion());
        ps.setString(4, orden.getEstado().name());
        ponerCamposTipo(ps, 5, orden);
    }

    private String tipoBD(Orden orden) {
        if (orden instanceof Orden3D) return "IMPRESION_3D";
        if (orden instanceof OrdenLaser) return "CORTE_LASER";
        throw new IllegalArgumentException("Tipo de orden no reconocido.");
    }

    private void ponerCamposTipo(PreparedStatement ps, int primera, Orden orden) throws SQLException {
        if (orden instanceof Orden3D o) {
            ps.setDouble(primera, o.getGramos());
            ps.setInt(primera + 1, o.getHoras());
            ps.setNull(primera + 2, Types.DECIMAL);
            ps.setNull(primera + 3, Types.DECIMAL);
        } else if (orden instanceof OrdenLaser o) {
            ps.setNull(primera, Types.DECIMAL);
            ps.setNull(primera + 1, Types.INTEGER);
            ps.setDouble(primera + 2, o.getCentimetros());
            ps.setDouble(primera + 3, o.getEspesor());
        } else {
            throw new IllegalArgumentException("La orden debe ser 3D o láser.");
        }
    }
}
