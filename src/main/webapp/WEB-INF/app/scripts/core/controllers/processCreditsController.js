
angular.module('theme.demos.process_credits', [])
.controller('ProcessCreditsController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	var authData = new Object();
	$scope.loading = false;
	$scope.clear = function(name) {
		$('input[name='+name+']').val('');
	};
	$scope.reloadCtrlr = function(){
		//$("#errorBox").html(" ");
		$route.reload();
	};
	$scope.init = function(){
		$scope.proc_credits = {
				eventKey:"",
				tranDateLL:"",
				tranDateUL:"",
				eventType:"",
				developerId:"",
				userCreditsLL:"0",
				userCreditsUL:"9999999",
				referType:""
		};
	};
	$scope.submit = function(isValid){
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.userId                      = $cookies['xuser_id'];
		authData.deviceType                  = "7";
		authData.developerId                 = $scope.proc_credits.developerId;
		authData.userCreditsLL               = parseFloat($scope.proc_credits.userCreditsLL);
		authData.userCreditsUL               = parseFloat($scope.proc_credits.userCreditsUL);
		var dates                            = $("#date_range").html().replace(" to ",",").split(",");
	   	authData.tranDateLL                  = dates[0] + " 00:00:00";
	   	authData.tranDateUL                  = dates[1] + " 23:59:59";
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/merchant/jobs/bulkPromoIn",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	        $("#errorBox").html("<i class='fa fa-check'></i>"+" Successfully Processed").removeClass("error-found  hidden").addClass("success-found ");
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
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