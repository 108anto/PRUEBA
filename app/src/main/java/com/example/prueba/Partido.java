package com.example.prueba;

public class Partido {
    public String equipoA;
    public String equipoB;
    public int golesA;
    public int golesB;
    public String resultado;

    // Constructor vacío requerido por Firebase
    public Partido() {}

    public Partido(String equipoA, int golesA, String equipoB, int golesB, String resultado) {
        this.equipoA = equipoA;
        this.golesA = golesA;
        this.equipoB = equipoB;
        this.golesB = golesB;
        this.resultado = resultado;
    }
}
