import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

public class Game implements Runnable {

    private PCB prun;
    private boolean running = true;
    private Queue<PCB> pcbQueue = new LinkedList<>();

    private int score = 0;

    public Game() {
        // Jugador
        Modelo jugador = new Modelo(
            Modelo.Tipo.NAVE_USUARIO, Modelo.DireccionDisparo.ARRIBA, 375, 625, 50, 30
        );
        jugador.setPatronMovimiento(Modelo.Patron.LIBRE);
        agregarPCB(new PCB(jugador));

        // Enemigo centro → horizontal, dispara hacia abajo
        Modelo enemigoCentro = new Modelo(
            Modelo.Tipo.NAVE_ENEMIGA, Modelo.DireccionDisparo.ABAJO, 375, 50, 50, 30
        );
        enemigoCentro.setPatronMovimiento(Modelo.Patron.HORIZONTAL);
        agregarPCB(new PCB(enemigoCentro));

        // Enemigo izquierda → vertical, dispara hacia derecha
        Modelo enemigoIzquierda = new Modelo(
            Modelo.Tipo.NAVE_ENEMIGA, Modelo.DireccionDisparo.DERECHA, 50, 50, 50, 30
        );
        enemigoIzquierda.setPatronMovimiento(Modelo.Patron.VERTICAL);
        agregarPCB(new PCB(enemigoIzquierda));

        // Enemigo derecha → vertical, dispara hacia izquierda
        Modelo enemigoDerecha = new Modelo(
            Modelo.Tipo.NAVE_ENEMIGA, Modelo.DireccionDisparo.IZQUIERDA, 700, 50, 50, 30
        );
        enemigoDerecha.setPatronMovimiento(Modelo.Patron.VERTICAL);
        agregarPCB(new PCB(enemigoDerecha));

        Thread gameThread = new Thread(this, "GameLoop");
        gameThread.start();
    }

    @Override
    public void run() {
        while (running) {
            planificador();
            verificarColisiones();
            try {
                Thread.sleep(100); // controla la velocidad del ciclo
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void planificador() {
        prun = pcbQueue.poll();
        if (prun != null) {
            prun.getModelo().ejecutarAcciones(this);
            if (!prun.getModelo().estaDestruido()) {
                pcbQueue.offer(prun);
            }
        }
    }

    private void verificarColisiones() {
        List<PCB> lista = new ArrayList<>(pcbQueue);
        for (int i = 0; i < lista.size(); i++) {
            for (int j = i + 1; j < lista.size(); j++) {
                Modelo a = lista.get(i).getModelo();
                Modelo b = lista.get(j).getModelo();
                if (a.colisionaCon(b)) {
                    a.recibirDanio(b.getDamage());
                    b.recibirDanio(a.getDamage());

                    if (a.getTipo() == Modelo.Tipo.PROYECTIL_USUARIO && b.getTipo() == Modelo.Tipo.NAVE_ENEMIGA && b.estaDestruido()) {
                        score += 100;
                    }
                    if (b.getTipo() == Modelo.Tipo.PROYECTIL_USUARIO && a.getTipo() == Modelo.Tipo.NAVE_ENEMIGA && a.estaDestruido()) {
                        score += 100;
                    }
                }
            }
        }
        // eliminar destruidos
        pcbQueue.removeIf(p -> p.getModelo().estaDestruido());
    }
    
    public void agregarPCB(PCB pcb) {
        pcbQueue.offer(pcb);
    }

    public void stop() {
        running = false;
    }

    public List<Modelo> getModelos() {
        synchronized (pcbQueue) {
            return pcbQueue.stream().map(PCB::getModelo).collect(Collectors.toList());
        }
    }

    public int getScore() {
        return score;
    }

    public Modelo getNaveUsuario() {
        for (PCB pcb : pcbQueue) {
            if (pcb.getModelo().getTipo() == Modelo.Tipo.NAVE_USUARIO)
                return pcb.getModelo();
        }
        return null;
    }
}