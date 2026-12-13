package br.com.commandfactory.controller;
import dao.ServicoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Servico;
public class CadastraAssistenciaServicoAction implements ICommand {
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
            obj.setTipo_de_servico(tipo.trim());
            obj.setId_orcamento(Integer.parseInt(request.getParameter("txtid_orcamento") ));
            dao.cadastrar(obj);
            request.setAttribute("msg", "Serviço cadastrado com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID do orçamento inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar serviço: " + ex.getMessage());
            return "erro.jsp";
        }

    }
}
