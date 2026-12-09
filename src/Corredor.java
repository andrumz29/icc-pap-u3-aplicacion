import java.awt.Color;

import java.util.concurrent.ThreadLocalRandom;
//Calculo en cada hilo ThreadLocalRandom 
//El padre es el main 
// implements runnable para cuando queremos heredar de una clase que no es hilo
public class Corredor {

    final String nombre;
    final Color color;

    int x;

    public Corredor(String nombre, Color color, int x) {
        this.nombre = nombre;
        this.color = color;
        this.x = x;
    }

    public int paso() {
        return ThreadLocalRandom.current().nextInt(3, 12);
    }
//generacion de cada paso en cada hilo 
    public int pausa() {
        return ThreadLocalRandom.current().nextInt(60, 160);
    }
    //EN LUGAR DE IMPLEMENTAR LA INTERFACE CLONABLE 
    //seguir un contrato que sea clon 
    //**patron prototype que es para copiar
    //  */
    public Corredor copiar(String name) {
    return new Corredor(name, this.color, this.x);
}
}