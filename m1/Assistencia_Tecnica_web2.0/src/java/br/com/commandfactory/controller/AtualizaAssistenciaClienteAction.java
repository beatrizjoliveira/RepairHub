package br.com.commandfactory.controller;
import dao.ClienteDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Cliente;
public class AtualizaAssistenciaClienteAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ClienteDAO dao = new ClienteDAO();
        try {
            int id = Integer.parseInt(request.getParameter("txtid_cliente"));
            String nome = request.getParameter("txtnome_cliente");
            String telefone = request.getParameter("txttelefone_cliente");
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            if (nome == null || nome.trim().isEmpty() || telefone == null || telefone.trim().isEmpty()) {
                request.setAttribute("msg", "Informe o nome e o telefone do cliente.");
                return "erro.jsp";
            }
            Cliente obj = new Cliente();

            obj.setId_cliente(id);
            obj.setNome(nome.trim());
            obj.setTelefone(telefone.trim());
            obj.setEmail(request.getParameter("txtemail_cliente"));
            dao.atualizar(obj);
            request.setAttribute("msg", "Cliente atualizado com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao atualizar cliente: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
