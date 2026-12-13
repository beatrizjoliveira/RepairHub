package controller;
import br.com.commandfactory.controller.ICommand;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
/**
 * 
 * @author beatriz
 */
@WebServlet(name = "ManterOrcamento", urlPatterns = {"/ManterOrcamento"})
public class ManterOrcamento extends HttpServlet {
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // lê os campos do formulário como UTF-8 (sem isso o Tomcat troca os acentos)
        // e precisa vir antes de qualquer request.getParameter()
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        try {
            String paramAction = request.getParameter("btnop");
            String acaoFormatada = paramAction.substring(0, 1).toUpperCase() + paramAction.substring(1);
            if (acaoFormatada.endsWith("r")) {
                acaoFormatada = acaoFormatada.substring(0, acaoFormatada.length() - 1);
            }
            String nomeDaClasse = "br.com.commandfactory.controller." + acaoFormatada + "AssistenciaOrcamentoAction";
            Class classAction = Class.forName(nomeDaClasse);

            ICommand commandAction = (ICommand) classAction.newInstance();
            String pageAction = commandAction.executar(request, response);
            request.getRequestDispatcher(pageAction).forward(request, response);
        } catch (ClassNotFoundException e) {
            // o valor de btnop não corresponde a nenhuma ação existente
            request.setAttribute("msg", "Operação inválida.");
            request.getRequestDispatcher("erro.jsp").forward(request, response);
        } catch (Exception e) {
            System.out.println("DIAGNÓSTICO DE ERRO ");
            if (e != null) {
                System.out.println("Mensagem: " + e.getMessage());
                System.out.println("Causa: " + e.getCause());
            }
            System.out.println("");
            String msg = "Erro Genérico";
            request.setAttribute("msg", msg);
            request.getRequestDispatcher("erro.jsp").forward(request, response);
        }
    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
}
