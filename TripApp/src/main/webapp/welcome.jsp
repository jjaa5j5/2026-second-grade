<%@ page contentType="text/html; charset=UTF-8"pageEncoding="UTF-8" %>

<%@ page import="java.net.URLDecoder" %>
<%@ page import="java.util.Locale" %>
<%@ page import="java.util.ResourceBundle" %>
<%@ page import="jakarta.servlet.http.Cookie" %>

<%
    /* 로그인 정보 */
    String loginId =
        (String) session.getAttribute("loginId");

    String userName =
        (String) session.getAttribute("userName");

    if (userName == null && loginId != null) {
        userName = loginId;
    }

    /* 언어 설정 */
    String language =
        (String) session.getAttribute("language");

    if (language == null) {
        language = "ko";
    }

    boolean english =
        "en".equals(language);

    Locale currentLocale;

    if (english) {
        currentLocale = Locale.ENGLISH;
    } else {
        currentLocale = Locale.KOREAN;
    }

    ResourceBundle messages =
        ResourceBundle.getBundle(
            "messages",
            currentLocale
        );

    /* 최근 검색 도시 쿠키 */
    String recentCity = null;

    Cookie[] cookies =
        request.getCookies();

    if (cookies != null) {

        for (Cookie cookie : cookies) {

            if ("recentCity".equals(
                    cookie.getName())) {

                recentCity =
                    URLDecoder.decode(
                        cookie.getValue(),
                        "UTF-8"
                    );

                break;
            }
        }
    }

    /* 관광지 등록 결과 */
    String pageResult =
        request.getParameter("result");
%>

<!DOCTYPE html>
<html lang="<%= english ? "en" : "ko" %>">
<head>
    <meta charset="UTF-8">

    <title>
        <%= messages.getString("site.name") %>
    </title>

    <!-- Bootstrap CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>

