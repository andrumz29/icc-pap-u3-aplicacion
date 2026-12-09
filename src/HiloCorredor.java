/**
 * 
 * HiloCorredor:clase que REPRESENTA UN HILO
 */

public class HiloCorredor extends Thread{
    //se colocan los mismos ATRIBUTOS que el CORREDOR
    //porque queremos CLONAR el CORREDOR, NO EL HILO
    //el objeto CORREDOR tiene la INFORMACION del PROCESO
    private final Pista pista;
    private final Corredor corredor; 
    //inyectar las dependencias
    public HiloCorredor(Pista pista, Corredor corredor){
        super(corredor.nombre);
        this.corredor = corredor;
        this.pista = pista;
    }

    //al ser un hilo: sobreescribir el RUN
    @Override
    public void run(){
        try{
            while(pista.avanzar(corredor)){
                Thread.sleep(pista.pausa(corredor));
            }
        } catch (Exception e){
            Thread.currentThread().interrupt(); //si pasa alguna excepcion INTERRUMPE EL PROCESO
        }
    }
}