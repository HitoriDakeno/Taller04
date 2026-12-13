package gui;


import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.awt.image.BufferedImage;

import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Panel encargado de mostrar la imagen de portada del audio.
 */
public class PanelPortada extends JPanel {

    private BufferedImage imagen;

    /**
     * Construye el panel de portada.
     */
    public PanelPortada() {

        imagen = null;

        setBackground(new Color(30, 26, 42));

        setPreferredSize(new java.awt.Dimension(240, 240)
        );
    }

    /**
     * Carga una imagen desde la ruta entregada.
     * Si falla, se utiliza una portada predeterminada.
     */
    public void cargarImagen(String ruta) {

        imagen = null;

        try {

            if (ruta != null && ruta.length() > 0) {

                imagen = ImageIO.read(new File(ruta));
            }

        } catch (Exception e) {

            imagen = null;
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        if (imagen != null) {

            double escala = Math.min(getWidth() / (double) imagen.getWidth(), getHeight() / (double) imagen.getHeight()
            );

            int ancho = (int) (imagen.getWidth() * escala);

            int alto = (int) (imagen.getHeight() * escala);

            int x = (getWidth() - ancho) / 2;

            int y = (getHeight() - alto) / 2;

            g2.drawImage(imagen,x,y,ancho,alto,null);

        } else {

            // Portada predeterminada.

            g2.setColor(new Color(83, 55, 125));

            g2.fillRoundRect(10,10, getWidth() - 20,getHeight() - 20,25,25);

            g2.setColor(new Color(225, 205, 255));

            g2.setFont(new Font("SansSerif", Font.BOLD, 65)
            );

            String nota = "♫";

            int x = (getWidth()- g2.getFontMetrics().stringWidth(nota)) / 2;

            g2.drawString(nota,x,getHeight() / 2 + 20);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));

            String texto = "SPOOtify";

            int tx = (getWidth()- g2.getFontMetrics().stringWidth(texto)) / 2;

            g2.drawString(texto,tx, getHeight() - 25);
        }

        g2.dispose();
    }
}
