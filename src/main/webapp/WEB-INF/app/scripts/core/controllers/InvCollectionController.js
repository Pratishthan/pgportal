angular.module('theme.demos.inv_collection_ctrl', [])
    .controller('InvCollectionCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
    	
    	$scope.init = function(){
    		$scope.cons_amts = {};
    		$scope.cashDenomEntered = false;
    		$scope.showSplitUps = false;
    		$scope.tot_cash_denom = 0;
    		$scope.tot_cash_denom_for = get_formatted_data(0,AMOUNT,FUNC_GET_AMT);
    		$scope.remarks 		 = "";
    		$scope.alertBoxError = "";
    		$scope.alertBoxType  = "";
    		$scope.force_flag    = "N";
    		$scope.submitted     = false;
    		$scope.fetchInvCollectionData();
    	}
    	$scope.fetchInvCollectionData = function(){
    		clearError("errorBox");
    		var reqData = {};
    		$scope.loading = true;
    		$rootScope.CommonServerCall(reqData,'/inv/instr/coll/data',$scope.invCollData, $scope.resp_failure);
    	}
    	$scope.invCollData = function(response){
    		 if(response.resp_code == '7000'){
    			 $scope.showSplitUps = true;
    			 $scope.cons_amts = response.cons_amts;
    			 $scope.cons_amts.total_pymt_amt_for = get_formatted_data($scope.cons_amts.total_pymt_instr_amt,AMOUNT,FUNC_GET_AMT);
    			 $scope.cons_amts.total_cash_amt_for = get_formatted_data($scope.cons_amts.total_cash_amt,AMOUNT,FUNC_GET_AMT);
    			 $scope.cons_amts.total_cheque_amt_for = get_formatted_data($scope.cons_amts.total_cheque_amt,AMOUNT,FUNC_GET_AMT);
    			 $scope.cons_amts.total_pg_amt_for = get_formatted_data($scope.cons_amts.total_pg_amt,AMOUNT,FUNC_GET_AMT);
    			 $scope.cons_amts.total_account_amt_for = get_formatted_data($scope.cons_amts.total_account_amt,AMOUNT,FUNC_GET_AMT);
    			 var requests = response.requests;
    			 var inv_instr_list = [];
    			 $scope.pmt_instr_list = [];
    			 $scope.chq_instr_list = [];
    			 for(i in requests){
    				 requests[i].pmt_instr_orig_amt_for = get_formatted_data(requests[i].pmt_instr_orig_amt,AMOUNT,FUNC_GET_AMT_WITH);
    				 requests[i].pmt_instr_total_amt_for = get_formatted_data(requests[i].pmt_instr_orig_amt+requests[i].wallet_amt,AMOUNT,FUNC_GET_AMT_WITH);
    				 if(requests[i].pmt_mode == 'Q'){
    					 console.log(requests[i].addnl_info);
    					 requests[i].addnl_info_for     = JSON.parse(requests[i].addnl_info);
    					 $scope.chq_instr_list.push(requests[i]);
    				 }
    				 $scope.pmt_instr_list.push(requests[i].pmt_instr_id);
    				 for(j in requests[i].inv_data){
    					 var inv_data = {};
    					 inv_data.inv_id = requests[i].inv_data[j].inv_id;
    					 inv_data.buyer_name = requests[i].buyer_name;
    					 inv_data.inv_ref = requests[i].inv_data[j].inv_ref;
    					 inv_data.inv_instr_amt = requests[i].inv_data[j].inv_instr_amt;
    					 inv_data.inv_instr_amt_for = get_formatted_data(inv_data.inv_instr_amt,AMOUNT,FUNC_GET_AMT_WITH);
    					 inv_instr_list.push(inv_data);
    				 }
    			 }
    			 console.log("data created");
    			 $scope.requests 		= requests;
    			 $scope.inv_instr_list  = inv_instr_list;
    		 }else{
    			 showError("errorBox",response.resp_msg);
    		 }
    		 $scope.loading = false;
    	}
    	
    	$scope.resp_failure = function(response){
    		showError("errorBox","Internal Server Error");
    		$scope.loading = false;
    	}
    	
    	$scope.add_cash = function(){
    		if(!$scope.submitted){
    			clearError("M_errorBox");
    		}
    	}
    	$scope.recalc  = function(){
    		var total = 0;
    		for (i in $scope.denominatons){
    			if(isNaN($scope.denominatons[i].value) ||  $scope.denominatons[i].value <0){
    				showError("M_errorBox","Cash Denomination is invalid");
    			}else{
    				total += $scope.denominatons[i].denom *  $scope.denominatons[i].value;
    			}
    		}
    		$scope.tot_cash_denom 	  = total;
    		$scope.tot_cash_denom_for = get_formatted_data(total,AMOUNT,FUNC_GET_AMT);
    	}
    	$scope.cashDenomCheck = function(){
    		console.log("fssdbv");
    		clearError("M_errorBox");
    		if(isNaN($scope.denominatons[i].value) ||  $scope.denominatons[i].value <0){
				showError("M_errorBox","Cash Denomination is invalid");
				return;
			}
    		$scope.force_flag     = "N";
    		if($scope.tot_cash_denom == 0 && $scope.cons_amts.total_cash_amt > 0){
    			showError("M_errorBox","Cash Denomination Amount cannot be 0");
    			return;
    		}else if(($scope.cons_amts.total_cash_amt != $scope.tot_cash_denom) &&
    				isEmpty($scope.remarks)){
    			showError("M_errorBox","Amount to be collected and denominations do not match so please add a remarks");
    			return;
    		}
    		if(!isEmpty($scope.remarks) && !RegExValidation($scope.remarks,'\\w')){
    			showError("M_errorBox","Enter atleast one alphabet or number ");
    			return;
    		}
    		if($scope.cons_amts.total_cash_amt != $scope.tot_cash_denom){
    			
    			$scope.alertBoxError = "Amount to be collected and denominations do not match do you wish to continue?" +
    					"<br> Once submitted the data will be sent to head office and cannot be edited.";
    			$("#alertBox").modal("show");
    			$scope.alertBoxType = "C";
    			$scope.force_flag     = "Y";
    			return;
    		}else{
    			$scope.alertBoxError = "Once submitted the data will be sent to head office and cannot be edited";
    			$("#alertBox").modal("show");
    			$scope.alertBoxType = "C";
    		}
    		
    	}
    	$scope.submitCollInstr = function(){
    		var reqData = {};
    		reqData.pmt_instr_list = $scope.pmt_instr_list;
    		reqData.cash_denom     = $scope.denominatons;
    		reqData.remarks        = $scope.remarks;
    		reqData.force_flag     = $scope.force_flag;
    		var path			   = "/invoice/agent/coll/instr/create";
    		$scope.M_loading       = true; 
    		$rootScope.CommonServerCall(reqData,path,$scope.collInstrCreated, $scope.resp_failure_m);	
    	} 
    	$scope.collInstrCreated = function(response){
    		if(response.resp_code == "7000"){
    			showSuccess("M_errorBox","Successfully submitted");
    			$scope.submitted  = true;
    		}else{
    			showError("M_errorBox",response.resp_msg);
    		}
    		$scope.M_loading       = false;
    		return;
    	}
    	$scope.resp_failure_m = function(response){
    		showError("M_errorBox","Internal Server Error");
    		$scope.loading = false;
    	}
    	$scope.approved = function(){
    		console.log(" approved "+$scope.alertBoxType);
    		if($scope.alertBoxType == "AM"){
    			$scope.force_flag = "Y";
    			$scope.showSecondConfirmation();
    		}else if($scope.alertBoxType == "C"){
    			$scope.submitCollInstr();
    		}
    	}
    	$scope.cancelled = function(){
    		$scope.force_flag = "N";
    	}
    	$.getJSON("assets/json/denominations.json", function(denoms) {
            $timeout(function() {
                $scope.denominatons = denoms;
                $scope.submitted_denominatons = denoms;
            });
        });

}]);