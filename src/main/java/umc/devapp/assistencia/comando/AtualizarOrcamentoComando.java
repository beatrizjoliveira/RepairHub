package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.AtualizacaoDeOrcamentoRequest;
import umc.devapp.assistencia.api.OrcamentoResponse;

public class AtualizarOrcamentoComando extends ComandoBase {

    public AtualizarOrcamentoComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        AtualizacaoDeOrcamentoRequest dados = entrada.corpo(AtualizacaoDeOrcamentoRequest.class);
        return OrcamentoResponse.de(dados.aplicarEm(servicos.orcamentos(), entrada.idObrigatorio()));
    }
}
