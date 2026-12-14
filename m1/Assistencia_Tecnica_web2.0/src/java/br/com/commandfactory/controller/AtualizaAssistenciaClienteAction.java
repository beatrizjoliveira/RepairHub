package br.com.commandfactory.controller;

import dao.ClienteDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Cliente;
import util.Validador;

public class AtualizaAssistenciaClienteAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ClienteDAO dao = new ClienteDAO();
        try {
            int id = Integer.parseInt(request.getParameter("txtid_cliente"));
            Cliente obj = new Cliente.Builder()
                    .idCliente(id)
                    .nome(Validador.limpar(request.getParameter("txtnome_cliente")))
                    .telefone(Validador.limpar(request.getParameter("txttelefone_cliente")))
                    .email(Validador.limpar(request.getParameter("txtemail_cliente")))
                    .bairro(Validador.limpar(request.getParameter("txtbairro_cliente")))
                    .endereco(Validador.limpar(request.getParameter("txtendereco_cliente")))
                    .cidade(Validador.limpar(request.getParameter("txtcidade_cliente")))
                    .estado(Validador.limpar(request.getParameter("txtestado_cliente")).toUpperCase())
                    .cep(Validador.soDigitos(request.getParameter("txtcep_cliente")))
                    .build();
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            String erro = obj.validar();
            if (erro != null) {
                request.setAttribute("msg", erro);
                return "erro.jsp";
            }
            dao.atualizar(obj);
            request.setAttribute("msg", "Cliente atualizado com sucesso.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "ID inválido.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao atualizar cliente: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
