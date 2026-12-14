package br.com.commandfactory.controller;

import dao.ServicoDAO;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Servico;
import util.Validador;

public class CadastraAssistenciaServicoAction implements ICommand {

    @Override
    public String executar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ServicoDAO dao = new ServicoDAO();
        try {
            int idOrcamento = Integer.parseInt(Validador.limpar(request.getParameter("txtid_orcamento")));
            double preco = Validador.parseDecimal(request.getParameter("txtpreco_servico"));
            double tempo = Validador.parseDecimal(request.getParameter("txttempo_servico"));
            int garantia = Integer.parseInt(Validador.limpar(request.getParameter("txtgarantia_servico")));
            String dataTexto = request.getParameter("txtdata_servico");
            if (!Validador.dataValida(dataTexto)) {
                request.setAttribute("msg", "Data de execução inválida.");
                return "erro.jsp";
            }
            Servico obj = new Servico.Builder()
                    .idOrcamento(idOrcamento)
                    .tipoDeServico(Validador.limpar(request.getParameter("txttipo_servico")))
                    .descricao(Validador.limpar(request.getParameter("txtdescricao_servico")))
                    .preco(preco)
                    .tempoEstimadoHoras(tempo)
                    .garantiaDias(garantia)
                    .tecnicoResponsavel(Validador.limpar(request.getParameter("txttecnico_servico")))
                    .status(Validador.limpar(request.getParameter("txtstatus_servico")).toUpperCase())
                    .dataExecucao(Validador.parseData(dataTexto))
                    .build();
            // validação no servidor: o "required" do HTML aceita só espaços em branco
            String erro = obj.validar();
            if (erro != null) {
                request.setAttribute("msg", erro);
                return "erro.jsp";
            }
            dao.cadastrar(obj); // o DAO também recalcula o valor do orçamento
            request.setAttribute("msg", "Serviço cadastrado com sucesso. O valor do orçamento foi recalculado.");
            return "resultado.jsp";
        } catch (NumberFormatException ex) {
            request.setAttribute("msg", "Dado numérico inválido (ID do orçamento, preço, tempo ou garantia).");
            return "erro.jsp";
        } catch (SQLIntegrityConstraintViolationException ex) {
            request.setAttribute("msg", "Orçamento não encontrado para o ID informado.");
            return "erro.jsp";
        } catch (Exception ex) {
            request.setAttribute("msg", "Erro ao cadastrar serviço: " + ex.getMessage());
            return "erro.jsp";
        }
    }
}
