package com.fase.dao;

import com.fase.conexion.ConexionBD;
import com.fase.model.Anomalia;
import com.fase.model.Euclid;
import com.fase.model.Keter;
import com.fase.model.Safe;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class AnomaliaDAOimpl implements AnomaliaDAO
{

    private static final int TIPO_SAFE = 1;
    private static final int TIPO_EUCLID = 2;
    private static final int TIPO_KETER = 3;

    @Override
    public List<Anomalia> obtenerTodos() throws PersistenciaException
    {
        String sql = """
                SELECT id, id_tipo, nombre_coloquial, anio_primer_registro, celda_contencion,
                       codigo,estado,tipo_sitio,num_sitio,tipo_almacenamiento, inspeccion_mes,
                       conten_actual, intentos_brecha,nivel_amenaza,brecha_historica
                FROM tipo_anomalia
                ORDER BY id
                """;

        List<Anomalia> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String nombreColoquial = rs.getString("nombre_coloquial");
                int  anioPrimRetro = rs.getInt("anio_primer_registro");
                int celContencion = rs.getInt("celda_contencion");
                String codigo = rs.getString("codigo");
                String estado = rs.getString("estado");
                String  tipoSitio = rs.getString("tipo_sitio");
                int numSitio = rs.getInt("num_sitio");

                Anomalia anomalia;

                if (idTipo == TIPO_SAFE) {

                    anomalia = new Safe(
                            nombreColoquial,
                            anioPrimRetro,
                            celContencion,
                            codigo,
                            estado,
                            tipoSitio,
                            numSitio,
                            rs.getString("tipo_almacenamiento"),
                            rs.getInt("inspeccion_mes")
                    );

                } else if (idTipo == TIPO_EUCLID) {

                    anomalia = new Euclid(
                            nombreColoquial,
                            anioPrimRetro,
                            celContencion,
                            codigo,
                            estado,
                            tipoSitio,
                            numSitio,
                            rs.getBoolean("conten_actual"),
                            rs.getInt("intentos_brecha")
                    );

                } else if (idTipo == TIPO_KETER) {

                    anomalia = new Keter(
                            nombreColoquial,
                            anioPrimRetro,
                            celContencion,
                            codigo,
                            estado,
                            tipoSitio,
                            numSitio,
                            rs.getInt("nivel_amenaza"),
                            rs.getInt("brecha_historica")
                    );



            } else {
                throw new SQLException("Tipo de anomalía desconocido: " + idTipo);
            }

            anomalia.setId(id);
            lista.add(anomalia);

            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de anomalias desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Anomalia anomalia) throws PersistenciaException
    {

        String sql = """
                INSERT INTO tipo_anomalia (id_tipo, nombre_coloquial, anio_primer_registro, celda_contencion,codigo,
                       estado,tipo_sitio,num_sitio,                    
                       tipo_almacenamiento, inspeccion_mes,
                       conten_actual, intentos_brecha,nivel_amenaza,brecha_historica)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (anomalia instanceof Safe safe) {
                ps.setInt(1, TIPO_SAFE);
                ps.setString(2, safe.getNombreColoquial());
                ps.setInt(3, safe.getAnioPrimRetro());
                ps.setInt(4, safe.getCelContencion());
                ps.setString(5, safe.getCodigo());
                ps.setString(6, safe.getEstado());
                ps.setString(7, safe.getTipoSitio());
                ps.setInt(8, safe.getNumSitio());
                ps.setString(9, safe.getTipoAlmacenamiento());
                ps.setInt(10, safe.getInspeccionesPorMes());
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);

            } else if (anomalia instanceof Euclid euclid) {
                ps.setInt(1, TIPO_EUCLID);
                ps.setString(2, euclid.getNombreColoquial());
                ps.setInt(3, euclid.getAnioPrimRetro());
                ps.setInt(4, euclid.getCelContencion());
                ps.setString(5, euclid.getCodigo());
                ps.setString(6, euclid.getEstado());
                ps.setString(7, euclid.getTipoSitio());
                ps.setInt(8, euclid.getNumSitio());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setBoolean(11, euclid.isContenidaActualmente());
                ps.setInt(12, euclid.getIntentosBrecha());
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);

            }
             else if (anomalia instanceof Keter keter) {
                ps.setInt(1, TIPO_KETER);
                ps.setString(2, keter.getNombreColoquial());
                ps.setInt(3, keter.getAnioPrimRetro());
                ps.setInt(4, keter.getCelContencion());
                ps.setString(5, keter.getCodigo());
                ps.setString(6, keter.getEstado());
                ps.setString(7, keter.getTipoSitio());
                ps.setInt(8, keter.getNumSitio());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setInt(13, keter.getNivelAmenaza());
                ps.setInt(14, keter.getBrechasHistoricas());

            } else {
                throw new IllegalArgumentException("Tipo de anomalía no válido.");
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    anomalia.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado de la anomalia.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la anomalia en la base de datos.", e);
        }
    }
    @Override
    public void actualizar(Anomalia anomalia) throws PersistenciaException
    {

        String sql = """
                UPDATE tipo_anomalia
                SET id_tipo = ?, nombre_coloquial = ?, anio_primer_registro = ?, celda_contencion = ?,
                    codigo  = ? , estado = ?, tipo_sitio = ?, num_sitio = ?,
                       tipo_almacenamiento = ?, inspeccion_mes = ?,
                       conten_actual= ?, intentos_brecha = ?,nivel_amenaza = ?,brecha_historica = ?
                WHERE id = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (anomalia instanceof Safe safe) {
                ps.setInt(1, TIPO_SAFE);
                ps.setString(2, safe.getNombreColoquial());
                ps.setInt(3, safe.getAnioPrimRetro());
                ps.setInt(4, safe.getCelContencion());
                ps.setString(5, safe.getCodigo());
                ps.setString(6, safe.getEstado());
                ps.setString(7, safe.getTipoSitio());
                ps.setInt(8, safe.getNumSitio());
                ps.setString(9, safe.getTipoAlmacenamiento());
                ps.setInt(10, safe.getInspeccionesPorMes());
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);

            } else if (anomalia instanceof Euclid euclid) {
                ps.setInt(1, TIPO_EUCLID);
                ps.setString(2, euclid.getNombreColoquial());
                ps.setInt(3, euclid.getAnioPrimRetro());
                ps.setInt(4, euclid.getCelContencion());
                ps.setString(5, euclid.getCodigo());
                ps.setString(6, euclid.getEstado());
                ps.setString(7, euclid.getTipoSitio());
                ps.setInt(8, euclid.getNumSitio());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setBoolean(11, euclid.isContenidaActualmente());
                ps.setInt(12, euclid.getIntentosBrecha());
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);

            }
            else if (anomalia instanceof Keter keter) {
                ps.setInt(1, TIPO_KETER);
                ps.setString(2, keter.getNombreColoquial());
                ps.setInt(3, keter.getAnioPrimRetro());
                ps.setInt(4, keter.getCelContencion());
                ps.setString(5, keter.getCodigo());
                ps.setString(6, keter.getEstado());
                ps.setString(7, keter.getTipoSitio());
                ps.setInt(8, keter.getNumSitio());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setInt(13, keter.getNivelAmenaza());
                ps.setInt(14, keter.getBrechasHistoricas());

            }
            else {
                throw new IllegalArgumentException("Tipo de anomalía no válido.");
            }
            ps.setInt(15, anomalia.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos de la anomalia.", e);
        }
    }
    @Override
    public void eliminar(int id) throws PersistenciaException
    {

        String sql = "DELETE FROM tipo_anomalia WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la anomalia.", e);
        }
    }
}

