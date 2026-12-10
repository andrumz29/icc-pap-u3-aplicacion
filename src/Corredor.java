
import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

// Calculo en cada hilo ThreadLocalRandom
// El padre es el main
// Patron Prototype para copiar corredores

public class Corredor {

    final String nombre;
    final Color color;
    private int victorias = 0;
    int x;

    private final Velociad normal = new VelocidadNormal();
    private Velociad velocidad = normal;

    public Corredor(String nombre, Color color, int x) {
        this.nombre = nombre;
        this.color = color;
        this.x = x;
    }

    // Avance del corredor
    public int paso() {
        return ThreadLocalRandom.current().nextInt(3, 12);
    }

    // Tiempo de pausa según la velocidad
    public int pausa() {
        return (int) velocidad.pausa();
    }

    // Patron Prototype: crear una copia del corredor
    public Corredor copiar(String name) {
        return new Corredor(name, this.color, this.x);
    }

    // Cambiar entre velocidad normal y rápida
    public void acelerar(boolean activo) {

        velocidad = activo
                ? new VelocidadRapida(normal)
                : normal;
    }
//vamos hacer que me muestre cuantas victorias tiene cada concursante
    public void sumarVictoria(){
        victorias++;
    }

    public int victorias(  ){
        return victorias;
    }

    public void ralentizar(boolean activo) {
    velocidad = activo
            ? new VelocidadLenta(normal)
            : normal;
}
}
