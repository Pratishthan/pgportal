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
 $(document).ready(
		    function(){
		        $('input:file').change(
		            function(){
		                if ($(this).val()) {
		                    $('input:submit').attr('disabled',false);
		                } 
		            }
		            );
		    });
 </script>

 <script type="text/javascript" 
                  src="js/abc.js">
 </script>
 <script>
 function ValidateSingleInput(oInput) 
{
	if (oInput.type == "file") 
    {
        var sFileName = oInput.value;
        var sCurExtension=".csv"; 
        if (sFileName.length > 0) 
        {
                if (sFileName.substr(sFileName.length - sCurExtension.length, sCurExtension.length).toLowerCase() == sCurExtension.toLowerCase()) 
                {
                	return true;
                }
                else
                {	
                alert("Invalid file, please upload valid .csv file....");
                oInput.value = "";
                return false;
            	}
        }
    }
}
</script>

</head>
<h1>the file is already exists. Do you want to re-upload?</h1>
<form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/csvfileupload">
	<span class="ErrorMessage"><form:errors path="error" /></span>
	<table class="tdWithBackColor" border="0" cellpadding="5" cellspacing="10">
		<tbody style="color: threeddarkshadow;">
			<tr>
			<td><input type="file" name="multipartFile" onchange="ValidateSingleInput(this);"></td>
			<td><input type="text" name="fileReSubmit" value="true" hidden/></td>
			<td><input type="submit" value="Upload" disabled> Press here to upload .csv the file!</td>
			</tr>
		</tbody>
	</table>
</form>
<br><br>
<form method="post" action="${pageContext.request.contextPath}/branchDetailsDBInsert">
	<span class="ErrorMessage"><form:errors path="error" /></span>
	<table class="tdWithBackColor" border="0" cellpadding="5" cellspacing="10">
		<tbody style="color: threeddarkshadow;">
			<tr>
			<td><input type="submit" value="Process CSV"> Press here to process branch .csv the file!</td>
			</tr>
		</tbody>
	</table>
</form>
</html>