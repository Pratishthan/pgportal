angular.module('theme.demos.invoiceInstructionCtrl', ['datatables', 'datatables.buttons'])
.controller('invoiceInstructionCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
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
	]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('destroy', true).withOption('paging', true).withOption('responsive', true).withOption('order', []);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(2).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(6).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(7),
		DTColumnDefBuilder.newColumnDef(8)
		];
	$scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', true).withOption('responsive', true).withOption('order', []);
	$scope.dtColumnDefs1 = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1).notSortable()
		];

	$scope.dtInstanceCallback = function(instance) {
		$scope.dtInstance = instance;
	};

	$scope.init = function() {
		var url = window.location.href;
		$scope.more_exists = false; 
		$scope.status = getParameterByName("status",url);
		console.log("$scope.status" +$scope.status);
		$scope.match_instr_flag_exp = $scope.instr_status_map[$scope.status].match_instr_flag_exp;
		$scope.match_instr_flag = $scope.instr_status_map[$scope.status].match_instr_flag;
		$scope.scheduled_instr_flag_exp = $scope.instr_status_map[$scope.status].scheduled_instr_flag_exp;
		$scope.scheduled_instr_flag = $scope.instr_status_map[$scope.status].scheduled_instr_flag;
		$scope.date_range_label = $scope.instr_status_map[$scope.status].date_label;
		$scope.parties	=  [];
		$scope.loading = false;
		$scope.instruction = {};
		$rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","loading",$scope.search,"party_disable_flag");
	};

	$scope.getBal = function() {
		var buyer_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
		$scope.buyer_name = $rootScope.partyName[buyer_id];
		$("#errorBox").html("").addClass("hidden");
		var authData 			= {};
		authData.req_instn_id	= $cookies['master_instn'];
		authData.party_instn_id	= buyer_id;
		authData.only_wallet_balance="Y";
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$scope.loading = true;
		$http({
			method: "POST",
			url: path + "/party/account/details/list",
			data: JSON.stringify(authData),
			dataType: 'json'
		}).then(function mySucces(response) {
			if(response.data.resp_code == "7000") {
				if(response.data.dr_cr_ind =="C"){
					$scope.walBal = get_formatted_data(response.data.avail_bal,AMOUNT,FUNC_GET_AMT);
				}else{
					$scope.walBal = "- "+get_formatted_data(response.data.avail_bal,AMOUNT,FUNC_GET_AMT);
				}
			}else{
				showError("errorBox", response.data.resp_msg);
			}
		}, function myError(response) {
			$timeout(function() {
				$scope.loading = false;
			}, 1000);
		});
	};

	$scope.instr_status_map = {
			"initiated" : {"instr_status" : "initiated", "match_instr_flag_exp" : "noExport" , "scheduled_instr_flag_exp" : "" , "match_instr_flag" : false , "scheduled_instr_flag" : true , "date_label" : "Scheduled Date" , "event_id" : "" },
			"executed" : {"instr_status" : "executed", "match_instr_flag_exp" : "" , "scheduled_instr_flag_exp" : "noExport" , "match_instr_flag" : true , "scheduled_instr_flag" : false , "date_label" : "Payment Date" , "event_id" : "MATCH" },
	};
	//based on discussion decide to have status as Execute in Matched payments and Scheduled in Scheduled payments
	$scope.status_flg_map = {
			"E" : {"status_flg" : "Executed"},
			"I"	: {"status_flg": "Scheduled"},
	};

	$scope.search = function(fetch_more) {
		$scope.loading = true;
		$scope.more_exists =false;
		clearError("errorBox");	
		if(isEmpty(fetch_more)){
			$scope.instr_list = [];
			console.log("$scope.status"+$scope.status);
			$scope.instruction.instr_status = $scope.instr_status_map[$scope.status].instr_status;
			$scope.instruction.last_index = "";
			$scope.instruction.seller_instn_id = $cookies['master_instn'];
			if(isEmpty($("#party_id").val())) {
				showError("errorBox", "Please select Buyer id");
				$scope.loading = false;
				return;
			}
			$scope.getBal();
			$scope.instruction.buyer_instn_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val()); 
			$scope.instruction.from_date = $scope.date_range_start;
			$scope.instruction.end_date = $scope.date_range_end;
			$scope.instruction.event_id = $scope.instr_status_map[$scope.status].event_id;
		}
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$("#search").prop('disabled', true);
		$http({
			method: "POST",
			url: path + "/invoice/instruction/list",
			data: JSON.stringify($scope.instruction),
			dataType: 'json'
		}).then(function mySucces(response) {
			var instr_list = response.data.requests;
			if(response.data.resp_code == "7000"){
				for (var i in instr_list) {
					instr_list[i].fmt_instr_date = get_formatted_data(instr_list[i].instr_date,DATE);
					instr_list[i].fmt_instr_execution_date = get_formatted_data(instr_list[i].instr_execution_date,DATE);
					instr_list[i].fmt_inv_date = get_formatted_data(instr_list[i].inv_date,DATE)
					instr_list[i].fmt_instr_amt = get_formatted_data(instr_list[i].instr_amt,AMOUNT);
					instr_list[i].fmt_inv_amt = get_formatted_data(instr_list[i].inv_amt,AMOUNT);
					instr_list[i].fmt_status_flg = $scope.status_flg_map[instr_list[i].status_flg].status_flg;
				}
				if(instr_list.length >= 20){
					$scope.instr_list = $scope.instr_list.concat(instr_list);
                }else{
                    $timeout(function() {
                    	$scope.instr_list = $scope.instr_list.concat(instr_list);
                    }, 50);
                }
				if(response.data.more_exists == "Y"){
					$scope.instruction.last_index = response.data.last_index;
					$scope.more_exists = true ;
					$("#tbl_footer").text("More data exists.");
				} else {
					$("tbl_footer").val("");
				}
			}else{
				if(response.data.resp_code != "7340"){
					showError("errorBox", response.data.resp_msg);
				}
			}
			$("#search").prop('disabled', false);
			$scope.loading = false;
			$scope.more_exists_loading = false;
		},  function myError(response){
			showError("errorBox", " Internal Server Error!");
			$timeout(function(){
				$scope.loading = false;
				$scope.more_exists_loading = true;
			}, 1000);
		});
	};

	$scope.clearForm = function() {
		if($scope.party_disable_flag != true) {
			$scope.party_id = "";
			$scope.buyer_name = "";
			$scope.walBal = "";
		}
		$scope.instr_list = "";
		$scope.date_range = cb(moment().subtract(6, 'days'), moment());
		$('#reportrange').daterangepicker(date_values.date_range, cb); 
    }
	
	 date_values = {
				"date_range" : {	 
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
				}
		 };
	 
	 function cb(start, end) {
    	$scope.date_range_start = setDateStartForMoment(start).format('YYYY-MM-DD HH:mm:ss'); 
    	$scope.date_range_end   = setDateEndForMoment(end).format('YYYY-MM-DD HH:mm:ss');
     	$('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));  
	 };
 
    $(function() {
    	cb(moment().subtract(6, 'days'), moment());
    	$('#reportrange').daterangepicker(date_values.date_range, cb);
  	});
}]);