<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%!
    // a mensagem pode conter texto vindo do banco/usuário: escapa antes de exibir (anti-XSS)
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
        <title>Assistência Técnica - Resultado</title>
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
                    <i class="fa-solid fa-circle-info"></i>
                    <h2>Resultado da Operação</h2>
                </div>
                <div class="panel-body">
                    <p style="font-size: 1.1rem; margin-bottom: 1.5rem;">
                        <%= request.getAttribute("msg") != null ? esc(request.getAttribute("msg")) : "Operação realizada com sucesso!" %>
                    </p>
                    <a href="index.html" class="btn btn-primary" style="display:inline-flex;">
                        <i class="fa-solid fa-arrow-left"></i> Voltar ao Início
                    </a>
                </div>
            </div>
        </main>
    </body>
</html>
