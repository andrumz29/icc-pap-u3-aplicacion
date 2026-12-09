import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Pista {

    public static final int LADO = 28;
    private final int meta;
    private final List<Corredor> corredores;

    private String ganador;
    private boolean iniciada;

    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException("La carrera ya ha comenzado");
        }
        corredores.add(c);
    }

    public void iniciar() {
        iniciada = true;

        for (Corredor c : corredores) {
            new HiloCorredor(this, c).start();
        }
    }

    // PASO ALEATORIO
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

    public record Estado(String nombre, int x, Color color) {
    }

    public record Vista(List<Estado> corredores, String ganador) {
    }
//cada elemeto agarro con map
// stream recorre es como un for
//
    public synchronized Vista Vista() {

        return new Vista(
            corredores.stream()
                .map(c -> new Estado(c.nombre, c.x, c.color))
                .toList(),
            ganador
        );
    }

    public int meta(){
        return meta;
    }

}