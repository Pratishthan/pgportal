
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>

<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<link rel="stylesheet" type="text/css" href="css/common.css">
<script type="text/javascript" src="js/jquery-1.10.2.js"></script>
</head>
	<form:form commandName="loginForm" method="get" action="${pageContext.request.contextPath}/generatekeypair">
		<span class="ErrorMessage"><form:errors path="error" /></span>
			<table class="tdWithBackColor" border="0" cellpadding="5" cellspacing="10">
			<tbody style="color: threeddarkshadow;">
				<td>${apiKey}</td>
				<td><input type="submit" value="generatekeypair" class="Button3" /></td>
			</tbody>
		</table>
	</form:form>
</html>