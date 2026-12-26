<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>회원가입 | Triplog</title>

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
           href="<%= request.getContextPath() %>/login.jsp">
            로그인
        </a>

    </div>
</nav>

<main class="container py-5">

    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">

            <div class="card border-0 shadow-sm">
                <div class="card-body p-5">

                    <h1 class="h3 fw-bold text-center mb-4">
                        회원가입
                    </h1>

                    <%
                    String error =
                        request.getParameter("error");

                    if ("duplicate".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            이미 사용 중인 아이디입니다.
                        </div>
                    <%
                    } else if ("password".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            비밀번호 확인이 일치하지 않습니다.
                        </div>
                    <%
                    } else if ("empty".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            모든 항목을 입력해주세요.
                        </div>
                    <%
                    } else if ("invalid".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            아이디 또는 비밀번호 형식을 확인해주세요.
                        </div>
                    <%
                    } else if ("save".equals(error)) {
                    %>
                        <div class="alert alert-danger">
                            회원가입 처리 중 오류가 발생했습니다.
                        </div>
                    <%
                    }
                    %>

                    <form action="<%= request.getContextPath() %>/signup"
                          method="post"
                          class="needs-validation"
                          novalidate>

                        <div class="mb-3">
                            <label for="memberId"
                                   class="form-label">
                                아이디
                            </label>

                            <input type="text"
                                   id="memberId"
                                   name="memberId"
                                   class="form-control"
                                   minlength="4"
                                   maxlength="20"
                                   pattern="[A-Za-z0-9]+"
                                   required>

                            <div class="form-text">
                                영문과 숫자로 4~20자 입력해주세요.
                            </div>

                            <div class="invalid-feedback">
                                아이디 형식을 확인해주세요.
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="memberName"
                                   class="form-label">
                                이름
                            </label>

                            <input type="text"
                                   id="memberName"
                                   name="memberName"
                                   class="form-control"
                                   maxlength="20"
                                   required>

                            <div class="invalid-feedback">
                                이름을 입력해주세요.
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="password"
                                   class="form-label">
                                비밀번호
                            </label>

                            <input type="password"
                                   id="password"
                                   name="password"
                                   class="form-control"
                                   minlength="6"
                                   maxlength="30"
                                   required>

                            <div class="form-text">
                                6자 이상 입력해주세요.
                            </div>

                            <div class="invalid-feedback">
                                비밀번호를 6자 이상 입력해주세요.
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="passwordConfirm"
                                   class="form-label">
                                비밀번호 확인
                            </label>

                            <input type="password"
                                   id="passwordConfirm"
                                   name="passwordConfirm"
                                   class="form-control"
                                   minlength="6"
                                   maxlength="30"
                                   required>

                            <div class="invalid-feedback">
                                비밀번호를 다시 입력해주세요.
                            </div>
                        </div>

                        <button type="submit"
                                class="btn btn-primary w-100">
                            회원가입
                        </button>

                    </form>

                    <div class="text-center mt-4">

                        <span class="text-secondary">
                            이미 회원이신가요?
                        </span>

                        <a href="<%= request.getContextPath() %>/login.jsp">
                            로그인
                        </a>

                    </div>

                </div>
            </div>

        </div>
    </div>

</main>

<jsp:include page="footer.jsp" />

<script>
(() => {
    const forms =
        document.querySelectorAll(".needs-validation");

    Array.from(forms).forEach(form => {

        form.addEventListener("submit", event => {

            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }

            form.classList.add("was-validated");
        });
    });
})();
</script>

</body>
</html>