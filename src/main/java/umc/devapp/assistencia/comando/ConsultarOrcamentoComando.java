package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.OrcamentoResponse;

public class ConsultarOrcamentoComando extends ComandoBase {

    public ConsultarOrcamentoComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        return OrcamentoResponse.de(servicos.orcamentos().buscar(entrada.idObrigatorio()));
    }
}
