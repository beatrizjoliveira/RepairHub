package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.AparelhoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Aparelho;

public class DeleteAssistenciaAparelhoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        AparelhoDAO dao = new AparelhoDAO();
        try {
            Aparelho obj = new Aparelho();
            obj.setId_aparelho(Integer.parseInt(request.getParameter("txtid_aparelho")));

            dao.deletar(obj);

            request.setAttribute("msg", "Aparelho removido com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao deletar aparelho: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
