package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.ClienteDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Cliente;

public class DeletaAssistenciaClienteAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ClienteDAO dao = new ClienteDAO();
        try {
            Cliente obj = new Cliente();
            obj.setId_cliente(Integer.parseInt(request.getParameter("txtid_cliente")));

            dao.deletar(obj);

            request.setAttribute("msg", "Cliente removido com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao deletar cliente: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
