package rpg.pruebas;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Mini marco de pruebas unitarias escrito en Java puro.
 *
 * <p>Se usa en lugar de JUnit para que el proyecto se pueda compilar y probar
 * solo con el JDK (sin Maven, Gradle ni descargas). Ofrece:</p>
 * <ul>
 *   <li>{@link #prueba(String, Runnable)}: ejecuta un caso y cuenta si pasó o falló.</li>
 *   <li>Métodos estáticos de verificación ({@code esVerdadero}, {@code sonIguales}...).</li>
 *   <li>{@link #imprimirResumen()}: muestra el total de pruebas superadas y fallidas.</li>
 * </ul>
 */
public final class Verificador {

    private int pruebasSuperadas;
    private int pruebasFallidas;
    private final List<String> descripcionDeFallos = new ArrayList<>();

    /**
     * Imprime el encabezado de un grupo de pruebas.
     *
     * @param nombre nombre del grupo (normalmente, el patrón)
     */
    public void grupo(String nombre) {
        System.out.println();
        System.out.println("== " + nombre + " ==");
    }

    /**
     * Ejecuta un caso de prueba. Si el cuerpo lanza cualquier error, la
     * prueba se marca como fallida y se guarda el motivo.
     *
     * @param nombre descripción del comportamiento esperado
     * @param cuerpo código de la prueba
     */
    public void prueba(String nombre, Runnable cuerpo) {
        try {
            cuerpo.run();
            pruebasSuperadas++;
            System.out.println("  [OK]    " + nombre);
        } catch (Throwable error) {
            pruebasFallidas++;
            descripcionDeFallos.add(nombre + " -> " + error.getMessage());
            System.out.println("  [FALLO] " + nombre + " -> " + error.getMessage());
        }
    }

    /**
     * Imprime el resumen final.
     *
     * @return {@code true} si todas las pruebas pasaron
     */
    public boolean imprimirResumen() {
        System.out.println();
        System.out.println("-".repeat(60));
        System.out.println("Pruebas superadas: " + pruebasSuperadas);
        System.out.println("Pruebas fallidas:  " + pruebasFallidas);
        descripcionDeFallos.forEach(fallo -> System.out.println("   - " + fallo));
        System.out.println(pruebasFallidas == 0 ? "RESULTADO: TODAS LAS PRUEBAS PASARON" : "RESULTADO: HAY PRUEBAS FALLIDAS");
        System.out.println("-".repeat(60));
        return pruebasFallidas == 0;
    }

    // ------------------------------------------------------------------
    // Métodos de verificación (lanzan AssertionError si no se cumplen)
    // ------------------------------------------------------------------

    /**
     * Verifica que una condición sea verdadera.
     *
     * @param condicion condición a evaluar
     * @param mensaje   explicación mostrada si falla
     */
    public static void esVerdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /**
     * Verifica que dos valores sean iguales según {@code equals}.
     * Los números enteros se comparan por su valor.
     *
     * @param esperado valor esperado
     * @param real     valor obtenido
     */
    public static void sonIguales(Object esperado, Object real) {
        if (!Objects.equals(esperado, real)) {
            throw new AssertionError("se esperaba <" + esperado + "> pero se obtuvo <" + real + ">");
        }
    }

    /**
     * Verifica que el código lance una excepción del tipo indicado.
     *
     * @param tipoEsperado clase de la excepción esperada
     * @param codigo       código que debería fallar
     */
    public static void lanzaExcepcion(Class<? extends Throwable> tipoEsperado, Runnable codigo) {
        try {
            codigo.run();
        } catch (Throwable error) {
            if (tipoEsperado.isInstance(error)) {
                return; // Correcto: se lanzó la excepción esperada.
            }
            throw new AssertionError("se esperaba " + tipoEsperado.getSimpleName()
                    + " pero se lanzó " + error.getClass().getSimpleName());
        }
        throw new AssertionError("se esperaba " + tipoEsperado.getSimpleName() + " pero no se lanzó ninguna excepción");
    }
}
