
angular.module('theme.demos.farmer_act_or_deact', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('farmerActOrDeactController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.init = function(){
		$scope.tran_list		     =  [];
	};
	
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
	
	  $scope.fetchUsers = function(){
        	$scope.tran_list = [];
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.req_instn_id	= 'BAGRI';
            if(isEmpty($("#farmer_id").val())){
        		$("#errorBox").html(get_formatted_data("Farmer Reg. No. is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($("#farmer_id").val(),'[^A-z0-9]')){
        		$("#errorBox").html(get_formatted_data("Farmer  Reg. No. is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
            /*if($("#farmer_id").val().length !=10){ //&& $("#farmer_id").val().length !=12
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
            	
    			if(response.data.resp_code == "7000") {
	    			 if(response.data.users.length ==0){
	    			 	$("#errorBox").html(get_formatted_data("No farmers for this Reg. No.",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }else {
	    			 	var user_list = response.data.users;
	    			 	for(var i in user_list){
	    			 		user_list[i].aadhaar_no = get_formatted_data(user_list[i].aadhaar_no);
	    			 		user_list[i].user_first_name = get_formatted_data(user_list[i].user_first_name);
	    			 		user_list[i].email_id = get_formatted_data(user_list[i].email_id);
	    			 		user_list[i].mobile_num = get_formatted_data(user_list[i].mobile_num);
	    			 		user_list[i].block_name = get_formatted_data(user_list[i].block_name);
	    			 		user_list[i].user_district = get_formatted_data(user_list[i].user_district);
	    			 		user_list[i].status 	= get_formatted_data(user_list[i].status);
	    			 		user_list[i].activate   = false;
	    			 		user_list[i].deactivate = false;
	    			 		if(user_list[i].status == "Active" || user_list[i].status == "Inactive"){
	    			 			user_list[i].deactivate   = true;
	    			 		}else if(user_list[i].status == "Deactivated"){
	    			 			user_list[i].activate   = true;
	    			 		}
	    			 		$scope.getBal(user_list[i].fmt_user_id);
	    			 	}
						$scope.tran_list = user_list;  			 
	    			 }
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
        
        $scope.switchStatus = function(index, status) {
            console.log(index);
            console.log("2 " + $scope.tran_list[index].verify_flg);
           
			var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            if (status == 'A') {
            	if(!$scope.tran_list[index].activate){
            		return;
            	}
				$scope.activate = true;
                path += "/user/activate";
	    		if (confirm("Please Confirm to Activate?")) {
					console.log("approved");
				} else {
					console.log("rejected");
					return;
				}  
            } else if (status == 'D') {
            	if(!$scope.tran_list[index].deactivate){
            		return;
            	}
                path += "/user/deactivate";
				$scope.deactivate = true;
               	if (confirm("Please Confirm to Deactivate?")) {
					console.log("approved");
				} else {
					console.log("rejected");
					return;
				}  
            }else{
            	return;
            }
            
			$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            var authData = Object.create(null);
            authData.req_user_id 			   = $scope.tran_list[index].fmt_user_id;
            authData.merchant_id			   = $scope.tran_list[index].user_instn_Id;
            $scope.tran_list[index].activate   = false;//"";
            $scope.tran_list[index].deactivate = false;//"";
            console.log("upsert form input data" + JSON.stringify(authData));
            $scope.loading = true;
            $http({
                method: "POST",
                url: path,
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                $scope.loading = false;
                if (response.data.resp_code == "0000" || response.data.resp_code == "7000") {
                    console.log("success");
					 //if (response.data.req_user_id == $scope.tran_list[index].fmt_user_id) {
                        $scope.tran_list[index].status = "Sent for approval";
                    /*} else {
                        for (i in $scope.tran_list) {
                            if (response.data.req_user_id == $scope.tran_list[i].fmt_user_id) {
                                $scope.tran_list[i].status = "Sent for approval";
                            }
                        }
                    }*/
                    //$("#errorBox").html("<i class='fa fa-warning'></i> Sent for approval ").removeClass("success-found  hidden").addClass("error-found ");
                } else {
					if($scope.deactivate){
						$scope.tran_list[index].activate = true;
					}else{
						$scope.tran_list[index].deactivate = true;
					}
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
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
}]);
