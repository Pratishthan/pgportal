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
<link href="https://fonts.googleapis.com/css?family=Roboto+Condensed:400,300" rel="stylesheet" type="text/css">
<title>Banks</title>

<style type="text/css">
body				{font-family:'Roboto Condensed'}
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
.title{font-size:1.3em}
.v_a{display:inline-block;width:90%;text-align: center}
.note{font-size:0.7em}

</style>
</head>
<body>
	<div class="logo" style='height:2em;width:12em;margin:0 auto !important'></div>
		<hr class="hr-style">	
		<br>
		<div class="TBC center">
			<span  class="title">Payment Options to add money</span> 
		</div>
		<br><br>
		<div class="TBC center">
			<span >Via Payment gateway </span> 
			<br><span>(Cards, wallets and net banking)</span>
			<br><br>
			<input type="button" value="Add" onclick="openEasyPay()">
		</div>
		<br>
		<div class="center note">
			<span>*Additional charges applicable </span>
		</div>

		<hr>
		<div class="TBC center" >
			<span>Via virtual account </span> 
			<br><br>
			<span> Choose your bank &nbsp &nbsp <select id="banks_list" >
			</select>
			<br><br>
			<input type="button" value="Add" id="sub_btn" class="sub_btn" onclick="submitdata()">
		</div>
		<br><br>
		<div >
		   <span><a href="" id="go_back_url"></a></span>
		</div>
		<a href="" id="redirect_url"></a>
</body>
<script>
var arr=window.location.pathname.split('/');
var path='/'+arr[1];
var json_data= '<%=request.getAttribute("banks_list")%>';
var mob_no='<%=request.getAttribute("acct_no") %>';
var instn_id = '<%=request.getAttribute("instn_id") %>';
var add_bal_path =path+"/load/balance/"+'<%=request.getAttribute("instn_id") %>'+"/"+'<%=request.getAttribute("acct_no") %>';
var go_back =path+"/invoice/match/"+'<%=request.getAttribute("instn_id") %>'+"/"+'<%=request.getAttribute("acct_no") %>';
window.onload = function(){
	showBanks();
	document.getElementById("redirect_url").href= "https://dakshinadev.fonepaisa.com/portal/fpsecure/1016518";
	document.getElementById("go_back_url").href= go_back;
};
function showBanks(){
	console.log(json_data);
	data_json			= JSON.parse(json_data);
	console.log(data_json);
	banks				= data_json.banks;
	console.log(banks);
	var displayDiv ="";
	var x = document.getElementById("banks_list");
	if(banks!="null"){
		for(var i in banks){
			var option = document.createElement("option");
			option.text = banks[i].name;
			if(banks[i].name =="fonePaisa"){
				option.value = add_bal_path;
			}else{
				option.value = banks[i].url;
			}
			x.add(option);
		}
		
	}
}
function openEasyPay(){
	document.getElementById("redirect_url").click();
}
function submitdata(){
	alert("You will be redirected to third party website and fonepaisa is not responsible for any data loss");
	var url = document.getElementById("banks_list").value;
	window.open(url);
	document.getElementById("go_back_url").click();
	
}
</script>
</html>
