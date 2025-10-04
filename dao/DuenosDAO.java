package dao;

import model.Duenos;
import util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DuenosDAO {

    // RF01: Registrar un nuevo dueño
    public boolean agregarDuenio(Duenos dueno) {
        String sql = "INSERT INTO duenos (dni, nombres, apellidos, telefono, direccion, activo) VALUES (?, ?, ?, ?, ?, TRUE)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, dueno.getDni());
            pstmt.setString(2, dueno.getNombres());
            pstmt.setString(3, dueno.getApellidos());
            pstmt.setString(4, dueno.getTelefono());
            pstmt.setString(5, dueno.getDireccion());
            
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Método para listar todos los dueños activos
    public List<Duenos> listarDuenios() {
        List<Duenos> listaDuenios = new ArrayList<>();
        String sql = "SELECT * FROM duenos WHERE activo = TRUE";
        try (Connection conn = ConexionDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Duenos dueno = new Duenos(
                    rs.getInt("id_dueno"),
                    rs.getString("dni"),
                    rs.getString("nombres"),
                    rs.getString("apellidos"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                );
                listaDuenios.add(dueno);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return listaDuenios;
    }

    // RF04: Modificar la información de un dueño
    public boolean actualizarDuenio(Duenos dueno) {
        String sql = "UPDATE duenos SET dni = ?, nombres = ?, apellidos = ?, telefono = ?, direccion = ? WHERE id_dueno = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dueno.getDni());
            pstmt.setString(2, dueno.getNombres());
            pstmt.setString(3, dueno.getApellidos());
            pstmt.setString(4, dueno.getTelefono());
            pstmt.setString(5, dueno.getDireccion());
            pstmt.setInt(6, dueno.getId());

            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // RF05: Eliminar el registro de un dueño (baja lógica)
    public boolean eliminarDuenioLogico(int id) {
        String sql = "UPDATE duenos SET activo = FALSE WHERE id_dueno = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // RF02: Validar que el DNI sea único (lo puedes usar antes de insertar)
    public boolean verificarDniUnico(String dni) {
        String sql = "SELECT COUNT(*) FROM duenos WHERE dni = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, dni);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
