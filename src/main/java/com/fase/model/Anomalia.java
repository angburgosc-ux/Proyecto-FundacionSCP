package com.fase.model;

public abstract class Anomalia {

    public static final int CELDACONTENCION_MINIMA = 1;
    public static final int CELDACONTENCION_MAXIMA= 500;

    private int id;
    private String nombreColoquial;
    private int anioPrimRetro;
    private int celContencion;


    protected Anomalia(String nombreColoquial, int anioPrimRetro, int celContencion) {
        setNombreColoquial(nombreColoquial);
        setAnioPrimRetro(anioPrimRetro);
        setCelContencion(celContencion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser un numero negativo.");
        }
        this.id = id;
    }

    public String getNombreColoquial() {
        return nombreColoquial;
    }

    public void setNombreColoquial(String nombreColoquial) {
        if (nombreColoquial == null || nombreColoquial.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        this.nombreColoquial = nombreColoquial.trim();
    }

    public int getAnioPrimRetro() {
        return anioPrimRetro;
    }

    public void setAnioPrimRetro(int anioPrimRetro) {
        if (anioPrimRetro < 1900 || anioPrimRetro > 2026) {
            throw new IllegalArgumentException("La fecha del ingreso debe estar entre los años de 1900 a 2026");
        }
        this.anioPrimRetro = anioPrimRetro;
    }


    public int getCelContencion() {
        return celContencion;
    }

    public void setCelContencion(int celContencion) {
        if (celContencion < CELDACONTENCION_MINIMA || celContencion > CELDACONTENCION_MAXIMA) {
            throw new IllegalArgumentException("El numero de celdas de contencion debe ser entre 1 y 500.");
        }
        this.celContencion = celContencion;
    }

    /** @return aqui me se asignara si es de la clase Safe,Euclid o Keter */

    public abstract String getTipo();

    /** @return Costo de mantencion de anomalias en dolares */
    public abstract double calcularCostoMantencionMensual();
}
