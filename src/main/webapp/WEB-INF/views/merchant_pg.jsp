<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page isELIgnored="false"%>
<!DOCTYPE HTML>
<html>

<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1.0, user-scalable=no">
    <script src="../app/bower_components/jquery/dist/jquery.js"></script>
    <title>fonePaisa</title>
    <link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon">
    <style type="text/css">
        input[type=number]::-webkit-inner-spin-button,
        input[type=number]::-webkit-outer-spin-button {
            -webkit-appearance: none;
            margin: 0;
        }

        .payment_header {
            font-weight: bold;
            margin-left: 4%;
        }

        .loader {
            position: fixed;
            margin: 0px auto;
            width: 100px;
            height: 100px;
            zoom: 1;
            left: 46%;
            top: 40%;
            z-index: 10;
        }

        .circular {
            animation: rotate 2s linear infinite;
            height: 100px;
            position: relative;
            width: 100px;
        }


        .path {
            stroke: gray;
            stroke-dasharray: 1, 200;
            stroke-dashoffset: 0;
            animation: dash 1.5s ease-in-out infinite, color 3s ease-in-out infinite;
            stroke-linecap: afar;
        }

        @keyframes rotate {
            100% {
                transform: rotate(360deg);
            }
        }

        @keyframes dash {
            0% {
                stroke-dasharray: 1, 200;
                stroke-dashoffset: 0;
            }
            50% {
                stroke-dasharray: 89, 200;
                stroke-dashoffset: -35;
            }
            100% {
                stroke-dasharray: 89, 200;
                stroke-dashoffset: -124;
            }
        }

        @-webkit-keyframes color {
            100%,
            0% {
                stroke: #EB6E00;
            }
            90% {
                stroke: #0092C8;
            }
        }

        @keyframes color {
            100%,
            0% {
                stroke: #EB6E00;
            }
            90% {
                stroke: #0092C8;
            }
        }

        .form-style-7 {
            max-width: 978px;
            margin: 0px auto;
            background: #dcdcdc;
            border-radius: 2px;
            padding: 0px;
            font-family: Verdana, sans-serif;
        }

        .form-style-7 h1 {
            display: block;
            text-align: center;
            padding: 0;
            margin: 0px 0px 20px 0px;
            color: #5C5C5C;
            font-size: x-large;
        }

        .form-style-7 ul {
            list-style: none;
            padding: 0;
            margin: 0;
        }

        .form-style-7 li {
            display: block;
            padding: 9px;
            border: 1px solid #DDDDDD;
            margin-bottom: 30px;
            border-radius: 3px;
            max-width: 700px;
            min-width: 200px;
            margin: 0.6em auto;
        }

        .form-style-7 li:last-child {}

        .form-style-7 li>label {
            display: block;
            position: absolute;
            float: left;
            margin-top: -19px;
            background: #FFFFFF;
            height: 14px;
            padding: 2px 5px 2px 5px;
            color: #B9B9B9;
            font-size: 12px;
            overflow: hidden;
            font-family: Verdana, sans-serif;
        }

        .form-style-7 input[type="text"],
        .form-style-7 input[type="date"],
        .form-style-7 input[type="datetime"],
        .form-style-7 input[type="email"],
        .form-style-7 input[type="number"],
        .form-style-7 input[type="search"],
        .form-style-7 input[type="time"],
        .form-style-7 input[type="url"],
        .form-style-7 input[type="tel"],
        .form-style-7 input[type="password"],
        .form-style-7 textarea,
        .form-style-7 select {
            box-sizing: border-box;
            -webkit-box-sizing: border-box;
            -moz-box-sizing: border-box;
            width: 100%;
            display: block;
            outline: none;
            border: none;
            height: 25px;
            line-height: 25px;
            font-size: 16px;
            padding: 0;
            font-family: Verdana, sans-serif;
        }

        .form-style-7 input[type="text"]:focus,
        .form-style-7 input[type="date"]:focus,
        .form-style-7 input[type="datetime"]:focus,
        .form-style-7 input[type="email"]:focus,
        .form-style-7 input[type="number"]:focus,
        .form-style-7 input[type="search"]:focus,
        .form-style-7 input[type="time"]:focus,
        .form-style-7 input[type="url"]:focus,
        .form-style-7 input[type="password"]:focus,
        .form-style-7 textarea:focus,
        .form-style-7 select:focus {}

        .form-style-7 li>span {
            background: #F3F3F3;
            display: block;
            padding: 3px;
            margin: 0 -9px -9px -9px;
            text-align: center;
            color: #C0C0C0;
            font-family: Verdana, sans-serif;
            font-size: 11px;
        }

        .form-style-7 textarea {
            resize: none;
        }

        .form-style-7 input[type="submit"],
        .form-style-7 input[type="button"] {
            background: #0092C8;
            border: none;
            padding: 10px 20px 10px 20px;
            border-radius: 3px;
            color: white;
        }

        /*.form-style-7 input[type="submit"]:hover,
        .form-style-7 input[type="button"]:hover {
            background: #0092C8;
            color: white;
        }*/

        .header-div {
            height: 2em;
            background: #EB6E00;
            max-width: 978px;
            margin: 0.6em auto;
            padding: 0em 1em;
            line-height: 1em;
            color: white;
            font-size: 1.3em;
            border-top: 24px solid transparent;
            border-left: 15px solid white;
            border-right: 15px solid white;
            border-bottom: 24px solid transparent;
            height: 0;
        }

        .pull-right {
            float: right !important;
        }

        .header-margin {
            margin-top: -0.5em;
        }

        .top-header {
            margin: 0 auto;
            background: white;
        }

        .numberCircle {
            border-radius: 50%;
            behavior: url(PIE.htc);
            /* remove if you don't care about IE8 */
            width: 1em;
            height: 1em;
            padding: 8px;

            background: #fff;
            border: 2px solid #666;
            color: #666;
            text-align: center;
            display: inline-block;
            font: 20px Arial, sans-serif;
        }

        .steps {
            width: 33%;
            display: inline-block;
        }

        @media only screen and (max-width: 600px) {
            .steps {
                width: 20%;
                display: inline-block;
			}
			
			.dataElem {
				margin-left: 10px !important;
				margin-right: 10px !important;
			}
		}

        @media only screen and (max-width: 400px) {
            .steps {
				width: 5%;
				display: inline-block;
			}
			
			.dataElem {
				margin-left: 10px !important;
				margin-right: 10px !important;
			}
		}

        .hide-div {
            color: white;
            float: right;
            font-size: 2em;
            margin-top: -0.5em;
            cursor: pointer;
        }

        iframe {
            width: 100%;
            border: 0;
            height: 600px;
        }

        .video-container {
            position: relative;
            padding-bottom: 56.25%;
            height: 0;
            text-align: center;
        }

        span.xyz:before {
            content: "\2713 ";
        }

        span.xyz:after {
            content: ' ';
            position: absolute;
            width: 0;
            height: 0;
            left: 0;
            top: 100%;
            border-width: 6px 0 0 7px;
            border-style: solid;
            border-color: #666 #666 transparent transparent;
        }

        span.xyz {
            display: inline-block;
            zoom: 1;
            position: relative;
            width: 1%;
            padding: 6px 15px 6px 12px;
            margin: 0 10px 10px -12px;
            color: #fff;
            background-color: #b9c2b6;
        }

        .heading-bar {
            position: relative;
            width: 98.6%;
            font-size: 18px;
            padding: 0px 4px 0px 25px;
            margin: 0 10px 10px -8px;
            background-color: #b9c2b6;
        }

        .heading-bar:before {
            content: ' ';
            position: absolute;
            width: 0;
            height: 0;
            right: 0;
            top: 100%;
            border-width: 5px 7px 2px 0;
            border-style: solid;
            border-color: #666 transparent transparent #666;
        }

        .heading-bar:after {
            content: ' ';
            position: absolute;
            width: 0;
            height: 0;
            left: 0;
            top: 100%;
            border-width: 6px 1px 0 6px;
            border-style: solid;
            border-color: #666 #666 transparent transparent;
        }

        .fk-inline-block {
            display: inline-block;
            zoom: 1;
            letter-spacing: normal;
            word-spacing: normal;
            vertical-align: top;
            text-rendering: auto;
        }

        h2 {
            font-size: 1em;
            font-weight: 100;
        }

        .focused {
            box-shadow: 0 5px 15px #f1f1f1;
        }

        .focused .xyz,
        .pending .xyz {
            display: none;
        }

        .pending .title {
            padding-left: 20px;
        }

        .payment-summary {
            height: 175px
        }

        .customer-details {
			/*min-height: 280px;*/
            padding: 0 1%
        }

        .payment-gateway {
            height: 600px;
        }

        .pending .payment-summary,
        .done .payment-summary,
        .pending .customer-details,
        .done .customer-details,
        .pending .payment-gateway,
        .done .payment-gateway,
        .pending .preview-details,
        .done .preview-details
		{
            display: none
        }

        .focused .done-btn,
        .pending .done-btn {
            display: none
        }

        .pending,
        .done,
        .focused {
            background: white;
            margin-bottom: 14px;
        }

        .done-btn {
            margin: 6px 17px 5px 11px;
            padding: 5px 7px 5px 7px !important;
			font-weight: bold;
        }

        .focused-btn {
		font-weight: bold;
		margin: 6px 17px 5px 11px;
        }

        input[type="number"].rupee {
            background-image: url(../app/assets/img/rupee.png);
            padding: 0px;
            margin-top: 2px;
            background-position: 1px;
            padding-left: 20px;
            background-size: 13px 19px;
            background-repeat: no-repeat;
        }

        .error {
            color: red;
            text-align: center;
        }

        #merDetDv {
            height: 100%;
            margin: 0 auto
        }

        #merLogo {
            width: 30%;
            margin: 1% 0% 0% 0%;
            background-repeat: no-repeat;
            background-size: contain;
            height: 100%;
            display: inline-block
        }

        #merName {
            float: right;
            display: inline-block;
            margin: 3% 0% 0% 0%;
            font-family: Verdana, sans-serif;
            font-weight: bold
        }
		.a_href{
			color : blue;
			
		}
		
    #popup {
		min-height: 200px;
        height: 100%;
        overflow: hidden;
        z-index: 100;
		position:absolute;
		width:100%;
		top:0;
		bottom:0;
		left:0;
		right:0;
		font-family: Verdana, sans-serif;
		font-size: 0.8em;
	}
	.tooltiptext {
		overflow-x :auto;
		height: 40%;
        visibility: visible;
        width: 82%;
        min-height:40%;
        background-color: #fff;
        color: black;
        border-radius: 6px;
        padding: 7% 2%;
        position: fixed;
        top: 10%;
        right: 0;
        left: 0;
        margin-left: auto;
        margin-right: auto;
        z-index: 10;
        border: 2px solid #c5c5c5;
        -webkit-box-shadow: 5px 0px 10px rgba(0, 0, 0, 0.2), -5px 0px 10px rgba(0, 0, 0, 0.2);
        -moz-box-shadow: 5px 0px 10px rgba(0, 0, 0, 0.2), -5px 0px 10px rgba(0, 0, 0, 0.2);
        box-shadow: 5px 0px 10px rgba(0, 0, 0, 0.2), -5px 0px 10px rgba(0, 0, 0, 0.2)
    }
	
	.clearfix:after {
        clear: both;
        content: ".";
        display: block;
        height: 0;
        line-height: 0;
        visibility: hidden
    }

	#tac_details_div {
		background-color: #0090c6; /*fonePaisa blue*/
		color: white;
		width: 90%;
		position: absolute;
        top: 0%;
        left: 0%;
        padding: 2% 5%;
        border-top-right-radius: 6px;
        border-top-left-radius: 6px;
    }
	.iln {
        display: inline-block
    }

    .lft {
        float: left
    }

    .rit {
        float: right
    }

    #tac_details_desc {
		font-weight: bold;
    }

    #tac_details_amount {
        margin-top: 15%;
    }
	#tac_dtls{width:90%;padding-top:15px}
	#t_and_c_div{text-align:center}
	.pointer {cursor: pointer;}
	.pr_left{
		float 	   : left;
		text-align : right;
		width      : 49% ;
		font-weight: 800;
	} 
	.pr_right {
		float 	   : right;
		text-align : left;
		width      : 49% ;
	}
	.pr_data{
		margin     : 0 auto;
		width      : 80% ;
	}
	
	.dataLbl {
		/*color:#f48220;*/	/*fonePaisa orange*/
		display:block;
		text-align:left;
		font-size:0.9em;
		margin-bottom:5px;
		font-weight: bold;
	}

	.dataValue {
		/*color:#0090c6;*/ /*fonePaisa blue*/
		display:block;
		text-align:left;
		font-size:0.9em;
		margin-bottom:10px;
	}

	.dataElem {
		display: block;
		padding: 1px;
		margin-bottom: 30px;
		max-width: 700px;
		min-width: 200px;
		margin: 0.1em auto;
	}
	
	.preview-details:after{
		content:'';
		clear: both;
		display:block;
	}
	
	.customer-details:after{
		content:'';
		clear: both;
		display:block;
	}
	
	.termsConditions {
		font-size:0.9em;
	}
    </style>
