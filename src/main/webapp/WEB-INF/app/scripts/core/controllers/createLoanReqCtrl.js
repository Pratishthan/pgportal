angular.module('theme.demos.loan_req', [])
	.controller('createLoanReqCtrl', ['$rootScope', '$scope', '$theme', '$timeout', '$window', '$http', '$cookies', '$location', '$route',
		function($rootScope, $scope, $theme, $timeout, $window, $http, $cookies, $location, $route) {
	'use strict';
	$scope.init = function() {
		$scope.loading = false;
		$scope.disabled_data = false;
		$scope.inv_requested = false;
		$scope.modifyReq = false;
		var url = window.location.href;
        console.log(url);
		$scope.applicant_type = getParameterByName("applicant_type", url);
		if(isEmpty($scope.applicant_type)){
			$scope.applicant_type = 'P';
		}
		$scope.loanReqData = {};
		$scope.loanRespData = {};
		$scope.fetchLoanReq();
		
	};
	
	$scope.fetchLoanReq = function(){
		var fetchLoanReq = {};
		fetchLoanReq.applicant_type  = $scope.applicant_type;
		$scope.loading = true;
		$rootScope.CommonServerCall(fetchLoanReq,'/loan/req/fetch',$scope.fetchLoanReqSuccess, $scope.resp_failure);	
	}
	
	$scope.fetchLoanReqSuccess =function(response) {
		$scope.loanReqData = {};
		if(response.resp_code=="7000"){
			 if(response.status== 'A'){
				$scope.disabled_data = true;
			}else{
				$scope.disabled_data = false;
			}
			if(!isEmpty(response.name)){
					$scope.loanReqData.name  = response.name;
			}
			if(!isEmpty(response.annual_turnover)){
				$scope.loanReqData.annual_turnover  = response.annual_turnover;
			}
			if(!isEmpty(response.amount)){
				$scope.loanReqData.amount  = response.amount;
			}
			if(!isEmpty(response.tenure)){
				$scope.loanReqData.tenure  = response.tenure;
			}
			if(!isEmpty(response.gstin)){
				$scope.loanReqData.gstin  = response.gstin;
			}
			if(!isEmpty(response.pan)){
				$scope.loanReqData.pan  = response.pan;
			}
			if(!isEmpty(response.mobile_num)){
				$scope.loanReqData.mobile_num  = response.mobile_num;
			}
			if(!isEmpty(response.email_id)){
				$scope.loanReqData.email_id  = response.email_id;
			}
			if(!isEmpty(response.loan_appl_no)){
				$scope.loanReqData.loan_appl_no  = response.loan_appl_no;
				$scope.modifyReq = true; 
			}else{
				$scope.modifyReq = false;
			}
			$scope.loanReqData.applicant_type = $scope.applicant_type;
		}else{
			showError("errorBox", response.resp_msg);
		}
		$scope.loading = false;
		
	}
	$scope.sendReq = function(){
		clearError("errorBox");
		if(isEmpty($scope.loanReqData.name) || RegExValidation($scope.loanReqData.name,'[^A-Za-z \']') 
				|| $scope.loanReqData.name.length >100){
			showError("errorBox","Blank or invalid name");
			return;
		}
		if(isEmpty($scope.loanReqData.mobile_num) || RegExValidation($scope.loanReqData.mobile_num,'[^0-9]') 
				|| $scope.loanReqData.mobile_num.length !=10){
			showError("errorBox","Blank or invalid mobile number");
			return;
		}
		if(!isEmpty($scope.loanReqData.email_id) && (!RegExValidation($scope.loanReqData.email_id,'[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$') 
				|| $scope.loanReqData.email_id.length >128)){
			showError("errorBox","Invalid email id");
			return;
		}
		if(isEmpty($scope.loanReqData.annual_turnover) || !RegExValidation($scope.loanReqData.annual_turnover,'^[0-9]+(\.)?[0-9]*$')){
			showError("errorBox","Blank or invalid annual turnover");
			return;
		}
		if(isEmpty($scope.loanReqData.gstin) || RegExValidation($scope.loanReqData.gstin,'[^0-9A-Za-z]') 
				|| $scope.loanReqData.gstin.length >16){
			showError("errorBox","Blank or invalid gstin");
			return;
		}
		if(isEmpty($scope.loanReqData.pan) || RegExValidation($scope.loanReqData.pan,'[^0-9A-Za-z]') 
				|| $scope.loanReqData.pan.length >32){
			showError("errorBox","Blank or invalid pan");
			return;
		}
		if(isEmpty($scope.loanReqData.amount) || !RegExValidation($scope.loanReqData.amount,'^[0-9]+(\.)?[0-9]*$')){
			showError("errorBox","Blank or invalid loan amount");
			return;
		}
		if(isEmpty($scope.loanReqData.tenure) || $scope.loanReqData.tenure<1 || $scope.loanReqData.tenure>60){
			showError("errorBox","Blank or invalid tenure should be in between 1 - 60");
			return;
		}
		$scope.loading = true;
		if($scope.modifyReq){
			$rootScope.CommonServerCall($scope.loanReqData,'/loan/req/modify',$scope.loanReqSuccess, $scope.resp_failure);	
		}else{
			$rootScope.CommonServerCall($scope.loanReqData,'/loan/req/add',$scope.loanReqSuccess, $scope.resp_failure);
		}
		
	}
	$scope.loanReqSuccess =function(response) {
		if(response.resp_code == "7000"){
			$scope.loanRespData.loan_appl_no = response.loan_appl_no;
			$scope.loanRespData.amount_for   = get_formatted_data(response.amount, AMOUNT);
			$scope.inv_requested = true;
		}else{
			showError("errorBox", response.resp_msg);
		}
		$scope.loading = false;
	}
	$scope.resp_failure =function(response) {
		showError("errorBox","Internal Server Error");
	    $scope.loading = false;
	};
	
	$scope.reloadCtrlr = function() {
        $("#errorBox").html(" ");
        $route.reload();
    };
	
}]);