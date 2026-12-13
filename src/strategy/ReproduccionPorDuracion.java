package strategy;


import java.util.ArrayList;

import domain.Cancion;

/**
 * Estrategia que ordena las canciones de menor a mayor duración.
 */
public class ReproduccionPorDuracion implements EstrategiaReproduccion {

    @Override
    public ArrayList<Cancion> ordenar(ArrayList<Cancion> canciones) {

        ArrayList<Cancion> copia =
                new ArrayList<Cancion>(canciones);

        for (int i = 0; i < copia.size() - 1; i++) {

            for (int j = 0; j < copia.size() - 1 - i; j++) {

                if (copia.get(j).getDuracion() > copia.get(j + 1).getDuracion()) {

                    Cancion auxiliar = copia.get(j);

                    copia.set(j, copia.get(j + 1));

                    copia.set(j + 1, auxiliar);
                }
            }
        }

        return copia;
    }

    @Override
    public String getNombre() {
        return "Según duración";
    }
}
