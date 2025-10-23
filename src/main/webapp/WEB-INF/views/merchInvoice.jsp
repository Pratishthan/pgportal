<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page isELIgnored="false"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd"
<html>
<head>
<title>fonePaisa Invoice</title>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<meta charset="UTF-8">
<link href='https://fonts.googleapis.com/css?family=Roboto' rel='stylesheet'>
<link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon">

<style type="text/css">
body {
	font-family:'Roboto';
	-webkit-font-smoothing: antialiased;
}

.cardsLogo {
	background-image: url("/portal/images/cards-logo.png");
	background-repeat: no-repeat;
	background-size:contain;
	/*margin-left: 36%;*/
	max-width:290px;
	max-height:49px;
	height:49px;
	width:100%;
}

.roundedCorner {
    border-radius: 15px;
	border: 2px solid #0090c6;
    padding: 10px;
    width: 85%;
	margin-bottom:12px;
}

.invoiceDtls {
	background-color: #f9f9f9;
}

.dataLbl {
	color:#f48220;	/*fonePaisa orange*/
	display:block;
	text-align:left;
	font-size:14px;
	margin-bottom:5px;
}

.dataValue {
	color:#0090c6; /*fonePaisa blue*/
	display:block;
	text-align:left;
	font-size:14px;
	margin-bottom:10px;
}

.dataElem {
	margin-bottom:10px;
}

.description {
	font-size:16px;
	color:#0090c6;
	margin-bottom:5px;
}

.btn {
	font-size:18px;
	width: 30%;
	border-radius: 10px;
    border: 2px solid #f48220;
	padding:5px;
	outline:none;
	cursor:pointer;
}


.payBtn {
	background-color: #f48220;
	color: white;
}

.cancelBtn {
	background-color: transparent;
	color: #f48220;
}

.note {
	color:#0090c6;
	font-size:12px;
	margin-bottom:20px;
}

.fpCopyright {
	margin-top:10px;
	color:#0090c6;
	font-size:12px;
}

hr {
    border-top:1px dotted #0090c6;
	margin-bottom:15px;
}

.merchantName {
	color: #0090c6;
	text-align:left;
	line-height: 1.6;
	font-size:15px;
}

img{max-width:100%;}
.img{margin: 0 auto; margin-top:3em; width: 14em; height:1em;}

/*Media Queries*/
/* Extra small devices (phones, 600px and down) */
@media only screen and (max-width: 600px) {
	body{
		font-size:25px;
	}
	
	.btn {
		width:32% !important;
	}
} 

/* Small devices (portrait tablets and large phones, 600px and up) */
@media only screen and (min-width: 600px) {
	body{
		font-size:25px;
	}
	
	.roundedCorner {
		width:50% !important;
	}
	
	.btn {
		width:15% !important;
	}
} 

/* Medium devices (landscape tablets, 768px and up) */
@media only screen and (min-width: 768px) {
	body{
		font-size:25px;
	}
	
	.roundedCorner {
		width:50% !important;	
	}
	
	.btn {
		width:15% !important;
	}
} 

/* Large devices (laptops/desktops, 992px and up) */
@media only screen and (min-width: 992px) {
	body{
		font-size:25px;
	}

	.merchantName, .description, .dataLbl {
		letter-spacing:1px;
	}
	
	.roundedCorner {
		width:40% !important;	
	}
	
	.btn {
		width:12% !important;
	}
} 

