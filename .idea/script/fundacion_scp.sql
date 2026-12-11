DROP DATABASE IF EXISTS fundacion_scp;

CREATE DATABASE fundacion_scp
CHARACTER SET utf8mb4
COLLATE utf8mb4_spanish_ci;

USE fundacion_scp;

-- Registro de tipos de anomalias
CREATE TABLE anomalia (
                          id_tipo         INT NOT          NULL,
                          descripcion     VARCHAR(20)      NOT NULL,

                          CONSTRAINT pk_tipo_anomalia PRIMARY KEY (id_tipo),
                          CONSTRAINT uq_tipo_anomalia_descripcion UNIQUE (descripcion)
);


-- Anomalias registradas.
-- tipo_almacenamiento, inspeccion_mes, es solo para la clase Safe;
-- conten_actual, intentos_brecha, es solo para la clase Euclid;
-- nivel_amenaza, brecha_historica, es solo para la clase Keter;


CREATE TABLE tipo_anomalia (
                               id                    INT NOT          NULL AUTO_INCREMENT,
                               id_tipo               INT NOT          NULL,
                               nombre_coloquial      VARCHAR(40)      NOT NULL,
                               anio_primer_registro  INT              NOT NULL,
                               celda_contencion      INT              NOT NULL,
                               codigo                VARCHAR(7)       NOT NULL,
                               estado                VARCHAR(40)      NOT NULL,
                               tipo_sitio            VARCHAR(40)      NOT NULL,
                               num_sitio             INT              NOT NULL,
                               tipo_almacenamiento   VARCHAR(30)      NULL,
                               inspeccion_mes        INT              NULL,
                               conten_actual         BOOLEAN          NULL,
                               intentos_brecha       INT              NULL,
                               nivel_amenaza         INT              NULL,
                               brecha_historica      INT              NULL,
-- Aqui esta la PRIMARY KEY heredada de la tabla anomalia
-- y la FOREIGN KEY que es la id propia de la tabla tipo_anomalia

                               CONSTRAINT pk_anomalia PRIMARY KEY (id),
                               CONSTRAINT fk_anomalia_tipo FOREIGN KEY (id_tipo) REFERENCES anomalia (id_tipo),
-- C5: el codigo SCP no se puede repetir
                               CONSTRAINT uq_codigo UNIQUE (codigo),

-- Aqui ingresamos las restricciones de los datos que se ingresaran el la tabla tipo_anomalia

                               CONSTRAINT re_anio_primer_registro CHECK (anio_primer_registro BETWEEN 1900 AND 2026),
                               CONSTRAINT re_celda_contencion CHECK (celda_contencion BETWEEN 1 AND 500),
                               CONSTRAINT re_tipo_almacenamiento CHECK (tipo_almacenamiento IN ('Caja de seguridad',
                                                                                                'Cámara sellada',
                                                                                                'Casillero')),
                               CONSTRAINT re_estado CHECK (estado IN ('Detectada',
                                                                     'En investigación',
                                                                     'Bajo contención',
                                                                     'Neutralizada')),
                               CONSTRAINT re_tipo_sitio CHECK (tipo_sitio IN ('Sitio',
                                                                           'Área')),

                               CONSTRAINT re_num_sitio CHECK (num_sitio BETWEEN 1 AND 99),

                               CONSTRAINT re_inspeccion_mes CHECK (inspeccion_mes BETWEEN 1 AND 4),
                               CONSTRAINT re_intentos_brecha CHECK (intentos_brecha BETWEEN 0 AND 100),
                               CONSTRAINT re_nivel_amenaza CHECK (nivel_amenaza BETWEEN 1 AND 5),
                               CONSTRAINT re_brecha_historica CHECK (brecha_historica BETWEEN 0 AND 50)
);

-- Datos iniciales
INSERT INTO anomalia (id_tipo, descripcion)
VALUES (1, 'Safe');

INSERT INTO anomalia (id_tipo, descripcion)
VALUES (2, 'Euclid');

INSERT INTO anomalia (id_tipo, descripcion)
VALUES (3, 'Keter');

