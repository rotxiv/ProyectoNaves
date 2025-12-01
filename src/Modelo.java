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

    private int x, y, ancho, alto, health, damage;
    private int direccion = 1; // usado por la nave enemiga (1 derecha, -1 izquierda)
    private long ultimoDisparo = 0;

    public Modelo(Tipo tipo, DireccionDisparo direccionDisparo, int x, int y, int ancho, int alto) {
        this.tipo = tipo;
        this.direccionDisparo = direccionDisparo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.damage = 10;

        if (tipo == Tipo.NAVE_USUARIO || tipo == Tipo.NAVE_ENEMIGA) {
            this.health = 100;
        } else {
            this.health = 1;
        }
    }

    public void ejecutarAcciones(Game game) {
        switch (tipo) {
            case NAVE_USUARIO:
                // La nave del usuario responde a comandos externos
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
            if (y <= 0 || y + alto >= 400) {
                direccion *= -1;
            }
        }
    }

    private void disparar(Game game) {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoDisparo > 2000) { // 2 segundos entre disparos
            game.agregarPCB(crearProyectil());
            ultimoDisparo = ahora;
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

    public PCB crearProyectil() {
        Modelo proyectil = null;

        if (direccionDisparo == DireccionDisparo.ARRIBA) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_USUARIO,DireccionDisparo.ARRIBA, x + ancho/2 - 2, y - 15, 5, 15
            );
        } 
        else if (direccionDisparo == DireccionDisparo.ABAJO) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO, DireccionDisparo.ABAJO, x + ancho/2 - 2, y + alto + 5, 5, 15
            );
        }
        else if (direccionDisparo == DireccionDisparo.DERECHA) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO, DireccionDisparo.DERECHA, x + ancho + 5, y + alto/2, 15, 5
            );
        }
        else if (direccionDisparo == DireccionDisparo.IZQUIERDA) {
            proyectil = new Modelo(
                Tipo.PROYECTIL_ENEMIGO, DireccionDisparo.IZQUIERDA, x - 15, y + alto/2, 15, 5
            );
        }
        return new PCB(proyectil);
    }

    private void moverSegunDireccion() {
        switch (direccionDisparo) {
            case ARRIBA:
                y -= 20;
                if (y + alto < 0)   health = 0;
                break;
            case ABAJO:
                y += 10;
                if (y > 800) health = 0;
                break;
            case DERECHA:
                x += 10;
                if (x > 800) health = 0;
                break;
            case IZQUIERDA:
                x -= 10;
                if (x + ancho < 0) health = 0;
                break;
        }
    }
    
    /**
     * @param otro
     * @return
     */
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

    public void setPatronMovimiento(Patron patron) {
        this.patron = patron;
    }

    public void setDireccionDisparo(DireccionDisparo dir) {
        this.direccionDisparo = dir;
    }

}