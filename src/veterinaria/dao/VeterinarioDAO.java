package veterinaria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import veterinaria.Veterinario;
import veterinaria.bd.ConexionBD;

public class VeterinarioDAO {

    public ArrayList<Veterinario> listar() {

        ArrayList<Veterinario> veterinarios
                = new ArrayList<Veterinario>();

        String sql
                = "SELECT Codigo, Nombre, Especialidad "
                + "FROM dbo.Veterinarios "
                + "ORDER BY Nombre";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql);

                ResultSet resultado
                        = sentencia.executeQuery()
        ) {

            while (resultado.next()) {

                Veterinario veterinario
                        = new Veterinario(
                                resultado.getString(
                                        "Codigo"
                                ),
                                resultado.getString(
                                        "Especialidad"
                                ),
                                resultado.getString(
                                        "Nombre"
                                )
                        );

                veterinarios.add(veterinario);
            }

        } catch (Exception ex) {

            System.out.println(
                    "Error al listar veterinarios: "
                    + ex.getMessage()
            );
        }

        return veterinarios;
    }

    public boolean insertar(
            Veterinario veterinario
    ) {

        String sql
                = "INSERT INTO dbo.Veterinarios "
                + "(Codigo, Nombre, Especialidad) "
                + "VALUES (?, ?, ?)";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    veterinario.getCodigo()
            );

            sentencia.setString(
                    2,
                    veterinario.getNombre()
            );

            sentencia.setString(
                    3,
                    veterinario.getEspecialidad()
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al insertar veterinario: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean actualizar(
            String codigoOriginal,
            Veterinario veterinario
    ) {

        String sql
                = "UPDATE dbo.Veterinarios "
                + "SET Codigo = ?, "
                + "Nombre = ?, "
                + "Especialidad = ? "
                + "WHERE Codigo = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    veterinario.getCodigo()
            );

            sentencia.setString(
                    2,
                    veterinario.getNombre()
            );

            sentencia.setString(
                    3,
                    veterinario.getEspecialidad()
            );

            sentencia.setString(
                    4,
                    codigoOriginal
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al actualizar veterinario: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean eliminar(
            String codigo
    ) {

        String sql
                = "DELETE FROM dbo.Veterinarios "
                + "WHERE Codigo = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(1, codigo);

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al eliminar veterinario: "
                    + ex.getMessage()
            );

            return false;
        }
    }
}