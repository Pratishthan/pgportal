angular.module('theme.demos.sellerInvPaidlist', ['datatables', 'datatables.buttons'])
.controller('sellerInvPaidlistctrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
	$scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
		extend: 'csv',
		exportOptions: {
			columns: [1, 2, 3, 4,5,6]
		}
	},
	{
		extend: 'print',
		exportOptions: {
			columns: [1, 2, 3, 4,5,6]
		}
	},
	{
		extend: 'excel',
		exportOptions: {
			columns: [1, 2, 3, 4,5,6]
		}
	}
	]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1),
		DTColumnDefBuilder.newColumnDef(2),
		DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5)
		];
	$scope.init = function() {
		$scope.v_d_rd = "view";
		var url= window.location.href;
		split_instr_enabled = "Y";
		$rootScope.navigated = true;
		$scope.hide_flag = false;
		$scope.merchant_name	= "";
		$scope.more_exists =false; 
		$scope.status= getParameterByName("status",url);
		($scope.status == '') ? $("#ALL").show():$("#ALL").hide();
		$scope.parties		=  [];
		$scope.fetchParties();
	};
	var edit_List = new Map();
	var i = 0;
	
	$scope.fetchParties = function(){
		var fetchPartiesData 			= Object.create(null);
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.loading = true;
        $http({
            method: "POST",
            url: path + "/sub/party/list",
            data: JSON.stringify(fetchPartiesData),
            dataType: 'json'
        }).then(function mySucces(response) {
        	console.log(JSON.stringify(response));
        	$scope.loading = false;
			if(response.data.resp_code == "7000") {
				var partiesData = response.data.requests;
				for(i in partiesData){
					partiesData[i].key   = partiesData[i].party_instn_id;
					partiesData[i].value = partiesData[i].party_instn_id +"-"+partiesData[i].party_name;
				}
				$scope.parties =  partiesData;
			}else{
				var defParty 	= Object.create(null);
				defParty.key 	= $cookies['xinstn_id'];
				defParty.value 	= $cookies['xinstn_id'] + "-" + $rootScope.institutionName;
				$scope.parties.push(defParty);
				$scope.party_reqd= false;
				$scope.party_id	 = defParty.key;
				$scope.party_name= defParty.value;
			}
        }, function myError(response) {
            $timeout(function() {
            	$scope.loading = false;
            }, 1000);
        });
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
		}).then(function mySucces(response) {
			console.log(JSON.stringify(response));
			$scope.loading = false;
			if(response.data.resp_code == "7000") {
				var partiesData = response.data.requests;
				for(i in partiesData){
					partiesData[i].key   = partiesData[i].party_instn_id;
					partiesData[i].value = partiesData[i].party_instn_id +"-"+partiesData[i].party_name;
				}
				$scope.parties =  partiesData;
			}else{
				var defParty 	= Object.create(null);
				defParty.key 	= $cookies['xinstn_id'];
				defParty.value 	= $cookies['xinstn_id'] + "-" + $rootScope.institutionName;
				$scope.parties.push(defParty);
				$scope.party_reqd= false;
				$scope.party_id	 = defParty.key;
				$scope.party_name= defParty.value;
			}
		}, function myError(response) {
			$timeout(function() {
				$scope.loading = false;
			}, 1000);
		});
	};*/
	
	var wallet_amt;
		$scope.getBal = function() {
			console.log("get balance") 
			$("#errorBox").html("").addClass("hidden");
			var authData 			= Object.create(null);
			authData.req_instn_id	= $cookies['master_instn'];
			authData.wallet_fmt_id	= $scope.party_id;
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
				wallet_amt=response.data.acct_bal;
			}, function myError(response) {
				$timeout(function() {
					$scope.loading = false;
				}, 1000);
			});
		};
		$scope.loading = false;
		$scope.submitDate = function(request_type) {
			if (request_type == undefined || request_type == null){
				$rootScope.navigated  = false;
				$("#errorBox").html(" ");
				$scope.buyer_name=Object.create(null);
				$scope.buyer_name  = $("#party_id option:selected" ).text();
				$scope.walBal=Object.create(null);
				$scope.getBal();
				$scope.pendInvoice = Object.create(null);
				$scope.pendInvoice.name = "invoicelist";
				$scope.pendInvoice.seller_instn_id = $cookies['master_instn']
				console.info("invoice status",$scope.status);
				$scope.pendInvoice.inv_state = $scope.status;
				var invoice_id= "";
				console.log("invoice_id"+invoice_id);
				$scope.pendInvoice.invoice_id = invoice_id;	
				var buyer_id =$scope.party_id;
				console.log("buyer_id1-"+buyer_id);
				if (buyer_id != undefined && buyer_id != null && buyer_id != "") {
					$scope.pendInvoice.buyer_instn_id = buyer_id;
				}else{
					$("#errorBox").html(get_formatted_data("Please select Buyer id",MESSAGE,'',WARNING)).removeClass("success-found  hidden").addClass("error-found ");
					$scope.loading = false;
					return;
				}
				$scope.pendInvoice.device_type = "7";
				var dates = $("#date_range").html().replace(" to ", ",").split(",");
				if (dates[1] != undefined) {
					$scope.pendInvoice.inv_from_date = dates[0];
					$scope.pendInvoice.inv_end_date = dates[1];
				} else {
					var date = $.datepicker.formatDate('yy-mm-dd', new Date());
					$scope.pendInvoice.inv_from_date = date;
					$scope.pendInvoice.inv_end_date = date;
				}
			}
			console.log(JSON.stringify($scope.pendInvoice));
			var arr = window.location.pathname.split('/');
			var path = '/' + arr[1];
			$scope.loading = true;
			$("#submit").prop('disabled', true);
			$http({
				method: "POST",
				url: path + "/invoice/list",
				data: JSON.stringify($scope.pendInvoice),
				dataType: 'json'
			}).then(function mySucces(response) {
				var arr_list = Object.create(null);
				var tot_amt=0;
				if(response.data.resp_code == "7000"){
					arr_list = response.data.requests;
					$scope.disable_update_flag = true;
					$scope.hide_flag = true;
					console.log("response data"+JSON.stringify(response));
					if(response.data.requests != null){
						for (var i in arr_list) {
							arr_list[i].last_status_update_date=get_formatted_data(arr_list[i].last_status_update_date,DATE);
							arr_list[i].due_date=get_formatted_data(arr_list[i].due_date,DATE);
							arr_list[i].total_amt= get_formatted_data(arr_list[i].total_inv_amt,AMOUNT);
							arr_list[i].pend_amt= get_formatted_data(arr_list[i].pending_amt,AMOUNT);
							if(arr_list[i].status_flg=="A"){
								arr_list[i].status_flg = "Approved";
							}
							else if(arr_list[i].status_flg=="C"){
								arr_list[i].status_flg = "Completed";
							}
							else if(arr_list[i].status_flg=="P"){
								arr_list[i].status_flg = "Partially Paid";
							}
							else if(arr_list[i].status_flg=="F"){
								arr_list[i].status_flg = "Force Closed";
							}
							    tot_amt+=arr_list[i].total_inv_amt;
						}
						$scope.total_amt=get_formatted_data(tot_amt,AMOUNT);
						$scope.inv_list = arr_list; 
						console.log("response data"+$scope.inv_list);
					}
				}else{
					$scope.total_amt=get_formatted_data(tot_amt,AMOUNT);
					$scope.inv_list = arr_list;
					if(response.data.resp_code != "7340"){
						$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',WARNING)).removeClass("success-found  hidden").addClass("error-found ");
					}
				}
				$("#submit").prop('disabled', false);
				$scope.loading = false;
			},  function myError(response){
				$("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
				console.log(JSON.stringify(response));
				$timeout(function(){
					$scope.loading = false;
				});
			});
		};
		$(function() {
			
			function cb(start, end) {
				$('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
			}
			cb(moment().subtract(0, 'days'), moment());
			$('#reportrange').daterangepicker({
				ranges: {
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