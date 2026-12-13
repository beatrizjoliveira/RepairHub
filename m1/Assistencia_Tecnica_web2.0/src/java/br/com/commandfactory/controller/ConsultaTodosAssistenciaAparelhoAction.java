package br.com.commandfactory.controller;

import dao.AparelhoDAO;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Aparelho;

public class ConsultaTodosAssistenciaAparelhoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {

        AparelhoDAO dao = new AparelhoDAO();

        try {

            List<Aparelho> lista = dao.consultarTodos();

            request.setAttribute("entidade", "Aparelho");
            request.setAttribute("lista", lista);

            return "resultadoconsultartodos.jsp";

        } catch (Exception ex) {

            request.setAttribute(
                    "msg",
                    "Erro ao consultar aparelhos: " + ex.getMessage()
            );

            return "erro.jsp";
        }
    }
}