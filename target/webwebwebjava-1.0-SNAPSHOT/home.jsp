<%-- 
    Document   : home
    Created on : 10 вер. 2026 р., 11:33:35
    Author     : Адмін
--%>

<%@page import="net.jujju.webwebwebjava.data.dto.UserAccess"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String str = "The String " + request.getAttribute("hash");
    String time10 = "Time 10 digits: " + request.getAttribute("time10");
    String time13 = "Time 13 digits: " + request.getAttribute("time13");
    int x = 10;
    UserAccess authUser = (UserAccess) request.getAttribute("auth");
%>
<h1>Hello World!2</h1>
<% if (authUser != null) { %>
    <div>
        <h4>Звіт про авторизацію</h4>
        <p>
            <b>ID користувача:</b> <%= authUser.getUserId() %><br/>
            <b>Ім'я:</b> <%= authUser.getName()%>
        </p>
    </div>
<% } %>
<p>
    <%= str%>
    <br/>
    <%= time10%>
    <br/>
    <%= time13%>
    <br/>
    <%= x + 2%>
</p>
<p>
    <% if (x % 2 == 0) {%>
    <b>Number <%= x%> is even</b>
    <% } else {%>
    <i>Number <%= x%> is odd</i>
    <% } %>
</p>
<ul>
    <% for (int i = 0; i < 10; i++) { %>
    <% if (i == 0) {%>
    <li><u>Number <%=i%> never odd or even</u></li>
            <% } else if (i % 2 == 0) {%>
    <li><b>Number <%=i%> is even</b></li>
        <% } else {%>
    <li><i>Number <%=i%> is odd</i></li>
        <% } %>
        <% }%>
</ul>
<jsp:include page="fragment1.jsp" />
<jsp:include page="WEB-INF/fragment2.jsp">
    <jsp:param name="str" value="<%=str%>"/>
</jsp:include>

<p>
    Контроль проходження сервлету: <%= request.getAttribute("servlet")%>
</p>
