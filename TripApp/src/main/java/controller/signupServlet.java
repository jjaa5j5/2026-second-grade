package controller;

import java.io.IOException;
import java.sql.SQLException;

import dao.MemberDAO;
import dto.Member;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/signup")
public class signupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String memberId =
            request.getParameter("memberId");

        String memberName =
            request.getParameter("memberName");

        String password =
            request.getParameter("password");

        String passwordConfirm =
            request.getParameter("passwordConfirm");

        if (memberId == null
                || memberName == null
                || password == null
                || passwordConfirm == null
                || memberId.isBlank()
                || memberName.isBlank()
                || password.isBlank()
                || passwordConfirm.isBlank()) {

            response.sendRedirect(
                request.getContextPath()
                + "/signup.jsp?error=empty"
            );

            return;
        }

        memberId = memberId.trim();
        memberName = memberName.trim();

        if (!memberId.matches("[A-Za-z0-9]{4,20}")
                || password.length() < 6
                || password.length() > 30) {

            response.sendRedirect(
                request.getContextPath()
                + "/signup.jsp?error=invalid"
            );

            return;
        }

        if (!password.equals(passwordConfirm)) {

            response.sendRedirect(
                request.getContextPath()
                + "/signup.jsp?error=password"
            );

            return;
        }

        MemberDAO memberDAO = new MemberDAO();

        try {

            if (memberDAO.isMemberIdExists(memberId)) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/signup.jsp?error=duplicate"
                );

                return;
            }

            Member member = new Member(
                memberId,
                password,
                memberName
            );

            int result =
                memberDAO.insertMember(member);

            if (result == 1) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?result=signup"
                );

            } else {

                response.sendRedirect(
                    request.getContextPath()
                    + "/signup.jsp?error=save"
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                "회원가입 처리 중 오류가 발생했습니다.",
                e
            );
        }
    }
}