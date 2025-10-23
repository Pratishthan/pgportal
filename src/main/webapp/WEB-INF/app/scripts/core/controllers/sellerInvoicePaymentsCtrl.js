angular.module('theme.demos.sellerInvoicePaymentsCtrl', ['datatables', 'datatables.buttons'])
.controller('sellerInvoicePaymentsCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$interval', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $interval, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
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
		DTColumnDefBuilder.newColumnDef(3).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7),
		DTColumnDefBuilder.newColumnDef(8),
		DTColumnDefBuilder.newColumnDef(9),
		DTColumnDefBuilder.newColumnDef(10),
		DTColumnDefBuilder.newColumnDef(11).notSortable(),
		DTColumnDefBuilder.newColumnDef(12).notSortable()
		];

    $scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', true).withOption('responsive', true) .withOption('order', []);
    $scope.dtColumnDefs1 = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2).notSortable()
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
			if($scope.inv_list[this.index()].amt_to_pay > 0
					&& $scope.inv_list[this.index()].amt_to_pay <= $scope.inv_list[this.index()].amt_can_be_paid){
				$scope.inv_list[this.index()].result = $scope.settings.selectAll;
				$scope.modifyForm_Data_modal($scope.inv_list[this.index()].result, this.index());	
			}
		});
		var totpay_amt = 0;
		for (var e of edit_List.values()) {
			totpay_amt += new Number(e.amt_to_pay);
		}
		$scope.total_inv_amount = get_formatted_data(totpay_amt,AMOUNT,FUNC_GET_AMT);
		$scope.dtInstance.DataTable.draw();
	});

	$scope.init = function() {
		var url = window.location.href;
		$scope.hide_flag = false;
		$scope.more_exists = false; 
		$scope.party_disable_flag = false;
		$scope.buyer_flag = false;
		$scope.disable_ack_checkbox_flag = true;
		$scope.mode = getParameterByName("mode",url);
		$scope.status = getParameterByName("status",url);
		$scope.menuName = getParameterByName("menuName", url);
		$rootScope.isBuyerLoggedIn($scope, "buyer_flag");
		if ($scope.status == 'paid') {
			$scope.view_flag = false;
			$("#unpaid").hide();
		} else {
			if ($scope.mode == 'view') {
				$scope.view_flag = false;
			} else {
				$scope.view_flag = true;
			}
			$("#paid").hide();
		}
		$scope.paid_flag_exp = $scope.invoice_status_map[$scope.status].paid_flag_exp;
		$scope.unpaid_flag_exp = $scope.invoice_status_map[$scope.status].unpaid_flag_exp;
		$scope.paid_flag = $scope.invoice_status_map[$scope.status].paid_flag;
		$scope.unpaid_flag = $scope.invoice_status_map[$scope.status].unpaid_flag;
		console.log($scope.menuName);
        if (!isEmpty($scope.menuName)) {                		
			$timeout(function() {
				$rootScope.selectedMenuName = $scope.menuName.replace(/_/g, ' ');
				console.log($scope.selectedMenuName);
			}, 5);
        }
		
		$scope.parties = [];
		$scope.invoice = {};
		$scope.pay_disable_flag = true;
		$scope.invoice.inv_state = $scope.status;
		$scope.loading = true;
		$scope.subPartyLoader = true;
		$scope.agentLoader = true;
		//TODO this code has to be changed to bring more consistency in handling loader.
		if ($scope.mode == 'view') {
			$scope.agent_show_flag = true;
			$rootScope.fetchAgentList($scope,"agent_id","errorBox","agent_id","agentLoader");
			$rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","subPartyLoader","","party_disable_flag");
			var interval = $interval( function() { $scope.callAtInterval(); }, 1000);
			 $scope.callAtInterval = function() {
				 if (!$scope.agentLoader && !$scope.subPartyLoader) { 
						$scope.loading = false;
						$interval.cancel(interval);
				 }
			  }
		} else {
			$scope.agent_show_flag = false;
	        $rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","loading",$scope.search,"party_disable_flag");
		}
			
	};

	$scope.invoice_status_map = {
			"paid" : {"paid_flag_exp" : "", "unpaid_flag_exp" : "noExport", "paid_flag" : true, "unpaid_flag" : false },
			"unpaid" : {"paid_flag_exp":"noExport", "unpaid_flag_exp" : "", "paid_flag" : false , "unpaid_flag" : true },
	};
	
	$scope.status_flg_map = {
			"C" : {"status_flg" : "Completed"},
			"A"	: {"status_flg" : "Pending"},
			"P"	: {"status_flg" : "Partially Paid"},
			"F"	: {"status_flg" : "Force Closed"},
	};
	
	var edit_List = new Map();
	
    $scope.getBal = function() {
        var buyer_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
        $scope.buyer_name = $rootScope.partyName[buyer_id];
        
        $("#errorBox").html("").addClass("hidden");
        var authData             = Object.create(null);
        authData.req_instn_id    = $cookies['master_instn'];
        authData.party_instn_id    = buyer_id;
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
                $("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',WARNING)).removeClass("success-found  hidden").addClass("error-found ");    
            }
            
        }, function myError(response) {
            $timeout(function() {
                $scope.loading = false;
            }, 1000);
        });
    };

	$scope.createInstrAndPay = function() {
		//var instrId = $scope.createInstr($scope.payInstr);
		//var instrId = $scope.createInstr($scope.matchInstr);
		$scope.storeInstCreateDataAndRedirect();
	}
	
	$scope.storeInstCreateDataAndRedirect = function(){
		
		var reqData = $scope.createInvCreateReqData();
		reqData.tot_inst_amt = getAmountFromFormattedAmount($scope.total_inv_amount);
		if(reqData.tot_inst_amt <= 0 ){
			showError("errorBox","Please select valid invoices");
			return
		}
		console.log("inst  req data "+JSON.stringify(reqData));
		var key = "ID"+Date.now() + Math.random();
		$rootScope.storeData(key,reqData);

		var hrefVal = "#/invoice_payment?instr_data_set=Y&ref=" + key;
		var anchorElem = document.getElementById("invPayLink");
		anchorElem.setAttribute("href", hrefVal);
		anchorElem.click();
	}
	/*$scope.payInstr = function(responseData) {
		var instrId = responseData.data.instr_id;
		var sellerInstnId = $cookies['master_instn'];
		var buyerInstnId = $("#party_id").val().split("-")[0];
		var hrefVal = "#/invoice_payment?instr_id=" + instrId + 
			"&bId=" + buyerInstnId + "&sId=" + sellerInstnId;
		
		var anchorElem = document.getElementById("invPayLink");
		anchorElem.setAttribute("href", hrefVal);
		anchorElem.click();
	};*/

	$scope.matchInstr = function(responseData) {
		$scope.loading = true;
		$("#errorBox").html("").addClass("hidden");
		
		$scope.disablePayFromAcBtn = true;
		$scope.disableCreatePymtInstrBtn = true;
		$scope.disableCancelBtn = true;
		
		var reqData = {};
		reqData.seller_instn_id = $cookies['master_instn'];
		reqData.buyer_instn_id = $("#party_id").val().split("-")[0];
		reqData.instr_id = responseData.data.instr_id;		
		console.log("matchInstr, reqData : " + JSON.stringify(reqData));
		
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/invoice/instruction/match",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				//Route the user to success screen
				var hrefVal = "#/invoice_payment_success?instr_id=" + reqData.instr_id + 
					"&bId=" + reqData.buyer_instn_id + 
					"&sId=" + reqData.seller_instn_id + "&menuName=Invoice%20Payment%20Confirmation";
				
				var anchorElem = document.getElementById("invPaySuccessLink");
				anchorElem.setAttribute("href", hrefVal);
				anchorElem.click();

				/*$("#errorBox").html(get_formatted_data("Invoice Set paid successfully", MESSAGE,'',SUCCESS))
					.removeClass("success-found hidden").addClass("error-found ");*/
			} else {
				if($scope.payInstr) {
					$scope.payInstr(response);
				} else {
					var errMsg = response.data.resp_msg;
					if(isEmpty(errMsg)) {
						errMsg = "Error in making payment for the Invoice set";
					}
					showError("errorBox", errMsg);
					$scope.disableCancelBtn = false;
				}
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
	
	$scope.createInvCreateReqData = function(){
		var reqData = {};
		reqData.seller_instn_id = $cookies['master_instn'];
		reqData.buyer_instn_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
		reqData.instr_date = $rootScope.formatDate(new Date(), "yyyy-MM-dd");
		reqData.remarks = "";
		reqData.instr_data = [];

		for (var inv of edit_List.values()) {
			var invInstrData = {};
			invInstrData.invoice_id = inv.inv_id;
			invInstrData.instr_amt = Number(inv.amt_to_pay).toFixed(2);
			invInstrData.remarks = "";
			reqData.instr_data.push(invInstrData);
		}
		return reqData;
	}
	/*$scope.createInstr = function(successCallbackFn) {
		$scope.loading = true;
		var reqData = $scope.createInvCreateReqData();

		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/invoice/instruction/create",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				var instrId = response.data.instr_id;
				if(successCallbackFn) {
					javascript:successCallbackFn(response);
				} else {
					showSuccess("errorBox", "Invoice Instruction created successfully");
				}
				return instrId;
			} else {
				var errMsg = response.data.resp_msg;
				if(isEmpty(errMsg)) {
					errMsg = "Invoice Instruction could not be created successfully.";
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
	}*/

	$scope.search = function(fetch_more) {
		$scope.loading = true;
		$scope.more_exists =false;
		edit_List.clear();
		clearError("errorBox");
		if(isEmpty(fetch_more)){
			$scope.inv_list = [];
			$scope.paid_tot_amt = 0.0;
			$scope.pend_total_amt = 0.0;
			$scope.invoice.last_index = "";
			var buyer_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
			$scope.invoice.buyer_instn_id = buyer_id;
			$scope.invoice.agent_id = $("#agent_id").val();
			$scope.invoice.inv_id = $scope.inv_id;
			if(isEmpty($scope.invoice.buyer_instn_id) && isEmpty($scope.invoice.agent_id) && isEmpty($scope.invoice.inv_id)){
				showError("errorBox", "Any one of the above input field is mandatory");
				$scope.loading = false;
				return;
			}
			if($scope.buyer_flag == true){
				$scope.getBal();
			}
			$scope.total_inv_amount = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
			$scope.invoice.inv_end_date = $scope.date_range_end;
			if ($scope.paid_flag == true){
				$scope.invoice.inv_from_date = $scope.date_range_start;
			} else {
				$scope.invoice.inv_from_date = setDateStartForMoment(moment().subtract(12, 'month').startOf('month')).format('YYYY-MM-DD HH:mm:ss'); 
			}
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
				$scope.settings.selectAll = false;
				$scope.disable_update_flag = true;
				if($scope.mode != 'view' && $scope.status != 'paid' ){
					$scope.hide_flag = true;	
				}
				for (var i in invoice_list) {
					invoice_list[i].inv_date_for = get_formatted_data(invoice_list[i].inv_date,DATE);
					invoice_list[i].last_status_update_date_for = get_formatted_data(invoice_list[i].last_status_update_date,DATE);
					invoice_list[i].due_date = get_formatted_data(invoice_list[i].due_date,DATE)
					invoice_list[i].total_amt = get_formatted_data(invoice_list[i].total_inv_amt,AMOUNT);
					invoice_list[i].fmt_pend_amt = get_formatted_data(invoice_list[i].pending_amt,AMOUNT);
					invoice_list[i].fmt_paid_amt = get_formatted_data(invoice_list[i].paid_amt,AMOUNT);
					invoice_list[i].fmt_instr_amt = get_formatted_data(invoice_list[i].tot_instr_amt,AMOUNT);
					invoice_list[i].amt_to_pay = invoice_list[i].pending_amt - invoice_list[i].tot_instr_amt;
					invoice_list[i].amt_can_be_paid = invoice_list[i].pending_amt - invoice_list[i].tot_instr_amt;
					invoice_list[i].fmt_status_flg = $scope.status_flg_map[invoice_list[i].status_flg].status_flg;
					invoice_list[i].result = false;
					if(invoice_list[i].ack_flag == 'Y'){
						invoice_list[i].fmt_ack_flag = true;
					} else {
						invoice_list[i].fmt_ack_flag = false;
					}
					$scope.paid_tot_amt += invoice_list[i].paid_amt;
					$scope.pend_total_amt += invoice_list[i].pending_amt;
				} 
		        $scope.paid_total_amt = get_formatted_data($scope.paid_tot_amt,AMOUNT,FUNC_GET_AMT);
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
				}else{
              $scope.total_inv_amount = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
              $scope.paid_total_amt = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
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

	$scope.handleAmtToPayOnBlur = function(index, chkBoxVal) {
		var rowData = $scope.inv_list[index];
		var amtToPay = rowData.amt_to_pay;
		
		
		var amtToPayId = "#amt_to_pay_" + index;

		$(amtToPayId).removeClass("error-found-border");

		
		if (isNaN(amtToPay)) {
			$(amtToPayId).addClass("error-found-border");
			rowData.result = false;
			handleCheckBoxChange(rowData.result,index);
		}else if((rowData.amt_to_pay == 0 || rowData.amt_to_pay > rowData.amt_can_be_paid) && rowData.result){
			rowData.result = false;
			handleCheckBoxChange(rowData.result,index);
		}else {
			var pendingAmt = rowData.pending_amt;
			var scheduledAmt = rowData.tot_instr_amt;
			var invoiceId = rowData.inv_id;

			if (amtToPay > pendingAmt - scheduledAmt) {
				$(amtToPayId).addClass("error-found-border");
				rowData.result = false;
			}
		}

		$scope.inv_list[index] = rowData;
		$scope.modifyForm_Data_modal(rowData.result, index);
		var totpay_amt = 0;
		for (var e of edit_List.values()) {
			totpay_amt += new Number(e.amt_to_pay);
		}
		$scope.total_inv_amount = get_formatted_data(totpay_amt,AMOUNT,FUNC_GET_AMT);
	};

	$scope.handleCheckBoxChange = function(result, index) {
		$scope.modifyForm_Data_modal(result, index);
		var totpay_amt=0;
		for (var e of edit_List.values()) {
			totpay_amt += new Number(e.amt_to_pay);
		}
		$scope.total_inv_amount = get_formatted_data(totpay_amt,AMOUNT,FUNC_GET_AMT);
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
		if($scope.party_disable_flag != true) {
			$scope.party_id = "";
		}
		$scope.inv_id = "";
		$scope.inv_list = "";
		edit_List.clear();
		$scope.agent_id = "";
		$scope.paid_total_amt = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
		$scope.total_inv_amount = get_formatted_data("0.0",AMOUNT,FUNC_GET_AMT);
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
