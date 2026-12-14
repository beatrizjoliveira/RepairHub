package br.com.commandfactory.controller;

import dao.OrcamentoDAO;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Orcamento;
import util.Validador;

public class AtualizaAssistenciaOrcamentoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrcamentoDAO dao = new OrcamentoDAO();
        try {
            int idOrcamento = Integer.parseInt(Validador.limpar(request.getParameter("txtid_orcamento")));
            int idCliente = Integer.parseInt(Validador.limpar(request.getParameter("txtid_cliente")));
            int idAparelho = Integer.parseInt(Validador.limpar(request.getParameter("txtid_aparelho")));
            double desconto = Validador.parseDecimal(request.getParameter("txtdesconto_orcamento"));
            String validadeTexto = request.getParameter("txtvalidade_orcamento");
            if (Validador.vazio(validadeTexto) || !Validador.dataValida(validadeTexto)) {
                request.setAttribute("msg", "Informe uma data de validade válida.");
                return "erro.jsp";
            }
            // o valor NÃO é digitado: o DAO recalcula depois de atualizar (processo automatizado)
            Orcamento obj = new Orcamento.Builder()
                    .idOrcamento(idOrcamento)
                    .idCliente(idCliente)
                    .idAparelho(idAparelho)
                    .desconto(desconto)
                    .dataValidade(Validador.parseData(validadeTexto))
                    .status(Validador.limpar(request.getParameter("txtstatus_orcamento")).toUpperCase())
                    .observacoes(Validador.limpar(request.getParameter("txtobservacoes_orcamento")))
                    .build();
            String erro = obj.validar();
            if (erro != null) {
                request.setAttribute("msg", erro);
                return "erro.jsp";
            }
            dao.atualizar(obj);
            request.setAttribute("msg", "Orçamento atualizado com sucesso. O valor foi recalculado.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "Dado numérico inválido (ID ou desconto).");
            return "erro.jsp";
        } catch (SQLIntegrityConstraintViolationException ex) {
            request.setAttribute("msg", "Não foi possível salvar: o cliente ou o aparelho não existe, "
                    + "ou o aparelho já está vinculado a outro orçamento (relação 1:1).");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao atualizar orçamento: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
