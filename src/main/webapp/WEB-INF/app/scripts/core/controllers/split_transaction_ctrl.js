angular.module('theme.demos.split_transaction_ctrl', [])
.controller('split_transaction_ctrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
		$scope.merchant_list =  Object.create(null);
		$scope.merchant_list.id = null;
		console.log("role is:::::"+$rootScope.p_role);
        console.log("instn class is:::::"+$rootScope.p_instnClass);
		if($rootScope.p_instnClass == undefined){
				$scope.p_instnClass = '04';
				console.log("TEST"+$scope.p_instnClass);
		}else{
				$scope.p_instnClass = $rootScope.p_instnClass;
		}
		$scope.merchant_id	= "";
		$rootScope.bindDataTable($("#tabletoolsAll"));
		$rootScope.tabletoolsAll.rows().remove().draw();
		$rootScope.tabletoolsAll.column(11).visible(false);
		
		if($scope.p_instnClass == "02" || $scope.p_instnClass == "03"){			
			  $rootScope.tabletoolsAll.column(3).visible(false);
			  $rootScope.tabletoolsAll.column(4).visible(false);
			  $rootScope.tabletoolsAll.column(8).visible(false);
			  $($rootScope.tabletoolsAll.column(3).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(4).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(8).header()).addClass("noExport");
			  $("#merchant_id").hide();
			  $("#merchant_name").hide();
			  $("#total_inv_amount").hide();
		}
	};
	var fun_sucess = function(data){
	    $('#auto').autocomplete({'source':
			data,
			"minLength": 2
			});
   };
$scope.SearchMerchant = function(){
	  $rootScope.SearchMerchant($('#auto').val(),fun_sucess);
   };
$scope.cr_dr_map = {"C":"Credit","D":"Debit"};
	$('input.toggle-vis').on( 'click', function (e) {
	        var column = $rootScope.tabletoolsAll.column( $(this).attr('data-column') );
	        column.visible( ! column.visible() );
	    });
		$scope.submitDate = function(){
			if($scope.p_instnClass != "01" && $scope.p_instnClass != "04" && (split_instr_enabled==null || split_instr_enabled=="N")){
				$("#split").click();
				return;
			}
			var request_obj = Object.create(null);
			var dates = $("#date_range").html().replace(" to ", ",").split(",");
			request_obj.start_date = dates[0];
			request_obj.end_date   = dates[1];
			request_obj.merchant_id_list = [];
			request_obj.exclude_merchant = $('#checkbox-ex').is(':checked');
			var merch_id = $('#auto').val();
			if(merch_id != undefined){
					merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
					if (merch_id != undefined && merch_id != null && merch_id != "") {
						request_obj.merchant_id = merch_id;
					}
			}
			if($scope.merchant_list.id != null && $scope.merchant_list.id != "" ) {
				$scope.merchant_ids = $scope.merchant_list.id.split(",");
				for(var i = 0;i<$scope.merchant_ids.length;i++){
						request_obj.merchant_id_list.push($scope.merchant_ids[i]);
				}
			}
			$rootScope.tabletoolsAll.rows().remove().draw();
			$("#submit").prop('disabled', true);
			$rootScope.tabletoolsAll.buttons().disable();
	   	  console.log(JSON.stringify(request_obj));
	   	   var arr = window.location.pathname.split('/');
	   	   $scope.loading = true;
	   	   var path='/'+arr[1];
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/split/tran/inquire",
	   	        data : JSON.stringify(request_obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	    	$scope.loading = false;
				$("#submit").prop('disabled', false);
				$rootScope.tabletoolsAll.buttons().enable();
				console.log(JSON.stringify(response));
				console.log(response.data.tran_list);
				var tran_list = response.data.tran_list;
				for(var i=0;i<tran_list.length;i++){
					$rootScope.tabletoolsAll.row.add(['',
													get_formatted_data(tran_list[i].invoice_id,NOWRAP),
													get_formatted_data(tran_list[i].payment_reference,NOWRAP),
													get_formatted_data(tran_list[i].merchant_id),
													get_formatted_data(tran_list[i].merchant_name),
													get_formatted_data(tran_list[i].bene_id,NOWRAP),
													get_formatted_data(tran_list[i].bene_name),
													get_formatted_data(tran_list[i].split_invoice_amount,AMOUNT,FUNC_GET_AMT_WITH),
													get_formatted_data(tran_list[i].orig_invoice_amt,AMOUNT,FUNC_GET_AMT_WITH),
													get_formatted_data($scope.cr_dr_map[tran_list[i].cr_dr_ind]),
													get_formatted_data(tran_list[i].payment_date,DATE),
													get_formatted_data(tran_list[i].instruction_date,DATE),
											]).draw();
				}
				$rootScope.tabletoolsAll.on( 'order.dt search.dt', function () {
						$rootScope.tabletoolsAll.column(0, {search:'applied', order:'applied'}).nodes().each( function (cell, i) {
						cell.innerHTML = i+1;
						});
				}).draw();
			},function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response))
				$("#submit").prop('disabled', false);
				$rootScope.tabletoolsAll.buttons().enable();
			});
		}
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
