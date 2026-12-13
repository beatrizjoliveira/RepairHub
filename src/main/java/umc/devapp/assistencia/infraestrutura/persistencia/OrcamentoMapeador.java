package umc.devapp.assistencia.infraestrutura.persistencia;

import java.time.temporal.ChronoUnit;
import umc.devapp.assistencia.dominio.Dinheiro;
import umc.devapp.assistencia.dominio.orcamento.DescontoFixo;
import umc.devapp.assistencia.dominio.orcamento.ItemOrcamento;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.ServicoBase;

final class OrcamentoMapeador {

    private OrcamentoMapeador() {
    }

    static OrcamentoEntity paraEntity(Orcamento orcamento, ClienteEntity cliente) {
        OrcamentoEntity entity = new OrcamentoEntity();
        entity.id = orcamento.getId();
        entity.cliente = cliente;
        entity.aparelho = AparelhoMapeador.paraEntity(orcamento.getAparelho());
        for (ItemOrcamento item : orcamento.getItens()) {
            entity.itens.add(ItemEntity.de(item.getDescricao(), item.custo().comoBigDecimal()));
        }
        entity.desconto = orcamento.desconto().comoBigDecimal();
        entity.dataCriacao = orcamento.getDataCriacao();
        entity.validadeAte = orcamento.getValidadeAte();
        entity.prazoEntregaDias = orcamento.getPrazoEntregaDias();
        entity.garantiaDias = orcamento.getGarantiaDias();
        entity.tecnicoResponsavel = orcamento.getTecnicoResponsavel();
        entity.observacoes = orcamento.getObservacoes();
        entity.status = orcamento.getStatus();
        return entity;
    }

    static Orcamento paraDominio(OrcamentoEntity entity) {
        int validadeEmDias = (int) ChronoUnit.DAYS.between(entity.dataCriacao, entity.validadeAte);
        Orcamento.Builder builder = Orcamento.builder()
                .paraCliente(ClienteMapeador.paraDominio(entity.cliente))
                .doAparelho(AparelhoMapeador.paraDominio(entity.aparelho))
                .comDesconto(new DescontoFixo(Dinheiro.de(entity.desconto)))
                .criadoEm(entity.dataCriacao)
                .validoPorDias(validadeEmDias)
                .comPrazoDeEntregaEmDias(entity.prazoEntregaDias)
                .comGarantiaDeDias(entity.garantiaDias)
                .comTecnico(entity.tecnicoResponsavel)
                .comObservacoes(entity.observacoes)
                .comStatus(entity.status);
        for (ItemEntity item : entity.itens) {
            builder.comItem(new ServicoBase(item.descricao, Dinheiro.de(item.custo)));
        }
        Orcamento orcamento = builder.constroi();
        orcamento.definirId(entity.id);
        return orcamento;
    }
}