/* Extra large devices (large laptops and desktops, 1200px and up) */
@media only screen and (min-width: 1200px) {
	body{
		font-size:30px;
	}

	.merchantName, .description, .dataLbl {
		letter-spacing:1px;
	}
	
	.roundedCorner {
		width:30% !important;	
	}
	
	.btn {
		width:10% !important;
	}
}
</style>
<script>
	function hashCode(str){
		var hash = 0;
		if (str.length == 0) return hash;
		for (var i = 0; i < str.length; i++) {
			hash = ((hash<<5)-hash)+str.charCodeAt(i);
			hash = hash & hash;
		}
		return hash;
	}
	
	function currencyFormat (num,returnInt) {
		var numVal = parseFloat(num); //To ensure that we have a number value.
		numVal = numVal.toFixed(returnInt === true ? 0 : 2);
		numVal = (numVal.replace(/(\d)(?=(\d{3})(?!\d))/g, "$1,")).replace(/((\d)(?=(\d{2})+(\,)+))/g, "$1,");
		return numVal;
	}
	
	function formatValue(type, value) {
		//Set a default value based on data type if value is empty 
		if(value.trim() === "") {
			if (type === "string") {
				value = "--";
			} else if (type === "amount") {
				value = "0";
			}
		}
		
		if (type === "amount") {
			//Logic to always show the amount value in 2 decimal format with decimal and mantissa separator
			value = currencyFormat(value);
			//Prefixing Rupee symbol to the value
			value = "&#8377; " + value;
		}
		
		return value;
	}
	
	function callPg() {
		var act = function(){document.forwardPG.submit()};
        window.setTimeout(act, 500 /* timeout in miliseconds */);
	}
	
	function callCancel() {
		document.cancelPG.submit();
	}
	function getElemValue(id, dfltVal) {
		var elem = document.getElementById(id)
		if(elem == null) {
			return dfltVal;
		} else {
			return elem.value;
		}
	}
		
	function fetchMerchantLogo(merchId) {
		var imgLoc = 'https://res.cloudinary.com/dffr0nets/image/upload/';
		var env = getElemValue("env","");
		var merImg = hashCode(env + merchId);
		var merImgName = "" + imgLoc + merImg + '.png';
		var imgElem = document.getElementById("merchLogo");
		imgElem.src = merImgName;
	}
	
	function renderDetails(customDataFldId, dtlsDivId) {
		var customData = document.getElementById(customDataFldId).value;
		var dtlsDivId = document.getElementById(dtlsDivId);
		
		var customDataObj = JSON.parse(customData);
		for(var i = 0; i < customDataObj.length; i++) {
			var arrElem = customDataObj[i];
			var key = Object.keys(arrElem)[0];
			var dataObj = arrElem[key];
			var label = dataObj.label;
			var type = dataObj.type;
			var value = formatValue(type, dataObj.value);			
			//console.log("key : " + key + ", label : " + label + ", value : " + value);
			
			var htmlStr = '<div id="custom_' + key + '" class="dataElem">' + 
								'<label id="custom_' + key + 'Lbl" class="dataLbl">' + label + '</label>' +
								'<span id="custom_' + key + 'Val" class="dataValue">' + value + '</span>' +
							'</div>';
			
			dtlsDivId.insertAdjacentHTML('beforeend', htmlStr);
		}
	}
	
	window.onload = function() {
		fetchMerchantLogo('${input.merchantId}');
		renderDetails('custom_data', 'divInvoiceDtls');
	};
	
	function handleMerchImgError() {
		var imgElem = document.getElementById("merchLogo");
		if (imgElem.currentSrc !== "") {
			imgElem.style.visibility='hidden';
			
			var tdMerchLogoElem = document.getElementById("tdMerchLogo");
			tdMerchLogoElem.style.display = "none";
			
			var tdMerchDivSpacingElem = document.getElementById("tdMerchDivSpacing");
			tdMerchDivSpacingElem.style.display = "none";
			
			var tdMerchNameElem = document.getElementById("tdMerchName");
			tdMerchNameElem.width = "100%";
			tdMerchNameElem.style.textAlign  = "center";
		}
	}
	
	function handleMerchImgOnLoad() {
		var imgElem = document.getElementById("merchLogo");
		imgElem.style.visibility='visible';
	}
</script>

