<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Your Library</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar"><%@include file="../WEB-INF/jspf/nav.jspf" %></aside>
        <main class="page-content">
            
            <%@include file="../WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header"><p class="eyebrow">Your collection</p><h1>Library</h1></header>
            <div class="game-grid">
                <c:forEach items="${libraryGames}" var="game">
                    <%@include file="../WEB-INF/jspf/catalogGame.jspf" %>
                </c:forEach>
            </div>
        </main>
    </body>
</html>
