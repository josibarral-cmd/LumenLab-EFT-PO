package cl.duoc.lumenlab.datos;

import cl.duoc.lumenlab.modelo.Organizacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrganizacionDaoMySQL implements OrganizacionDAO {
    @Override
    public List<Organizacion> listar() {
        List<Organizacion> resultado = new ArrayList<>();
        String sql = "SELECT id, nombre, contacto FROM organizacion ORDER BY nombre";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new Organizacion(rs.getInt("id"), rs.getString("nombre"),
                                               rs.getString("contacto")));
            }
            return resultado;
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible cargar las organizaciones.", ex);
        }
    }

    @Override
    public Organizacion insertar(Organizacion organizacion) {
        String sql = "INSERT INTO organizacion(nombre, contacto) VALUES(?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, organizacion.getNombre());
            ps.setString(2, organizacion.getContacto());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se agregó ninguna organización.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("La base no devolvió el ID generado.");
                organizacion.setId(claves.getInt(1));
            }
            return organizacion;
        } catch (SQLException ex) {
            throw new PersistenciaException("No fue posible registrar la organización; revisa sus datos.", ex);
        }
    }
}
