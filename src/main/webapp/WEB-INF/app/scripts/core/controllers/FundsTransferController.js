angular.module('theme.demos.funds_transfer', [])
    .controller('FundsTransferController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {
        'use strict';
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $scope.instnId = $cookies['xinstn_id'];
        $scope.init = function() {
        	$scope.requested        = false; 
        	$scope.walBal			= 0;
        	$scope.funds_transfer	= {};
        	$scope.funds_transfer.transfer_type = "I";
        	$scope.getBal();
        };
        $scope.reloadCtrlr = function() {
            $route.reload();
            
        };
        
        $scope.getBal = function() {
        	$("#errorBox").html("").addClass("hidden");
            var getBalData 			= Object.create(null);
            console.log("upsert form input data"+JSON.stringify(getBalData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/funds/transfer/balance",
                data: JSON.stringify(getBalData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "0000") {
    				$scope.walBal = get_formatted_data(response.data.balance, AMOUNT, FUNC_GET_AMT);
    			}else{
    				$scope.walBal = get_formatted_data(0.0, AMOUNT, FUNC_GET_AMT);
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        };
        
        $scope.OTPReq = function(reqType){
			console.log(1);
        	 $timeout(function() {
             	$scope.resendBlocked = false;
             }, 60000);
        	$scope.resendBlocked 	= true;
        	$("#M_errorBox").html("").addClass("hidden");
        	var authData 			= Object.create(null);
            authData.txn_type 		= reqType;
            authData.otp	 		= $scope.funds_transfer.otp;
            authData.request_type	 	= "CO";
            authData.batch_id       = $scope.funds_transfer.batch_id;
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/otp/request",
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
    				}/*else if (response.data.txn_type == 'V'){
    					$scope.requested        = true;
    					$("#close_mdl").click();
    					$scope.transfer();
    				}*/
    			}else if(response.data.resp_code == "1405"){
    				$("#M_errorBox").html(get_formatted_data("Invalid OTP. Please enter the right OTP",MESSAGE,'',FAILURE)).removeClass("hidden");	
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
        	if($scope.funds_transfer.request_id == null ||$scope.funds_transfer.request_id == undefined ||$scope.funds_transfer.request_id == ""){
        		console.log("request id not entered");
        	}else if(RegExCompare($scope.funds_transfer.request_id,'[^0-9A-Za-z_\\-]') || $scope.funds_transfer.request_id.length >32){
        		$("#errorBox").html(get_formatted_data("Request id is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.funds_transfer.acct_name == null ||$scope.funds_transfer.acct_name == undefined ||$scope.funds_transfer.acct_name == ""){
        		$("#errorBox").html(get_formatted_data("Account name is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.acct_name,'[^A-z0-9 \\& \\.]') || $scope.funds_transfer.acct_name.length >100){
        		$("#errorBox").html(get_formatted_data("Account name is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.funds_transfer.acct_number == null ||$scope.funds_transfer.acct_number == undefined ||$scope.funds_transfer.acct_number == ""){
        		$("#errorBox").html(get_formatted_data("Account number is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.acct_number,'[^A-Z0-9]') || $scope.funds_transfer.acct_number.length >24){
        		$("#errorBox").html(get_formatted_data("Account number is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
			console.log($scope.funds_transfer.ifsc_code);
        	if($scope.funds_transfer.ifsc_code == null ||$scope.funds_transfer.ifsc_code == undefined ||$scope.funds_transfer.ifsc_code == ""){
        		$("#errorBox").html(get_formatted_data("IFSC code is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.ifsc_code,'[^A-Z0-9]') || $scope.funds_transfer.ifsc_code.length !=11){
        		$("#errorBox").html(get_formatted_data("IFSC code is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}        	
        	if($scope.funds_transfer.amount == null ||$scope.funds_transfer.amount == undefined ||$scope.funds_transfer.amt == "" || $scope.funds_transfer.amount == 0){
        		$("#errorBox").html(get_formatted_data("Amount should not be blank or 0 or contains invalid characters",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.funds_transfer.amount,'[^0-9.]') || $scope.funds_transfer.amount <0){
        		$("#errorBox").html(get_formatted_data("Invalid amount",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if($scope.funds_transfer.amount > $scope.walBal){
        		$("#errorBox").html(get_formatted_data("Transfer amount is greater than balance",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.funds_transfer.transfer_type == null ||$scope.funds_transfer.transfer_type == undefined ||$scope.funds_transfer.transfer_type == "" ){
        		$("#errorBox").html(get_formatted_data("Please select a transfer type",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}        	
        	$scope.funds_transfer.amount = Math.round(parseFloat($scope.funds_transfer.amount, 10)*100)/100;
        	
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.requests		= [];
            authData.request        =  $scope.funds_transfer;
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/account/cashout/create",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "7000") {
    				$scope.requested          = true;
    				if(response.data.otp_req_reqd == "Y"){
						$scope.funds_transfer.batch_id = response.data.batch_id;
						$scope.funds_transfer.srl_num  = response.data.request.srl_num;
						$scope.funds_transfer.otp = "";
			        	$("#genOtp").click();
						$scope.OTPReq("G");
    				}else{
    					$("#errorBox").html(get_formatted_data("Succesfully requested to transfer please authorize it to complete the transfer",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				}
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
        
        $scope.transfer = function() {
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.batch_id       = $scope.funds_transfer.batch_id;
            authData.otp	        = $scope.funds_transfer.otp;
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/account/cashout/process",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.M_loading = true;
    			if(response.data.resp_code == "7000") {
    				$("#close_mdl").click();
    				$("#errorBox").html(get_formatted_data("Succesfully requested to transfer",MESSAGE,'',SUCCESS)).removeClass("hidden");
    			}else{
    				if(response.data.process_started == "Y"){
    					$("#close_mdl").click();
    					$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");	
    				}else{
    					$("#M_errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				}
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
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
    }]);
	