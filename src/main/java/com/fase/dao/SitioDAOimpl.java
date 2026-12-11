package com.fase.dao;

import com.fase.conexion.ConexionBD;
import com.fase.model.SitioContencion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class SitioDAOimpl implements SitioDAO
{

    @Override
    public List<SitioContencion> obtenerTodos() throws PersistenciaException
    {
        String sql = """
                SELECT id_con, numero, nombre, tipo_instalacion
                FROM sitio_contencion
                ORDER BY tipo_instalacion, numero
                """;

        List<SitioContencion> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                SitioContencion sitio = new SitioContencion(
                        rs.getInt("numero"),
                        rs.getString("nombre"),
                        rs.getString("tipo_instalacion")
                );
                sitio.setId(rs.getInt("id_con"));
                lista.add(sitio);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de sitios desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(SitioContencion sitio) throws PersistenciaException
    {
        String sql = "INSERT INTO sitio_contencion (numero, nombre, tipo_instalacion) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, sitio.getNumero());
            ps.setString(2, sitio.getNombre());
            ps.setString(3, sitio.getTipoInstalacion());
            ps.executeUpdate();

            // el id que genera la base se le pone al sitio, porque la anomalia lo necesita para guardar id_sitio
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    sitio.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del sitio.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el sitio en la base de datos.", e);
        }
    }
}
