
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>

<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<link rel="stylesheet" type="text/css" href="css/common.css">
<script type="text/javascript" src="js/jquery-1.10.2.js"></script>
<script type="text/javascript">
	function doSubmit(param) {
		if(param == 'home'){
			document.breadcrumb.method="post";
			document.breadcrumb.action= "${pageContext.request.contextPath}/home";
		}
		if(param == 'logout'){
			document.breadcrumb.method="get";
			document.breadcrumb.action= "${pageContext.request.contextPath}/logout";
		}
		
	}
</script>
</head>
<body>
	<form name="breadcrumb">
		<table width="100%">
			<tbody style="color: teal;">
				<tr>
					<td align="right">
						<input type="submit" value="Home" onclick="doSubmit('home')" class="Button2" /> 
						<input type="submit" value="Logout" onclick="doSubmit('logout')" class="Button2" /></td>
				</tr>
			</tbody>
		</table>
	</form>
</body>
</html>