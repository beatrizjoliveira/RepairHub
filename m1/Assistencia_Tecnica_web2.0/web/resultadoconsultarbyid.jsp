<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="model.Cliente"%>
<%@page import="model.Aparelho"%>
<%@page import="model.Orcamento"%>
<%@page import="model.Peca"%>
<%@page import="model.Servico"%>
<%!
    // escapa os caracteres especiais do HTML antes de mostrar texto digitado pelo usuário
    // (evita que um nome como <script>...</script> seja executado na página)
    private String esc(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Assistência Técnica - Consulta por ID</title>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
<link rel="stylesheet" href="style.css">
</head>
<body>

<header class="navbar-app">
  <div class="brand">
    <i class="fa-solid fa-screwdriver-wrench"></i>
    <span>Assistência Técnica</span>
  </div>
</header>

<main class="page-wrapper">
  <div class="panel-card">
    <div class="panel-header">
      <i class="fa-solid fa-hashtag"></i>
      <h2>Resultado da Consulta</h2>
    </div>
    <div class="panel-body">
      <%
          String entidade = (String) request.getAttribute("entidade");
          Object objeto = request.getAttribute("objeto");
      %>

      <% if ("Cliente".equals(entidade)) {
          Cliente c = (Cliente) objeto;
      %>
      <table class="tabela-clientes">
        <thead><tr><th>ID</th><th>Nome</th><th>Telefone</th><th>E-mail</th></tr></thead>
        <tbody><tr>
          <td><%= c.getId_cliente() %></td>
          <td><%= esc(c.getNome()) %></td>
          <td><%= esc(c.getTelefone()) %></td>
            <td><%= esc(c.getEmail()) %></td>
        </tr></tbody>
      </table>

      <% } else if ("Aparelho".equals(entidade)) {
          Aparelho a = (Aparelho) objeto;
      %>
      <table class="tabela-clientes">
        <thead><tr><th>ID</th><th>Sistema Operacional</th><th>Armazenamento</th><th>Defeito / Avaliação</th></tr></thead>
        <tbody><tr>
          <td><%= a.getId_aparelho() %></td>
          <td><%= esc(a.getSistemaOperacional()) %></td>
            <td><%= esc(a.getArmazenamento()) %></td>
          <td><%= esc(a.getDescricao_do_problema()) %></td>
        </tr></tbody>
      </table>

      <% } else if ("Orcamento".equals(entidade)) {
          Orcamento o = (Orcamento) objeto;
      %>
      <table class="tabela-clientes">
        <thead><tr><th>ID</th><th>ID do Cliente</th><th>Valor Total (R$)</th></tr></thead>
        <tbody><tr>
          <td><%= o.getId_orcamento() %></td>
            <td><%= o.getId_cliente() %></td>
          <td><%= String.format("%.2f", o.getValor_orcamento()) %></td>
        </tr></tbody>
      </table>

      <% } else if ("Peca".equals(entidade)) {
          Peca p = (Peca) objeto;
      %>
      <table class="tabela-clientes">
        <thead><tr><th>ID</th><th>ID do Orçamento</th><th>Tipo</th><th>Quantidade</th></tr></thead>
        <tbody><tr>
          <td><%= p.getId_peca() %></td>
            <td><%= p.getId_orcamento() %></td>
          <td><%= esc(p.getTipo()) %></td>
          <td><%= p.getQuantidade() %></td>
        </tr></tbody>
      </table>

      <% } else if ("Servico".equals(entidade)) {
          Servico s = (Servico) objeto;
      %>
      <table class="tabela-clientes">
        <thead><tr><th>ID</th><th>ID do Orçamento</th><th>Tipo de Serviço</th></tr></thead>
        <tbody><tr>
          <td><%= s.getId_servico() %></td>
            <td><%= s.getId_orcamento() %></td>
          <td><%= esc(s.getTipo_de_servico()) %></td>
        </tr></tbody>
      </table>

      <% } else { %>
      <p>Nada encontrado para exibir.</p>
      <% } %>

      <div class="form-actions" style="margin-top:20px;">
        <a href="index.html" class="btn btn-primary" style="display:inline-flex;">
          <i class="fa-solid fa-arrow-left"></i> Voltar ao Início
        </a>
      </div>
    </div>
  </div>
</main>

</body>
</html>
