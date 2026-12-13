//David Villalobos - 21.646.173-8 - ICCI
package primordium;


import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import gui.VentanaPrincipal;

/**
 * Punto de entrada de la aplicación SPOOtify.
 */
public class App {
	
	private static SistemaImpl sistema = SistemaImpl.getInstancia();

    /**
     * Carga la biblioteca y abre la ventana principal.
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(new Runnable() {

            @Override
            public void run() {

                VentanaPrincipal.configurarApariencia();


                boolean archivoLeido = cargarBiblioteca(sistema);

                if (!archivoLeido) {

                    JOptionPane.showMessageDialog(null,"No se pudo leer biblioteca.txt. " +
                    "Compruebe que esté en la raíz del proyecto.",  "Error de biblioteca",  
                    JOptionPane.ERROR_MESSAGE);
                }

                VentanaPrincipal ventana = new VentanaPrincipal(sistema);

                ventana.setVisible(true);
            }
        });
    }

    /**
     * Lee biblioteca.txt y envía cada línea válida al sistema.
     */
    private static boolean cargarBiblioteca(ISistema sistema) {

        BufferedReader lector = null;

        boolean correcto = true;

        try {

            lector = new BufferedReader( new FileReader("biblioteca.txt")
            );

            String linea;

            int numeroLinea = 0;

            while ((linea = lector.readLine()) != null) {

                numeroLinea++;

                if (esLineaVacia(linea) || esComentario(linea)) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (!sistema.agregarAudio(datos)) {

                    System.out.println("Se descartó la línea " + numeroLinea  + " de biblioteca.txt.");
                }
            }

        } catch (IOException e) {

            correcto = false;

        } finally {

            if (lector != null) {

                try {
                    lector.close();

                } catch (IOException e) {

                    correcto = false;
                }
            }
        }

        return correcto;
    }

    /**
     * Comprueba si una línea está vacía o tiene solamente espacios.
     */
    private static boolean esLineaVacia(String linea) {

        for (int i = 0; i < linea.length(); i++) {

            char caracter = linea.charAt(i);

            if (caracter != ' ' && caracter != '\t') {
                return false;
            }
        }

        return true;
    }

    /**
     * Detecta comentarios que comienzan con #.
     * Permite que existan espacios antes del símbolo.
     */
    private static boolean esComentario(String linea) {

        int posicion = 0;

        while (posicion < linea.length() && (linea.charAt(posicion) == ' '|| linea.charAt(posicion) == '\t')) {
            posicion++;
        }

        return posicion < linea.length() && linea.charAt(posicion) == '#';
    }
}

