package veterinaria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import veterinaria.Cliente;
import veterinaria.bd.ConexionBD;

public class ClienteDAO {

    public ArrayList<Cliente> listar() {

        ArrayList<Cliente> clientes
                = new ArrayList<Cliente>();

        String sql
                = "SELECT Identificacion, "
                + "Nombre, Telefono "
                + "FROM dbo.Clientes "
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

                Cliente cliente
                        = new Cliente(
                                resultado.getString(
                                        "Identificacion"
                                ),
                                resultado.getString(
                                        "Nombre"
                                ),
                                resultado.getString(
                                        "Telefono"
                                )
                        );

                clientes.add(cliente);
            }

        } catch (Exception ex) {

            System.out.println(
                    "Error al listar clientes: "
                    + ex.getMessage()
            );
        }

        return clientes;
    }

    public boolean insertar(
            Cliente cliente
    ) {

        String sql
                = "INSERT INTO dbo.Clientes "
                + "(Identificacion, Nombre, Telefono) "
                + "VALUES (?, ?, ?)";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    cliente.getIdentificacion()
            );

            sentencia.setString(
                    2,
                    cliente.getNombre()
            );

            sentencia.setString(
                    3,
                    cliente.getTelefono()
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al insertar cliente: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean actualizar(
            String identificacionOriginal,
            Cliente cliente
    ) {

        String sql
                = "UPDATE dbo.Clientes "
                + "SET Identificacion = ?, "
                + "Nombre = ?, "
                + "Telefono = ? "
                + "WHERE Identificacion = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    cliente.getIdentificacion()
            );

            sentencia.setString(
                    2,
                    cliente.getNombre()
            );

            sentencia.setString(
                    3,
                    cliente.getTelefono()
            );

            sentencia.setString(
                    4,
                    identificacionOriginal
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al actualizar cliente: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean eliminar(
            String identificacion
    ) {

        String sql
                = "DELETE FROM dbo.Clientes "
                + "WHERE Identificacion = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    identificacion
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al eliminar cliente: "
                    + ex.getMessage()
            );

            return false;
        }
    }
}