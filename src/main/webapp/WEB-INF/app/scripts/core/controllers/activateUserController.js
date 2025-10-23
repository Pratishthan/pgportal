
angular.module('theme.demos.unlock_user', [])
.controller('ActivateUserController', ['$scope', '$theme', '$http', '$cookies', '$rootScope','$route','$timeout', function($scope, $theme, $http, $cookies, $rootScope, $route,$timeout) {
	var authData = new Object();
	var date = new Date();
	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	$scope.activated = false;
	$scope.mobiles = [{num:""}];
	$scope.addMobile = function() {
		$scope.mobiles.push({num:""});
	};
	$scope.init = function(){
	};
	$scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($('#auto').val());
	   };
	   $('#auto').autocomplete({'source':
		$rootScope.dataX
		});
	$scope.reloadCtrlr = function(){
		$route.reload();
	};
	$scope.submit = function(isValid){
		$("#errorBox").html("").removeClass("fa-check");	
		authData.deviceType                  = "7";
		authData.messageOrig                 = "W";
		authData.date                        = $rootScope.formatDate(date,"MMdd");
		authData.time                        = $rootScope.formatDate(date,"HHmmss"); 
		authData.stan                        = ""+(Math.floor(Math.random() * 900000) + 100000);
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		authData.actInstnId  		     = $scope.instn_id.includes(' ') ? $scope.instn_id.split(" ")[0] : $scope.instn_id;
		authData.token                       = $cookies['xtoken'];
		authData.deviceId                    = $cookies['xdevice_id'];
		authData.userId                      = $cookies['xuser_id'];
		var str = "";
		for(var i=0 ; i<$scope.mobiles.length ;i++) {
			str += $scope.mobiles[i].num + ",";
		}
		authData.actFmtUserIds               = str;
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$http({
   	        method : "POST",
   	        url : path +"/activate/user",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	        console.log(JSON.stringify(response));
   	        if(response.data.responseCode == '0000') {
				$("#errorBox").html(" Successfully Requested").removeClass("error-found fa-warning hidden").addClass("success-found fa-check");
			}else {
				$("#errorBox").html(" " + response.data.responseMsg).removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
			}
   	    }, function myError(response) {
   	    	$("#errorBox").html(" Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
   	    	console.log(JSON.stringify(response));
   	    });
	};
}]);