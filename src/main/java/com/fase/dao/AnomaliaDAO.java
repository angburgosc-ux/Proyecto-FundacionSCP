package com.fase.dao;

import com.fase.model.Anomalia;

import java.util.List;

public interface AnomaliaDAO {
    List<Anomalia> obtenerTodos() throws PersistenciaException;

    void insertar(Anomalia anomalia) throws PersistenciaException;

    void actualizar(Anomalia anomalia) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
