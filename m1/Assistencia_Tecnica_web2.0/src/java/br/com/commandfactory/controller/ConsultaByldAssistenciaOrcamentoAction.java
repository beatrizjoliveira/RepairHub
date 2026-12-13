package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.OrcamentoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Orcamento;

public class ConsultaByldAssistenciaOrcamentoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrcamentoDAO dao = new OrcamentoDAO();
        try {
            Orcamento filtro = new Orcamento();
            filtro.setId_orcamento(Integer.parseInt(request.getParameter("txtid_orcamento")));

            Orcamento encontrado = dao.consultarById(filtro);

            // o DAO devolve um objeto vazio (id 0) quando não acha nada
            if (encontrado == null || encontrado.getId_orcamento() == 0) {
                request.setAttribute("msg", "Nenhum orçamento encontrado com o ID " + filtro.getId_orcamento() + ".");
                return "erro.jsp";
            }

            request.setAttribute("entidade", "Orcamento");
            request.setAttribute("objeto", encontrado);
            return "resultadoconsultarbyid.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao consultar orçamento: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
