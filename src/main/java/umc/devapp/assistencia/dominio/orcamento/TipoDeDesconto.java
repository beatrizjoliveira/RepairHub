package umc.devapp.assistencia.dominio.orcamento;

import java.time.Clock;
import java.time.LocalDate;
import umc.devapp.assistencia.dominio.Validacao;

/**
 * Catálogo das regras de desconto disponíveis na API (Factory).
 * Cada constante sabe criar a sua regra; só POR_DATA usa os parâmetros.
 */
public enum TipoDeDesconto {
    SEM_DESCONTO((percentual, dataLimite, relogio) -> new SemDesconto()),
    A_VISTA((percentual, dataLimite, relogio) -> new DescontoAVista()),
    POR_DATA(TipoDeDesconto::descontoPorData);

    private final Criador criador;

    TipoDeDesconto(Criador criador) {
        this.criador = criador;
    }

    /** Para as regras sem parâmetros. POR_DATA exige os parâmetros, então falha com "Campo obrigatório". */
    public RegraDeDesconto criar() {
        return criar(null, null, null);
    }

    public RegraDeDesconto criar(Integer percentual, LocalDate dataLimite, Clock relogio) {
        return criador.criar(percentual, dataLimite, relogio);
    }

    private static RegraDeDesconto descontoPorData(Integer percentual, LocalDate dataLimite, Clock relogio) {
        Validacao.obrigatorio(percentual, "descontoPercentual");
        Validacao.obrigatorio(dataLimite, "descontoValidoAte");
        Validacao.obrigatorio(relogio, "relógio");
        // Uma promoção já vencida daria desconto zero sem avisar ninguém: melhor recusar.
        if (dataLimite.isBefore(LocalDate.now(relogio))) {
            throw new IllegalArgumentException("A data limite do desconto não pode estar no passado");
        }
        return new DescontoPorData(percentual, dataLimite, relogio);
    }

    @FunctionalInterface
    private interface Criador {
        RegraDeDesconto criar(Integer percentual, LocalDate dataLimite, Clock relogio);
    }
}
