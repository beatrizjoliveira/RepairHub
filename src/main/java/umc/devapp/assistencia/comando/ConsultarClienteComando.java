package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.api.ClienteResponse;

public class ConsultarClienteComando extends ComandoBase {

    public ConsultarClienteComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        return ClienteResponse.de(servicos.clientes().buscar(entrada.idObrigatorio()));
    }
}
