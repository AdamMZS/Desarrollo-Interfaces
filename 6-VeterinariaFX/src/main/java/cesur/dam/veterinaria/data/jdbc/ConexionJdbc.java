package cesur.dam.veterinaria.data.jdbc;

import cesur.dam.veterinaria.data.Configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre conexiones JDBC con los datos de config.properties. */
public final class ConexionJdbc {

    private ConexionJdbc() {
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                Configuracion.get("db.url"), Configuracion.get("db.usuario"), Configuracion.get("db.password"));
    }
}