</head>
<body>
	<form action="${input.pgUrl}" method="post" name="forwardPG">
		<input type="hidden" name="msg_name" value="request_payment">
		<input type="hidden" name="id" value="${input.id}">
		<input type="hidden" name="merchant_id" value="${input.merchantId}">
		<input type="hidden" name="merchant_display" value="${input.merchantDisplay}">
		<input type="hidden" name="device_id" value="">
		<input type="hidden" name="user_id" value="">
		<input type="hidden" name="fmt_user_id" value="">
		<input type="hidden" name="user_instn_id" value="${input.consumerInstnId}">
		<input type="hidden" name="mobile_no" value="${input.mobileNo}">
		<input type="hidden" name="consumer_ref" value="${not empty input.paymentVo.payerList[0].consumerId ?  input.paymentVo.payerList[0].consumerId: input.consumerRef}">
		<input type="hidden" name="email" value="${input.eMail}" >
		<input type="hidden" name="instn_id" value="${input.paymentVo.instnId}">
		<input type="hidden" name="invoice" value="${input.paymentVo.reference}">
		<input type="hidden" name="invoice_date" value="${input.paymentVo.invoiceDate}" >
		<input type="hidden" name="invoice_upto_date" value="${input.paymentVo.invoiceUptoDate}">
		<input type="hidden" name="invoice_amt" value="${input.paymentVo.invoiceAmt}">
		<input type="hidden" name="discount" value="${input.paymentVo.discount}">
		<input type="hidden" name="discount_code" value="" >
		<input type="hidden" name="discount_reason" value="">
		<input type="hidden" name="fee" value="${input.paymentVo.fee}">
		<input type="hidden"  name="fee_code" value="" >
		<input type="hidden" name="fee_reason" value="" >
		<input type="hidden" name="amount" value="${input.paymentVo.total}">
		<input type="hidden"  name="date" value="${input.paymentVo.date}">
		<input type="hidden"  name="time" value="${input.paymentVo.time}" >
		<input type="hidden"   name="RRN" value="${input.paymentVo.RRN}" >
		<input type="hidden"   name="stan" value="${input.paymentVo.stan}" >
		<input type="hidden" name="note" value="${input.paymentVo.note}" >
		<input type="hidden" name="payment_types" value="${input.paymentTypes}">
		<input type="hidden"  name="callback_url" value="${input.callBackUrl}"  >
		<input type="hidden" name="callback_failure_url" value="${input.callBackFailureUrl}"  >
		<input type="hidden" name="txn_id" value="" >
		<input type="hidden" name="device_type" value="">
		<input type="hidden" name="token" value="">
		<input type="hidden" name="addnl_info" value='${input.addnl_info}'>
		<input type="hidden" name="no_payments" value="0" >
		<input type="hidden" name="payment_type" value="${input.paymentType}" >
		<input type="hidden" name="payment_detail_1" value="${input.paymentDetail.payment_detail_1}" >
		<input type="hidden"  name="payment_detail_2" value="${input.paymentDetail.payment_detail_2}">
		<input type="hidden" name="payment_detail_3" value="${input.paymentDetail.payment_detail_3}">
		<input type="hidden" name="payment_detail_4" value="${input.paymentDetail.payment_detail_4}">
		<input type="hidden" name="payment_detail_5" value="${input.paymentDetail.payment_detail_5}">
		<input type="hidden" name="payment_detail_6" value="${input.paymentDetail.payment_detail_6}">
		<input type="hidden"  name="auth_type_1" value="${input.paymentDetail.auth_detail_1}" >
		<input type="hidden"   name="auth_detail_1" value="" >
		<input type="hidden"   name="auth_type_2" value="${input.paymentDetail.auth_detail_2}" >
		<input type="hidden"   name="auth_detail_2" value="" >
		<input type="hidden"   name="auth_type_3" value="${input.paymentDetail.auth_detail_3}"  >
		<input type="hidden"   name="auth_detail_3" value=""  >
		<input type="hidden"   name="save" value="${input.paymentDetail.save}"  >
		<input type="hidden"   name="store" value=""  >
		<input type="hidden"   name="pay_amt" value="" >
		<input type="hidden"   name="payment_reference" value="${input.paymentVo.paymentReference}">
		<input type="hidden"   name="invoice_detail" value="${input.invoiceDetail}" >
		<input type="hidden"   name="sign" value="${input.msgHash}" >
		<input type="hidden" id="custom_data" name="custom_data" value='${custom_data}' >
	</form>

	<form action="${input.callBackFailureUrl}" method="post" name="cancelPG" id="cancelPG">
		<input type="hidden" name="fee" value="${input.paymentVo.fee}">
		<input type="hidden" name="invoice_amt" value="${input.paymentVo.invoiceAmt}">
		<input type="hidden" name="amount" value="${input.paymentVo.total}">
		<input type="hidden" name="id" value="${input.id}">
		<input type="hidden" name="merchant_id" value="${input.merchantId}">
		<input type="hidden" name="merchant_display" value="${input.merchantDisplay}">
		<input type="hidden" name="invoice" value="${input.paymentVo.reference}">
		<input type="hidden" name="payment_reference" value="${input.paymentVo.paymentReference}">
		<input type="hidden" name="sign" value="${input.msgHash}" >
		<input type="hidden" name="addnl_info" value='User cancelled the request'>
		<input type="hidden" name="payment_types" value="${input.paymentTypes}">
		<input id="error" type="hidden" name="error" value="1123" >
		<input id="status" type="hidden" name="status" value="X" >
		<input id="addnl_detail" type="hidden" name="addnl_detail" value="">
		<input id="error_msg" type="hidden" name="error_msg" value="User cancelled the request" >
	</form>

	<div id="form">
		<center>
			<div id="divMerchDtls" class="roundedCorner">
				<table id="tblMerchDtls" border="0" width="100%" cellspacing="0" style="height:60px" >
					<tr>
						<td id="tdMerchLogo" width="30%" style="text-align:center;">
							<img id="merchLogo" src="" alt=" " onerror="handleMerchImgError();" onload="handleMerchImgOnLoad()" width="60px" height="60px"></img>
						</td>
						<td id="tdMerchDivSpacing" width="5%">&nbsp;
							<input type='hidden' id='env' value='${environment}'>
						</td>
						<td id="tdMerchName" width="65%" class="merchantName">${input.merchantDisplay}</td>
					</tr>
				</table>
			</div>
			<div id="divInvoiceDtls" class="roundedCorner invoiceDtls">
				<div id="divDesc" class="description">Details</div>
				<hr>
			</div>
			<div id="divNote" class="note">Please contact the merchant for any queries.</div>
			<div id="divBtn" style="margin-bottom:15px">
				<input type="button" id="cancel" name="cancel" value="Cancel" onClick="callCancel()" class="btn cancelBtn"></input>
				&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
				<button class="btn payBtn" id="pay" name="pay" value="Pay" onClick="callPg()">
					<span id="payTxt">Pay</span>
				</button>
			</div>
			<div id="divFpCopyright" class="fpCopyright">fonePaisa Payment Solutions Private Limited &copy; 2018</div>
			<div id="divCardsLogo" class="cardsLogo"></div>
		</center>
	</div>
</body>
</html>
