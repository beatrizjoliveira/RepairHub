package br.com.commandfactory.controller;
/*
* @author beatriz
*/
import dao.ServicoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Servico;

public class ConsultaByIdAssistenciaServicoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ServicoDAO dao = new ServicoDAO();
        try {
            Servico filtro = new Servico();
            filtro.setId_servico(Integer.parseInt(request.getParameter("txtid_servico")));

            Servico encontrado = dao.consultarById(filtro);

            // o DAO devolve um objeto vazio (id 0) quando não acha nada
            if (encontrado == null || encontrado.getId_servico() == 0) {
                request.setAttribute("msg", "Nenhum serviço encontrado com o ID " + filtro.getId_servico() + ".");
                return "erro.jsp";
            }

            request.setAttribute("entidade", "Servico");
            request.setAttribute("objeto", encontrado);
            return "resultadoconsultarbyid.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao consultar serviço: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
