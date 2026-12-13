package strategy;

import java.util.ArrayList;

import domain.Cancion;

/**
 * Define las estrategias para organizar canciones pendientes.
 */
public interface EstrategiaReproduccion {

    ArrayList<Cancion> ordenar(ArrayList<Cancion> canciones);

    String getNombre();
}
