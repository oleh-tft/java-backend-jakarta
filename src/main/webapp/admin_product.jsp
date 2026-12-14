<%@page import="net.jujju.webwebwebjava.data.dto.Product"%>
<%@page import="java.util.List"%>
<%@page import="net.jujju.webwebwebjava.data.dto.ProductSection"%>
<%@page import="net.jujju.webwebwebjava.data.models.AdminProductViewModel"%>
<%
    AdminProductViewModel viewModel = (AdminProductViewModel) request.getAttribute("viewModel");
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>

<h2>Product</h2>

<% if (viewModel == null) { %>
<h1 style="color:maroon">Model transfer error</h1>
<% } else { %>

<table>
    <tbody>
        <tr>
            <% List<String> errors = viewModel.getValidationErrors();
                if (errors != null && !errors.isEmpty()) { %>
    <div style="color:maroon; padding: 10px; margin-bottom: 15px;">
        <b>Помилки заповнення форми:</b>
        <ul style="margin: 5px 0 0 0; padding-left: 20px;">
            <% for (String error : errors) {%>
            <li><%= error%></li>
                <% } %>
        </ul>
    </div>
    <% } %>
    <td>
        <h2>Product</h2>
        <form action="product" method="post" enctype="multipart/form-data">
            <label>Виберіть товарну групу:
                <select name="product-section-id">
                    <% for (ProductSection ps : viewModel.getProductSections()) {%>
                    <option value="<%= ps.getId()%>"><%= ps.getTitle()%></option>
                    <% }%>
                </select>
            </label><br/>
            <label>Назва товару:
                <input name="product-title"/>
            </label><br/>
            <label>Опис товару:
                <input name="product-description"/>
            </label><br/>
            <label>Slug товару:
                <input name="product-slug"/>
            </label><br/>
            <label>Ціна товару:
                <input name="product-price" type="number" step="0.01" min="0.01"/>
            </label><br/>
            <label>Кількість на складі:
                <input name="product-stock" type="number" step="1" required/>
            </label><br/>
            <label>Порядок у переліку:
                <input name="product-order" type="number" step="1" required/>
            </label><br/>
            <label>Головне зображення:
                <input name="product-image" type="file"/>
            </label><br/>
            <button>Додати</button>
        </form>
    </td>
    <td></td>
    <td>
        <h2>Product Version</h2>
        <form action="product-version" method="post" enctype="multipart/form-data">
            <label>Виберіть товар:
                <select name="product-id">
                    <% for (Product ps : viewModel.getProducts()) {%>
                    <option value="<%= ps.getId()%>"><%= ps.getTitle()%></option>
                    <% }%>
                </select>
            </label><br/>
            <label>Доповнення до назви товару:
                <input name="product-version-title"/>
            </label><br/>
            <label>Доповнення до опису товару:
                <input name="product-version-description"/>
            </label><br/>
            <label>Доповнення до Slug товару:
                <input name="product-version-slug"/>
            </label><br/>
            <label>Ціна версії товару:
                <input name="product-version-price" type="number" step="0.01" min="0.01"/>
            </label><br/>
            <label>Кількість на складі:
                <input name="product-version-stock" type="number" step="1" required/>
            </label><br/>
            <label>Порядок у переліку:
                <input name="product-version-order" type="number" step="1" required />
            </label><br/>
            <label>Головне зображення:
                <input name="product-version-image" type="file"/>
            </label><br/>
            <button>Додати</button>
        </form>
    </td>
</tr>
</tbody>
</table>

OK: <%= viewModel.getOkMessage()%>
<br/>
Ex: <%= viewModel.getExceptionMessage()%>
<% }%>