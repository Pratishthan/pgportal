<%@ taglib uri="http://tiles.apache.org/tags-tiles" prefix="tiles"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<link rel="stylesheet" type="text/css" href="css/common.css">
<title><tiles:insertAttribute name="title" ignore="true" /></title>
</head>
<body bgcolor="#CCE0FF">
	<!-- <div class="contentDiv"> -->
	<table width="100%">
		<tr>
			<td colspan="2"><tiles:insertAttribute name="header" /></td>
		</tr>
		<tr>
			<td colspan="2"><tiles:insertAttribute name="breadcrumb" /></td>
		</tr>
		<tr>
			<td width="15%" nowrap="nowrap" align="left"><tiles:insertAttribute name="menu" /></td>
			<td width="75%" align="left"><tiles:insertAttribute name="body" /></td>
		</tr>
		<tr>
			<td colspan="2"><tiles:insertAttribute name="footer" /></td>
		</tr>
	</table>
	<!-- </div> -->
</body>
</html>