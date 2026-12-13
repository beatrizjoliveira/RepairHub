package br.com.commandfactory.controller;
import dao.AparelhoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Aparelho;
public class AtualizaAssistenciaAparelhoAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        AparelhoDAO dao = new AparelhoDAO();
        try {
            int id = Integer.parseInt(request.getParameter("txtid_aparelho"));
            String sistemaOperacional =

            request.getParameter("txtsistemaoperacional_aparelho");
            String armazenamento = request.getParameter("txtarmazenamento_aparelho");
            String descricao = request.getParameter("txtavaliacao_aparelho");
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            if (sistemaOperacional == null || sistemaOperacional.trim().isEmpty() || armazenamento == null || armazenamento.trim().isEmpty() || descricao == null || descricao.trim().isEmpty()) {
                request.setAttribute("msg", "Informe o sistema operacional, o armazenamento e o defeito/avaliação.");
                return "erro.jsp";
            }
            Aparelho obj = new Aparelho();
            obj.setId_aparelho(id);
            obj.setSistemaOperacional(sistemaOperacional.trim());
            obj.setArmazenamento(armazenamento.trim());
            obj.setDescricao_do_problema(descricao.trim());
            dao.atualizar(obj);
            request.setAttribute("msg", "Aparelho atualizado com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao atualizar aparelho: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
