angular.module('theme.demos.invoiceAcknowledgementCtrl', ['datatables', 'datatables.buttons'])
.controller('invoiceAcknowledgementCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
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
	]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('destroy', true).withOption('paging', true).withOption('responsive', true) .withOption('order', []);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(2).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5).notSortable()
		];
	
	 $scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('lengthChange', false).withOption('info', false).withOption('bFilter', false).withOption('paging', true).withOption('responsive', true) .withOption('order', []);
	    $scope.dtColumnDefs1 = [
	        DTColumnDefBuilder.newColumnDef(0),
	        DTColumnDefBuilder.newColumnDef(1)
	     ];
	
	$scope.settings = {
			selectAll: false
	};
	$scope.dtInstanceCallback = function(instance) {
		$scope.dtInstance = instance;
	};

	$scope.$watch('settings.selectAll', function(newVal, oldVal) {
		if (newVal == oldVal) return;
		var api = $scope.dtInstance.DataTable;
		api.rows({
			search: 'applied'
		}).every(function() {
			if (!isEmpty($scope.inv_list)) {
				$scope.inv_list[this.index()].result = $scope.settings.selectAll;
				$scope.modifyForm_Data_modal($scope.inv_list[this.index()].result, this.index());
			}
		});
		$scope.dtInstance.DataTable.draw();
	});

	$scope.init = function() {
		var url = window.location.href;
		$scope.hide_flag = false;
		$scope.more_exists = false; 
		$scope.party_disable_flag = false;
		$scope.status = getParameterByName("status",url);
		$scope.parties = [];
		$scope.invoice = {};
		$scope.invoice.inv_state = $scope.status;
		$scope.loading = true;
		if (isEmpty($scope.ack_flag)) {
			$scope.ack_flag = "";
		}
	    $rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","loading",$scope.search,"party_disable_flag");	
	};
	
	var edit_List = new Map();
	
	$scope.invAcknowledge = function() {
		$scope.loading = true;
		$scope.disable_update_flag = true;
		var invAckData = {};
		invAckData.requests = [];

		for (var inv of edit_List.values()) {
			var ackData = {};
			ackData.inv_id = inv.inv_id;
			invAckData.requests.push(ackData);
		}
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/invoice/acknowledge/batch",
			data: JSON.stringify(invAckData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				var ack_list = response.data.requests;
				for(var i in ack_list) {
					if(ack_list[i].resp_code == "7000"){
						ack_list[i].fmt_resp_msg = "Invoice Acknowledged Successfully."
					} else {
						ack_list[i].fmt_resp_msg = ack_list[i].resp_msg;
					}
				}
				$scope.ack_list = ack_list;
				$("#confirmBox").modal("show");
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Invoice could not be acknowledged successfully.";
				}
				showError("errorBox", errMsg);
			}
		},
		function error(response){
			showError("errorBox"," Internal Server Error!");
			$timeout(function(){
				$scope.loading = false;
			});
		});
	}

	$scope.invoice_ack_map = {
			"Y" : {"ack_flag" : "Y", "disable_checkbox_header_flag" : true, "selectAll" : true, "hide_flag" : false, "disable_checkbox_flag" : true,"result" : true },
			"N" : {"ack_flag" : "N", "disable_checkbox_header_flag" : false, "selectAll" : false, "hide_flag" : true , "disable_checkbox_flag" : false, "result" : false },
			""  : {"ack_flag" : "", "disable_checkbox_header_flag" : true, "selectAll" : true, "hide_flag" : true , "disable_checkbox_flag" : false, "result" : false  },
	};	
	
	$scope.search = function(fetch_more) {
		$scope.loading = true;
		$scope.more_exists =false;
		edit_List.clear();
		clearError("errorBox");
		if(isEmpty(fetch_more)){
			$scope.inv_list = [];
			$scope.invoice.last_index = "";
			var buyer_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
			$scope.invoice.buyer_instn_id = buyer_id;
			$scope.invoice.inv_id = $scope.inv_id;
			console.log(" ack_flag "+ $scope.ack_flag);
			$scope.invoice.ack_flag = $scope.invoice_ack_map[$scope.ack_flag].ack_flag;
			$scope.settings.selectAll = $scope.invoice_ack_map[$scope.ack_flag].selectAll;
			$scope.disable_checkbox_header_flag = $scope.invoice_ack_map[$scope.ack_flag].disable_checkbox_header_flag;
			$scope.hide_flag = $scope.invoice_ack_map[$scope.ack_flag].hide_flag;
			if(isEmpty($scope.invoice.buyer_instn_id) && isEmpty($scope.invoice.inv_id)){
				showError("errorBox", "Either buyer name or invoice id field is mandatory");
				$scope.loading = false;
				return;
			}
			$scope.invoice.inv_end_date = $scope.date_range_end;
			$scope.invoice.inv_from_date = $scope.date_range_start;
		}
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$("#submit").prop('disabled', true);
		$http({
			method: "POST",
			url: path + "/invoice/list",
			data: JSON.stringify($scope.invoice),
			dataType: 'json'
		}).then(function mySucces(response) {
			var invoice_list = response.data.requests;
			if(response.data.resp_code == "7000"){
				$scope.disable_update_flag = true;
				for (var i in invoice_list) {
					invoice_list[i].inv_date_for = get_formatted_data(invoice_list[i].inv_date,DATE);
					invoice_list[i].due_date = get_formatted_data(invoice_list[i].due_date,DATE)
					invoice_list[i].total_amt = get_formatted_data(invoice_list[i].total_inv_amt,AMOUNT);
					invoice_list[i].fmt_pend_amt = get_formatted_data(invoice_list[i].pending_amt,AMOUNT);
					if(isEmpty(invoice_list[i].ack_flag)) {
						invoice_list[i].ack_flag = "";
					}
					invoice_list[i].result = $scope.invoice_ack_map[invoice_list[i].ack_flag].result;
					invoice_list[i].disable_checkbox_flag = $scope.invoice_ack_map[invoice_list[i].ack_flag].disable_checkbox_flag;
					if (invoice_list[i].ack_flag == "N" || isEmpty(invoice_list[i].ack_flag)) {
						$scope.settings.selectAll = false;
					}
				} 
				if(invoice_list.length >= 20){
		        	$scope.inv_list = $scope.inv_list.concat(invoice_list);
                }else{
                    $timeout(function() {
                    	$scope.inv_list = $scope.inv_list.concat(invoice_list);
                    }, 50);
                }
				if(response.data.more_exists == "Y"){
					$scope.invoice.last_index = response.data.last_index;
					$scope.more_exists = true;
					$("#tbl_footer").text("More data exists.");
				} else {
					$("tbl_footer").val("");
				}
			}else{
				if(response.data.resp_code != "7340"){
					showError("errorBox", response.data.resp_msg);
				}
			}
			$("#submit").prop('disabled', false);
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

	$scope.handleCheckBoxChange = function(result, index) {
		$scope.modifyForm_Data_modal(result, index);
	};

	$scope.modifyForm_Data_modal = function(result, index) {
		if (result == true) {
			$scope.Form_Datatobeadded = angular.copy($scope.inv_list[index]);
			$scope.Form_Datatobeadded.index = index;
			edit_List.set(index, $scope.Form_Datatobeadded);
		} else {
			edit_List.delete(index);
		}

		if (edit_List.size == 0) {
			$scope.disable_update_flag = true;
		} else {
			$scope.disable_update_flag = false;
		}
	};
	
	 $scope.clearForm = function() {
		 $scope.inv_id = "";
		 $scope.ack_flag = "";
		 $scope.inv_list = "";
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
