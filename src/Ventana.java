
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Point;
import java.awt.BorderLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;
import javax.swing.KeyStroke;
import javax.swing.JComponent;
import javax.swing.AbstractAction;

public class Ventana extends JFrame {

    private final Pista pista;
    private final JPanel lienzo;

    private Timer refresh;

    private Point mouse;
    private String seleccionado;

    private final Image auto = new ImageIcon("src/CocheRojo.png").getImage();

    private static final int Auto_Ancho = 55;
    private static final int Auto_Largo = 35;

    private final JLabel estado = new JLabel("Carrera en curso...");
    private final JLabel victorias = new JLabel("Victorias: A: 0 | B: 0");

    private static final int IZQ = 65;
    private static final int ALTO = 55;

    public Ventana(Pista pista) {

        super("Carrera de hilos");

        this.pista = pista;

        // Crear el lienzo de la carrera
        lienzo = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }
        };

        lienzo.setBackground(Color.LIGHT_GRAY);

        lienzo.setPreferredSize(
                new Dimension(
                        IZQ + pista.meta() + 65,
                        300));

        // Detectar movimiento del mouse
        lienzo.addMouseMotionListener(new MouseAdapter() {

            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
                actualizarMouse();
            }
        });

        // Detectar cuando el mouse sale del lienzo
        lienzo.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
                seleccionado = null;
                pista.ralentizar(false);
                pista.acelerar(null, false);
            }
        });

        // Agregar la pista a la ventana
        add(
                new JScrollPane(lienzo),
                BorderLayout.CENTER);

        // Panel de controles
        JPanel controles = new JPanel();

        // Botones para clonar corredores
        for (String name : new String[] { "A", "B" }) {

            JButton btnClonar = new JButton("Clonar " + name);

            btnClonar.addActionListener(e -> {
                pista.clonar(name);
                lienzo.repaint();
            });

            controles.add(btnClonar);
        }

        // Botón Turbo
        JButton btnTurbo = new JButton("Turbo");

        btnTurbo.addActionListener(e -> {
            pista.acelerar(seleccionado, true);
        });

        controles.add(btnTurbo);

        // Botón Normal
        JButton btnNormal = new JButton("Normal");

        btnNormal.addActionListener(e -> {
            pista.acelerar(seleccionado, false);
        });

        controles.add(btnNormal);

        // Botón para reiniciar
        JButton btnReiniciar = new JButton("Reiniciar");

        btnReiniciar.addActionListener(e -> {

            pista.reiniciar();

            estado.setText("Carrera en curso...");

            mouse = null;
            seleccionado = null;

            refresh.restart();

            lienzo.repaint();
        });

        controles.add(btnReiniciar);

        // Mostrar estado y victorias
        controles.add(estado);
        controles.add(victorias);

        add(controles, BorderLayout.SOUTH);

        // Configurar tecla Z para ralentizar
        lienzo.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("pressed Z"), "lento");

        lienzo.getActionMap().put("lento", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                pista.ralentizar(true);
            }
        });

        // Soltar Z para volver a velocidad normal
        lienzo.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("released Z"), "normal");

        lienzo.getActionMap().put("normal", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                pista.ralentizar(false);
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        pack();

        setLocationRelativeTo(null);

        // Temporizador para actualizar la carrera
        refresh = new Timer(30, e -> {

            Pista.Vista vista = pista.vista();

            // Mostrar victorias de cada corredor
            StringBuilder texto = new StringBuilder("Victorias: ");

            for (Pista.Estado c : vista.corredores()) {

                texto.append(c.nombre())
                        .append(": ")
                        .append(pista.obtenerVictorias(c.nombre()))
                        .append(" | ");
            }

            victorias.setText(texto.toString());

            // Ajustar altura según número de corredores
            int altura = Math.max(
                    300,
                    45 + vista.corredores().size() * ALTO);

            if (lienzo.getPreferredSize().height != altura) {

                lienzo.setPreferredSize(
                        new Dimension(
                                IZQ + pista.meta() + 65,
                                altura));

                lienzo.revalidate();
            }

            // Comprobar selección del mouse
            actualizarMouse();

            // Redibujar pista
            lienzo.repaint();

            // Comprobar ganador
            if (vista.ganador() != null) {

                estado.setText(
                        "Ganador: " + vista.ganador());

                ((Timer) e.getSource()).stop();
            }
        });

        refresh.start();
    }

    // Dibujar corredores, líneas y meta
    private void dibujar(Graphics g, Pista.Vista vista) {

        int metaX = IZQ + pista.meta();

        // Texto de la meta
        g.setColor(Color.RED);
        g.drawString("META", metaX - 15, 18);

        // Línea de llegada
        g.setColor(Color.BLACK);

        g.drawLine(metaX - 3, 25, metaX - 3, lienzo.getHeight());
        g.drawLine(metaX - 2, 25, metaX - 2, lienzo.getHeight());
        g.drawLine(metaX - 1, 25, metaX - 1, lienzo.getHeight());
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());
        g.drawLine(metaX + 1, 25, metaX + 1, lienzo.getHeight());
        g.drawLine(metaX + 2, 25, metaX + 2, lienzo.getHeight());

        // Línea de inicio
        g.setColor(Color.BLACK);
        g.drawLine(IZQ, 25, IZQ, lienzo.getHeight());

        int y = 35;

        // Dibujar cada corredor
        for (Pista.Estado c : vista.corredores()) {

            // Nombre del corredor
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y + 19);

            // Línea de la pista
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(IZQ, y + 35, metaX, y + 35);

            // Dibujar auto
            g.drawImage(
                    auto,
                    IZQ + c.x(),
                    y - 3,
                    Auto_Ancho,
                    Auto_Largo,
                    this);

            y += ALTO;
        }
    }

    // Detectar qué corredor está debajo del mouse
    private void actualizarMouse() {

        String nombreSeleccionado = null;

        Pista.Vista vista = pista.vista();

        int y = 35;

        for (Pista.Estado c : vista.corredores()) {

            Rectangle cuadrado = new Rectangle(
                    IZQ + c.x(),
                    y - 3,
                    Auto_Ancho,
                    Auto_Largo);

            if (mouse != null && cuadrado.contains(mouse)) {

                nombreSeleccionado = c.nombre();
                break;
            }

            y += ALTO;
        }

        seleccionado = nombreSeleccionado;
    }
}
