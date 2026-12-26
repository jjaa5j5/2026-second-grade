<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.SQLException,java.util.ArrayList,dao.PlaceDAO,dto.Place,controller.ManagePlaceServlet" %>
<%
    String loginId = (String) session.getAttribute("loginId");

    if (loginId == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String userName = (String) session.getAttribute("userName");
    String token = ManagePlaceServlet.formToken(session);
    String result = request.getParameter("result");
    ArrayList<Place> places = new ArrayList<>();
    boolean databaseError = false;

    try {
        places = new PlaceDAO().getPlacesByWriter(loginId);
    } catch (SQLException e) {
        databaseError = true;
        application.log("내 게시물 목록을 불러오지 못했습니다.", e);
    }
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>내가 작성한 글 - Triplog</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand fw-bold" href="welcome.jsp">Triplog</a>

        <div class="ms-auto d-flex align-items-center">
            <span class="text-light me-3">
                <%= ManagePlaceServlet.html(userName == null ? loginId : userName) %>님
            </span>
            <a href="myPage.jsp" class="btn btn-outline-light me-2">마이페이지</a>
            <a href="logout.jsp" class="btn btn-outline-light">로그아웃</a>
        </div>
    </div>
</nav>

<main class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h1 class="fw-bold">내가 작성한 관광지 소개</h1>
            <p class="text-secondary mb-0">등록한 관광지 추천 글을 확인하고 관리할 수 있습니다.</p>
        </div>
        <a href="addPlace.jsp" class="btn btn-primary">새 관광지 소개 작성</a>
    </div>

    <% if ("updated".equals(result)) { %>
        <div class="alert alert-success" role="status">관광지 소개를 수정했습니다.</div>
    <% } else if ("deleted".equals(result)) { %>
        <div class="alert alert-success" role="status">관광지 소개를 삭제했습니다.</div>
    <% } %>

    <% if (databaseError) { %>
        <div class="alert alert-danger" role="alert">
            관광지 글을 불러오는 중 오류가 발생했습니다.
        </div>
    <% } else if (places.isEmpty()) { %>
        <div class="alert alert-secondary">아직 작성한 관광지 소개 글이 없습니다.</div>
    <% } %>

    <div class="row g-4">
        <% for (Place place : places) { %>
            <div class="col-6">
                <article class="card h-100 shadow-sm">
                    <div class="card-body">
                        <div class="d-flex justify-content-between mb-2">
                            <span class="badge bg-primary">
                                <%= ManagePlaceServlet.html(place.getCity()) %>
                            </span>
                            <span class="text-warning">★ <%= place.getRating() %></span>
                        </div>

                        <h2 class="h4 fw-bold">
                            <%= ManagePlaceServlet.html(place.getPlaceName()) %>
                        </h2>
                        <p class="text-secondary">
                            <%= ManagePlaceServlet.html(place.getCategory()) %>
                        </p>
                        <p style="white-space: pre-line;"><%= ManagePlaceServlet.html(place.getDescription()) %></p>
                        <p class="small text-secondary">
                            작성일 <%= ManagePlaceServlet.html(place.getCreatedAt()) %>
                        </p>

                        <div class="d-flex gap-2">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/managePlace?id=<%= place.getPlaceId() %>">
                                수정
                            </a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/managePlace"
                                  onsubmit="return confirm('이 관광지 소개를 삭제할까요?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= place.getPlaceId() %>">
                                <input type="hidden" name="token" value="<%= token %>">
                                <button class="btn btn-sm btn-outline-danger" type="submit">
                                    삭제
                                </button>
                            </form>
                        </div>
                    </div>
                </article>
            </div>
        <% } %>
    </div>

    <a href="myPage.jsp" class="btn btn-outline-secondary mt-4">마이페이지로 돌아가기</a>
</main>

<jsp:include page="footer.jsp" />
</body>
</html>