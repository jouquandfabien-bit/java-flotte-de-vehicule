package cogip;

public interface Rechargeable {
    default boolean rechargeConseillee(int niveau) {
        if (niveau < 0 || niveau > 100) {
            throw new IllegalArgumentException("Niveau hors de 0..100 : " + niveau);
        }
        return niveau <= 20;
    }
}
