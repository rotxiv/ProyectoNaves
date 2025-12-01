import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class GamePanel extends JPanel {
    private Modelo naveUsuario;
    private Game game;

    public GamePanel(Game game) {
        this.game = game;
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(800, 500));  // tamaño del area de juego

        for (Modelo modelo : game.getModelos()) {
            if (modelo.getTipo() == Modelo.Tipo.NAVE_USUARIO) {
                naveUsuario = modelo;
                break;
            }
        }
        configurarControles();
    }

    private void configurarControles() {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("LEFT"), "moverIzquierda");
        getActionMap().put("moverIzquierda", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                naveUsuario.moverHorizontal(-20, getWidth());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("RIGHT"), "moverDerecha");
        getActionMap().put("moverDerecha", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                naveUsuario.moverHorizontal(20, getWidth());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("UP"), "moverArriba");
        getActionMap().put("moverArriba", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                naveUsuario.moverVertical(-20, getWidth());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DOWN"), "moverAbajo");
        getActionMap().put("moverAbajo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                naveUsuario.moverVertical(20, getWidth());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "disparar");
        getActionMap().put("disparar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.agregarPCB(naveUsuario.crearProyectil());
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        List<Modelo> modelos = game.getModelos();
        for (Modelo m : modelos) {
            dibujarModelo(g, m);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Puntaje: " + game.getScore(), 20, 20);

        Modelo naveUsuario = game.getNaveUsuario();
        if (naveUsuario != null) {
            g.drawString("Salud: " + naveUsuario.getHealth(), 20, 40);
        }
    }

    private void dibujarModelo(Graphics g, Modelo m) {
        switch (m.getTipo()) {
            case NAVE_USUARIO:
                g.setColor(Color.GREEN);
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
            case NAVE_ENEMIGA:
                g.setColor(Color.RED);
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
            case PROYECTIL_USUARIO:
                g.setColor(Color.YELLOW);
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
            case PROYECTIL_ENEMIGO:
                g.setColor(Color.ORANGE);
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
        }
    }

}
