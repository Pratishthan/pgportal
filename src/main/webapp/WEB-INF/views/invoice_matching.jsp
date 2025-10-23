<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="java.util.Collections"%>
<%@ page isELIgnored="false"%>
<!doctype html>
<html>
<head>

<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Invoice Match</title>
<link href="https://fonts.googleapis.com/css?family=Roboto+Condensed:400,300" rel="stylesheet" type="text/css">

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
.inline{
	display: inline;
}


.header{

}
.title{display:inline-block;width:45%;text-align: left}
.title_h{width:100%;text-align: center;font-weight:bold;}
.title_b{width:100%;text-align: center;font-weight:bold;font-size:1.3em}
.pend_amt{display:inline-block;width:45%;text-align: right}
.inv_id{display:inline-block;width:32%;text-align: center}
.inv_amt{display:inline-block;width:32%;text-align: center}
.inv_CB{display:inline-block;width:30%;text-align: center}
.inv_id_b{display:inline-block;width:32%;text-align: center;font-weight:bold;}
.inv_amt_b{display:inline-block;width:32%;text-align: center;font-weight:bold;}
.inv_CB_b{display:inline-block;width:30%;text-align: center;font-weight:bold;}
.inv_data{width:100%;height:2em;}
.pend_inv{margin-top:2em;}
.sub_btn{margin-left:4em}
.error_msg{text-align: center;display:inherit;padding-top:2em}
.loader{max-width:100%;position: fixed;z-index:10;display:none}
.center{margin:0 auto;width:50%}
.ip_box{border:none;outline:none;border-bottom:1px solid black;text-align:center;width:65%}
.add_balance{display:inline-block;width:90%;text-align: right}
</style>
</head>
<body>
	<div class="logo" style='height:2em;width:12em;margin:0 auto !important'></div>
		<hr class="hr-style">
		<div class="title_b">Invoice Recon. System</div>
		<hr>
		<div class="header">
			<span id="pend_bal" class="title"><%=request.getAttribute("date") %></span> 
			<span id="pend_amt" class="pend_amt"><%=request.getAttribute("acct_no") %></span> 
		</div>
		<br>
		<div class="header">
			<span id="pend_bal" class="title">Balance</span> 
			<span id="pend_amt" class="pend_amt">&#8377 <%=request.getAttribute("wallet_bal") %></span> 
			<br>
			<span class="add_balance"><a href="" id="href_path_load">Add balance</a></span>
		</div>
		<br><br>
		<div class="title_h">Open Invoices for</div>
		<div class="title_h"><%=request.getAttribute("instn_id") %></div>
		<div class="pend_inv"  id="pend_inv">
		</div>
		<br>
		<div>
			<span id="sum" class="sum"></span> 
		</div>
		<div class="center">
			<img src="/portal/images/Loader_1.gif" id ="Fp-loader" class="loader">		
		</div>
		<div>
			<span id="error_msg" class="error_msg"></span> 
		</div>
		<div class="center">
			<input type="button" value="Pay" id="sub_btn" class="sub_btn" onclick="submitdata()">
	   </div>
		
</body>
<script type="text/javascript">
var balance = '<%=request.getAttribute("wallet_bal") %>';
var json_data= '<%=request.getAttribute("pend_inv")%>';
var mob_no='<%=request.getAttribute("acct_no") %>';
var instn_id = '<%=request.getAttribute("instn_id") %>';
var pend_invoices 	= Object.create(null);
var data_json  		= Object.create(null);
var size =0;
var arr=window.location.pathname.split('/');
var path='/'+arr[1];
window.onload = function(){
	displayInvoices('<%=request.getAttribute("pend_inv")%>');
	document.getElementById("href_path_load").href=path+"/show/banks_list/"+'<%=request.getAttribute("instn_id") %>'+"/"+'<%=request.getAttribute("acct_no") %>';
};
function displayInvoices(data){
	console.log(data);
	data_json			= JSON.parse(data);
	pend_invoices		= data_json.pend_invoices;
	
	var displayDiv ="";
	if(pend_invoices=="null"){
		displayDiv +="<div class='no_data'>No pending invoices for this account</div>";
		 document.getElementById('sub_btn').style.visibility = 'hidden';
	}
	else{
		  displayDiv+="<div class='inv_data' id='inv_"+i+"'>";
		  displayDiv+="<span class='inv_id_b'>"+"Invoice ID"+"</span>";
		  displayDiv+="<span class='inv_amt_b'>"+"Amount(&#8377)"+"</span>";
		  displayDiv+="<span class='inv_amt_b'>"+"Select"+"</span>";
		  displayDiv+="</div>";		
		for(var i in pend_invoices){
		  displayDiv+="<div class='inv_data' id='inv_"+i+"'>";
		  displayDiv+="<span class='inv_id'>"+pend_invoices[i].invoice_id+"</span>";
		  displayDiv+="<span class='inv_amt' id='inv_amt_"+i+"'><input type='tel' class='ip_box' id='inv_amt_e_"+i+"' onkeypress='return allowNumeric(event)' value='"+pend_invoices[i].amount+"'></span>";
		  displayDiv+="<input class='inv_CB' onclick='recalculateSum()' id='inv_CB_"+i+"' type='checkbox'>";
		  displayDiv+="</div>";
		}
		size = Object.keys(pend_invoices).length
	}
	document.getElementById("pend_inv").innerHTML = displayDiv;
}

