<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page isELIgnored="false"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html class="loading">
<title>fonePaisa Portal</title>
<link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon">
<head>
<!-- <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1.0, user-scalable=no"> -->
<script>
window.onload = function () {
         var act = function(){document.forwardPG.submit()};
         window.setTimeout(act, 500 /* timeout in miliseconds */);
  };
</script>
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
</style>
</head>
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
<input type="hidden" name="consumer_ref" value="${input.consumerRef}">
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
</form>
 <div id="form">
	<div class="logo" style='height:2em;width:12em;margin:0 auto !important'></div>
        <hr class="hr-style">
        <div style="margin: 0 auto;width: 100%;text-align:center;font-weight: 600;font-size: 1.1em;margin-top: 4em;">
            Please wait while we forward you to our secure page.
        </div>
		<div class="img" style="">
			<img src="/portal/images/Loader_1.gif" style="max-width:100%;">
		</div>
 </div>
</body>
</html>
