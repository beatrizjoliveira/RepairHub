package br.com.commandfactory.controller;

import dao.PecaDAO;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Peca;
import util.Validador;

public class CadastraAssistenciaPecaAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        PecaDAO dao = new PecaDAO();
        try {
            // parse dos números (campo ausente ou inválido cai no NumberFormatException abaixo)
            int idOrcamento = Integer.parseInt(Validador.limpar(request.getParameter("txtid_orcamento")));
            double quantidade = Validador.parseDecimal(request.getParameter("txtqtd_peca"));
            double preco = Validador.parseDecimal(request.getParameter("txtpreco_peca"));
            int garantia = Integer.parseInt(Validador.limpar(request.getParameter("txtgarantia_peca")));
            Peca obj = new Peca.Builder()
                    .idOrcamento(idOrcamento)
                    .tipo(Validador.limpar(request.getParameter("txttipo_peca")))
                    .quantidade(quantidade)
                    .nome(Validador.limpar(request.getParameter("txtnome_peca")))
                    .unidadeMedida(Validador.limpar(request.getParameter("txtunidade_medida_peca")))
                    .precoUnitario(preco)
                    .garantiaMeses(garantia)
                    .fornecedor(Validador.limpar(request.getParameter("txtfornecedor_peca")))
                    .codigo(Validador.limpar(request.getParameter("txtcodigo_peca")))
                    .build();
            // validação no servidor (campos vazios, faixas de valores, tamanhos)
            String erro = obj.validar();
            if (erro != null) {
                request.setAttribute("msg", erro);
                return "erro.jsp";
            }
            dao.cadastrar(obj); // o DAO também recalcula o valor do orçamento
            request.setAttribute("msg", "Peça cadastrada com sucesso. O valor do orçamento foi recalculado.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "Dado numérico inválido (ID do orçamento, quantidade, preço ou garantia).");
            return "erro.jsp";
        } catch (SQLIntegrityConstraintViolationException ex) {
            request.setAttribute("msg", "Orçamento não encontrado para o ID informado.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar peça: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
