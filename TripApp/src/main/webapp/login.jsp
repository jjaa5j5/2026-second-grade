<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>로그인 | Triplog</title>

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

    </div>
</nav>

<main class="container py-5">

    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">

            <div class="card border-0 shadow-sm">
                <div class="card-body p-5">

                    <h1 class="h3 fw-bold text-center mb-4">
                        로그인
                    </h1>

                    <%
                    String result =
                        request.getParameter("result");

                    String error =
                        request.getParameter("error");

                    if ("signup".equals(result)) {
                    %>
                        <div class="alert alert-success">
                            회원가입이 완료되었습니다.
                            로그인해주세요.
                        </div>
                    <%
                    }

                    if ("login".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            아이디 또는 비밀번호가 올바르지 않습니다.
                        </div>
                    <%
                    } else if ("empty".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            아이디와 비밀번호를 입력해주세요.
                        </div>
                    <%
                    }
                    %>

                    <form action="<%= request.getContextPath() %>/login_process.jsp"
                          method="post">

                        <div class="mb-3">

                            <label for="memberId"
                                   class="form-label">
                                아이디
                            </label>

                            <input type="text"
                                   id="memberId"
                                   name="memberId"
                                   class="form-control"
                                   required>

                        </div>

                        <div class="mb-4">

                            <label for="password"
                                   class="form-label">
                                비밀번호
                            </label>

                            <input type="password"
                                   id="password"
                                   name="password"
                                   class="form-control"
                                   required>

                        </div>

                        <button type="submit"
                                class="btn btn-primary w-100">
                            로그인
                        </button>

                    </form>

                    <div class="text-center mt-4">

                        <span class="text-secondary">
                            아직 회원이 아니신가요?
                        </span>

                        <a href="<%= request.getContextPath() %>/signup.jsp">
                            회원가입
                        </a>

                    </div>

                </div>
            </div>

        </div>
    </div>

</main>

<jsp:include page="footer.jsp" />

</body>
</html>