package domain;

import visitor.VisitorAudio;

/**
 * Representa un episodio reproducible de un podcast.
 */
public class EpisodioPodcast extends Audio {

    private Podcast podcast;
    private int numeroEpisodio;

    /**
     * Constructor del episodio.
     */
    public EpisodioPodcast(String titulo, Podcast podcast, int numeroEpisodio, String rutaSonido,String rutaPortada) {

        super(titulo, rutaSonido, rutaPortada);

        this.podcast = podcast;

        this.numeroEpisodio = numeroEpisodio;
    }

    public Podcast getPodcast() {
        return podcast;
    }

    public int getNumeroEpisodio() {
        return numeroEpisodio;
    }

    @Override
    public String getInformacionSecundaria() {

        return podcast.getNombre()
                + " - Episodio " + numeroEpisodio;
    }

    @Override
    public void aceptar(VisitorAudio visitor) {
        visitor.visitar(this);
    }

    @Override
    public String toString() {

        return getTitulo() + " - "+ podcast.getNombre() + " (Episodio " + numeroEpisodio + ")";
    }
}

