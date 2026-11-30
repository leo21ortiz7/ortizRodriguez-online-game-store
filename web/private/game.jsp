<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title><c:out value="${game.getGameTitle()}"/></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
    </head>
    <body>
        <aside class="sidebar"><%@include file="../WEB-INF/jspf/nav.jspf" %></aside>
        <main class="page-content game-detail-page">
            
            <%@include file="../WEB-INF/jspf/errorList.jspf" %>
            
            <header class="page-header">
                <p class="eyebrow">Game details</p>
                <h1><c:out value="${game.getGameTitle()}"/></h1>
            </header>

            <div class="game-detail-cover">
                <img src="ImageProcess?imageParam=cover&amp;gameID=${game.getGameID()}"
                     alt="Cover art for ${game.getGameTitle()}">
            </div>

            <!-- Gallery intentionally appears before the developer information. -->
            <section class="gallery-section">
                <h2>Gallery</h2>
                <div class="gallery-scroll">
                    <c:choose>
                        <c:when test="${game.getGalleryImages().isEmpty()}">
                            <p>No gallery images</p>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${game.getGalleryImages()}" var="image" varStatus="status">
                                <img src="ImageProcess?imageParam=gallery&amp;imageID=${image.key}"
                                     alt="Gallery image ${status.count}">
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>

            <section class="game-detail-info">
                <p><strong>Developer:</strong>
                    <a href="Private?action=viewDev&amp;devID=<c:out value='${game.getUser().getUserID()}'/>"><c:out value="${game.getUser().getUsername()}"/></a>
                </p>
                <p><strong>Price:</strong> $<c:out value="${game.getGamePrice()}"/></p>
                <p><strong>Released:</strong>
                    <c:choose><c:when test="${game.isReleased()}">Yes</c:when><c:otherwise>No</c:otherwise></c:choose>
                </p>
                <p><strong>Release Date:</strong>
                    <c:choose>
                        <c:when test="${game.getReleaseDate() == null}">TBD</c:when>
                        <c:otherwise><c:out value="${game.getReleaseDate()}"/></c:otherwise>
                    </c:choose>
                </p>
            </section>

            <section class="game-description">
                <h2>Description</h2>
                <p><c:out value="${game.getGameDescription()}"/></p>
            </section>

            <section class="profile-stats game-detail-stats">
                <div><strong><c:out value="${game.getWishlistCount()}"/></strong><span>Wishlists</span></div>
                <div><strong><c:out value="${game.getOrderCount()}"/></strong><span>${game.isReleased() ? 'Orders' : 'Preorders'}</span></div>
            </section>

            <c:if test="${userRoles.containsKey('CUSTOMER')}">
                <section class="game-purchase-actions">
                    <c:choose>
                        <c:when test="${ownsGame}">
                            <p class="notice">You already own this game.</p>
                        </c:when>
                        <c:otherwise>
                            <form action="Customer" method="post" class="async-form">
                                <input type="hidden" name="action" value="${isCarted ? 'removeFromCartAsync' : 'addToCartAsync'}">
                                <input type="hidden" name="gameID" value="${game.gameID}">
                                <button type="submit" class="button button-accent">${isCarted ? 'Remove From Cart' : 'Add to Cart'}</button>
                                <p class="action-message"></p>
                            </form>
                            <form action="Customer" method="post" class="async-form">
                                <input type="hidden" name="action" value="${isWishlisted ? 'removeFromWishlistAsync' : 'addToWishlistAsync'}">
                                <input type="hidden" name="gameID" value="${game.gameID}">
                                <button type="submit" class="button button-wishlist">${isWishlisted ? 'Remove From Wishlist' : 'Add To Wishlist'}</button>
                                <p class="action-message"></p>
                            </form>
                            <form action="Customer" method="post">
                                <input type="hidden" name="action" value="checkoutGame">
                                <input type="hidden" name="gameID" value="${game.gameID}">
                                <c:choose>
                                    <c:when test="${game.isReleased()}"><button type="submit">Buy Now</button></c:when>
                                    <c:otherwise><button type="submit">Preorder Now</button></c:otherwise>
                                </c:choose>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>

            <c:if test="${userRoles.containsKey('DEVELOPER') && isGameCreator}">
                <section class="developer-options">
                    <h2>Developer Options</h2>
                    <form action="Developer" method="post" onsubmit="return confirm('Are you sure you want to delete this game?');">
                        <input type="hidden" name="action" value="deleteGame">
                        <input type="hidden" name="gameID" value="${game.gameID}">
                        <button type="submit" class="button button-danger">Delete Game</button>
                    </form>
                </section>
            </c:if>
        </main>
        <script src="${pageContext.request.contextPath}/js/asyncActions.js"></script>
    </body>
</html>
