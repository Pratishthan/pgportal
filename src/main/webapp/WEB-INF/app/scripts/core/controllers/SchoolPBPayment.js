
angular.module('theme.demos.school_PB_pay', [])
.controller('SchoolPBPayment', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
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
				userCreditsLL:"-9999999",
				userCreditsUL:"9999999",
				referType:""
		};
	};
	$scope.raiseReq = function(){
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.user_id                      = $cookies['xuser_id'];
		authData.deviceType                  = "7";
		//authData.developerId                 = $scope.proc_credits.developerId;
		authData.amountLL               = parseFloat($scope.proc_credits.userCreditsLL);
		authData.amountUL               = parseFloat($scope.proc_credits.userCreditsUL);
		 /*var dates                            = $("#date_range").html().replace(" to ",",").split(",");
	  	authData.tranDateLL                  = dates[0] + " 00:00:00";
	   	authData.tranDateUL                  = dates[1] + " 23:59:59";
	   */	authData.addnlInfo                   = JSON.stringify({"store_name":$('#myStore :selected').text(), "store_id":$("#myStore").val()});
		console.log(JSON.stringify(authData));
		if($("#myStore").val() == "default" || $("#myStore").val() == null) {
			$("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select valid store from top-right corner drop-down</span>").removeClass("success-found  hidden").addClass("error-found ");;
			return;
		}
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/school/BulkRaise",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	        if(response.data.responseCode == "0000") {
   	        	/*if(response.data.successRecords > 0 && response.data.invalidInvoice == 0) {
   	        		$("#errorBox").html(" We've successfully processed "+ response.data.successRecords + " payment requests.").removeClass("error-found  hidden").addClass("success-found ");
   	        	}else if(response.data.successRecords > 0 && response.data.invalidInvoice > 0) {
   	        		$("#errorBox").html(" We've successfully processed "+ response.data.successRecords + " payment requests.<br>There are  " +
   	        				response.data.invalidInvoice+ " records failed to process check the failed multiple fee req tab to check the failed requests and the reason for failure  ").removeClass("error-found  hidden").addClass("success-found ");
   	        	}else if(response.data.successRecords == 0 && response.data.invalidInvoice > 0){
   	        		$("#errorBox").html(" None of the invoices could be raised check the failed multiple fee req tab to check the failed requests and the reason for failure").removeClass("success-found  hidden").addClass("error-found ");
   	        	}*/
   	        	if(response.data.totalRecords>0){
   	        		$("#errorBox").html("<i class='fa fa-check'></i>"+"We have started processing "+response.data.totalRecords+" records . Please check transaction reports pending tab for successfully raised requests and Failed multiple fee requests tab for failed requests.").removeClass("error-found  hidden").addClass("success-found ");
   	        	}else {
   	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Sorry we couldn't find any records with fee more than 0 to raise payment request.").removeClass("success-found  hidden").addClass("error-found ");
   	        	}
   	        }else {
   	        	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error.").removeClass("success-found  hidden").addClass("error-found ");
   	        }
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
		        $('#reportrange span').html(start.format('DD-MMM-YYYY') + ' to ' + end.format('DD-MMM-YYYY'));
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