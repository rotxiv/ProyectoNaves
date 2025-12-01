public class PCB {

    private int pid;
    private Modelo modelo;  

    public PCB(Modelo modelo) {
        this.modelo = modelo;
    }

    public Modelo getModelo() {
        return modelo;
    }

    public int getPid() {
        return pid;
    }
}
