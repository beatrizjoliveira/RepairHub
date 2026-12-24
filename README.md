# RepairHub — Assistência Técnica de Celulares

Sistema de gerenciamento de serviços de uma oficina de manutenção de celular (projeto **G26**, disciplina
*Padrões de Projeto*, 5º semestre, UMC — Engenharia de Software). A API registra clientes e orçamentos, calcula o valor
dos serviços com adicionais e descontos e controla a aprovação do orçamento. O projeto tem duas versões: o **M1**,
versão web, e o **M2**, que refez o sistema como API REST em Spring Boot, mantendo os padrões do M1. Este README
descreve o **M2**, a versão atual.

**Autora:** Beatriz Oliveira

## Tecnologias

Java 21 · Spring Boot 3.3.5 (Web, Data JPA, Security) · MySQL · JUnit 5 · Mockito · Maven

## Versões

O projeto tem duas versões, uma para cada avaliação da disciplina *Padrões de Projeto* (5º semestre, UMC).
Este README descreve o **M2**, a versão atual.

### M1 — versão web

**Especificação do professor (25/09/2026):** entidades fictícias com 10 ou mais atributos; padrões DAO, MVC,
Command, Factory Method e Builder; funcionalidades inserir, deletar, atualizar, consultar por id e consultar todos,
mais uma que automatize algum processo de negócio; relacionamentos 1:1 e 1:n entre as entidades; apresentação em
29 ou 30/09/2026.

**Implementado:** aplicação web Java (JSP + Servlet, NetBeans Ant, Tomcat, JDBC/MySQL) com 5 entidades de
10 atributos cada (`Cliente`, `Aparelho`, `Orcamento`, `Peca`, `Servico`), com Builder interno em cada uma;
padrão Command Factory (`ICommand` + 25 ações em `br.com.commandfactory.controller`, instanciadas por reflexão
nos servlets `Manter*`); DAOs JDBC (`AparelhoDAO`, `ClienteDAO`, `OrcamentoDAO`, `PecaDAO`, `ServicoDAO`) com
`PreparedStatement`; relacionamentos 1:1 (orçamento–aparelho, com `UNIQUE` no banco) e 1:n
(cliente–orçamentos–serviços/peças); processo automatizado: o valor do orçamento é calculado pelo sistema
(serviços + peças × quantidade − desconto) e recalculado a cada alteração; banco `assistencia`
(`assistencia.sql`).

### M2 — API REST (versão atual)

**Especificação do professor (04/11/2026):** entidades fictícias com 10 ou mais atributos; padrões estudados em
aula, com Decorator obrigatório (sem framework); SOLID; Calistenia de Objetos; testes unitários automatizados;
hospedagem no GitHub com README adequado; padrões REST API; relacionamentos 1:1 e 1:n; bônus: NoSQL, Spring
Security e deploy profissional; apresentação em 25/11 ou 01/12/2026.

**Implementado:** API REST em Java 21 com Spring Boot 3.3.5 (Web, Data JPA, Security), MySQL (ou H2 no modo
demonstração); Decorator nos adicionais, Strategy nos descontos, Command, Factory Method, Builder, DAO e MVC —
detalhados na seção de padrões abaixo.

### O que o M2 manteve do M1

| Padrão do M1 | Onde está no M2 |
|---|---|
| DAO | `OrcamentoDAO`, `ClienteDAO` e as implementações `*DAOJpa` |
| MVC | controllers (`api`), domínio (Model) e respostas JSON (View) |
| Command | pacote `comando` |
| Factory Method | `FabricaDeComandos` (reflexão) |
| CRUD + processo de negócio | `POST`, `GET` (um e todos), `PUT`, `DELETE` e a aprovação por `PATCH` |

Limites assumidos: as entidades têm getters e mais de duas variáveis de instância, porque o requisito pede
10 ou mais atributos.

## Funcionalidades