function recalculateSum(submit_btn){
	  document.getElementById("error_msg").innerHTML = "";
	var sum =0;
	var pend_balance = ((Math.round(parseFloat(balance))*100)/100);
	var json_to_be_sent = Object.create(null);
	var json_array = [];
	var j=0;
	for(var i=0;i<size;i++){
		if(document.getElementById("inv_CB_"+i).checked==true){
			var val_fetched = document.getElementById("inv_amt_e_"+i).value;
			console.log(val_fetched);
			var val_fetched_amt = ((Math.round(parseFloat(val_fetched))*100)/100);
			sum+=val_fetched_amt;
			var json_obj  = pend_invoices[i];
			if(json_obj.amount < val_fetched_amt){
				document.getElementById("sum").innerHTML = "Invoice "+json_obj.invoice_id+" amount to be settled is more than the pending invoice amount";
				return false;
			}
			if(submit_btn){
				if(json_obj.amount > val_fetched_amt){
					json_obj.partial_flag  	=  "Y";
					json_obj.partial_amt 	= val_fetched_amt;
				}else{
					json_obj.partial_flag  		=  "N";
					json_obj.partial_amt 	=  0 ;
				}
				json_array[j++]=pend_invoices[i];
			}
		}
	}
	if(sum==0 && submit_btn){
		  document.getElementById("error_msg").innerHTML = "Please select an invoice to proceed";
		  return false;
	 }	
	if(sum>0){
		document.getElementById("sum").innerHTML = "Selected invoice(s) total : &#8377 "+ sum;
	}else{
		document.getElementById("sum").innerHTML = "";
	}
	
	if(sum>pend_balance){
		  document.getElementById("error_msg").innerHTML = "Insufficient balance.Please add money to the wallet using your Virtual Account";
		  return false;
	 }
	if(submit_btn){
		json_to_be_sent.balance= balance;
		json_to_be_sent.mobile_no = mob_no;
		json_to_be_sent.sum_matched = sum;
		json_to_be_sent.instn_id = instn_id;
		json_to_be_sent.invoices_to_be_matched = json_array;
		var json_str = JSON.stringify(json_to_be_sent);
		console.log("json to be sent "+json_str);
		return json_str;
	}
} 
function submitdata(){
	var sum_check = recalculateSum(true);
	console.log(sum_check);
	if(sum_check){
		document.getElementById("Fp-loader").style.display='block';
		xhr = new XMLHttpRequest();
		xhr.open('POST',path+"/match/invoices");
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
		xhr.send(sum_check);		
	}
}


function onSuccess(data){
	if(data.resp_code=="0000"){
		document.getElementById("error_msg").innerHTML = "Invoice(s) have been successfully paid. ";
		document.getElementById("sub_btn").disabled = true;
		for(var i=0;i<size;i++){
			document.getElementById("inv_CB_"+i).disabled = true;
		}
	}else{
		document.getElementById("error_msg").innerHTML = data.resp_msg;
	}
}
function onFailure(data){
	document.getElementById("error_msg").innerHTML 	="Failed to satisfy invoices. Please check your connection and try again";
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
