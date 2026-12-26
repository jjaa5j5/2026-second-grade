<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="dto.Place,controller.ManagePlaceServlet" %>
<%
    Place place = (Place) request.getAttribute("place");
    String error = (String) request.getAttribute("error");
    String imageFileName = place.getImageFileName();
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>관광지 소개 수정 - Triplog</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand fw-bold"
           href="${pageContext.request.contextPath}/welcome.jsp">Triplog</a>
    </div>
</nav>

<main class="container py-5" style="max-width: 760px;">
    <h1 class="h2 fw-bold mb-4">관광지 소개 수정</h1>

    <% if (error != null) { %>
        <div class="alert alert-danger" role="alert">
            <%= ManagePlaceServlet.html(error) %>
        </div>
    <% } %>

    <form class="card card-body p-4" method="post"
          action="${pageContext.request.contextPath}/managePlace"
          enctype="multipart/form-data">

        <input type="hidden" name="action" value="edit">
        <input type="hidden" name="id" value="<%= place.getPlaceId() %>">
        <input type="hidden" name="token" value="${requestScope.token}">

        <div class="mb-3">
            <label class="form-label" for="city">도시</label>
            <input class="form-control" id="city" name="city" required
                   value="<%= ManagePlaceServlet.html(place.getCity()) %>">
        </div>

        <div class="mb-3">
            <label class="form-label" for="placeName">관광지 이름</label>
            <input class="form-control" id="placeName" name="placeName" required
                   value="<%= ManagePlaceServlet.html(place.getPlaceName()) %>">
        </div>

        <div class="mb-3">
            <label class="form-label" for="category">카테고리</label>
            <input class="form-control" id="category" name="category"
                   list="categories" required
                   value="<%= ManagePlaceServlet.html(place.getCategory()) %>">

            <datalist id="categories">
                <option value="랜드마크">
                <option value="문화">
                <option value="자연">
                <option value="전망">
                <option value="맛집">
                <option value="쇼핑">
                <option value="야경">
            </datalist>
        </div>

        <div class="mb-3">
            <label class="form-label" for="address">주소</label>
            <input class="form-control" id="address" name="address"
                   value="<%= ManagePlaceServlet.html(place.getAddress()) %>">
        </div>

        <div class="mb-3">
            <label class="form-label" for="description">관광지 설명</label>
            <textarea class="form-control" id="description" name="description"
                      rows="6" required><%= ManagePlaceServlet.html(place.getDescription()) %></textarea>
        </div>

        <div class="mb-4">
            <label class="form-label" for="rating">별점</label>
            <select class="form-select" id="rating" name="rating" required>
                <option value="">별점 선택</option>
                <% for (int score = 5; score >= 1; score--) { %>
                    <option value="<%= score %>"
                            <%= place.getRating() == score ? "selected" : "" %>>
                        <%= score %>점
                    </option>
                <% } %>
            </select>
        </div>

        <% if (imageFileName != null && !imageFileName.isBlank()) { %>
            <div class="mb-3">
                <p class="form-label">현재 사진</p>
                <img class="img-thumbnail"
                     src="${pageContext.request.contextPath}/resources/images/uploads/<%= ManagePlaceServlet.html(imageFileName) %>"
                     alt="현재 등록된 관광지 사진"
                     style="max-height: 220px;">
            </div>
        <% } %>

        <div class="mb-4">
            <label class="form-label" for="placeImage">새 사진 선택</label>
            <input class="form-control" type="file" id="placeImage"
                   name="placeImage" accept="image/jpeg,image/png">
            <div class="form-text">
                JPG 또는 PNG, 최대 5MB. 선택하지 않으면 기존 사진이 유지됩니다.
            </div>
        </div>

        <div class="d-flex justify-content-end gap-2">
            <a class="btn btn-outline-secondary"
               href="${pageContext.request.contextPath}/myPosts.jsp">취소</a>
            <button class="btn btn-primary" type="submit">수정 저장</button>
        </div>
    </form>
</main>

<jsp:include page="/footer.jsp" />
</body>
</html>