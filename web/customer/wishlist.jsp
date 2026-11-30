<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Your Wishlist</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar">
            <%@include file="../WEB-INF/jspf/nav.jspf" %>
        </aside>

        <main class="page-content">

            <%@include file="../WEB-INF/jspf/errorList.jspf" %>

            <header class="page-header">
                <p class="eyebrow">Games worth keeping an eye on</p>
                <h1>Your Wishlist</h1>
            </header>

            <c:set var="showWishlistRemove" value="true" />
            <c:set var="showAddToCart" value="true" />

            <div class="game-grid">
                <c:forEach items="${wishlistGames}" var="game">
                    <%@include file="../WEB-INF/jspf/catalogGame.jspf" %>
                </c:forEach>
            </div>

            <c:if test="${empty wishlistGames}">
                <p class="empty-message">Your wishlist is currently empty.</p>
            </c:if>

        </main>
        <script src="${pageContext.request.contextPath}/js/asyncActions.js"></script>
    </body>
</html>