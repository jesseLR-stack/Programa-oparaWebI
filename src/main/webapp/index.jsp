<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<c:set var="paginaAtiva" value="inicio"/>
<%@ include file="/WEB-INF/views/cabecalho.jspf" %>

<main>
    <section class="hero">
        <div class="container">
            <span class="badge">Projeto Java Web</span>
            <c:if test="${not empty sessionScope.usuarioLogado}">
                <p class="saudacao">Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/></p>
            </c:if>
            <h2>Sua loja de equipamentos de informática</h2>
            <p>Projeto didático para praticar HTTP, Servlets, Filters, Listeners, HttpSession, JSP, EL/JSTL, JDBC e banco de dados PostgreSQL.</p>
            <div class="hero-acoes">
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Meu carrinho</a>
            </div>
        </div>
    </section>

    <section class="container secao">
        <h2>Conheça a aplicação</h2>
        <div class="cards">
            <article class="card">
                <h3>Produtos</h3>
                <p>Consulte os equipamentos disponíveis na loja (requer login).</p>
                <a href="${pageContext.request.contextPath}/produtos">Ver produtos →</a>
            </article>
            <article class="card">
                <h3>Carrinho</h3>
                <p>Adicione produtos ao carrinho, mantido na sua sessão, e finalize a compra.</p>
                <a href="${pageContext.request.contextPath}/carrinho">Ver carrinho →</a>
            </article>
            <article class="card">
                <h3>Autenticação</h3>
                <p>
                    <c:choose>
                        <c:when test="${not empty sessionScope.usuarioLogado}">
                            Conectado como <strong><c:out value="${sessionScope.usuarioLogado.nome}"/></strong>.
                        </c:when>
                        <c:otherwise>
                            Acesse sua conta para ver produtos, montar o carrinho e fazer pedidos.
                        </c:otherwise>
                    </c:choose>
                </p>
                <c:choose>
                    <c:when test="${not empty sessionScope.usuarioLogado}">
                        <a href="${pageContext.request.contextPath}/pedidos">Meus pedidos →</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login">Fazer login →</a>
                    </c:otherwise>
                </c:choose>
            </article>
        </div>
    </section>
</main>

<%@ include file="/WEB-INF/views/rodape.jspf" %>
</body>
</html>
