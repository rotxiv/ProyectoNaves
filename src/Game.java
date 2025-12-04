import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

public class Game implements Runnable {

    private GameListener listener;
    
    private PCB prun;
    private boolean running = true;
    private Queue<PCB> pcbQueue = new ConcurrentLinkedQueue<>();

    private PCB pcbJugador;

    private int score = 0;

    public Game() {
        Modelo jugador = new Modelo(
            Modelo.Tipo.NAVE_USUARIO, Modelo.DireccionDisparo.ARRIBA, 375, 625, 50, 30, 10
        );
        jugador.setPatronMovimiento(Modelo.Patron.LIBRE);
        pcbJugador = new PCB(jugador);

        Modelo enemigoCentro = new Modelo(
            Modelo.Tipo.NAVE_ENEMIGA, Modelo.DireccionDisparo.ABAJO, 375, 50, 50, 30, 2
        );
        enemigoCentro.setPatronMovimiento(Modelo.Patron.HORIZONTAL);
        agregarPCB(new PCB(enemigoCentro));

        Modelo enemigoIzquierda = new Modelo(
            Modelo.Tipo.NAVE_ENEMIGA, Modelo.DireccionDisparo.DERECHA, 50, 50, 50, 30, 2
        );
        enemigoIzquierda.setPatronMovimiento(Modelo.Patron.VERTICAL);
        agregarPCB(new PCB(enemigoIzquierda));

        Modelo enemigoDerecha = new Modelo(
            Modelo.Tipo.NAVE_ENEMIGA, Modelo.DireccionDisparo.IZQUIERDA, 700, 50, 50, 30, 2
        );
        enemigoDerecha.setPatronMovimiento(Modelo.Patron.VERTICAL);
        agregarPCB(new PCB(enemigoDerecha));

        Thread gameThread = new Thread(this, "GameLoop");
        gameThread.start();
    }

    @Override
    public void run() {
        while (running) {
            procesarJugador();
            planificador();
            verificarColisiones();
            try {
                Thread.sleep(100); // controla la velocidad del ciclo
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void procesarJugador() {
        Modelo jugador = pcbJugador.getModelo();
        if (!jugador.estaDestruido() || jugador != null) {
            long ahora = System.currentTimeMillis();
            if (ahora - pcbJugador.getUltimaEjecucion() >= pcbJugador.getRetardo()) {
                jugador.ejecutarAcciones(this);
                pcbJugador.setUltimaEjecucion(ahora);
            }
        }
    }

    private void planificador() {
        prun = pcbQueue.poll();
        if (prun != null) {
            long ahora = System.currentTimeMillis();
            if (ahora - prun.getUltimaEjecucion() >= prun.getRetardo()) {
                prun.getModelo().ejecutarAcciones(this);
                prun.setUltimaEjecucion(ahora);
            }
            if (!prun.getModelo().estaDestruido()) {
                pcbQueue.offer(prun);
            }
            verificarEstadoJuego();
        }
    }

    private void verificarColisiones() {
        List<PCB> lista = new ArrayList<>(pcbQueue);
        Modelo a, b;
        for (int i = 0; i < lista.size(); i++) {
            for (int j = i + 1; j < lista.size(); j++) {
                a = lista.get(i).getModelo();
                b = lista.get(j).getModelo();

                if (a.colisionaCon(b)) {
                    if (a.getTipo() == Modelo.Tipo.PROYECTIL_ENEMIGO && b.getTipo() == Modelo.Tipo.NAVE_ENEMIGA) {
                        a.recibirDanio(a.getHealth());
                        continue;
                    }
                    if (b.getTipo() == Modelo.Tipo.PROYECTIL_ENEMIGO && a.getTipo() == Modelo.Tipo.NAVE_ENEMIGA) {
                        b.recibirDanio(b.getHealth());
                        continue;
                    }
                    if (a.getTipo() == Modelo.Tipo.PROYECTIL_USUARIO) {
                        if (b.getTipo() == Modelo.Tipo.NAVE_ENEMIGA || b.getTipo() == Modelo.Tipo.PROYECTIL_ENEMIGO) {
                            score += a.getDamage();
                            b.recibirDanio(a.getDamage());
                            a.recibirDanio(a.getHealth());
                        }
                        continue;
                    }
                    if (b.getTipo() == Modelo.Tipo.PROYECTIL_USUARIO) {
                        if (a.getTipo() == Modelo.Tipo.NAVE_ENEMIGA || a.getTipo() == Modelo.Tipo.PROYECTIL_ENEMIGO) {
                            score += b.getDamage();
                            a.recibirDanio(b.getDamage());
                            b.recibirDanio(b.getHealth());
                        }
                        continue;
                    }
                }
            }
        }
        a = pcbJugador.getModelo();
        for (PCB pcb : lista) {
            b = pcb.getModelo();
            if (a.colisionaCon(b)) {
                if (b.getTipo() == Modelo.Tipo.PROYECTIL_USUARIO) {
                    b.recibirDanio(b.getHealth());
                    continue;
                }
                if (b.getTipo() == Modelo.Tipo.PROYECTIL_ENEMIGO) {
                    a.recibirDanio(b.getDamage());
                    b.recibirDanio(b.getHealth());
                    continue;
                }
            }
        }
        pcbQueue.removeIf(p -> p.getModelo().estaDestruido());
    }
    
    public void agregarPCB(PCB pcb) {
        pcbQueue.offer(pcb);
    }

    public void stop() {
        running = false;
    }

    public List<Modelo> getModelos() {
        List<Modelo> modelos = pcbQueue.stream().map(PCB::getModelo).collect(Collectors.toList());
        modelos.add(pcbJugador.getModelo());
        return modelos;
    }

    public int getScore() {
        return score;
    }

    public Modelo getNaveUsuario() {
        return pcbJugador.getModelo();
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    private void verificarEstadoJuego() {
        Modelo jugador = pcbJugador.getModelo();
        if (jugador == null || jugador.getHealth() <= 0) {
            if (listener != null) listener.onGameOver("¡Has perdido!");
            return;
        }

        long enemigosVivos = getModelos().stream()
            .filter(m -> m.getTipo() == Modelo.Tipo.NAVE_ENEMIGA && !m.estaDestruido())
            .count();

        if (enemigosVivos == 0) {
            if (listener != null) listener.onGameOver("¡Has ganado!");
        }
    }

}