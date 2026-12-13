package domain;


package dominio;

import java.util.ArrayList;

/**
 * Representa un podcast que agrupa sus episodios.
 */
public class Podcast {

    private String nombre;
    private ArrayList<EpisodioPodcast> episodios;

    /**
     * Construye un podcast sin episodios.
     */
    public Podcast(String nombre) {

        this.nombre = nombre;

        episodios = new ArrayList<EpisodioPodcast>();
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve una copia de los episodios.
     */
    public ArrayList<EpisodioPodcast> getEpisodios() {

        return new ArrayList<EpisodioPodcast>(episodios);
    }

    /**
     * Agrega un episodio manteniendo el orden numérico.
     */
    public void agregarEpisodio(EpisodioPodcast episodio) {

        if (episodio == null) {
            return;
        }

        for (int i = 0; i < episodios.size(); i++) {

            if (episodios.get(i) == episodio) {
                return;
            }
        }

        int posicion = 0;

        while (posicion < episodios.size() && episodios.get(posicion).getNumeroEpisodio() < episodio.getNumeroEpisodio()) {

            posicion++;
        }

        episodios.add(posicion, episodio);
    }

    @Override
    public String toString() {
        return nombre;
    }
}