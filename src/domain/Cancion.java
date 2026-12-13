package domain;


import visitor.VisitorAudio;

/**
 * Representa una canción musical.
 */
public class Cancion extends Audio {

    private String artista;
    private String genero;

    /**
     * Construye una canción con sus datos y recursos.
     */
    public Cancion(String titulo, String artista, String genero,String rutaSonido, String rutaPortada) {
    	
        super(titulo, rutaSonido, rutaPortada);
        this.artista = artista;
        this.genero = genero;
    }

    public String getArtista() {
        return artista;
    }

    public String getGenero() {
        return genero;
    }

    @Override
    public String getInformacionSecundaria() {
        return artista + " - " + genero;
    }

    @Override
    public void aceptar(VisitorAudio visitor) {
        visitor.visitar(this);
    }

    @Override
    public String toString() {

        return getTitulo() + " - " + artista + " (" + genero + ")";
    }
}
