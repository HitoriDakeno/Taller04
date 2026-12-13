package gui;


import java.awt.GridLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import primordium.ISistema;

/**
 * Panel que presenta las estadísticas de Wrapped.
 */
public class PanelWrapped extends JPanel {

    private ISistema sistema;

    private JLabel minutos;
    private JLabel masEscuchada;
    private JLabel masSaltada;
    private JLabel artista;
    private JLabel distintas;

    private Timer temporizador;

    /**
     * Construye la pestaña de estadísticas.
     */
    public PanelWrapped(ISistema sistema) {

        this.sistema = sistema;

        setLayout(new GridLayout(5, 1, 10, 10));

        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        minutos = crearEtiqueta();

        masEscuchada = crearEtiqueta();

        masSaltada = crearEtiqueta();

        artista = crearEtiqueta();

        distintas = crearEtiqueta();

        add(minutos);

        add(masEscuchada);

        add(masSaltada);

        add(artista);

        add(distintas);

        actualizar();

        temporizador = new Timer(1000,new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                actualizar();
            }
        });

        temporizador.start();
    }

    /**
     * Crea una etiqueta con borde para las estadísticas.
     */
    private JLabel crearEtiqueta() {

        JLabel etiqueta = new JLabel("",SwingConstants.CENTER);

        etiqueta.setBorder(BorderFactory.createEtchedBorder()
        );

        etiqueta.setFont(etiqueta.getFont().deriveFont(16f)
        );

        return etiqueta;
    }

    /**
     * Actualiza los valores que aparecen en Wrapped.
     */
    public void actualizar() {

        sistema.actualizarEstadisticasTiempo();

        String[] datos = sistema.obtenerEstadisticasWrapped();

        minutos.setText("Minutos reproducidos: " + datos[0]);

        masEscuchada.setText("Canción más escuchada: " + datos[1]);

        masSaltada.setText("Canción más saltada: " + datos[2]);

        artista.setText("Artista más escuchado: " + datos[3]);

        distintas.setText("Canciones distintas reproducidas: " + datos[4]);
    }

    /**
     * Detiene el temporizador al cerrar la aplicación.
     */
    public void cerrar() {

        temporizador.stop();
    }
}
