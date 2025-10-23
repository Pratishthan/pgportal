
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>

<div style="position: absolute; top: 50%; width: auto; left: 40%">

	<form:form commandName="loginForm" method="post" action="${pageContext.request.contextPath}/submitLogin">
   	        <span class="ErrorMessage"><form:errors path="error" /></span>
			<table class="tdWithBackColor" border="0" cellpadding="5" cellspacing="10">
			<tbody style="color: threeddarkshadow;">
				<tr>
					<td align="left"><form:label path="userId">User Id </form:label></td>
					<td><form:input path="userId" /> <form:errors path="userId" class="ErrorMessage" /> </td>
				</tr>
				<tr>
					<td align="left"><form:label path="password">Password</form:label></td>
					<td><form:password path="password" /> <form:errors path="password" class="ErrorMessage" /> </td> 
				</tr>
				<tr>
					<td colspan="2" align="right"><input type="submit" value="Login" class="Button1" /></td>
				</tr>
			</tbody>
		</table>
	</form:form>

</div>