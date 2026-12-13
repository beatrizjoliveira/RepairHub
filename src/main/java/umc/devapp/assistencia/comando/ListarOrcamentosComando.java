package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.OrcamentoResponse;

public class ListarOrcamentosComando extends ComandoBase {

    public ListarOrcamentosComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        return servicos.orcamentos().listar().stream().map(OrcamentoResponse::de).toList();
    }
}
