<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8" />
    <title>Contacts</title>
    <style>table{border-collapse:collapse}td,th{border:1px solid #ccc;padding:8px}</style>
</head>
<body>
<h1>Contact Manager</h1>

<form action="${pageContext.request.contextPath}/contacts" method="get">
    <input type="text" name="search" placeholder="Search contacts..." value="${param.search}" />
    <button type="submit">Search</button>
</form>

<h2>Add Contact</h2>
<form action="${pageContext.request.contextPath}/contacts" method="post">
    <div>
        <label>Name: <input type="text" name="name" /></label>
        <c:if test="${not empty errors['name']}"><span style="color:red">${errors['name']}</span></c:if>
    </div>
    <div>
        <label>Email: <input type="email" name="email" /></label>
        <c:if test="${not empty errors['email']}"><span style="color:red">${errors['email']}</span></c:if>
    </div>
    <div>
        <label>Phone: <input type="text" name="phone" /></label>
    </div>
    <button type="submit">Add</button>
</form>

<h2>Contacts</h2>
<c:if test="${not empty error}"><div style="color:red">${error}</div></c:if>
<table>
    <thead>
    <tr><th>Name</th><th>Email</th><th>Phone</th><th>Created</th></tr>
    </thead>
    <tbody>
    <c:forEach var="c" items="${contacts}">
        <tr>
            <td>${c.name}</td>
            <td>${c.email}</td>
            <td>${c.phone}</td>
            <td>${c.createdAt}</td>
        </tr>
    </c:forEach>
    </tbody>
</table>

</body>
</html>
