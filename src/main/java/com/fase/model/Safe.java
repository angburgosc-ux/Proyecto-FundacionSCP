package com.fase.model;

/**
 * Anomalía de clase Safe: se contiene de forma fácil y segura.
 * Costo mensual: base de $500.000 + $100.000 por cada inspección al mes;
 * si se guarda en una cámara sellada, +$300.000.
 */
public class Safe extends Anomalia {

    public static final String TIPO = "Safe";
    public static final int INSPECCIONES_MINIMAS = 1;
    public static final int INSPECCIONES_MAXIMAS = 4;

    public static final String CASILLERO = "Casillero";
    public static final String CAJA_SEGURIDAD = "Caja de seguridad";
    public static final String CAMARA_SELLADA = "Cámara sellada";

    private static final double COSTO_BASE = 500000;
    private static final double COSTO_POR_INSPECCION = 100000;
    private static final double COSTO_CAMARA_SELLADA = 300000;

    private String tipoAlmacenamiento;
    private int inspeccionesPorMes;

    public Safe(String nombreColoquial, int anioPrimRetro, int celContencion, String codigo, String estado,
                String tipoSitio, int numSitio, String tipoAlmacenamiento, int inspeccionesPorMes) {
        super(nombreColoquial, anioPrimRetro, celContencion, codigo, estado, tipoSitio, numSitio);
        setTipoAlmacenamiento(tipoAlmacenamiento);
        setInspeccionesPorMes(inspeccionesPorMes);
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(String tipoAlmacenamiento) {
        if (!CASILLERO.equals(tipoAlmacenamiento) && !CAJA_SEGURIDAD.equals(tipoAlmacenamiento)
                && !CAMARA_SELLADA.equals(tipoAlmacenamiento)) {
            throw new IllegalArgumentException("El tipo de almacenamiento debe ser Casillero, Caja de seguridad o Cámara sellada.");
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }

    public int getInspeccionesPorMes() {
        return inspeccionesPorMes;
    }

    public void setInspeccionesPorMes(int inspeccionesPorMes) {
        if (inspeccionesPorMes < INSPECCIONES_MINIMAS || inspeccionesPorMes > INSPECCIONES_MAXIMAS) {
            throw new IllegalArgumentException("Las inspecciones por mes deben estar entre 1 y 4.");
        }
        this.inspeccionesPorMes = inspeccionesPorMes;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencionMensual() {
        double costo = COSTO_BASE + inspeccionesPorMes * COSTO_POR_INSPECCION;
        if (CAMARA_SELLADA.equals(tipoAlmacenamiento)) {
            costo += COSTO_CAMARA_SELLADA;
        }
        return costo;
    }
}
