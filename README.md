# Loja Web — PostgreSQL, Filters, Listeners e Codespaces

**Disciplina:** Programação para Web I
**Aluno:** Jesse _(substitua pelo nome completo)_

## Descrição

E-commerce em Java Web (Servlets 4.0, JSP, EL/JSTL, JDBC) que continua o projeto das
atividades anteriores. Nesta etapa:

- os dados ficam no **PostgreSQL** e são acessados por **DAOs** (`UsuarioDAO`, `ProdutoDAO`, `PedidoDAO`) criados pela `ConnectionFactory`;
- o usuário autenticado (`usuarioLogado`) e o carrinho (`carrinho`) ficam na **HttpSession**;
- o acesso às páginas é controlado por **Servlet Filters** (`EncodingFilter` → `AutenticacaoFilter` → Servlet);
- **Listeners** registram a data de início da aplicação, testam o banco e contam as sessões ativas;
- o **fechamento do pedido** grava `pedido` e `pedido_item` em uma única **transação JDBC**.

## Estrutura

```
pom.xml
Dockerfile / docker-compose.yml        # PostgreSQL 16 + Tomcat 9
.devcontainer/devcontainer.json        # configuração do GitHub Codespaces
src/main/java/br/edu/ifto/web/
├── config/ConnectionFactory.java      # nova conexão a cada chamada (nunca guardada em sessão/contexto)
├── config/DatabaseInitializer.java    # listener: cria tabelas e dados iniciais
├── dao/UsuarioDAO.java                # login consultando o banco (somente usuários ativos)
├── dao/ProdutoDAO.java                # produtos ativos
├── dao/PedidoDAO.java                 # pedido + itens em transação (commit/rollback)
├── filter/EncodingFilter.java         # UTF-8
├── filter/AutenticacaoFilter.java     # protege os recursos, redireciona para /login
├── listener/AplicacaoListener.java    # ServletContextListener: inicioAplicacao + teste do PostgreSQL
├── listener/SessaoListener.java       # HttpSessionListener: sessoesAtivas (AtomicInteger)
├── model/ ...                         # Usuario, Produto, Carrinho, ItemCarrinho, Pedido, PedidoItem
├── service/CarrinhoService.java       # obtém/cria o carrinho da sessão
└── servlet/ ...                       # Login, Logout, Produto, Carrinho, CarrinhoItem, Checkout, Pedido
src/main/resources/db/schema.sql       # tabelas usuario, produto, pedido, pedido_item + dados de teste
src/main/webapp/WEB-INF/web.xml        # ordem dos filtros e listeners
src/main/webapp/WEB-INF/views/*.jsp    # páginas (sem SQL nas JSPs)
```

## Banco de dados

| Tabela | Colunas |
|---|---|
| `usuario` | id, nome, email, senha (hash SHA-256), ativo |
| `produto` | id, nome, descricao, preco, ativo |
| `pedido` | id, usuario_id → usuario, data_hora, total |
| `pedido_item` | id, pedido_id → pedido, produto_id → produto, quantidade, preco_unitario |

As tabelas e os dados de teste são criados automaticamente quando a aplicação sobe.

## Executar no GitHub Codespaces

1. No repositório: **Code → Codespaces → Create codespace on main**.
2. Aguarde a criação. O `.devcontainer` instala Java 17, Maven e Docker e executa
   `docker compose up -d --build`, que:
   - **compila** a aplicação (`mvn package` dentro da imagem);
   - **inicia o PostgreSQL** (container `loja-web-db`);
   - **inicia o Tomcat 9** com a aplicação na raiz `/` (container `loja-web-app`).

   Acompanhe com `docker compose logs -f app` até aparecer `Conexão com o PostgreSQL OK`.
3. Abra a aba **Ports**, clique com o botão direito na porta **8080** →
   **Port Visibility → Public**. Copie o endereço (`https://<codespace>-8080.app.github.dev`).
4. Teste o endereço em uma **janela anônima** antes de enviar.