</head>

<body style="background:#f1f1f1;margin:0">
						
	<div id="popup" style="display:none" onclick="closePopUpE(event)">
		<span class='tooltiptext' id='tooltip'>
			<div class="clearfix" id="tac_details_div">
			  <div class="iln lft" id='tac_details_desc'>Terms &amp; Conditions</div>
			  <div class="iln rit pointer" onclick="closePopUp()">x</div>
			</div>
			<div id='tac_dtls'>
				
			</div>
		</span>
	</div>
	<div id="main_div">
		<div class="top-header">
			<div style="padding: 0.3em;margin: 0 auto;max-width:977px;height:5em">
				<div id="merDetDv">
					<div id="merLogo"></div>
					<div id="merName">${input.merch_name}</div>
				</div>
			</div>
			<hr class="main-header-hr">
		</div>
		<div style="margin:0 10px">
			<div class="form-style-7">
				<ul>
					<div>
						<form id="myForm" target="my_iframe" method="post">
							<div class="focused">
								<div class="" style=";padding-top: 16px;">
									<div class="none heading-bar">
										<h2 class="fk-inline-block title"><span>Payments For : </span> <span id="title_desc"></span></h2>
									</div>
								</div>
							</div>
							<div class="focused" id="first">
								<div class="" style=";">
									<div class="none heading-bar">
										<span class="xyz"></span>
										<h2 class="fk-inline-block title"><span>About You</span></h2>
										<input type="button" class="pull-right done-btn" onclick="focusThis('#first')" value="Edit" />
									</div>
								</div>
								<div class="customer-details">
									<div id="customer_dtls_dyn">
									</div>
									<p class="error" id="ayou_error"></p>
									<div style="text-align:center;float: right;">
										<input type="button" value="Next" onclick="checkdata('ayou')" class="focused-btn" />
									</div>
								</div>
							</div>
							<div class="pending" id="second" style="">
								<div class="none">
									<span class="xyz"></span>
									<h2 class="fk-inline-block title"><span>Payment Details</span> </h2>
									<input type="button" class="pull-right done-btn" onclick="focusThis('#second')" value="Review" />
								</div>
								<div class="payment-summary">
									<div id="Order_dtls">
									</div>
									<p class="error" id="order_error"></p>									
									<div style="text-align:center;float: right;">
										<input type="button" value="Next" onclick="checkdata('order')" class="focused-btn" />
									</div>
								</div>
							</div>
							<div id="preview_sec" style="display:none">
								<div class="pending" id="preview" style="">
									<div class="none">
										<span class="xyz"></span>
										<h2 class="fk-inline-block title"><span>Preview</span></h2>
										<input type="button" class="pull-right done-btn" onclick="focusThis('#preview')" value="Edit" />
									</div>
									<div class="preview-details">
										<div id="preview_data">
										</div>
										<div id="t_and_c_div" class="termsConditions" style="display:none">
											<br>
											<input type="checkbox" id="t_and_c_flag"/>  I agree to the <span class="a_href pointer" onclick="showPopUp()">Terms and Conditions</span>
										</div>
										<p class="error" id="preview_error"></p>
										<div style="text-align:center;float: right;">
											<input type="button" value="Next" onclick="checkdata('preview')" class="focused-btn" />
										</div>
									</div>
								</div>
							</div>
							<div style="display:none">
								<input type="hidden" value="${input.orig_entity}" name="id"><br>
								<input type="hidden" value="${input.merch_id}" name="merchant_id"><br>
								<input type="hidden" value="${input.merch_name}" name="merchant_display"><br>
								<input type="hidden" value="" name="invoice"><br>
								<input type="hidden" value="${input.succ_callback}" name="callback_url"><br>
								<input type="hidden" value="${input.fail_callback}" name="callback_failure_url"><br>
								<input type="hidden" value='${input.addnl_info}' name="addnl_info" id="adl_inf"><br>
								<input type="hidden" value="" name="sign"><br>
								<input type="hidden" value="" name="amount"><br>
								<input type="hidden" value="N" id="iframe_flag" name="iframe"><br>
								<input type="hidden" value="" name="addnl_email" id="merchant_email"><br>
							</div>

									
						</form>
						<div class="pending" id="third">
							<div class="" style="">
								<div class="none">
									<span class="xyz"></span>
									<h2 class="fk-inline-block title"><span>Payment - Preferred option is BHIM</span> </h2>

								</div>
							</div>
							<div class="payment-gateway">
								<div class="loader">
									<svg class="circular">
												<circle class="path" cx="50" cy="50" r="20" fill="none" stroke-width="2" stroke-miterlimit="10"></circle>
											  </svg>
								</div>
								<div id="form3" class="video-container">
									<iframe name="my_iframe" id="iframeDiv" allowfullscreen="" frameborder="0">
											</iframe>
								</div>
							</div>
						</div>
					</div>
				</ul>
			</div>
		</div>
	</div>
