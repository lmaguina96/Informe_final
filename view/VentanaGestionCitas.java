package view;

import dao.CitasDAO;
import model.Citas;
import model.Mascotas;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class VentanaGestionCitas extends JFrame {
    private JComboBox<MascotaWrapper> comboMascotas;
    private JTextField txtFecha, txtHora, txtMotivo;
    private JButton btnBuscar, btnAgendar, btnCancelarCita, btnCompletarCita;
    private JTable tablaCitas;
    private DefaultTableModel modeloTabla;
    private CitasDAO citasDAO;
    private int idCitaSeleccionada = -1;

    public VentanaGestionCitas() {
        citasDAO = new CitasDAO();
        setTitle("Gestión de Citas - VetSys");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel de Agendar Cita
        JPanel panelAgendar = new JPanel();
        panelAgendar.setBorder(BorderFactory.createTitledBorder("Agendar Nueva Cita"));
        panelAgendar.setLayout(new GridLayout(4, 2, 10, 10));
        
        panelAgendar.add(new JLabel("Mascota:"));
        comboMascotas = new JComboBox<>();
        cargarMascotas();
        panelAgendar.add(comboMascotas);
        
        panelAgendar.add(new JLabel("Fecha (yyyy-MM-dd):"));
        txtFecha = new JTextField();
        panelAgendar.add(txtFecha);
        
        panelAgendar.add(new JLabel("Hora (HH:mm):"));
        txtHora = new JTextField();
        panelAgendar.add(txtHora);
        
        panelAgendar.add(new JLabel("Motivo:"));
        txtMotivo = new JTextField();
        panelAgendar.add(txtMotivo);

        // Panel de Agenda del Día
        JPanel panelAgenda = new JPanel(new BorderLayout(10, 10));
        panelAgenda.setBorder(BorderFactory.createTitledBorder("Agenda del Día"));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Ver citas para la fecha:"));
        JTextField txtBusquedaFecha = new JTextField(10);
        // Poner la fecha de hoy por defecto
        txtBusquedaFecha.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        panelBusqueda.add(txtBusquedaFecha);
        btnBuscar = new JButton("Buscar");
        panelBusqueda.add(btnBuscar);
        
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Hora", "Mascota", "Dueño", "Motivo", "Estado"}, 0);
        tablaCitas = new JTable(modeloTabla);
        
        panelAgenda.add(panelBusqueda, BorderLayout.NORTH);
        panelAgenda.add(new JScrollPane(tablaCitas), BorderLayout.CENTER);

        // Panel de Acciones
        JPanel panelAcciones = new JPanel();
        btnAgendar = new JButton("Agendar Cita");
        btnCancelarCita = new JButton("Cancelar Cita Seleccionada");
        btnCompletarCita = new JButton("Marcar como Completada");
        panelAcciones.add(btnAgendar);
        panelAcciones.add(btnCancelarCita);
        panelAcciones.add(btnCompletarCita);

        // Añadir paneles a la ventana
        add(panelAgendar, BorderLayout.NORTH);
        add(panelAgenda, BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);

        // --- LÓGICA DE EVENTOS ---

        btnBuscar.addActionListener(e -> buscarCitas(txtBusquedaFecha.getText()));
        btnAgendar.addActionListener(e -> agendarCita());
        
        tablaCitas.getSelectionModel().addListSelectionListener(e -> {
            if (tablaCitas.getSelectedRow() != -1) {
                idCitaSeleccionada = (int) modeloTabla.getValueAt(tablaCitas.getSelectedRow(), 0);
            }
        });
        
        btnCancelarCita.addActionListener(e -> actualizarEstado("Cancelada"));
        btnCompletarCita.addActionListener(e -> {
            if (idCitaSeleccionada == -1) {
                JOptionPane.showMessageDialog(this, "Por favor, seleccione una cita de la tabla.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Obtener el id_mascota asociado a esta cita
            int idMascota = citasDAO.obtenerIdMascotaPorIdCita(idCitaSeleccionada);
            if (idMascota != -1) {
                // Creamos una función lambda para que la ventana de historial pueda refrescar la tabla de citas
                Runnable refrescarTabla = () -> buscarCitas(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
                
                // Abrir la ventana de registro de historial
                VentanaRegistroHistorial ventanaHistorial = new VentanaRegistroHistorial(this, idCitaSeleccionada, idMascota, refrescarTabla);
                ventanaHistorial.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo encontrar la mascota asociada a esta cita.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Cargar citas del día actual al abrir
        buscarCitas(txtBusquedaFecha.getText());
    }

    private void cargarMascotas() {
        List<Mascotas> mascotas = citasDAO.listarTodasLasMascotas();
        for (Mascotas m : mascotas) {
            comboMascotas.addItem(new MascotaWrapper(m));
        }
    }

    private void buscarCitas(String fechaStr) {
        try {
            Date fecha = new SimpleDateFormat("yyyy-MM-dd").parse(fechaStr);
            modeloTabla.setRowCount(0); // Limpiar tabla
            List<Object[]> citas = citasDAO.listarCitasPorFecha(fecha);
            for (Object[] cita : citas) {
                modeloTabla.addRow(cita);
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha de búsqueda incorrecto. Use yyyy-MM-dd.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agendarCita() {
        try {
            MascotaWrapper wrapper = (MascotaWrapper) comboMascotas.getSelectedItem();
            Date fecha = new SimpleDateFormat("yyyy-MM-dd").parse(txtFecha.getText());
            // Para la hora, necesitamos un objeto Time
            Date horaParsed = new SimpleDateFormat("HH:mm").parse(txtHora.getText());
            Time hora = new Time(horaParsed.getTime());
            
            Citas nuevaCita = new Citas();
            nuevaCita.setIdMascota(wrapper.getMascota().getIdMascota());
            nuevaCita.setFechaCita(fecha);
            nuevaCita.setHoraCita(hora);
            nuevaCita.setMotivo(txtMotivo.getText());
            
            if (citasDAO.agregarCita(nuevaCita)) {
                JOptionPane.showMessageDialog(this, "Cita agendada con éxito.");
                buscarCitas(new SimpleDateFormat("yyyy-MM-dd").format(new Date())); // Actualizar a la agenda de hoy
            } else {
                JOptionPane.showMessageDialog(this, "El horario seleccionado ya está ocupado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha (yyyy-MM-dd) u hora (HH:mm) incorrecto.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inesperado al agendar la cita.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarEstado(String estado) {
        if (idCitaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione una cita de la tabla.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (citasDAO.actualizarEstadoCita(idCitaSeleccionada, estado)) {
            JOptionPane.showMessageDialog(this, "El estado de la cita ha sido actualizado a '" + estado + "'.");
            idCitaSeleccionada = -1;
            buscarCitas(new SimpleDateFormat("yyyy-MM-dd").format(new Date())); // Actualizar
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar el estado de la cita.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Clase interna para mostrar un texto legible en el JComboBox
    private class MascotaWrapper {
        private Mascotas mascota;
        public MascotaWrapper(Mascotas mascota) { this.mascota = mascota; }
        public Mascotas getMascota() { return mascota; }
        @Override
        public String toString() {
            return mascota.getNombre() + " (" + mascota.getEspecie() + ")";
        }
    }
}