Se precisar reiniciar: `docker compose up -d --build`. Para compilar só o código: `mvn package`.

### Outras formas de executar

- **Docker local:** `docker compose up --build` e acesse http://localhost:8080
- **Tomcat 9 próprio:** crie o banco (`CREATE USER loja PASSWORD 'loja'; CREATE DATABASE loja OWNER loja;`),
  rode `mvn package` e implante `target/loja-web.war`. Outro banco/usuário: variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Credenciais de teste

| E-mail | Senha | Situação |
|---|---|---|
| jesse@email.com | 1234567 | ativo |
| maria@email.com | 1234567 | ativo |
| inativo@email.com | 1234567 | inativo (login recusado) |

## Endpoints principais

| Método | URL | Acesso | Descrição |
|---|---|---|---|
| GET | `/` | público | Página inicial ("Olá, Nome", data de início e sessões ativas no rodapé) |
| GET/POST | `/login` | público | Formulário / autenticação no PostgreSQL |
| GET | `/logout` | público | Invalida a sessão |
| GET | `/assets/*` | público | CSS |
| GET | `/produtos` | protegido | Produtos ativos do banco |
| GET | `/carrinho` | protegido | Carrinho da sessão |
| DELETE | `/carrinho` | protegido | Limpa o carrinho |
| POST | `/carrinho/itens` (`id`) | protegido | Adiciona produto |
| DELETE | `/carrinho/itens?id=N` | protegido | Remove produto |
| GET | `/checkout` | protegido | Conferência do pedido |
| POST | `/pedidos` | protegido | Confirma o pedido (transação) |
| GET | `/pedidos` | protegido | Confirmação e histórico de pedidos |

Recursos protegidos acessados sem login redirecionam para `/login`.

## Como testar o fechamento do pedido

1. Entre com `jesse@email.com` / `1234567`.
2. Em **Produtos**, adicione alguns itens (clicar duas vezes no mesmo produto aumenta a quantidade).
3. No **Carrinho**, clique em **Finalizar compra** (`GET /checkout`).
4. Confira nome, e-mail, itens, quantidades, subtotais e total; clique em **Confirmar pedido** (`POST /pedidos`).
5. A página de confirmação mostra o número do pedido; o carrinho fica vazio.
6. Verifique os registros no banco:

```bash
docker compose exec db psql -U loja -d loja -c "SELECT * FROM pedido ORDER BY id DESC;"
docker compose exec db psql -U loja -d loja -c "SELECT * FROM pedido_item ORDER BY id DESC;"
```

**Teste de falha (rollback):** com itens no carrinho, remova do banco um produto que não esteja em
nenhum pedido (ex.: `docker compose exec db psql -U loja -d loja -c "DELETE FROM produto WHERE id = 3;"`
depois de adicionar o Teclado) e confirme o pedido. A gravação de `pedido_item` falha, o `PedidoDAO`
executa `rollback()`, nenhum pedido é gravado e o carrinho é preservado. O produto volta ao reiniciar a aplicação.

## Testes realizados

| Teste | Resultado esperado |
|---|---|
| Login com usuário do PostgreSQL | redireciona para `/` com "Olá, Jesse" |
| Login inválido (senha errada ou usuário inativo) | mensagem "E-mail ou senha inválida." |
| Listagem de produtos | 5 produtos ativos vindos do banco (o inativo não aparece) |
| `/produtos`, `/carrinho`, `/carrinho/itens`, `/checkout`, `/pedidos` sem login | 302 → `/login` |
| Adicionar produtos ao carrinho | itens e contador no menu atualizados |
| `/checkout` | dados do usuário, itens, subtotais e total corretos |
| Confirmar pedido | registros novos em `pedido` e `pedido_item` |
| Após sucesso | carrinho vazio |
| Logout | sessão invalidada; páginas protegidas voltam a redirecionar |
| Contador de sessões | aumenta ao criar e diminui ao invalidar sessões (testado com 50 sessões simultâneas) |
| `/assets/css/style.css` sem login | 200 (não bloqueado pelo filtro) |
