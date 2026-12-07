package veterinaria.bd;

import java.sql.Connection;

import java.sql.DriverManager;

import java.sql.SQLException;

public final class ConexionBD {

    private static final String URL
            = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=VeterinariaUAM;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    private static final String USUARIO
            = "veterinaria_app";

    private static final String CLAVE
            = "VetUAM#2026!";

    private ConexionBD() {

    }

    public static Connection conectar()
            throws SQLException {

        return DriverManager.getConnection(
                URL,
                USUARIO,
                CLAVE
        );

    }

}
