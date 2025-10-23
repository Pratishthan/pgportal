angular.module('theme.demos.invoicePaymentCtrl', ['datatables', 'datatables.buttons'])
.controller('invoicePaymentCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
	

	$scope.init = function() {
		var url = window.location.href;
		console.log(url);
		$scope.instr_id = getParameterByName("instr_id", url);
		$scope.buyerInstnId = getParameterByName("bId", url);
		$scope.sellerInstnId = getParameterByName("sId", url);
		$scope.menuName = getParameterByName("menuName", url);
		$scope.instr_data_set =getParameterByName("instr_data_set", url);
		$scope.walBal = 0.00;
		$scope.totalAmt = 0.00;
		$scope.payFromAcFlg = false;
		$scope.creatPymtInstrFlg = false;
		$scope.showPymtInstrFlg = false;
		
		$scope.disablePayFromAcBtn = true;
		$scope.disableCreatePymtInstrBtn = true;
		$scope.disableCancelBtn = true;
		$scope.instrCreated     = true;
		$scope.agentNameMap = [];
		
		if(!isEmpty($scope.instr_data_set) && $scope.instr_data_set == "Y"){
			$scope.instr_data_key = getParameterByName("ref", url);
			if(!isEmpty($scope.instr_data_key) && $rootScope.checkData($scope.instr_data_key)){
				$scope.instrData 	 = $rootScope.retrieveData($scope.instr_data_key);
				$rootScope.clearData($scope.instr_data_key);
				console.log("instr data "+JSON.stringify($scope.instrData));
				$scope.instrCreated  = false;
				
				$scope.buyerInstnId  = $scope.instrData.buyer_instn_id;
				$scope.sellerInstnId = $scope.instrData.seller_instn_id;
				$scope.totalAmt 	 = $scope.instrData.tot_inst_amt;
				$scope.fmtTotalAmt 	 = get_formatted_data($scope.instrData.tot_inst_amt,AMOUNT,FUNC_GET_AMT);
				$scope.getBal($scope.buyerInstnId);
			}else{
				console.log("logout user ");
				$scope.logoutUser();
			}
		}else{

			$scope.fetchInstrDetails();				
		}
		if ($scope.sellerInstnId == $cookies['xinstn_id']) {
			$scope.hidePgPymtModeFlg = true;
			$scope.dfltPaymentMode = "S";
		} else {
			$scope.hidePgPymtModeFlg = false;
			$scope.dfltPaymentMode = "P";
		}
	};
		
	$scope.getBal = function(buyer_id) {
		$scope.loading = true;
		var authData 			= Object.create(null);
		authData.req_instn_id	= $cookies['master_instn'];
		authData.party_instn_id	= buyer_id;
		authData.only_wallet_balance="Y";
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
					$scope.walBalUsable = $scope.walBal;
				} else {
					$scope.fmtWalBal = "- "+get_formatted_data(response.data.avail_bal,AMOUNT,FUNC_GET_AMT);
					$scope.walBalUsable = 0.0;
				}
				
				$scope.handleBtnAccess();
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in fetching account balance";
				}
				showError("errorBox", errMsg);
				//$("#errorBox").html(get_formatted_data(errMsg,'',WARNING)).removeClass("success-found hidden").addClass("error-found ");	
			}
			wallet_amt = response.data.avail_bal;
		}, function error(response) {
			var errMsg = "Internal System Error";
			//$("#errorBox").html(get_formatted_data(errMsg,'',WARNING)).removeClass("success-found hidden").addClass("error-found ");	
			showError("errorBox", errMsg);
			$timeout(function() {
				$scope.loading = false;
			}, 1000);
		});
	};
	
	$scope.handleBtnAccess = function() {	
		$scope.fetchAuthorizedAgents();
		if ($scope.totalAmt <= $scope.walBal) {
			$scope.payFromAcFlg = true;
			$scope.creatPymtInstrFlg = false;
			
			$scope.disablePayFromAcBtn = false;
			$scope.disableCreatePymtInstrBtn = true;
		} else {
			var bal = Number($scope.totalAmt - $scope.walBal).toFixed(2);
			$scope.balAmtFmt = get_formatted_data(bal,AMOUNT,FUNC_GET_AMT);
			$scope.balAmt = bal;
			
			$scope.pymtMode = $scope.dfltPaymentMode;
			$scope.chequeAmt = $scope.balAmt;
			
			$scope.payFromAcFlg = false;
			$scope.creatPymtInstrFlg = true;
			$scope.showPymtInstrFlg = true;
			
			$scope.disablePayFromAcBtn = true;
			$scope.disableCreatePymtInstrBtn = false;
			
			$scope.handlePymtModeOnChange();
		}
		
		$scope.disableCancelBtn = false;
	}
	
	$scope.fetchAuthorizedAgents = function() {
		$scope.loading = true;
		clearError("errorBox");
		$scope.agentNameMap = [];
		var reqData = {};
		reqData.sub_party_instn_id = $scope.buyerInstnId;
		console.log("fetchAuthorizedAgents, reqData : " + JSON.stringify(reqData));
		
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/sub/party/agent/fetch/list",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				var loggedInUser = $cookies['xfmt_user_id'];
				console.log(JSON.stringify(response.data.requests));
				var agentsData = response.data.requests;
				var agentCheckReqd = false;
				if ($scope.sellerInstnId == $cookies['xinstn_id']) {
					agentCheckReqd = true;
				}
				var agentExists = false;
				for(var i in agentsData) {
					$scope.agentNameMap.push(agentsData[i].fmt_id);
					if(agentCheckReqd && loggedInUser == agentsData[i].fmt_id){
						agentExists = true;
						break;
					}
				}
				
				$scope.populateAgentInfo("cashAgentName", agentCheckReqd, agentExists, loggedInUser);
				$scope.populateAgentInfo("chequeAgentName", agentCheckReqd, agentExists, loggedInUser);
				$scope.populateAgentInfo("walletAgentName", agentCheckReqd, agentExists, loggedInUser);
				$scope.populateAgentInfo("pgAgentName", agentCheckReqd, agentExists, loggedInUser);
			}else if(response.data.resp_code == "7340") {
				showError("errorBox", "No authorized agents found");
				$scope.disablePayFromAcBtn = true;
				$scope.disableCreatePymtInstrBtn = true;
				$scope.disableCancelBtn = false;
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in fetching authorized agents";
				}
				showError("errorBox", errMsg);
			}
		},
		function error(response) {
			var errMsg = "Internal System Error";
			showError("errorBox", errMsg);
			$timeout(function(){
				$scope.loading = false;
			});
		});
	};
	
	$scope.populateAgentInfo = function(fieldId, agentCheckReqd, agentExists, loggedInUser) {
		var agentsNameMapLen = $scope.agentNameMap.length;
		if(agentsNameMapLen == 0) {
			//console.log("length check");
			showError("errorBox", "No authorized agents found");
			$scope.disablePayFromAcBtn = true;
			$scope.disableCreatePymtInstrBtn = true;
			$scope.disableCancelBtn = false;
			return;
		} else if(agentsNameMapLen == 1) {
			$("#" + fieldId).prop('disabled', true);
			$("#" + fieldId).val($scope.agentNameMap[0]);
		} else {
			$("#" + fieldId).autocomplete({
				source: $scope.agentNameMap,
				minlength: 2
			});
		}
		
		if (agentCheckReqd) {
			if (agentExists) {
				$("#" + fieldId).prop('disabled', true);
				$("#" + fieldId).val(loggedInUser);
				$scope[fieldId] = loggedInUser;
			} else {
				showError("errorBox", "No authorized agents found");
				$scope.disablePayFromAcBtn = true;
				$scope.disableCreatePymtInstrBtn = true;
				$scope.disableCancelBtn = false;
			}
		}
	};
    
	$scope.fetchInstrDetails = function() {
		$scope.loading = true;
		clearError("errorBox");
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
		
		console.log("fetchInstrDetails, reqData : " + JSON.stringify(reqData));
		
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/invoice/instruction/list",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				$scope.totalAmt = response.data.total_instr_amt;
				$scope.fmtTotalAmt = get_formatted_data(response.data.total_instr_amt,AMOUNT,FUNC_GET_AMT);
				$scope.getBal($scope.buyerInstnId);
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in fetching Invoice set for payment";
				}
				showError("errorBox", errMsg);
			}
		},
		function error(response) {
			var errMsg = "Internal System Error";
			showError("errorBox", errMsg);
			$timeout(function(){
				$scope.loading = false;
			});
		});
	};

	$scope.routeToSuccessPage = function(pymtMode, addnlInfo) {
		var key = Date.now() + Math.random();
		var jsonVal = {
			"instr_id" : $scope.instr_id,
			"bId" : $scope.buyerInstnId,
			"sId" : $scope.sellerInstnId,
			"pymtMode" : pymtMode,
			"addnlInfo" : addnlInfo ? addnlInfo : {},
			"statusFlg" : "S"
		};
		
		$rootScope.storeData(key, jsonVal);
		
		var hrefVal = "#/invoice_payment_success?ref=" + key;
		
		var anchorElem = document.getElementById("invPaySuccessLink");
		anchorElem.setAttribute("href", hrefVal);
		anchorElem.click();
	};
	
	$scope.routeToInterimPage = function(pymtMode, addnlInfo) {
		var key = Date.now() + Math.random();
		var jsonVal = {
			"instr_id" : $scope.instr_id,
			"inv_instr_data" :$scope.instrData,
			"bId" : $scope.buyerInstnId,
			"sId" : $scope.sellerInstnId,
			"pymtMode" : pymtMode,
			"addnlInfo" : addnlInfo ? addnlInfo : {},
			"statusFlg" : "I"
		};
		
		$rootScope.storeData(key, jsonVal);
		
		var hrefVal = "#/invoice_payment_success?ref=" + key;
		
		var anchorElem = document.getElementById("invPaySuccessLink");
		anchorElem.setAttribute("href", hrefVal);
		anchorElem.click();
	};
	
	$scope.payFromAcct = function() {
		$scope.loading = true;
		clearError("errorBox");
		clearError("errorBoxPymtOtherModes");
		
		$scope.disablePayFromAcBtn = true;
		$scope.disableCreatePymtInstrBtn = true;
		$scope.disableCancelBtn = true;
		var subPath = "";
		var reqData = {};
		
		if($scope.instrCreated){
			reqData.seller_instn_id = $scope.sellerInstnId; // $cookies['master_instn'];
			reqData.buyer_instn_id = $scope.buyerInstnId;
			reqData.instr_id = $scope.instr_id;
			
			subPath = "/invoice/instruction/match"
		}else{
			reqData = $scope.instrData;
			subPath = "/invoice/instruction/create/match"
		}
		reqData.pymt_instr_data = {};
		reqData.pymt_instr_data.instr_date = $rootScope.formatDate(new Date(), "yyyy-MM-dd");
		reqData.pymt_instr_data.inv_instr_id = $scope.instr_id;
		
		reqData.pymt_instr_data.instr_type = "FP";
		
		var instrAmt = Number($scope.totalAmt).toFixed(2);
		reqData.pymt_instr_data.instr_amt = instrAmt;
		reqData.pymt_instr_data.pymt_mode = "W";
		reqData.pymt_instr_data.ext_instr_ref = "Payment via Account";

		reqData.pymt_instr_data.agent_id = $("#walletAgentName").val();
		console.log("payFromAcct, reqData : " + JSON.stringify(reqData));
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + subPath,
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				/*$("#errorBox").html(get_formatted_data("Invoice Set paid successfully", MESSAGE,'',SUCCESS))
					.removeClass("success-found hidden").addClass("error-found ");*/
				if(!$scope.instrCreated){
					$scope.instr_id = response.data.instr_id;
				}
				$scope.routeToSuccessPage("A");
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Error in making payment for the Invoice set";
				}
				showError("errorBox", errMsg);
				$scope.disableCancelBtn = false;
			}
		},
		function error(response) {
			showError("errorBox", "Internal System Error");
			$scope.disableCancelBtn = false;
			$timeout(function(){
				$scope.loading = false;
			});
		});
	};
	
	$scope.clearChequeFields = function() {
		$scope.chequeAmt = "";
		$scope.chequeNo = "";
		$scope.bankName = "";
		$scope.bankIFSC = "";
		$scope.chequeRemarks= "";
	};
	
	$scope.enableDisableChequeFields = function(disableFlg) {
		$("#chequeAmt").prop('disabled', disableFlg);
		$("#chequeNo").prop('disabled', disableFlg);
		$("#bankName").prop('disabled', disableFlg);
		$("#bankIFSC").prop('disabled', disableFlg);
		$("#chequeRemarks").prop('disabled', disableFlg);
	};
	
	$scope.clearCashFields = function() {
		$scope.cashAmt = "";
		$scope.cashRemarks= "";
	};
	
	$scope.enableDisableCashFields = function(disableFlg) {
		$("#cashAmt").prop('disabled', disableFlg);
		$("#cashRemarks").prop('disabled', disableFlg);
	};

	$scope.clearPGFields = function() {
		$scope.pgAmt = "";
	};

	$scope.enableDisablePaytmFields = function(disableFlg) {
		$("#pgAmt").prop('disabled', disableFlg);
	};
	
	$scope.enableField = function(fieldId) {
		$(fieldId).prop('disabled', false);
	};
	
	$scope.disableField = function(fieldId) {
		$(fieldId).prop('disabled', true);
	};
	
	$scope.handlePymtModeOnChange = function() {
		$scope.clearChequeFields();
		$scope.clearCashFields();
		$scope.clearPGFields();

		var pymtMode = $scope.pymtMode;
		if (pymtMode === "S") { //Cash
			$scope.enableDisableCashFields(false);
			$scope.enableDisableChequeFields(true);
			$scope.enableDisablePaytmFields(true);
			
			$scope.cashAmt = $scope.balAmt;
		} else if (pymtMode === "Q") { //Cheque
			$scope.enableDisableCashFields(true);
			$scope.enableDisablePaytmFields(true);
			$scope.enableDisableChequeFields(false);
			
			$scope.chequeAmt = $scope.balAmt;
		} else if (pymtMode === "P") { //Paytm
			$scope.enableDisableCashFields(true);
			$scope.enableDisableChequeFields(true);
			$scope.enableDisablePaytmFields(false);
			
			$scope.pgAmt = $scope.balAmt;
		}
	};
	
	$scope.validatePymtInstr = function() {
		var pymtMode = $scope.pymtMode;
		if (pymtMode === "S") { //Cash
			if (isEmpty($scope.cashAmt)) {
				showError("errorBoxPymtOtherModes", "Amount for cash payment mode cannot be empty");
				return false;
			}
			if (isNaN($scope.cashAmt)) {
				showError("errorBoxPymtOtherModes", "Enter a valid amount for cash payment mode");
				return false;
			}
			
			if (Number($scope.cashAmt) < Number($scope.balAmt)) {
				showError("errorBoxPymtOtherModes", "Amount for cash payment mode cannot be less than balance amount");
				return false;
			}
			
			if (isEmpty($("#cashAgentName").val())) {
				showError("errorBoxPymtOtherModes", "Invalid agent");
				return false;
			}
		} else if (pymtMode === "Q") { //Cheque
			if (isEmpty($scope.chequeAmt)) {
				showError("errorBoxPymtOtherModes", "Amount for cheque payment mode cannot be empty");
				return false;
			}
			if (isNaN($scope.chequeAmt)) {
				showError("errorBoxPymtOtherModes", "Enter a valid amount for cheque payment mode");
				return false;
			}
			
			if (Number($scope.chequeAmt) < Number($scope.balAmt)) {
				showError("errorBoxPymtOtherModes", "Amount for cheque payment mode cannot be less than balance amount");
				return false;
			}
			
			if (isEmpty($scope.chequeNo)) {
				showError("errorBoxPymtOtherModes", "Invalid value for cheque number");
				return false;
			}
			
			if (isEmpty($scope.bankName)) {
				showError("errorBoxPymtOtherModes", "Invalid value for Bank Name");
				return false;
			}
			
			if (isEmpty($scope.bankIFSC)) {
				showError("errorBoxPymtOtherModes", "Invalid value for Bank IFSC");
				return false;
			}
			
			if (isEmpty($("#chequeAgentName").val())) {
				showError("errorBoxPymtOtherModes", "Invalid agent");
				return false;
			}
		}
	}
	
	$scope.handleExtPymt = function() {
		var pymtMode = $scope.pymtMode;
		if (pymtMode === "S" || pymtMode === "Q") { //Cash or Cheque
			$scope.creatPymtInstr();
		} else if (pymtMode === "P") {//Payment via PG
			$scope.handlePaytm();
		}
	}
	
	$scope.validatePymtViaPg = function() {
		var pgAmt = $scope.pgAmt;
		if (isEmpty(pgAmt)) {
			showError("errorBoxPymtOtherModes", "Amount cannot be empty");
			return false;
		}
		if (isNaN(pgAmt)) {
			showError("errorBoxPymtOtherModes", "Enter a valid amount");
			return false;
		}
		
		if (Number(pgAmt) < Number($scope.balAmt)) {
			showError("errorBoxPymtOtherModes", "Amount cannot be less than balance amount");
			return false;
		}
	};
	
	$scope.handlePaytm = function() {
		$scope.loading = true;

		clearError("errorBox");
		clearError("errorBoxPymtOtherModes");
		
		if ($scope.validatePymtViaPg() == false) {
			$scope.loading = false;
			return;
		}
		
		$scope.disablePayFromAcBtn = true;
		$scope.disableCreatePymtInstrBtn = true;
		$scope.disableCancelBtn = true;
				
		//1. Create payment instruction
		var reqData = {};
		reqData.seller_instn_id = $scope.sellerInstnId;
		reqData.buyer_instn_id = $scope.buyerInstnId;
		reqData.pymt_instr_data = {};
		reqData.pymt_instr_data.instr_date = $rootScope.formatDate(new Date(), "yyyy-MM-dd");
		reqData.pymt_instr_data.inv_instr_id = $scope.instr_id;
		
		reqData.pymt_instr_data.instr_type = "FP";
		
		var pgAmt = Number($scope.pgAmt).toFixed(2);
		reqData.pymt_instr_data.instr_amt = pgAmt;
		reqData.pymt_instr_data.pymt_mode = $scope.pymtMode;
		reqData.pymt_instr_data.ext_instr_ref = "Payment via PG";
		reqData.pymt_instr_data.agent_id = $("#pgAgentName").val();
		
		console.log("handlePaytm, reqData : " + JSON.stringify(reqData));
		if($scope.instrCreated){
			$scope.routeToInterimPage($scope.pymtMode, reqData);	
		}else{
			$scope.invokeCreatePymtInstrAPI(reqData, $scope.pgPymtCreateInstr_Success, 
					$scope.createPymtInstr_Failure, $scope.createPymtInstr_Error);	
		}
		
	};
	
	$scope.pgPymtCreateInstr_Success = function(response) {
		var pymtMode = response.data.pymt_instr_data.pymt_mode;
		var key = Date.now() + Math.random();
		var jsonVal = {
			"instr_id" : $scope.instr_id,
			"bId" : $scope.buyerInstnId,
			"sId" : $scope.sellerInstnId,
			"pymtMode" : pymtMode,
			"instr_amt" : response.data.pymt_instr_data.instr_amt,
			"pymtInstrRef" : response.data.pymt_instr_data.instr_id,
			"pymtAmt" : response.data.pymt_instr_data.instr_amt,
			"addnlInfo" : response.data ? response.data : {},
			"statusFlg" : "P"
		};
		
		$rootScope.storeData(key, jsonVal);
		
		var hrefVal = "#/invoice_payment_success?ref=" + key;
		
		var anchorElem = document.getElementById("invPaySuccessLink");
		anchorElem.setAttribute("href", hrefVal);
		anchorElem.click();
	};
	
	
	$scope.creatPymtInstr = function() {
		$scope.loading = true;
		clearError("errorBox");
		clearError("errorBoxPymtOtherModes");
		
		if ($scope.validatePymtInstr() == false) {
			$scope.loading = false;
			return;
		}
		
		$scope.disablePayFromAcBtn = true;
		$scope.disableCreatePymtInstrBtn = true;
		$scope.disableCancelBtn = true;
		
		var reqData = {};
		reqData.seller_instn_id = $scope.sellerInstnId;
		reqData.buyer_instn_id = $scope.buyerInstnId;
		reqData.pymt_instr_data = {};
		reqData.pymt_instr_data.instr_date = $rootScope.formatDate(new Date(), "yyyy-MM-dd");
		reqData.pymt_instr_data.inv_instr_id = $scope.instr_id;
		
		var pymtMode = $scope.pymtMode;
		if (pymtMode === "S") { //Cash
			reqData.pymt_instr_data.instr_type = "OSS";
			reqData.pymt_instr_data.instr_amt = $scope.cashAmt;
			reqData.pymt_instr_data.pymt_mode = pymtMode;
			reqData.pymt_instr_data.ext_instr_ref = "Paid via Cash";
			reqData.pymt_instr_data.remarks = $scope.cashRemarks;
			reqData.pymt_instr_data.agent_id = $("#cashAgentName").val();
		} else if (pymtMode === "Q") { //Cheque
			reqData.pymt_instr_data.instr_type = "OSS";
			reqData.pymt_instr_data.instr_amt = $scope.chequeAmt;
			reqData.pymt_instr_data.pymt_mode = pymtMode;
			var addnl_info = {};
			addnl_info.cheque_no = $scope.chequeNo;
			addnl_info.bank_name = $scope.chequeNo;
			addnl_info.bank_ifsc = $scope.bankIFSC;
			reqData.pymt_instr_data.addnl_info =  JSON.stringify(addnl_info);
			var extRefData = "Cheque No: " + $scope.chequeNo + " - Bank Name: " + $scope.bankName + " - Bank IFSC: " + $scope.bankIFSC;
			reqData.pymt_instr_data.ext_instr_ref = extRefData;
			reqData.pymt_instr_data.remarks = $scope.chequeRemarks;
			reqData.pymt_instr_data.agent_id = $("#chequeAgentName").val();
		}
		
		console.log("creatPymtInstr, reqData : " + JSON.stringify(reqData));
		
		$scope.invokeCreatePymtInstrAPI(reqData, $scope.createPymtInstr_Success, 
			$scope.createPymtInstr_Failure, $scope.createPymtInstr_Error);
	};
	
	$scope.createPymtInstr_Success = function(response) {
		var pymtMode = response.data.pymt_instr_data.pymt_mode;
		
		$scope.disableOtherPymtModesSection();
		$scope.loading = false;
		
		var addnlInfo = {};
		addnlInfo.partialAmtPaid = response.data.pymt_instr_data.instr_amt;
		$scope.routeToSuccessPage(pymtMode, addnlInfo);
	};
	
	$scope.createPymtInstr_Failure = function(response) {
		var errMsg = response.data.resp_msg;
		if(isEmpty(errMsg)) {
			errMsg = "Error in creating Payment Instruction";
		}
		showError("errorBoxPymtOtherModes", errMsg);
		$scope.disableCancelBtn = false;
		$scope.loading = false;
	};
	
	$scope.createPymtInstr_Error = function(response) {
		showError("errorBoxPymtOtherModes", "Internal System Error");
		$scope.disableCancelBtn = false;
		$timeout(function(){
			$scope.loading = false;
		});
	};
	
	$scope.invokeCreatePymtInstrAPI = function(reqData, successCallbackFn, failureCallbackFn, errorCallbackFn) {
		var subPath = "";
		console.log($scope.instrCreated);
		if($scope.instrCreated){
			subPath = "/invoice/pymt_instruction/create";
		}else{
			subPath = "/invoice/pymt/and/instr/create";
			reqData.instr_data 					= $scope.instrData.instr_data; 
			reqData.instr_date 					= $scope.instrData.instr_date;
			reqData.remarks    					= $scope.instrData.remarks;
			reqData.pymt_instr_data.wallet_amt  = $scope.walBalUsable;
		}
		console.log("pymt instr data "+ JSON.stringify(reqData))
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + subPath,
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			if(response.data.resp_code == "7000") {
				if(!$scope.instrCreated){
					$scope.instr_id = response.data.instr_id;
				}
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
	
	$scope.cancelInstr = function() {
		$scope.loading = true;
		clearError("errorBox");
		clearError("errorBoxPymtOtherModes");
		
		$scope.disablePayFromAcBtn = true;
		$scope.disableCreatePymtInstrBtn = true;
		$scope.disableCancelBtn = true;
		if($scope.instrCreated){
			var reqData = {};
			reqData.seller_instn_id = $scope.sellerInstnId; // $cookies['master_instn'];
			reqData.buyer_instn_id = $scope.buyerInstnId;
			reqData.instr_id = $scope.instr_id;		
			console.log("cancelInstr, reqData : " + JSON.stringify(reqData));
			
			var arr = window.location.pathname.split('/');
			var path = '/' + arr[1];
			$http({
				method: "POST",
				url: path + "/invoice/instruction/delete",
				data: JSON.stringify(reqData),
				dataType: 'json'
			}).then(function success(response) {
				$scope.loading = false;
				if(response.data.resp_code == "7000") {
					$scope.disableOtherPymtModesSection();
					showSuccess("errorBox","Invoice Set cancelled successfully");
				} else {
					var errMsg = response.data.resp_msg;
					if(isEmpty(errMsg)) {
						errMsg = "Error in cancelling the Invoice set";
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
		}else{
			$scope.disableOtherPymtModesSection();
			showSuccess("errorBox","Invoice Set cancelled successfully");
			$scope.loading = false;
			return;
		}
	};
	
	$scope.disableOtherPymtModesSection = function() {
		$scope.enableDisableCashFields(true);
		$scope.enableDisableChequeFields(true);
		$scope.enableDisablePaytmFields(true);
		$scope.disableField("input[name=pymtMode]");
	};
	
	$('#pgPymt_anchor').on('click', function(){
		$scope.pymtMode = "P";
		$scope.handlePymtModeOnChange();
	});
	
	$('#cashPymt_anchor').on('click', function(){
		$scope.pymtMode = "S";
		$scope.handlePymtModeOnChange();
	});
	
	$('#chequePymt_anchor').on('click', function(){
		$scope.pymtMode = "Q";
		$scope.handlePymtModeOnChange();
	});
	
}]);