</body>
<script type="text/javascript">
    var name = "${input.merch_name}";
    var url = "${input.img_src}";
	var data_preview_reqd = false;
	var t_and_c_appl 	  = false;
    console.log();
    var arr_1 = window.location.pathname.split('/');
    var path_1 = arr_1[1];
    if (path_1 == "portal") {
        $('#myForm').attr('action', window.location.origin + "/pg/pay");
    } else {
        $('#myForm').attr('action', window.location.origin + "/tpg/pay");
    }
    $.get(url, function(data) {
        $('#merLogo').css('background-image', 'url(' + url + ')');
    }).fail(function() {
        $("#merLogo").html("");
    })
    //auto expand textarea
    var JSON_obj = Object.create(null);
    var invoice_id = "";
    var width = $(document).width();
    console.log(width);
    if (width > 800) {
        $("#iframe_flag").val("Y");
    } else {
        $("#iframe_flag").val("N");
    }

    function checkdata(id,val) {
		$("#" + id + "_error").html("");
        var objarr = [];
        objarr = JSON_obj[id];
        for (var i in objarr) {
            var Json = objarr[i];
            if (Json.type == "input_box") {
                //console.log("a"+"#"+Json.ID);
                if (($("#val_" + Json.ID).val() == "" || $("#val_" + Json.ID).val() == null) && Json.fieldMandatory == "Y") {
                    $("#" + id + "_error").html(Json.placeholder + " cannot be empty ");
                    return false;
                } else if (Json.IP_TYPE == "dropdown" && Json.fieldMandatory == "Y") {
                    if ($("#val_" + Json.ID).val() == "defOpt") {
                        $("#" + id + "_error").html("Please select an option for " + Json.placeholder + "");
                        return false;
                    } else {
                        continue;
                    }
                } else if (($("#val_" + Json.ID).val() == "" || $("#val_" + Json.ID).val() == null) && Json.fieldMandatory == "N") {
                    continue;
                } else if ($("#val_" + Json.ID).val().length < Json.minLen) {
                    $("#" + id + "_error").html(Json.placeholder + " is smaller than  minimum length");
                    return false;
                } else if ($("#val_" + Json.ID).val().length > Json.maxLen) {
                    $("#" + id + "_error").html(Json.placeholder + " is longer than maximum length");
                    return false;
                } else {
                    if (Json.IP_TYPE == "email") {
                        if (!RegExCompare('^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$', $("#val_" + Json.ID).val())) {
                            $("#" + id + "_error").html(Json.placeholder + " is invalid");
                            return false;
                        }
                    } else if (Json.IP_TYPE == "tel") {
                        if (!RegExCompare('^[0-9]+$', $("#val_" + Json.ID).val())) {
                            $("#" + id + "_error").html(Json.placeholder + " is invalid");
                            return false;
                        }
                    } else if (Json.IP_TYPE == "number") {
                        if (!RegExCompare('^[0-9]*(\.?[0-9]*)?$', $("#val_" + Json.ID).val())) {
                            $("#" + id + "_error").html(Json.placeholder + " is invalid");
                            return false;
                        }
                    } else if (Json.IP_TYPE == "text") {
                        if (!RegExCompare('^[a-zA-Z0-9 \-\/\\\\_#,\.]*$', $("#val_" + Json.ID).val())) {
                            $("#" + id + "_error").html(Json.placeholder + " is invalid");
                            return false;
                        }
                    }
                }
            }
        }
		if(val!=undefined || val!=null){
			return true;
		}
		if (id == "ayou") {
            doneThis('#first', '#second');
			
        }else if(id == "preview") {
			if(checkdata('ayou','recheck')){
				if(t_and_c_appl){
					if(!document.getElementById("t_and_c_flag").checked){
						$("#preview_error").html(" Please agree the terms and conditions to proceed");
						return;
					}
				}
				generateHash();
			}
			
		} else {
			if(checkdata('ayou','recheck')){
				if(data_preview_reqd){
					populatePreview();
					doneThis('#second', '#preview');
					return;
				}
				generateHash();
			}
        }
    }
	
	function populatePreview(){
		var divData = "";
		
		for (var i in JSON_obj.ayou) {
			var Json = JSON_obj.ayou[i];
			if(Json.placeholder != undefined) {			
				var fieldId = "#val_" + Json.ID;
				divData += '<div class="dataElem">' + 
					'<label class="dataLbl">' + Json.placeholder + '</label>' +
					'<span class="dataValue">' + $(fieldId).val() + '</span>' +
				'</div>';
			}
		}
		
		divData += '<div class="dataElem">' + 
					'<label class="dataLbl">Amount (&#8377)</label>' +
					'<span class="dataValue">' +$(invoice_id).val() + '</span>' +
				'</div>';
		$("#preview_data").html(divData);
		
	}
    function RegExCompare(reg, text) {
        var regex = new RegExp(reg);
        return regex.test(text);
    }

    function generateHash() {
        var data = Object.create(null);
        data.invoice_amt = $(invoice_id).val();
        data.id = $("input[name=id]").val();
        data.merchant_id = $("input[name=merchant_id]").val();
        data.merchant_display = $("input[name=merchant_display]").val();
        var addnl_info = Object.create(null);
        addnl_info = JSON.parse($("#adl_inf").val());
        data.reference = addnl_info.reference;
        data.amount = $(invoice_id).val();
        $.ajax({
            type: "POST",
            url: '/' + path_1 + '/generateHash',
            data: JSON.stringify(data),
            contentType: "application/json; charset=utf-8",
            dataType: "json",
        }).done(function(response) {
            if (response.respCode == "0000") {
            	$("input[name=invoice]").val(response.invoice);
                $("input[name=sign]").val(response.msgHash);
                doneThis('#second', '#third');
				if(data_preview_reqd){
					doneThis('#preview', '#third');
				}
                var addnl_info = Object.create(null);
                addnl_info = JSON.parse($("#adl_inf").val());
                for (var i in JSON_obj.ayou) {
                    var Json = JSON_obj.ayou[i];
                    ID = "#val_" + Json.ID;
                    addnl_info[Json.fieldName] = $(ID).val();
                }
                var merchant_email = $("#merchant_email").val()
                if (merchant_email != null && merchant_email != undefined && merchant_email != "") {
                    addnl_info["merchant_email"] = merchant_email;
                }

                addnl_info["search"] = $("#adl_inf").val(JSON.stringify(addnl_info));
                $("#myForm").submit();
            }
        }).fail(function(response) {
            $("#ayou_error").html("Some issue occured while sending the request .Please try after sometime");
        });
    }

    function paintThisSection(blob, ID) {
        displaydiv = "";
        var Place_holders_TBH = [];
        var PHT = 0;
        for (var i in blob) {
            var Json = blob[i];
            if (Json.type == "banner") {
                displaydiv = "";
                //displaydiv += "<p class='" + Json.class + "' id='" + Json.ID + "'>" + Json.desc + "</p>";
                $("#title_desc").html(Json.desc);
            } else if (Json.type == "system") {
				displaydiv = "";
                console.log(JSON.stringify(Json));
                if (Json.fieldName == "merchant_email") {
                    $("#merchant_email").val(Json.value);
                }
            } else if (Json.type == "input_box") {
                if (Json.fieldName == "invoice_amt") {
                    invoice_id = "#val_" + Json.ID;
                }
                displaydiv = "";
                displaydiv += "<li>";
                if (Json.IP_TYPE == "dropdown") {
                    displaydiv += "<select class='" + Json.class + "' name='" + Json.fieldName + "' id='val_" + Json.ID + "' >";
                    displaydiv += "<option value='defOpt'>"+Json.placeholder+"</option>";
                    var selectOpts = Json.value.split(",");
                    for (var i = 0; i < selectOpts.length; i++) {
                        displaydiv += "<option value='" + selectOpts[i] + "'>" + selectOpts[i] + "</option>";
                    }
                    displaydiv += "</select>";
                } else {
					displaydiv += "<label for='" + Json.placeholder + "' id='" + Json.ID + "'>" + Json.placeholder + "</label>";
                    displaydiv += "<input placeholder='" + Json.placeholder + "' class='" + Json.class + "' name='" + Json.fieldName + "'  ";
                    if (Json.editable == "Y") {
                        Place_holders_TBH[PHT++] = Json.ID;
                        displaydiv += "onfocus=\"this.placeholder = '';show('#" + Json.ID + "')\" ";
                        displaydiv += "onblur=\"this.placeholder = '" + Json.placeholder + "';hide('#" + Json.ID + "',this.value);$('#val_" + Json.ID + "').val(this.value)\"";
                    }
                    displaydiv += " type='" + Json.IP_TYPE + "' maxlength='" + Json.maxLen + "' minlength='" + Json.minLen + "' value='" + Json.value + "' id='val_" + Json.ID + "' ";
                    if (Json.editable == "N") {
                        displaydiv += " readonly >";
                    } else {
                        displaydiv += ">";
                    }
                }
                displaydiv += "</li>";
            } else {
                alert("unkown type");
            }
            $(ID).append(displaydiv);
        }
        for (var k in Place_holders_TBH) {
            //console.log(Place_holders_TBH[k]);
            var id = "#" + Place_holders_TBH[k];
            $(id).hide();
        }
    }

    window.onload = function() {
        JSON_obj = ${blob_data};
        /*ORDER*/
        paintThisSection(JSON_obj.order, "#Order_dtls");
        /*ABOUT YOU*/
        paintThisSection(JSON_obj.ayou, "#customer_dtls_dyn");
		if(JSON_obj.data_preview_flag == 'Y'){
			data_preview_reqd = true;
			$("#preview_sec").show();
		}
		if(JSON_obj.terms_cond_flag == 'Y'){
			t_and_c_appl = true;
			$("#t_and_c_div").show();
			$("#tac_dtls").html(JSON_obj.t_and_c_data);
		}
		
		var queryString = window.location.search;
		if (queryString != null && queryString != "") {
			var get_amt = getParameterByName("amt", window.location.href);
            if (get_amt != null && get_amt != '') {
				if (RegExCompare('^[0-9]*(\.?[0-9]*)?$', get_amt)) {
					console.log(get_amt);
                $(invoice_id).val(get_amt);
                }
            }
        }
        $(invoice_id).val();
    };

    function getParameterByName(name, url) {
        if (!url) url = window.location.href;
        name = name.replace(/[\[\]]/g, "\\$&");
        var regex = new RegExp("[?&]" + name + "(=([^&#]*)|&|#|$)"),
            results = regex.exec(url);
        if (!results) return null;
        if (!results[2]) return '';
        return decodeURIComponent(results[2].replace(/\+/g, " "));
    }

    function focusThis(id) {
        $(id).removeClass("done").removeClass("pending").addClass("focused");
        $(id + " .none").addClass("heading-bar");
		if($('#third').hasClass("focused")){
			$('#third').removeClass('focused').addClass('pending');
			$("#third .none").removeClass("heading-bar");
			document.getElementById( 'iframeDiv' ).setAttribute( 'src', '' );
		}
		
    }

    function doneThis(id1, id2) {
        $(id1).removeClass('focused').addClass("done");
        $(id1 + " .none").removeClass("heading-bar");
        $(id2).removeClass("done").removeClass("pending").addClass("focused");
        $(id2 + " .none").addClass("heading-bar");
        if (id2 == "#third") {
            $(".loader").css("display", "block");
            /*setTimeout(function() {
                $(".loader").css("display", "none");
            }, 4000);*/
        }
    }
	$('#iframeDiv').ready(function () {
		$('.loader').css('display', 'none');
	});
	$('#iframeDiv').load(function () {
		$('.loader').css('display', 'none');
	});

    function show(id) {
        $(id).css('margin-top', 0);
        $(id).show();
        $(id).animate({
            'margin-top': -19
        });
    }

    function adjust_textarea(h) {
        h.style.height = "20px";
        h.style.height = (h.scrollHeight) + "px";
    }

    function hide(id, val) {
        if (val.length == 0) {
            $(id).hide();
        }
    }

    function hideForm(id1, id2) {
        if ($(id2).html() == "-") {
            $(id1).hide();

            $(id2).html("+");
        } else {
            $(id1).show();
            $(id2).html("-");
        }
    }
	 function closePopUp() {
		//console.log("1");
        document.getElementById("popup").style.display = "none";
        document.getElementById("main_div").style.opacity = '1';
		document.getElementById("main_div").onclick= "";
		document.getElementById("main_div").style.overflow ="auto";
    }
	function closePopUpE(e){
		//console.log("3 "+e.target);
		if (e.target !== document.getElementById("popup"))
		return;
		closePopUp();
	}
	function showPopUp() {
		//console.log("2");
        document.getElementById("popup").style.display = "block";
        document.getElementById("main_div").style.opacity = "0.5";
		document.getElementById("main_div").style.overflow ="hidden";
    }
</script>

</html>