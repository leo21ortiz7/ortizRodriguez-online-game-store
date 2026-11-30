<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Checkout</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar"><%@include file="../WEB-INF/jspf/nav.jspf" %></aside>
        <main class="page-content">
            
            <%@include file="../WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header"><p class="eyebrow">Almost yours</p><h1>Checkout</h1></header>
            <div class="game-grid">
                <c:forEach items="${checkoutGames}" var="game">
                    <%@include file="../WEB-INF/jspf/catalogGame.jspf" %>
                </c:forEach>
            </div>
            <section class="checkout-summary"><p>Total: <strong>$<c:out value="${totalPrice}"/></strong></p></section>

            <form action="Customer" method="post" class="form-panel payment-form">
                <h2>Payment Information</h2>
                <input type="hidden" name="action" value="completePurchase">
                <section>
                    <label for="cc-number">Card number</label>
                    <input id="cc-number" name="cc-number" autocomplete="cc-number" inputmode="numeric" maxlength="50" pattern="[\d ]{10,30}" required>
                </section>
                <section>
                    <label for="cc-name">Name on card</label>
                    <input id="cc-name" name="cc-name" autocomplete="cc-name" maxlength="50" pattern="[\p{L} \-\.]+" required>
                </section>
                <section class="payment-row" id="cc-exp-csc">
                    <div>
                        <label for="cc-exp">Expiry date</label>
                        <input id="cc-exp" name="cc-exp" autocomplete="cc-exp" placeholder="MM/YY" maxlength="5" required>
                    </div>
                    <div>
                        <label for="cc-csc">Security code</label>
                        <input id="cc-csc" name="cc-csc" inputmode="numeric" maxlength="3" required>
                        <small>Back of card, last 3 digits</small>
                    </div>
                </section>
                <section>
                    <label for="zipCode">ZIP Code</label>
                    <input type="text" id="zipCode" name="zipCode" autocomplete="postal-code" required>
                </section>
                <section>
                    <label for="name">Name on Card</label>
                    <input id="name" name="name" autocomplete="name" maxlength="100" pattern="[\p{L} \-\.]+" required>
                </section>
                <button id="complete-payment" type="submit" class="button button-accent">Complete Payment</button>
                <p class="form-note">Data entered in this form is not stored or shared.</p>
            </form>
        </main>
    </body>
</html>
