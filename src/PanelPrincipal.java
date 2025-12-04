import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PanelPrincipal extends JFrame {
    private GamePanel gamePanel;
    private Game game;

    private JPanel opcionesArea = new JPanel();
    private JPanel juegoArea = new JPanel();
    private JButton iniciarJuego = new JButton("Iniciar Juego");
    private JButton terminarJuego = new JButton("Terminar Juego");

    public PanelPrincipal() {
        setTitle("Menú - Laberinto");
        setSize(800, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        componentes();
        setResizable(false);
        setVisible(true);
    }

    private void componentes() {
        opcionesArea.setBackground(Color.LIGHT_GRAY);
        opcionesArea.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10)); 

        iniciarJuego.setFocusPainted(false);
        iniciarJuego.setBackground(new Color(0, 153, 255));
        iniciarJuego.setForeground(Color.WHITE);
        iniciarJuego.setFont(new Font("Arial", Font.BOLD, 14));
        iniciarJuego.addActionListener(e -> iniciarJuego());
        iniciarJuego.setFocusable(false);
        opcionesArea.add(iniciarJuego);
        
        terminarJuego.setFocusPainted(false);
        terminarJuego.setBackground(new Color(255, 51, 51));
        terminarJuego.setForeground(Color.WHITE);
        terminarJuego.setFont(new Font("Arial", Font.BOLD, 14));
        terminarJuego.addActionListener(e -> terminarJuego("Juego Finalizado...!"));
        terminarJuego.setFocusable(false);
        opcionesArea.add(terminarJuego);

        add(opcionesArea, BorderLayout.NORTH);
        add(juegoArea);
    }

    private void terminarJuego(String mensajeFinal) {
        if (game != null) {
            game.stop();
            game = null;
        }

        juegoArea.removeAll();
        JLabel mensaje = new JLabel(mensajeFinal, SwingConstants.CENTER);
        mensaje.setFont(new Font("Arial", Font.BOLD, 24));
        mensaje.setForeground(Color.RED);
        juegoArea.add(mensaje, BorderLayout.CENTER);
        juegoArea.revalidate();
        juegoArea.repaint();
    }

    private void iniciarJuego() {
        game = new Game();
        game.setGameListener(mensaje -> terminarJuego(mensaje));
        gamePanel = new GamePanel(game);
        juegoArea.removeAll();
        juegoArea.setLayout(new BorderLayout());
        juegoArea.add(gamePanel, BorderLayout.CENTER);
        juegoArea.revalidate();
        juegoArea.repaint();        

        new javax.swing.Timer(50, e -> gamePanel.repaint()).start();
    }
}