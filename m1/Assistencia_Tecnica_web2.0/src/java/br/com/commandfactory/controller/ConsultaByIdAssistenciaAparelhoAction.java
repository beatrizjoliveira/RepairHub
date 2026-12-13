package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.AparelhoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Aparelho;

public class ConsultaByIdAssistenciaAparelhoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        AparelhoDAO dao = new AparelhoDAO();
        try {
            Aparelho filtro = new Aparelho();
            filtro.setId_aparelho(Integer.parseInt(request.getParameter("txtid_aparelho")));

            Aparelho encontrado = dao.consultarById(filtro);

            // o DAO devolve um objeto vazio (id 0) quando não acha nada
            if (encontrado == null || encontrado.getId_aparelho() == 0) {
                request.setAttribute("msg", "Nenhum aparelho encontrado com o ID " + filtro.getId_aparelho() + ".");
                return "erro.jsp";
            }

            request.setAttribute("entidade", "Aparelho");
            request.setAttribute("objeto", encontrado);
            return "resultadoconsultarbyid.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao consultar aparelho: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
