<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%@ page import="java.util.ArrayList" %>
<%@ page import="dao.PlaceDAO" %>
<%@ page import="dto.Place" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="jakarta.servlet.http.Cookie" %>

<%
    request.setCharacterEncoding("UTF-8");

    String city = request.getParameter("city");

    if (city == null || city.trim().isEmpty()) {
        city = "도쿄";
    }
    Cookie recentCityCookie =
    	    new Cookie(
    	        "recentCity",
    	        URLEncoder.encode(city, "UTF-8")
    	    );

    	recentCityCookie.setMaxAge(
    	    60 * 60 * 24 * 30
    	);

    	recentCityCookie.setPath(
    	    request.getContextPath()
    	);

    	response.addCookie(recentCityCookie);

    PlaceDAO placeDAO = new PlaceDAO();

    ArrayList<Place> placeList =
        new ArrayList<Place>();

    String errorMessage = null;

    try {

        placeList =
            placeDAO.getPlacesByCity(city);

    } catch (Exception e) {

        errorMessage = e.getMessage();
        e.printStackTrace();
    }
%>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <title><%= city %> 관광지 - Triplog</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>

<body>

    <nav class="navbar navbar-dark bg-dark">
        <div class="container">

            <a class="navbar-brand fw-bold"
               href="welcome.jsp">
                Triplog
            </a>

        </div>
    </nav>

    <main class="container py-5">

        <h1 class="fw-bold mb-4">
            <%= city %> 추천 관광지
        </h1>

        <% if (errorMessage != null) { %>

            <div class="alert alert-danger">
                데이터베이스 오류:
                <%= errorMessage %>
            </div>

        <% } else if (placeList.isEmpty()) { %>

            <div class="alert alert-secondary">
                등록된 관광지가 없습니다.
            </div>

        <% } else { %>

            <div class="row g-4">

                <% for (Place place : placeList) { %>

                    <div class="col-4">

                        <div class="card h-100 shadow-sm">
                        <%
String imageFileName = place.getImageFileName();

if (imageFileName != null && !imageFileName.isBlank()) {
%>
    <img src="<%= request.getContextPath() %>/resources/images/uploads/<%= imageFileName %>"
         class="card-img-top"
         alt="<%= place.getPlaceName() %>"
         style="height: 230px; object-fit: cover;">
<%
} else {
%>
    <div class="bg-light text-secondary d-flex align-items-center justify-content-center"
         style="height: 230px;">
        등록된 사진이 없습니다.
    </div>
<%
}
%>

                            <div class="card-body">

                                <span class="badge bg-primary mb-2">
                                    <%= place.getCategory() %>
                                </span>

                                <h2 class="h4 fw-bold">
                                    <%= place.getPlaceName() %>
                                </h2>

                                <p>
                                    <%= place.getDescription() %>
                                </p>

                                <p class="text-warning fw-bold">
                                    ★ <%= place.getRating() %>
                                </p>

                                <a href="placeDetail.jsp?id=<%= place.getPlaceId() %>"
                                   class="btn btn-primary">
                                    상세 보기
                                </a>

                            </div>
                        </div>
                        
                    </div>

                <% } %>

            </div>

        <% } %>

        <a href="welcome.jsp"
           class="btn btn-outline-secondary mt-4">
            처음 화면으로 돌아가기
        </a>

    </main>

    <jsp:include page="footer.jsp" />

</body>
</html>