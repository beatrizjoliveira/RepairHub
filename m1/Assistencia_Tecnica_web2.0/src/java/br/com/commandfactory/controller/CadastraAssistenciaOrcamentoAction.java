package br.com.commandfactory.controller;

import dao.OrcamentoDAO;
import java.sql.Date;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Orcamento;
import util.Validador;

public class CadastraAssistenciaOrcamentoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrcamentoDAO dao = new OrcamentoDAO();
        try {
            // o valor do orçamento NÃO é digitado: o sistema calcula (serviços + peças - desconto)
            int idCliente = Integer.parseInt(Validador.limpar(request.getParameter("txtid_cliente")));
            int idAparelho = Integer.parseInt(Validador.limpar(request.getParameter("txtid_aparelho")));
            double desconto = Validador.parseDecimal(request.getParameter("txtdesconto_orcamento"));
            String validadeTexto = request.getParameter("txtvalidade_orcamento");
            if (!Validador.dataValida(validadeTexto)) {
                request.setAttribute("msg", "Data de validade inválida.");
                return "erro.jsp";
            }
            // se a validade não for informada, o sistema assume 15 dias a partir de hoje
            Date validade = Validador.vazio(validadeTexto) ? Validador.hojeMais(15) : Validador.parseData(validadeTexto);
            Orcamento obj = new Orcamento.Builder()
                    .idCliente(idCliente)
                    .idAparelho(idAparelho)
                    .desconto(desconto)
                    .dataCriacao(Validador.hoje())
                    .dataValidade(validade)
                    .status(Validador.limpar(request.getParameter("txtstatus_orcamento")).toUpperCase())
                    .observacoes(Validador.limpar(request.getParameter("txtobservacoes_orcamento")))
                    .build();
            String erro = obj.validar();
            if (erro != null) {
                request.setAttribute("msg", erro);
                return "erro.jsp";
            }
            dao.cadastrar(obj);
            request.setAttribute("msg", "Orçamento cadastrado com sucesso. O valor será calculado ao adicionar serviços e peças.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "Dado numérico inválido (ID ou desconto).");
            return "erro.jsp";
        } catch (SQLIntegrityConstraintViolationException ex) {
            // FK inexistente ou UNIQUE do 1:1 violado (aparelho já tem orçamento)
            request.setAttribute("msg", "Não foi possível salvar: o cliente ou o aparelho não existe, "
                    + "ou o aparelho já está vinculado a outro orçamento (relação 1:1).");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar orçamento: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
