package com.fase.model;

/**
 * Lugar de la Fundación donde se contienen las anomalías (C4).
 * Un mismo sitio puede tener varias anomalías.
 */
public class SitioContencion {

    public static final int NUMERO_MINIMO = 1;
    public static final int NUMERO_MAXIMO = 99;

    public static final String TIPO_SITIO = "Sitio";
    public static final String TIPO_AREA = "Área";

    private int id;
    private int numero;
    private String nombre;
    private String tipoInstalacion;

    public SitioContencion(int numero, String nombre, String tipoInstalacion) {
        setNumero(numero);
        setNombre(nombre);
        setTipoInstalacion(tipoInstalacion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero < NUMERO_MINIMO || numero > NUMERO_MAXIMO) {
            throw new IllegalArgumentException("El número del sitio debe estar entre 1 y 99.");
        }
        this.numero = numero;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del sitio no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTipoInstalacion() {
        return tipoInstalacion;
    }

    public void setTipoInstalacion(String tipoInstalacion) {
        if (!TIPO_SITIO.equals(tipoInstalacion) && !TIPO_AREA.equals(tipoInstalacion)) {
            throw new IllegalArgumentException("El tipo de instalación debe ser Sitio o Área.");
        }
        this.tipoInstalacion = tipoInstalacion;
    }

    /** @return texto que se muestra en el ComboBox y en la tabla, por ejemplo "Sitio-19 (Zona Norte)". */
    @Override
    public String toString() {
        return tipoInstalacion + "-" + numero + " (" + nombre + ")";
    }
}
