package controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import dao.PlaceDAO;
import dto.Place;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/managePlace")
@MultipartConfig(
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 10 * 1024 * 1024
)
public class ManagePlaceServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String TOKEN_KEY = "managePlaceToken";
    private final PlaceDAO dao = new PlaceDAO();

    public static String formToken(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(TOKEN_KEY);

            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute(TOKEN_KEY, token);
            }

            return token;
        }
    }

    public static String html(Object value) {
        if (value == null) {
            return "";
        }

        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String writerId = loginId(session);

        if (writerId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int id = number(request.getParameter("id"));

        try {
            Place place = id > 0 ? dao.getPlaceById(id) : null;

            if (place == null || !writerId.equals(place.getWriterId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            showForm(request, response, session, place, null);
        } catch (SQLException e) {
            throw new ServletException("관광지 글을 불러오지 못했습니다.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        String writerId = loginId(session);

        if (writerId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Part photo = null;
        String contentType = request.getContentType();

        if (contentType != null
                && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")) {
            try {
                photo = request.getPart("placeImage");
            } catch (IllegalStateException e) {
                response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                        "사진은 최대 5MB까지 올릴 수 있습니다.");
                return;
            }
        }

        if (!formToken(session).equals(request.getParameter("token"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int id = number(request.getParameter("id"));
        String action = request.getParameter("action");

        if (id < 1 || !("edit".equals(action) || "delete".equals(action))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            if ("delete".equals(action)) {
                if (dao.deletePlace(id, writerId) == 0) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                response.sendRedirect(request.getContextPath() + "/myPosts.jsp?result=deleted");
                return;
            }

            Place original = dao.getPlaceById(id);

            if (original == null || !writerId.equals(original.getWriterId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String city = field(request, "city");
            String name = field(request, "placeName");
            String category = field(request, "category");
            String address = field(request, "address");
            String description = field(request, "description");
            int rating = number(request.getParameter("rating"));

            Place draft = new Place(city, name, category, address, description,
                    rating, original.getImageFileName(), writerId);
            draft.setPlaceId(id);

            if (city.isEmpty() || name.isEmpty() || category.isEmpty()
                    || description.isEmpty() || rating < 1 || rating > 5) {
                showForm(request, response, session, draft,
                        "도시, 관광지 이름, 카테고리, 설명을 입력하고 별점을 선택하세요.");
                return;
            }

            for (String value : new String[] {city, name, category, address, description}) {
                if (value.indexOf('<') >= 0 || value.indexOf('>') >= 0
                        || value.indexOf('"') >= 0) {
                    showForm(request, response, session, draft,
                            "입력란에서 꺾쇠(<, >)와 큰따옴표를 빼고 다시 저장하세요.");
                    return;
                }
            }

            String newImageFileName;
            try {
                newImageFileName = saveNewPhoto(photo);
            } catch (IllegalArgumentException e) {
                showForm(request, response, session, draft, e.getMessage());
                return;
            }

            // 새 사진이 없으면 null을 보내고, SQL에서 기존 파일 이름을 유지한다.
            Place edited = new Place(city, name, category, address, description,
                    rating, newImageFileName, writerId);
            edited.setPlaceId(id);

            if (dao.updatePlace(edited) == 0) {
                Place current = dao.getPlaceById(id);

                if (current == null || !writerId.equals(current.getWriterId())) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }

            response.sendRedirect(request.getContextPath() + "/myPosts.jsp?result=updated");
        } catch (SQLException e) {
            throw new ServletException("관광지 글을 처리하지 못했습니다.", e);
        }
    }

    private String saveNewPhoto(Part photo) throws IOException {
        if (photo == null || photo.getSize() == 0) {
            return null;
        }

        String extension;

        try (InputStream input = photo.getInputStream();
             ImageInputStream image = ImageIO.createImageInputStream(input)) {

            if (image == null) {
                throw new IllegalArgumentException("JPG 또는 PNG 사진을 선택하세요.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(image);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException("JPG 또는 PNG 사진을 선택하세요.");
            }

            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();

                if ("JPEG".equalsIgnoreCase(format)) {
                    extension = ".jpg";
                } else if ("PNG".equalsIgnoreCase(format)) {
                    extension = ".png";
                } else {
                    throw new IllegalArgumentException("JPG 또는 PNG 사진을 선택하세요.");
                }
            } finally {
                reader.dispose();
            }
        }

        String uploadPath = getServletContext()
                .getRealPath("/resources/images/uploads");

        if (uploadPath == null) {
            throw new IOException("사진 업로드 폴더를 찾을 수 없습니다.");
        }

        Path folder = Path.of(uploadPath);
        Files.createDirectories(folder);

        String fileName = UUID.randomUUID().toString() + extension;

        try (InputStream input = photo.getInputStream()) {
            Files.copy(input, folder.resolve(fileName));
        }

        return fileName;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, Place place, String error)
            throws ServletException, IOException {

        request.setAttribute("place", place);
        request.setAttribute("token", formToken(session));
        request.setAttribute("error", error);
        request.getRequestDispatcher("/WEB-INF/editPlace.jsp").forward(request, response);
    }

    private String loginId(HttpSession session) {
        return session == null ? null : (String) session.getAttribute("loginId");
    }

    private String field(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private int number(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}