package br.com.commandfactory.controller;

import dao.OrcamentoDAO;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Orcamento;

public class ConsultaTodosAssistenciaOrcamentoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {

        OrcamentoDAO dao = new OrcamentoDAO();

        try {

            List<Orcamento> lista = dao.consultarTodos();

            request.setAttribute("entidade", "Orcamento");
            request.setAttribute("lista", lista);

            return "resultadoconsultartodos.jsp";

        } catch (Exception ex) {

            request.setAttribute(
                "msg",
                "Erro ao consultar orçamentos: " + ex.getMessage()
            );

            return "erro.jsp";
        }
    }
}