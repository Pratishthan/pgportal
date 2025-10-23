angular.module('theme.demos.LoanListCtrl', ['datatables', 'datatables.buttons'])
.controller('LoanListCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
	$scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
		extend: 'csv',
		exportOptions: {
			columns: ['th:not(.noExport)']
		}
	},
	{
		extend: 'print',
		exportOptions: {
			columns: ['th:not(.noExport)']
		}
	},
	{
		extend: 'excel',
		exportOptions: {
			columns: ['th:not(.noExport)']
		}
	}
	]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true) .withOption('order', []);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1),
		DTColumnDefBuilder.newColumnDef(2),
		DTColumnDefBuilder.newColumnDef(3).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7),
		DTColumnDefBuilder.newColumnDef(8)
	];
	$scope.init = function() {
		$scope.loan_list = [];
		
	};
	
	$scope.applicant_types = {
			"P":"Party",
			"M":"Merchant"
		};

	$scope.search = function(fetch_more) {
		$scope.loading = true;
		clearError("errorBox");
		if(isEmpty(fetch_more)){
			$scope.more_exists =false;
			$scope.loan_list = [];
			$scope.loan_req = {};
			$scope.loan_req.loan_req_end_date = $scope.date_range_end;
			$scope.loan_req.loan_req_from_date = $scope.date_range_start;
		}else{
			$scope.more_exists =true;
		}
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/loan/req/list",
			data: JSON.stringify($scope.loan_req),
			dataType: 'json'
		}).then(function mySucces(response) {
			if(response.data.resp_code == "7000"){
				var loan_req_list = response.data.requests; 
				for (var i in loan_req_list) {
					loan_req_list[i].loan_req_date_for = get_formatted_data(loan_req_list[i].loan_req_date,DATE_TIME);
					loan_req_list[i].annual_turnover_for = get_formatted_data(loan_req_list[i].annual_turnover,AMOUNT);
					loan_req_list[i].amount_for = get_formatted_data(loan_req_list[i].amount,AMOUNT);
					loan_req_list[i].applicant_type_for = $scope.applicant_types[loan_req_list[i].applicant_type];
					if(loan_req_list[i].applicant_type == 'P'){
						loan_req_list[i].applicant_id_for =  loan_req_list[i].party_data.party_instn_id;
						loan_req_list[i].applicant_name_for =  loan_req_list[i].party_data.party_name;
						loan_req_list[i].applicant_master_for =  loan_req_list[i].party_data.reln_merchant_id;
					}else if (loan_req_list[i].applicant_type == 'M'){
						loan_req_list[i].applicant_id_for =  loan_req_list[i].applicant_id;
						loan_req_list[i].applicant_name_for =  loan_req_list[i].merchant_name;
						loan_req_list[i].applicant_master_for =  "N/A";
					}
				} 
				if(isEmpty(fetch_more)){
					$scope.loan_list = loan_req_list;
				}else{
					$scope.loan_list = $scope.loan_list.concat(loan_req_list);
				}
				if(response.data.more_exists == "Y"){
					$scope.loan_req.last_index = response.data.last_index;
					$scope.more_exists = true;
					$("#tbl_footer").text("More data exists.");
				} else {
					$("#tbl_footer").text("");
				}
			}else{
				if(response.data.resp_code != "7340"){
					showError("errorBox", response.data.resp_msg);
				}else{
					$scope.total_inv_amount = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
					$scope.paid_total_amt = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
				}
			}
			$scope.loading = false;
			$scope.more_exists_loading = false;
		},  function myError(response){
			showError("errorBox", " Internal Server Error!");
			$timeout(function(){
				$scope.loading = false;
				$scope.more_exists_loading = true;
			});
		});
	};


	
	 $(function() {
	  	    function cb(start, end) {
	  	    	 $scope.date_range_start = setDateStartForMoment(start).format('YYYY-MM-DD HH:mm:ss'); 
	  	    	 $scope.date_range_end   = setDateEndForMoment(end).format('YYYY-MM-DD HH:mm:ss');
	  	         $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
	  	    }
	  	    cb(moment(), moment());
	  	
	  	    $('#reportrange').daterangepicker({
	  	        "startDate": moment().subtract(6, 'days'),
	  	        "endDate": moment(),
	  	        "ranges": {
	  	        	'Today': [moment(), moment()],
	                'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
	                'Last 7 Days': [moment().subtract(6, 'days'), moment()],
	                'Last 30 Days': [moment().subtract(29, 'days'), moment()],
	                'This Month': [moment().startOf('month'), moment().endOf('month')],
	                'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]	
	  	        }
	  	    }, cb);
	 });
	
}]);
