package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.ServicoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Servico;

public class DeleteAssistenciaServicoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ServicoDAO dao = new ServicoDAO();
        try {
            Servico obj = new Servico();
            obj.setId_servico(Integer.parseInt(request.getParameter("txtid_servico")));

            dao.deletar(obj);

            request.setAttribute("msg", "Serviço removido com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao deletar serviço: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
