<%-- 
    Document   : updateGallery
    Created on : Nov 23, 2026, 3:06:32 PM
    Author     : leo21
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store.css">
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        <aside class="sidebar"><%@include file="../WEB-INF/jspf/nav.jspf" %></aside>
        <main class="page-content narrow-page">
        <header class="page-header"><p class="eyebrow">Developer tools</p><h1>Manage Gallery</h1></header>
        <section class="gallery-admin-grid">
        <c:choose>
            <c:when test="${galleryImages.isEmpty()}">
                <p>No gallery images</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${galleryImages}" var="image" varStatus="status">
                    <div class="gallery-admin-item">
                    <img class="gallery-admin-image"
                        src="ImageProcess?imageParam=gallery&amp;imageID=${image.key}"
                        alt="Gallery image ${status.count}">
                    <form action="Developer" method="post">
                        <input type="hidden" name="action" value="deleteGalleryImage">
                        <input type="hidden" name="imageID" value="${image.key}">
                        <input type="hidden" name="gameID" value="${gameID}">
                        <button type="submit" class="button button-danger">Delete</button>
                    </form>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </section>
        <form action="Developer" method="post" enctype="multipart/form-data" class="form-panel">
            <input type="hidden" name="action" value="addGalleryImages">
            <input type="hidden" name="gameID" value="${gameID}">
            <label for="galleryImages">Add Gallery Images:</label>
            <input type="file"
                   id="galleryImages"
                   name="galleryImages"
                   accept="image/jpeg,image/png"
                   multiple>
            <button type="submit" class="button button-accent">Add Images</button>
        </form>
        <br>
        
        <form action="Developer" method="post">
            <input type="hidden" name="action" value="viewOwnProfile">
            <button type="submit">Done</button>
        </form>
        </main>
    </body>
</html>
