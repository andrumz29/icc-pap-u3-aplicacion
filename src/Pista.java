
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Pista {

    public static final int LADO = 28;

    private final int meta;
    private final List<Corredor> corredores;

    private String ganador;
    private boolean iniciada;
    private int secuencia;

    public Pista(int meta) {
        this.meta = meta;
        this.corredores = new ArrayList<>();
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException(
                    "La carrera ya ha comenzado");
        }

        corredores.add(c);
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }

        iniciada = true;

        for (Corredor c : corredores) {
            new HiloCorredor(this, c).start();
        }
    }

    public synchronized boolean avanzar(Corredor c) {

        if (ganador != null) {
            return false;
        }

        c.x = Math.min(meta - LADO, c.x + c.paso());

        if (c.x + LADO >= meta) {
            ganador = c.nombre;

            System.out.println("Ganador: " + ganador);
        }

        return ganador == null;
    }

    public int pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(
            String nombre,
            int x,
            Color color) {
    }

    public record Vista(
            List<Estado> corredores,
            String ganador) {
    }

    public synchronized Vista vista() {

        return new Vista(
                corredores.stream()
                        .map(c -> new Estado(
                                c.nombre,
                                c.x,
                                c.color))
                        .toList(),
                ganador);
    }

    public int meta() {
        return meta;
    }

   public synchronized void clonar(String nombre) {

    if (!iniciada || ganador != null) {
        return;
    }

    for (Corredor c : corredores) {

        if (c.nombre.equals(nombre)) {

            Corredor clon = c.copiar(
                nombre + " - " + (++secuencia)
            );

            corredores.add(clon);

            // Iniciar el hilo del nuevo corredor
            HiloCorredor hilo = new HiloCorredor(this, clon);
            hilo.start();

            break;
        }
    }
}
}
