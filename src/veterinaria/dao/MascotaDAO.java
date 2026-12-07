package veterinaria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import veterinaria.Cliente;
import veterinaria.Mascota;
import veterinaria.bd.ConexionBD;
import veterinaria.modelobd.MascotaBD;

public class MascotaDAO {

    public ArrayList<MascotaBD> listar() {

        ArrayList<MascotaBD> mascotas
                = new ArrayList<MascotaBD>();

        String sql
                = "SELECT "
                + "m.IdMascota, "
                + "m.Nombre AS NombreMascota, "
                + "m.Especie, "
                + "m.Edad, "
                + "m.Peso, "
                + "c.Identificacion, "
                + "c.Nombre AS NombreCliente, "
                + "c.Telefono "
                + "FROM dbo.Mascotas m "
                + "INNER JOIN dbo.Clientes c "
                + "ON c.Identificacion "
                + "= m.IdentificacionCliente "
                + "ORDER BY m.Nombre";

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

                MascotaBD registro
                        = new MascotaBD(
                                resultado.getInt(
                                        "IdMascota"
                                ),
                                mascota
                        );

                mascotas.add(registro);
            }

        } catch (Exception ex) {

            System.out.println(
                    "Error al listar mascotas: "
                    + ex.getMessage()
            );
        }

        return mascotas;
    }

    public boolean insertar(
            Mascota mascota
    ) {

        String sql
                = "INSERT INTO dbo.Mascotas "
                + "(Nombre, Especie, Edad, Peso, "
                + "IdentificacionCliente) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    mascota.getNombre()
            );

            sentencia.setString(
                    2,
                    mascota.getEspecie()
            );

            sentencia.setInt(
                    3,
                    mascota.getEdad()
            );

            sentencia.setDouble(
                    4,
                    mascota.getPeso()
            );

            sentencia.setString(
                    5,
                    mascota.getDuenio()
                            .getIdentificacion()
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al insertar mascota: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean actualizar(
            int idMascota,
            Mascota mascota
    ) {

        String sql
                = "UPDATE dbo.Mascotas "
                + "SET Nombre = ?, "
                + "Especie = ?, "
                + "Edad = ?, "
                + "Peso = ?, "
                + "IdentificacionCliente = ? "
                + "WHERE IdMascota = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(
                    1,
                    mascota.getNombre()
            );

            sentencia.setString(
                    2,
                    mascota.getEspecie()
            );

            sentencia.setInt(
                    3,
                    mascota.getEdad()
            );

            sentencia.setDouble(
                    4,
                    mascota.getPeso()
            );

            sentencia.setString(
                    5,
                    mascota.getDuenio()
                            .getIdentificacion()
            );

            sentencia.setInt(
                    6,
                    idMascota
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al actualizar mascota: "
                    + ex.getMessage()
            );

            return false;
        }
    }

    public boolean eliminar(
            int idMascota
    ) {

        String sql
                = "DELETE FROM dbo.Mascotas "
                + "WHERE IdMascota = ?";

        try (
                Connection conexion
                        = ConexionBD.conectar();

                PreparedStatement sentencia
                        = conexion.prepareStatement(sql)
        ) {

            sentencia.setInt(
                    1,
                    idMascota
            );

            return sentencia.executeUpdate() > 0;

        } catch (Exception ex) {

            System.out.println(
                    "Error al eliminar mascota: "
                    + ex.getMessage()
            );

            return false;
        }
    }
}