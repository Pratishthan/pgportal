angular.module('theme.demos.Raise_txn', ['datatables', 'datatables.buttons','ngSanitize'])
    .controller('RaiseTxnController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {
        'use strict';
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $rootScope.dtOptionsMain = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
		$scope.dtColumnDefs = [
		    DTColumnDefBuilder.newColumnDef(0),
		    DTColumnDefBuilder.newColumnDef(1),
		    DTColumnDefBuilder.newColumnDef(2),
		    DTColumnDefBuilder.newColumnDef(3)
		];
        $scope.loading = false;
		$scope.requested = false;
        $scope.instnId = $cookies['xinstn_id'];
        $scope.init = function() {
        	$scope.requested        = false; 
        	$scope.walBal			= 0;
        	$scope.funds_transfer	= {};
        	//$scope.funds_transfer.transfer_type = "I";
        	//$scope.getBal();
        };
		$scope.reload = function() {
            $timeout(function() {
                	$route.reload();
                }, 500); 
        };
        $scope.reloadCtrlr = function() {
            $route.reload();
            
        };
        
        $scope.getBal = function() {
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
			authData.req_instn_id   = "BAGRI";	        
	        authData.account_id		= "";
			authData.wallet_fmt_id	= $cookies['xinstn_id'];

            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/wallet/getbalance",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "0000") {
    				$scope.walBal = response.data.acct_bal;
    			}else{
    				$scope.walBal = 0;
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        };
        
        $scope.all_types = ["Vegetable Seed","Bio Fertilizer","Bio Pesticide/Insecticide"];
        $scope.sub_types = {"Vegetable Seed":["OP","HYBRID"],
        					"Bio Fertilizer":["OP","Vermicompost","Azetobactor/Rhizobium","PSB","BIO-NPK","Beauveria Bassiana"],
        					"Bio Pesticide/Insecticide":["Neem Oil"," Trichoderma"]};
        //$scope.qty_types = {"Vegetable Seed":"Gram","Bio Fertilizer":"Gram","Bio Pesticide/Insecticide":"Ml"};
		$scope.units     = ["gram","kilogram","ml"];
        $scope.sub_type_values = [];
		$scope.funds_transfer  = Object.create(null);
        $scope.funds_transfer.qty		 = "";
        $scope.sub_type_disabled = true;
        
        $scope.typeChanged = function(){
	        if($scope.funds_transfer.type==""){
				$scope.sub_type_values = [];
		        //$scope.qty		 = "";
				$scope.funds_transfer.sub_type	 = "";
		        $scope.sub_type_disabled = true;
				return;		        			        
	        }else{
	        	$scope.sub_type_values = $scope.sub_types[$scope.funds_transfer.type];
		        //$scope.funds_transfer.qty		 	   = $scope.qty_types[$scope.funds_transfer.type];
				$scope.funds_transfer.sub_type	 	   = "";
		        $scope.sub_type_disabled = false;
				return;		        			
	        }
        }
        
        $scope.OTPReq = function(reqType){
			console.log(1);
        	 $timeout(function() {
             	$scope.resendBlocked = false;
             }, 60000);
        	$scope.resendBlocked 	= true;
        	$("#M_errorBox").html("").addClass("hidden");
        	var authData 			= Object.create(null);
            authData.txn_type 		= reqType;
            authData.entity_type 	= "CO";
			authData.template_id 	= "CO";
			authData.field_1		= "DR";
            authData.field_2		= "BAGRI";
            authData.field_3		= $scope.funds_transfer.farmer_fmt_id;
            authData.req_type 		= "SUBSOTP"
            authData.notif_instn_id = "BAGRI";
            authData.amount			= $scope.funds_transfer.amount;
            var addnl_data          = Object.create(null);
            addnl_data.merch_id     = $scope.instnId;
            addnl_data.merch_name   = $rootScope.institutionName;
            addnl_data.amount	    = $scope.funds_transfer.amount;
            authData.addnl_notif_data = JSON.stringify(addnl_data);
            authData.notif_fmt_user_id = $scope.funds_transfer.farmer_fmt_id;
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/otp/process",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.M_loading = false;
    			if(response.data.resp_code == "0000") {
    				if(response.data.txn_type == 'G'){
    					$("#M_errorBox").html(get_formatted_data("please enter the otp sent to the registered mobile number",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				}else if (response.data.txn_type == 'R'){
    					$("#M_errorBox").html(get_formatted_data("SMS resent to the registered mobile number",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				}else if (response.data.txn_type == 'V'){
    					$scope.requested        = true;
    					$("#close_mdl").click();
    					$scope.transfer();
    				}
    			}else if(response.data.resp_code == "1405"){
    				$("#M_errorBox").html(get_formatted_data("Invalid OTP. Please enter the right OTP",MESSAGE,'',FAILURE)).removeClass("hidden");	
    			}else if(response.data.resp_code == "1411"){
					$("#M_errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
				}else{
    				$("#M_errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				if (response.data.txn_type != 'V'){
						 $scope.resendBlocked = false;
					 }
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
        
        $scope.validateDtls = function(){
        	
        	if($scope.funds_transfer.farmer_id == null ||$scope.funds_transfer.farmer_id == undefined ||$scope.funds_transfer.farmer_id == ""){
        		$("#errorBox").html(get_formatted_data("Farmer Reg. No. is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.farmer_id,'[^A-z0-9]')){
        		$("#errorBox").html(get_formatted_data("Farmer  Reg. No. is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(isEmpty($scope.funds_transfer.type)){
        		$("#errorBox").html(get_formatted_data("Please select a type",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(isEmpty($scope.funds_transfer.sub_type)){
        		$("#errorBox").html(get_formatted_data("Please select a sub type",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}if(isEmpty($scope.funds_transfer.qty_val) || $scope.funds_transfer.qty_val == 0){
        		$("#errorBox").html(get_formatted_data("Quantity should not be blank or 0 or cannot contain invalid characters",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.amount,'[^0-9.]') || $scope.funds_transfer.amount <0){
        		$("#errorBox").html(get_formatted_data("Invalid amount",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(isEmpty($scope.funds_transfer.qty)){
        		$("#errorBox").html(get_formatted_data("Please select a Unit",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(isEmpty($scope.funds_transfer.manfuc_name)){
        		$("#errorBox").html(get_formatted_data("Please enter Manufacturer/Trade Mark Name",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.manfuc_name,'[^0-9A-Za-z\-\_\\/=\"\. ]') || $scope.funds_transfer.manfuc_name.length >64){
        		$("#errorBox").html(get_formatted_data("Manufacturer/Trade Mark Name is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.funds_transfer.amount == null ||$scope.funds_transfer.amount == undefined ||$scope.funds_transfer.amt == "" || $scope.funds_transfer.amount == 0){
        		$("#errorBox").html(get_formatted_data("Amount should not be blank or 0 or cannot contain invalid characters",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.amount,'[^0-9.]') || $scope.funds_transfer.amount <0){
        		$("#errorBox").html(get_formatted_data("Invalid amount",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
			if($scope.funds_transfer.request_id == null ||$scope.funds_transfer.request_id == undefined ||$scope.funds_transfer.request_id == ""){
        		console.log("request id not entered");
        		$scope.funds_transfer.request_id == "";
        	}else if(RegExCompare($scope.funds_transfer.request_id,'[^0-9A-Za-z\-\_\\/=\"\.]') || $scope.funds_transfer.request_id.length >32){
        		$("#errorBox").html(get_formatted_data("Invoice id is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
			if($scope.funds_transfer.inv_amt == null ||$scope.funds_transfer.inv_amt == undefined ||$scope.funds_transfer.inv_amt == "" || $scope.funds_transfer.inv_amt == 0){
        		console.log("inv amount blank");
        		$scope.funds_transfer.inv_amt = ""; 
        	}else if(RegExCompare($scope.funds_transfer.inv_amt,'[^0-9.]') || $scope.funds_transfer.inv_amt <0){
        		$("#errorBox").html(get_formatted_data("Invalid invoice amount",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	$scope.fetchUsers();
        }
        $scope.genOTP = function(){
	        $scope.funds_transfer.amount = Math.round(parseFloat($scope.funds_transfer.amount, 10)*100)/100; 
				$scope.funds_transfer.otp = "";
	        	$("#genOtp").click();
				$scope.OTPReq("G");
        }
        $scope.fetchUsers = function(){
        	if($scope.merchant_disabled){
        		return;
        	}
			$scope.tran_list = [];
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.req_instn_id	= 'BAGRI';
            /*if($scope.funds_transfer.farmer_id.toString().length !=10 ){ //&& $scope.funds_transfer.farmer_id.toString().length !=12
            	$("#errorBox").html(get_formatted_data("Invalid Farmer Details",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;
            }
            if($scope.funds_transfer.farmer_id.toString().length ==10){
            	authData.mobile_no	= $scope.funds_transfer.farmer_id.toString();
            }else{*/
            	authData.req_fmt_user_id= $scope.funds_transfer.farmer_id.toString();
            //}
        	var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/users/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "7000") {
	    			 if(response.data.users.length ==0){
	    			 	$("#errorBox").html(get_formatted_data("No farmers for this Reg. No.",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }else if(response.data.users.length ==1){
	    			 	$scope.funds_transfer.farmer_fmt_id = response.data.users[0].fmt_user_id;
	    			 	$scope.funds_transfer.mobile_no		= response.data.users[0].mobile_num;
	    			 	$scope.funds_transfer.mob_no_masked	= "*****"+$scope.funds_transfer.mobile_no.substring(5,10);
						$scope.funds_transfer.farmer_name	= response.data.users[0].user_first_name;
						$scope.funds_transfer.user_status 	= get_formatted_data(response.data.users[0].status);
						if($scope.funds_transfer.user_status == "Deactivated"){
	    			 		$("#errorBox").html(get_formatted_data("The farmer is deactivated, cannot do transactions",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 		return;
	    			 	}else{
	    			 		$scope.genOTP();
	    			 	} 
	    			 	 
	    			 }else{
	    			 	var user_list = response.data.users;
	    			 	for(var i in user_list){
	    			 		user_list[i].aadhaar_no = get_formatted_data(user_list[i].aadhaar_no);
	    			 		user_list[i].user_first_name = get_formatted_data(user_list[i].user_first_name);
	    			 		user_list[i].email = get_formatted_data(user_list[i].email);
	    			 		user_list[i].mobile_num = get_formatted_data(user_list[i].mobile_num);
	    			 		user_list[i].status 	= get_formatted_data(user_list[i].status);
	    			 		if(user_list[i].status == "Deactivated"){
	    			 			user_list[i].select 	=  "";
	    			 		}else {
	    			 			user_list[i].select 	=  "Select";
							}
	    			 		
	    			 	}
						$scope.tran_list = user_list;  			 
	    			 	$("#userSelListing").click();
	    			 }
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				$scope.requested        = false;
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
        $scope.selectUser = function(index){
        	$scope.funds_transfer.farmer_fmt_id = $scope.tran_list[index].fmt_user_id;
        	$scope.funds_transfer.mobile_no		= $scope.tran_list[index].mobile_num;
        	$scope.funds_transfer.mob_no_masked	= "*****"+$scope.funds_transfer.mobile_no.substring(5,10);
			$scope.funds_transfer.farmer_name	= $scope.tran_list[index].user_first_name;
        	$("#user_sel_model_close").click();
	    	$scope.genOTP();
        }
        $scope.transfer = function() {
        	$("#errorBox").html("").addClass("hidden");
        	
            var authData 			= Object.create(null);
            authData.msgType        = "O";
			authData.origDeviceType = "7";
			authData.acquiringDevice= "7";
            authData.instn_id		= $cookies['xinstn_id'];
			var date                = new Date();
			authData.date			= $rootScope.formatDate(date, "MMdd");
            authData.time 			= $rootScope.formatDate(date, "HHmmss");
            authData.stan           = ""+(Math.floor(Math.random() * 900000) + 100000);
			authData.remarks		= "Payment for "+$rootScope.institutionName+" ("+$scope.instnId+")";
			authData.note			= "Payment for "+$rootScope.institutionName+" ("+$scope.instnId+")";
			authData.msg_type		= "O";
			authData.total          = $scope.funds_transfer.amount;
			authData.invoiceAmt	    = $scope.funds_transfer.amount;
		
            
            var payee_dtls			= [];
			payee_dtls[0]			= Object.create(null);
            payee_dtls[0].addressType= "M";
			payee_dtls[0].address   = $cookies['xinstn_id'];
			payee_dtls[0].amt       = $scope.funds_transfer.amount;

            var payer_dtls			= [];
            payer_dtls[0]			= Object.create(null);
			payer_dtls[0].instnId	= "BAGRI";
			payer_dtls[0].addressType= "W";
            payer_dtls[0].address	= $scope.funds_transfer.farmer_fmt_id;
            payer_dtls[0].amt		= $scope.funds_transfer.amount;
            payer_dtls[0].authType_1 = "O";
            payer_dtls[0].authDetails_1= $scope.funds_transfer.otp;
			payer_dtls[0].mobileNo	= $scope.funds_transfer.mobile_no;
			payer_dtls[0].reqType   = "SUBSOTP";
			
			var addnl_info			= {};
			addnl_info.name         = $scope.funds_transfer.farmer_name;
			addnl_info.inv_id       = $scope.funds_transfer.request_id;
			addnl_info.inv_amt      = $scope.funds_transfer.inv_amt;
			addnl_info.type		    = $scope.funds_transfer.type;
			addnl_info.sub_type     = $scope.funds_transfer.sub_type;
			addnl_info.qty		    = $scope.funds_transfer.qty;
			addnl_info.qty_val      = $scope.funds_transfer.qty_val;
			addnl_info.manfuc_name	= $scope.funds_transfer.manfuc_name;
			payee_dtls[0].addnl_info = JSON.stringify(addnl_info);
			authData.addnlInfo 		= JSON.stringify(addnl_info);
			
            authData.payeeList      = payee_dtls;
			authData.payerList      = payer_dtls;
			
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
			$scope.requested = true;
            $http({
                method: "POST",
                url: path + "/merchant/collect/payment",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.M_loading = false;
    			if(response.data.responseCode == "0000") {
    				$("#M_errorBox").html(get_formatted_data( "The Transaction is successful."
    				+" Transaction Reference no is "+response.data.paymentReference,MESSAGE,'',SUCCESS)).removeClass("hidden");
    			}else if(response.data.responseCode == "9084") {
    				$("#M_errorBox").html(get_formatted_data( "Invalid OTP entered."
    				+" Transaction Reference no is "+response.data.paymentReference,MESSAGE,'',FAILURE)).removeClass("hidden");
    			}else{
    				$("#M_errorBox").html(get_formatted_data(response.data.responseMsg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				$scope.requested        = false;
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.M_loading = false;
                }, 1000);
            });
        };
        
        function checkForBlank(val) {
            if (val == null || val == undefined ||val == "") {
                return true;
            }
            return false;
        }
		function RegExCompare(text,reg) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
		 $scope.randomId = function(){
		        var chars = ['A','B','C','D','E','F','G','H','I','J','K','L','M','N','0','1','2','3','4','5','6','7','8','9','O','P','Q','R','S','T','U','V','W','X','Y','Z'];
		        var x = "";
		        for(var i = 0; i < 20; i++) {
		            x = x + chars[Math.floor(Math.random() * (34)) + 1];
		        }
		        return x;
		    };
    }]);
	