- Cadastro e consulta de **clientes**.
- Criação de **orçamentos** com o aparelho (IMEI, defeito, estado etc.) e vários serviços. Cada serviço aceita
  adicionais (película protetora, garantia estendida, urgência) e o orçamento aceita uma regra de desconto.
- **Aprovação ou recusa** do orçamento (só vale se estiver pendente e dentro da validade).
- **Autenticação e papéis** (ADMIN e ATENDENTE).
- **Interface web simples** servida pela própria API (login, clientes, novo orçamento, orçamentos).

### Planejado / fora do escopo

- Persistência NoSQL e deploy — bônus não feitos.

## Relacionamentos

| Relação | Tipo | Como está implementado |
|---|---|---|
| Cliente — Orçamento | 1:N | `Orcamento` guarda um `Cliente` |
| Orçamento — Aparelho | 1:1 | `Orcamento` guarda um `Aparelho` (composição) |
| Orçamento — Itens | 1:N | `Orcamento` guarda uma lista de `ItemOrcamento` (composição) |

`Aparelho` tem 10 atributos e `Orcamento` tem 11.

## Padrões de projeto e princípios

| Padrão / princípio | Onde |
|---|---|
| **Decorator** (sem framework) | `ItemOrcamento`, `ServicoBase`, `AdicionalDecorator`, `PeliculaProtetora`, `GarantiaEstendida`, `Urgencia` |
| **Strategy** | `RegraDeDesconto` com `SemDesconto`, `DescontoAVista`, `DescontoPorData`, `DescontoFixo` |
| **Factory** | `FabricaDeItens`, `TipoDeAdicional`, `TipoDeDesconto` |
| **Builder** (interface fluente, classe interna) | `Aparelho.builder()`, `Orcamento.builder()` |
| **Template Method** | `AdicionalDecorator` (cada adicional informa só nome e valor) |
| **DAO** (Data Access Object) + **DIP** | `OrcamentoDAO` e `ClienteDAO` (interfaces no domínio), implementadas por `OrcamentoDAOJpa` e `ClienteDAOJpa` |
| **MVC** | Model = `dominio`; View = JSON (DTOs `*Response`) e a interface web; Controller = `OrcamentoController` e `ClienteController` |
| **Command** | `Comando`, `ComandoBase` e 11 comandos `<Operacao>Comando` (um por operação do CRUD e a aprovação) |
| **Factory Method** (reflexão, como na Aula 07) | `FabricaDeComandos` cria `<Operacao>Comando` com `Class.forName`, só para operações da lista de permitidos |
| **SOLID** | SRP (camadas e classes pequenas), OCP (novos adicionais e descontos sem alterar o orçamento), LSP (qualquer `ItemOrcamento` substitui outro), DIP (serviços dependem de interfaces) |
| **Calistenia de Objetos** (parcial) | sem `else`, objetos de valor (`Dinheiro`, `Imei`), coleção exposta somente leitura |

## Diagramas

Os diagramas de classes e de sequência (arquivos draw.io e imagens) ficam em `docs/diagramas/` no projeto local e
são mantidos pela autora — não estão neste repositório.

## Como executar

Pré-requisitos: **Java 21** e **Maven**. Para uso normal, um **MySQL** acessível (o banco `assistencia` é criado
sozinho).

### Variáveis de ambiente

| Variável | Para quê | Padrão |
|---|---|---|
| `DB_URL` | URL JDBC | `jdbc:mysql://localhost:3306/assistencia?createDatabaseIfNotExist=true` |
| `DB_USER` | usuário do banco | `root` |
| `DB_PASSWORD` | senha do banco | vazia |
| `ADMIN_LOGIN` | login do primeiro administrador | `admin` |
| `ADMIN_PASSWORD` | senha do primeiro administrador (**obrigatória**, 8+ caracteres com letras e números) | — |

Se `ADMIN_PASSWORD` não for definida, nenhum administrador é criado e não será possível autenticar.

```bash
# Linux/macOS
export DB_PASSWORD=<redacted>
export ADMIN_PASSWORD=<redacted>
mvn spring-boot:run
```

