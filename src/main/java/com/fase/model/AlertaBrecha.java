package com.fase.model;

/**
 * Comportamiento de las anomalías que pueden escapar de su contención (C3).
 * Solo la implementan Euclid y Keter, porque una Safe no genera alertas de brecha.
 */
public interface AlertaBrecha {

    /** @return true si la anomalía necesita una alerta de brecha. */
    boolean requiereAlertaBrecha();
}
