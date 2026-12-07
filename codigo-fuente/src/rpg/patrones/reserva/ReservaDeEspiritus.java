package rpg.patrones.reserva;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Set;

/**
 * OBJECT POOL — <b>Reserva</b> (pool).
 *
 * <p><b>Problema:</b> invocar un espíritu guardián es costoso. Si cada mago
 * invocara uno nuevo en cada combate y lo destruyera al terminar, el gremio
 * gastaría recursos sin parar y no habría límite de espíritus sueltos.</p>
 *
 * <p><b>Solución:</b> el gremio mantiene una reserva con <b>capacidad máxima
 * fija</b>. Los magos <b>adquieren</b> un espíritu, lo usan y lo
 * <b>devuelven</b>; la reserva lo limpia y lo entrega al siguiente.</p>
 *
 * <p><b>Reglas de la reserva</b></p>
 * <ul>
 *   <li><b>Creación bajo demanda:</b> los espíritus se invocan la primera vez
 *       que hacen falta, nunca más de {@code capacidadMaxima}.</li>
 *   <li><b>Exclusividad:</b> un espíritu prestado sale de la lista de libres y
 *       no vuelve hasta que se devuelve, así que nunca lo tienen dos magos a
 *       la vez. Todos los métodos están sincronizados para que esto también
 *       se cumpla con varios hilos.</li>
 *   <li><b>Política de agotamiento (fallo inmediato):</b> si todos están
 *       prestados, {@link #adquirir(String)} lanza
 *       {@link ReservaAgotadaException} y {@link #intentarAdquirir(String)}
 *       devuelve un {@link Optional} vacío. La reserva no espera ni crece.</li>
 *   <li><b>Devolución controlada:</b> solo se aceptan espíritus de esta
 *       reserva que estén prestados; una doble devolución se rechaza.</li>
 * </ul>
 */
public final class ReservaDeEspiritus {

    private final int capacidadMaxima;

    /** Espíritus ya invocados que esperan a ser reutilizados. */
    private final Deque<EspirituGuardian> libres = new ArrayDeque<>();

    /** Espíritus que ahora mismo tiene algún mago (comparados por identidad). */
    private final Set<EspirituGuardian> prestados = Collections.newSetFromMap(new IdentityHashMap<>());

    /** Cuántos espíritus se han invocado en total (nunca supera la capacidad). */
    private int creados;

    /**
     * Crea una reserva vacía: los espíritus se invocarán cuando se pidan.
     *
     * @param capacidadMaxima número máximo de espíritus (mayor que cero)
     * @throws IllegalArgumentException si la capacidad no es positiva
     */
    public ReservaDeEspiritus(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("La capacidad máxima de la reserva debe ser mayor que cero.");
        }
        this.capacidadMaxima = capacidadMaxima;
    }

    /**
     * Adquiere un espíritu. Reutiliza uno libre si lo hay; si no, invoca uno
     * nuevo mientras no se supere la capacidad máxima.
     *
     * @param invocador mago que usará el espíritu
     * @return un espíritu de uso exclusivo para ese mago
     * @throws IllegalArgumentException si no se indica el invocador
     * @throws ReservaAgotadaException  si todos los espíritus están prestados
     */
    public synchronized EspirituGuardian adquirir(String invocador) {
        if (invocador == null || invocador.isBlank()) {
            throw new IllegalArgumentException("Indica qué mago adquiere el espíritu.");
        }
        EspirituGuardian espiritu = libres.pollFirst();   // 1.º reutilizar
        if (espiritu == null) {
            if (creados == capacidadMaxima) {             // 3.º reserva agotada
                throw new ReservaAgotadaException(invocador.trim(), capacidadMaxima);
            }
            creados++;                                    // 2.º invocar uno nuevo (costoso)
            espiritu = new EspirituGuardian(creados);
        }
        espiritu.asignarA(invocador.trim());
        prestados.add(espiritu);
        return espiritu;
    }

    /**
     * Igual que {@link #adquirir(String)}, pero sin excepción cuando la
     * reserva está agotada.
     *
     * @param invocador mago que usará el espíritu
     * @return el espíritu, o un {@link Optional} vacío si no queda ninguno
     * @throws IllegalArgumentException si no se indica el invocador
     */
    public synchronized Optional<EspirituGuardian> intentarAdquirir(String invocador) {
        try {
            return Optional.of(adquirir(invocador));
        } catch (ReservaAgotadaException agotada) {
            return Optional.empty();
        }
    }

    /**
     * Devuelve un espíritu a la reserva. Se limpia su estado y queda libre
     * para el siguiente mago.
     *
     * @param espiritu espíritu que se devuelve
     * @throws IllegalArgumentException si no se indica ningún espíritu
     * @throws IllegalStateException    si el espíritu no es de esta reserva o ya estaba devuelto
     */
    public synchronized void devolver(EspirituGuardian espiritu) {
        if (espiritu == null) {
            throw new IllegalArgumentException("No se puede devolver un espíritu nulo.");
        }
        if (!prestados.remove(espiritu)) {
            throw new IllegalStateException(espiritu.obtenerNombre()
                    + " no está prestado por esta reserva (ya fue devuelto o pertenece a otra).");
        }
        espiritu.liberar();
        libres.addLast(espiritu);
    }

    /** @return número máximo de espíritus de la reserva */
    public int obtenerCapacidadMaxima() {
        return capacidadMaxima;
    }

    /** @return cuántos espíritus se han invocado hasta ahora */
    public synchronized int obtenerCreados() {
        return creados;
    }

    /** @return cuántos espíritus tienen los magos en este momento */
    public synchronized int obtenerPrestados() {
        return prestados.size();
    }

    /** @return cuántos espíritus se pueden adquirir ahora (libres + todavía sin invocar) */
    public synchronized int obtenerDisponibles() {
        return capacidadMaxima - prestados.size();
    }

    /** @return resumen del estado de la reserva */
    public synchronized String describirEstado() {
        return "capacidad " + capacidadMaxima + " | invocados " + creados
                + " | prestados " + prestados.size() + " | disponibles " + (capacidadMaxima - prestados.size());
    }
}
