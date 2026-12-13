package umc.devapp.assistencia.dominio.orcamento;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.Entidade;
import umc.devapp.assistencia.dominio.Validacao;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.cliente.Cliente;

/**
 * Relacionamentos: Cliente 1:N Orcamento; Orcamento 1:1 Aparelho;
 * Orcamento 1:N ItemOrcamento (composição: os itens não existem sem o orçamento).
 */
public class Orcamento extends Entidade {

    private final Cliente cliente;
    private final Aparelho aparelho;
    private final ItensDoOrcamento itens;
    private final RegraDeDesconto regraDeDesconto;
    private final LocalDate dataCriacao;
    private final LocalDate validadeAte;
    private int prazoEntregaDias;
    private int garantiaDias;
    private String tecnicoResponsavel;
    private String observacoes;
    private StatusOrcamento status;

    private Orcamento(Builder builder) {
        this.cliente = builder.cliente;
        this.aparelho = builder.aparelho;
        this.itens = new ItensDoOrcamento(builder.itens);
        this.regraDeDesconto = builder.regraDeDesconto;
        this.dataCriacao = builder.criadoEm;
        this.validadeAte = builder.criadoEm.plusDays(builder.validadeEmDias);
        this.prazoEntregaDias = builder.prazoEntregaDias;
        this.garantiaDias = builder.garantiaDias;
        this.tecnicoResponsavel = builder.tecnicoResponsavel;
        this.observacoes = builder.observacoes;
        this.status = builder.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Dinheiro subtotal() {
        return itens.subtotal();
    }

    public Dinheiro desconto() {
        return regraDeDesconto.descontoSobre(subtotal());
    }

    public Dinheiro total() {
        return subtotal().subtrair(desconto());
    }

    /** Processo de negócio: só aprova orçamento pendente e dentro da validade. */
    public void aprovar(LocalDate hoje) {
        exigirPendente("aprovar");
        if (hoje.isAfter(validadeAte)) {
            throw new IllegalStateException("Orçamento vencido em " + validadeAte);
        }
        this.status = StatusOrcamento.APROVADO;
    }

    public void recusar() {
        exigirPendente("recusar");
        this.status = StatusOrcamento.RECUSADO;
    }

    /** Atualização das condições (PUT): só enquanto o orçamento está pendente. */
    public void atualizarCondicoes(int novoPrazoEntregaDias, int novaGarantiaDias,
                                   String novoTecnico, String novasObservacoes) {
        exigirPendente("alterar");
        this.prazoEntregaDias = Validacao.naoNegativo(novoPrazoEntregaDias, "prazo de entrega");
        this.garantiaDias = Validacao.naoNegativo(novaGarantiaDias, "garantia");
        this.tecnicoResponsavel = Validacao.obrigatorio(novoTecnico, "técnico");
        this.observacoes = Validacao.obrigatorio(novasObservacoes, "observações");
    }

    private void exigirPendente(String acao) {
        if (status != StatusOrcamento.PENDENTE) {
            throw new IllegalStateException("Só é possível " + acao + " um orçamento pendente");
        }
    }

    public Cliente getCliente() { return cliente; }
    public Aparelho getAparelho() { return aparelho; }
    public List<ItemOrcamento> getItens() { return itens.comoLista(); }
    public LocalDate getDataCriacao() { return dataCriacao; }
    public LocalDate getValidadeAte() { return validadeAte; }
    public int getPrazoEntregaDias() { return prazoEntregaDias; }
    public int getGarantiaDias() { return garantiaDias; }
    public String getTecnicoResponsavel() { return tecnicoResponsavel; }
    public String getObservacoes() { return observacoes; }
    public StatusOrcamento getStatus() { return status; }

    /** Builder (classe interna, interface fluente). Obrigatórios: cliente, aparelho e 1+ item. */
    public static class Builder {

        private Cliente cliente;
        private Aparelho aparelho;
        private final List<ItemOrcamento> itens = new ArrayList<>();
        private RegraDeDesconto regraDeDesconto = new SemDesconto();
        private LocalDate criadoEm = LocalDate.now();
        private int validadeEmDias = 7;
        private int prazoEntregaDias = 3;
        private int garantiaDias = 90;
        private String tecnicoResponsavel = "";
        private String observacoes = "";
        private StatusOrcamento status = StatusOrcamento.PENDENTE;

        public Builder paraCliente(Cliente valor) { this.cliente = valor; return this; }
        public Builder doAparelho(Aparelho valor) { this.aparelho = valor; return this; }
        public Builder comItem(ItemOrcamento valor) { this.itens.add(Validacao.obrigatorio(valor, "item")); return this; }
        public Builder comDesconto(RegraDeDesconto valor) { this.regraDeDesconto = valor; return this; }
        public Builder criadoEm(LocalDate valor) { this.criadoEm = valor; return this; }
        public Builder validoPorDias(int dias) { this.validadeEmDias = Validacao.naoNegativo(dias, "validade"); return this; }
        public Builder comPrazoDeEntregaEmDias(int dias) { this.prazoEntregaDias = Validacao.naoNegativo(dias, "prazo de entrega"); return this; }
        public Builder comGarantiaDeDias(int dias) { this.garantiaDias = Validacao.naoNegativo(dias, "garantia"); return this; }
        public Builder comTecnico(String valor) { this.tecnicoResponsavel = valor; return this; }
        public Builder comObservacoes(String valor) { this.observacoes = valor; return this; }

        public Builder comStatus(StatusOrcamento valor) { this.status = Validacao.obrigatorio(valor, "status"); return this; }

        public Orcamento constroi() {
            Validacao.obrigatorio(cliente, "cliente");
            Validacao.obrigatorio(aparelho, "aparelho");
            Validacao.obrigatorio(regraDeDesconto, "regra de desconto");
            Validacao.obrigatorio(criadoEm, "data de criação");
            return new Orcamento(this);
        }
    }
}
