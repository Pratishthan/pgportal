angular.module('theme.demos.invoicePaymentSuccessCtrl', ['datatables', 'datatables.buttons'])
.controller('invoicePaymentSuccessCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
	

	$scope.init = function() {
		var url = window.location.href;
		console.log(url);
		var jsonDataRefKey = getParameterByName("ref", url);
		var jsonVal = $rootScope.retrieveData(jsonDataRefKey);
		$rootScope.clearData(jsonDataRefKey);
		
		if (null === jsonVal || typeof(jsonVal) === 'undefined') {
			console.error("Looks like the page was hard refreshed and hence no reference data is available");
			showError("genericErrorBox", "Internal Server Error");
			$scope.statusFlg = "";
			return;
		}else{
			console.log("json sent "+JSON.stringify(jsonVal));
		}
		
		$scope.instr_id = jsonVal.instr_id;
		$scope.instrData = jsonVal.inv_instr_data;
		$scope.buyerInstnId = jsonVal.bId;
		$scope.sellerInstnId = jsonVal.sId;
		$scope.pymtModeCode = jsonVal.pymtMode;
		$scope.pymtModeDesc = $scope.pymtModeDescMap[$scope.pymtModeCode];
		$scope.addnlInfo = jsonVal.addnlInfo;
		$scope.statusFlg = jsonVal.statusFlg;
		
		$scope.walBal = 0.00;
		$scope.totalAmt = 0.00;

		$scope.fmtWalBal = get_formatted_data($scope.walBal,AMOUNT,FUNC_GET_AMT);
		$scope.fmtTotalAmt = get_formatted_data($scope.totalAmt,AMOUNT,FUNC_GET_AMT);
		
		$scope.invPaidCount = 0;
		
		if ($scope.statusFlg === "I" && $scope.pymtModeCode === "P") {
			$scope.handlePGFlow($scope.addnlInfo);
		}else if ($scope.statusFlg === "P"){
			var pymtMode = jsonVal.pymt_mode;
			//2. Generate Hash and navigate to PG
			var pgAmt = Number(jsonVal.instr_amt).toFixed(2);
			$scope.pgAmt = pgAmt;

			var pymtInstrId = jsonVal.pymtInstrRef;
			$scope.pymt_instr_id = pymtInstrId;
			$scope.generateHash(pymtInstrId, pgAmt);
			
		} else {
			$scope.hidePgReferenceData();
			$scope.hidePartialPymtData();
			$scope.fetchInstrDetails();
		}
	};

	$scope.pymtModeDescMap = {
		"A" : "Account",
		"P" : "Payment Gateway",
		"S" : "Cash",
		"Q" : "Cheque",
		"N" : "NEFT/IMPS/RTGS"
	};
	
	$scope.handleAddnlInfo = function() {
		var addnlInfo = $scope.addnlInfo ? $scope.addnlInfo : {};
		$scope.partialAmtPaid = addnlInfo.partialAmtPaid ? addnlInfo.partialAmtPaid : 0;
		$scope.fmtPartialAmtPaid = get_formatted_data($scope.partialAmtPaid,AMOUNT,FUNC_GET_AMT);
		
		if ("A" === $scope.pymtModeCode) {
			$scope.hidePartialPymtData();
		} else {
			$scope.showPartialPymtData();
		}
		
		if ("P" === $scope.pymtModeCode) {
			$scope.pymtModeDesc = addnlInfo.pgPymtMode;
			$scope.pymtReference = addnlInfo.pymtRef;
			$scope.showPgReferenceData();
		}
	};
	
	$scope.showPgReferenceData = function() {
		$scope.pgPymtFlag = true;
	};
	
	$scope.hidePgReferenceData = function() {
		$scope.pgPymtFlag = false;
	};
	
	$scope.showPartialPymtData = function() {
		$scope.partialPymtFlag = true;
	};
	
	$scope.hidePartialPymtData = function() {
		$scope.partialPymtFlag = false;
	};

	$scope.fetchInstrDetails = function() {
		$scope.loading = true;
		$("#errorBox").html("").addClass("hidden");

		var reqData = {};
		reqData.seller_instn_id = $scope.sellerInstnId; // $cookies['master_instn'];
		reqData.buyer_instn_id = $scope.buyerInstnId;
		reqData.from_date = "";
		reqData.end_date = "";
		reqData.instr_id = $scope.instr_id;
		reqData.instr_status = "";
		reqData.inv_reference = "";
		reqData.inv_id = "";
		reqData.event_id = "";

		$scope.invokeFetchInstrAPI(reqData, $scope.fetchInstrDetails_success, 
			$scope.fetchInstrDetails_failure, $scope.fetchInstrDetails_error);
	};

	$scope.fetchInstrDetails_success = function(response) {
		$scope.totalAmt = response.data.total_instr_amt;
		$scope.fmtTotalAmt = get_formatted_data(response.data.total_instr_amt,AMOUNT,FUNC_GET_AMT);
		$scope.invPaidCount = response.data.requests.length;
		
		$scope.handleAddnlInfo();
		
		$scope.loading = false;

		$scope.getBal($scope.buyerInstnId);
	};

	$scope.fetchInstrDetails_failure = function(response) {
		var errMsg = response.data.resp_msg;
		if(isEmpty(errMsg)) {
			errMsg = "Error in fetching Invoice set for payment";
		}
		showError("errorBox", errMsg);

		$scope.loading = false;
	};

	$scope.fetchInstrDetails_error = function(response) {
		var errMsg = "Internal System Error";
		showError("errorBox", errMsg);
		$timeout(function(){
			$scope.loading = false;
		});
	};
	
	$scope.invokeFetchInstrAPI = function(reqData, successCallbackFn, failureCallbackFn, errorCallbackFn) {
		console.log("invokeFetchInstrAPI, reqData : " + JSON.stringify(reqData));
		var apiUrl = "/invoice/instruction/list";
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + apiUrl,
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			if(response.data.resp_code == "7000") {
				if(successCallbackFn) {
					javascript:successCallbackFn(response);
				}
			} else {
				if(failureCallbackFn) {
					javascript:failureCallbackFn(response);
				}
			}
		},
		function error(response) {
			if(errorCallbackFn) {
				javascript:errorCallbackFn(response);
			}
		});
	};

	$scope.getBal = function(buyer_id) {
		$scope.loading = true;
		var authData 			= Object.create(null);
		authData.req_instn_id	= $cookies['master_instn'];
		authData.party_instn_id	= buyer_id;
		authData.only_wallet_balance = "Y";
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/party/account/details/list",
			data: JSON.stringify(authData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				$scope.walBal = response.data.avail_bal;
				if(response.data.dr_cr_ind =="C") {
					$scope.fmtWalBal = get_formatted_data(response.data.avail_bal,AMOUNT,FUNC_GET_AMT);
				} else {
					$scope.fmtWalBal = "- "+get_formatted_data(response.data.avail_bal,AMOUNT,FUNC_GET_AMT);
				}
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in fetching account balance";
				}
				showError("errorBox", errMsg);
			}
			wallet_amt = response.data.avail_bal;
		}, function error(response) {
			var errMsg = "Internal System Error";
			showError("errorBox", errMsg);
			$timeout(function() {
				$scope.loading = false;
			}, 1000);
		});
	};
	
	$scope.handlePGFlow = function(reqData) {
		$scope.invokeCreatePymtInstrAPI(reqData, $scope.pgPymtCreateInstr_success, 
			$scope.createPymtInstr_failure, $scope.createPymtInstr_error);
	}
	
	$scope.invokeCreatePymtInstrAPI = function(reqData, successCallbackFn, failureCallbackFn, errorCallbackFn) {
		var subPath = "";
		if(isEmpty($scope.instr_id)){
			subPath = "/invoice/pymt/instruction/create";
			reqData.instr_data 					= $scope.instrData.instr_data; 
			reqData.instr_date 					= $scope.instrData.instr_date;
			reqData.remarks    					= $scope.instrData.remarks;
			reqData.pymt_instr_data.wallet_amt  = fmtWalBal;
		}else{
			subPath = "/invoice/pymt_instruction/create"
		}
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + subPath,
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			if(response.data.resp_code == "7000") {
				if(successCallbackFn) {
					javascript:successCallbackFn(response);
				}
			} else {
				if(failureCallbackFn) {
					javascript:failureCallbackFn(response);
				}
			}
		},
		function error(response) {
			if(errorCallbackFn) {
				javascript:errorCallbackFn(response);
			}
		});
	};
	
	$scope.pgPymtCreateInstr_success = function(response) {
		var pymtMode = response.data.pymt_instr_data.pymt_mode;
		
		$scope.loading = false;
		
		//2. Generate Hash and navigate to PG
		var pgAmt = Number(response.data.pymt_instr_data.instr_amt).toFixed(2);
		$scope.pgAmt = pgAmt;
		
		var pymtInstrId = response.data.pymt_instr_data.instr_id;
		$scope.pymt_instr_id = pymtInstrId;
		$scope.generateHash(pymtInstrId, pgAmt);
	};
	
	$scope.createPymtInstr_failure = function(response) {
		var errMsg = response.data.resp_msg;
		if(isEmpty(errMsg)) {
			errMsg = "Error in creating Payment Instruction";
		}
		showError("errorBox", errMsg);
		$scope.loading = false;
	};
	
	$scope.createPymtInstr_error = function(response) {
		showError("errorBox", "Internal System Error");
		$timeout(function(){
			$scope.loading = false;
		});
	};
	
	$scope.generateHash = function(pymtInstrId, pgAmt) {
		var reqData = {};
		reqData.instr_id = $scope.instr_id;
		
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/invoice/generate/hash",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				$scope.navigateToPG(pymtInstrId, pgAmt, response.data);
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in initiating Payment";
				}
				showError("errorBox", errMsg);
			}
		},
		function error(response) {
			showError("errorBox", "Internal System Error");
			$timeout(function(){
				$scope.loading = false;
			});
		});
	};
	
	$scope.navigateToPG = function(instrId, pymtAmt, respData) {
		var htmlContent = "";
		htmlContent += "<html><head><title>Payment Window</title></head>";
		htmlContent += "<body onload='document.getElementById(\"navToPgForm\").submit();'>";
		htmlContent += "<form id='navToPgForm' action='" + respData.pg_url + "' method='post' name='navToPgForm'>";
		htmlContent += "	<input type='hidden' value='request_payment' name='msg_name' id='msg_name'><br>";
		htmlContent += "	<input type='hidden' value='FP' name='id' id='id'><br>";
		htmlContent += "	<input type='hidden' value='" + $cookies['master_instn'] + "' name='merchant_id'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.merchant_name + "' name='merchant_display'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.party_id + "' name='consumer_ref'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.party_email + "' name='email'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.party_mobile + "' name='mobile_no'><br>";
		htmlContent += "	<input type='hidden' value='" + instrId + "' name='invoice'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.callback_success + "' name='callback_url'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.callback_failure + "' name='callback_failure_url'><br>";
		htmlContent += "	<input type='hidden' value='" + pymtAmt + "' name='invoice_amt' id='invoice_amt'><br>";
		htmlContent += "	<input type='hidden' value='" + pymtAmt + "' name='amount' id='amount'><br>";
		htmlContent += "	<input type='hidden' value='" + respData.msg_hash + "' name='sign' id='sign'><br>";
		htmlContent += "	<input type='hidden' value='N' id='iframe_flag' name='iframe'><br>";
		htmlContent += "</form>";
		htmlContent += "</body></html>";
		
		if(typeof Android !== 'undefined' ){
			Android.openPopup(htmlContent);
		} else {
			var newWindow = window.open('', '_blank', 'scrollbars=no,menubar=no,toolbar=no,location=no,status=no,titlebar=no');
			if(newWindow == undefined) {
				var reqData = {};
				reqData.seller_instn_id = $scope.sellerInstnId;
				reqData.buyer_instn_id = $scope.buyerInstnId;
				reqData.instr_id = $scope.instr_id;
				invoice.util.invokeInvoiceInstructionCancelApi($http, reqData, $scope.cancelInvoiceInstr_success, 
					$scope.cancelInvoiceInstr_failure, $scope.cancelInvoiceInstr_error);
				return;
			}
			
			newWindow.document.open();
			newWindow.document.write(htmlContent);
			newWindow.document.close();
			
			var pollTimer = window.setInterval(function() {
				if (newWindow.closed !== false) { // !== is required for compatibility with Opera
					window.clearInterval(pollTimer);
					console.log("handleWindowClosed");
					$scope.windowClosed(instrId, pymtAmt);
				}
			}, 1000);
		}
	};
	
	$scope.cancelInvoiceInstr_success = function(response) {
		$scope.loading = false;
		showError("genericErrorBox", "Could not proceed to payment gateway as popup is blocked. Kindly disable popup blocker to make a payment");
	};
	
	$scope.cancelInvoiceInstr_failure = function(response) {
		var errMsg = response.data.resp_msg;
		if(isEmpty(errMsg)) {
			errMsg = "Error in cancelling the Instruction";
		}
		showError("genericErrorBox", errMsg);
		$scope.loading = false;
	};
	
	$scope.cancelInvoiceInstr_error = function(response) {
		debugger;
		showError("genericErrorBox", "Internal Server Error");
		$timeout(function(){
			$scope.loading = false;
		});
	};
	
	$scope.androidEnquireFun = function(){
		console.log("enquire");
		$scope.enquiryPayment($scope.pymt_instr_id,$scope.pgAmt);
	};
	
	$scope.windowClosed = function(instrId, pymtAmt) {
		$timeout(function() {
			$scope.enquiryPayment(instrId, pymtAmt);
		}, 1000);
	};
	
	$scope.enquiryPayment = function(instrId, pymtAmt) {
		$scope.loading = true;
		
		var reqData = {};
		reqData.merchant_id = $cookies['master_instn'];
		reqData.reference = instrId;
		console.log("enquiryPayment, reqData : " + JSON.stringify(reqData));
		
		$http({
			method : "POST",
			url : constructApiUrl(invoice.cnst.api_url.INVOICE_PAYMENT_INQUIRE),
			data : JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "0000") {
				var addnlInfo = {};
				addnlInfo.pymtRef = response.data.payment_ref;
				addnlInfo.partialAmtPaid = response.data.total_amt;
				addnlInfo.pgPymtMode = "";
				
				var enqStatus = response.data.pymt_status;
				if(enqStatus === "C") {
					addnlInfo.pgPymtMode = response.data.pymt_address;
					$scope.statusFlg = "S";
				} else {
					$scope.statusFlg = "F";
				}
				
				$scope.addnlInfo = addnlInfo;
					
				$scope.hidePgReferenceData();
				$scope.hidePartialPymtData();
				$scope.fetchInstrDetails();
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in retrieving payment status";
				}
				showError("errorBox", errMsg);
			}
		}, function error(response) {
			showError("errorBox", "Internal System Error");
			$timeout(function(){
				$scope.loading = false;
			});
		});
	};
}]);