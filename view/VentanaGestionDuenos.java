package view;

import dao.DuenosDAO;
import model.Duenos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class VentanaGestionDuenos extends JFrame {
    private DuenosDAO duenosDAO;
    private JTextField txtDni, txtNombres, txtApellidos, txtTelefono, txtDireccion;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JTable tablaDuenos;
    private DefaultTableModel modeloTabla;
    private int idSeleccionado = -1;

    public VentanaGestionDuenos() {
        duenosDAO = new DuenosDAO();
        
        setTitle("Gestión de Dueños - VetSys");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Panel del formulario
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 10, 10));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Dueño"));

        panelFormulario.add(new JLabel("DNI:"));
        txtDni = new JTextField();
        panelFormulario.add(txtDni);

        panelFormulario.add(new JLabel("Nombres:"));
        txtNombres = new JTextField();
        panelFormulario.add(txtNombres);

        panelFormulario.add(new JLabel("Apellidos:"));
        txtApellidos = new JTextField();
        panelFormulario.add(txtApellidos);
        
        panelFormulario.add(new JLabel("Teléfono:"));
        txtTelefono = new JTextField();
        panelFormulario.add(txtTelefono);

        panelFormulario.add(new JLabel("Dirección:"));
        txtDireccion = new JTextField();
        panelFormulario.add(txtDireccion);
        
        // Panel de botones
        JPanel panelBotones = new JPanel();
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar"); // RF36
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        
        // Tabla para mostrar los dueños
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "DNI", "Nombres", "Apellidos", "Teléfono"}, 0);
        tablaDuenos = new JTable(modeloTabla);
        actualizarTabla();

        // Layout principal
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout(10, 10));
        contentPane.add(panelFormulario, BorderLayout.NORTH);
        contentPane.add(new JScrollPane(tablaDuenos), BorderLayout.CENTER);
        contentPane.add(panelBotones, BorderLayout.SOUTH);

        // --- LÓGICA DE EVENTOS ---

        btnGuardar.addActionListener(e -> guardarDuenio());
        btnActualizar.addActionListener(e -> actualizarDuenio());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnEliminar.addActionListener(e -> eliminarDuenio());
        
        // Evento para seleccionar una fila de la tabla
        tablaDuenos.getSelectionModel().addListSelectionListener(event -> {
            if (tablaDuenos.getSelectedRow() != -1) {
                int filaSeleccionada = tablaDuenos.getSelectedRow();
                idSeleccionado = Integer.parseInt(modeloTabla.getValueAt(filaSeleccionada, 0).toString());
                
                txtDni.setText(modeloTabla.getValueAt(filaSeleccionada, 1).toString());
                txtNombres.setText(modeloTabla.getValueAt(filaSeleccionada, 2).toString());
                txtApellidos.setText(modeloTabla.getValueAt(filaSeleccionada, 3).toString());
                txtTelefono.setText(modeloTabla.getValueAt(filaSeleccionada, 4) != null ? modeloTabla.getValueAt(filaSeleccionada, 4).toString() : "");

                // Para obtener la dirección, necesitarías hacer otra consulta o incluirla en la tabla
                // Por simplicidad, aquí se deja en blanco al seleccionar.
                txtDireccion.setText(""); 
            }
        });
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0); // Limpiar tabla
        List<Duenos> duenos = duenosDAO.listarDuenios();
        for (Duenos d : duenos) {
            modeloTabla.addRow(new Object[]{d.getId(), d.getDni(), d.getNombres(), d.getApellidos(), d.getTelefono()});
        }
    }

    private void guardarDuenio() {
        if (!validarCampos()) return;
        
        if (!duenosDAO.verificarDniUnico(txtDni.getText())) { // RF02
            JOptionPane.showMessageDialog(this, "El DNI ingresado ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Duenos dueno = new Duenos();
        dueno.setDni(txtDni.getText());
        dueno.setNombres(txtNombres.getText());
        dueno.setApellidos(txtApellidos.getText());
        dueno.setTelefono(txtTelefono.getText());
        dueno.setDireccion(txtDireccion.getText());

        if (duenosDAO.agregarDuenio(dueno)) {
            JOptionPane.showMessageDialog(this, "Dueño registrado con éxito."); // RF34
            actualizarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar al dueño.", "Error", JOptionPane.ERROR_MESSAGE); // RF35
        }
    }

    private void actualizarDuenio() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un dueño de la tabla para actualizar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCampos()) return;
        
        Duenos dueno = new Duenos();
        dueno.setId(idSeleccionado);
        dueno.setDni(txtDni.getText());
        dueno.setNombres(txtNombres.getText());
        dueno.setApellidos(txtApellidos.getText());
        dueno.setTelefono(txtTelefono.getText());
        dueno.setDireccion(txtDireccion.getText());

        if (duenosDAO.actualizarDuenio(dueno)) {
            JOptionPane.showMessageDialog(this, "Datos del dueño actualizados con éxito.");
            actualizarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar los datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarDuenio() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un dueño de la tabla para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar a este dueño?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION); // RF34
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (duenosDAO.eliminarDuenioLogico(idSeleccionado)) {
                JOptionPane.showMessageDialog(this, "Dueño eliminado con éxito.");
                actualizarTabla();
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar al dueño.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validarCampos() {
        if (txtDni.getText().trim().isEmpty() || txtNombres.getText().trim().isEmpty() || txtApellidos.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Los campos DNI, Nombres y Apellidos son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtDni.getText().trim().length() != 8) {
            JOptionPane.showMessageDialog(this, "El DNI debe tener 8 dígitos.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void limpiarCampos() {
        txtDni.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
        idSeleccionado = -1;
        tablaDuenos.clearSelection();
    }
}