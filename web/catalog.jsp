<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Game Store | Catalog</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar">
            <%@include file="WEB-INF/jspf/nav.jspf" %>
            <%@include file="WEB-INF/jspf/searchBar.jspf" %>
            <form action="${controller}" method="post" class="sidebar-filter-form">
                <input type="hidden" name="action" value="multiTagFilter">
                <%@include file="WEB-INF/jspf/tagsList.jspf" %>
                <%@include file="WEB-INF/jspf/tagOptions.jspf" %>
                <button type="submit">Filter Catalog</button>
            </form>
        </aside>
                
        <main class="page-content">
            
            <%@include file="WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header">
                <p class="eyebrow">Discover your next favorite</p>
                <h1>Game Store</h1>
            </header>

            <div class="game-grid">
                <c:forEach items="${gameList}" var="game">
                    <%@include file="WEB-INF/jspf/catalogGame.jspf" %>
                </c:forEach>
            </div>
        </main>
    </body>
</html>
