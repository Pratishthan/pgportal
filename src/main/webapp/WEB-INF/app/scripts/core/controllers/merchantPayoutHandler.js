angular.module('theme.demos.merch_payout', ['ui.bootstrap'])
.controller('MerchantPayoutHandler', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	var authData = new Object();
	$scope.loading = false;
	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	$scope.clear = function(name) {
		//$('input').val('');
	};
	$scope.reloadCtrlr = function(){
		$route.reload();
	};
	$scope.merchId = '';
	$scope.init = function(){
		 	var url = window.location.href;
            $scope.ext_opr = getParameterByName("ext", url);
			if( $scope.ext_opr == undefined || $scope.ext_opr == null || $scope.ext_opr == ""){
				$scope.ext_merch	 = false;
			}else if( $scope.ext_opr == 'Y'){
				$scope.ext_merch	 = true;
			}
     
	};
	$scope.submit = function(isValid){
		$("#errorBox").html(" ");
		authData.fmt_user_id                  = $cookies['xfmt_user_id'];
		authData.instn_id                     = $cookies['xinstn_id'];
		authData.token                        = $cookies['xtoken'];
		authData.user_id                      = $cookies['xuser_id'];
		authData.incl_merchant_list           = $scope.merchInclusion;
		authData.excl_merchant_list           = $scope.merchExclusion;
		var dates                             = $scope.date_range.replace(" to ",",").split(",");
	   	authData.from_date                    = dates[0] + " 00:00:00";
	   	authData.to_date                      = dates[1] + " 23:59:59";
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/merchant/payout",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	    	console.log(JSON.stringify(response));
   	    	if(response.data.response_code == "0000") {
   	    		$("#errorBox").html("<i class='fa fa-check'></i>"+" Payouts done.").removeClass("error-found hidden").addClass("success-found");
   	    	} else {
   	    		$("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.response_display_message).removeClass("success-found hidden").addClass("error-found");
   	    	}
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error :(").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
	};
	$scope.sendMerchantPayoutNotif = function(){
		$("#errorBox").html(" ");
		authData.fmt_user_id                  = $cookies['xfmt_user_id'];
		authData.instn_id                     = $cookies['xinstn_id'];
		authData.token                        = $cookies['xtoken'];
		authData.user_id                      = $cookies['xuser_id'];
		authData.merchant_id                  = $cookies['xinstn_id'];
		authData.device_type                  = "7";
		var dates                             = $scope.date_range.replace(" to ",",").split(",");
	   	authData.from_date                    = dates[0] + " 00:00:00";
	   	authData.to_date                      = dates[1] + " 23:59:59";
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/merchant/sendPayoutNotification",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	    	console.log(JSON.stringify(response));
   	    	if(response.data.response_code == "0000") {
   	    		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Notification Emails will be sent.").removeClass("error-found hidden").addClass("success-found");
   	    	} else {
   	    		$("#errorBox").html("<i class='fa fa-warning'></i>"+ response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
   	    	}
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error :(").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
	};
	 $(function() {

		 	function cb(start, end) {
				$scope.date_range = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');
				$('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));	
		    }
		    console.log($scope.ext_merch);
		    cb(moment().subtract(0, 'days'), moment());
            $timeout(function(){
	            if($scope.ext_merch){
	            	cb(moment(new Date("01/01/2018")), moment());
	            	$('#reportrange').daterangepicker({
	                	maxDate :new Date(),
				        ranges: {
				           'Today': [moment(), moment()],
				           'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
				           'Last 7 Days': [moment().subtract(6, 'days'), moment()],
	                       'Last 30 Days': [moment().subtract(29, 'days'), moment()],
	                       'This Month': [moment().startOf('month'), moment()],
	                       'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
				        }
				    }, cb);
	            }else{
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
	            }

	        },50);
                
		});
}]);