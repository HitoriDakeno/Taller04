package gui;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import primordium.ISistema;

/**
 * Ventana principal que contiene las cinco pestañas de SPOOtify.
 */
public class VentanaPrincipal extends JFrame {

    private PanelReproductor panelReproductor;

    private PanelWrapped panelWrapped;

    private ISistema sistema;

    /**
     * Construye la ventana y agrega todos los paneles.
     */
    public VentanaPrincipal(ISistema sistema) {

        super("SPOOtify - Reproductor local");

        this.sistema = sistema;

        setSize(1000, 680);

        setMinimumSize(new java.awt.Dimension(850, 580));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        JLabel encabezado = new JLabel("SPOOtify  ♪",SwingConstants.CENTER);

        encabezado.setFont(new Font("Arial", Font.BOLD, 28)
        );

        encabezado.setForeground(new Color(175, 125, 225));

        encabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 10, 12, 10));

        add(encabezado, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();

        pestanas.addTab("Biblioteca",new PanelBiblioteca(sistema));

        pestanas.addTab("Playlists",new PanelPlaylists(sistema));

        panelReproductor = new PanelReproductor(sistema);

        pestanas.addTab("Reproductor",panelReproductor);

        pestanas.addTab("Ecualizador",new PanelEcualizador(sistema));

        panelWrapped = new PanelWrapped(sistema);

        pestanas.addTab("Wrapped", panelWrapped);

        add(pestanas, BorderLayout.CENTER);

        // Liberar recursos al cerrar el programa.

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                panelReproductor.cerrar();

                panelWrapped.cerrar();

                sistema.detenerReproduccion();
            }
        });
    }

    /**
     * Configura la apariencia visual de Swing.
     */
    public static void configurarApariencia() {

        try {

            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        } catch (Exception e) {

            // Se conserva la apariencia predeterminada.
        }
    }
}