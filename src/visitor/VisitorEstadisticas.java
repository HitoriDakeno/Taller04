package visitor;


import java.util.ArrayList;

import domain.Cancion;
import domain.EpisodioPodcast;

import primordium.Estadisticas;

/**
 * Visitor encargado de calcular las estadísticas de Wrapped.
 */
public class VisitorEstadisticas implements VisitorAudio {

    private Estadisticas estadisticas;

    private Cancion masEscuchada;
    private Cancion masSaltada;

    private int mayorReproducciones;
    private int mayorSaltos;

    private ArrayList<String> artistas;
    private ArrayList<Integer> reproduccionesArtistas;

    private int cancionesDistintas;

    /**
     * Construye el visitante con las estadísticas del sistema.
     */
    public VisitorEstadisticas(Estadisticas estadisticas) {

        this.estadisticas = estadisticas;

        artistas = new ArrayList<String>();

        reproduccionesArtistas = new ArrayList<Integer>();

        mayorReproducciones = 0;

        mayorSaltos = 0;

        cancionesDistintas = 0;
    }

    @Override
    public void visitar(Cancion cancion) {

        int reproducciones = estadisticas.obtenerReproducciones(cancion);

        int saltos = estadisticas.obtenerSaltos(cancion);

        if (reproducciones > 0) {
            cancionesDistintas++;
        }

        // Canción más escuchada.

        if (reproducciones > mayorReproducciones) {

            mayorReproducciones = reproducciones;

            masEscuchada = cancion;
        }

        // Canción más saltada.

        if (saltos > mayorSaltos) {

            mayorSaltos = saltos;

            masSaltada = cancion;
        }

        // Buscar si el artista ya se encuentra registrado.

        int posicion = -1;

        for (int i = 0; i < artistas.size(); i++) {

            if (artistas.get(i).equalsIgnoreCase(cancion.getArtista())) {

                posicion = i;

                break;
            }
        }

        if (posicion == -1) {

            artistas.add(cancion.getArtista());

            reproduccionesArtistas.add(reproducciones);

        } else {

            int anterior = reproduccionesArtistas.get(posicion);

            reproduccionesArtistas.set(posicion, anterior + reproducciones
            );
        }
    }

    @Override
    public void visitar(EpisodioPodcast episodio) {

        // Las estadísticas adicionales elegidas
        // corresponden a las canciones.
    }

    /**
     * Obtiene el nombre de la canción más escuchada.
     */
    public String obtenerMasEscuchada() {

        if (masEscuchada == null) {
            return "Sin reproducciones";
        }

        return masEscuchada.getTitulo();
    }

    /**
     * Obtiene el nombre de la canción más saltada.
     */
    public String obtenerMasSaltada() {

        if (masSaltada == null) {
            return "Sin canciones saltadas";
        }

        return masSaltada.getTitulo();
    }

    /**
     * Busca el artista con más reproducciones.
     * En caso de empate se conserva el primero.
     */
    public String obtenerArtistaMasEscuchado() {

        int mayor = 0;

        String nombre = "Sin reproducciones";

        for (int i = 0; i < artistas.size(); i++) {

            if (reproduccionesArtistas.get(i) > mayor) {

                mayor = reproduccionesArtistas.get(i);

                nombre = artistas.get(i);
            }
        }

        return nombre;
    }

    public int getCancionesDistintas() {
        return cancionesDistintas;
    }

    public int getMayorSaltos() {
        return mayorSaltos;
    }
}
