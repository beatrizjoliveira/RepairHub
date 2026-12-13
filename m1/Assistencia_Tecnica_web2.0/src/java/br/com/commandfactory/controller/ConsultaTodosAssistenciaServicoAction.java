package br.com.commandfactory.controller;

import dao.ServicoDAO;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Servico;

public class ConsultaTodosAssistenciaServicoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {

        ServicoDAO dao = new ServicoDAO();

        try {

            List<Servico> lista = dao.consultarTodos();

            request.setAttribute("entidade", "Servico");
            request.setAttribute("lista", lista);

            return "resultadoconsultartodos.jsp";

        } catch (Exception ex) {

            request.setAttribute(
                "msg",
                "Erro ao consultar serviços: " + ex.getMessage()
            );

            return "erro.jsp";
        }
    }
}