public class PCB {

    private Modelo modelo;

    private int pid;
    private long retardo, ultimaEjecucion;

    public PCB(Modelo modelo) {
        this.modelo = modelo;
        this.retardo = 500;
        this.ultimaEjecucion = 0;
    }

    public Modelo getModelo() {
        return modelo;
    }

    public int getPid() {
        return pid;
    }

    public long getRetardo() {
        return retardo;
    }

    public void setRetardo(long retardo) {
        this.retardo = retardo;
    }

    public long getUltimaEjecucion() {
        return ultimaEjecucion;
    }

    public void setUltimaEjecucion(long ultimaEjecucion) {
        this.ultimaEjecucion = ultimaEjecucion;
    }
}