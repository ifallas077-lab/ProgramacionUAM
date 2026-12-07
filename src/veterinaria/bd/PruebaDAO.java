package veterinaria.bd;

import veterinaria.*;
import veterinaria.dao.*;

public class PruebaDAO {

    public static void main(String[] args) {
        ClienteDAO clientes = new ClienteDAO();
        VeterinarioDAO veterinarios = new VeterinarioDAO();
        MascotaDAO mascotas = new MascotaDAO();
        ConsultaDAO consultas = new ConsultaDAO();
        System.out.println("Clientes: " + clientes.listar().size());
        System.out.println("Veterinarios: " + veterinarios.listar().size());
        System.out.println("Mascotas: " + mascotas.listar().size());
        System.out.println("Consultas: " + consultas.listar().size());
        // Para probar INSERT/UPDATE/DELETE, use registros temporales identificables
        // y verifique su presencia/ausencia en SSMS después de cada operación.
    }
}
