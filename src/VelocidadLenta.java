
public class VelocidadLenta implements Velociad {

    private final Velociad base;

    public VelocidadLenta(Velociad base) {
        this.base = base;
    }

    @Override
    public long pausa() {
        return base.pausa() * 3;
    }
}
