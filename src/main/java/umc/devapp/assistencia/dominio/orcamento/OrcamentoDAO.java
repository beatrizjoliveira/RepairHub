package umc.devapp.assistencia.dominio.orcamento;

import java.util.List;
import java.util.Optional;

/** DAO (Data Access Object): contrato de acesso a dados. O serviço depende desta interface (DIP); a infraestrutura a implementa com JPA. */
public interface OrcamentoDAO {

    Orcamento salvar(Orcamento orcamento);

    Optional<Orcamento> buscarPorId(Long id);

    List<Orcamento> listarTodos();

    void remover(Long id);
}
