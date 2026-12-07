/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package veterinaria.dao;

import veterinaria.bd.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author ON
 */
public class UsuarioDAO {

    public boolean validar(String usuario, String clave) {
        String sql = "Select COUNT(*) FROM dbo.Usuarios WHERE Usuario = ? AND Clave = ? AND Activo = 1";

        try (
                Connection conexion = ConexionBD.conectar(); 
                PreparedStatement sentencia = conexion.prepareStatement(sql);
            ) {
            sentencia.setString(1, usuario);
            sentencia.setString(2, clave);
            try (
                ResultSet resultado = sentencia.executeQuery();) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al validar usuario: " + ex.getMessage());
        }
        return false;
    }
}
