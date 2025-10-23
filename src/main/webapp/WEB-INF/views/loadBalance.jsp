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
<title>Load Balance</title>

<style type="text/css">
.logo
{
	background-image: url("/portal/images/fonepaisa.png");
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
.center{text-align:center;}
.TBC{font-weight:bold;}
.ip_box{border:none;outline:none;border-bottom:1px solid black;text-align:center}
.loader{max-width:100%;position: fixed;z-index:10;display:none}
.error_msg{text-align: center;display:inherit;padding-top:2em}
.center_loader{margin:0 auto;width:50%}
</style>
</head>
<body>
	<div class="logo" style='height:2em;width:12em;margin:0 auto !important'></div>
		<hr class="hr-style">	
		<br>
		<div class="TBC center">
			<span>Virtual account ID</span>
		</div>
		<br>
		<div class="center">
			<span>ZFPINV</span><input type="tel" id="mob_no" placeholder="id" class="ip_box" value='<%=request.getAttribute("acct_no") %>'>
		</div>
		<br><br>
		<div class="TBC center">
			<span>IFSC CODE</span>
		</div>
		<br>
		<div class="center">
			<span><input type="tel" id="mob_no" placeholder="id" class="ip_box" value='IDBL' ><span>
		</div>
		<br><br><br>
		<div class="TBC center">
			<span>Amount To be credited </span>
		</div>
		<br>
		<div class="center">
			<span>&#8377</span><input type="tel" onkeypress="return allowNumeric(event)" id="amt" placeholder="amount" class="ip_box">
		</div>	
		<br>
		<div class="center_loader">
			<img src="/portal/images/Loader_1.gif" id ="Fp-loader" class="loader">		
		</div>
		<br>
		<div>
			<span id="error_msg" class="error_msg"></span> 
		</div>
		<br>
		<div class="TBC center">
			<input type="submit" value="Submit" onclick="addBalance()">
		</div>		
</body>
<script>
var arr=window.location.pathname.split('/');
var path='/'+arr[1];
var mob_no='<%=request.getAttribute("acct_no") %>';
var instn_id = '<%=request.getAttribute("instn_id") %>';
var add_bal_path =path+"/invoice/match/"+'<%=request.getAttribute("instn_id") %>'+"/";
function addBalance(){
		var json_to_be_sent       = Object.create(null);
		var mob_no 				  = document.getElementById("mob_no").value;
		if(mob_no=="" ||mob_no==null ||mob_no.trim==""){
			document.getElementById("error_msg").innerHTML = "id is mandatory";
			return;
		}
		var amt					  = document.getElementById("amt").value;
		if(amt=="" ||amt==null ||amt.trim==""){
			document.getElementById("error_msg").innerHTML = "amount is mandatory";
			return;
		}
		if(amt.split(".").length>1){
			document.getElementById("error_msg").innerHTML = "Invalid amount";
			return;
		}
		json_to_be_sent.mobile_no = mob_no;
		json_to_be_sent.instn_id  = '<%=request.getAttribute("instn_id") %>';
		json_to_be_sent.amount 	  = amt;
		var str_data = JSON.stringify(json_to_be_sent);
		console.log(str_data);
		document.getElementById("Fp-loader").style.display='block';
		xhr = new XMLHttpRequest();
		xhr.open('POST',path+"/load/balanceF");
		xhr.setRequestHeader('Content-Type', 'application/json');
		xhr.onload = function() {
			if (xhr.status === 200) {
				document.getElementById("Fp-loader").style.display='none';
				onSuccess(JSON.parse(xhr.responseText));
			}else{
				document.getElementById("Fp-loader").style.display='none';
				onFailure(JSON.parse(xhr.responseText));
			}
		};
		xhr.send(str_data);		
}

function onSuccess(data){
	if(data.resp_code=="0000"){
		document.getElementById("error_msg").innerHTML = "Fund transfer initiated";
	}else {
		document.getElementById("error_msg").innerHTML = data.resp_msg;
	}
}
function onFailure(data){
	document.getElementById("error_msg").innerHTML 	="Failed to add money into your wallet";
}
function allowNumeric(evt){
	       evt = (evt) ? evt : window.event;
	   var charCode = (evt.which) ? evt.which : evt.keyCode;
	   console.log(charCode);
	   if ((charCode > 31 && (charCode < 48 || charCode > 57))&& charCode!=46) {
	       return false;
	   }
	   return true;
	}
</script>
</html>
