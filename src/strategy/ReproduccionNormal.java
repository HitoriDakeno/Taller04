package strategy;


import java.util.ArrayList;

import domain.Cancion;

/**
 * Estrategia que mantiene el orden original.
 */
public class ReproduccionNormal implements EstrategiaReproduccion {

    @Override
    public ArrayList<Cancion> ordenar(ArrayList<Cancion> canciones) {

        return new ArrayList<Cancion>(canciones);
    }

    @Override
    public String getNombre() {
        return "Normal";
    }
}
