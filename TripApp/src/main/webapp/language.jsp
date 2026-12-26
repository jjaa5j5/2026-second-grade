<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%
    String language =
        request.getParameter("lang");

    if ("en".equals(language)) {

        session.setAttribute(
            "language",
            "en"
        );

    } else {

        session.setAttribute(
            "language",
            "ko"
        );
    }

    response.sendRedirect("welcome.jsp");
    return;
%>