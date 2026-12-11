package coopetica.estrategia;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista las politicas de interes disponibles y permite recuperar una por su
 * nombre al cargar los prestamos desde archivo.
 *
 * @author Andres Bonilla Jimenez
 */
public final class CatalogoPoliticas {

    private CatalogoPoliticas() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Devuelve una instancia de cada politica disponible.
     *
     * @return lista de politicas
     */
    public static List<PoliticaInteres> disponibles() {
        List<PoliticaInteres> lista = new ArrayList<>();
        lista.add(new InteresSimple());
        lista.add(new InteresSobreSaldo());
        return lista;
    }

    /**
     * Busca una politica por su nombre.
     *
     * @param nombre nombre guardado en archivo (por ejemplo "SIMPLE")
     * @return la politica correspondiente, o interes simple si el nombre no se reconoce
     */
    public static PoliticaInteres porNombre(String nombre) {
        for (PoliticaInteres politica : disponibles()) {
            if (politica.getNombre().equalsIgnoreCase(nombre)) {
                return politica;
            }
        }
        return new InteresSimple();
    }
}
