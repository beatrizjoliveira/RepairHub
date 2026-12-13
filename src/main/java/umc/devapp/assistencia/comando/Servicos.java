package umc.devapp.assistencia.comando;

import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoService;

/** Pacote de serviços entregue a todos os comandos (mesmo construtor, para a fábrica criar por reflexão). */
public record Servicos(OrcamentoService orcamentos, ClienteService clientes) {
}
