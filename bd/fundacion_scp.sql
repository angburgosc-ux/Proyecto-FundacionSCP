DROP DATABASE IF EXISTS fundacion_scp;

CREATE DATABASE fundacion_scp
CHARACTER SET utf8mb4
COLLATE utf8mb4_spanish_ci;

USE fundacion_scp;

-- Registro de tipos de anomalias
CREATE TABLE tipo_anomalia (
                          id_tipo         INT NOT          NULL,
                          descripcion     VARCHAR(20)      NOT NULL,

                          CONSTRAINT pk_tipo_anomalia PRIMARY KEY (id_tipo),
                          CONSTRAINT uq_tipo_anomalia_descripcion UNIQUE (descripcion)
);


-- Sitios de contencion (entidad relacionada, C4)
-- un sitio puede tener varias anomalias, pero cada anomalia esta en un solo sitio
CREATE TABLE sitio_contencion (
                                  id_con              INT              NOT NULL AUTO_INCREMENT,
                                  numero              INT              NOT NULL,
                                  nombre              VARCHAR(40)      NOT NULL,
                                  tipo_instalacion    VARCHAR(40)      NOT NULL,

                                  CONSTRAINT pk_sitio PRIMARY KEY (id_con),
                                  CONSTRAINT re_numero CHECK (numero BETWEEN 1 AND 99),
                                  CONSTRAINT re_tipo_instalacion CHECK (tipo_instalacion IN ('Sitio',
                                                                                         'Área')),
-- no puede haber dos sitios con el mismo tipo y numero (ej: dos Sitio-19), pero si un Sitio-19 y un Área-19
                                  CONSTRAINT uq_sitio UNIQUE (tipo_instalacion, numero)
);


-- Anomalias registradas.
-- tipo_almacenamiento, inspeccion_mes, es solo para la clase Safe;
-- conten_actual, intentos_brecha, es solo para la clase Euclid;
-- nivel_amenaza, brecha_historica, es solo para la clase Keter;


CREATE TABLE anomalia (
                               id                    INT NOT          NULL AUTO_INCREMENT,
                               id_tipo               INT NOT          NULL,
                               nombre_coloquial      VARCHAR(40)      NOT NULL,
                               anio_primer_registro  INT              NOT NULL,
                               celda_contencion      INT              NOT NULL,
                               codigo                VARCHAR(7)       NOT NULL,
                               estado                VARCHAR(40)      NOT NULL,
                               id_sitio              INT              NOT NULL,
                               tipo_almacenamiento   VARCHAR(30)      NULL,
                               inspeccion_mes        INT              NULL,
                               conten_actual         BOOLEAN          NULL,
                               intentos_brecha       INT              NULL,
                               nivel_amenaza         INT              NULL,
                               brecha_historica      INT              NULL,
-- Aqui esta la PRIMARY KEY propia de la tabla anomalia
-- y la FOREIGN KEY id_tipo que viene de la tabla tipo_anomalia

                               CONSTRAINT pk_anomalia PRIMARY KEY (id),
                               CONSTRAINT fk_anomalia_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_anomalia (id_tipo),
-- C4: cada anomalia guarda solo el id de su sitio, los datos del sitio estan en sitio_contencion
                               CONSTRAINT fk_anomalia_sitio FOREIGN KEY (id_sitio) REFERENCES sitio_contencion (id_con),
-- C5: el codigo SCP no se puede repetir
                               CONSTRAINT uq_codigo UNIQUE (codigo),

-- Aqui ingresamos las restricciones de los datos que se ingresaran el la tabla anomalia

                               CONSTRAINT re_anio_primer_registro CHECK (anio_primer_registro BETWEEN 1900 AND 2026),
                               CONSTRAINT re_celda_contencion CHECK (celda_contencion BETWEEN 1 AND 500),
                               CONSTRAINT re_tipo_almacenamiento CHECK (tipo_almacenamiento IN ('Caja de seguridad',
                                                                                                'Cámara sellada',
                                                                                                'Casillero')),
                               CONSTRAINT re_estado CHECK (estado IN ('Detectada',
                                                                     'En investigación',
                                                                     'Bajo contención',
                                                                     'Neutralizada')),
                               CONSTRAINT re_inspeccion_mes CHECK (inspeccion_mes BETWEEN 1 AND 4),
                               CONSTRAINT re_intentos_brecha CHECK (intentos_brecha BETWEEN 0 AND 100),
                               CONSTRAINT re_nivel_amenaza CHECK (nivel_amenaza BETWEEN 1 AND 5),
                               CONSTRAINT re_brecha_historica CHECK (brecha_historica BETWEEN 0 AND 50)
);

-- Datos iniciales
INSERT INTO tipo_anomalia (id_tipo, descripcion)
VALUES (1, 'Safe');

INSERT INTO tipo_anomalia (id_tipo, descripcion)
VALUES (2, 'Euclid');

INSERT INTO tipo_anomalia (id_tipo, descripcion)
VALUES (3, 'Keter');

-- Datos preingresados
INSERT INTO sitio_contencion (id_con, numero, nombre, tipo_instalacion)
VALUES (1, 19, 'Zona Norte', 'Sitio');

INSERT INTO sitio_contencion (id_con, numero, nombre, tipo_instalacion)
VALUES (2, 14, 'Subterráneo', 'Área');
