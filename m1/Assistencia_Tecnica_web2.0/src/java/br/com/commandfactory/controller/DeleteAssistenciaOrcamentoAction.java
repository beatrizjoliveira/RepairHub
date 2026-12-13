package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.OrcamentoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Orcamento;

public class DeleteAssistenciaOrcamentoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrcamentoDAO dao = new OrcamentoDAO();
        try {
            Orcamento obj = new Orcamento();
            obj.setId_orcamento(Integer.parseInt(request.getParameter("txtid_orcamento")));

            dao.deletar(obj);

            request.setAttribute("msg", "Orçamento removido com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao deletar orçamento: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
