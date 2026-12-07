package rpg.patrones.reserva;

import rpg.utilidades.Consola;

import java.util.Optional;

/**
 * Demostración del caso de uso de Object Pool:
 * <b>"Invocar espíritus guardianes del gremio de magos"</b>.
 *
 * <p>Es el <b>cliente</b> del patrón. Muestra, con una reserva de capacidad 2,
 * la adquisición, la política de agotamiento, la devolución y la
 * reutilización de un espíritu.</p>
 */
public final class DemostracionReserva {

    /** Capacidad de la reserva de la demostración. */
    public static final int CAPACIDAD = 2;

    /** Clase de demostración: no se instancia. */
    private DemostracionReserva() {
    }

    /** Ejecuta la demostración completa. */
    public static void ejecutar() {
        Consola.titulo("Patrón Object Pool  -  Los espíritus del gremio de magos");

        ReservaDeEspiritus reserva = new ReservaDeEspiritus(CAPACIDAD);
        Consola.subtitulo("La reserva del gremio");
        Consola.info("Se crea con capacidad máxima " + CAPACIDAD + ". Todavía no se invoca ningún espíritu.");
        Consola.info("Estado: " + reserva.describirEstado());

        Consola.subtitulo("Adquisición (uso exclusivo)");
        EspirituGuardian deAldric = reserva.adquirir("Aldric");
        Consola.paso(1, "Aldric adquiere  -> " + deAldric.obtenerNombre() + " (ritual de invocación: es nuevo)");
        Consola.info(deAldric.proteger("Sir Arturo"));
        EspirituGuardian deMorwen = reserva.adquirir("Morwen");
        Consola.paso(2, "Morwen adquiere  -> " + deMorwen.obtenerNombre() + " (ritual de invocación: es nuevo)");
        Consola.info(deMorwen.proteger("Lyra"));
        Consola.info("¿Aldric y Morwen tienen espíritus distintos? " + siNo(deAldric != deMorwen));
        Consola.info("Estado: " + reserva.describirEstado());

        Consola.subtitulo("Agotamiento (política: fallo inmediato, sin esperar ni crecer)");
        try {
            reserva.adquirir("Thalia");
            Consola.paso(3, "Thalia adquiere  -> INESPERADO: se superó la capacidad");
        } catch (ReservaAgotadaException agotada) {
            Consola.paso(3, "Thalia adquiere  -> rechazada: " + agotada.getMessage());
        }
        Optional<EspirituGuardian> intento = reserva.intentarAdquirir("Thalia");
        Consola.paso(4, "Thalia usa intentarAdquirir() -> "
                + (intento.isPresent() ? "INESPERADO: " + intento.get() : "vacío (sin excepción)"));
        Consola.info("Estado: " + reserva.describirEstado());

        Consola.subtitulo("Devolución y reutilización");
        reserva.devolver(deAldric);
        Consola.paso(5, "Aldric devuelve  -> " + deAldric + " | " + reserva.describirEstado());
        EspirituGuardian deThalia = reserva.adquirir("Thalia");
        Consola.paso(6, "Thalia adquiere  -> " + deThalia.obtenerNombre() + " (reutilizado, sin ritual)");
        Consola.info(deThalia.proteger("Kael"));
        Consola.info("¿Es el mismo objeto que usó Aldric? " + siNo(deThalia == deAldric)
                + "  |  veces prestado: " + deThalia.obtenerVecesPrestado());
        Consola.info("Espíritus invocados en total: " + reserva.obtenerCreados()
                + " (se atendieron 3 préstamos con " + reserva.obtenerCreados() + " rituales)");

        Consola.subtitulo("Protecciones de la reserva");
        reserva.devolver(deMorwen);
        Consola.paso(7, "Morwen devuelve  -> " + deMorwen);
        try {
            reserva.devolver(deMorwen);
            Consola.paso(8, "Morwen devuelve otra vez -> INESPERADO: se aceptó");
        } catch (IllegalStateException error) {
            Consola.paso(8, "Morwen devuelve otra vez -> rechazada: " + error.getMessage());
        }
        try {
            deMorwen.proteger("Lyra");
            Consola.paso(9, "Morwen usa el espíritu devuelto -> INESPERADO: funcionó");
        } catch (IllegalStateException error) {
            Consola.paso(9, "Morwen usa el espíritu devuelto -> rechazada: " + error.getMessage());
        }
        Consola.info("Estado final: " + reserva.describirEstado());
    }

    /**
     * Convierte un valor lógico en texto para la consola.
     *
     * @param valor condición comprobada
     * @return "SÍ" o "NO"
     */
    private static String siNo(boolean valor) {
        return valor ? "SÍ" : "NO";
    }
}
