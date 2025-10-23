<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="java.util.Collections"%>
<%@ page isELIgnored="false"%>
<!doctype html>
<html>
<head>

<meta name="viewport"
	content="width=device-width, initial-scale=1, maximum-scale=1" />
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<script src="../app/bower_components/jquery/dist/jquery.js"></script>
<title>Payment Confirmation</title>

<style type="text/css">
.logo
{
	background-image: url("../images/fonepaisa.png");
	background-repeat: no-repeat;
	background-size:contain; 
	margin-left: 36%;
}

    img{max-width:100%;}
    .img{margin: 0 auto; margin-top:3em; width: 14em; height:1em;}
    
    /* Media Queries */
    
    /* Smartphones (portrait) ----------- */
@media only screen and (max-width : 320px) {
/* Styles */
	body{
		font-size:12px;
	}
}

/* iPads (portrait) ----------- */
@media only screen and (min-device-width : 768px) and (max-device-width : 1024px) and (orientation : portrait) {
/* Styles */
	body{
		font-size:25px;
	}
}

/* Blackberry playbook */
@media only screen and (min-device-width : 600px) and (max-device-height : 1024px) and (orientation : portrait) {
/* Styles */
	body{
		font-size:25px;
	}	
}
/* Nexus 7 */
@media only screen and (min-device-width : 600px) and (max-device-height : 760px) and (orientation : portrait) and (-webkit-min-device-pixel-ratio : 2) {
/* Styles */
	body{
		font-size:24px;
	}	
}
/* Nexus 10 */
@media only screen and (min-device-width : 800px) and (max-device-height : 1280px) and (orientation : portrait) and (-webkit-min-device-pixel-ratio : 2) {
/* Styles */
	body{
		font-size:32px;
	}	
}

/* Desktops and laptops ----------- */
@media only screen  and (min-width : 1224px) {
/* Styles */
body{font-size:17px;}
}

/* Large screens ----------- */
@media only screen  and (min-width : 1824px) {
/* Styles */
body{font-size:18px;}
}

@media only screen and (min-device-width: 320px) and (max-device-height: 480px) and (orientation : portrait) and (-webkit-device-pixel-ratio : 2) {
/* Styles */
	body{
		font-size:12px;
	}
}

/* iPhone 5 ----------- */
@media only screen and (min-device-width: 320px) and (max-device-height: 568px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 2){
/* Styles */
	body{
		font-size:14px;
	}
}

/* iPhone 6 ----------- */
@media only screen and (min-device-width: 375px) and (max-device-height: 667px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 2){
/* Styles */
	body{
		font-size:16px;
	}
}

/* iPhone 6+ ----------- */
@media only screen and (min-device-width: 414px) and (max-device-height: 736px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 3){
/* Styles */
	body{
		font-size:18px;
	}
}
/* Nexus 6 ----------- */
@media only screen and (min-device-width: 410px) and (max-device-height: 736px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 3.5){
/* Styles */
	body{
		font-size:18px;
	}
}
/* Nexus 6P ----------- */
@media only screen and (min-device-width: 435px) and (max-device-height: 773px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 3.3){
/* Styles */
	body{
		font-size:19px;
	}
}
/* Samsung Galaxy S3/blackberry z30/ note 2 ----------- */
@media only screen and (min-device-width: 320px) and (max-device-height: 640px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 2){
/* Styles */

	/* using as base */
}

/* Samsung Galaxy S4 / Galaxy Note 3----------- */
@media only screen and (min-device-width: 320px) and (max-device-height: 640px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 3){
/* Styles */
	body{
		font-size:16px;
	}
}
/* Samsung Galaxy S4 / Galaxy Note 3----------- */
@media only screen and (min-device-width: 320px) and (max-device-height: 640px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 4){
/* Styles */
	body{
		font-size:16px;
	}
}

/* Samsung Galaxy Note 4 ----------- */
@media only screen and (min-device-width: 360px) and (max-device-height: 640px) and (orientation : portrait) and (-webkit-device-pixel-ratio: 3){
/* Styles */
	body{
		font-size:16px;
	}
}
</style>
</head>
<body>
	<div class="logo" style='height:2em;width:12em;margin:0 auto !important'></div>
		<hr class="hr-style">
		<div style="margin: 0 auto;width: 42%;font-weight: 600;font-size: 1.1em;margin-top: 4em;">
            Please wait while we inform your merchant.
        </div>
		<div class="img" style="">
			<img src="../images/Loader_1.gif" style="max-width:100%;">
		</div>
		<input type="hidden" id="returnData" value='<%=request.getAttribute("json_data") %>'>
		
</body>
<script type="text/javascript">
window.onload = function(){
	$('#returnData').val(JSON.stringify(${json_data}));
	Android.SuccessPayment(JSON.stringify(${json_data}));
};
</script>

</html>
