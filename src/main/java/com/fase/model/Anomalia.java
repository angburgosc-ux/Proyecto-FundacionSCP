package com.fase.model;

public abstract class Anomalia {

    public static final int CELDACONTENCION_MINIMA = 0;
    public static final int CELDACONTENCION_MAXIMA= 500;

    private int id;
    private String nombreColoquial;
    private String lugarPrimRetro;
    private int anioPrimRetro;

    public Anomalia(int id, String nombreColoquial, String lugarPrimRetro, int anioPrimRetro) {
        this.id = id;
        this.nombreColoquial = nombreColoquial;
        this.lugarPrimRetro = lugarPrimRetro;
        this.anioPrimRetro = anioPrimRetro;
    }


    protected Anomalia (String nombreColoquial, String lugarPrimRetro, int anioPrimRetro) {
        setNombreColoquial(nombreColoquial);
        setLugarPrimRetro(lugarPrimRetro);
        setAnioPrimRetro(anioPrimRetro);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreColoquial() {
        return nombreColoquial;
    }

    public void setNombreColoquial(String nombreColoquial) {
        this.nombreColoquial = nombreColoquial;
    }

    public String getLugarPrimRetro() {
        return lugarPrimRetro;
    }

    public void setLugarPrimRetro(String lugarPrimRetro) {
        this.lugarPrimRetro = lugarPrimRetro;
    }

    public int getAnioPrimRetro() {
        return anioPrimRetro;
    }

    public void setAnioPrimRetro(int anioPrimRetro) {
        this.anioPrimRetro = anioPrimRetro;
    }

    /** @return aqui me se asignara si es de la clase Safe,Euclid o Keter */

    public abstract String getTipo();

    /** @return Costo de mantencion de anomalias en dolares */
    public abstract double calcularCostoMantencionMensual();
}
