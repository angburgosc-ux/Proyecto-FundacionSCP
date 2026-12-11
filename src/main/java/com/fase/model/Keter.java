package com.fase.model;

/**
 * Anomalía de clase Keter: muy difícil de contener y peligrosa.
 * Costo mensual: base de $3.000.000 + $500.000 por cada nivel de amenaza
 * + $200.000 por cada brecha histórica.
 * Requiere alerta de brecha si su nivel de amenaza es 4 o 5.
 */
public class Keter extends Anomalia implements AlertaBrecha {

    public static final String TIPO = "Keter";
    public static final int NIVEL_MINIMO = 1;
    public static final int NIVEL_MAXIMO = 5;
    public static final int NIVEL_PARA_ALERTA = 4;
    public static final int BRECHAS_MINIMAS = 0;
    public static final int BRECHAS_MAXIMAS = 50;

    private static final double COSTO_BASE = 3000000;
    private static final double COSTO_POR_NIVEL = 500000;
    private static final double COSTO_POR_BRECHA = 200000;

    private int nivelAmenaza;
    private int brechasHistoricas;

    public Keter(String nombreColoquial, int anioPrimRetro, int celContencion, String codigo, String estado,
                 String tipoSitio, int numSitio, int nivelAmenaza, int brechasHistoricas) {
        super(nombreColoquial, anioPrimRetro, celContencion, codigo, estado, tipoSitio, numSitio);
        setNivelAmenaza(nivelAmenaza);
        setBrechasHistoricas(brechasHistoricas);
    }

    public int getNivelAmenaza() {
        return nivelAmenaza;
    }

    public void setNivelAmenaza(int nivelAmenaza) {
        if (nivelAmenaza < NIVEL_MINIMO || nivelAmenaza > NIVEL_MAXIMO) {
            throw new IllegalArgumentException("El nivel de amenaza debe estar entre 1 y 5.");
        }
        this.nivelAmenaza = nivelAmenaza;
    }

    public int getBrechasHistoricas() {
        return brechasHistoricas;
    }

    public void setBrechasHistoricas(int brechasHistoricas) {
        if (brechasHistoricas < BRECHAS_MINIMAS || brechasHistoricas > BRECHAS_MAXIMAS) {
            throw new IllegalArgumentException("Las brechas históricas deben estar entre 0 y 50.");
        }
        this.brechasHistoricas = brechasHistoricas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencionMensual() {
        return COSTO_BASE + nivelAmenaza * COSTO_POR_NIVEL + brechasHistoricas * COSTO_POR_BRECHA;
    }

    @Override
    public boolean requiereAlertaBrecha() {
        return nivelAmenaza >= NIVEL_PARA_ALERTA;
    }
}
