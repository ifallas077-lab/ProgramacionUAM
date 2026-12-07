package veterinaria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import veterinaria.Cliente;
import veterinaria.Consulta;
import veterinaria.Mascota;
import veterinaria.Veterinario;
import veterinaria.bd.ConexionBD;
import veterinaria.modelobd.ConsultaBD;

public class ConsultaDAO {

    public ArrayList<ConsultaBD> listar() {

        ArrayList<ConsultaBD> consultas
                = new ArrayList<ConsultaBD>();

        String sql
                = "SELECT "
                + "q.IdConsulta, "
                + "q.Fecha, "
                + "q.Motivo, "
                + "q.IdMascota, "
                + "q.Costo, "
                + "m.Nombre AS NombreMascota, "
                + "m.Especie, "
                + "m.Edad, "
                + "m.Peso, "
                + "c.Identificacion, "
                + "c.Nombre AS NombreCliente, "
                + "c.Telefono, "
                + "v.Codigo, "
                + "v.Nombre AS NombreVeterinario, "
                + "v.Especialidad "
                + "FROM dbo.Consultas q "
                + "INNER JOIN dbo.Mascotas m "
                + "ON m.IdMascota = q.IdMascota "
                + "INNER JOIN dbo.Clientes c "
                + "ON c.Identificacion "
                + "= m.IdentificacionCliente "
                + "INNER JOIN dbo.Veterinarios v "
                + "ON v.Codigo "
                + "= q.CodigoVeterinario "
                + "ORDER BY q.IdConsulta DESC";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql);

                ResultSet resultado
                        = sentencia.executeQuery()
        ) {

            while (resultado.next()) {

                Cliente duenio
                        = new Cliente(
                                resultado.getString(
                                        "Identificacion"
                                ),
                                resultado.getString(
                                        "NombreCliente"
                                ),
                                resultado.getString(
                                        "Telefono"
                                )
                        );

                Mascota mascota
                        = new Mascota(
                                resultado.getString(
                                        "NombreMascota"
                                ),
                                resultado.getString(
                                        "Especie"
                                ),
                                resultado.getInt(
                                        "Edad"
                                ),
                                resultado.getDouble(
                                        "Peso"
                                ),
                                duenio
                        );

                Veterinario veterinario
                        = new Veterinario(
                                resultado.getString(
                                        "Codigo"
                                ),
                                resultado.getString(
                                        "NombreVeterinario"
                                ),
                                resultado.getString(
                                        "Especialidad"
                                )
                        );

                Consulta consulta
                        = new Consulta(
                                resultado.getString(
                                        "Fecha"
                                ),
                                resultado.getString(
                                        "Motivo"
                                ),
                                mascota,
                                resultado.getDouble(
                                        "Costo"
                                ),
                                veterinario
                        );

                ConsultaBD registro
                        = new ConsultaBD(
                                resultado.getInt(
                                        "IdConsulta"
                                ),
                                resultado.getInt(
                                        "IdMascota"
                                ),
                                consulta
                        );

                consultas.add(registro);
            }

        } catch (Exception ex) {

            System.out.println(
                    "Error al listar consultas: "
                    + ex.getMessage()
            );
        }

        return consultas;
    }

    public boolean insertar(
            Consulta consulta,
            int idMascota
    ) {

        String sql
                = "INSERT INTO dbo.Consultas "
                + "(Fecha, Motivo, IdMascota, "
                + "CodigoVeterinario, Costo) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    consulta.getFecha()
            );

            sentencia.setString(
                    2,
                    consulta.getMotivo()
            );

            sentencia.setInt(
                    3,
                    idMascota
            );

            sentencia.setString(
                    4,
                    consulta.getVeterinario()
                            .getCodigo()
            );

            sentencia.setDouble(
                    5,
                    consulta.getCosto()
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al insertar consulta: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean actualizar(
            int idConsulta,
            Consulta consulta,
            int idMascota
    ) {

        String sql
                = "UPDATE dbo.Consultas "
                + "SET Fecha = ?, "
                + "Motivo = ?, "
                + "IdMascota = ?, "
                + "CodigoVeterinario = ?, "
                + "Costo = ? "
                + "WHERE IdConsulta = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    consulta.getFecha()
            );

            sentencia.setString(
                    2,
                    consulta.getMotivo()
            );

            sentencia.setInt(
                    3,
                    idMascota
            );

            sentencia.setString(
                    4,
                    consulta.getVeterinario()
                            .getCodigo()
            );

            sentencia.setDouble(
                    5,
                    consulta.getCosto()
            );

            sentencia.setInt(
                    6,
                    idConsulta
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al actualizar consulta: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean eliminar(
            int idConsulta
    ) {

        String sql
                = "DELETE FROM dbo.Consultas "
                + "WHERE IdConsulta = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setInt(
                    1,
                    idConsulta
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al eliminar consulta: "
                    + ex.getMessage()
            );

            return false;
        }
    }
}