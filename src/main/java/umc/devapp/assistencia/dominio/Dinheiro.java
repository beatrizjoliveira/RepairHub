package umc.devapp.assistencia.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Objeto de valor imutável: envolve o BigDecimal (Calistenia, regra 3). */
public final class Dinheiro {

    public static final Dinheiro ZERO = new Dinheiro(BigDecimal.ZERO);

    private final BigDecimal valor;

    private Dinheiro(BigDecimal valor) {
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("Valor monetário não pode ser negativo");
        }
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public static Dinheiro de(String valor) {
        return new Dinheiro(new BigDecimal(valor));
    }

    public static Dinheiro de(BigDecimal valor) {
        return new Dinheiro(valor);
    }

    public BigDecimal comoBigDecimal() {
        return valor;
    }

    public Dinheiro somar(Dinheiro outro) {
        return new Dinheiro(valor.add(outro.valor));
    }

    public Dinheiro percentual(int porcento) {
        BigDecimal fator = BigDecimal.valueOf(porcento);
        return new Dinheiro(valor.multiply(fator).divide(BigDecimal.valueOf(100)));
    }

    public Dinheiro subtrair(Dinheiro outro) {
        return new Dinheiro(valor.subtract(outro.valor));
    }

    public boolean maiorQue(Dinheiro outro) {
        return valor.compareTo(outro.valor) > 0;
    }

    @Override
    public boolean equals(Object outro) {
        if (!(outro instanceof Dinheiro)) {
            return false;
        }
        return valor.equals(((Dinheiro) outro).valor);
    }

    @Override
    public int hashCode() {
        return valor.hashCode();
    }

    @Override
    public String toString() {
        return "R$ " + valor.toPlainString().replace('.', ',');
    }
}
