
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Pista {

    public static final int LADO = 28;

    private final int meta;
    private final List<Corredor> corredores;
    private final Set<HiloCorredor> setCorredores;

    private boolean primary = true;
    private String ganador;
    private boolean iniciada;
    private int secuencia;

    public Pista(int meta) {
        this.meta = meta;
        this.corredores = new ArrayList<>();
        this.setCorredores = new HashSet<>();
    }

    public synchronized void agregar(Corredor c) {

        if (iniciada) {
            throw new IllegalStateException(
                "La carrera ya ha comenzado"
            );
        }

        corredores.add(c);
    }

    public synchronized void iniciar() {

        if (iniciada) {
            return;
        }

        iniciada = true;

        for (Corredor c : corredores) {

            HiloCorredor hilo =
                new HiloCorredor(this, c);

            setCorredores.add(hilo);

            hilo.start();
        }
    }

    public synchronized boolean avanzar(Corredor c) {

        if (ganador != null) {
            return false;
        }

        c.x = Math.min(
            meta - LADO,
            c.x + c.paso()
        );

        if (c.x + LADO >= meta) {

            ganador = c.nombre;

            System.out.println(
                "Ganador: " + ganador
            );

            return false;
        }

        return true;
    }

    public int pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(
        String nombre,
        int x,
        Color color
    ) {
    }

    public record Vista(
        List<Estado> corredores,
        String ganador
    ) {
    }

    public synchronized Vista vista() {

        return new Vista(
            corredores.stream()
                .map(c -> new Estado(
                    c.nombre,
                    c.x,
                    c.color
                ))
                .toList(),
            ganador
        );
    }

    public int meta() {
        return meta;
    }

    // Clonar corredores
    public synchronized void clonar(String nombre) {

        if (!iniciada || ganador != null) {
            return;
        }

        Corredor original = null;

        for (Corredor c : corredores) {

            if (c.nombre.equals(nombre)) {
                original = c;
                break;
            }
        }

        if (original != null) {

            Corredor clon = original.copiar(
                nombre + " - " + (++secuencia)
            );

            corredores.add(clon);

            HiloCorredor hilo =
                new HiloCorredor(this, clon);

            setCorredores.add(hilo);

            hilo.start();
        }
    }

    // Reiniciar la carrera
    public void reiniciar() {

        List<HiloCorredor> anteriores;

        // Obtener e interrumpir los hilos anteriores
        synchronized (this) {

            anteriores = new ArrayList<>(setCorredores);

            for (HiloCorredor proceso : anteriores) {
                proceso.interrupt();
            }
        }

        // Esperar a que terminen los hilos anteriores
        for (HiloCorredor proceso : anteriores) {

            try {
                proceso.join();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return;
            }
        }

        // Preparar la nueva carrera
        synchronized (this) {

            setCorredores.clear();

            ganador = null;
            iniciada = false;
            secuencia = 0;

            corredores.clear();

            // Crear nuevamente los corredores originales
            corredores.add(
                new Corredor(
                    "A",
                    primary ? Color.BLUE : Color.RED,
                    0
                )
            );

            corredores.add(
                new Corredor(
                    "B",
                    primary ? Color.GREEN : Color.YELLOW,
                    0
                )
            );

            primary = !primary;

            // Iniciar la nueva carrera
            iniciar();
        }
    }

    // Acelerar el corredor seleccionado con el mouse
    public synchronized void acelerar(String nombre) {

        for (Corredor corredor : corredores) {

            corredor.acelerar(
                ganador == null
                && nombre != null
                && corredor.nombre.equals(nombre)
            );
        }
    }
}
