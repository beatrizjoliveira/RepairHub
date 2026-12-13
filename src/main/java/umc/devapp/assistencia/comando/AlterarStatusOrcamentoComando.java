package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.AlteracaoDeStatusRequest;
import umc.devapp.assistencia.api.OrcamentoResponse;

public class AlterarStatusOrcamentoComando extends ComandoBase {

    public AlterarStatusOrcamentoComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        AlteracaoDeStatusRequest dados = entrada.corpo(AlteracaoDeStatusRequest.class);
        return OrcamentoResponse.de(dados.aplicarEm(servicos.orcamentos(), entrada.idObrigatorio()));
    }
}