```powershell
# Windows (PowerShell)
$env:DB_PASSWORD=<redacted>
$env:ADMIN_PASSWORD=<redacted>
mvn spring-boot:run
```

### Modo demonstração (sem MySQL)

Usa um banco H2 em memória; os dados somem ao encerrar. Só nesse perfil, se `ADMIN_PASSWORD` não for definida,
existe um administrador de apresentação (login `admin`, senha `Demo@2026`).

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

A API sobe em `http://localhost:8081`. A interface web abre no navegador nesse mesmo endereço.

## Endpoints

| Método e rota | O quê | Quem pode | Resposta |
|---|---|---|---|
| `POST /api/clientes` | cadastra cliente | ADMIN, ATENDENTE | 201 |
| `GET /api/clientes` | lista clientes | ADMIN, ATENDENTE | 200 |
| `GET /api/clientes/{id}` | busca cliente | ADMIN, ATENDENTE | 200 |
| `PUT /api/clientes/{id}` | atualiza cliente | ADMIN, ATENDENTE | 200 |
| `DELETE /api/clientes/{id}` | remove cliente | **ADMIN** | 204 |
| `POST /api/orcamentos` | cria orçamento | ADMIN, ATENDENTE | 201 |
| `GET /api/orcamentos` | lista orçamentos | ADMIN, ATENDENTE | 200 |
| `GET /api/orcamentos/{id}` | busca orçamento | ADMIN, ATENDENTE | 200 |
| `PUT /api/orcamentos/{id}` | atualiza prazo, garantia, técnico e observações (só orçamento pendente) | ADMIN, ATENDENTE | 200 |
| `PATCH /api/orcamentos/{id}/status` | aprova ou recusa | ADMIN, ATENDENTE | 200 |
| `DELETE /api/orcamentos/{id}` | remove orçamento | **ADMIN** | 204 |
| `POST /api/usuarios` | cria usuário | **ADMIN** | 201 |

Erros: `401` sem credenciais · `403` papel sem permissão · `400` dado inválido · `404` não encontrado ·
`409` estado inválido (ex.: orçamento vencido ou já decidido). O corpo do erro é `{"mensagem": "..."}`.

### Exemplo de uso

```bash
# 1) criar um atendente (como ADMIN)
curl -u admin:Admin12345 -H "Content-Type: application/json" -X POST localhost:8081/api/usuarios \
  -d '{"login":"maria","senha":"Senha1234","papel":"ATENDENTE"}'

# 2) cadastrar um cliente
curl -u maria:Senha1234 -H "Content-Type: application/json" -X POST localhost:8081/api/clientes \
  -d '{"nome":"Maria Silva","telefone":"11999990000","email":"maria@email.com"}'

# 3) criar um orçamento para o cliente 1
curl -u maria:Senha1234 -H "Content-Type: application/json" -X POST localhost:8081/api/orcamentos -d '{
  "clienteId": 1,
  "aparelho": {"imei":"356938035643809","defeitoRelatado":"Tela trincada","sistemaOperacional":"Android 14","armazenamento":"128 GB"},
  "itens": [
    {"descricao":"Troca de tela","preco":250.00,"adicionais":["PELICULA_PROTETORA","GARANTIA_ESTENDIDA"]},
    {"descricao":"Troca de bateria","preco":120.00}
  ],
  "desconto": "A_VISTA"
}'

# 4) atualizar as condições do orçamento 1 (enquanto estiver pendente)
curl -u maria:Senha1234 -H "Content-Type: application/json" -X PUT localhost:8081/api/orcamentos/1 \
  -d '{"prazoEntregaDias":5,"garantiaDias":120,"tecnico":"Carlos","observacoes":"Cliente avisado"}'

# 5) aprovar o orçamento 1
curl -u maria:Senha1234 -H "Content-Type: application/json" -X PATCH localhost:8081/api/orcamentos/1/status \
  -d '{"status":"APROVADO"}'
```

