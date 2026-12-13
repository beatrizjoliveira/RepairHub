package br.com.commandfactory.controller;

import dao.PecaDAO;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Peca;

public class ConsultaTodosAssistenciaPecaAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {

        PecaDAO dao = new PecaDAO();

        try {

            List<Peca> lista = dao.consultarTodos();

            request.setAttribute("entidade", "Peca");
            request.setAttribute("lista", lista);

            return "resultadoconsultartodos.jsp";

        } catch (Exception ex) {

            request.setAttribute(
                    "msg",
                    "Erro ao consultar peças: " + ex.getMessage()
            );

            return "erro.jsp";
        }
    }
}