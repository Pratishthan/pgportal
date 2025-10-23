<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="java.util.Collections"%>
<%@ page isELIgnored="false"%>
<!DOCTYPE HTML>
<html>

<head>
    <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1.0, user-scalable=no">
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <meta http-equiv="x-ua-compatible" content="ie=edge">
    <meta HTTP-EQUIV="Pragma" content="no-cache">
    <meta HTTP-EQUIV="Expires" content="-1">
    <title>fonePaisa Payment Failure</title>
    <link href="https://fonts.googleapis.com/css?family=Roboto+Condensed:400,300" rel="stylesheet" type="text/css">
    <link href="https://fonts.googleapis.com/css?family=Source+Sans+Pro" rel="stylesheet">
    <link href="../css/mob.css?v=0.0.0" rel="stylesheet" type="text/css">
    <link href="../css/dp.css?v=0.0.0" rel="stylesheet" type="text/css" media="screen  and (min-width:1024px)">
    <link href="../css/mq.css?v=0.0.0" rel="stylesheet" type="text/css">
</head>

<body>
    <div class="title">
        <span class="title_1">OOPS!</span> <span class="title_2">Your payment didn't go through!</span>
    </div>
    <div class="succ_box">
        <div class="fail_data">
            <div class="failure_reason">
                <span class="FR_text"><%=request.getAttribute("addnl_info") %></span>
            </div>
            <div class="retry_option">
                <!-- <span class="retry_option_text"><a href='<%=request.getAttribute("retry_url") %>'>Click here</a> to re-try </span> -->
            </div>

        </div>
    </div>
	<div id="fonepaisa_content" style="display:none">
	    <div class="footer_msg">
	        <span>fonePaisa app powers mobile recharges, bill payments and more.<a href="https://play.google.com/store/apps/details?id=com.fonepaisa.payer">Click here</a> to check us out</span>
	    </div>
	    <div class="pay_using_text blank_empty">
	        <span class="PUT_1">&nbsp&nbsp You can pay using fone</span>
	        <span class="PUT_2">Paisa </span>
	        <span class="PUT_1">at &nbsp&nbsp</span>
	    </div>
	    <div class="merch_logos">
	        <div class="merch_logos_top">
	            <div class="merch_logo_left">
	                <img src="../merch_logos/1.png">
	            </div>
	            <div class="merch_logo">
	                <img src="../merch_logos/2.png">
	            </div>
	            <div class="merch_logo">
	                <img src="../merch_logos/3.png">
	            </div>
	            <div class="merch_logo_right">
	                <img src="../merch_logos/4.png">
	            </div>
	        </div>
	        <div class="merch_logos_bottom">
	            <div class="merch_logo_left">
	                <img src="../merch_logos/5.png">
	            </div>
	            <div class="merch_logo">
	                <img src="../merch_logos/6.png">
	            </div>
	            <div class="merch_logo">
	                <img src="../merch_logos/7.png">
	            </div>
	            <div class="merch_logo_right">
	                <img src="../merch_logos/8.png">
	            </div>
	            <div class="many_more_text blank_empty">
	                <span class="PUT_1">&nbsp&nbsp and many more to come&nbsp&nbsp</span>
	            </div>
	        </div>
	    </div>
    </div>
    <div id="redirection_tab">
         <span>Redirecting you to <a href="" id="redirect_url">merchants site</a></span>
        <div>
        	<img src="../images/Loader_1.gif" align="middle" style="max-width:100%;">         
        </div>         
    </div>
    <div class="logo_data">
        <div class="logo_img">
            <img src="../images/fplogo.png">
        </div>
        <div class="logo-text">
            <span class="logo_text_span">Kindly contact your merchant in case of any queries.</span>
        </div>
    </div>


</body>
<script>
	if(<%=request.getAttribute("auto_close") %>) {
		setTimeout(function() {
			if(typeof Android !== 'undefined') {
				Android.closeWindow();
			} else {
				window.close();
			}
	    }, 5000);
	}
		
    var redirection_enabled = <%=request.getAttribute("redirection_enabled") %>;
    var redirection_url = '<%=request.getAttribute("redirection_url") %>';
    if (redirection_enabled) {
    	document.getElementById("fonepaisa_content").style.display = "none";
    	document.getElementById("redirection_tab").style.display = "block";
        document.getElementById("redirect_url").href = redirection_url;
        setTimeout(function() {
            document.getElementById("redirect_url").click();
        }, 10000);
    }

    try {
        window.external.cb_pg("success");
    } catch (e) {}
    try {
        JsHandler.cb_pg("success");
    } catch (e) {}

    var msg;
</script>

</html>