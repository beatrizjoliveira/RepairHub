package umc.devapp.assistencia.comando;

/** Command: cada operação do sistema é um objeto que sabe se executar. */
public interface Comando {

    Object executar(EntradaDoComando entrada);
}
