package domain;



import java.util.ArrayList;

/**
 * Representa una playlist que solamente contiene canciones.
 */
public class ListaReproduccion {

    private String nombre;
    private ArrayList<Cancion> canciones;

    /**
     * Construye una playlist vacía.
     */
    public ListaReproduccion(String nombre) {

        this.nombre = nombre;

        canciones = new ArrayList<Cancion>();
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve una copia de las canciones.
     */
    public ArrayList<Cancion> getCanciones() {

        return new ArrayList<Cancion>(canciones);
    }

    /**
     * Agrega una canción si no está repetida.
     */
    public boolean agregarCancion(Cancion cancion) {

        if (cancion == null) {
            return false;
        }

        for (int i = 0; i < canciones.size(); i++) {

            if (canciones.get(i) == cancion) {
                return false;
            }
        }

        canciones.add(cancion);

        return true;
    }

    /**
     * Elimina una canción de la playlist.
     */
    public boolean eliminarCancion(Cancion cancion) {

        for (int i = 0; i < canciones.size(); i++) {

            if (canciones.get(i) == cancion) {

                canciones.remove(i);

                return true;
            }
        }

        return false;
    }

    @Override
    public String toString() {

        return nombre + " (" + canciones.size() + " canciones)";
    }
}