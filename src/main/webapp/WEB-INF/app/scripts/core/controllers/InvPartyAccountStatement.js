angular.module('theme.demos.invPartyAccountStatement', ['datatables', 'datatables.buttons', 'ngSanitize'])
.controller('InvPartyAccountStatement', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$sce', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder, $sce) {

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
	]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('destroy', true).withOption('paging', true).withOption('responsive', true);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1),
		DTColumnDefBuilder.newColumnDef(2),
		DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4)
		];
	$scope.init = function() {
		$scope.party_reqd = true;
		$scope.party_id = "";
		$scope.tran_list = [];
		$scope.parties = [];
		$scope.walBal = get_formatted_data('0.0', AMOUNT);
		//$scope.getBal();
		//$scope.fetchRecs(0);
		$scope.more_exists = false;
		$rootScope.fetchSubPartyList($scope, "party_id", "errorBox", "party_id", "loading", $scope.fetchRecs , "party_disable_flag");
	};

	$scope.walReqObj = Object.create(null);

	/* $scope.getBal = function() {
    	$("#errorBox").html("").addClass("hidden");
        var authData 			= Object.create(null);
        authData.req_instn_id	= $cookies['master_instn'];
		authData.wallet_fmt_id	= $("#party_id").val().split("-")[0];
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
			if(response.data.resp_code == "0000") {
				$scope.walBal = get_formatted_data(response.data.acct_bal,AMOUNT);
			}else{
				$scope.walBal = 0;
			}
        }, function myError(response) {
            $timeout(function() {
            	$scope.loading = false;
            }, 1000);
        });
    };*/

	$scope.fetchRecs = function(fetch_next_data) {

		$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.more_exists_loading = false;
		$scope.more_exists = false;

		if (fetch_next_data == undefined) {
			$scope.walBal = 0.0;
			if (isEmpty($("#party_id").val())) {
				$("#errorBox").html("<i class='fa fa-warning'></i> Please select a party id to proceed").removeClass("success-found  hidden").addClass("error-found ");
				return;
			}
			$scope.walReqObj.from_date = $scope.date_range_start;
			$scope.walReqObj.end_date = $scope.date_range_end;
			$scope.walReqObj.party_instn_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
			$scope.tran_list = [];
			$scope.walReqObj.last_index = "";
		}
		if ($scope.tran_list.length > 1) {
			$scope.more_exists_loading = true;
		}

		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$scope.loading = true;
		$http({
			method: "POST",
			url: path + "/party/account/details/list",
			data: JSON.stringify($scope.walReqObj),
			dataType: 'json'
		}).then(function mySucces(response) {
			$scope.more_exists_loading = false;
			console.log(JSON.stringify(response.data));
			if (response.data.resp_code == "7000") {
				var tran_list = response.data.requests;
				if (isEmpty($scope.walReqObj.last_index)) {
					if (response.data.dr_cr_ind == "C") {
						$scope.walBal = get_formatted_data(response.data.avail_bal, AMOUNT);
					} else {
						$scope.walBal = "- " + get_formatted_data(response.data.avail_bal, AMOUNT);
					}
				}
				if (response.data.more_exists == "Y") {
					$scope.walReqObj.last_index = response.data.last_index;
					$scope.more_exists = true;
				}
				for (var i in tran_list) {
					console.log(JSON.stringify(tran_list[i]));
					if (tran_list[i].cr_dr_ind == "D") {
						tran_list[i].dr_tran_amt_for = get_formatted_data(tran_list[i].tran_amt, AMOUNT);
						tran_list[i].tran_amt_for = get_formatted_data(tran_list[i].tran_amt, AMOUNT, FUNC_GET_AMT_FOR_DR_CR, 'D');
						tran_list[i].cr_tran_amt_for = " ";
					} else {
						tran_list[i].cr_tran_amt_for = get_formatted_data(tran_list[i].tran_amt, AMOUNT);
						tran_list[i].tran_amt_for = get_formatted_data(tran_list[i].tran_amt, AMOUNT, FUNC_GET_AMT_FOR_DR_CR, 'C');
						tran_list[i].dr_tran_amt_for = " ";
					}
					if (tran_list[i].event_id == 'INSDB') {
						tran_list[i].details = true;
					} else {
						tran_list[i].details = false;
					}
					tran_list[i].created_date_for = get_formatted_data(get_formatted_data(tran_list[i].tran_date, DATE), NOWRAP);
					console.log(JSON.stringify(tran_list[i]));
				}
				if(tran_list.length >= 20){
					$scope.tran_list = $scope.tran_list.concat(tran_list);
                }else{
                    $timeout(function() {
                    	$scope.tran_list = $scope.tran_list.concat(tran_list);
                    }, 50);
                }
				$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
			} else if (response.data.resp_code == "7286") {
				$scope.more_exists_loading = false;
				if (response.data.dr_cr_ind == "C") {
					$scope.walBal = get_formatted_data(response.data.avail_bal, AMOUNT);
				} else {
					$scope.walBal = " - " + get_formatted_data(response.data.avail_bal, AMOUNT);
				}
			} else {
				$scope.more_exists_loading = false;
				$("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
			}
			$scope.loading = false;
		}, function myError(response) {
			$scope.more_exists_loading = false;
			$("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
			console.log(JSON.stringify(response));
			$scope.loading = false;
		});
	};

	$scope.showDetails = function($index) {}
	$scope.clearForm = function() {
		 if($scope.party_disable_flag != true) {
			 $scope.party_id = "";
		 }
		 $scope.tran_list = "";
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
