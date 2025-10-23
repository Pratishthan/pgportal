angular.module('theme.demos.invoice_review_pymt', [])
.controller('invReviewPymtController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.loading = false;
	$scope.init = function() {
		$scope.loading = false;
		
		$scope.party_reqd = true;
		$scope.party_id = "";
		$scope.parties =  [];
		
		$scope.party_disable_flag = false;
		$rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","loading",null,"party_disable_flag");
			
		$rootScope.fetchAgentList($scope,"agent_id","errorBox","agent_id","loading");
		
		$scope.pymt_instr_list = [];
		
		$scope.modalPymtInstrData = {};
		
		$scope.hideBuyerNameDataColumn = true;
		$scope.hideAgentNameDataColumn = true;
	};
	
	$scope.pymt_mode_desc_map = {
		"S" : "Cash",
		"Q" : "Cheque",
		"N" : "NEFT/IMPS/RTGS"
	}
	
	$scope.review_action_verb_map = {
		"Approve" : "approved",
		"Reject" : "rejected"
	}
	
	$scope.clear = function(name) {
		$('input[name='+name+']').val('');
	};
	//TODO: Check as to why this function is there.
	/*$scope.reloadCtrlr = function(){
		$("#errorBox1").html(" ");
		$route.reload();
	};*/
	
	$scope.checkParams = function() {
		clearError("errorBox");
		var isPartyIdEmpty = isEmpty($("#party_id").val());
		var isAgentIdEmpty = isEmpty($("#agent_id").val());
		
		$scope.hideBuyerNameDataColumn = true;
		$scope.hideAgentNameDataColumn = true;
		
		if (isPartyIdEmpty && isAgentIdEmpty) {
			showError("errorBox", "Please select either Buyer Name or Agent Name");
			return false;
		}
		
		//Agent Name would be provided so hide buyer name column and show agent name column
		if (isPartyIdEmpty) {
			$scope.hideBuyerNameDataColumn = false;
			$scope.hideAgentNameDataColumn = true;
		}
		
		//Agent Name would be provided so show buyer name column and hide agent name column
		if (isAgentIdEmpty) {
			$scope.hideBuyerNameDataColumn = true;
			$scope.hideAgentNameDataColumn = false;
		}
		
		if(isEmpty($("#date_range").html())) {
			showError("errorBox", "Please select Date Range");
			return false;
		}
		
		return true;
	};
	
	$scope.searchPymtInstr = function () {
		if($scope.checkParams() == false){
			return;
		}
		
		var dates = $("#date_range").html().replace(" to ", ",").split(",");
		var reqData = {
			"seller_instn_id" : $cookies['master_instn'],
			"buyer_instn_id" : $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val()),
			"instr_from_date" : dates[0],
			"instr_end_date" : dates[1],
			"agent_id" : $("#agent_id").val(),
			"instr_status" : "submitted",
			"instr_type" : "OSS"
		};
		
		console.log("reqData : " + JSON.stringify(reqData));
		
		var url = "/invoice/pymt_instruction/list";
		
		$rootScope.CommonServerCall(reqData, url, $scope.searchPymtInstr_success, $scope.searchPymtInstr_failure);
	};
	
	$scope.searchPymtInstr_success = function(responseData) {
		if(responseData.resp_code == "7000") {
			var pymtInstrListData = responseData.requests;
			
			for (var i in pymtInstrListData) {
				pymtInstrListData[i].fmt_instr_amt = get_formatted_data(pymtInstrListData[i].instr_amt,AMOUNT);
				pymtInstrListData[i].fmt_instr_date = get_formatted_data(pymtInstrListData[i].instr_date,DATE);
				pymtInstrListData[i].fmt_pymt_mode = $scope.pymt_mode_desc_map[pymtInstrListData[i].pymt_mode];
				pymtInstrListData[i].showApprove = true;
				pymtInstrListData[i].showReject = true;
			}
			if(pymtInstrListData.length >= 20){
				$scope.pymt_instr_list = pymtInstrListData;
            }else{
                $timeout(function() {
                	$scope.pymt_instr_list = pymtInstrListData;
                }, 50);
            }
		} else {
			if(isEmpty(responseData.resp_msg)) {
				$scope.alertBoxError = "Payments could not be fetched successfully.";
			} else {
				$scope.alertBoxError = responseData.resp_msg;
			}
			$("#alertBox").modal("show");
		}
	};
	
	$scope.searchPymtInstr_failure = function(responseData) {
		$scope.alertBoxError = "Internal Server Error.";
		$("#alertBox").modal("show");
		$timeout(function() {
			$scope.loading = false;
		}, 1000);
	};
	
	$scope.resetDialogData = function() {
		$scope.modalPymtInstrData.action = "";
		$scope.modalPymtInstrData.instrId = "";
		$scope.modalPymtInstrData.pymtMode = "";
		$scope.modalPymtInstrData.instrAmt = "";
		$scope.modalPymtInstrData.fmt_instrAmt = "";
		$scope.modalPymtInstrData.verifiedInstrAmt = "";
		$scope.modalPymtInstrData.verificationRemarks = "";
		$scope.modalPymtInstrData.dtlsBlk = false;
		$scope.modalPymtInstrData.remarksBlk = true;
		$scope.modalPymtInstrData.pymtInstrLoading = false;
		$scope.modalPymtInstrData.disableSubmitBtn = false;
		$scope.modalPymtInstrData.recIndex	= -1;
		
		$("#pymtInstrErrorBox").html("").removeClass("error-found ").addClass("hidden");
	}
	
	$scope.showDialog = function(index, status) {
		var pymtInstrData = $scope.pymt_instr_list[index];
		console.log("reviewPymtStr, pymtInstrData : " + pymtInstrData);
		
		$scope.resetDialogData();
		
		$scope.modalPymtInstrData.recIndex = index;
		$scope.modalPymtInstrData.action = status;
		$scope.modalPymtInstrData.instrId = pymtInstrData.instr_id;
		$scope.modalPymtInstrData.pymtMode = pymtInstrData.fmt_pymt_mode;
		$scope.modalPymtInstrData.instrAmt = pymtInstrData.instr_amt;
		$scope.modalPymtInstrData.fmt_instrAmt = get_formatted_data(pymtInstrData.instr_amt, AMOUNT, FUNC_GET_AMT);
		$scope.modalPymtInstrData.verifiedInstrAmt = pymtInstrData.instr_amt;
		$scope.modalPymtInstrData.verificationRemarks = "";
		$scope.modalPymtInstrData.remarksBlk = true;
		$scope.modalPymtInstrData.sellerInstnId = pymtInstrData.seller_instn_id;
		$scope.modalPymtInstrData.buyerInstnId = pymtInstrData.buyer_instn_id;
		
		$scope.modalPymtInstrData.dtlsBlk = false;
		if ("S" === pymtInstrData.pymt_mode && "approve" === status.toLowerCase()) {
			$scope.modalPymtInstrData.dtlsBlk = true;
		}
				
		$scope.modalPymtInstrData.pymtInstrLoading = false;
		$scope.modalPymtInstrData.disableSubmitBtn = false;
		$("#pymtInstrErrorBox").html("").removeClass("error-found ").addClass("hidden");
		
		$("#verficationBox").modal("show");
	}
	
	$scope.reviewPymtStr = function () {
		var action = $scope.modalPymtInstrData.action;
		console.log("reviewPymtStr, pymtInstrData : " + JSON.stringify($scope.modalPymtInstrData));
		
		$("#pymtInstrErrorBox").html("").removeClass("error-found ").addClass("hidden");
		
		if ($scope.modalPymtInstrData.verifiedInstrAmt > $scope.modalPymtInstrData.instrAmt) {
			$("#pymtInstrErrorBox").html("<i class='fa fa-warning'></i>Verified amount cannot be more than original amount").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}
		
		$scope.modalPymtInstrData.pymtInstrLoading = true;
		$scope.modalPymtInstrData.disableSubmitBtn = true;
		
		var reqData = {
			"seller_instn_id" : $scope.modalPymtInstrData.sellerInstnId,
			"buyer_instn_id" : $scope.modalPymtInstrData.buyerInstnId,
			"instr_id" : $scope.modalPymtInstrData.instrId,
			"instr_amt" : $scope.modalPymtInstrData.verifiedInstrAmt,
			"remarks" : $scope.modalPymtInstrData.verificationRemarks
		};
				
		console.log("reqData : " + JSON.stringify(reqData));
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/invoice/pymt_instruction/review/" + action.toLowerCase(),
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function mySuccess(response) {
			$scope.modalPymtInstrData.pymtInstrLoading = false;
			console.log("reviewInvPymtStr success response : " + JSON.stringify(response));
			if(response.data.resp_code == "7000") {
				$scope.pymt_instr_list.splice($scope.modalPymtInstrData.recIndex, 1);
				
				var alertMsg = "Payment " + $scope.review_action_verb_map[action] + " successfully";
				$("#pymtInstrErrorBox").html("").removeClass("error-found ").addClass("hidden");				
				$("#pymtInstrErrorBox").html("<i class='fa fa-check'></i>" + alertMsg).removeClass("success-found  hidden").addClass("success-found");
			} else {
				var alertMsg = "";
				if(isEmpty(response.data.resp_msg)) {
					alertMsg = "Payment could not be " + $scope.review_action_verb_map[action] + " successfully";
				} else {
					alertMsg = response.data.resp_msg;
				}
				$("#pymtInstrErrorBox").html("<i class='fa fa-warning'></i>" + alertMsg).removeClass("success-found  hidden").addClass("error-found ");
			}
		}, function myError(response) {
			$scope.alertBoxError = "Internal Server Error.";
			$("#pymtInstrErrorBox").modal("show");
			$timeout(function() {
				$scope.modalPymtInstrData.pymtInstrLoading = false;
			}, 1000);
		});
	};
	
	 $scope.clearForm = function() {
		 if($scope.party_disable_flag != true) {
				$scope.party_id = "";
			}
		 $scope.agent_id = "";
		 $scope.pymt_instr_list = "";
		 $scope.date_range = cb(moment().subtract(0, 'days'), moment());
		 $('#reportrange').daterangepicker(date_values.date_range, cb); 
     }
	
	 date_values = {
				"date_range" : {	 
					"startDate": moment().subtract(0, 'days'),
					"endDate": moment(),
					"ranges": {
					       	'Today': [moment(), moment()],
					         'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
					         'Last 7 Days': [moment().subtract(6, 'days'), moment()],
					         'Last 30 Days': [moment().subtract(29, 'days'), moment()],
					         'This Month': [moment().startOf('month'), moment().endOf('month')],
					         'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]	
					     }
				}
		 };
		 		
	 function cb(start, end) {
	    	 $scope.date_range_start = setDateStartForMoment(start).format('YYYY-MM-DD HH:mm:ss'); 
	    	 $scope.date_range_end   = setDateEndForMoment(end).format('YYYY-MM-DD HH:mm:ss');
	         $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));  
	    };
		 
	 $(function() {
	  	    cb(moment().subtract(0, 'days'), moment());
	  	    $('#reportrange').daterangepicker(date_values.date_range, cb);
	  	  });
	 
}]);