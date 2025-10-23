
angular.module('theme.demos.change_pwd', [])
.controller('ChangePwdController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.loading = false;
	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	$scope.clear = function(name) {
		$('input[name='+name+"]").val('');
	};
	
	     /*var idleInterval = setInterval(function() {
            if ($rootScope.p_instnClass == null || $rootScope.p_instnClass == undefined) {
                console.log(" instn class not fetched yet " + $rootScope.p_instnClass);
            } else {
                console.log(" instn class fetched " + $rootScope.p_instnClass);
                clearInterval(idleInterval);
                $scope.regexStr = "^";
                if($rootScope.p_instnClass == "12"){
                	$.getJSON("assets/json/new_password_policy.json",function(data){
						console.log(JSON.stringify(data));
						for (var i=0; i<data.length;i++) {
							if(data[i].required == "Y") {
								$scope.regexStr = $scope.regexStr + data[i].value;
							}
						}
						$scope.password_msg = "New password should be alphanumeric with a minimum 6 characters.";
						$scope.regexStr = $scope.regexStr + "$";
						console.log($scope.regexStr);
						$scope.regex = new RegExp($scope.regexStr);
					});
                }else{
					$.getJSON("assets/json/password_policy.json",function(data){
						console.log(JSON.stringify(data));
						for (var i=0; i<data.length;i++) {
							if(data[i].required == "Y") {
								$scope.regexStr = $scope.regexStr + data[i].value;
							}
						}
						$scope.regexStr = $scope.regexStr + "$";
						console.log($scope.regexStr);
						$scope.regex = new RegExp($scope.regexStr);
					});
				}
            }
        }, 800);
	
	$timeout(function(){
	});*/
	
	$scope.reloadCtrlr = function(){
		$route.reload();
	};
	$scope.merchId = '';
	$scope.init = function(){
		
		//idleInterval();
		$scope.fetchPasswordPolicy();
	};
	
	$scope.fetchPasswordPolicy = function(isValid){
		var authData		 = new Object();
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/password/policy/fetch",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	    	console.log(JSON.stringify(response));
			if(response.data.resp_code == "7000"){
				$scope.regex 			= new RegExp(response.data.regex);
				$scope.password_msg  	= response.data.err_msg;
			}else{
				$.getJSON("assets/json/password_policy.json",function(data){
						console.log(JSON.stringify(data));
						$scope.regexStr = "^";
						for (var i=0; i<data.length;i++) {
							if(data[i].required == "Y") {
								$scope.regexStr = $scope.regexStr + data[i].value;
							}
						}
						$scope.regexStr = $scope.regexStr + "$";
						console.log($scope.regexStr);
						$scope.regex = new RegExp($scope.regexStr);
					});
					$scope.password_msg = "New password should contain uppercase, lowercase, number, special character except &#40;&#34;&#44;&#39;&#41; with a minimum length 7.";
			}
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
	$scope.submit = function(isValid){
		if($scope.newPasswd!=$scope.cnfPasswd){
			return;
		}
		var authData = new Object();
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.userId                      = $cookies['xuser_id'];
		authData.deviceType                  = "7";
		authData.currPassword                = $scope.currPasswd;
		authData.newPassword                 = $scope.newPasswd;
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/change/password",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	    	console.log(JSON.stringify(response));
			if(response.data.responseCode == "0000"){
				$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.responseMessage).removeClass("error-found  hidden").addClass("success-found");
				$("#GOLOGIN_HEAD").html("Success Message");
				$("#GOLOGIN_BODY").html('<p>Your password has been changed successfully<br><a href="login.html">click here to login</a></p>');
				$("#GOLOGIN").click();
				$timeout(function(){
					document.location.replace("login.html");
				},5000);
			}
			else
				$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.responseMessage).removeClass("success-found hidden").addClass("error-found ");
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