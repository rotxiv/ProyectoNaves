import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GamePanel extends JPanel {
    
    private Game game;

    private static final Map<Integer, Color> mapaColores = new HashMap<>();
    static {
        mapaColores.put(1, Color.GREEN);
        mapaColores.put(2, Color.RED);
        mapaColores.put(3, Color.YELLOW);
        mapaColores.put(4, Color.BLUE);
        mapaColores.put(5, Color.GRAY);
    }

    public GamePanel(Game game) {
        this.game = game;
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(800, 500));  // tamaño del area de juego
        
        configurarControles();
    }

    private void configurarControles() {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("LEFT"), "moverIzquierda");
        getActionMap().put("moverIzquierda", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Modelo n = game.getNaveUsuario();
                if (n != null) n.moverHorizontal(-20, getWidth());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("RIGHT"), "moverDerecha");
        getActionMap().put("moverDerecha", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Modelo n = game.getNaveUsuario();
                if (n != null) n.moverHorizontal(20, getWidth());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("UP"), "moverArriba");
        getActionMap().put("moverArriba", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Modelo n = game.getNaveUsuario();
                if (n != null) n.moverVertical(-20, getHeight());
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DOWN"), "moverAbajo");
        getActionMap().put("moverAbajo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Modelo n = game.getNaveUsuario();
                if (n != null) n.moverVertical(20, getHeight());
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        List<Modelo> modelos = game.getModelos();
        for (Modelo m : modelos) {
            if (m != null) {
                dibujarModelo(g, m);
            }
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
                g.setColor(getColor(m.getColor()));
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
            case NAVE_ENEMIGA:
                g.setColor(getColor(m.getColor()));
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
            case PROYECTIL_USUARIO:
                g.setColor(getColor(m.getColor()));
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
            case PROYECTIL_ENEMIGO:
                g.setColor(getColor(m.getColor()));
                g.fillRect(m.getX(), m.getY(), m.getAncho(), m.getAlto());
                break;
        }
    }

    public Color getColor(int color) {
        return mapaColores.getOrDefault(color, Color.GRAY);
    }
}
