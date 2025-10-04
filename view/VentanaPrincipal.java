package view;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        setTitle("VetSys - Sistema de Gestión Veterinaria");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Crear la barra de menú // RF37
        JMenuBar menuBar = new JMenuBar();
        
        // Menú de Gestión
        JMenu menuGestion = new JMenu("Gestión");
        JMenuItem itemGestionDuenos = new JMenuItem("Gestionar Dueños");
        JMenuItem itemGestionMascotas = new JMenuItem("Gestionar Mascotas");
        JMenuItem itemGestionCitas = new JMenuItem("Gestionar Citas");
        
        menuGestion.add(itemGestionDuenos);
        menuGestion.add(itemGestionMascotas);
        menuGestion.add(itemGestionCitas);
        
        // Menú de Ayuda
        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de..."); // RF40
        menuAyuda.add(itemAcercaDe);
        
        menuBar.add(menuGestion);
        menuBar.add(menuAyuda);
        setJMenuBar(menuBar);

        // --- LÓGICA DE EVENTOS ---
        
     // --- LÓGICA DE EVENTOS ---

        itemGestionDuenos.addActionListener(e -> {
            VentanaGestionDuenos ventanaDuenos = new VentanaGestionDuenos();
            ventanaDuenos.setVisible(true);
        });

        // MODIFICACIÓN AQUÍ
        itemGestionMascotas.addActionListener(e -> {
            VentanaGestionMascotas ventanaMascotas = new VentanaGestionMascotas();
            ventanaMascotas.setVisible(true);
        });
        
        itemGestionCitas.addActionListener(e -> {
            VentanaGestionCitas ventanaCitas = new VentanaGestionCitas();
            ventanaCitas.setVisible(true);
        });
        
        itemAcercaDe.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, 
                "VetSys - Sistema de Gestión Veterinaria\nVersión 1.0\n\nDesarrollado por:\n" +
                "- Jonathan Pita\n- Laura Pillaca\n- Pablo Díaz\n- Manuel Martell\n- Luis Maguiña\n\n" +
                "Curso: Técnicas de Programación Orientada a Objetos - 2025",
                "Acerca de VetSys", 
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
}