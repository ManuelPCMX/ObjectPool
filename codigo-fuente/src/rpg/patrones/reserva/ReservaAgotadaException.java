package rpg.patrones.reserva;

/**
 * OBJECT POOL — <b>Política de agotamiento</b>.
 *
 * <p>Se lanza cuando un mago pide un espíritu y los
 * {@code capacidadMaxima} espíritus de la reserva están prestados. La reserva
 * <b>falla de inmediato</b>: no espera a que alguien devuelva un espíritu y
 * no crea más de los permitidos.</p>
 */
public final class ReservaAgotadaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Capacidad máxima de la reserva que se agotó. */
    private final int capacidadMaxima;

    /**
     * Crea la excepción.
     *
     * @param solicitante     mago que pidió el espíritu
     * @param capacidadMaxima capacidad máxima de la reserva
     */
    public ReservaAgotadaException(String solicitante, int capacidadMaxima) {
        super("Reserva agotada: los " + capacidadMaxima + " espíritus están en uso. "
                + solicitante + " debe esperar a que alguien devuelva uno.");
        this.capacidadMaxima = capacidadMaxima;
    }

    /** @return capacidad máxima de la reserva que se agotó */
    public int obtenerCapacidadMaxima() {
        return capacidadMaxima;
    }
}
