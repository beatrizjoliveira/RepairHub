package umc.devapp.assistencia.comando;

import java.util.List;
import java.util.Set;

/**
 * Factory Method por reflexão (como na Aula 07): o nome da operação vira a classe
 * "<Operacao>Comando", criada com Class.forName. Diferença para a aula: só operações
 * da lista abaixo são aceitas, então um nome vindo de fora nunca carrega uma classe arbitrária.
 */
public class FabricaDeComandos {

    private static final String PACOTE = "umc.devapp.assistencia.comando.";
    private static final String SUFIXO = "Comando";
    private static final Set<String> OPERACOES = Set.of(
            "CadastrarOrcamento", "ConsultarOrcamento", "ListarOrcamentos",
            "AtualizarOrcamento", "AlterarStatusOrcamento", "RemoverOrcamento",
            "CadastrarCliente", "ConsultarCliente", "ListarClientes",
            "AtualizarCliente", "RemoverCliente");

    private final Servicos servicos;

    public FabricaDeComandos(Servicos servicos) {
        this.servicos = servicos;
    }

    public Comando criar(String operacao) {
        if (operacao == null || !OPERACOES.contains(operacao)) {
            throw new IllegalArgumentException("Operação desconhecida: " + operacao);
        }
        try {
            Class<?> classe = Class.forName(PACOTE + operacao + SUFIXO);
            return (Comando) classe.getConstructor(Servicos.class).newInstance(servicos);
        } catch (ReflectiveOperationException erro) {
            throw new ComandoIndisponivelException(operacao, erro);
        }
    }

    public Object executar(String operacao, EntradaDoComando entrada) {
        return criar(operacao).executar(entrada);
    }

    public <R> R executar(String operacao, EntradaDoComando entrada, Class<R> tipo) {
        return tipo.cast(executar(operacao, entrada));
    }

    public <R> List<R> executarLista(String operacao, EntradaDoComando entrada, Class<R> tipo) {
        List<?> itens = (List<?>) executar(operacao, entrada);
        return itens.stream().map(tipo::cast).toList();
    }
}
