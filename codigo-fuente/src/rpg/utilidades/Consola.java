package rpg.utilidades;

import java.util.Locale;

/**
 * Utilidades para imprimir mensajes en la consola con un formato uniforme.
 *
 * <p>Todas las demostraciones de los patrones usan esta clase para que la
 * salida del programa sea fácil de leer: títulos, subtítulos, viñetas y pasos
 * numerados siempre se ven igual.</p>
 *
 * <p>Es una clase de utilidad: no se puede instanciar (constructor privado)
 * y todos sus métodos son estáticos.</p>
 */
public final class Consola {

    /** Línea doble usada para enmarcar los títulos principales. */
    private static final String LINEA_DOBLE = "=".repeat(70);

    /** Línea simple usada para separar subtítulos. */
    private static final String LINEA_SIMPLE = "-".repeat(70);

    /** Constructor privado: evita que alguien cree objetos de esta clase. */
    private Consola() {
    }

    /**
     * Imprime un título principal enmarcado entre dos líneas dobles.
     *
     * @param texto texto del título
     */
    public static void titulo(String texto) {
        System.out.println();
        System.out.println(LINEA_DOBLE);
        System.out.println("  " + texto.toUpperCase(Locale.ROOT));
        System.out.println(LINEA_DOBLE);
    }

    /**
     * Imprime un subtítulo seguido de una línea simple.
     *
     * @param texto texto del subtítulo
     */
    public static void subtitulo(String texto) {
        System.out.println();
        System.out.println("  " + texto);
        System.out.println(LINEA_SIMPLE);
    }

    /**
     * Imprime una línea informativa con viñeta.
     *
     * @param texto mensaje a mostrar
     */
    public static void info(String texto) {
        System.out.println("   * " + texto);
    }

    /**
     * Imprime un paso numerado (útil para mostrar el flujo de un patrón).
     *
     * @param numero número del paso
     * @param texto  descripción del paso
     */
    public static void paso(int numero, String texto) {
        System.out.println("   [" + numero + "] " + texto);
    }
}
