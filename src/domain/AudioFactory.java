package domain;


import java.util.ArrayList;

/**
 * Factory encargado de crear canciones y episodios de podcast.
 */
public class AudioFactory {

    /**
     * Constructor privado para utilizar la fábrica de forma estática.
     */
    private AudioFactory() {
    }

    /**
     * Crea un audio según los campos del archivo biblioteca.txt.
     */
    public static Audio crearAudio(String[] datos,ArrayList<Podcast> podcasts) {

        if (datos == null || datos.length != 6 || podcasts == null) {
            return null;
        }

        try {

            String tipo = datos[0];
            String titulo = datos[1];
            String informacion = datos[2];
            String atributo = datos[3];
            String sonido = datos[4];
            String portada = datos[5];

            if (tipo.length() == 0|| titulo.length() == 0|| informacion.length() == 0 || sonido.length() == 0) {

                return null;
            }

            if (tipo.equalsIgnoreCase("cancion")) {

                if (atributo.length() == 0) {
                    return null;
                }

                return new Cancion(titulo,informacion,atributo,sonido,portada);
            }

            if (tipo.equalsIgnoreCase("podcast")) {

                int numero = Integer.parseInt(atributo);

                if (numero < 1) {
                    return null;
                }

                Podcast podcast = null;

                for (int i = 0; i < podcasts.size(); i++) {

                    if (podcasts.get(i).getNombre().equalsIgnoreCase(informacion)) {

                        podcast = podcasts.get(i);

                        break;
                    }
                }

                if (podcast == null) {

                    podcast = new Podcast(informacion);

                    podcasts.add(podcast);
                }

                EpisodioPodcast episodio = new EpisodioPodcast(titulo, podcast, numero,sonido, portada);

                podcast.agregarEpisodio(episodio);

                return episodio;
            }

        } catch (NumberFormatException e) {

            return null;

        } catch (Exception e) {

            return null;
        }

        return null;
    }
}
