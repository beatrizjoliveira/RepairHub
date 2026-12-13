package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.ClienteDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Cliente;

public class ConsultaByldAssistenciaClienteAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ClienteDAO dao = new ClienteDAO();
        try {
            Cliente filtro = new Cliente();
            filtro.setId_cliente(Integer.parseInt(request.getParameter("txtid_cliente")));

            Cliente encontrado = dao.consultarById(filtro);

            // o DAO devolve um objeto vazio (id 0) quando não acha nada
            if (encontrado == null || encontrado.getId_cliente() == 0) {
                request.setAttribute("msg", "Nenhum cliente encontrado com o ID " + filtro.getId_cliente() + ".");
                return "erro.jsp";
            }

            request.setAttribute("entidade", "Cliente");
            request.setAttribute("objeto", encontrado);
            return "resultadoconsultarbyid.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao consultar cliente: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
