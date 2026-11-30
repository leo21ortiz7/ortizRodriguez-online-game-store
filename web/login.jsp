<%-- 
    Document   : login
    Created on : Sep 28, 2026, 4:28:27 PM
    Author     : leo21
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body class="auth-page">
        <main class="auth-panel">
        <h1>Login</h1>

        <form action="Public" method="post" class="login">
            <input type="hidden" name="action" value="login">
            <div class="input_container">
                <label>Username: </label>
                <input type="text" name="username">
            </div>
            <div class="input_container">
                <label>Password: </label>
                <input type="text" name="password">
            </div>
            <div class="errors">
                ${message}
            </div>
            <c:if test="${!errors.isEmpty()}">
                <div class="errors">
                    <ul>
                        <c:forEach items="${errors}" var="error">
                            <li>${error}</li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>
            <input type="submit" value="login">
        </form>
        <br>
        <div class="auth-links">
        <form action="Public" method="post">
            <input type="hidden" name="action" value="viewRegister">
            <input type="submit" value="Register New User">
        </form>
        </div>
        </main>
    </body>
</html>
