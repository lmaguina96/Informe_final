package dao;

import model.HistorialesClinicos;
import util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class HistorialesClinicosDAO {

    // RF23: Crear una nueva entrada en el historial clínico
    public boolean agregarHistorial(HistorialesClinicos historial) {
        String sql = "INSERT INTO historiales_clinicos (id_mascota, id_cita, fecha_visita, diagnostico, tratamiento, observaciones) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, historial.getIdMascota());
            pstmt.setInt(2, historial.getIdCita());
            pstmt.setTimestamp(3, new java.sql.Timestamp(historial.getFechaVisita().getTime()));
            pstmt.setString(4, historial.getDiagnostico());
            pstmt.setString(5, historial.getTratamiento());
            pstmt.setString(6, historial.getObservaciones());

            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
