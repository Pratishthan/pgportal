angular.module('theme.demos.agg_tran_statement', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('AggTranStatement', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv',
                                                                  'print',
                                                      			'excel']).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3)
	];
    $scope.init = function(){
		$scope.tran_list		     =  [];
	};
	
    $scope.getBal = function() {
    	$("#errorBox").html("").addClass("hidden");
        var authData 			= Object.create(null);
        authData.req_instn_id	= "BAGRI";
        authData.account_id		= "";
		authData.wallet_fmt_id	= $scope.farmer_fmt_id;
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
				$scope.walBal = get_formatted_data(response.data.acct_bal,AMOUNT);
			}else{
				$scope.walBal = 0;
			}
        }, function myError(response) {
            $timeout(function() {
            	$scope.loading = false;
            }, 1000);
        });
    };

	  $scope.fetchUsers = function(){
        	$scope.tran_list = [];
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.req_instn_id	= 'BAGRI';
			if($("#farmer_id").val()== 'BAGRI'){
				$scope.farmer_fmt_id = 'BAGRI';
				$scope.fetchRecs(0);
				return;
			}
            /*if($("#farmer_id").val().length !=10 ){ //&& $("#farmer_id").val().length !=12
            	$("#errorBox").html(get_formatted_data("Invalid Farmer Details",MESSAGE,'',FAILURE)).removeClass("hidden");
				return;
            }
            if($("#farmer_id").val().length ==10){
            	authData.mobile_no	= $("#farmer_id").val();
            }else{*/
            	authData.req_fmt_user_id= $("#farmer_id").val();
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
	    			 	$("#errorBox").html(get_formatted_data("No farmers for this id",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }else if(response.data.users.length ==1){
	    			 	$scope.farmer_fmt_id = response.data.users[0].fmt_user_id;
						$scope.fetchRecs(0);
	    			 }else{
	    			 	var user_list = response.data.users;
	    			 	for(var i in user_list){
	    			 		user_list[i].aadhaar_no = get_formatted_data(user_list[i].aadhaar_no);
	    			 		user_list[i].user_first_name = get_formatted_data(user_list[i].user_first_name);
	    			 		user_list[i].email = get_formatted_data(user_list[i].email);
	    			 		user_list[i].mobile_num = get_formatted_data(user_list[i].mobile_num);
	    			 		user_list[i].select 	=  "Select";
	    			 	}
						$scope.tran_list = user_list;  			 
	    			 	$("#userSelListing").click();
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
		$scope.selectUser = function(index){
        	$scope.farmer_fmt_id = $scope.tran_list[index].fmt_user_id;
        	$("#user_sel_model_close").click();
			$scope.fetchRecs(0);
        }
	$scope.fetchRecs = function(start_num) {
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
           var authObj		         = Object.create(null);
		   var dates 				 = $("#date_range").html().replace(" to ", ",").split(",");
           authObj.start_date  		 = dates[0];
           authObj.end_date    		 = dates[1];
           if(start_num == 0){
           	 $scope.getBal();
           }
		   console.log($cookies['xmerch_id']+" dmhfsbv "+$cookies['xinstn_id']);
		   authObj.req_instn_id		 = "BAGRI";
		   authObj.account_id  		 = $scope.farmer_fmt_id;
		   if(start_num == 0){
			   $scope.tran_list      = [];
		   }else{
			   authObj.start_list_num	 = start_num;
		   }
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/wallet/inqtran",
	   	        data : JSON.stringify(authObj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.resp_code == "0000") {
		   	        var tran_list = response.data.tran_list;
					for(var i in tran_list){
						if(tran_list[i].dr_cr_ind == "D"){
							tran_list[i].dr_tran_amt_for = get_formatted_data(tran_list[i].tran_amount, AMOUNT, FUNC_GET_AMT);
							tran_list[i].cr_tran_amt_for = " ";
						}else{
							tran_list[i].cr_tran_amt_for = get_formatted_data(tran_list[i].tran_amount, AMOUNT, FUNC_GET_AMT);
							tran_list[i].dr_tran_amt_for = " ";
						}
					}
					if(start_num == 0 ){
						$scope.tran_list = tran_list;
					}else{
						$scope.tran_list = $scope.tran_list.concat(tran_list);
					}
					if(response.data.more_exists == 'Y'){
						$scope.fetchRecs(response.data.end_list_num+1);
					}
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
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
	  
	  $(function() {

          function cb(start, end) {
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