No exemplo do passo 3: serviço 250,00 + película 25,00 + garantia 45,00 = 320,00; mais a bateria de 120,00 dá
subtotal de 440,00; o desconto à vista (acima de R$ 300) é de 10% (44,00), e o total é **396,00**.

Adicionais disponíveis: `PELICULA_PROTETORA` (+R$ 25,00), `GARANTIA_ESTENDIDA` (+R$ 45,00) e `URGENCIA` (+30% sobre o
subtotal acumulado, por isso a ordem dos adicionais altera o resultado). Descontos: `SEM_DESCONTO`, `A_VISTA`
(acima de R$ 300: 10%; acima de R$ 500: 15%) e `POR_DATA` (promoção com percentual e data limite, informados nos
campos `descontoPercentual`, de 0 a 100, e `descontoValidoAte`, no formato `AAAA-MM-DD` e não no passado; os dois
campos só valem para `POR_DATA`). O desconto é calculado na criação do orçamento e fica gravado como valor fixo.

## Testes

```bash
mvn test
```

- Testes unitários do domínio (Decorator, Strategy, Builder, objetos de valor), no padrão **Arrange / Act / Assert**.
- Command e Factory Method testados de ponta a ponta (cada comando executado pela fábrica, com DAOs em memória).
- Serviços testados com DAOs em memória (sem banco) e com **Mockito**.
- `@WebMvcTest` (controllers e regras de acesso) e `@DataJpaTest` com H2 (persistência e relacionamentos).

## Segurança

- Senhas guardadas apenas como **hash BCrypt**; política mínima de senha (8 a 72 caracteres, letras e números).
- Sem credenciais no código: banco e administrador vêm de variáveis de ambiente; não existe senha padrão de
  administrador (a única exceção é o perfil `demo`, com banco em memória descartável).
- Sessão **stateless**; rotas fora de `/api/**` são negadas; `DELETE` e gestão de usuários só para ADMIN.
- Cabeçalho `Content-Security-Policy` restritivo, erros sem stack trace nem mensagens internas, log de SQL
  desligado e JSON com campo desconhecido rejeitado.
- Acesso ao banco por JPA com parâmetros (sem concatenação de SQL).
- A fábrica de comandos usa reflexão, mas só aceita nomes de uma lista fixa de operações: um nome vindo de fora
  nunca carrega uma classe arbitrária.
- A resposta de usuários nunca devolve senha nem hash, e a senha não aparece em logs.

Limitações conhecidas: HTTP Basic exige HTTPS em produção; não há limite de tentativas de login; o IMEI é validado
só pelo tamanho (15 dígitos), sem o dígito verificador.

## Decisões de projeto

- O banco guarda o item **já calculado** (descrição e custo finais) e o valor do desconto: reabrir um orçamento antigo
  não muda o preço mesmo que os adicionais mudem depois.
- A persistência fica na infraestrutura; o domínio não conhece JPA nem Spring.
- Os pacotes `api` e `comando` se referenciam (os comandos usam os DTOs e os controllers usam a fábrica); é uma
  dependência circular entre pacotes, aceita para manter os controllers finos.

## Estrutura

```
src/main/java/umc/devapp/assistencia/
├── api/                    controllers, DTOs e tratamento de erros
├── comando/                Command (comandos) e FabricaDeComandos (Factory Method por reflexão)
├── aplicacao/              serviços e exceções de aplicação
├── dominio/                entidades, Decorator, Strategy, Builder, DAOs (interfaces)
├── infraestrutura/         JPA: entidades, mapeadores e implementações dos DAOs
├── seguranca/              Spring Security, usuários e papéis
└── configuracao/           injeção de dependências
src/main/resources/static/  interface web (login, clientes, novo orçamento, orçamentos)
m1/                         versão web (M1): projeto NetBeans JSP + Servlet e assistencia.sql
```

## Autora

Beatriz Oliveira
