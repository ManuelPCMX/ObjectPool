package rpg.patrones.reserva;

/**
 * OBJECT POOL — <b>Recurso reutilizable</b>.
 *
 * <p>Un espíritu guardián protege a un aliado durante el combate. Invocarlo
 * por primera vez exige un ritual largo y caro, así que el gremio de magos no
 * lo destruye al terminar: lo <b>devuelve a la reserva</b> para que otro mago
 * lo reutilice.</p>
 *
 * <p>El constructor y los métodos que cambian su estado son visibles solo
 * dentro del paquete: <b>únicamente {@link ReservaDeEspiritus}</b> puede crear
 * un espíritu, asignarlo y liberarlo.</p>
 */
public final class EspirituGuardian {

    private final int numero;
    private String invocador; // null mientras está libre en la reserva
    private int vecesPrestado;
    private int escudosActivos;

    /**
     * Invoca un espíritu nuevo (operación costosa). Solo lo llama la reserva.
     *
     * @param numero número que identifica al espíritu dentro de su reserva
     */
    EspirituGuardian(int numero) {
        this.numero = numero;
    }

    /**
     * Entrega el espíritu a un mago. Solo lo llama la reserva.
     *
     * @param nuevoInvocador mago que lo usará
     */
    void asignarA(String nuevoInvocador) {
        this.invocador = nuevoInvocador;
        this.vecesPrestado++;
    }

    /**
     * Limpia el estado del espíritu para que el siguiente mago lo reciba
     * «como nuevo». Solo lo llama la reserva al devolverlo.
     */
    void liberar() {
        this.invocador = null;
        this.escudosActivos = 0;
    }

    /**
     * El espíritu levanta un escudo sobre un aliado.
     *
     * @param aliado nombre del aliado protegido
     * @return mensaje con el resultado
     * @throws IllegalStateException    si el espíritu ya fue devuelto a la reserva
     * @throws IllegalArgumentException si no se indica a quién proteger
     */
    public String proteger(String aliado) {
        if (invocador == null) {
            throw new IllegalStateException(obtenerNombre()
                    + " está en la reserva: adquiérelo antes de usarlo.");
        }
        if (aliado == null || aliado.isBlank()) {
            throw new IllegalArgumentException("Indica a quién debe proteger el espíritu.");
        }
        escudosActivos++;
        return obtenerNombre() + " (invocado por " + invocador + ") protege a " + aliado.trim()
                + " [escudos activos: " + escudosActivos + "]";
    }

    /** @return número del espíritu dentro de su reserva */
    public int obtenerNumero() {
        return numero;
    }

    /** @return nombre para mostrar, por ejemplo {@code "Espíritu #1"} */
    public String obtenerNombre() {
        return "Espíritu #" + numero;
    }

    /** @return mago que lo tiene ahora, o {@code null} si está libre */
    public String obtenerInvocador() {
        return invocador;
    }

    /** @return {@code true} si un mago lo tiene en este momento */
    public boolean estaEnUso() {
        return invocador != null;
    }

    /** @return cuántas veces se ha prestado (1 = primera vez, 2 o más = reutilizado) */
    public int obtenerVecesPrestado() {
        return vecesPrestado;
    }

    /** @return escudos que mantiene activos para su invocador actual */
    public int obtenerEscudosActivos() {
        return escudosActivos;
    }

    /** @return nombre y estado del espíritu */
    @Override
    public String toString() {
        return obtenerNombre() + (invocador == null ? " (libre)" : " (con " + invocador + ")");
    }
}
