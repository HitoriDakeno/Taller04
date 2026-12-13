package gui;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;

import domain.Audio;

import primordium.ISistema;

/**
 * Panel que muestra la portada, el visualizador y los controles.
 */
public class PanelReproductor extends JPanel {

    private ISistema sistema;

    private JLabel titulo;
    private JLabel subtitulo;
    private JLabel tiempo;
    private JLabel estado;

    private JButton botonPausar;

    private JProgressBar progreso;

    private JComboBox<String> modos;

    private PanelPortada portada;

    private PanelVisualizador visualizador;

    private Audio audioMostrado;

    private Timer temporizador;

    /**
     * Construye la pestaña del reproductor.
     */
    public PanelReproductor(ISistema sistema) {

        this.sistema = sistema;

        audioMostrado = null;

        setLayout(new BorderLayout(10, 10));

        setBorder(javax.swing.BorderFactory.createEmptyBorder( 15, 15, 15, 15));

        // Información del audio.

        JPanel arriba = new JPanel(new GridLayout(2, 1));

        titulo = new JLabel("Nada reproduciéndose",JLabel.CENTER);

        titulo.setFont(titulo.getFont().deriveFont(22f));

        subtitulo = new JLabel("Seleccione un audio desde la Biblioteca.",JLabel.CENTER);

        arriba.add(titulo);

        arriba.add(subtitulo);

        add(arriba, BorderLayout.NORTH);

        // Portada y visualizador.

        JPanel centro = new JPanel(new GridLayout(1, 2, 15, 15));

        portada = new PanelPortada();

        portada.setPreferredSize(new Dimension(250, 250));

        visualizador = new PanelVisualizador();

        visualizador.setBorder(javax.swing.BorderFactory.createTitledBorder("Visualizador de audio (dB)"));

        centro.add(portada);

        centro.add(visualizador);

        add(centro, BorderLayout.CENTER);

        // Barra de progreso y controles.

        JPanel abajo = new JPanel(new BorderLayout(5, 5));

        progreso = new JProgressBar(0, 1000);

        tiempo = new JLabel("00:00 / 00:00",JLabel.CENTER);

        estado = new JLabel("Listo", JLabel.CENTER);

        abajo.add(progreso, BorderLayout.NORTH);

        abajo.add(tiempo, BorderLayout.CENTER);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton anterior = new JButton("⏮ Anterior");

        botonPausar = new JButton("▶ Reanudar");

        JButton siguiente = new JButton("Siguiente ⏭");

        controles.add(anterior);

        controles.add(botonPausar);

        controles.add(siguiente);

        controles.add(new JLabel("Modo:"));

        modos = new JComboBox<String>();

        ArrayList<String> nombres = sistema.obtenerNombresModos();

        for (int i = 0; i < nombres.size(); i++) {

            modos.addItem(nombres.get(i));
        }

        modos.setSelectedItem(sistema.obtenerModo()
        );

        controles.add(modos);

        abajo.add(controles, BorderLayout.SOUTH);

        add(abajo, BorderLayout.SOUTH);

        // Botón anterior.

        anterior.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                sistema.anterior();

                actualizar();
            }
        });

        // Botón pausar o reanudar.

        botonPausar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                sistema.pausarReanudar();

                actualizar();
            }
        });

        // Botón siguiente.

        siguiente.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                sistema.siguiente();

                actualizar();
            }
        });

        // Cambio de estrategia.

        modos.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                String nombre = (String) modos.getSelectedItem();

                if (nombre != null) {

                    sistema.cambiarModo(nombre);
                }
            }
        });

        // Temporizador para progreso, visualizador y final del audio.

        temporizador = new Timer(100,new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                sistema.verificarFinAudio();

                actualizar();
            }
        });

        temporizador.start();
    }

    /**
     * Actualiza la información y el progreso del audio actual.
     */
    private void actualizar() {

        sistema.actualizarEstadisticasTiempo();

        Audio actual = sistema.obtenerAudioActual();

        // Detectar el cambio de audio.

        if (actual != audioMostrado) {

            audioMostrado = actual;

            visualizador.limpiar();

            if (actual == null) {

                titulo.setText("Nada reproduciéndose");

                subtitulo.setText("Seleccione un audio desde la Biblioteca.");

                portada.cargarImagen("");

            } else {

                titulo.setText(actual.getTitulo());

                subtitulo.setText(actual.getInformacionSecundaria()
                );

                portada.cargarImagen(actual.getRutaPortada());
            }
        }

        // Barra de progreso.

        long posicion = sistema.obtenerPosicionActual();

        long duracion = sistema.obtenerDuracionActual();

        if (duracion > 0) {

            int valor = (int) (posicion * 1000 / duracion);

            if (valor > 1000) {
                valor = 1000;
            }

            if (valor < 0) {
                valor = 0;
            }

            progreso.setValue(valor);

        } else {

            progreso.setValue(0);
        }

        tiempo.setText(formatearTiempo(posicion)+ " / " + formatearTiempo(duracion));

        // Estado y visualizador.

        if (sistema.estaReproduciendo()) {

            botonPausar.setText("⏸ Pausar");

            estado.setText("Reproduciendo");

            visualizador.agregarValor(sistema.obtenerDecibelesActuales());

        } else {

            botonPausar.setText("▶ Reanudar");

            if (actual == null) {

                estado.setText("Listo");

            } else if (sistema.estaPausado()) {

                estado.setText("En pausa");

            } else {

                estado.setText("Detenido");
            }
        }
    }

    /**
     * Convierte milisegundos a minutos y segundos.
     */
    private String formatearTiempo(long milisegundos) {

        long segundos = milisegundos / 1000;

        long minutos = segundos / 60;

        segundos = segundos % 60;

        return String.format("%02d:%02d", minutos, segundos);
    }

    /**
     * Detiene el temporizador al cerrar la aplicación.
     */
    public void cerrar() {

        temporizador.stop();
    }
}
