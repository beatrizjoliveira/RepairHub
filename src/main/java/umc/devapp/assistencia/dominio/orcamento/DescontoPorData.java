package umc.devapp.assistencia.dominio.orcamento;

import java.time.Clock;
import java.time.LocalDate;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.Validacao;

/**
 * Promoção válida até uma data (como no exercício Promoção). O Clock facilita os testes.
 * O percentual vai de 0 a 100: acima disso o desconto passaria do subtotal e o total ficaria negativo.
 */
public class DescontoPorData implements RegraDeDesconto {

    private static final int PERCENTUAL_MAXIMO = 100;

    private final int percentual;
    private final LocalDate dataLimite;
    private final Clock relogio;

    public DescontoPorData(int percentual, LocalDate dataLimite, Clock relogio) {
        Validacao.naoNegativo(percentual, "percentual");
        if (percentual > PERCENTUAL_MAXIMO) {
            throw new IllegalArgumentException("O percentual do desconto não pode passar de 100");
        }
        this.percentual = percentual;
        this.dataLimite = Validacao.obrigatorio(dataLimite, "data limite");
        this.relogio = Validacao.obrigatorio(relogio, "relógio");
    }

    @Override
    public Dinheiro descontoSobre(Dinheiro subtotal) {
        if (LocalDate.now(relogio).isAfter(dataLimite)) {
            return Dinheiro.ZERO;
        }
        return subtotal.percentual(percentual);
    }
}
