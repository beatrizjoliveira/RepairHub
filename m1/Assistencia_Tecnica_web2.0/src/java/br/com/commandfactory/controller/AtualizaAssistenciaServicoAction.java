package br.com.commandfactory.controller;
/*
 * @author beatriz
 */
import dao.ServicoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Servico;
public class AtualizaAssistenciaServicoAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ServicoDAO dao = new ServicoDAO();
        try {
            String tipo = request.getParameter("txttipo_servico");
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            if (tipo == null || tipo.trim().isEmpty()) {
                request.setAttribute("msg", "Informe o tipo de serviço.");
                return "erro.jsp";
            }
            Servico obj = new Servico();
            obj.setId_servico(Integer.parseInt(request.getParameter("txtid_servico")));
            obj.setTipo_de_servico(tipo.trim());
            dao.atualizar(obj);
            request.setAttribute("msg", "Serviço atualizado com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao atualizar serviço: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
