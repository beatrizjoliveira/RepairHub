package umc.devapp.assistencia.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import umc.devapp.assistencia.dominio.aparelho.Aparelho;
import umc.devapp.assistencia.dominio.orcamento.ItemOrcamento;
import umc.devapp.assistencia.dominio.orcamento.Orcamento;
import umc.devapp.assistencia.dominio.orcamento.StatusOrcamento;

public record OrcamentoResponse(Long id, ClienteResponse cliente, AparelhoResponse aparelho,
                                List<ItemResponse> itens, BigDecimal subtotal, BigDecimal desconto,
                                BigDecimal total, StatusOrcamento status, LocalDate dataCriacao,
                                LocalDate validadeAte, int prazoEntregaDias, int garantiaDias,
                                String tecnico, String observacoes) {

    public record AparelhoResponse(Long id, String sistemaOperacional, String armazenamento,
                                   String imei, String cor, String numeroDeSerie,
                                   String defeitoRelatado, String estadoFisico,
                                   String acessorios, LocalDate dataEntrada, String observacoes) {

        static AparelhoResponse de(Aparelho a) {
            return new AparelhoResponse(a.getId(), a.getSistemaOperacional(), a.getArmazenamento(),
                    a.getImei().toString(), a.getCor(), a.getNumeroDeSerie(), a.getDefeitoRelatado(),
                    a.getEstadoFisico(), a.getAcessoriosEntregues(), a.getDataEntrada(), a.getObservacoes());
        }
    }

    public record ItemResponse(String descricao, BigDecimal custo) {

        static ItemResponse de(ItemOrcamento item) {
            return new ItemResponse(item.getDescricao(), item.custo().comoBigDecimal());
        }
    }

    public static OrcamentoResponse de(Orcamento o) {
        List<ItemResponse> itens = o.getItens().stream().map(ItemResponse::de).toList();
        return new OrcamentoResponse(o.getId(), ClienteResponse.de(o.getCliente()),
                AparelhoResponse.de(o.getAparelho()), itens,
                o.subtotal().comoBigDecimal(), o.desconto().comoBigDecimal(),
                o.total().comoBigDecimal(), o.getStatus(), o.getDataCriacao(), o.getValidadeAte(),
                o.getPrazoEntregaDias(), o.getGarantiaDias(), o.getTecnicoResponsavel(),
                o.getObservacoes());
    }
}
