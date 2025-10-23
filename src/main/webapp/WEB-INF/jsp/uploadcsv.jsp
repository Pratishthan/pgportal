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
<script > 
function validateForm(){ 
    var arr=window.location.pathname.split('/');
    var path='/'+arr[1];
    //alert(path);
	var flag="";
		$.ajax({
		   async: false,
		   type : 'post',
	       url  : path+'/csvfilevalidate',
	       dataType: 'text json',
	       complete     :   function(data) {
	           flag=data.responseText;
	       }
	    });
// if file exists		
		if(flag=="true")
		{
			 var r = confirm("The file is already exists.... Do you want to re-upload ??");
			   if (r == true) {
			        flag= true;
			    }
			   else
				{
					flag=false;	   
				}	   
		}
// if file does not exits		
		else
		{
			flag=true;
		}
		alert("returning >> "+flag);
		return flag;
}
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
<script type="text/javascript">
function insertCreditsDb()
{
	var arr=window.location.pathname.split('/');
    var path='/'+arr[1];
    //alert(path);
	$("#dbCreditsInsertStatus").html('processing.....');
	var status="";
	$.ajax({
		   type : 'post',
	       url  : path+'/branchDetailsDBInsert',
	       dataType: 'text json',
	       complete     :   function(data) {
	    	   	status=data.responseText;
	    	   	alert("setting > "+status);
	    	    $("#dbCreditsInsertStatus").html(status);
	       }
	    });		
}
</script>
<script type="text/javascript">
function insertRcecordsDb()
{
	var arr=window.location.pathname.split('/');
    var path='/'+arr[1];
    //alert(path);
	$("#dbRecordsInsertStatus").html('processing.....');
	var status="";
	$.ajax({
		   type : 'post',
	       url  : path+'/insertRcecordsDb',
	       dataType: 'text json',
	       complete     :   function(data) {
	    	   	status=data.responseText;
	    	   	alert("setting > "+status);
	    	    $("#dbRecordsInsertStatus").html(status);
	       }
	    });		
}
</script>
<script type="text/javascript">
function processCredits()
{
	var arr=window.location.pathname.split('/');
    var path='/'+arr[1];
    //alert(path);
	$("#dbCreditsPC").html('processing.....');
	var status="";
	$.ajax({
		   type : 'post',
	       url  : path+'/ProcessCredits',
	       dataType: 'text json',
	       complete     :   function(data) {
	    	   	status=data.responseText;
	    	   	alert(status);
	    	   	$("#dbCreditsPC").html(status);
	       }
	    });
}
</script>
</head>
<h2 align="center">Branch Credits Processing</h2>
<br>
<div class="customBox">
<h4>Step 1 : Select and upload Branch Credits File.</h4>
<form:form commandName="csvFileForm" method="post" enctype="multipart/form-data" onsubmit="return validateForm()" action="${pageContext.request.contextPath}/csvfileupload">
	<span class="ErrorMessage"><form:errors path="error"/></span>
	<span class="SuccessMessage"><form:errors path="success"/></span>
	<table class="tdWithBackColor" border="0" cellpadding="5" cellspacing="10">
		<tbody style="color: threeddarkshadow;">
			<tr>
			<td><input type="file" name="multipartFile" onchange="ValidateSingleInput(this);"></td>
			<td><input type="submit" value="Upload" disabled> Press here to upload .csv the file!</td>
			</tr>
		</tbody>
	</table>
</form:form>
<br><br>
<h4>Step 2 : Upload Credits for processing.</h4>
<div id="dbCreditsInsertStatus" class="SuccessMessage"> </div>
<input type="button" onclick="insertCreditsDb()" value="Credits insert DB"/>
<br>
<br>
<h4>Step 3 : Process credits.</h4>
<div id="dbCreditsPC" class="SuccessMessage"> </div>
<input type="button" onclick="processCredits()" value="Process Credits"/>
<br>
<br>
<h4>Step 4 : Save .csv file to DB.</h4>
<div id="dbRecordsInsertStatus" class="SuccessMessage"> </div>
<input type="button" onclick="insertRcecordsDb()" value="Records insert DB"/>
</div>
</html>