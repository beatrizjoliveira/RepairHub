package br.com.commandfactory.controller;
import dao.AparelhoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Aparelho;
public class CadastraAssistenciaAparelhoAction implements ICommand {
    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        AparelhoDAO dao = new AparelhoDAO();
        try {
            String sistemaOperacional = request.getParameter("txtsistemaoperacional_aparelho");
            String armazenamento = request.getParameter("txtarmazenamento_aparelho");
            String descricao = request.getParameter("txtavaliacao_aparelho");
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            if (sistemaOperacional == null || sistemaOperacional.trim().isEmpty() || armazenamento == null || armazenamento.trim().isEmpty() || descricao == null || descricao.trim().isEmpty()) {
                request.setAttribute("msg", "Informe o sistema operacional, o armazenamento e o defeito/avaliação.");
                return "erro.jsp";
            }
            Aparelho obj = new Aparelho();
            // o id_aparelho é AUTO_INCREMENT: quem gera é o banco, não o formulário
            obj.setSistemaOperacional(sistemaOperacional.trim());
            obj.setArmazenamento(armazenamento.trim());
            obj.setDescricao_do_problema(descricao.trim());
            dao.cadastrar(obj);
            request.setAttribute("msg", "Aparelho cadastrado com sucesso.");
            return "resultado.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar aparelho: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
