package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.ClienteResponse;

public class ListarClientesComando extends ComandoBase {

    public ListarClientesComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        return servicos.clientes().listar().stream().map(ClienteResponse::de).toList();
    }
}
