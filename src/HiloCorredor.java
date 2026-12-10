
public class HiloCorredor extends Thread {

    private final Pista pista;
    private final Corredor corredor;

    public HiloCorredor(Pista pista, Corredor corredor) {
        super(corredor.nombre);
        this.corredor = corredor;
        this.pista = pista;
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            if (!pista.avanzar(corredor)) {
                break;
            }

            try {
                Thread.sleep(pista.pausa(corredor));
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
    }
}
