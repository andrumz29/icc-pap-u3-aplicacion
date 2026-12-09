import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

public class Ventana extends JFrame {
    private Pista pista;
    private JPanel lienzo;

    private final JLabel estado = new JLabel();

    private static final int IZQ = 65;
    private static final int ALTO = 55;

    public Ventana(Pista pista) {

        super("Carrera de hilos");
        this.pista = pista;

        lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.Vista());
            }
        };

        lienzo.setBackground(Color.white);
        lienzo.setPreferredSize(
                new Dimension(IZQ + pista.meta() + 65, 300));

        add(new JScrollPane(lienzo), BorderLayout.CENTER);

        JPanel controles = new JPanel();
        controles.add(estado);

        // Frame -> controles
        add(controles, BorderLayout.SOUTH);

        Timer refresh = new Timer(30, null);

        refresh.addActionListener(e -> {
            Pista.Vista vista = pista.Vista();
            lienzo.repaint();
            if (vista.ganador() != null) {
                estado.setText("Ganador: " + vista.ganador());
                refresh.stop();

            }
        });
        refresh.start();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }


    private void dibujar(Graphics g, Pista.Vista vista) {
        int metaX = IZQ + pista.meta();
        g.setColor(Color.BLACK);
        g.drawString("META", metaX-15, 18);
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());
        int y = 35;
        for(Pista.Estado c: vista.corredores()){
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y+19);
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(IZQ, y+35, metaX, y+35);
            g.setColor(c.color());
            g.fillRect(IZQ+c.x(), y, Pista.LADO, Pista.LADO);
            y += ALTO;
        }
    }
}