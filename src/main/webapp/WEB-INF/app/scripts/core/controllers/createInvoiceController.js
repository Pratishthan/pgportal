angular.module('theme.demos.inv_create', [])
	.controller('createInvoiceController', ['$rootScope', '$scope', '$theme', '$timeout', '$window', '$http', '$cookies', '$location', '$route', 
		function($rootScope, $scope, $theme, $timeout, $window, $http, $cookies, $location, $route) {
	'use strict';
	$scope.init = function() {
		$scope.loading = false;
		$scope.dispResult = false;
		
		$scope.party_reqd   = true;
    	$scope.party_id     = "";
		$scope.parties		=  [];
		
		//$scope.partyDueDateOffsetMap = {};
		$scope.inv_party_due_date_offset = "";
		$scope.dueDate;
		
		//$scope.fetchParties();
		$rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","loading",$scope.handlePartyOnChange);
		
		/*$timeout(function() {
			var newDueDate = new Date();
			newDueDate.setDate(newDueDate.getDate() + 30);
			$scope.setDueDate(newDueDate);
		});*/
		
		$scope.inv_success_data = {};
		$scope.inv_success_data.party_name = "";
		$scope.inv_success_data.inv_id = "";
		$scope.inv_success_data.inv_amt = 0;
	};
	
	/*$scope.fetchParties = function(){
		var fetchPartiesData 			= Object.create(null);
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.loading = true;
        $http({
            method: "POST",
            url: path + "/sub/party/list",
            data: JSON.stringify(fetchPartiesData),
            dataType: 'json'
        }).then(function mySuccess(response) {
        	console.log(JSON.stringify(response));
        	$scope.loading = false;
			if(response.data.resp_code == "7000") {
				var partiesData = response.data.requests;
				for(var i=0 ; i < partiesData.length; i++) {
					partiesData[i].key   = partiesData[i].party_instn_id;
					partiesData[i].value = partiesData[i].party_instn_id + "-" + partiesData[i].party_name;
					$scope.partyDueDateOffsetMap[partiesData[i].key] = partiesData[i].due_date_offset;
				}
				$scope.parties =  partiesData;
			}else{
				var defParty 	= Object.create(null);
				defParty.key 	= $cookies['xinstn_id'];
				defParty.value 	= $cookies['xinstn_id'] + "-" + $rootScope.institutionName;
				$scope.parties.push(defParty);
				$scope.party_reqd= false;
				$scope.party_id	 = defParty.key;
			}
        }, function myError(response) {
            $timeout(function() {
            	$scope.loading = false;
            }, 1000);
        });
	};*/
	
	$scope.handlePartyOnChange = function() {
		//Populate the due date offset for this new party
		var partyId = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
		$scope.inv_party_due_date_offset = $rootScope.partyDueDateOffsetMap[partyId];
		
		//Populate the Due Date datepicker component based on the due date offset.
		$scope.handlePymtDueDateOnChange();
		
		//Default the invoice date to today
		$scope.setInvDate(new Date());
	}
	
	$scope.addDays = function(theDate, days) {
		return new Date(theDate.getTime() + days*24*60*60*1000);
	}
	
	$scope.compareDate = function(date1, date2) {
		if (new Date(date1).getTime() < new Date(date2).getTime()) {
			return -1;
		} else if (new Date(date1).getTime() == new Date(date2).getTime()) {
			return 0;
		} else {
			return 1;
		}
	}
	
	$scope.handlePymtDueDateOnChange = function() {
		var inv_date = new Date($('#inv_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
		if(isEmpty(inv_date)){
			return;
		}
		
		if(isEmpty($scope.inv_party_due_date_offset)) {
			return;
		}
		
		var dueDateOffSet = parseInt($scope.inv_party_due_date_offset);
		
		var newDueDate = new Date(inv_date);
		newDueDate.setDate(newDueDate.getDate() + dueDateOffSet);		
		$scope.setDueDate(newDueDate);
	}
	
	$scope.setDueDate = function(dateObj) {
		var dueDateStr = $rootScope.formatDate(dateObj, "dd/MM/yyyy");
		$('#due_date').val(dueDateStr);
	}
	
	$scope.setInvDate = function(dateObj) {
		var invDateStr = $rootScope.formatDate(dateObj, "dd/MM/yyyy");
		$('#inv_date').val(invDateStr);
	}
	
	 $scope.reloadCtrlr = function() {
         $("#errorBox").html(" ");
         $route.reload();
     };
	
	$scope.createInvoice = function() {		
		$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		 
		if(isEmpty($("#party_id").val())){
			$("#errorBox").html("<i class='fa fa-warning'></i>Please select Buyer Name").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		if(isEmpty($scope.inv_id)){
			$("#errorBox").html("<i class='fa fa-warning'></i>Please provide Invoice ID").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		if(isEmpty($scope.inv_amt)){
			$("#errorBox").html("<i class='fa fa-warning'></i>Please provide Invoice Amount").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		if(isEmpty($scope.inv_party_due_date_offset)){
			$("#errorBox").html("<i class='fa fa-warning'></i>Please provide Payment Due (in days)").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		var inv_date = new Date($('#inv_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
		if(isEmpty(inv_date)){
			$("#errorBox").html("<i class='fa fa-warning'></i>Please provide Invoice Date").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		var due_date = new Date($('#due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
		if(isEmpty(due_date)){
			$("#errorBox").html("<i class='fa fa-warning'></i>Please provide Payment Due (in days)").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		if(inv_date.getTime() > due_date.getTime()){
			$("#errorBox").html("<i class='fa fa-warning'></i>The Invoice date cannot be greater than Due date cannot be today.").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		var newDueDate = new Date(inv_date);
		newDueDate.setDate(newDueDate.getDate() + parseInt($scope.inv_party_due_date_offset));
		
		if(newDueDate.getTime() <= ((new Date()).getTime())){
			$("#errorBox").html("<i class='fa fa-warning'></i>The invoice due date should be a future date. Please provide valid Invoice Date and/or Payment Due (in days)").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
		
		var inv_date_fmt = $rootScope.formatDate(inv_date, "yyyy-MM-dd");
		//var due_date_fmt = $rootScope.formatDate(due_date, "yyyy-MM-dd");
		var due_date_fmt = $rootScope.formatDate(newDueDate, "yyyy-MM-dd");
		
		var inv_amt = Number($scope.inv_amt).toFixed(2);
		var zero_amt = Number(0).toFixed(2);
		
		var inv_data = {};
		inv_data.seller_instn_id = $cookies['master_instn'];
		inv_data.buyer_instn_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
		inv_data.inv_id = $scope.inv_id;
		inv_data.inv_amt = inv_amt;
		inv_data.inv_date = inv_date_fmt;
		inv_data.tax_amt1 = zero_amt;
		inv_data.tax_amt2 = zero_amt;
		inv_data.tds_amt = zero_amt;
		inv_data.total_inv_amt = inv_amt;
		inv_data.due_date = due_date_fmt;
		inv_data.remarks = $scope.inv_remarks;
		inv_data.inv_item_details = "";
		
		var reqData = {
			"inv_data" : inv_data
		};
		
        console.log("reqData : " + JSON.stringify(reqData));
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.loading = true;
        $http({
            method: "POST",
            url: path + "/invoice/add",
            data: JSON.stringify(reqData),
            dataType: 'json'
        }).then(function mySuccess(response) {
			$scope.loading = false;
        	console.log("createInvoice success response : " + JSON.stringify(response));
			if(response.data.resp_code == "7000") {
				$scope.inv_id = "";
				$scope.inv_amt = "";
				
				var inv_data = response.data.inv_data;
				$scope.inv_success_data = {};
				$scope.inv_success_data.party_name = $("#party_id").val();
				$scope.inv_success_data.inv_id = inv_data.inv_id;
				$scope.inv_success_data.inv_amt = get_formatted_data(inv_data.total_inv_amt,AMOUNT,FUNC_GET_AMT);
				
				$("#confirmBox").modal("show");
			} else {
				if(isEmpty(response.data.resp_msg)) {
					$scope.alertBoxError = "Invoice could not be created successfully.";
				} else {
					$scope.alertBoxError = response.data.resp_msg;
				}
				$("#alertBox").modal("show");
			}
        }, function myError(response) {
				$scope.alertBoxError = "Internal Server Error.";
				$("#alertBox").modal("show");
				$timeout(function() {
					$scope.loading = false;
				}, 1000);
        });
	}
	
	$(function() {
		var maxInvDate = new Date();
		$('#inv_date').daterangepicker(
			{
				singleDatePicker: true,
				showDropdowns: false,
				format: 'DD/MM/YYYY',
				maxDate : maxInvDate
			}
		);
	});
	
	$(function() {
		var minDueDate = new Date();
		minDueDate.setDate(minDueDate.getDate() + 1 );
		$('#due_date').daterangepicker(
			{
				singleDatePicker: true,
				showDropdowns: false,
				format: 'DD/MM/YYYY',
				minDate : minDueDate
			}
		);
	});
	
}]);