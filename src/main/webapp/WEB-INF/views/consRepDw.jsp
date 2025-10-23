<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="java.util.Collections"%>
<%@ page isELIgnored="false"%>
<html>
<head>
    <meta name='viewport' content='width=device-width, initial-scale=1, maximum-scale=1.0, user-scalable=no' />
    <meta http-equiv='Content-Type' content='text/html; charset=ISO-8859-1' />
    <META HTTP-EQUIV='CACHE-CONTROL' CONTENT='NO-CACHE' />
    <META HTTP-EQUIV='Pragma' CONTENT='no-cache' />
    <META HTTP-EQUIV='Expires' CONTENT='-1' />
    <title>fonePaisa</title>
	<link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon">
    <style type="text/css">
        // Small screens
        @media only screen {
            body {
                font-size: 15px;
            }
			#logo_div{
				width: 80% !important;
			}
			#txn_div{
				width: 90%  !important;
			}
			#view_sum_div{
				width: 50%  !important;
			}

        }
        /* Define mobile styles */

        @media only screen and (max-width: 40em) {
            body {
                font-size: 18px;
            }
			#logo_div{
				width: 80% !important;
			}
			#txn_div{
				width: 90%  !important;
			}
			#view_sum_div{
				width: 50%  !important;
			}


        }
        /* max-width 640px, mobile-only styles, use when QAing mobile issues */

        // Medium screens
        @media only screen and (min-width: 40.063em) {
            body {
                font-size: 21px;
            }
			#logo_div{
				width: 70% !important;
			}
			#txn_div{
				width: 70%  !important;
			}
			#view_sum_div{
				width: 30%  !important;
			}

        }
        /* min-width 641px, medium screens */

        @media only screen and (min-width: 40.063em) and (max-width: 64em) {
            body {
                font-size: 24px;
            }
			#logo_div{
				width: 60%  !important;
			}
			#txn_div{
				width: 70%  !important;
			}
			#view_sum_div{
				width: 30%  !important;
			}

        }
        /* min-width 641px and max-width 1024px, use when QAing tablet-only issues */

        // Large screens
        @media only screen and (min-width: 64.063em) {
            body {
                font-size: 28px;
            }
			#logo_div{
				width:60%  !important;
			}
			#txn_div{
				width: 70%  !important;
			}
			#view_sum_div{
				width: 30%  !important;
			}


        }
        /* min-width 1025px, large screens */

        @media only screen and (min-width: 64.063em) and (max-width: 90em) {
            body {
                font-size: 30px;
            }
			#logo_div{
				width: 40%  !important;
			}
			#txn_div{
				width: 60%  !important;
			}
			#view_sum_div{
				width: 20%  !important;
			}

        }
        /* min-width 1025px and max-width 1440px, use when QAing large screen-only issues */

        // XLarge screens
        @media only screen and (min-width: 90.063em) {
            body {
                font-size: 35px;
            }
			#logo_div{
				width: 40%  !important;
			}
			#txn_div{
				width: 60%  !important;
			}
			#view_sum_div{
				width: 20%  !important;
			}

        }
        /* min-width 1441px, xlarge screens */

        @media only screen and (min-width: 90.063em) and (max-width: 120em) {
            body {
                font-size: 40px;
            }
			#logo_div{
				width: 40%  !important;
			}
			#txn_div{
				width: 60%  !important;
			}
			#view_sum_div{
				width: 20%  !important;
			}

        }
        /* min-width 1441px and max-width 1920px, use when QAing xlarge screen-only issues */

        // XXLarge screens
        @media only screen and (min-width: 120.063em) {
            body {
                font-size: 42px;
            }
			#logo_div{
				width: 40%  !important;
			}
			#txn_div{
				width: 60%  !important;
			}
			#view_sum_div{
				width: 20%  !important;
			}
        }
        /* min-width 1921px, xxlarge screens */
    </style>
</head>

<body style="margin : 0 auto;font-family: Helvetica;">
    <div id="repFound" style="margin-top:0.5em">
        <div id="logo_div" style="text-align:center; width: 40%;height: 2em;margin: 0 auto;">
            <div style="display:inline-block;width:40%;float:left">
                <img src="http://res.cloudinary.com/dffr0nets/image/upload/v1499252608/logo_hjesdh.png" style="max-width:100%" />
            </div>
            <div style="display:inline-block;width:60%;float:right">
                <span style="font-size:1em;font-weight:600;">Account Statement</span>
            </div>
        </div>
        <div style="text-align:center;font-size:0.6em">
            <span><%=request.getAttribute("from_date") %></span>
            <span style="font-weight:600"> to </span>
            <span><%=request.getAttribute("end_date") %></span>
        </div><br/><br/>
        <div id="txn_div" style="text-align:center; width: 60%;height: 7em;margin: 0 auto;">
            <div style="display:inline-block;width:48%;float:left;background-color:#ABE0F2;padding:3% 1%;height:4em">
                <span style="font-size:1em;font-weight:800;">Amount Spent <br/><span style="font-size:1.5em;font-weight:100">&#8377;<span> <%=request.getAttribute("total_amt") %></span></span>
                </span>
            </div>
            <div style="display:inline-block;width:48%;float:right;background-color:#F9CCAD;padding:3% 1%;height:4em">
                <span style="font-size:1em;font-weight:800;">Transactions <br/><span style="font-size:1.5em;font-weight:100"><%=request.getAttribute("total_rec") %></span></span>
            </div>
        </div>
        <div id="view_sum_div" style="margin:0 auto; width:20%;text-align:center">
            <a id="dw_url" style="text-decoration: none">
            	<div style="margin:0 auto;text-align:center; background-color:#0292C8;border:none;padding:8%;border-radius:0.8em">
                	<span style="font-size:1em;color:white;font-weight:600">Download Report</span>
            	</div>
            </a>
        </div><br/><br/>
		<div id="tip_div" style="margin:0 auto; width:90%;text-align:center">
            <div style="margin:0 auto;text-align:center; background-color:#F2F2F3;border:none;padding:3%;">
                <span style="font-size:0.6em;color:black;font-weight:600">TIP: Quite a few merchant names do not appear as is in your statement. You can use the amount field to match them against your card statement to find out whom you paid to.</span>
            </div>
        </div>
    </div>
    <div id="repNotFound" style="display:none">
       <span>No Data found for this consumer</span>
    </div>
</body>
<script>
window.onload = function(){
	var rep_fnd = '<%=request.getAttribute("rep_found") %>';
	if(rep_fnd == "Y"){
		var arr    = window.location.pathname.split('/');
		var path   = '/'+arr[1];
		var dwPath = path + "/customer/txnRepDw/"+'<%=request.getAttribute("hash_code") %>';
		document.getElementById('dw_url').href= dwPath;
	}else{
		document.getElementById("repNotFound").style.display='block';
		document.getElementById("repFound").style.display='none';
	}
}

</script>
</html>