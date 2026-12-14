package br.com.commandfactory.controller;

import dao.AparelhoDAO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Aparelho;
import util.Validador;

public class CadastraAssistenciaAparelhoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        AparelhoDAO dao = new AparelhoDAO();
        try {
            // o id_aparelho é AUTO_INCREMENT: quem gera é o banco, não o formulário
            Aparelho obj = new Aparelho.Builder()
                    .sistemaOperacional(Validador.limpar(request.getParameter("txtsistemaoperacional_aparelho")))
                    .armazenamento(Validador.limpar(request.getParameter("txtarmazenamento_aparelho")))
                    .descricaoDoProblema(Validador.limpar(request.getParameter("txtavaliacao_aparelho")))
                    .imei(Validador.soDigitos(request.getParameter("txtimei_aparelho")))
                    .cor(Validador.limpar(request.getParameter("txtcor_aparelho")))
                    .estadoConservacao(Validador.limpar(request.getParameter("txtconservacao_aparelho")))
                    .acessorios(Validador.limpar(request.getParameter("txtacessorios_aparelho")))
                    .numeroSerie(Validador.limpar(request.getParameter("txtnumeroserie_aparelho")))
                    .dataEntrada(Validador.hoje()) // a data de entrada é automática
                    .build();
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            String erro = obj.validar();
            if (erro != null) {
                request.setAttribute("msg", erro);
                return "erro.jsp";
            }
            dao.cadastrar(obj);
            request.setAttribute("msg", "Aparelho cadastrado com sucesso.");
            return "resultado.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar aparelho: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
