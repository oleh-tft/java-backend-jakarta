<%-- 
    Document   : index
    Created on : 10 вер. 2026 р., 09:39:04
    Author     : Адмін
--%>

<%@page import="java.nio.charset.Charset"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% 
    String viewName = (String) request.getAttribute("servlet");
    if (viewName == null) {
        viewName = "home.jsp";
    } else {
        viewName = viewName.toLowerCase() + ".jsp";
    }
    Charset charset = (Charset)request.getAttribute("charset");
    String charsetName = charset == null ? "undefined" : charset.name();
    
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        <header>
            The header 
            <a href="<%= contextPath %>/privacy">Політика конфіденційності</a>
            <a href="<%= contextPath %>/about">About</a>
            <a href="<%= contextPath %>/gson">Gson</a>
            <a href="<%= contextPath %>/db">DB</a>
            <a href="<%= contextPath %>/admin">Admin</a>
        </header>
        <main>
            <jsp:include page="<%=viewName %>" />
        </main>
        <footer>The footer. Shown in '<%= charsetName %>'. Auth: <%= request.getAttribute("auth") %>   <a href="<%= contextPath %>/privacy">Політика конфіденційності</a></footer>
    </body>
</html>
