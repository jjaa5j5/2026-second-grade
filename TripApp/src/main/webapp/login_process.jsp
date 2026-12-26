<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page pageEncoding="UTF-8" %>
<%@ page import="dao.MemberDAO" %>
<%@ page import="dto.Member" %>
<%@ page import="java.sql.SQLException" %>

<%
request.setCharacterEncoding("UTF-8");

String memberId =
    request.getParameter("memberId");

if (memberId == null) {
    memberId = request.getParameter("id");
}

String password =
    request.getParameter("password");

if (memberId == null
        || password == null
        || memberId.isBlank()
        || password.isBlank()) {

    response.sendRedirect(
        request.getContextPath()
        + "/login.jsp?error=empty"
    );

    return;
}

MemberDAO memberDAO = new MemberDAO();

try {

    Member member =
        memberDAO.login(
            memberId.trim(),
            password
        );

    if (member != null) {

        session.setAttribute(
            "loginId",
            member.getMemberId()
        );

        session.setAttribute(
            "userName",
            member.getMemberName()
        );

        response.sendRedirect(
            request.getContextPath()
            + "/welcome.jsp"
        );

    } else {

        response.sendRedirect(
            request.getContextPath()
            + "/login.jsp?error=login"
        );
    }

} catch (SQLException e) {

    e.printStackTrace();

    throw new ServletException(
        "로그인 처리 중 오류가 발생했습니다.",
        e
    );
}
%>