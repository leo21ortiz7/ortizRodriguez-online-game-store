<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Developer Profile</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar">
            <%@include file="../WEB-INF/jspf/nav.jspf" %>
            <%@include file="../WEB-INF/jspf/searchBar.jspf" %>
            <form action="${controller}" method="post" class="sidebar-filter-form">
                <input type="hidden" name="action" value="multiTagFilter">
                <%@include file="../WEB-INF/jspf/tagsList.jspf" %>
                <%@include file="../WEB-INF/jspf/tagOptions.jspf" %>
                <button type="submit">Filter Games</button>
            </form>
        </aside>

        <main class="page-content">
            
            <%@include file="../WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header">
                <p class="eyebrow">Developer profile</p>
                <h1><c:out value="${developer.getUsername()}"/></h1>
                <c:if test="${userRoles.containsKey('DEVELOPER') && myUser.getUserID() == developer.getUserID()}">
                    <a class="button button-accent" href="<c:url value='Developer?action=viewNewGame'/>">Post a New Game</a>
                </c:if>
            </header>

            <section class="profile-stats">
                <div><strong><c:out value="${devWishlists}"/></strong><span>Wishlists</span></div>
                <div><strong><c:out value="${devOrders}"/></strong><span>Orders</span></div>
                <div><strong><c:out value="${devPreorders}"/></strong><span>Preorders</span></div>
            </section>

            <c:set var="showDeveloperControls" value="true" />
            <div class="game-grid">
                <c:forEach items="${gameList}" var="game">
                    <%@include file="../WEB-INF/jspf/catalogGame.jspf" %>
                </c:forEach>
            </div>
        </main>
    </body>
</html>
