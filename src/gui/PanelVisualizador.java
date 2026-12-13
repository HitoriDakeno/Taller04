package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import java.util.ArrayList;

import javax.swing.JPanel;

/**
 * Panel que dibuja los decibeles del audio con respecto al tiempo.
 */
public class PanelVisualizador extends JPanel {

    private ArrayList<Double> historial;

    /**
     * Construye el visualizador.
     */
    public PanelVisualizador() {

        historial = new ArrayList<Double>();

        setBackground(new Color(24, 24, 31));

        setPreferredSize(new java.awt.Dimension(400, 240)
        );
    }

    /**
     * Agrega un valor de decibeles al historial.
     */
    public void agregarValor(double decibeles) {

        if (decibeles < -60) {
            decibeles = -60;
        }

        if (decibeles > 0) {
            decibeles = 0;
        }

        historial.add(decibeles);

        // 50 valores a intervalos de 100 ms equivalen
        // aproximadamente a cinco segundos.

        while (historial.size() > 50) {

            historial.remove(0);
        }

        repaint();
    }

    /**
     * Limpia el gráfico al cambiar de audio.
     */
    public void limpiar() {

        historial.clear();

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON
        );

        int ancho = getWidth();

        int alto = getHeight();

        // Dibujar líneas horizontales del gráfico.

        g2.setColor(new Color(65, 65, 75));

        for (int i = 1; i <= 3; i++) {

            g2.drawLine(0,alto * i / 4,ancho,alto * i / 4);
        }

        g2.setColor(Color.LIGHT_GRAY);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));

        g2.drawString("0 dB", 8, 16);

        g2.drawString("-60 dB", 8, alto - 8);

        g2.drawString( "Tiempo: últimos 5 segundos", 8,alto - 22);

        // Dibujar los puntos del historial.

        if (historial.size() > 1) {

            int[] x = new int[historial.size()];

            int[] y = new int[historial.size()];

            for (int i = 0; i < historial.size(); i++) {

                x[i] = 8 + i * (ancho - 16) / 49;

                y[i] = alto - 30 - (int) ((historial.get(i) + 60) / 60.0 * (alto - 55)
                );
            }

            g2.setColor(new Color(190, 130, 240));

            g2.setStroke(new BasicStroke(2.5f));

            g2.drawPolyline(x,y, historial.size());

        } else {

            g2.setColor(Color.LIGHT_GRAY);

            g2.drawString("Esperando audio...", 15,alto / 2
            );
        }

        g2.dispose();
    }
}
