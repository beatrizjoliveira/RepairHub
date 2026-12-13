package br.com.commandfactory.controller;
import dao.PecaDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Peca;
public class CadastraAssistenciaPecaAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        PecaDAO dao = new PecaDAO();
        try {
            String tipo = request.getParameter("txttipo_peca");
            String qtdTexto = request.getParameter("txtqtd_peca");
            // validação no servidor (campo ausente ou só com espaços)
            if (tipo == null || tipo.trim().isEmpty() || qtdTexto == null) {
                request.setAttribute("msg", "Informe o tipo e a quantidade da peça.");
                return "erro.jsp";
            }
            double quantidade = Double.parseDouble(qtdTexto.replace(",", "."));

            if (quantidade <= 0) {
                request.setAttribute("msg", "A quantidade deve ser maior que zero.");
                return "erro.jsp";
            }
            Peca obj = new Peca();
            obj.setTipo(tipo.trim());
            obj.setQuantidade(quantidade);
            obj.setId_orcamento(Integer.parseInt(request.getParameter("txtid_orcamento") ));
            dao.cadastrar(obj);
            request.setAttribute("msg", "Peça cadastrada com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "Dado numérico inválido (ID do orçamento ou quantidade).");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar peça: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
