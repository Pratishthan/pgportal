<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page import = "java.io.*,java.util.*" %>
<%@ page isELIgnored="false"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

<html class="loading">

<head>

<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">

<title>fonePaisa Payment Failure Intimation</title>
<script>
window.onload = function () {
     var act = function(){document.confirmDetails.submit()};
     window.setTimeout(act, 500 /* timeout in miliseconds */);
};
</script>
<link rel="stylesheet" href="../css/Desktop_pg.css">
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1.0, user-scalable=no">
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<style>
    img{max-width:100%;}
    .img{margin: 0 auto; margin-top:3em; width: 30em; height:1em; text-align:center;}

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
<form name="confirmDetails" method="post" id="successRedirect"
            action="${input.callback_url}" target='_parent'>
            <input id="amount" type="hidden" name="amount"
                value="${input.amount}">
                <input id="id" type="hidden" name="id"
                value="${input.id}">
            <input id="merchant_id" type="hidden" name="merchant_id"
                value="${input.merchant_id}">
            <input id="merchant_display" type="hidden" name="merchant_display"
                value="${input.merchant_display}">
            <input id="addnl_detail" type="hidden" name="addnl_detail"
                value="${fn:escapeXml(input.addnl_info)}">
            <input id="invoice" type="hidden" name="invoice_id"
                value="${input.invoice_id}"> <input
                id="payment_reference" type="hidden" name="payment_reference"
                value="${input.payment_reference}">
            <input
                id="si_token" type="hidden" name="si_token"
                value="${input.si_token}">
            <input
                id="payment_detail" type="hidden" name="payment_detail"
                value="${input.payment_detail}">
            <input
                id="payment_type" type="hidden" name="payment_type"
                value="${input.payment_type}">
            <input
                id="payment_date" type="hidden" name="payment_date"
                value="${input.payment_date}">
            <input
                id="error" type="hidden" name="error"
                value="${input.error}">
            <input
                id="error_msg" type="hidden" name="error_msg"
                value="${input.error_msg}">
            <input id="sign"
                type="hidden" name="sign" value="${input.sign}"> <input
                id="status" type="hidden" name="status" value="${input.status}">
                <input type="submit" style="display: none" />
        </form>
</body>

</html>