
import java.awt.Color;
import javax.swing.SwingUtilities;

public class App {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Pista pista = new Pista(1000);

            pista.agregar(
                new Corredor("A", Color.RED, 0)
            );

            pista.agregar(
                new Corredor("B", Color.GREEN, 0)
            );

            Ventana ventana = new Ventana(pista);

            ventana.setVisible(true);

            pista.iniciar();
        });
    }
}
