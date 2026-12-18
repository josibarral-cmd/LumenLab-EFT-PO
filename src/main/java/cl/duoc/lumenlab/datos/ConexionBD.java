package cl.duoc.lumenlab.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private ConexionBD() { }

    // Configuración de práctica de XAMPP (adaptar puerto y contraseña localmente).
    private static final String URL = "jdbc:mysql://localhost:3306/lumenlab?useUnicode=true&characterEncoding=utf8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
