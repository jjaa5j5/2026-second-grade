<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%@ page import="dao.PlaceDAO" %>
<%@ page import="dto.Place" %>

<%
    request.setCharacterEncoding("UTF-8");

    String idValue = request.getParameter("id");

    int placeId;

    try {

        placeId = Integer.parseInt(idValue);

    } catch (Exception e) {

        response.sendRedirect("welcome.jsp");
        return;
    }

    PlaceDAO placeDAO = new PlaceDAO();

    Place place = null;
    String databaseError = null;

    try {

        place = placeDAO.getPlaceById(placeId);

    } catch (Exception e) {

        databaseError = e.getMessage();
        e.printStackTrace();
    }

    if (databaseError == null && place == null) {

        response.sendRedirect("welcome.jsp");
        return;
    }

    String loginId =
        (String) session.getAttribute("loginId");

    String userName =
        (String) session.getAttribute("userName");
%>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <title>
        <%= place != null
                ? place.getPlaceName()
                : "관광지 상세" %>
        - Triplog
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>

<body class="bg-light">

    <!-- 상단 메뉴 -->
    <nav class="navbar navbar-dark bg-dark">
        <div class="container-fluid px-4">

            <a class="navbar-brand fw-bold"
               href="welcome.jsp">
                Triplog
            </a>

            <div class="ms-auto d-flex align-items-center">

                <% if (loginId == null) { %>

                    <a href="login.jsp"
                       class="btn btn-warning">
                        로그인
                    </a>

                <% } else { %>

                    <span class="text-light me-3">
                        <%= userName %>님
                    </span>

                    <a href="myPage.jsp"
                       class="btn btn-warning me-2">
                        마이페이지
                    </a>

                    <a href="logout.jsp"
                       class="btn btn-outline-light">
                        로그아웃
                    </a>

                <% } %>

            </div>
        </div>
    </nav>

    <main class="container py-5">

        <% if (databaseError != null) { %>

            <div class="alert alert-danger">
                관광지 정보를 불러오는 중 오류가 발생했습니다.
            </div>

        <% } else { %>

            <div class="card shadow-sm">

                <div class="row g-0">

                    <!-- 사진을 나중에 표시할 영역 -->
                    <div class="col-5">

                        <div class="bg-primary text-white
                                    d-flex align-items-center
                                    justify-content-center h-100"
                             style="min-height: 500px;">

                            <div class="text-center">

                                <div class="display-1">
                                    ★
                                </div>

                                <h2>
                                    <%= place.getCity() %>
                                </h2>

                                <span>
                                    <%= place.getCategory() %>
                                </span>

                            </div>
                        </div>

                    </div>

                    <!-- 관광지 상세 정보 -->
                    <div class="col-7">
                    <%
String imageFileName = place.getImageFileName();

if (imageFileName != null && !imageFileName.isBlank()) {
%>
    <img src="<%= request.getContextPath() %>/resources/images/uploads/<%= imageFileName %>"
         class="card-img-top"
         alt="<%= place.getPlaceName() %>"
         style="height: 420px; object-fit: cover;">
<%
} else {
%>
    <div class="bg-light text-secondary d-flex align-items-center justify-content-center"
         style="height: 300px;">
        등록된 사진이 없습니다.
    </div>
<%
}
%>

                        <div class="card-body p-5">

                            <span class="badge bg-primary mb-3">
                                <%= place.getCategory() %>
                            </span>

                            <h1 class="display-5 fw-bold mb-3">
                                <%= place.getPlaceName() %>
                            </h1>

                            <p class="text-warning fs-4 fw-bold">
                                ★ <%= place.getRating() %> / 5
                            </p>

                            <hr>

                            <h2 class="h5 fw-bold mt-4">
                                관광지 소개
                            </h2>

                            <p style="white-space: pre-line;">
                                <%= place.getDescription() %>
                            </p>

                            <% if (place.getAddress() != null
                                    && !place.getAddress().isEmpty()) { %>

                                <h2 class="h5 fw-bold mt-4">
                                    위치
                                </h2>

                                <p>
                                    <%= place.getAddress() %>
                                </p>

                            <% } %>

                            <hr>

                            <p class="small text-secondary mb-1">
                                작성자:
                                <%= place.getWriterId() %>
                            </p>

                            <p class="small text-secondary">
                                작성일:
                                <%= place.getCreatedAt() %>
                            </p>

                            <div class="mt-4">

                                <a href="places.jsp?city=<%= place.getCity() %>"
                                   class="btn btn-outline-secondary">
                                    목록으로 돌아가기
                                </a>

                            </div>

                        </div>
                    </div>

                </div>
            </div>

        <% } %>

    </main>

    <jsp:include page="footer.jsp" />

    <script src="${pageContext.request.contextPath}/resources/js/bootstrap.bundle.min.js"></script>

</body>
</html>