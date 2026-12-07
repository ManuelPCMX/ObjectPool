package rpg.pruebas;

import rpg.patrones.reserva.EspirituGuardian;
import rpg.patrones.reserva.ReservaAgotadaException;
import rpg.patrones.reserva.ReservaDeEspiritus;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static rpg.pruebas.Verificador.esVerdadero;
import static rpg.pruebas.Verificador.lanzaExcepcion;
import static rpg.pruebas.Verificador.sonIguales;

/**
 * Pruebas del patrón <b>Object Pool</b> ({@link ReservaDeEspiritus}).
 */
public final class PruebasReserva {

    private PruebasReserva() {
    }

    /**
     * Ejecuta todas las pruebas del patrón.
     *
     * @param v verificador que acumula los resultados
     */
    public static void ejecutar(Verificador v) {
        v.grupo("Object Pool - ReservaDeEspiritus");

        v.prueba("la reserva empieza vacía: los espíritus se invocan bajo demanda", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(3);
            sonIguales(3, reserva.obtenerCapacidadMaxima());
            sonIguales(0, reserva.obtenerCreados());
            sonIguales(0, reserva.obtenerPrestados());
            sonIguales(3, reserva.obtenerDisponibles());
        });

        v.prueba("la capacidad máxima debe ser mayor que cero", () -> {
            lanzaExcepcion(IllegalArgumentException.class, () -> new ReservaDeEspiritus(0));
            lanzaExcepcion(IllegalArgumentException.class, () -> new ReservaDeEspiritus(-2));
        });

        v.prueba("adquirir entrega espíritus distintos a consumidores distintos", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(2);
            EspirituGuardian uno = reserva.adquirir("Aldric");
            EspirituGuardian dos = reserva.adquirir("Morwen");
            esVerdadero(uno != dos, "no se puede entregar el mismo espíritu a dos magos");
            sonIguales("Aldric", uno.obtenerInvocador());
            sonIguales("Morwen", dos.obtenerInvocador());
            sonIguales(2, reserva.obtenerPrestados());
            sonIguales(0, reserva.obtenerDisponibles());
        });

        v.prueba("reserva agotada: adquirir lanza ReservaAgotadaException y no crea de más", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(2);
            reserva.adquirir("Aldric");
            reserva.adquirir("Morwen");
            lanzaExcepcion(ReservaAgotadaException.class, () -> reserva.adquirir("Thalia"));
            sonIguales(2, reserva.obtenerCreados());
            sonIguales(2, reserva.obtenerPrestados());
        });

        v.prueba("reserva agotada: intentarAdquirir devuelve vacío sin excepción", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(1);
            esVerdadero(reserva.intentarAdquirir("Aldric").isPresent(), "el primero debería obtenerse");
            esVerdadero(reserva.intentarAdquirir("Morwen").isEmpty(), "el segundo debería quedar vacío");
        });

        v.prueba("un espíritu devuelto se reutiliza: mismo objeto y sin invocar otro", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(2);
            EspirituGuardian primero = reserva.adquirir("Aldric");
            reserva.adquirir("Morwen");
            reserva.devolver(primero);
            EspirituGuardian reutilizado = reserva.adquirir("Thalia");
            esVerdadero(reutilizado == primero, "debería reutilizarse el espíritu devuelto");
            sonIguales("Thalia", reutilizado.obtenerInvocador());
            sonIguales(2, reutilizado.obtenerVecesPrestado());
            sonIguales(2, reserva.obtenerCreados());
        });

        v.prueba("al devolverlo se limpia el estado del espíritu", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(1);
            EspirituGuardian espiritu = reserva.adquirir("Aldric");
            espiritu.proteger("Sir Arturo");
            espiritu.proteger("Lyra");
            sonIguales(2, espiritu.obtenerEscudosActivos());
            reserva.devolver(espiritu);
            esVerdadero(!espiritu.estaEnUso(), "debería quedar libre");
            sonIguales(0, espiritu.obtenerEscudosActivos());
            sonIguales(null, espiritu.obtenerInvocador());
        });

        v.prueba("no se puede devolver dos veces el mismo espíritu", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(2);
            EspirituGuardian espiritu = reserva.adquirir("Aldric");
            reserva.devolver(espiritu);
            lanzaExcepcion(IllegalStateException.class, () -> reserva.devolver(espiritu));
            sonIguales(2, reserva.obtenerDisponibles());
        });

        v.prueba("no se acepta un espíritu de otra reserva ni un valor nulo", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(1);
            ReservaDeEspiritus otra = new ReservaDeEspiritus(1);
            EspirituGuardian ajeno = otra.adquirir("Morwen");
            lanzaExcepcion(IllegalStateException.class, () -> reserva.devolver(ajeno));
            lanzaExcepcion(IllegalArgumentException.class, () -> reserva.devolver(null));
        });

        v.prueba("un espíritu devuelto no se puede seguir usando", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(1);
            EspirituGuardian espiritu = reserva.adquirir("Aldric");
            reserva.devolver(espiritu);
            lanzaExcepcion(IllegalStateException.class, () -> espiritu.proteger("Sir Arturo"));
        });

        v.prueba("adquirir exige el nombre del invocador", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(1);
            lanzaExcepcion(IllegalArgumentException.class, () -> reserva.adquirir(null));
            lanzaExcepcion(IllegalArgumentException.class, () -> reserva.adquirir("  "));
            sonIguales(0, reserva.obtenerCreados());
        });

        v.prueba("12 hilos compiten por 3 espíritus: nunca se comparte uno ni se supera la capacidad", () -> {
            ReservaDeEspiritus reserva = new ReservaDeEspiritus(3);
            Map<EspirituGuardian, AtomicBoolean> enUso = new ConcurrentHashMap<>();
            AtomicInteger entregasDobles = new AtomicInteger();
            AtomicInteger prestamos = new AtomicInteger();
            CountDownLatch salida = new CountDownLatch(1);
            Thread[] hilos = new Thread[12];
            for (int i = 0; i < hilos.length; i++) {
                String mago = "Mago-" + i;
                hilos[i] = new Thread(() -> {
                    try {
                        salida.await();
                    } catch (InterruptedException interrupcion) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    for (int vuelta = 0; vuelta < 500; vuelta++) {
                        reserva.intentarAdquirir(mago).ifPresent(espiritu -> {
                            AtomicBoolean marca = enUso.computeIfAbsent(espiritu, e -> new AtomicBoolean());
                            if (!marca.compareAndSet(false, true)) {
                                entregasDobles.incrementAndGet(); // otro hilo ya lo tenía
                            }
                            prestamos.incrementAndGet();
                            Thread.yield();
                            marca.set(false);
                            reserva.devolver(espiritu);
                        });
                    }
                });
                hilos[i].start();
            }
            salida.countDown();
            for (Thread hilo : hilos) {
                try {
                    hilo.join();
                } catch (InterruptedException interrupcion) {
                    Thread.currentThread().interrupt();
                }
            }
            sonIguales(0, entregasDobles.get());
            esVerdadero(prestamos.get() > 0, "debería haberse prestado algún espíritu");
            esVerdadero(reserva.obtenerCreados() <= 3, "se invocaron " + reserva.obtenerCreados() + " espíritus");
            sonIguales(0, reserva.obtenerPrestados());
            sonIguales(3, reserva.obtenerDisponibles());
        });
    }
}
