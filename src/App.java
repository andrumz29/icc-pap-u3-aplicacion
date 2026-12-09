import java.awt.Color;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) throws Exception {

        SwingUtilities.invokeLater(() -> {
            Pista pista = new Pista(1000);

            pista.agregar(new Corredor("A", Color.RED, 0));
            pista.agregar(new Corredor("B", Color.GREEN, 0));

            new Ventana(pista).setVisible(true);
            pista.iniciar();
        });
    }
}