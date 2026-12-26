<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%
    String loginId =
        (String) session.getAttribute("loginId");

    String userName =
        (String) session.getAttribute("userName");

    if (loginId == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <title>지난 여행 - Triplog</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>

<body class="bg-light">

    <nav class="navbar navbar-dark bg-dark">
        <div class="container">

            <a class="navbar-brand fw-bold"
               href="welcome.jsp">
                Triplog
            </a>

            <span class="text-light">
                <%= userName %>님
            </span>

        </div>
    </nav>

    <main class="container py-5">

        <h1 class="fw-bold mb-2">
            지난 여행
        </h1>

        <p class="text-secondary mb-4">
            이전에 방문한 여행지를 확인할 수 있습니다.
        </p>

        <div class="alert alert-secondary">
            아직 등록된 지난 여행이 없습니다.
        </div>

        <a href="myPage.jsp"
           class="btn btn-outline-secondary">
            마이페이지로 돌아가기
        </a>

    </main>

    <jsp:include page="footer.jsp" />

</body>
</html>