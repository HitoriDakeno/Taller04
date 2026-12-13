package visitor;


import domain.Cancion;
import domain.EpisodioPodcast;

/**
 * Define las visitas para los diferentes tipos de audio.
 */
public interface VisitorAudio {

    void visitar(Cancion cancion);

    void visitar(EpisodioPodcast episodio);
}
