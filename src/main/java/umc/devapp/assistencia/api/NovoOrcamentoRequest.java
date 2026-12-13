package umc.devapp.assistencia.api;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.Validacao;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.aparelho.Imei;
import umc.devapp.assistencia.dominio.cliente.Cliente;
import umc.devapp.assistencia.dominio.orcamento.FabricaDeItens;
import umc.devapp.assistencia.dominio.orcamento.ItemOrcamento;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.RegraDeDesconto;
import umc.devapp.assistencia.dominio.orcamento.TipoDeAdicional;
import umc.devapp.assistencia.dominio.orcamento.TipoDeDesconto;

/**
 * Corpo do POST /api/orcamentos. O aparelho (1:1) e os itens (1:N) vêm aninhados.
 * O desconto POR_DATA exige descontoPercentual (0 a 100) e descontoValidoAte (AAAA-MM-DD).
 */
public record NovoOrcamentoRequest(Long clienteId, AparelhoDados aparelho, List<ItemDados> itens,
                                   TipoDeDesconto desconto, Integer descontoPercentual,
                                   LocalDate descontoValidoAte, Integer validadeEmDias,
                                   Integer prazoEntregaDias, Integer garantiaDias,
                                   String tecnico, String observacoes) {

    public record AparelhoDados(String sistemaOperacional, String armazenamento, String imei,
                                String cor, String numeroDeSerie, String defeitoRelatado,
                                String estadoFisico, String acessorios, String observacoes) {

        Aparelho paraDominio() {
            return Aparelho.builder().sistemaOperacional(sistemaOperacional).armazenamento(armazenamento)
                    .imei(new Imei(imei)).cor(textoOuVazio(cor))
                    .numeroDeSerie(textoOuVazio(numeroDeSerie)).defeitoRelatado(defeitoRelatado)
                    .estadoFisico(textoOuVazio(estadoFisico)).acessorios(textoOuVazio(acessorios))
                    .observacoes(textoOuVazio(observacoes)).constroi();
        }
    }

    public record ItemDados(String descricao, BigDecimal preco, List<TipoDeAdicional> adicionais) {

        ItemOrcamento paraDominio() {
            String descricaoLimpa = Validacao.textoObrigatorio(descricao, "descrição do item");
            Validacao.obrigatorio(preco, "preço do item");
            List<TipoDeAdicional> escolhidos = adicionais == null ? List.of() : adicionais;
            validarAdicionais(escolhidos);
            return FabricaDeItens.criar(descricaoLimpa, Dinheiro.de(preco), escolhidos);
        }

        /** Não aceita adicional nulo nem repetido (repetir cobraria o mesmo adicional duas vezes). */
        private static void validarAdicionais(List<TipoDeAdicional> escolhidos) {
            Set<TipoDeAdicional> vistos = EnumSet.noneOf(TipoDeAdicional.class);
            for (TipoDeAdicional adicional : escolhidos) {
                Validacao.obrigatorio(adicional, "adicional");
                if (!vistos.add(adicional)) {
                    throw new IllegalArgumentException("Adicional repetido: " + adicional);
                }
            }
        }
    }

    /** O relógio é o do serviço (o mesmo da aprovação), usado pelo desconto por data. */
    public Orcamento paraDominio(Cliente cliente, Clock relogio) {
        Validacao.obrigatorio(aparelho, "aparelho");
        Validacao.obrigatorio(itens, "itens");
        Orcamento.Builder builder = Orcamento.builder()
                .paraCliente(cliente)
                .doAparelho(aparelho.paraDominio())
                .comDesconto(regraDeDesconto(relogio))
                .comTecnico(textoOuVazio(tecnico))
                .comObservacoes(textoOuVazio(observacoes));
        for (ItemDados item : itens) {
            builder.comItem(Validacao.obrigatorio(item, "item").paraDominio());
        }
        aplicarOpcionais(builder);
        return builder.constroi();
    }

    private RegraDeDesconto regraDeDesconto(Clock relogio) {
        TipoDeDesconto tipo = desconto == null ? TipoDeDesconto.SEM_DESCONTO : desconto;
        boolean mandouParametros = descontoPercentual != null || descontoValidoAte != null;
        if (tipo != TipoDeDesconto.POR_DATA && mandouParametros) {
            throw new IllegalArgumentException(
                    "descontoPercentual e descontoValidoAte só valem para o desconto POR_DATA");
        }
        return tipo.criar(descontoPercentual, descontoValidoAte, relogio);
    }

    private void aplicarOpcionais(Orcamento.Builder builder) {
        if (validadeEmDias != null) {
            builder.validoPorDias(validadeEmDias);
        }
        if (prazoEntregaDias != null) {
            builder.comPrazoDeEntregaEmDias(prazoEntregaDias);
        }
        if (garantiaDias != null) {
            builder.comGarantiaDeDias(garantiaDias);
        }
    }

    private static String textoOuVazio(String texto) {
        return texto == null ? "" : texto;
    }
}
