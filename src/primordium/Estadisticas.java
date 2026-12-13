package primordium;

import java.util.ArrayList;

import domain.Audio;

/**
 * Almacena las reproducciones, saltos y tiempos de los audios.
 */
public class Estadisticas {

    private ArrayList<Audio> audios;

    private ArrayList<Integer> reproducciones;

    private ArrayList<Integer> saltos;

    private ArrayList<Long> tiempos;

    /**
     * Constructor de las estadísticas.
     */
    public Estadisticas() {

        audios = new ArrayList<Audio>();

        reproducciones = new ArrayList<Integer>();

        saltos = new ArrayList<Integer>();

        tiempos = new ArrayList<Long>();
    }

    /**
     * Busca un audio y devuelve su posición.
     */
    private int buscarAudio(Audio audio) {

        for (int i = 0; i < audios.size(); i++) {

            if (audios.get(i) == audio) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Registra una nueva reproducción.
     */
    public void registrarReproduccion(Audio audio) {

        if (audio == null) {
            return;
        }

        int posicion = buscarAudio(audio);

        if (posicion == -1) {

            audios.add(audio);

            reproducciones.add(1);

            saltos.add(0);

            tiempos.add(0L);

        } else {

            reproducciones.set(posicion,reproducciones.get(posicion) + 1
            );
        }
    }

    /**
     * Registra que un audio fue saltado.
     */
    public void registrarSalto(Audio audio) {

        if (audio == null) {
            return;
        }

        int posicion = buscarAudio(audio);

        if (posicion == -1) {

            audios.add(audio);

            reproducciones.add(0);

            saltos.add(1);

            tiempos.add(0L);

        } else {

            saltos.set(posicion,saltos.get(posicion) + 1
            );
        }
    }

    /**
     * Suma el tiempo reproducido en milisegundos.
     */
    public void sumarTiempo(Audio audio, long milisegundos) {

        if (audio == null || milisegundos <= 0) {
            return;
        }

        int posicion = buscarAudio(audio);

        if (posicion == -1) {

            audios.add(audio);

            reproducciones.add(0);

            saltos.add(0);

            tiempos.add(milisegundos);

        } else {

            tiempos.set(
                    posicion,
                    tiempos.get(posicion) + milisegundos
            );
        }
    }

    /**
     * Obtiene la cantidad de reproducciones de un audio.
     */
    public int obtenerReproducciones(Audio audio) {

        int posicion = buscarAudio(audio);

        if (posicion == -1) {
            return 0;
        }

        return reproducciones.get(posicion);
    }

    /**
     * Obtiene la cantidad de saltos de un audio.
     */
    public int obtenerSaltos(Audio audio) {

        int posicion = buscarAudio(audio);

        if (posicion == -1) {
            return 0;
        }

        return saltos.get(posicion);
    }

    /**
     * Calcula todos los milisegundos reproducidos.
     */
    public long obtenerTiempoTotal() {

        long total = 0;

        for (int i = 0; i < tiempos.size(); i++) {

            total = total + tiempos.get(i);
        }

        return total;
    }
}
