package com.fase.model;

/**
 * Anomalía de clase Euclid: su comportamiento no es del todo predecible.
 * Costo mensual: base de $1.500.000 + $100.000 por cada intento de brecha;
 * si no está contenida actualmente, +$1.000.000.
 * Requiere alerta de brecha si no está contenida o tiene más de 10 intentos de brecha.
 */
public class Euclid extends Anomalia implements AlertaBrecha {

    public static final String TIPO = "Euclid";
    public static final int INTENTOS_MINIMOS = 0;
    public static final int INTENTOS_MAXIMOS = 100;
    public static final int INTENTOS_PARA_ALERTA = 10;

    private static final double COSTO_BASE = 1500000;
    private static final double COSTO_POR_INTENTO = 100000;
    private static final double COSTO_NO_CONTENIDA = 1000000;

    private boolean contenidaActualmente;
    private int intentosBrecha;

    public Euclid(String nombreColoquial, int anioPrimRetro, int celContencion, String codigo, String estado,
                  String tipoSitio, int numSitio, boolean contenidaActualmente, int intentosBrecha) {
        super(nombreColoquial, anioPrimRetro, celContencion, codigo, estado, tipoSitio, numSitio);
        this.contenidaActualmente = contenidaActualmente;
        setIntentosBrecha(intentosBrecha);
    }

    public boolean isContenidaActualmente() {
        return contenidaActualmente;
    }

    public void setContenidaActualmente(boolean contenidaActualmente) {
        this.contenidaActualmente = contenidaActualmente;
    }

    public int getIntentosBrecha() {
        return intentosBrecha;
    }

    public void setIntentosBrecha(int intentosBrecha) {
        if (intentosBrecha < INTENTOS_MINIMOS || intentosBrecha > INTENTOS_MAXIMOS) {
            throw new IllegalArgumentException("Los intentos de brecha deben estar entre 0 y 100.");
        }
        this.intentosBrecha = intentosBrecha;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencionMensual() {
        double costo = COSTO_BASE + intentosBrecha * COSTO_POR_INTENTO;
        if (!contenidaActualmente) {
            costo += COSTO_NO_CONTENIDA;
        }
        return costo;
    }

    @Override
    public boolean requiereAlertaBrecha() {
        return !contenidaActualmente || intentosBrecha > INTENTOS_PARA_ALERTA;
    }
}
