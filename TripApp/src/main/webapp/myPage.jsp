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

    <title>마이페이지 - Triplog</title>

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

            <div class="ms-auto">

                <span class="text-light me-3">
                    <%= userName %>님
                </span>

                <a href="logout.jsp"
                   class="btn btn-outline-light">
                    로그아웃
                </a>

            </div>
        </div>
    </nav>

    <main class="container py-5">

        <h1 class="fw-bold mb-2">
            마이페이지
        </h1>

        <p class="text-secondary mb-5">
            지난 여행과 내가 작성한 관광지 소개 글을 확인합니다.
        </p>

        <div class="row g-4">

            <div class="col-6">

                <div class="card h-100 shadow-sm">

                    <div class="card-body p-5">

                        <h2 class="h4 fw-bold">
                            지난 여행
                        </h2>

                        <p class="text-secondary">
                            이전 여행 기록을 확인합니다.
                        </p>

                        <a href="myTrip.jsp"
                           class="btn btn-primary">
                            지난 여행 보기
                        </a>

                    </div>
                </div>
            </div>

            <div class="col-6">

                <div class="card h-100 shadow-sm">

                    <div class="card-body p-5">

                        <h2 class="h4 fw-bold">
                            내가 작성한 관광지 소개
                        </h2>

                        <p class="text-secondary">
                            내가 등록한 관광지 글을 확인합니다.
                        </p>

                        <a href="myPosts.jsp"
                           class="btn btn-primary">
                            작성한 글 보기
                        </a>

                    </div>
                </div>
            </div>

        </div>

        <a href="welcome.jsp"
           class="btn btn-outline-secondary mt-4">
            처음 화면으로 돌아가기
        </a>

    </main>

    <jsp:include page="footer.jsp" />

</body>
</html>