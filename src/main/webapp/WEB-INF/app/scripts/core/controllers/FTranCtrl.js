angular.module('theme.demos.FTranCtrl', [])
   .controller('FTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$window','$location','$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout,$window,$location,$compile) {
	   'use strict';
	   $scope.loading 		= false;
	   $scope.merchants 	= $rootScope.merchants;
	   $scope.unclaimedTxn 	= Object.create(null);
       $scope.unclaimedTxn.start_num = 0;
	   $scope.status 		= "";
	   $scope.headingMap	= {"A":"All","E":"Expired","F":"Failed","I":"Pending","R":"Reversed","C":"Successful","U":"Unclaimed"};
	   $scope.statusMap		= {"A":"all","E":"expired","F":"failed","I":"pending","R":"reversed","C":"successful","U":"unclaimed"};
	   $scope.populatePayRef= function(paymentReference){
	       $("#payment_reference").val(paymentReference);
	       $scope.submitDate('U');
	   }
       $scope.init = function(){
   		 $scope.v_d_rd = "view";
    	 var url= window.location.href;
    	 split_instr_enabled = "Y";
		 $rootScope.navigated = true;
		 $scope.merchant_name	= "";
		 $scope.more_exists =false;
		 /*var cur_url = document.URL.split("?");
		  $scope.status = (cur_url[cur_url.length-1]).split("=")[1]; */
		 $scope.status= getParameterByName("status",url);
		 ($scope.status == 'A') ? $("#ALL").show():$("#ALL").hide();
		 $("#TranType").html($scope.headingMap[$scope.status] + ' ');
		 $scope.status	=	$scope.statusMap[$scope.status];
		 $rootScope.bindDataTable($("#tabletoolsAll"),true);
		 $rootScope.tabletoolsAll.rows().remove().draw();
		 $scope.tableHeadingMap();
		 $($rootScope.tabletoolsAll.column(0).header()).addClass("noExport");
		 /*	var cur_url = document.URL.split("?");
            $scope.page_id = (cur_url[cur_url.length - 1]).split("=")[1]; */
         $scope.page_id=  getParameterByName("status",url);
         var payRef=getParameterByName("pay_ref",url);
         if(!isEmpty(payRef)){
        	 $scope.populatePayRef(payRef);
         }
	   };
	   $scope.go_to_reverse = function(){
		   $window.location.href = $location.absUrl().split("#")[0]+"#/FTran?status=R";
	   };
	   $scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($scope.merchant_name);
	   };
	   $('#auto').autocomplete({'source':
		$rootScope.dataX,
		"minLength": 2
		});
	   $('input.toggle-vis').on( 'click', function (e) {
	        var column = $rootScope.tabletoolsAll.column( $(this).attr('data-column') );
	        column.visible( ! column.visible() );
			$compile($(".relcomplieNeeded"))($scope);
	    });
		$scope.submitDate = function (x){
		  $scope.more_exists =false;
		  if(x == 'U'){
			   $scope.unclaimedTxn 				= Object.create(null);
			   $rootScope.navigated 			= false;
			   $("#errorBox").html("");//.removeClass("error-found ").addClass("success-found  hidden");
		   	   $scope.unclaimedTxn.name         = "merchant_inquire_payments";
		   	   $scope.unclaimedTxn.user_id      = $cookies['xuser_id'];
		   	   $scope.unclaimedTxn.status       = $scope.status;
		   	   $scope.unclaimedTxn.sub_status   = $scope.sub_status;
			   $scope.unclaimedTxn.ign_status	= $scope.ign_status;
			   var cur_url = document.URL.split("?");
	           $scope.unclaimedTxn.txn_list_ref = (cur_url[cur_url.length - 1]).split("=")[1];
			   //$scope.unclaimedTxn.start_num    = 0;
		   	   $scope.unclaimedTxn.from_date    = $scope.date_range_start;
		   	   $scope.unclaimedTxn.to_date      = $scope.date_range_end;
		   	   
			   var number_of_milli_secs			= Math.abs((new Date($scope.unclaimedTxn.from_date)).getTime()-(new Date($scope.unclaimedTxn.to_date)).getTime());
			   var number_of_days				= Math.ceil(number_of_milli_secs / (1000 * 3600 * 24));
			   console.log(number_of_days);
			   var merch_id = $('#auto').val();
	           $scope.unclaimedTxn.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
	           $scope.unclaimedTxn.payment_reference = $("#payment_reference").val().trim();
	           if($scope.v_d_rd == "download"){
	        	   $scope.unclaimedTxn.download_flg = "Y";
	        	   $scope.unclaimedTxn.download_format ="csv";
	           }else{
	        	   $scope.unclaimedTxn.download_flg = "N";
	           }
			   if(!isEmpty($scope.unclaimedTxn.payment_reference)){
				   $scope.unclaimedTxn.from_date    = "";
				   $scope.unclaimedTxn.to_date      = "";
			   }else if((number_of_days > 5) && ($scope.unclaimedTxn.merchant_id == undefined || $scope.unclaimedTxn.merchant_id == null || $scope.unclaimedTxn.merchant_id == "")){
				   $("#errorBox").html(get_formatted_data('Date range cannot be more than 5 days, if merchant id not entered.',MESSAGE,'',FAILURE)).removeClass("hidden");
				 return;
	           }else{
					if($scope.unclaimedTxn.merchant_id == undefined || $scope.unclaimedTxn.merchant_id == null || $scope.unclaimedTxn.merchant_id == ""){
							$scope.unclaimedTxn.merchant_id = null;
					}
			   }
			   ref_index = 0;
			   $scope.total_amount = 0;
			   $rootScope.tabletoolsAll.rows().remove().draw();
			   $scope.unclaimedTxn.last_index = "";
	   	   	   $("#total_amount").html("Total Amount : ");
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
				if((cur_url[cur_url.length - 1]).split("=")[1] == $scope.unclaimedTxn.txn_list_ref){
					if(response.data.resp_code == "7599"){
						$("#errorBox").html(get_formatted_data(response.data.resp_msg+" <a href='#/UserInbox'> Click Here</a> to view Inbox",MESSAGE,'',SUCCESS)).removeClass("error-found  hidden").addClass("success-found");
					}else if(response.data.resp_code == "7000"){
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
					}else if(response.data.resp_code == "7340"){
						
					}else{
						$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',WARNING)).removeClass("success-found  hidden").addClass("error-found ");	
					}
					$("#submit").prop('disabled', false);
					$rootScope.tabletoolsAll.buttons().enable();
					$scope.loading = false;
					$scope.more_exists_loading = false;
				}
	   	    }, function myError(response){
				$("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
	   	     $("#submit").prop('disabled', false);
	   	    	$timeout(function(){
		            $scope.loading = false;
		            $scope.more_exists_loading = false;
		        });
	   	    });
      };
	  $scope.tableHeadingMap = function(){
		  $scope.card_hold_name_show = false;
		  $("#total_amount").html("").addClass("hidden");
		  $rootScope.tabletoolsAll.column(13).visible(false);
		  $scope.revd_amt_show = false;
		  $rootScope.tabletoolsAll.column(15).visible(false);
		  $rootScope.tabletoolsAll.column(16).visible(false);
		  $rootScope.tabletoolsAll.column(17).visible(false);
		  $rootScope.tabletoolsAll.column(18).visible(false);
		  $rootScope.tabletoolsAll.column(19).visible(false);
		  $rootScope.tabletoolsAll.column(20).visible(false);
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
			  $rootScope.tabletoolsAll.column(10).visible(false);
			  $rootScope.tabletoolsAll.column(11).visible(false);
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  document.getElementById("checkbox-10").checked = false;
			  document.getElementById("checkbox-11").checked = false;
			  document.getElementById("checkbox-12").checked = true;
		  }
		  else if($("#TranType").html().split(" ")[0] == "Unclaimed"){
			  $scope.sub_status = "N";
			  $rootScope.tabletoolsAll.column(10).visible(false);
			  $rootScope.tabletoolsAll.column(11).visible(false);
			  document.getElementById("checkbox-10").checked = false;
			  document.getElementById("checkbox-11").checked = false;
			  $rootScope.tabletoolsAll.column(6).visible(false);
			  $rootScope.tabletoolsAll.column(7).visible(false);
			  document.getElementById("checkbox-12").checked = true;
			  $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
			  $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
		  }
	  };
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
		  else if($("#TranType").html().split(" ")[0] == "Unclaimed"){
			  $scope.update_unclaimed(tran_list);
		  }
		  else if($("#TranType").html().split(" ")[0] == "Successful"){
			  $scope.update_success(tran_list);
		  }
		  $rootScope.tabletoolsAll.on( 'order.dt search.dt', function () {
				$rootScope.tabletoolsAll.column(0, {search:'applied', order:'applied'}).nodes().each( function (cell, i) {
						cell.innerHTML = i+1;
				});
		 }).draw();
		 $compile($(".relcomplieNeeded"))($scope);
	  }
	  $scope.update_all = function(tran_list){
		  var data = [];
		  for(var i=0;i<tran_list.length;i++){
				if(tran_list[i].sub_status != "E" && tran_list[i].sub_status != "N"){
					var row  = [];
						row.push('');
						row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
						row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
						row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
						row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].revd_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i].store_id));
						row.push(get_formatted_data(tran_list[i].fmt_operator_id));
						row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS));
						row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
						row.push(get_formatted_data(tran_list[i].merchant_id));
						row.push(get_formatted_data(tran_list[i].merchant_name));
						row.push('');
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
						row.push(get_formatted_data(tran_list[i].remarks));
						row.push(get_formatted_data(tran_list[i].confirm_id));
						row.push(get_formatted_data(tran_list[i].auth_id));
						data.push(row);
					ref_index++;
			  }
		  }
		  $rootScope.tabletoolsAll.rows.add(data).draw();
	  }
	  $scope.update_expired = function(tran_list){
		  var data = [];
		  for(var i=0;i<tran_list.length;i++){
			  var row  = [];
					row.push('');
					row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
					row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
					row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
					row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
					row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
					row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
					row.push(get_formatted_data(tran_list[i].revd_amt,AMOUNT));
					row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
					row.push(get_formatted_data(tran_list[i].store_id));
					row.push(get_formatted_data(tran_list[i].fmt_operator_id));
					row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_FAILED_DESCRIPTION));
					row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
					row.push(get_formatted_data(tran_list[i].merchant_id));
					row.push(get_formatted_data(tran_list[i].merchant_name));
					row.push('');
					row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
					row.push(get_formatted_data(tran_list[i].remarks));
					row.push(get_formatted_data(tran_list[i].confirm_id));
					row.push(get_formatted_data(tran_list[i].auth_id));
					data.push(row);
				ref_index++;
		  }
		  $rootScope.tabletoolsAll.rows.add(data).draw();
	  };
	  $scope.update_failed = function(tran_list){
			var data = [];
			for(var i=0;i<tran_list.length;i++){
				var row  = [];
							row.push('');
							row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
							row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
							row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
							row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
							row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
							row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
							row.push(get_formatted_data(tran_list[i].revd_amt,AMOUNT));
							row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
							row.push(get_formatted_data(tran_list[i].store_id));
							row.push(get_formatted_data(tran_list[i].fmt_operator_id));
							row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_FAILED_DESCRIPTION));
							row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
							row.push(get_formatted_data(tran_list[i].merchant_id));
							row.push(get_formatted_data(tran_list[i].merchant_name));
							row.push('');
							row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
							row.push(get_formatted_data(tran_list[i].remarks));
							row.push(get_formatted_data(tran_list[i].confirm_id));
							row.push(get_formatted_data(tran_list[i].auth_id));
							data.push(row);
						ref_index++;
			  }
		$rootScope.tabletoolsAll.rows.add(data).draw();
	  }
	  $scope.update_pending = function(tran_list){
			var data = [];
			for(var i=0;i<tran_list.length;i++){
				var row  = [];
						row.push('');
						row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
						row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
						row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
						row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].revd_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i].store_id));
						row.push(get_formatted_data(tran_list[i].fmt_operator_id));
						row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
						row.push(get_formatted_data(tran_list[i].pg_url_shortcode));
						row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
						row.push(get_formatted_data(tran_list[i].merchant_id));
						row.push(get_formatted_data(tran_list[i].merchant_name));
						row.push('');
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
						row.push(get_formatted_data(tran_list[i].remarks));
						row.push(get_formatted_data(tran_list[i].confirm_id));
						row.push(get_formatted_data(tran_list[i].auth_id));
						data.push(row);
					ref_index++;
			}
		$rootScope.tabletoolsAll.rows.add(data).draw();
	  }
	  $scope.update_reversed = function(tran_list){
			var data = [];
			for(var i=0;i<tran_list.length;i++){
				var row  = [];
						row.push('');
						row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
						row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
						row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
						row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].revd_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i].store_id));
						row.push(get_formatted_data(tran_list[i].fmt_operator_id));
						row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS));
						row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
						row.push(get_formatted_data(tran_list[i].merchant_id));
						row.push(get_formatted_data(tran_list[i].merchant_name));
						row.push('');
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
						row.push(get_formatted_data(tran_list[i].remarks));
						row.push(get_formatted_data(tran_list[i].confirm_id));
						row.push(get_formatted_data(tran_list[i].auth_id));
						data.push(row);
					ref_index++;
			}
		$rootScope.tabletoolsAll.rows.add(data).draw();
	  }
	  $scope.update_success = function(tran_list){
			var data = [];
			for(var i=0;i<tran_list.length;i++){
				  if(tran_list[i].sub_status == "C"){
						$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt);
				  }else if(tran_list[i].sub_status == "V"){
						$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
				  }
				  var row  = [];
						row.push('');
						row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
						row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
						row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
						row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i],AMOUNT,FUNC_GET_REVD_AMT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i].store_id));
						row.push(get_formatted_data(tran_list[i].fmt_operator_id));
						row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS));
						row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
						row.push(get_formatted_data(tran_list[i].merchant_id));
						row.push(get_formatted_data(tran_list[i].merchant_name));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
						row.push(get_formatted_data(tran_list[i].remarks));
						row.push(get_formatted_data(tran_list[i].confirm_id));
						row.push(get_formatted_data(tran_list[i].auth_id));
						data.push(row);
					ref_index++;
			  }
		 $rootScope.tabletoolsAll.rows.add(data).draw();
	  };
	  $scope.update_unclaimed = function(tran_list){
			var data = [];
			for(var i=0;i<tran_list.length;i++){
				var row  = [];
						row.push('');
						row.push(get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP));
						row.push(get_formatted_data(tran_list[i].payment_date,DATE_TIME));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_INVOICE_DETAIL,ref_index));
						row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date,DATE),NOWRAP));
						row.push(get_formatted_data(tran_list[i].invoice_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i].total_amt,AMOUNT));
						row.push(get_formatted_data(tran_list[i],AMOUNT,FUNC_GET_REVD_AMT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL,FUNC_GET_PAYMENT_DETAIL,ref_index));
						row.push(get_formatted_data(tran_list[i].store_id));
						row.push(get_formatted_data(tran_list[i].fmt_operator_id));
						row.push(get_formatted_data(tran_list[i],CUSTOMER_REF));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS));
						row.push(get_formatted_data(tran_list[i],META_DATA,FUNC_GET_ATTEMPT_DETAIL));
						row.push(get_formatted_data(tran_list[i].merchant_id));
						row.push(get_formatted_data(tran_list[i].merchant_name));
						row.push('');
						row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
						row.push(get_formatted_data(tran_list[i].remarks));
						row.push(get_formatted_data(tran_list[i].confirm_id));
						row.push(get_formatted_data(tran_list[i].auth_id));
						data.push(row);
					ref_index++;
			  }
		$rootScope.tabletoolsAll.rows.add(data).draw();
	  }
	  $scope.showEasyPayData = function(index){
			
    		var additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13];
			console.log("1234"+additional_data);
    		var addnl_data = JSON.parse(additional_data.data.addnl_info);
    		var displayDiv = "";
			console.log(additional_data.data.addnl_info);
    		for (var i in addnl_data){
    			displayDiv += "<tr><td>"+i+"</td>";
    			displayDiv += "<td>"+addnl_data[i]+"</td></tr>";
    		}
    		$("#addnl_data").html(displayDiv);
        }
    	$rootScope.recompile = function() {
            //console.log("fvhf");
            $compile($(".relcomplieNeeded"))($scope);
            $(".relcomplieNeeded").removeClass("relcomplieNeeded").addClass("compileDone");
        };
	  function setDates(fd, td) {
		console.log(typeof fd + "  " + td);
		if(typeof fd == "undefined" || typeof td == "undefined") {
			$("#errorBox").html("<i class='fa fa-warning'></i>"+" Please check entered dates").removeClass("success-found  hidden").addClass("error-found ");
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
