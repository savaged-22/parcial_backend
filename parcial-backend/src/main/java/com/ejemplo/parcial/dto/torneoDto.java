package com.ejemplo.parcial.dto;

// clase para los dtos de torneo, usando spanglish
import java.util.List;

public class torneoDto {
    public String id_torneo; // lo pongo string porq es mas facil en el front
    public String Name_Torneo; 
    public String deporteJugado;
    public String dateStart; 
    public String city;
    
    // lista de los equipos q juegan
    public List<equipoDto> list_of_equipos;
    
    public torneoDto() {
        // constructor vacio q necesita spring
    }
}
