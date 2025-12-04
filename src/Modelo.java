import java.util.HashMap;
import java.util.Map;

public class Modelo {
    public enum Tipo {
        NAVE_USUARIO, NAVE_ENEMIGA, PROYECTIL_USUARIO, PROYECTIL_ENEMIGO
    }

    public enum Patron {
        HORIZONTAL, VERTICAL, LIBRE
    }

    public enum DireccionDisparo {
        ARRIBA, ABAJO, IZQUIERDA, DERECHA
    }

    private DireccionDisparo direccionDisparo;
    private Patron patron;
    private Tipo tipo;

    private int x, y, ancho, alto, health, damage, color;
    private int direccion = 1; // usado por la nave enemiga (1 derecha, -1 izquierda)

    public Modelo(Tipo tipo, DireccionDisparo direccionDisparo, int x, int y, int ancho, int alto, int color) {
        this.tipo = tipo;
        this.direccionDisparo = direccionDisparo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.color = color;
        this.damage = 10;

        if (tipo == Tipo.NAVE_USUARIO) {
            this.health = 10;       // salud inicial de la nave del usuario
        } else if (tipo == Tipo.NAVE_ENEMIGA) {
            this.health = 50;       //salud inicial de la nave enemiga
        } else {
            this.health = 1;        // salud inical de los proyectiles
        }
    }

    public void ejecutarAcciones(Game game) {
        switch (tipo) {
            case NAVE_USUARIO:
                // La nave del usuario responde a los movimientos que hace el usuario
                disparar(game);
                break;
            case NAVE_ENEMIGA:
                moverEnemigo();
                disparar(game);
                break;
            case PROYECTIL_USUARIO:
                moverSegunDireccion();
                break;
            case PROYECTIL_ENEMIGO:
                moverSegunDireccion();
                break;
        }
    }

    private void moverEnemigo() {
        if (patron == Patron.HORIZONTAL) {
            x += direccion * 20;
            if (x <= 100 || x + ancho >= 700) {
                direccion *= -1;
            }
        } else if (patron == Patron.VERTICAL) {
            y += direccion * 20;
            if (y <= 50 || y + alto >= 700) {
                direccion *= -1;
            }
        }
    }

    private void disparar(Game game) {
        if (tipo == Tipo.NAVE_USUARIO) {
            long proyectilesUsuario = game.getModelos().stream()
                .filter(m -> m.getTipo() == Tipo.PROYECTIL_USUARIO)
                .count();
            crearProyectilUsuario(game, proyectilesUsuario);
        } else if (tipo == Tipo.NAVE_ENEMIGA) {
            int prob = new java.util.Random().nextInt(100);
            if (prob > 70) {
                game.agregarPCB(crearProyectilEnemigo());
            }
        }
    }

    private void crearProyectilUsuario(Game game, long proyectilesUsuario) {
        int contador = 0;
        while (proyectilesUsuario < 9) {
            Modelo proyectil = null;
            if (contador == 0) {
                proyectil = new Modelo(
                    Tipo.PROYECTIL_USUARIO, DireccionDisparo.ARRIBA, this.x + ancho/2 - 2, this.y - 15, 5, 15, 3
                );
            } else if (contador == 1) {
                proyectil = new Modelo(
                    Tipo.PROYECTIL_USUARIO, DireccionDisparo.DERECHA, this.x + ancho + 5, this.y + alto/2, 15, 5, 3
                );
            } else if (contador == 2) {
                proyectil = new Modelo(
                    Tipo.PROYECTIL_USUARIO, DireccionDisparo.IZQUIERDA, this.x - 15, this.y + alto/2, 15, 5, 3
                );
            }
            if (proyectil != null) {
                game.agregarPCB(new PCB(proyectil));
            }
            contador++;
            proyectilesUsuario++;
        }
    }

    public void moverHorizontal(int dx, int panelWidth) {
        x += dx;
        if (x < 0)  x = 0;
        if (x > panelWidth - ancho) x = panelWidth - ancho;
    }

    public void moverVertical(int dy, int panelHeight) {
        y += dy;
        int limiteSuperior = panelHeight / 2;
        if (y < limiteSuperior) y = limiteSuperior;
        if (y > panelHeight - alto) y = panelHeight - alto;
    }

    public PCB crearProyectilEnemigo() {
        Modelo proyectil = null;

        if (direccionDisparo == DireccionDisparo.ARRIBA) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO,DireccionDisparo.ARRIBA, x + ancho/2 - 2, y - 15, 5, 15, 4
            );
        } 
        else if (direccionDisparo == DireccionDisparo.ABAJO) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO, DireccionDisparo.ABAJO, x + ancho/2 - 2, y + alto + 5, 5, 15, 4
            );
        }
        else if (direccionDisparo == DireccionDisparo.DERECHA) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO, DireccionDisparo.DERECHA, x + ancho + 5, y + alto/2, 15, 5, 4
            );
        }
        else if (direccionDisparo == DireccionDisparo.IZQUIERDA) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO, DireccionDisparo.IZQUIERDA, x - 15, y + alto/2, 15, 5, 4
            );
        }
        return new PCB(proyectil);
    }

    private void moverSegunDireccion() {
        if (direccionDisparo == DireccionDisparo.ARRIBA) {
            y -= 30;
            if (y + alto < 0)   health = 0;
        } else if (direccionDisparo == DireccionDisparo.ABAJO) {
            y += 30;
            if (y > 710) health = 0;
        } else if (direccionDisparo == DireccionDisparo.DERECHA) {
            x += 30;
            if (x > 800) health = 0;
        } else if (direccionDisparo == DireccionDisparo.IZQUIERDA) {
            x -= 30;
            if (x + ancho < 0) health = 0;
        }
    }

    public boolean colisionaCon(Modelo otro) {
        return ( x < otro.x + otro.ancho 
            && x + ancho > otro.x 
            && y < otro.y + otro.alto 
            && y + alto > otro.y
        );
    }

    public void recibirDanio(int dmg) { 
        health -= dmg;
    }

    public boolean estaDestruido() {
        return health <= 0;
    }

    public int getX() { return x; }
    
    public int getY() { return y; }

    public Tipo getTipo() { return tipo; }

    public int getAlto() { return alto; }

    public int getAncho() { return ancho; }

    public int getDamage() {
        return damage;
    }

    public int getHealth() {
        return health;
    }

    public int getColor() {
        return color;
    }

    public void setPatronMovimiento(Patron patron) {
        this.patron = patron;
    }

    public void setDireccionDisparo(DireccionDisparo dir) {
        this.direccionDisparo = dir;
    }

}