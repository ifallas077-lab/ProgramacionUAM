/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package veterinaria.modelobd;

import veterinaria.Mascota;

/**
 *
 * @author Isaac Fallas
 */
public class MascotaBD {
    private int idMascota;
    private Mascota mascota;

    public MascotaBD(int idMascota, Mascota mascota) {
        this.idMascota = idMascota;
        this.mascota = mascota;
    }
    

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }
    
    
    
}
