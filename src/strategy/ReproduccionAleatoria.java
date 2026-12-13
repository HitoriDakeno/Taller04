package strategy;

import java.util.ArrayList;
import java.util.Random;

import domain.Cancion;

/**
 * Estrategia que mezcla aleatoriamente las canciones.
 */
public class ReproduccionAleatoria implements EstrategiaReproduccion {

    @Override
    public ArrayList<Cancion> ordenar(ArrayList<Cancion> canciones) {

        ArrayList<Cancion> copia = new ArrayList<Cancion>(canciones);

        Random aleatorio = new Random();

        for (int i = copia.size() - 1; i > 0; i--) {

            int posicion = aleatorio.nextInt(i + 1);

            Cancion auxiliar = copia.get(i);

            copia.set(i, copia.get(posicion));

            copia.set(posicion, auxiliar);
        }

        return copia;
    }

    @Override
    public String getNombre() {
        return "Aleatorio";
    }
}
