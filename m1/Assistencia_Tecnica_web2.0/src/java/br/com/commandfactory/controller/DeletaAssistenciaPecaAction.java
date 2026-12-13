package br.com.commandfactory.controller;

import dao.PecaDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Peca;

public class DeletaAssistenciaPecaAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {

        PecaDAO dao = new PecaDAO();

        try {

            Peca obj = new Peca();

            obj.setId_peca(
                Integer.parseInt(
                    request.getParameter("txtid_peca")
                )
            );

            dao.deletar(obj);

            request.setAttribute(
                "msg",
                "Peça removida com sucesso."
            );

            return "resultado.jsp";

        } catch (NumberFormatException ex) {

            request.setAttribute(
                "msg",
                "ID inválido."
            );

            return "erro.jsp";

        } catch (Exception ex) {

            request.setAttribute(
                "msg",
                "Erro ao deletar peça: " + ex.getMessage()
            );

            return "erro.jsp";
        }
    }
}