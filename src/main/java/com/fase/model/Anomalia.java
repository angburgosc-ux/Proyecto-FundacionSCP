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


    /**
     * constante de numero de sitio, el numero de sitios van desde el sitio 1 al sitio 99
     */
    public static final int NUM_SITIO_MINIMO= 1;
    public static final int NUM_SITIO_MAXIMO= 99;
    /**
     * constante de tipo de sitio, los sitios o pueden ser sitios o areas
     */
    public static final String TIPO_SITIO= "Sitio";
    public static final String TIPO_AREA= "Área";


    private int id;
    private String nombreColoquial;
    private int anioPrimRetro;
    private int celContencion;
    private String codigo;
    private String estado;
    private String tipoSitio;
    private int numSitio;


    protected Anomalia(String nombreColoquial, int anioPrimRetro, int celContencion, String codigo, String estado,String tipoSitio , int numSitio) {
        setNombreColoquial(nombreColoquial);
        setAnioPrimRetro(anioPrimRetro);
        setCelContencion(celContencion);
        setCodigo(codigo);
        setEstado(estado);
        setTipoSitio(tipoSitio);
        setNumSitio(numSitio);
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

    public String getTipoSitio() {
        return tipoSitio;
    }

    public void setTipoSitio(String tipoSitio) {
        if (!TIPO_SITIO.equals(tipoSitio) && !TIPO_AREA.equals(tipoSitio)) {
            throw new IllegalArgumentException("El sitio debe ser Sitio o Área");
        }
        this.tipoSitio = tipoSitio;

    }

    public int getNumSitio() {
        return numSitio;
    }

    public void setNumSitio(int numSitio) {
        if (numSitio < NUM_SITIO_MINIMO || numSitio > NUM_SITIO_MAXIMO) {
            throw new IllegalArgumentException("El numero de sitio debe ser entre 1 y 99");
        }
        this.numSitio = numSitio;
    }

    /** @return aqui me se asignara si es de la clase Safe,Euclid o Keter */

    public abstract String getTipo();

    /** @return Costo de mantencion de anomalias en dolares */
    public abstract double calcularCostoMantencionMensual();
}