<body>

    <!-- 상단 메뉴 -->
    <nav class="navbar navbar-dark bg-dark">

        <div class="container-fluid px-4 flex-nowrap">

            <!-- 사이트 이름 -->
            <a class="navbar-brand fw-bold"
               href="welcome.jsp">

                <%= messages.getString("site.name") %>

            </a>

            <!-- 사이트 설명 -->
            <span class="navbar-text text-light ms-3">

                <%= messages.getString("site.tagline") %>

            </span>

            <!-- 오른쪽 메뉴 -->
            <div class="ms-auto d-flex
                        align-items-center flex-nowrap">

                <!-- 언어 변경 버튼 -->
                <% if (english) { %>

                    <a href="language.jsp?lang=ko"
                       class="btn btn-outline-light me-2">
                        한국어
                    </a>

                <% } else { %>

                    <a href="language.jsp?lang=en"
                       class="btn btn-outline-light me-2">
                        English
                    </a>

                <% } %>

                <!-- 여행 계획 -->
                <a href="plan.jsp"
                   class="btn btn-outline-light me-2">

                    <%= messages.getString("nav.plan") %>

                </a>

                <!-- 로그아웃 상태 -->
                <% if (loginId == null) { %>

                    <a href="login.jsp"
                       class="btn btn-warning">

                        <%= messages.getString("nav.login") %>

                    </a>

                <!-- 로그인 상태 -->
                <% } else { %>

                    <span class="text-light me-3">
                        <%= userName %>님
                    </span>

                    <a href="addPlace.jsp"
                       class="btn btn-success me-2">

                        <%= messages.getString("nav.write") %>

                    </a>

                    <a href="myPage.jsp"
                       class="btn btn-warning me-2">

                        <%= messages.getString("nav.mypage") %>

                    </a>

                    <a href="logout.jsp"
                       class="btn btn-outline-light">

                        <%= messages.getString("nav.logout") %>

                    </a>

                <% } %>

            </div>
        </div>
    </nav>

    <!-- 관광지 등록 성공 메시지 -->
    <% if ("placeAdded".equals(pageResult)) { %>

        <div class="container-fluid px-3 px-lg-5 mt-4"
             style="max-width: 1500px;">

            <div class="alert alert-success
                        alert-dismissible fade show"
                 role="alert">

                <%= messages.getString(
                    "message.placeAdded") %>

                <button type="button"
                        class="btn-close"
                        data-bs-dismiss="alert"
                        aria-label="닫기">
                </button>

            </div>
        </div>

    <% } %>

    <!-- 검색과 여행 계획 영역 -->
    <section class="container-fluid
                    px-3 px-lg-5 py-5"
             style="max-width: 1500px;">

        <div class="row g-4 flex-nowrap">

            <!-- 왼쪽: 여행지 검색 -->
            <div class="col-7">

                <div class="p-3 p-lg-5
                            bg-light border
                            rounded-3 h-100">

                    <h1 class="fw-bold mb-4"
                        style="font-size:
                        clamp(2rem, 4vw, 3.5rem);">

                        <%= messages.getString(
                            "welcome.title") %>

                    </h1>

                    <p class="lead
                              text-secondary mb-4">

                        <%= messages.getString(
                            "welcome.description") %>

                    </p>

                    <!-- 도시 검색 폼 -->
                    <form action="places.jsp"
                          method="get">

                        <div class="input-group
                                    input-group-lg">

                            <input type="text"
                                   class="form-control"
                                   id="city"
                                   name="city"
                                   placeholder="<%=
                                       messages.getString(
                                           "search.placeholder")
                                   %>"
                                   required>

                            <button type="submit"
                                    class="btn btn-primary">

                                <%= messages.getString(
                                    "search.button") %>

                            </button>

                        </div>
                    </form>

                    <!-- 최근 검색 도시 -->
                    <% if (recentCity != null) { %>

                        <div class="mt-3">

                            <span class="text-secondary">

                                <%= messages.getString(
                                    "search.recent") %>

                            </span>

                            <a href="places.jsp?city=<%= recentCity %>"
                               class="fw-bold
                                      text-decoration-none">

                                <%= recentCity %>

                            </a>

                        </div>

                    <% } %>

                </div>
            </div>

            <!-- 오른쪽: 여행 계획 -->
            <div class="col-5">

                <div class="p-3 p-lg-5
                            bg-primary text-white
                            rounded-3 h-100">

                    <h2 class="fw-bold mb-4"
                        style="font-size:
                        clamp(1.7rem, 3vw, 2.5rem);">

                        <%= messages.getString(
                            "plan.title") %>

                    </h2>

                    <p class="mb-4">

                        <%= messages.getString(
                            "plan.description") %>

                    </p>

                    <p class="small text-white-50">

                        <%= messages.getString(
                            "plan.note") %>

                    </p>

                    <a href="plan.jsp"
                       class="btn btn-light
                              btn-lg mt-3">

                        <%= messages.getString(
                            "plan.button") %>

                    </a>

                </div>
            </div>

        </div>
    </section>

    <!-- 인기 여행지 영역 -->
    <section class="container-fluid
                    px-3 px-lg-5 pb-5"
             style="max-width: 1500px;">

        <div class="mb-4">

            <h2 class="fw-bold">

                <%= messages.getString(
                    "popular.title") %>

            </h2>

            <p class="text-secondary">

                <%= messages.getString(
                    "popular.description") %>

            </p>

        </div>

        <div class="row g-4 flex-nowrap">

            <!-- 도쿄 -->
            <div class="col-4">

                <a href="places.jsp?city=도쿄"
                   class="text-decoration-none
                          text-dark">

                    <div class="card h-100 shadow-sm">

                        <img src="${pageContext.request.contextPath}/resources/images/tokyo.jpg"
                             class="card-img-top"
                             alt="Tokyo"
                             style="height:
                                    clamp(150px, 18vw, 230px);
                                    object-fit: cover;">

                        <div class="card-body">

                            <h3 class="card-title fw-bold">

                                <%= messages.getString(
                                    "city.tokyo") %>

                            </h3>

                            <p class="card-text
                                      text-secondary">

                                <%= messages.getString(
                                    "city.tokyo.description") %>

                            </p>

                        </div>
                    </div>
                </a>
            </div>

            <!-- 서울 -->
            <div class="col-4">

                <a href="places.jsp?city=서울"
                   class="text-decoration-none
                          text-dark">

                    <div class="card h-100 shadow-sm">

                        <img src="${pageContext.request.contextPath}/resources/images/seoul.jpg"
                             class="card-img-top"
                             alt="Seoul"
                             style="height:
                                    clamp(150px, 18vw, 230px);
                                    object-fit: cover;">

                        <div class="card-body">

                            <h3 class="card-title fw-bold">

                                <%= messages.getString(
                                    "city.seoul") %>

                            </h3>

                            <p class="card-text
                                      text-secondary">

                                <%= messages.getString(
                                    "city.seoul.description") %>

                            </p>

                        </div>
                    </div>
                </a>
            </div>

            <!-- 부산 -->
            <div class="col-4">

                <a href="places.jsp?city=부산"
                   class="text-decoration-none
                          text-dark">

                    <div class="card h-100 shadow-sm">

                        <img src="${pageContext.request.contextPath}/resources/images/busan.jpg"
                             class="card-img-top"
                             alt="Busan"
                             style="height:
                                    clamp(150px, 18vw, 230px);
                                    object-fit: cover;">

                        <div class="card-body">

                            <h3 class="card-title fw-bold">

                                <%= messages.getString(
                                    "city.busan") %>

                            </h3>

                            <p class="card-text
                                      text-secondary">

                                <%= messages.getString(
                                    "city.busan.description") %>

                            </p>

                        </div>
                    </div>
                </a>
            </div>

        </div>
    </section>

    <!-- 공통 footer -->
    <jsp:include page="footer.jsp" />

    <!-- Bootstrap JavaScript -->
    <script src="${pageContext.request.contextPath}/resources/js/bootstrap.bundle.min.js"></script>
<script>
const addPlaceForm = document.getElementById("addPlaceForm");
const placeImage = document.querySelector('input[name="placeImage"]');

addPlaceForm.addEventListener("submit", function(event) {
    let imageIsValid = true;

    if (placeImage.files.length > 0) {
        const file = placeImage.files[0];
        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp"
        ];

        if (!allowedTypes.includes(file.type)) {
            alert("JPG, PNG, WEBP 이미지 파일만 선택할 수 있습니다.");
            imageIsValid = false;
        }

        if (file.size > 5 * 1024 * 1024) {
            alert("사진 크기는 5MB 이하여야 합니다.");
            imageIsValid = false;
        }
    }

    if (!addPlaceForm.checkValidity() || !imageIsValid) {
        event.preventDefault();
        event.stopPropagation();
    }

    addPlaceForm.classList.add("was-validated");
});
</script>
</body>
</html>