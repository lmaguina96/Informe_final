package dao;

import model.Citas;
import model.Mascotas;
import util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CitasDAO {

    // RF13: Agendar una nueva cita
    public boolean agregarCita(Citas cita) {
        // RF15: Validar que no se agenden dos citas en el mismo bloque horario
        String sqlCheck = "SELECT COUNT(*) FROM citas WHERE fecha_cita = ? AND hora_cita = ?";
        String sqlInsert = "INSERT INTO citas (id_mascota, fecha_cita, hora_cita, motivo, estado) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionDB.getConnection()) {
            // Primero, verificar si el horario está ocupado
            try (PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheck)) {
                pstmtCheck.setDate(1, new java.sql.Date(cita.getFechaCita().getTime()));
                pstmtCheck.setTime(2, cita.getHoraCita());
                ResultSet rs = pstmtCheck.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Error: El horario ya está reservado.");
                    return false; // Horario ocupado
                }
            }
            
            // Si está libre, insertar la nueva cita
            try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert)) {
                pstmtInsert.setInt(1, cita.getIdMascota());
                pstmtInsert.setDate(2, new java.sql.Date(cita.getFechaCita().getTime()));
                pstmtInsert.setTime(3, cita.getHoraCita());
                pstmtInsert.setString(4, cita.getMotivo());
                pstmtInsert.setString(5, "Programada");
                
                int filasAfectadas = pstmtInsert.executeUpdate();
                return filasAfectadas > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // RF19: Mostrar una lista de todas las citas para una fecha específica
    public List<Object[]> listarCitasPorFecha(java.util.Date fecha) {
        List<Object[]> listaCitas = new ArrayList<>();
        // Unimos tablas para obtener nombres del dueño y la mascota, no solo IDs
        String sql = "SELECT c.id_cita, c.hora_cita, m.nombre AS nombre_mascota, d.nombres AS nombre_dueno, c.motivo, c.estado " +
                     "FROM citas c " +
                     "JOIN mascotas m ON c.id_mascota = m.id_mascota " +
                     "JOIN duenos d ON m.id_dueno = d.id_dueno " +
                     "WHERE c.fecha_cita = ? ORDER BY c.hora_cita ASC";
        
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, new java.sql.Date(fecha.getTime()));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                listaCitas.add(new Object[]{
                    rs.getInt("id_cita"),
                    rs.getTime("hora_cita"),
                    rs.getString("nombre_mascota"),
                    rs.getString("nombre_dueno"),
                    rs.getString("motivo"),
                    rs.getString("estado")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return listaCitas;
    }
    
    // RF17: Cancelar una cita programada
    public boolean actualizarEstadoCita(int idCita, String nuevoEstado) {
        String sql = "UPDATE citas SET estado = ? WHERE id_cita = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nuevoEstado);
            pstmt.setInt(2, idCita);
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Método adicional para obtener todas las mascotas (para el JComboBox)
    public List<Mascotas> listarTodasLasMascotas() {
        List<Mascotas> mascotas = new ArrayList<>();
         String sql = "SELECT * FROM mascotas";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                 mascotas.add(new Mascotas(
                    rs.getInt("id_mascota"),
                    rs.getInt("id_dueno"),
                    rs.getString("nombre"),
                    rs.getString("especie"),
                    rs.getString("raza"),
                    rs.getString("color"),
                    rs.getDate("fecha_nacimiento")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mascotas;
    }
    
    public int obtenerIdMascotaPorIdCita(int idCita) {
        String sql = "SELECT id_mascota FROM citas WHERE id_cita = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCita);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_mascota");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Retorna -1 si no se encuentra
    }
}