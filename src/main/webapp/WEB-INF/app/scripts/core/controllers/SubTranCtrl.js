angular.module('theme.demos.SubTranCtrl', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('SubTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns:  ':visible'
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns:  ':visible'
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns:  ':visible'
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6)
	];
	$scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3)
        ];
	var inst = $cookies['xinstn_id'];
    $scope.init = function(){
		$scope.tran_list		     =  [];
		 if(inst=="FPOPER" || inst=="INDUSOPER"){
				$scope.fpoper_tab=true;
				$scope.merchant_name ="";
		}
		 var url = window.location.href;
         console.log(url);
         $scope.status = getParameterByName("status", url);
         if(isEmpty($scope.status)){
         	$scope.status = "successful";
         }
        /* $scope.ign_status = getParameterByName("ign_status", url);
         if(isEmpty($scope.ign_status)){
         	if($scope.status == "successful"){
         		$scope.ign_status = "E";
         	}else{
         		$scope.ign_status = "";
         	}
         }
         $scope.sub_status = getParameterByName("sub_status", url);
         if(isEmpty($scope.sub_status)){
         	$scope.sub_status = "";
         }*/
		 $scope.suc_screen_flag = getParameterByName("suc_scr", url);
		 $scope.suc_scr = false;
		 if(!isEmpty($scope.suc_screen_flag)){
			 if($scope.suc_screen_flag=="Y"){
				 $scope.suc_scr = true;
				 $scope.status_acc = "C";
			 }
         }
		 $scope.rev_screen_flag = getParameterByName("rev_scr", url);
		 $scope.rev_scr = false;
		 if(!isEmpty($scope.rev_screen_flag)){
			 if($scope.rev_screen_flag=="Y"){
				 $scope.rev_scr = true;
				 $scope.status_acc = "R,V";
			 }
         }
		 $scope.fail_screen_flag = getParameterByName("fail_scr", url);
		 $scope.fail_scr = false;
		 if(!isEmpty($scope.fail_screen_flag)){
			 if($scope.fail_screen_flag=="Y"){
				 $scope.fail_scr = true;
				 $scope.status_acc = "F";
			 }
         }
         $scope.farmer_search = getParameterByName("farmer_search", url);      
		 if(!isEmpty($scope.farmer_search)){
			 if($scope.farmer_search=="Y"){
				 $scope.farmer_search_div = true;
			 }
         }
		 $(".daterangepicker").addClass('notranslate');
	};
	$scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($scope.merchant_name);
	   };
	  $('#auto').autocomplete({'source':
		$rootScope.dataX,
		"minLength": 2
		});
	$scope.fetchRecs = function(start_num) {
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
           var authObj		         = Object.create(null);
		   var dates                 =  $scope.date_range.replace(" to ", ",").split(","); //$("#date_range").html().replace(" to ", ",").split(",");
		   var cur_url = document.URL.split("?");
		   authObj.from_date = dates[0] + " 00:00:00";
		   authObj.to_date = dates[1] + " 23:59:59";
		   
		   authObj.name				 = "merchant_inquire_payments";
           authObj.user_id 			 = $cookies['xuser_id'];
           authObj.status 			 = $scope.status;
           /*authObj.sub_status 		 = $scope.sub_status;
           authObj.ign_status		 = $scope.ign_status;*/
           authObj.payment_reference = $("#payment_reference").val().trim();
             if(start_num == 0){
			   $scope.tran_list      = [];
			   $scope.total_amount = 0;
		   }else{
			   authObj.last_index	 = start_num;
		   }
		   if($scope.fpoper_tab){
		   	   var number_of_milli_secs			= Math.abs((new Date(authObj.from_date)).getTime()-(new Date(authObj.to_date)).getTime());
			   var number_of_days				= Math.ceil(number_of_milli_secs / (1000 * 3600 * 24));
			   console.log(number_of_days);
			   if($scope.farmer_search_div){
				   if(!isEmpty($("#farmer_id").val())){
					   authObj.consumer_id  = $("#farmer_id").val().trim();
					   authObj.consumer_instn_id = "BAGRI";
				   }
				   
			   }else{
				   var merch_id = $('#auto').val();
				   authObj.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
			   }
			   if(authObj.payment_reference != undefined && authObj.payment_reference != null && authObj.payment_reference != ""){
				   authObj.from_date    = "";
				   authObj.to_date      = "";
			   }else if(number_of_days > 5 && isEmpty(authObj.merchant_id) && isEmpty(authObj.consumer_id)){
				   if($scope.farmer_search_div){
					   $("#errorBox").html(get_formatted_data('Date range cannot be more than 5 days, if Farmer id not entered.',MESSAGE,'',FAILURE)).removeClass("hidden");
				   }else{
						$("#errorBox").html(get_formatted_data('Date range cannot be more than 5 days, if merchant id not entered.',MESSAGE,'',FAILURE)).removeClass("hidden");
				   }
				   return;
	           }
		   }else if(authObj.payment_reference != undefined && authObj.payment_reference != null && authObj.payment_reference != ""){
		   	   authObj.from_date    = "";
			   authObj.to_date      = "";
		   }
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/payment/requests/inquire",
	   	        data : JSON.stringify(authObj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.resp_code == "7000") {
		   	        var tran_list = response.data.requests;
					var  tran_list_print =  [];
					for(var i in tran_list){
						if(tran_list[i].event_id=='' && $scope.status_acc.includes(tran_list[i].sub_status)){
							if (tran_list[i].sub_status == "C") {
								$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt);
								console.log($scope.total_amount);
							}else if (tran_list[i].sub_status == "V") {
								$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
							}
							tran_list[i].payment_date_for = get_formatted_data(tran_list[i].payment_date, DATE_TIME);
							tran_list[i].invoice_amt_for  = get_formatted_data(tran_list[i].invoice_amt, AMOUNT);
							tran_list[i].revd_amt_for  = get_formatted_data(tran_list[i].revd_amt, AMOUNT);
							tran_list[i].payment_ref_for  = get_formatted_data(tran_list[i].payment_reference);
							tran_list[i].customer_id_for  = get_formatted_data(tran_list[i].payment_list[0].address);
							tran_list[i].status           =	get_formatted_data(tran_list[i].sub_status,DESCRIPTION,FUNC_GET_STATUS_MAP);
							if(tran_list[i].sub_status=='F' && isEmpty(tran_list[i].error_desc)){
									tran_list[i].error_desc       = "Invalid OTP";
							}else{
								tran_list[i].error_desc       = get_formatted_data(tran_list[i].error_desc);
							}
							
							var addnl_info 				  = fetchAddnlInfoParams(tran_list[i].addnl_info);
							tran_list[i].name_for		  = addnl_info.name;
							tran_list[i].inv_amt_for	  = addnl_info.inv_amt;
							tran_list[i].inv_id_for		  = addnl_info.inv_id;
							tran_list_print.push(tran_list[i]);
							$scope.total_amount_for = get_formatted_data($scope.total_amount, AMOUNT);
						}else{
							//console.log("Cashin req ignore");
						}
					}
					if(start_num == 0 ){
						$scope.tran_list = tran_list_print;
					}else{
						$scope.tran_list = $scope.tran_list.concat(tran_list_print);
					}
					if(response.data.more_exists == 'Y'){
						$scope.fetchRecs(response.data.last_index);
					}
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				}else if(response.data.resp_code == "7340"){
					if(start_num == 0 ){
						$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
					}else{
						console.log("refetch");
					}
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.loading = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		         $scope.loading = false;
	   	    });
      };
	  
	  
	   function fetchAddnlInfoParams(addnl_info) {
            var addnl_inf_json = Object.create(null);
            try{
					addnl_inf_json 			= JSON.parse(addnl_info);
					addnl_inf_json.name 	= get_formatted_data(addnl_inf_json.name);
					addnl_inf_json.inv_id 	= get_formatted_data(addnl_inf_json.inv_id);
					
					if(addnl_inf_json.inv_amt == null || addnl_inf_json.inv_amt == undefined || addnl_inf_json.inv_amt == ""){
						addnl_inf_json.inv_amt 	= "N/A";
					}else{
						addnl_inf_json.inv_amt 	= get_formatted_data(addnl_inf_json.inv_amt,AMOUNT);
					}
			}catch (err){
					addnl_inf_json.name 	= get_formatted_data("");
					addnl_inf_json.inv_id 	= "N/A";
					addnl_inf_json.inv_amt 	= get_formatted_data("");
			}
            return addnl_inf_json;
        }
		function getMindate(){
			if(inst=="FPOPER" || inst=="INDUSOPER"){
				return ''
			}else{
				var curDate = new Date();	
				var maxDate = new Date();
				maxDate.setMonth(curDate.getMonth()-3);
				return maxDate;
			}
		}

	  $(function() {

          function cb(start, end) {
			  $scope.date_range = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');
              $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));	
          }
          cb(moment().subtract(0, 'days'), moment());

          $('#reportrange').daterangepicker({
			  minDate : getMindate(),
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
	$scope.showRevDetails = function(pay_ref,merch_id) {
		console.log("1")
		var obj = Object.create(null);
		obj.status =  'R';
		obj.orig_pay_ref = pay_ref;
		obj.merchant_id  = merch_id;
        var arr=window.location.pathname.split('/');
		var path='/'+arr[1];
	   	$scope.loading_rev_dtl = true;
		$scope.tran_list1 = [];
		$("#rev_dtls_err").html("");
		$scope.pay_ref_rev =  pay_ref;
		$http({
	   	        method : "POST",
	   	        url : path+"/inquire/reversal",
	   	        data : JSON.stringify(obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        //console.log(JSON.stringify(response.data));	
				if(response.data.resp_code == "0000") {
					var tran_list= response.data.rev_list;
					for(var i in tran_list){
						tran_list[i].rev_pay_for = tran_list[i].rev_pay_ref;
						tran_list[i].date 		 = getFormattedDate2(tran_list[i].created_at).split(" ")[0];
	                    tran_list[i].time 		 = getFormattedDate2(tran_list[i].created_at).split(" ")[1];
						tran_list[i].amt_for  	 = get_formatted_data(tran_list[i].reverse_amt, AMOUNT);
						tran_list[i].note_for  	 = get_formatted_data(tran_list[i].note)
					}
					$timeout(function() {
						$scope.tran_list1 = tran_list;
					}, 500);
				}else{
					$("#rev_dtls_err").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.loading_rev_dtl = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		        $scope.loading_rev_dtl = false;
	   	    });
	};
	  
}]);
