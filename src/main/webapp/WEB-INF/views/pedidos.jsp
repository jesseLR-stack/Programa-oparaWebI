<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Meus pedidos - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<c:set var="paginaAtiva" value="pedidos"/>
<%@ include file="/WEB-INF/views/cabecalho.jspf" %>

<main class="container secao">

    <c:if test="${not empty pedidoConfirmado}">
        <section class="card confirmacao">
            <span class="badge">Pedido confirmado</span>
            <h2>Obrigado pela compra, <c:out value="${sessionScope.usuarioLogado.nome}"/>!</h2>
            <p>
                Seu pedido <strong>nº <c:out value="${pedidoConfirmado.id}"/></strong> foi registrado em
                <c:out value="${pedidoConfirmado.dataHoraFormatada}"/> no valor de
                <strong><fmt:formatNumber value="${pedidoConfirmado.total}" type="currency" currencyCode="BRL"/></strong>.
                O carrinho foi esvaziado.
            </p>
            <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
        </section>
    </c:if>

    <div class="titulo-pagina">
        <div>
            <h2>Meus pedidos</h2>
            <p>Pedidos gravados no banco de dados para a sua conta.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty pedidos}">
            <section class="card">
                <h3>Você ainda não fez pedidos</h3>
                <p>Adicione produtos ao carrinho e finalize a compra.</p>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
            </section>
        </c:when>
        <c:otherwise>
            <c:forEach var="pedido" items="${pedidos}">
                <section class="card pedido ${pedido.id == pedidoConfirmado.id ? 'pedido-destaque' : ''}">
                    <div class="pedido-cabecalho">
                        <h3>Pedido nº <c:out value="${pedido.id}"/></h3>
                        <span><c:out value="${pedido.dataHoraFormatada}"/></span>
                    </div>
                    <table>
                        <thead>
                            <tr>
                                <th>Produto</th>
                                <th>Quantidade</th>
                                <th>Preço</th>
                                <th>Subtotal</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${pedido.itens}">
                                <tr>
                                    <td><c:out value="${item.produtoNome}"/></td>
                                    <td><c:out value="${item.quantidade}"/></td>
                                    <td><fmt:formatNumber value="${item.precoUnitario}" type="currency" currencyCode="BRL"/></td>
                                    <td><fmt:formatNumber value="${item.subtotal}" type="currency" currencyCode="BRL"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                    <p><strong>Total do pedido:</strong>
                        <fmt:formatNumber value="${pedido.total}" type="currency" currencyCode="BRL"/></p>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/rodape.jspf" %>
</body>
</html>
