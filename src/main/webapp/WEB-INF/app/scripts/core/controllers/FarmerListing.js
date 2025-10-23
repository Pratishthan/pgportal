
angular.module('theme.demos.farmer_listing', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('farmerListingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.init = function(){
		$scope.tran_list		     =  [];
		$scope.v_d_rd				 = "view";
		var arr = window.location.pathname.split('/');
        $scope.projectName = '/' + arr[1];
		 
		/*$scope.view					 = true;
		$scope.download				 = false;*/
	};
	 $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv',
            'print',
			'excel']).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3)
	];
	
	
	   $scope.getBal = function(fmt_user_id) {
    	$("#errorBox").html("").addClass("hidden");
        var authData 			= Object.create(null);
        authData.req_instn_id	= "BAGRI";
        authData.account_id		= "";
		authData.wallet_fmt_id	= fmt_user_id;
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
        	$scope.loading = false;
			if(response.data.resp_code == "0000") {
				for(i=0;i<$scope.tran_list.length;i++){
					if($scope.tran_list[i].fmt_user_id == response.data.wallet_fmt_id){
						$scope.tran_list[i].balance = response.data.acct_bal;
						break;
					}
				}
				
			}else{
				$scope.walBal = 0;
			}
        }, function myError(response) {
            $timeout(function() {
            	$scope.loading = false;
            }, 1000);
        });
    };
	
	  $scope.fetchUsers = function(action){
	  
        	$scope.tran_list = [];
        	$("#errorBox").html("").addClass("hidden");
        	
            
            /*if($("#farmer_id").val().length !=10){ //&& $("#farmer_id").val().length !=12
            	$("#errorBox").html(get_formatted_data("Invalid Farmer Details",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;
            }
            if($("#farmer_id").val().length ==10){
            	authData.mobile_no	= $("#farmer_id").val();
            }else{
            	authData.req_fmt_user_id= $("#farmer_id").val();
            //}*/
            var authData 			= Object.create(null);
            authData.req_instn_id	= 'BAGRI';
            if(action=='S'){ 
	            if(isEmpty($("#farmer_id").val())){
	        		$("#errorBox").html(get_formatted_data("Farmer Reg. No. is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
	        		return;
	        	}else if(RegExCompare($("#farmer_id").val(),'[^A-z0-9]')){
	        		$("#errorBox").html(get_formatted_data("Farmer  Reg. No. is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
	        		return;
	        	}
            	authData.req_fmt_user_id= $("#farmer_id").val();
            }else{
            	var dates = $scope.date_range.replace(" to ", ",").split(",");
                var from_date = dates[0] + " 00:00:00";
                var end_date = dates[1] + " 23:59:59";
            	if($scope.v_d_rd == "download"){
            		$scope.from_date = from_date;
		            $scope.end_date = end_date;
		            $timeout(function() {
		                $("#dataDownload").submit()
		            }, 5);
					return;
					console.log("dow");
            	}else if($scope.v_d_rd == "view"){
            		authData.from_date = from_date;
		            authData.end_date  = end_date;
		            authData.roles     = "014";
		            authData.max_records = 500;
		         }else{
					 return;
				 }
            }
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
            	
    			if(response.data.resp_code == "7000") {
	    			 if(response.data.users.length ==0){
	    			 	$("#errorBox").html(get_formatted_data("No farmers for this criteria",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }else {
	    			 	var user_list = response.data.users;
	    			 	for(var i in user_list){
	    			 		user_list[i].aadhaar_no = get_formatted_data(user_list[i].aadhaar_no);
	    			 		user_list[i].user_first_name = get_formatted_data(user_list[i].user_first_name);
	    			 		user_list[i].email_id = get_formatted_data(user_list[i].email_id);
	    			 		user_list[i].mobile_num = get_formatted_data(user_list[i].mobile_num);
	    			 		user_list[i].block_name = get_formatted_data(user_list[i].block_name);
	    			 		user_list[i].user_district = get_formatted_data(user_list[i].user_district);
	    			 		user_list[i].status = get_formatted_data(user_list[i].status);
	    			 		user_list[i].enroll_date_for = get_formatted_data(user_list[i].enroll_date,DATE);
	    			 		/*$scope.getBal(user_list[i].fmt_user_id);*/
	    			 	}
						$scope.tran_list = user_list;  			 
	    			 }
    			}else if(response.data.resp_code=="7021"){
    				$("#errorBox").html(get_formatted_data("No Farmer for this criteria",MESSAGE,'',FAILURE)).removeClass("hidden");
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    			}
				$scope.loading = false;
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
        function RegExCompare(text,reg) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
        $(function() {

          function cb(start, end) {
			  $scope.date_range = (start.format('YYYY-MM-DD')) + ' to ' + (end.format('YYYY-MM-DD'));
              $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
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
