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
<h1>Indusind bank Virtual Account Simulation</h1>
<title>Indusind</title>
</head>
<style type="text/css">
.loader{max-width:100%;position: fixed;z-index:10;display:none}
.center_loader{margin:0 auto;width:50%}
.error_msg{text-align: center;display:inherit;padding-top:2em}
</style>
<body>
	<div id="iemp_fnd">
		<div style="width:20%;display:inline-block">Credit Time : </div><div style="display:inline-block"><input type="text" id="Credit_Time" placeholder="Credit_Time" value="<%=request.getAttribute("Credit_Time") %>" readonly/></div><br/><br/>
		<div style="width:20%;display:inline-block">Remitter UTR : </div><div style="display:inline-block"><input type="text" id="Remitter_UTR" placeholder="Remitter_UTR" value="<%=request.getAttribute("Remitter_UTR") %>" readonly/></div><br/><br/>
		<div style="width:20%;display:inline-block">Remitter AccountNo : </div><div style="display:inline-block"><input type="text" id="Remitter_AccountNo" placeholder="Remitter_AccountNo" value="<%=request.getAttribute("Remitter_AccountNo") %>" readonly/></div><br/><br/>
		<div style="width:20%;display:inline-block">IEC Status : </div><div style="display:inline-block"><input type="text" id="IEC_Status" placeholder="IEC_Status" value="<%=request.getAttribute("IEC_Status") %>" readonly/></div><br/><br/>
		<div style="width:20%;display:inline-block">Amount : </div><div style="display:inline-block"><input type="number" id="Amount" placeholder="Amount" value="29000" /></div><br/><br/>
		<div style="width:20%;display:inline-block">Remitter Name : </div><div style="display:inline-block"><input type="text" id="Remitter_Name" placeholder="Remitter_Name" value="<%=request.getAttribute("Remitter_Name") %>" /></div><br/><br/>
		<div style="width:20%;display:inline-block">Request ID : </div><div style="display:inline-block"><input type="text" id="Request_ID" placeholder="Request_ID" value="<%=request.getAttribute("Request_ID") %>" /></div><br/><br/>
		<div style="width:20%;display:inline-block">Challan No : </div><div style="display:inline-block"><input type="text" id="CHALLAN_NO" placeholder="CHALLAN_NO" value="<%=request.getAttribute("CHALLAN_NO") %>" /></div><br/><br/>
		<div style="width:20%;display:inline-block">Pay Method : </div><div style="display:inline-block"><input type="text" id="Pay_Method" placeholder="Pay_Method" value="<%=request.getAttribute("Pay_Method") %>"/></div><br/><br/>
		
		<div style="width:20%;display:inline-block">Client Account No. : </div>
		<div style="display:inline-block">
			<input type="text" id="Client_AccountNo" placeholder="Client_AccountNo" value="" readonly/>
		</div><br/><br/>

		<div style="width:20%;display:inline-block">CHALLAN CODE : </div>
		<div style="display:inline-block">
			<input type="text" id="CHALLAN_CODE" placeholder="CHALLAN_CODE" value="" readonly/>
		</div><br/><br/>

		<div style="width:20%;display:inline-block">Credit AccountNo : </div>
			<div style="display:inline-block">
				<select id="Credit_AccountNo1" onchange="v_change()">
					<option value="">Select a virtual string</option>
				</select>
				<input type="text" id="Credit_AccountNo2" placeholder="Credit_AccountNo2" value="9632493309"/>
			</div><br/><br/>
					
		<input type="button" value="SUBMIT" onclick="submit()">
		<div class="center_loader">
			<img src="/portal/images/Loader_1.gif" id ="Fp-loader" class="loader">		
		</div>
		<div>
			<span id="error_msg" class="error_msg"></span> 
		</div>
	</div>
	<div id="iemp_nf" style="display:none">
			<div style="">
				No IEMP record found for this merchant
			</div>
	</div>
</body>
<script>
var arr=window.location.pathname.split('/');
var path='/'+arr[1];
var iemp_List = '<%=request.getAttribute("v_list") %>';
var iemp_arr  = {};
window.onload = function(){
	var iemp_fnd = '<%=request.getAttribute("iemp_found") %>';
	
	if(iemp_fnd == "Y"){
		//document.getElementById("Fp-loader").style.display='block';
		iemp_arr = JSON.parse(iemp_List);
		var x = document.getElementById("Credit_AccountNo1");
		for(i in iemp_arr){
			var option = document.createElement("option");
			option.text = iemp_arr[i].v_str;
			option.value = iemp_arr[i].v_str;
			x.add(option);
		}
		x.value =  iemp_arr[0].v_str;
		document.getElementById("CHALLAN_CODE").value     = iemp_arr[0].v_id; 
		document.getElementById("Client_AccountNo").value = iemp_arr[0].b_no;
	}else{
		document.getElementById("iemp_nf").style.display='block';
		document.getElementById("iemp_fnd").style.display='none';
	}
}
function v_change(){
	if(document.getElementById("Credit_AccountNo1").value == ""){
		document.getElementById("error_msg").innerHTML = "Please select a virtual string in credit account number ";
		return ;
	}else{
		document.getElementById("error_msg").innerHTML = "";
		var selected_opt = document.getElementById("Credit_AccountNo1").value;
		for(i in iemp_arr){
			if(selected_opt == iemp_arr[i].v_str){
				document.getElementById("CHALLAN_CODE").value     = iemp_arr[i].v_id; 
				document.getElementById("Client_AccountNo").value = iemp_arr[i].b_no;
				break;
			}
		}
	}	
}
function submit(){
		if(document.getElementById("Credit_AccountNo1").value ==""){
			document.getElementById("error_msg").innerHTML = "Please select a virtual string in credit account number ";
			return ;
		}
		document.getElementById("error_msg").innerHTML = "";
		var json_to_be_sent      			= Object.create(null);
		json_to_be_sent.client_AccountNo    = document.getElementById("Client_AccountNo").value;
		json_to_be_sent.credit_Time 	 	= document.getElementById("Credit_Time").value;
		json_to_be_sent.remitter_UTR 	 	= document.getElementById("Remitter_UTR").value;
		json_to_be_sent.challan_CODE 	 	= document.getElementById("CHALLAN_CODE").value;
		json_to_be_sent.amount 	 			= document.getElementById("Amount").value;
		json_to_be_sent.remitter_Name 	 	= document.getElementById("Remitter_Name").value;
		json_to_be_sent.credit_AccountNo 	= "Z"+document.getElementById("Credit_AccountNo1").value + "" + document.getElementById("Credit_AccountNo2").value;
		json_to_be_sent.remitter_AccountNo 	= document.getElementById("Remitter_AccountNo").value;
		json_to_be_sent.request_ID 	 		= document.getElementById("Request_ID").value;
		json_to_be_sent.challan_NO 	 		= document.getElementById("CHALLAN_NO").value;
		json_to_be_sent.pay_Method 	 		= document.getElementById("Pay_Method").value;
		json_to_be_sent.iec_Status 	 		= document.getElementById("IEC_Status").value;
		
		var str_data = JSON.stringify(json_to_be_sent);
		console.log(str_data);
		document.getElementById("Fp-loader").style.display='block';
		xhr = new XMLHttpRequest();
		xhr.open('POST',path+"/vas/process");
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
	document.getElementById("error_msg").innerHTML = data.resp_msg;
}
function onFailure(data){
	document.getElementById("error_msg").innerHTML 	="Failed to request";
}
</script>
</html>
