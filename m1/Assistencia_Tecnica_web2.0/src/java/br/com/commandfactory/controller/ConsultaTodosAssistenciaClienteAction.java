package br.com.commandfactory.controller;

import dao.ClienteDAO;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Cliente;

public class ConsultaTodosAssistenciaClienteAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {

        ClienteDAO dao = new ClienteDAO();

        try {

            List<Cliente> lista = dao.consultarTodos();

            request.setAttribute("entidade", "Cliente");
            request.setAttribute("lista", lista);

            return "resultadoconsultartodos.jsp";

        } catch (Exception ex) {

            request.setAttribute(
                    "msg",
                    "Erro ao consultar clientes: " + ex.getMessage()
            );

            return "erro.jsp";
        }
    }
}