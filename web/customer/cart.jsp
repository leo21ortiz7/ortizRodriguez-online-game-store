<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Your Cart</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar"><%@include file="../WEB-INF/jspf/nav.jspf" %></aside>
        <main class="page-content">
            
            <%@include file="../WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header"><p class="eyebrow">Ready when you are</p><h1>Your Cart</h1></header>
            <c:set var="showCartRemove" value="true" />
            <div class="game-grid">
                <c:forEach items="${cartGames}" var="game">
                    <%@include file="../WEB-INF/jspf/catalogGame.jspf" %>
                </c:forEach>
            </div>
            <section class="checkout-summary">
                <p>Total: <strong>$<c:out value="${totalPrice}"/></strong></p>
                <form action="Customer" method="post">
                    <input type="hidden" name="action" value="checkoutCart">
                    <button type="submit" class="button button-accent">Checkout Cart</button>
                </form>
            </section>
        </main>
    </body>
</html>
