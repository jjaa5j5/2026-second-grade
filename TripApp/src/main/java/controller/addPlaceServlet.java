package controller;

import java.sql.SQLException;
import dao.PlaceDAO;
import dto.Place;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.io.IOException;
import jakarta.servlet.http.Part;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/addPlace")
@MultipartConfig(
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 10 * 1024 * 1024
)
public class addPlaceServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // 한글 입력값이 깨지지 않도록 설정
        request.setCharacterEncoding("UTF-8");

        // 현재 로그인 세션 가져오기
        HttpSession session = request.getSession(false);

        // 로그인하지 않았다면 로그인 페이지로 이동
        if (session == null
                || session.getAttribute("loginId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            Part imagePart = request.getPart("placeImage");
            String imageFileName = null;

            if (imagePart != null && imagePart.getSize() > 0) {
                String originalFileName = Paths
                        .get(imagePart.getSubmittedFileName())
                        .getFileName()
                        .toString();

                String extension = "";
                int dotIndex = originalFileName.lastIndexOf(".");

                if (dotIndex >= 0) {
                    extension = originalFileName.substring(dotIndex);
                }

                imageFileName = UUID.randomUUID().toString() + extension;

                String realPath = getServletContext()
                        .getRealPath("/resources/images/uploads");

                Path uploadFolder = Paths.get(realPath);
                Files.createDirectories(uploadFolder);

                Files.copy(
                        imagePart.getInputStream(),
                        uploadFolder.resolve(imageFileName),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return;
        }

        // addPlace.jsp에서 입력한 값 가져오기
        String city = request.getParameter("city");
        String placeName = request.getParameter("placeName");
        String category = request.getParameter("category");
        String address = request.getParameter("address");
        String description = request.getParameter("description");
        String rating = request.getParameter("rating");


        System.out.println("도시: " + city);
        System.out.println("관광지 이름: " + placeName);
        System.out.println("카테고리: " + category);
        System.out.println("주소: " + address);
        System.out.println("설명: " + description);
        System.out.println("별점: " + rating);
        
        
        Part imagePart = request.getPart("placeImage");
        String imageFileName = null;

        if (imagePart != null && imagePart.getSize() > 0) {

            String originalFileName = Paths
                    .get(imagePart.getSubmittedFileName())
                    .getFileName()
                    .toString();

            String extension = "";
            int dotIndex = originalFileName.lastIndexOf(".");

            if (dotIndex >= 0) {
                extension = originalFileName.substring(dotIndex);
            }

            imageFileName = UUID.randomUUID().toString() + extension;

            String realPath = getServletContext()
                    .getRealPath("/resources/images/uploads");

            Path uploadFolder = Paths.get(realPath);
            Files.createDirectories(uploadFolder);

            Files.copy(
                    imagePart.getInputStream(),
                    uploadFolder.resolve(imageFileName),
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println(
                "사진 저장 위치: "
                + uploadFolder.resolve(imageFileName)
            );

        } else {

            System.out.println("등록된 사진이 없습니다.");
        }

        /* 별점을 문자열에서 숫자로 변환 */
        int ratingNumber;

        try {
            ratingNumber = Integer.parseInt(rating);
        } catch (NumberFormatException e) {
            ratingNumber = 1;
        }

        /* 현재 로그인한 작성자 아이디 */
        String writerId =
            (String) session.getAttribute("loginId");

        /* 입력받은 정보로 Place 객체 생성 */
        Place place = new Place(
            city,
            placeName,
            category,
            address,
            description,
            ratingNumber,
            imageFileName,
            writerId
        );

        /* 데이터베이스 저장 */
        PlaceDAO placeDAO = new PlaceDAO();

        try {

            int result = placeDAO.insertPlace(place);

            if (result == 1) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/welcome.jsp?result=placeAdded"
                );

            } else {

                response.sendRedirect(
                    request.getContextPath()
                    + "/addPlace.jsp?error=save"
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                "관광지 정보를 저장하는 중 오류가 발생했습니다.",
                e
            );
        }
    }
}