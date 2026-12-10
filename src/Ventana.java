
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Point;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;
import java.awt.Image;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
public class Ventana extends JFrame {

    private final Pista pista;
    private final JPanel lienzo;

    private Timer refresh;

    private Point mouse;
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

                pista.acelerar(null);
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

        // Botón para reiniciar
        JButton btnReiniciar = new JButton("Reiniciar");

        btnReiniciar.addActionListener(e -> {

            pista.reiniciar();

            estado.setText("Carrera en curso...");

            mouse = null;

            refresh.restart();

            lienzo.repaint();
        });

        //Creaccion de boton detener
       // Botón para detener todos los corredores

        controles.add(btnReiniciar);

        // Mostrar estado de la carrera
        controles.add(estado);

        //anadir victorias 
        controles.add(victorias);
        add(controles, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        pack();

        setLocationRelativeTo(null);

        // Temporizador para actualizar la carrera
        refresh = new Timer(30, e -> {

            Pista.Vista vista = pista.vista();
           //hago este for para mostrar lo que se guardo de los ganadores
            StringBuilder texto = new StringBuilder("Victorias");
            for(Pista.Estado c: vista.corredores()){
                texto.append(c.nombre()).append(":") .append(pista.obtenerVictorias(c.nombre())) .append(" | ");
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

            // Comprobar si el mouse está sobre algún corredor
            actualizarMouse();

            // Redibujar la pista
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

        // Dibujar texto de la meta
        g.setColor(Color.RED);

        g.drawString("META", metaX - 15, 18);

// línea de llegada
g.setColor(Color.BLACK);
g.drawLine(metaX - 3, 25, metaX - 3, lienzo.getHeight());
g.drawLine(metaX - 2, 25, metaX - 2, lienzo.getHeight());
g.drawLine(metaX - 1, 25, metaX - 1, lienzo.getHeight());
g.drawLine(metaX, 25, metaX, lienzo.getHeight());
g.drawLine(metaX + 1, 25, metaX + 1, lienzo.getHeight());
g.drawLine(metaX + 2, 25, metaX + 2, lienzo.getHeight());

       //LINEA INCIO
g.setColor(Color.BLACK);
g.drawLine(IZQ, 25, IZQ, lienzo.getHeight());
        int y = 35;

        // Dibujar cada corredor
        for (Pista.Estado c : vista.corredores()) {

            // Nombre del corredor
            g.setColor(Color.DARK_GRAY);

            g.drawString(
                    c.nombre(),
                    8,
                    y + 19);

            // Línea de la pista
            g.setColor(Color.LIGHT_GRAY);

            g.drawLine(
                    IZQ,
                    y + 35,
                    metaX,
                    y + 35);

            // Carro corredor

            g.drawImage(auto, IZQ + c.x(), y - 3, Auto_Ancho, Auto_Largo, this);

            // PARA PONER DEBAJO DEL CARRIL Y ESTEN TODOS IGUALESSIP
            y += ALTO;
        }
    }

    // Detectar qué corredor está debajo del mouse
    private void actualizarMouse() {

        String seleccionado = null;

        Pista.Vista vista = pista.vista();

        int y = 35;

        for (Pista.Estado c : vista.corredores()) {

            // otro cambio ya no es cuadrado ahora es auto
            Rectangle cuadrado = new Rectangle(IZQ + c.x(), y - 3, Auto_Ancho, Auto_Largo);

            if (mouse != null && cuadrado.contains(mouse)) {

                seleccionado = c.nombre();

                break;
            }

            y += ALTO;
        }

        // Acelerar únicamente al corredor seleccionado
        pista.acelerar(seleccionado);
    }
}
