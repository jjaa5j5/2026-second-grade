<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%
    String loginId = (String) session.getAttribute("loginId");
    String userName = (String) session.getAttribute("userName");

    if (loginId == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">

    <title>관광지 소개 작성 - Triplog</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/bootstrap.min.css">
</head>

<body class="bg-light">

    <!-- 상단 메뉴 -->
    <nav class="navbar navbar-dark bg-dark">
        <div class="container">

            <a class="navbar-brand fw-bold"
               href="welcome.jsp">
                Triplog
            </a>

            <div class="ms-auto d-flex align-items-center">

                <span class="text-light me-3">
                    <%= userName %>님
                </span>

                <a href="myPage.jsp"
                   class="btn btn-outline-light me-2">
                    마이페이지
                </a>

                <a href="logout.jsp"
                   class="btn btn-outline-light">
                    로그아웃
                </a>

            </div>
        </div>
    </nav>

    <!-- 관광지 작성 폼 -->
    <main class="container py-5">

        <div class="row justify-content-center">

            <div class="col-8">

                <div class="card shadow-sm">

                    <div class="card-body p-5">

                        <h1 class="h3 fw-bold mb-2">
                            관광지 소개 작성
                        </h1>

                        <p class="text-secondary mb-4">
                            다른 여행자에게 추천하고 싶은 관광지를 소개해주세요.
                        </p>

						<form id="addPlaceForm"
      action="<%= request.getContextPath() %>/addPlace"
      method="post"
      enctype="multipart/form-data"
      class="needs-validation"
      novalidate>

                            <!-- 도시 -->
                            <div class="mb-3">
                                <label for="city"
                                       class="form-label">
                                    도시
                                </label>

                                <input type="text"
                                       class="form-control"
                                       id="city"
                                       name="city"
                                       placeholder="예: 도쿄"
                                       required>
                            </div>

                            <!-- 관광지 이름 -->
                            <div class="mb-3">
                                <label for="placeName"
                                       class="form-label">
                                    관광지 이름
                                </label>

                                <input type="text"
                                       class="form-control"
                                       id="placeName"
                                       name="placeName"
                                       placeholder="예: 도쿄 타워"
                                       required>
                            </div>

                            <!-- 카테고리 -->
                            <div class="mb-3">
                                <label for="category"
                                       class="form-label">
                                    카테고리
                                </label>

                                <select class="form-select"
                                        id="category"
                                        name="category"
                                        required>

                                    <option value="">
                                        카테고리 선택
                                    </option>

                                    <option value="랜드마크">랜드마크</option>
                                    <option value="문화">문화</option>
                                    <option value="자연">자연</option>
                                    <option value="전망">전망</option>
                                    <option value="맛집">맛집</option>
                                    <option value="쇼핑">쇼핑</option>
                                    

                                </select>
                            </div>

                            <!-- 주소 -->
                            <div class="mb-3">
                                <label for="address"
                                       class="form-label">
                                    주소
                                </label>

                                <input type="text"
                                       class="form-control"
                                       id="address"
                                       name="address"
                                       placeholder="관광지 주소를 입력하세요">
                            </div>

                            <!-- 설명 -->
                            <div class="mb-3">
                                <label for="description"
                                       class="form-label">
                                    관광지 설명
                                </label>

                                <textarea class="form-control"
                                          id="description"
                                          name="description"
                                          rows="6"
                                          minlength="20"
                                          placeholder="관광지의 특징과 추천 이유를 작성하세요."
                                          required></textarea>

                                <div class="form-text">
                                    20자 이상 작성해주세요.
                                </div>
                            </div>

                            <!-- 별점 -->
                            <div class="mb-3">
                                <label for="rating"
                                       class="form-label">
                                    별점
                                </label>

                                <select class="form-select"
                                        id="rating"
                                        name="rating"
                                        required>

                                    <option value="5">★★★★★ 5점</option>
                                    <option value="4">★★★★☆ 4점</option>
                                    <option value="3">★★★☆☆ 3점</option>
                                    <option value="2">★★☆☆☆ 2점</option>
                                    <option value="1">★☆☆☆☆ 1점</option>

                                </select>
                            </div>

                            <!-- 사진 업로드 -->
                            <div class="mb-4">
                                <label for="placeImage"
                                       class="form-label">
                                    관광지 사진
                                </label>

                                <input type="file"
                                       class="form-control"
                                       id="placeImage"
                                       name="placeImage"
                                       accept="image/jpeg,image/png,image/webp">

                                <div class="form-text">
                                    JPG, PNG, WEBP 이미지를 선택해주세요.
                                </div>
                            </div>
							<div class="mb-4">

   							 <label for="placeImage" class="form-label">관광지 사진</label>


</div>
                            <div class="d-flex justify-content-between">

                                <a href="myPage.jsp"
                                   class="btn btn-outline-secondary">
                                    취소
                                </a>

                                <button type="submit"
                                        class="btn btn-primary">
                                    관광지 소개 등록
                                </button>

                            </div>

                        </form>

                    </div>
                </div>
            </div>
        </div>
    </main>

    <jsp:include page="footer.jsp" />

    <script src="${pageContext.request.contextPath}/resources/js/bootstrap.bundle.min.js"></script>

</body>
</html>