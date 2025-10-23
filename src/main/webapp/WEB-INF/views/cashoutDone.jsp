<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page isELIgnored="false"%>
<!doctype html>
<html>

<head>

    <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />

    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <!--<link href='https://fonts.googleapis.com/css?family=Roboto' rel='stylesheet'>
    <link href="https://fonts.googleapis.com/css?family=Montserrat" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css?family=Charmonman" rel="stylesheet">-->
    <script src="../app/bower_components/jquery/dist/jquery.js"></script>
    <link href="https://fonts.googleapis.com/css?family=Lato" rel="stylesheet">
    <title>Payments Received </title>

	<style type="text/css">
	body {
		font-family: 'Lato', sans-serif;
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
	}
	.text-right{
		text-align: right;
	}
	
	img{max-width:100%;}
	.img{margin: 0 auto; margin-top:3em; width: 14em; height:1em;}
	
	/*Media Queries*/
	/* Extra small devices (phones, 600px and down) */
	@media only screen and (max-width: 600px) {
		body{
			font-size:16px;
		}
		.table_data{
			width:95% !important;
		}
		
	} 
	
	/* Small devices (portrait tablets and large phones, 600px and up) */
	@media only screen and (min-width: 600px) {
		body{
			font-size:18px;
		}
		
		.roundedCorner {
			width:50% !important;
		}
		.table_data{
			width:90% !important;
		}
	
	} 
	
	/* Medium devices (landscape tablets, 768px and up) */
	@media only screen and (min-width: 768px) {
		body{
			font-size:18px;
		}
		
		.roundedCorner {
			width:50% !important;	
		}
		.table_data{
			width:50% !important;
		}
		
		
	} 
	
	/* Large devices (laptops/desktops, 992px and up) */
	@media only screen and (min-width: 992px) {
		body{
			font-size:18px;
		}
	
		.merchantName, .description, .dataLbl {
			letter-spacing:1px;
		}
		
		.roundedCorner {
		}
		.table_data{
			width:60% !important;
		}
		
		
	} 
	
	/* Extra large devices (large laptops and desktops, 1200px and up) */
	@media only screen and (min-width: 1200px) {
		body{
			font-size:18px;
		}
	
		.merchantName, .description, .dataLbl {
			letter-spacing:1px;
		}
		
		.roundedCorner {
			width:30% !important;	
		}
		.table_data{
			width:50% !important;
		}
		
	}
	.center {
		margin :0 auto;
	}
	table,td,th {
		    border-collapse: collapse;
	}
	.table_info{
		background-color : #0093c8;
		color: #ffffff;
		padding:10px 0px;
	}
	.table_headers{
		background-color : #f7f7f7;
		color : #0093c8;
		padding: 5px 5px;
    	text-align: left;
	}
	.table_content {
		padding-top:3px;
		padding-bottom:3px;
		padding-left:5px;
		padding-right:5px;
	}
	</style>
	<script>
    var arr = window.location.pathname.split('/');
    var path = '/' + arr[1];
    var bpi_data = JSON.parse('<%=request.getAttribute("bpi_data") %>');
    var prt_list = ${prt_list};
    
    window.onload = function() {
    	displayData();
    };
	function displayData(){
		document.getElementById("bank_ref").innerHTML= bpi_data.bank_reference;
		//document.getElementById("fp_ref").innerHTML= bpi_data.urn;
		
		document.getElementById("acct_num").innerHTML= "xxxx"+bpi_data.ben_bank_account_num.substr(bpi_data.ben_bank_account_num.length - 5);
		document.getElementById("amount").innerHTML= bpi_data.payment_amt;
/*		document.getElementById("ifsc_code").innerHTML= bpi_data.ifsc_code;
		document.getElementById("acct_name").innerHTML= bpi_data.beneficiary_name;*/
		var displayDiv = "";
		for(i=0;i<prt_list.length;i++){
			displayDiv += "<tr>";
			displayDiv += "<td class='center table_content'>"+prt_list[i].reference+"</td>";
			displayDiv += "<td class='text-right table_content'>"+prt_list[i].transfer_amount+"</td>";
			if(prt_list[i].note==null){
				displayDiv += "<td class='center table_content'>NA</td>";
			}else{
				displayDiv += "<td class='center table_content'>"+prt_list[i].note+"</td>";
			}
			displayDiv += "</tr>";
		}
		document.getElementById("disp_data").innerHTML= displayDiv;
		document.getElementById("txns_cnt").innerHTML = prt_list.length;
	}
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
	<div id="form" >
	<center>
		<div id="divMerchDtls" class="roundedCorner">
			<table id="tblMerchDtls" border="0" width="100%" cellspacing="0" style="height:60px" >
				<tr>
					<td id="tdMerchLogo" width="30%" style="text-align:center;">
						<img id="merchLogo" src="${image_url}" alt=" " 
						onerror="handleMerchImgError();" onload="handleMerchImgOnLoad()"
						width="60px" height="60px"></img>
					</td>
					<td id="tdMerchDivSpacing" width="5%">&nbsp;
					</td>
					<td id="tdMerchName" width="65%" class="merchantName">${merchant_display}</td>
				</tr>
			</table>
		</div>
			<br>
		    <div>
		    	<table border="1" class="table_data">
		    		<thead>
					<tr>
						<th class="table_info" colspan="3">Credit Summary - <span >${tran_date}</span></th>
					</tr>
		    		<tr class="table_headers">
		    			<td class="table_headers" width="30%">Bank Ref.</td>
		    			<td class="table_headers" width="35%">Account No.</td>
		    			<td class="table_headers" width="35%">Amt. (&#8377)</td>
		    		</tr>
		    		<thead>
		    		<tbody >
		    			<tr>
		    				<td class="center table_content"><span  id="bank_ref"></span></td>
		    				<td class="center table_content"><span id="acct_num"></span></td>
		    				<td class="text-right table_content"><span id="amount"></span></td>
		    			</tr>
		    		</tbody>
		    	</table>
		    </div>
		    <br>
		    <div>
		    	<table border="1" class="table_data">
		    		<thead>
					<tr>
						<th class="table_info" colspan="3">Credit Details - <span id="txns_cnt"></span> Txn(s)</th>
					</tr>
		    		<tr>
		    			<td class="table_headers" width="25%">Request ID</td>
		    			<td class="table_headers" width="25%">Amt. (&#8377)</td>
		    			<td class="table_headers" width="50%">Remarks</td>
		    		</tr>
		    		<thead>
		    		<tbody id="disp_data">
		    		</tbody>
		    	</table>
		    </div>
		    <br>
		    <br>
		    <div>
		    	<div id="divNote" class="note">Please contact the merchant for any queries.</div>
				<div id="divFpCopyright" class="fpCopyright">fonePaisa Payment Solutions Private Limited &copy; 2018</div>
				<div id="divCardsLogo" class="cardsLogo"></div>
			</div>
		</div>
	</center>
</body>


</html>