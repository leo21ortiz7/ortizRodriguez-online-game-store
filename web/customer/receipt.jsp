<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Receipt</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar"><%@include file="../WEB-INF/jspf/nav.jspf" %></aside>
        <main class="page-content narrow-page">
            
            <%@include file="../WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header"><p class="eyebrow">Thank you for your purchase</p><h1>Receipt</h1></header>
            <section class="form-panel receipt-panel">
                <p><strong>Order ID:</strong> <c:out value="${orderID}"/></p>
                <p><strong>Items:</strong> <c:out value="${itemCount}"/></p>
                <p><strong>Item Total:</strong> $<c:out value="${totalPrice}"/></p>
                <form action="Customer" method="post">
                    <input type="hidden" name="action" value="viewLibrary">
                    <button type="submit" class="button button-accent">View Library</button>
                </form>
            </section>
        </main>
    </body>
</html>
