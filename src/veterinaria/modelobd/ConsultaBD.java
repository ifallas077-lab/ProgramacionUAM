/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package veterinaria.modelobd;

import veterinaria.Consulta;

/**
 *
 * @author Isaac Fallas
 */
public class ConsultaBD {
    private int idconsulta;
    private int idmascota;
    private Consulta consulta;

    public ConsultaBD(int idconsulta, int idmascota, Consulta consulta) {
        this.idconsulta = idconsulta;
        this.idmascota = idmascota;
        this.consulta = consulta;
    }

    public int getIdconsulta() {
        return idconsulta;
    }

    public void setIdconsulta(int idconsulta) {
        this.idconsulta = idconsulta;
    }

    public int getIdmascota() {
        return idmascota;
    }

    public void setIdmascota(int idmascota) {
        this.idmascota = idmascota;
    }

    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }
    
    
    
}
