package br.com.commandfactory.controller;
/*
 * @author beatriz
 */
import dao.PecaDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Peca;
public class ConsultaByldAssistenciaPecaAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        PecaDAO dao = new PecaDAO();
        try {
            Peca filtro = new Peca();
            filtro.setId_peca(Integer.parseInt(request.getParameter("txtid_peca")));
            Peca encontrado = dao.consultarById(filtro);
            // o DAO devolve um objeto vazio (id 0) quando não acha nada
            if (encontrado == null || encontrado.getId_peca() == 0) {
                request.setAttribute("msg", "Nenhuma peça encontrada com o ID " + filtro.getId_peca() + ".");
                return "erro.jsp";
            }

            request.setAttribute("entidade", "Peca");
            request.setAttribute("objeto", encontrado);
            return "resultadoconsultarbyid.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao consultar peça: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
