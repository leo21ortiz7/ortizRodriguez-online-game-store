<%-- 
    Document   : register
    Created on : Sep 28, 2026, 4:28:40 PM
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
        <h1>Register</h1>

        <form action="Public" method="post" class="register">
            <input type="hidden" name="action" value="register">
            <div class="input_container">
                <label>Username: </label>
                <input type="text" name="username" value="${username}">
            </div>
            <div class="input_container">
                <label>Email: </label>
                <input type="text" name="email" value="${email}">
            </div>
            <div class="input_container">
                <label>Password: </label>
                <input type="password" name="password" value="${password}">
            </div>
            <div class="input_container">
                <label for="role">Account Type:</label>
                <select id="role" name="role" required>
                    <option value="">-- Select Account Type --</option>
                    <option value="DEVELOPER">Developer</option>
                    <option value="CUSTOMER">Gamer</option>
                </select>
            </div>
            
            <%@include file="WEB-INF/jspf/errorList.jspf" %>

            <input type="submit" value="Register">
        </form>
        <br>
        <div class="auth-links">
        <form action="Public" method="post">
            <input type="hidden" name="action" value="viewLogin">
            <input type="submit" value="Login with Existing User">
        </form>
        </div>
        </main>
    </body>
</html>
