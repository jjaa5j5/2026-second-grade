<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>여행 계획 | Triplog</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/resources/css/bootstrap.min.css">
</head>

<body class="bg-light">

<nav class="navbar navbar-dark bg-dark">
    <div class="container">

        <a class="navbar-brand fw-bold"
           href="<%= request.getContextPath() %>/welcome.jsp">
            Triplog
        </a>

        <a class="btn btn-outline-light"
           href="<%= request.getContextPath() %>/welcome.jsp">
            처음 화면
        </a>

    </div>
</nav>

<main class="container py-5">

    <div class="card border-0 shadow-sm">
        <div class="card-body text-center py-5">

            <div class="display-1 mb-4">
                🗺️
            </div>

            <h1 class="fw-bold mb-3">
                여행 계획
            </h1>

            <p class="lead text-secondary mb-2">
                여행 일정과 숙소 위치를 바탕으로 관광지를 추천하는 기능입니다.
            </p>

            <p class="text-secondary mb-4">
                현재 과제 버전에서는 제공되지 않으며 추후 업데이트될 예정입니다.
            </p>

            <div class="alert alert-primary mx-auto"
                 style="max-width: 650px;">

                향후 지도 API와 날씨 정보를 연동하여<br>
                숙소 주변 관광지와 추천 이동 경로를 제공할 예정입니다.

            </div>

            <a href="<%= request.getContextPath() %>/welcome.jsp"
               class="btn btn-primary mt-3">
                처음 화면으로 돌아가기
            </a>

        </div>
    </div>

</main>

<jsp:include page="footer.jsp" />

<script src="<%= request.getContextPath() %>/resources/js/bootstrap.bundle.min.js">
</script>

</body>
</html>