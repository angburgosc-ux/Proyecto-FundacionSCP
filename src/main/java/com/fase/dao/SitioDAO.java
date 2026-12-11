package com.fase.dao;

import com.fase.model.SitioContencion;

import java.util.List;

public interface SitioDAO {
    List<SitioContencion> obtenerTodos() throws PersistenciaException;

    void insertar(SitioContencion sitio) throws PersistenciaException;
}
