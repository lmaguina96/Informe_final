package dao;

import model.Mascotas;
import util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotasDAO {

    // RF06: Registrar una nueva mascota asociándola a un dueño
    public boolean agregarMascota(Mascotas mascota) {
        String sql = "INSERT INTO mascotas (id_dueno, nombre, especie, raza, color, fecha_nacimiento) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, mascota.getIdDueno());
            pstmt.setString(2, mascota.getNombre());
            pstmt.setString(3, mascota.getEspecie());
            pstmt.setString(4, mascota.getRaza());
            pstmt.setString(5, mascota.getColor());
            // Convertimos java.util.Date a java.sql.Date
            pstmt.setDate(6, new java.sql.Date(mascota.getFechaNacimiento().getTime()));

            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // RF10: Mostrar una lista de todas las mascotas asociadas a un dueño
    public List<Mascotas> listarMascotasPorDueno(int idDueno) {
        List<Mascotas> listaMascotas = new ArrayList<>();
        String sql = "SELECT * FROM mascotas WHERE id_dueno = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idDueno);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Mascotas mascota = new Mascotas(
                    rs.getInt("id_mascota"),
                    rs.getInt("id_dueno"),
                    rs.getString("nombre"),
                    rs.getString("especie"),
                    rs.getString("raza"),
                    rs.getString("color"),
                    rs.getDate("fecha_nacimiento")
                );
                listaMascotas.add(mascota);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return listaMascotas;
    }
    
    // RF08: Modificar la información de una mascota
    public boolean actualizarMascota(Mascotas mascota) {
        String sql = "UPDATE mascotas SET nombre = ?, especie = ?, raza = ?, color = ?, fecha_nacimiento = ? WHERE id_mascota = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mascota.getNombre());
            pstmt.setString(2, mascota.getEspecie());
            pstmt.setString(3, mascota.getRaza());
            pstmt.setString(4, mascota.getColor());
            pstmt.setDate(5, new java.sql.Date(mascota.getFechaNacimiento().getTime()));
            pstmt.setInt(6, mascota.getIdMascota());

            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // RF09: Eliminar el registro de una mascota
    public boolean eliminarMascota(int idMascota) {
        String sql = "DELETE FROM mascotas WHERE id_mascota = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idMascota);
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
