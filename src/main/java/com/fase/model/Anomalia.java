package com.fase.model;

public abstract class Anomalia {

    /**
     * constante de celdas de contencion estas van desde la celda 1 a la celda 500
     */

    public static final int CELDACONTENCION_MINIMA = 1;
    public static final int CELDACONTENCION_MAXIMA= 500;



    /**
     * constante de estado , los estados pueden ser :Detectada, En investigación, Bajo contención y Neutralizada, en ese orden
     */
    public static final String DETECTADA= "Detectada";
    public static final String EN_INVESTIGACION= "En investigación";
    public static final String BAJO_CONTENCION= "Bajo contención";
    public static final String NEUTRALIZADA= "Neutralizada";



    private int id;
    private String nombreColoquial;
    private int anioPrimRetro;
    private int celContencion;
    private String codigo;
    private String estado;
    /**
     * sitio donde esta contenida la anomalia (C4), un sitio puede tener varias anomalias
     */
    private SitioContencion sitio;


    protected Anomalia(String nombreColoquial, int anioPrimRetro, int celContencion, String codigo, String estado, SitioContencion sitio) {
        setNombreColoquial(nombreColoquial);
        setAnioPrimRetro(anioPrimRetro);
        setCelContencion(celContencion);
        setCodigo(codigo);
        setEstado(estado);
        setSitio(sitio);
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
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        codigo = codigo.trim().toUpperCase();
        if (!codigo.startsWith("SCP-") || codigo.length() != 7) {
            throw new IllegalArgumentException("El código debe comenzar con SCP- y tener 3 dígitos (ej: SCP-089).");
        }
        // los 3 caracteres después de "SCP-" tienen que ser números
        for (int i = 4; i < codigo.length(); i++) {
            char caracter = codigo.charAt(i);
            if (caracter < '0' || caracter > '9') {
                throw new IllegalArgumentException("El código debe comenzar con SCP- y tener 3 dígitos (ej: SCP-089).");
            }
        }
        this.codigo = codigo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!DETECTADA.equals(estado) && !EN_INVESTIGACION.equals(estado)
                && !BAJO_CONTENCION.equals(estado) && !NEUTRALIZADA.equals(estado) ) {
            throw new IllegalArgumentException("El estado debe ser :Detectada o En investigación o Bajo contención o Neutralizada.");
        }

        this.estado = estado;
    }

    public SitioContencion getSitio() {
        return sitio;
    }

    public void setSitio(SitioContencion sitio) {
        if (sitio == null) {
            throw new IllegalArgumentException("La anomalía debe estar asociada a un sitio de contención.");
        }
        this.sitio = sitio;
    }

    /** @return aqui me se asignara si es de la clase Safe,Euclid o Keter */

    public abstract String getTipo();

    /** @return Costo de mantencion de anomalias en dolares */
    public abstract double calcularCostoMantencionMensual();
}
