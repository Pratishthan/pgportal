
angular.module('theme.demos.activate_wallet', ['ui.bootstrap'])
.controller('ActivateWalletController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	var authData = new Object();
	$scope.loading = false;
	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	$scope.clear = function(name) {
		$('input').val('');
	};
	$scope.reloadCtrlr = function(){
		$route.reload();
	};
	$scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($('#auto').val());
	   };
	   $('#auto').autocomplete({'source':
		$rootScope.dataX
		});
	$scope.merchId = '';
    $scope.setPcode = function(site) {
  		$scope.selPcode = site.postcode;
  	};
	$scope.init = function(){
	  $scope.merchant_name = "";
      $scope.states = [{address:''},{address:''}];
	  $scope.merchants = $rootScope.merchants ;
	};
	$scope.submit = function(isValid){
		$("#errorBox").html("");
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		//authData.token                       = $cookies['token'];
		authData.userId                      = $cookies['xuser_id'];
		authData.deviceType                  = "7";
		var merch_id = $('#auto').val();
		$scope.autoComplete = merch_id.includes(' ') ? false:true;
	   	authData.merchId  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
        if(authData.merchId == undefined|| authData.merchId == null || authData.merchId == ""){
			 $("#errorBox").html(" <i class='fa fa-warning'></i><span style='font-weight:500;font-size:1.4em'>Please Enter Valid Merchant ID</span>").removeClass("success-found hidden").addClass("error-found");
			 return;
        }
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/wallet/activate",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	    	console.log(JSON.stringify(response));
   	        $("#errorBox").html(" <i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found hidden").addClass("error-found ");
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error :(").removeClass("success-found hidden").addClass("error-found ");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
	};
}]);
