
angular.module('theme.demos.aTranCtrl', [])
   .controller('aTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$location','$window', function($scope, $theme, $http, $cookies, $rootScope, $timeout,$location,$window) {
	   'use strict';
	   $scope.loading = false;
	   $scope.merchants = $rootScope.merchants; 
	   //$scope.unclaimedTxn = Object.create(null);
       //$scope.unclaimedTxn.start_num = 0;
	   $scope.status = "";
	   $scope.headingMap	= {"A":"All","E":"Expired","F":"Failed","I":"Pending","R":"Reversed","C":"Successful"};
	   $scope.statusMap	= {"A":"all","E":"expired","F":"failed","I":"pending","R":"reversed","C":"successful","U":"unclaimed"};
	   $scope.init = function(){
			$scope.ign_status = "";
			split_instr_enabled = "Y";
			$scope.merchant_name	= "";
			var cur_url = document.URL.split("?");
			$scope.status = (cur_url[cur_url.length-1]).split("=")[1];
			($scope.status == 'A') ? $("#ALL").show():$("#ALL").hide();
			$("#TranType").html($scope.headingMap[$scope.status] + ' ');
			$scope.status	=	$scope.statusMap[$scope.status];
			$rootScope.bindDataTable($("#tabletoolsAll"),true);
			$rootScope.tabletoolsAll.rows().remove().draw();
			$scope.tableHeadingMap();
	   };
	   $scope.go_to_reverse = function(){
		   $window.location.href = $location.absUrl().split("#")[0]+"#/aggrTran?status=R";
	   };
	   $scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($('#auto').val());
	   };
	   $('#auto').autocomplete({'source':
		$rootScope.dataX
		});
	   $('input.toggle-vis').on( 'click', function (e) {
	        var column = $rootScope.tabletoolsAll.column( $(this).attr('data-column') );
	        column.visible( ! column.visible() );
	    });
		$scope.submitDate = function (x){
			$scope.more_exists =false;
		   /*$rootScope.navigated = false;*/
		  if(x == 'U'){
			   $scope.unclaimedTxn = Object.create(null);
			   $("#errorBox").html("").removeClass("error-found").addClass("success-found hidden");
		   	   $scope.unclaimedTxn.name         = "merchant_inquire_payments";
		   	   $scope.unclaimedTxn.user_id      = $cookies['xuser_id'];
		   	   $scope.unclaimedTxn.status       = $scope.status;
		   	   $scope.unclaimedTxn.sub_status   = $scope.sub_status;
			   $scope.unclaimedTxn.ign_status	= $scope.ign_status;
			   var cur_url = document.URL.split("?");
	           $scope.unclaimedTxn.txn_list_ref = (cur_url[cur_url.length - 1]).split("=")[1];
		   	   $scope.unclaimedTxn.from_date    = $scope.date_range_start;
		   	   $scope.unclaimedTxn.to_date      = $scope.date_range_end;
		   	   var number_of_milli_secs			= Math.abs((new Date($scope.unclaimedTxn.from_date)).getTime()-(new Date($scope.unclaimedTxn.to_date)).getTime())
			   var number_of_days				= Math.ceil(number_of_milli_secs / (1000 * 3600 * 24));
			   console.log(number_of_days);
			   var merch_id = $('#auto').val();
			   $scope.unclaimedTxn.payment_reference = $("#payment_reference").val().trim();
	           $scope.unclaimedTxn.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
	           if($scope.unclaimedTxn.payment_reference != undefined && $scope.unclaimedTxn.payment_reference != null && $scope.unclaimedTxn.payment_reference.trim() != ""){
				   $scope.unclaimedTxn.from_date    = "";
				   $scope.unclaimedTxn.to_date      = "";
			   }else if( (number_of_days > 5) && ($scope.unclaimedTxn.merchant_id == undefined || $scope.unclaimedTxn.merchant_id == null || $scope.unclaimedTxn.merchant_id == "")){
				 $("#errorBox").html("<i class='fa fa-warning'></i> <span style='font-weight:500;'>Date range cannot be more than 5 days, if merchant id not entered!!!.</span>").removeClass("success-found hidden").addClass("error-found");
				 return;
	           	}
				else{
					if($scope.unclaimedTxn.merchant_id == undefined || $scope.unclaimedTxn.merchant_id == null || $scope.unclaimedTxn.merchant_id == ""){
							//$scope.unclaimedTxn.merchant_id = '__SUBMERCHANTS__';
					}
				}
				 ref_index = 0;
				 $rootScope.tabletoolsAll.rows().remove().draw(); 
				 $scope.total_amount = 0;
				 $("#total_amount").html("Total Amount : ");
				 $scope.unclaimedTxn.last_index = "";
		  }
		  else{
			  //$scope.unclaimedTxn.start_num += 20;
		  }
		  $scope.loading = true;
		  if($rootScope.tabletoolsAll.rows()[0].length>1){
		    	$scope.more_exists_loading = true;
		  }
		  $("#submit").prop('disabled', true);
		  $rootScope.tabletoolsAll.buttons().disable();
	   	  console.log(JSON.stringify($scope.unclaimedTxn));
	   	   var arr = window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/payment/requests/inquire",
	   	        data : JSON.stringify($scope.unclaimedTxn),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
				var cur_url = document.URL.split("?");
				if( (cur_url[cur_url.length - 1]).split("=")[1] == $scope.unclaimedTxn.txn_list_ref){
					$scope.loading = false;
					$scope.more_exists_loading = false;
					console.log(JSON.stringify(response));
					if(response.data.requests != null){
						$scope.filter_data(response.data.requests);
					}
					if(response.data.more_exists == "Y"){
						$scope.unclaimedTxn.last_index = response.data.last_index;
						$scope.more_exists =true;
						$("#tbl_footer").text("More data exists.");
					}else{
						$scope.no_more_data ="noExport";
						$("#total_amount").html("Total Amount : "+get_formatted_data($scope.total_amount,AMOUNT));
						$("tbl_footer").val("");
					}
					$("#submit").prop('disabled', false);
					$rootScope.tabletoolsAll.buttons().enable();
				}
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
	   	    	$timeout(function(){
		            $scope.loading = false;
		            $scope.more_exists_loading = true;
		        });
	   	    });
      };
	  $timeout(function(){
			$scope.submitDate('U');
			//console.log("TEST")
	  });
	  $scope.tableHeadingMap = function(){
		  $scope.card_hold_name_show = false;
		  $("#total_amount").html("").addClass("hidden");
		  $rootScope.tabletoolsAll.column(13).visible(false);
		  $rootScope.tabletoolsAll.column(15).visible(false);
		  $rootScope.tabletoolsAll.column(16).visible(false);
		  $scope.revd_amt_show = false;
		  if($("#TranType").html().split(" ")[0] == "All"){
			  $rootScope.tabletoolsAll.column(12).visible(false);
			  $rootScope.tabletoolsAll.column(6).visible(false);
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
		  }
		  else if($("#TranType").html().split(" ")[0] == "Expired"){
			  $scope.sub_status = "D";
			  $($rootScope.tabletoolsAll.column(12).header()).text('Description');
			  $("#fund_source").html("Description");
			  $rootScope.tabletoolsAll.column(12).visible(false);
			  $rootScope.tabletoolsAll.column(6).visible(false);
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
		  }
		  else if($("#TranType").html().split(" ")[0] == "Failed"){
			  $scope.ign_status = "D";
			  $($rootScope.tabletoolsAll.column(12).header()).text('Description');
			  $rootScope.tabletoolsAll.column(12).visible(false);
			  $rootScope.tabletoolsAll.column(6).visible(false);
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  $("#fund_source").html("Description");
			  $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
		  }
		  else if($("#TranType").html().split(" ")[0] == "Pending"){
			  $scope.sub_status = "I";
			  $rootScope.tabletoolsAll.column(6).visible(false);
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  $($rootScope.tabletoolsAll.column(12).header()).text('Payment URL');
			  document.getElementById("checkbox-12").checked = true;
			  $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
			  $("#fund_source").html("Payment URL");
		  }
		  else if($("#TranType").html().split(" ")[0] == "Reversed"){
			  $scope.sub_status = "E";
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
			  $rootScope.tabletoolsAll.column(10).visible(false);
			  $rootScope.tabletoolsAll.column(11).visible(false);
			  document.getElementById("checkbox-10").checked = false;
			  document.getElementById("checkbox-11").checked = false;
			  document.getElementById("checkbox-12").checked = true;
		  }
		  else if($("#TranType").html().split(" ")[0] == "Successful"){
			  $scope.card_hold_name_show = true;
			  $("#total_amount").html("").removeClass("hidden");
			  $scope.ign_status = "E";
			  $scope.revd_amt_show = true;
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  $rootScope.tabletoolsAll.column(10).visible(false);
			  $rootScope.tabletoolsAll.column(11).visible(false);
			  document.getElementById("checkbox-10").checked = false;
			  document.getElementById("checkbox-11").checked = false;
			  document.getElementById("checkbox-12").checked = true;
		  }
	  }
	  $scope.filter_data = function(tran_list){
		  if($("#TranType").html().split(" ")[0] == "All"){
			  $scope.update_all(tran_list);
		  }
		  else if($("#TranType").html().split(" ")[0] == "Expired"){
			  $scope.update_expired(tran_list);
		  }
		  else if($("#TranType").html().split(" ")[0] == "Failed"){
			  $scope.update_failed(tran_list);
		  }
		  else if($("#TranType").html().split(" ")[0] == "Pending"){
			  $scope.update_pending(tran_list);
		  }
		  else if($("#TranType").html().split(" ")[0] == "Reversed"){
			  $scope.update_reversed(tran_list);
		  }
		  else if($("#TranType").html().split(" ")[0] == "Successful"){
			  $scope.update_success(tran_list);
		  }
		  $rootScope.tabletoolsAll.on( 'order.dt search.dt', function () {
				$rootScope.tabletoolsAll.column(0, {search:'applied', order:'applied'}).nodes().each( function (cell, i) {
						cell.innerHTML = i+1;
				});
		 }).draw();
	  }
	  $scope.update_all = function(tran_list){
		  /*if(!$rootScope.navigated){ */
			  for(var i=0;i<tran_list.length;i++){
					if(tran_list[i].sub_status != "E" && tran_list[i].sub_status != "N"){
						$rootScope.tabletoolsAll.row.add(['',
														get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP),
														get_formatted_data(tran_list[i].payment_date,DATE_TIME),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index),
														get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP),
														get_formatted_data(tran_list[i].invoice_amt,AMOUNT),
														get_formatted_data(tran_list[i].total_amt,AMOUNT),
														get_formatted_data(tran_list[i].revd_amt,AMOUNT),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index),
														get_formatted_data(tran_list[i].store_id),
														get_formatted_data(tran_list[i].fmt_operator_id),
														get_formatted_data(tran_list[i],CUSTOMER_REF),
														get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
														get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL),
														get_formatted_data(tran_list[i].merchant_id),
														get_formatted_data(tran_list[i].merchant_name),
														''
													]).draw();
													ref_index++;
				  }
			  }
		  /*}*/
	  }
	  $scope.update_expired = function(tran_list){
		  /*if(!$rootScope.navigated){*/
			  for(var i=0;i<tran_list.length;i++){
						$rootScope.tabletoolsAll.row.add(['',
														get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP),
														get_formatted_data(tran_list[i].payment_date,DATE_TIME),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index),
														get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP),
														get_formatted_data(tran_list[i].invoice_amt,AMOUNT),
														get_formatted_data(tran_list[i].total_amt,AMOUNT),
														get_formatted_data(tran_list[i].revd_amt,AMOUNT),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index),
														get_formatted_data(tran_list[i].store_id),
														get_formatted_data(tran_list[i].fmt_operator_id),
														get_formatted_data(tran_list[i],CUSTOMER_REF),
														get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_FAILED_DESCRIPTION),
														get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL),
														get_formatted_data(tran_list[i].merchant_id),
														get_formatted_data(tran_list[i].merchant_name),
														''
													]).draw();
													ref_index++;
			  }
		  /*}*/
	  }
	  $scope.update_failed = function(tran_list){
		  /*if(!$rootScope.navigated){*/
			  for(var i=0;i<tran_list.length;i++){
				  /*if(tran_list[i].sub_status != "D"){*/
						$rootScope.tabletoolsAll.row.add(['',
														get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP),
														get_formatted_data(tran_list[i].payment_date,DATE_TIME),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index),
														get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP),
														get_formatted_data(tran_list[i].invoice_amt,AMOUNT),
														get_formatted_data(tran_list[i].total_amt,AMOUNT),
														get_formatted_data(tran_list[i].revd_amt,AMOUNT),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index),
														get_formatted_data(tran_list[i].store_id),
														get_formatted_data(tran_list[i].fmt_operator_id),
														get_formatted_data(tran_list[i],CUSTOMER_REF),
														get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_FAILED_DESCRIPTION),
														get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL),
														get_formatted_data(tran_list[i].merchant_id),
														get_formatted_data(tran_list[i].merchant_name),
														''
													]).draw();
													ref_index++;
				  /*}*/
			  }
		  /*}*/
	  }
	  $scope.update_pending = function(tran_list){
		  /*if(!$rootScope.navigated){*/
			  for(var i=0;i<tran_list.length;i++){
				  /*if(tran_list[i].sub_status != "N" && tran_list[i].sub_status != "P"){*/
					  					$rootScope.tabletoolsAll.row.add(['',
														get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP),
														get_formatted_data(tran_list[i].payment_date,DATE_TIME),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index),
														get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP),
														get_formatted_data(tran_list[i].invoice_amt,AMOUNT),
														get_formatted_data(tran_list[i].total_amt,AMOUNT),
														get_formatted_data(tran_list[i].revd_amt,AMOUNT),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index),
														get_formatted_data(tran_list[i].store_id),
														get_formatted_data(tran_list[i].fmt_operator_id),
														get_formatted_data(tran_list[i],CUSTOMER_REF),
														get_formatted_data(tran_list[i].pg_url_shortcode),
														get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL),
														get_formatted_data(tran_list[i].merchant_id),
														get_formatted_data(tran_list[i].merchant_name),
														''
													]).draw();
													ref_index++;
				  /*}*/
			  }
		  /*}*/
	  }
	  $scope.update_reversed = function(tran_list){
		  /*if(!$rootScope.navigated){*/
			  for(var i=0;i<tran_list.length;i++){
					$rootScope.tabletoolsAll.row.add(['',
														get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP),
														get_formatted_data(tran_list[i].payment_date,DATE_TIME),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index),
														get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP),
														get_formatted_data(tran_list[i].invoice_amt,AMOUNT),
														get_formatted_data(tran_list[i].total_amt,AMOUNT),
														get_formatted_data(tran_list[i].revd_amt,AMOUNT),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index),
														get_formatted_data(tran_list[i].store_id),
														get_formatted_data(tran_list[i].fmt_operator_id),
														get_formatted_data(tran_list[i],CUSTOMER_REF),
														get_formatted_data(tran_list[i].address_type,DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
														get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL),
														get_formatted_data(tran_list[i].merchant_id),
														get_formatted_data(tran_list[i].merchant_name),
														''
													]).draw();
													ref_index++;
			  }
		  /*}*/
	  }
	  $scope.update_success = function(tran_list){
		  console.log("TESTER2----");
		  /*if(!$rootScope.navigated){*/
			  for(var i=0;i<tran_list.length;i++){
				  /*if(tran_list[i].sub_status == "C" || tran_list[i].sub_status == "R" || tran_list[i].sub_status == "V"){*/
				  if(tran_list[i].sub_status == "C"){
						$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt);
				  }else if(tran_list[i].sub_status == "V"){
						$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
				  }
					$rootScope.tabletoolsAll.row.add(['',
														get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP),
														get_formatted_data(tran_list[i].payment_date,DATE_TIME),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index),
														get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP),
														get_formatted_data(tran_list[i].invoice_amt,AMOUNT),
														get_formatted_data(tran_list[i].total_amt,AMOUNT),
														get_formatted_data(tran_list[i],AMOUNT,FUNC_GET_REVD_AMT_DETAIL,ref_index),
														get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index),
														get_formatted_data(tran_list[i].store_id),
														get_formatted_data(tran_list[i].fmt_operator_id),
														get_formatted_data(tran_list[i],CUSTOMER_REF),
														get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
														get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL),
														get_formatted_data(tran_list[i].merchant_id),
														get_formatted_data(tran_list[i].merchant_name),
														get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS),
													]).draw();
													ref_index++;
				  /*}*/
			  }
		  /*} */
	  }
	  function setDates(fd, td) {
		console.log(typeof fd + "  " + td);
		if(typeof fd == "undefined" || typeof td == "undefined") {
			$("#errorBox").html("<i class='fa fa-warning'></i> Please check entered dates").removeClass("success-found hidden").addClass("error-found");
			return false;
		}
		$scope.unclaimedTxn.from_date = $rootScope.formatDate(fd,"yyyy")+"-"+$rootScope.formatDate(fd,"MM")+"-"+$rootScope.formatDate(fd,"dd")+" 00:00:00";
		$scope.unclaimedTxn.to_date = $rootScope.formatDate(td,"yyyy")+"-"+$rootScope.formatDate(td,"MM")+"-"+$rootScope.formatDate(td,"dd")+" 23:59:59"; 
		
	  }
	  $(function() {
		    function cb(start, end) {
		    	 $scope.date_range_start = start.format('YYYY-MM-DD HH:mm:ss'); 
		    	 $scope.date_range_end   = end.format('YYYY-MM-DD HH:mm:ss');
		         $('#reportrange span').html(start.format('DD-MM-YYYY HH:mm:ss') + ' to ' + end.format('DD-MM-YYYY  HH:mm:ss'));
		    }
		    cb(setDateStartForMoment(moment()).subtract(0, 'days'), setDateEndForMoment(moment()));
		
		    $('#reportrange').daterangepicker({
		    	"timePicker": true,
		    	"timePicker12Hour": false,
		        "timePickerSeconds": true,
		    	"timePickerIncrement":1,
		        "startDate": setDateStartForMoment(moment()),
		        "endDate": setDateEndForMoment(moment()),
		        "ranges": {
		           'Today': [setDateStartForMoment(moment()), setDateEndForMoment(moment())],
		           'Yesterday': [setDateStartForMoment(moment()).subtract(1, 'days'), setDateEndForMoment(moment()).subtract(1, 'days')],
		           'Last 7 Days': [setDateStartForMoment(moment()).subtract(6, 'days'), setDateEndForMoment(moment())],
		           'Last 30 Days': [setDateStartForMoment(moment()).subtract(29, 'days'), setDateEndForMoment(moment())],
		           'This Month': [setDateStartForMoment(moment()).startOf('month'), setDateEndForMoment(moment()).endOf('month')],
		           'Last Month': [setDateStartForMoment(moment()).subtract(1, 'month').startOf('month'), setDateEndForMoment(moment()).subtract(1, 'month').endOf('month')]
		        }
		        
		    }, cb);
		  });
}]);
