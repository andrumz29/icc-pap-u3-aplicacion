public class VelocidadRapida implements Velociad {

    private final Velociad base;

    public VelocidadRapida(Velociad base) {
        this.base = base;
    }

    @Override
    public long pausa() {
        return Math.max(1, base.pausa() / 5);
    }
}