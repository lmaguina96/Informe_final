package view;

import dao.DuenosDAO;
import dao.MascotasDAO;
import model.Duenos;
import model.Mascotas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.JFrame; // Asegúrate de que este import esté presente

public class VentanaGestionMascotas extends JFrame {
	private JComboBox<DuenosWrapper> comboDuenos;
    private JTable tablaMascotas;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombre, txtEspecie, txtRaza, txtColor, txtFechaNacimiento;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;

    private DuenosDAO duenosDAO;
    private MascotasDAO mascotasDAO;
    private int idMascotaSeleccionada = -1;

    public VentanaGestionMascotas() {
        duenosDAO = new DuenosDAO();
        mascotasDAO = new MascotasDAO();

        setTitle("Gestión de Mascotas - VetSys");
        setSize(850, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Superior: Selección de Dueño
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Seleccionar Dueño"));
        panelSuperior.add(new JLabel("Dueño:"));
        comboDuenos = new JComboBox<>();
        cargarDuenos();
        panelSuperior.add(comboDuenos);

        // Panel Central: Formulario y Tabla
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));

        // Panel del formulario
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 5, 5));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la Mascota"));
        panelFormulario.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelFormulario.add(txtNombre);
        panelFormulario.add(new JLabel("Especie:"));
        txtEspecie = new JTextField();
        panelFormulario.add(txtEspecie);
        panelFormulario.add(new JLabel("Raza:"));
        txtRaza = new JTextField();
        panelFormulario.add(txtRaza);
        panelFormulario.add(new JLabel("Color:"));
        txtColor = new JTextField();
        panelFormulario.add(txtColor);
        panelFormulario.add(new JLabel("Fecha Nacimiento (yyyy-MM-dd):"));
        txtFechaNacimiento = new JTextField();
        panelFormulario.add(txtFechaNacimiento);

        // Panel de botones
        JPanel panelBotones = new JPanel();
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        
        JPanel panelFormularioCompleto = new JPanel(new BorderLayout());
        panelFormularioCompleto.add(panelFormulario, BorderLayout.CENTER);
        panelFormularioCompleto.add(panelBotones, BorderLayout.SOUTH);

        panelCentral.add(panelFormularioCompleto, BorderLayout.NORTH);

        // Tabla para mostrar las mascotas
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Especie", "Raza", "Fecha Nac."}, 0);
        tablaMascotas = new JTable(modeloTabla);
        panelCentral.add(new JScrollPane(tablaMascotas), BorderLayout.CENTER);

        // Layout principal
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        
        // --- LÓGICA DE EVENTOS ---
        
        comboDuenos.addActionListener(e -> actualizarTablaMascotas());
        btnGuardar.addActionListener(e -> guardarMascota());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnEliminar.addActionListener(e -> eliminarMascota());
        btnActualizar.addActionListener(e -> actualizarMascota());

        tablaMascotas.getSelectionModel().addListSelectionListener(e -> {
            if (tablaMascotas.getSelectedRow() != -1) {
                int fila = tablaMascotas.getSelectedRow();
                idMascotaSeleccionada = (int) modeloTabla.getValueAt(fila, 0);
                txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
                txtEspecie.setText((String) modeloTabla.getValueAt(fila, 2));
                txtRaza.setText((String) modeloTabla.getValueAt(fila, 3));
                txtFechaNacimiento.setText(modeloTabla.getValueAt(fila, 4).toString());
            }
        });

        // Cargar mascotas del primer dueño al iniciar
        if (comboDuenos.getItemCount() > 0) {
            comboDuenos.setSelectedIndex(0);
        }
    }
    
    private void cargarDuenos() {
        List<Duenos> duenos = duenosDAO.listarDuenios();
        for (Duenos dueno : duenos) {
            // Sobrescribimos toString en un wrapper para mostrar nombre y DNI
            comboDuenos.addItem(new DuenosWrapper(dueno));
        }
    }
    
    private void actualizarTablaMascotas() {
        modeloTabla.setRowCount(0);
        DuenosWrapper wrapper = (DuenosWrapper) comboDuenos.getSelectedItem();
        if (wrapper != null) {
            List<Mascotas> mascotas = mascotasDAO.listarMascotasPorDueno(wrapper.getDueno().getId());
            for (Mascotas m : mascotas) {
                modeloTabla.addRow(new Object[]{m.getIdMascota(), m.getNombre(), m.getEspecie(), m.getRaza(), m.getFechaNacimiento()});
            }
        }
    }

    private void guardarMascota() {
        DuenosWrapper wrapper = (DuenosWrapper) comboDuenos.getSelectedItem();
        if (wrapper == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un dueño.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if(txtNombre.getText().trim().isEmpty() || txtFechaNacimiento.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y Fecha de Nacimiento son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Date fechaNac = new SimpleDateFormat("yyyy-MM-dd").parse(txtFechaNacimiento.getText());
            Mascotas mascota = new Mascotas(0, wrapper.getDueno().getId(), txtNombre.getText(), txtEspecie.getText(), 
                                            txtRaza.getText(), txtColor.getText(), fechaNac);
            
            if (mascotasDAO.agregarMascota(mascota)) {
                JOptionPane.showMessageDialog(this, "Mascota registrada con éxito.");
                actualizarTablaMascotas();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar la mascota.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use yyyy-MM-dd.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarMascota() {
        if (idMascotaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una mascota de la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Date fechaNac = new SimpleDateFormat("yyyy-MM-dd").parse(txtFechaNacimiento.getText());
            DuenosWrapper wrapper = (DuenosWrapper) comboDuenos.getSelectedItem();
            Mascotas mascota = new Mascotas(idMascotaSeleccionada, wrapper.getDueno().getId(), txtNombre.getText(), txtEspecie.getText(), 
                                            txtRaza.getText(), txtColor.getText(), fechaNac);

            if (mascotasDAO.actualizarMascota(mascota)) {
                JOptionPane.showMessageDialog(this, "Mascota actualizada con éxito.");
                actualizarTablaMascotas();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar la mascota.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use yyyy-MM-dd.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarMascota() {
        if (idMascotaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una mascota de la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Seguro que desea eliminar esta mascota?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (mascotasDAO.eliminarMascota(idMascotaSeleccionada)) {
                JOptionPane.showMessageDialog(this, "Mascota eliminada con éxito.");
                actualizarTablaMascotas();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar la mascota.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void limpiarCampos() {
        txtNombre.setText("");
        txtEspecie.setText("");
        txtRaza.setText("");
        txtColor.setText("");
        txtFechaNacimiento.setText("");
        idMascotaSeleccionada = -1;
        tablaMascotas.clearSelection();
    }
    
    // Clase interna para mostrar un texto legible en el JComboBox
    private class DuenosWrapper {
        private Duenos dueno;
        public DuenosWrapper(Duenos dueno) { this.dueno = dueno; }
        public Duenos getDueno() { return dueno; }
        @Override
        public String toString() {
            return dueno.getNombres() + " " + dueno.getApellidos() + " (" + dueno.getDni() + ")";
        }
    }
}
