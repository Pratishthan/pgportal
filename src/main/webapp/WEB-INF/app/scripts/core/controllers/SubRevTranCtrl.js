angular.module('theme.demos.SubRevTranCtrl', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('SubRevTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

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
        ]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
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
           authObj.status 			 = "successful";
           authObj.sub_status 		 = "";
           authObj.ign_status		 = "E";
           authObj.payment_reference = $("#payment_reference").val().trim();
		   if(!isEmpty($("#farmer_reg_no").val().trim())){
			    authObj.consumer_instn_id = 'BAGRI';
				authObj.consumer_id		 = $("#farmer_reg_no").val().trim();   
		   }
		   
             if(start_num == 0){
			   $scope.tran_list      = [];
			   $scope.total_amount = 0;
		   }else{
			   authObj.last_index	 = start_num;
		   }
		   /*if($scope.fpoper_tab){
		   	   var number_of_milli_secs			= Math.abs((new Date(authObj.from_date)).getTime()-(new Date(authObj.to_date)).getTime());
			   var number_of_days				= Math.ceil(number_of_milli_secs / (1000 * 3600 * 24));
			   console.log(number_of_days);
			   var merch_id = $('#auto').val();
	           authObj.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
			   if(authObj.payment_reference != undefined && authObj.payment_reference != null && authObj.payment_reference != ""){
				   authObj.from_date    = "";
				   authObj.to_date      = "";
			   }else if((number_of_days > 5) && (authObj.merchant_id == undefined || authObj.merchant_id == null || authObj.merchant_id == "")){
				   $("#errorBox").html(get_formatted_data('Date range cannot be more than 5 days, if merchant id not entered.',MESSAGE,'',FAILURE)).removeClass("hidden");
				   return;
	           }
		   }else */if(!isEmpty(authObj.payment_reference)){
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
	   	        //console.log(JSON.stringify(response.data));	
				if(response.data.resp_code == "7000") {
		   	        var tran_list = response.data.requests;
					var  tran_list_print =  [];
					for(var i in tran_list){
						if(tran_list[i].event_id==''){
							if (tran_list[i].sub_status == "C") {
								$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt);
								console.log($scope.total_amount);
								if(tran_list[i].payout_flag == "N"){
									tran_list[i].reverse = true;
								}
							}else if (tran_list[i].sub_status == "V") {
								$scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
								if(tran_list[i].payout_flag == "N"){
									tran_list[i].reverse = true;
								}
							}
							tran_list[i].payment_date_for = get_formatted_data(tran_list[i].payment_date, DATE_TIME);
							tran_list[i].invoice_amt_for  = get_formatted_data(tran_list[i].invoice_amt, AMOUNT);
							tran_list[i].invoice_amt_forw  = get_formatted_data(tran_list[i].invoice_amt, AMOUNT,FUNC_GET_AMT);
							tran_list[i].revd_amt_for     = get_formatted_data(tran_list[i].revd_amt, AMOUNT);
							tran_list[i].revd_amt_forw     = get_formatted_data(tran_list[i].revd_amt, AMOUNT,FUNC_GET_AMT);
							tran_list[i].pend_amt_fr_rev  = parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
							tran_list[i].pend_revd_amt_for= get_formatted_data(tran_list[i].pend_amt_fr_rev, AMOUNT);
							tran_list[i].pend_revd_amt_forw= get_formatted_data(tran_list[i].pend_amt_fr_rev, AMOUNT,FUNC_GET_AMT);
							tran_list[i].payment_ref_for  = get_formatted_data(tran_list[i].payment_reference);
							tran_list[i].customer_id_for  = get_formatted_data(tran_list[i].payment_list[0].address);
							tran_list[i].mob_no_masked    = "*****"+tran_list[i].mobile_no.substring(5,10);
							if(tran_list[i].pend_amt_fr_rev<=0){
								tran_list[i].reverse		  = false;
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
	  
	  $scope.reverse_fn  = function(index){
		  //$scope.reversal_obj = Object.create(null);
		 $scope.reversal_obj = $scope.tran_list[index];
		 //$scope.reversal_obj.amt_na = "true";
		 $scope.reversal_obj.revd_req_amt = $scope.reversal_obj.pend_amt_fr_rev;
		 $scope.reversal_obj.otp = "";
		 $scope.reversal_obj.rev_msg = "Reversal from "+$rootScope.institutionName+" ("+inst+")";
		 $scope.fetchUsers($scope.reversal_obj.customer_id_for);
	  }
	  $scope.fetchUsers = function(fmt_id){
			$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.req_instn_id	= 'BAGRI';
            /*if($scope.funds_transfer.farmer_id.toString().length !=10 ){ //&& $scope.funds_transfer.farmer_id.toString().length !=12
            	$("#errorBox").html(get_formatted_data("Invalid Farmer Details",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;
            }
            if($scope.funds_transfer.farmer_id.toString().length ==10){
            	authData.mobile_no	= $scope.funds_transfer.farmer_id.toString();
            }else{*/
            	authData.req_fmt_user_id= fmt_id;
            //}
        	var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/users/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "7000") {
	    			 if(response.data.users.length ==0){
	    			 	$("#errorBox").html(get_formatted_data("No farmers for this Reg. No.",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }else if(response.data.users.length ==1){
	    			 	var user_status 	= get_formatted_data(response.data.users[0].status);
						if(user_status == "Deactivated"){
	    			 		$("#errorBox").html(get_formatted_data("The farmer is deactivated so cannot make transactions",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 		return;
	    			 	}else {
	    			 		$("#genOtp").click();
							//$scope.OTPReq("G");
							$scope.requested = false;
							$scope.first_req = true;
	    			 	}
	    			 	 
	    			 }else{
						 $("#errorBox").html(get_formatted_data("System error.. more than one user for this id",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				$scope.requested        = false;
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
        
	  $scope.OTPReq = function(reqType){
			console.log(1);
        	 $timeout(function() {
             	$scope.resendBlocked = false;
             }, 60000);
        	$scope.resendBlocked 	= true;
        	$("#M_errorBox").html("").addClass("hidden");
        	var authData 			= Object.create(null);
            authData.txn_type 		= reqType;
            authData.entity_type 	= "CO";
			authData.template_id 	= "PAYEE_REFUND";
			authData.field_1		= "CR";
            authData.field_2		= "BAGRI";
            authData.field_3		= $scope.reversal_obj.customer_id_for;
            authData.notif_instn_id = "BAGRI";
            authData.req_type 		= "SUBSOTP";
            authData.notif_fmt_user_id = $scope.reversal_obj.customer_id_for;
            authData.amount			= $scope.reversal_obj.revd_req_amt;
            var addnl_data          = Object.create(null);
            addnl_data.merch_id     = $scope.instnId;
            addnl_data.merch_name   = $rootScope.institutionName;
            addnl_data.amount	    = $scope.reversal_obj.revd_req_amt;
			addnl_data.rev_msg	    = $scope.reversal_obj.rev_msg;
			
            authData.addnl_notif_data = JSON.stringify(addnl_data);
            
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/otp/process",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.M_loading = false;
    			if(response.data.resp_code == "0000") {
    				if(response.data.txn_type == 'G'){
    					$("#M_errorBox").html(get_formatted_data("please enter the otp sent to the registered mobile number",MESSAGE,'',SUCCESS)).removeClass("hidden");
						$scope.first_req = false;
    				}else if (response.data.txn_type == 'R'){
    					$("#M_errorBox").html(get_formatted_data("SMS resent to the registered mobile number",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				}else if (response.data.txn_type == 'V'){
						//TODO 
						
    				}
    			}else if(response.data.resp_code == "1405"){
    				$("#M_errorBox").html(get_formatted_data("Invalid OTP. Please enter the right OTP",MESSAGE,'',FAILURE)).removeClass("hidden");	
    			}else if(response.data.resp_code == "1411"){
					$("#M_errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
				}else{
    				$("#M_errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				if (response.data.txn_type != 'V'){
						 $scope.resendBlocked = false;
					 }
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
		$scope.process_reversal = function() {
			console.log("DEBUG"+JSON.stringify($scope.cancel));
			if(isEmpty($scope.reversal_obj.revd_req_amt) || $scope.reversal_obj.revd_req_amt==0){
				$("#M_errorBox").html(get_formatted_data("Please enter a valid amount to be reversed",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;	
			}else if($scope.reversal_obj.revd_req_amt>$scope.reversal_obj.pend_amt_fr_rev){
				$("#M_errorBox").html(get_formatted_data("Amount to be reversed is greater than amount available for reversal",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;	
			}
			if(isEmpty($scope.reversal_obj.otp)){
				$("#M_errorBox").html(get_formatted_data("Please enter the OTP sent on farmer mobile number",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;		
			}
			if(isEmpty($scope.reversal_obj.rev_msg)){
				$("#M_errorBox").html(get_formatted_data("Please enter a reason for refund",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;		
			}
			if(RegExValidation($scope.reversal_obj.rev_msg,'[^A-z0-9 \.\(\)]')){
				$("#M_errorBox").html(get_formatted_data("Invalid reason for refund",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;
			}
			$("#M_errorBox").html("");
            var req_data 			 = [];
			req_data[0]     	     = Object.create(null);
			req_data[0].payment_reference= $scope.reversal_obj.payment_reference;
			req_data[0].invoice_amt  = $scope.reversal_obj.invoice_amt;
			req_data[0].rev_amt		 = $scope.reversal_obj.revd_req_amt;
			req_data[0].remarks      = $scope.reversal_obj.rev_msg;
            var revData  			 = Object.create(null);
			revData.payeeList	     = req_data;
			revData.payee_dtls_reqd  = 'N';
			revData.address_type     = "W";
			revData.address			 = $scope.reversal_obj.customer_id_for;
			
			revData.auth_type_1      = "O";
			revData.auth_detail_1	 = $scope.reversal_obj.otp;
			revData.auth_type_2_req  = "SUBSOTP";
			revData.req_instn_id     = "BAGRI";
			
            console.log(JSON.stringify($scope.revData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
			$scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/merchant/reverse/payments",
                data: JSON.stringify(revData),
                dataType: 'json'
            }).then(function mySucces(response) {
				$scope.M_loading = false;
                if (response.data.respCode == "0000") {
                    console.log(JSON.stringify($scope.c_data));
                    var x = response.data.successArr[0];
					if(x[2]=="Reversal Successful"){
						$("#M_errorBox").html(get_formatted_data("Reversal Requested", MESSAGE, '', SUCCESS)).removeClass("hidden");
						$scope.requested = true;
					}else{
						$("#M_errorBox").html(get_formatted_data(x[2], MESSAGE, '', FAILURE)).removeClass("hidden");
					}
                } else {
	    	        $("#M_errorBox").html(get_formatted_data(response.data.respMsg, MESSAGE, '', FAILURE)).removeClass("hidden");
                }
            }, function myError(response) {
                $scope.M_loading = false;
                $("#M_errorBox").html(get_formatted_data("Something went wrong...!", '', FAILURE)).removeClass("hidden");
                //console.log(JSON.stringify(response));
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
				$scope.date_range = (start.format('YYYY-MM-DD')) + ' to ' + (end.format('YYYY-MM-DD'));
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

	  
}]);
