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
<form:form commandName="fileForm" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/fileupload">
	<span class="ErrorMessage" ><form:errors path="error" /></span>
	<div ></div>
	<table class="tdWithBackColor" border="0" cellpadding="5" cellspacing="10">
		<tbody style="color: threeddarkshadow;">
			<tr>
			<td><input type="file" name="multipartFile"></td>
			<td><input type="submit" value="Upload" > Press here to upload the file!</td>
			</tr>
		</tbody>
	</table>
</form:form>
</html>