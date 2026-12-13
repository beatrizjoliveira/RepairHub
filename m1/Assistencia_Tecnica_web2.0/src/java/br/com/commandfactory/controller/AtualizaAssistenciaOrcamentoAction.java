package br.com.commandfactory.controller;
import dao.OrcamentoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Orcamento;
public class AtualizaAssistenciaOrcamentoAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrcamentoDAO dao = new OrcamentoDAO();
        try {
            Orcamento obj = new Orcamento();
            obj.setId_orcamento(Integer.parseInt(request.getParameter("txtid_orcamento")));
            obj.setId_cliente(Integer.parseInt(request.getParameter("txtid_cliente")));
            String valorTexto = request.getParameter("txtvalor_orcamento");
            // sem esse teste, um campo ausente gerava NullPointerException
            if (valorTexto == null) {
                request.setAttribute("msg", "Informe o valor do orçamento.");
                return "erro.jsp";
            }
            double valor = Double.parseDouble(valorTexto.replace(",", "."));
            // valor negativo não faz sentido para um orçamento
            if (valor < 0) {
                request.setAttribute("msg", "O valor do orçamento não pode ser negativo.");
                return "erro.jsp";
            }
            obj.setValor_orcamento(valor);
            dao.atualizar(obj);
            request.setAttribute("msg", "Orçamento atualizado com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "Dado numérico inválido (ID ou valor).");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao atualizar orçamento: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
