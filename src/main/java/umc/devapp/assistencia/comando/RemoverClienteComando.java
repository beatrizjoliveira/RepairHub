package umc.devapp.assistencia.comando;

public class RemoverClienteComando extends ComandoBase {

    public RemoverClienteComando(Servicos servicos) {
        super(servicos);
    }

    @Override
    public Object executar(EntradaDoComando entrada) {
        servicos.clientes().remover(entrada.idObrigatorio());
        return null;
    }
}
