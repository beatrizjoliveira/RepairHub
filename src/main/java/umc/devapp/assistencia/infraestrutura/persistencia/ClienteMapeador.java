package umc.devapp.assistencia.infraestrutura.persistencia;

import umc.devapp.assistencia.dominio.cliente.Cliente;

final class ClienteMapeador {

    private ClienteMapeador() {
    }

    static ClienteEntity paraEntity(Cliente cliente) {
        ClienteEntity entity = new ClienteEntity();
        entity.id = cliente.getId();
        entity.nome = cliente.getNome();
        entity.telefone = cliente.getTelefone();
        entity.email = cliente.getEmail();
        entity.dataCadastro = cliente.getDataCadastro();
        return entity;
    }

    static Cliente paraDominio(ClienteEntity entity) {
        Cliente cliente = new Cliente(entity.nome, entity.telefone, entity.email, entity.dataCadastro);
        cliente.definirId(entity.id);
        return cliente;
    }
}
