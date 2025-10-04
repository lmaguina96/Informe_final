package view;

import dao.CitasDAO;
import dao.HistorialesClinicosDAO;
import model.HistorialesClinicos;

import javax.swing.*;
import java.awt.*;
import java.util.Date;

public class VentanaRegistroHistorial extends JDialog {
    private JTextArea txtDiagnostico, txtTratamiento, txtObservaciones;
    private JButton btnGuardar;
    private HistorialesClinicosDAO historialesDAO;
    private CitasDAO citasDAO;
    private int idCita, idMascota;
    private Runnable onSaveCallback; // Para refrescar la tabla de citas

    public VentanaRegistroHistorial(JFrame owner, int idCita, int idMascota, Runnable onSaveCallback) {
        super(owner, "Registrar Historial Clínico", true); // true para que sea modal
        this.idCita = idCita;
        this.idMascota = idMascota;
        this.onSaveCallback = onSaveCallback;
        this.historialesDAO = new HistorialesClinicosDAO();
        this.citasDAO = new CitasDAO();

        setSize(400, 300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel panelCampos = new JPanel(new GridLayout(3, 2, 5, 5));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelCampos.add(new JLabel("Diagnóstico:"));
        txtDiagnostico = new JTextArea(3, 20);
        panelCampos.add(new JScrollPane(txtDiagnostico));

        panelCampos.add(new JLabel("Tratamiento:"));
        txtTratamiento = new JTextArea(3, 20);
        panelCampos.add(new JScrollPane(txtTratamiento));

        panelCampos.add(new JLabel("Observaciones:"));
        txtObservaciones = new JTextArea(3, 20);
        panelCampos.add(new JScrollPane(txtObservaciones));
        
        btnGuardar = new JButton("Guardar Historial y Completar Cita");
        
        add(panelCampos, BorderLayout.CENTER);
        add(btnGuardar, BorderLayout.SOUTH);

        btnGuardar.addActionListener(e -> guardarHistorial());
    }

    private void guardarHistorial() {
        if (txtDiagnostico.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El diagnóstico es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Crear el objeto Historial
        HistorialesClinicos historial = new HistorialesClinicos();
        historial.setIdMascota(idMascota);
        historial.setIdCita(idCita);
        historial.setFechaVisita(new Date()); // Fecha y hora actual
        historial.setDiagnostico(txtDiagnostico.getText());
        historial.setTratamiento(txtTratamiento.getText());
        historial.setObservaciones(txtObservaciones.getText());

        // 2. Guardar el historial en la BD
        boolean historialGuardado = historialesDAO.agregarHistorial(historial);
        
        // 3. Actualizar el estado de la cita a "Completada"
        boolean citaActualizada = citasDAO.actualizarEstadoCita(idCita, "Completada");

        if (historialGuardado && citaActualizada) {
            JOptionPane.showMessageDialog(this, "Historial guardado y cita completada exitosamente.");
            onSaveCallback.run(); // Llama al método para refrescar la tabla de citas
            dispose(); // Cierra esta ventana
        } else {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al guardar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}