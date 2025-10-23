
angular.module('theme.demos.key_pair', [])
.controller('GenKeyPairController', ['$scope', '$theme', '$http', '$cookies', '$rootScope','$route', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $route, $timeout) {
	var authData = new Object();
	var date = new Date();
	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	$scope.activated = false;
	$scope.dwn_disable = true;
	$scope.api_generated = false;
	$scope.fp_public_key = "";
	console.log($scope.userId + " , " + $cookies['xuser_id']);
	$scope.init = function(){
		$scope.open_card = false;
		console.log("$scope.userId = " + $scope.userId);
		$scope.userId = $cookies['xuser_id'];
		$scope.instnId = $cookies['xinstn_id'];
		$scope.token = $cookies['xtoken'];
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$scope.projectName = path;
	};
	$scope.download_priv = function( ) {
	var str = $scope.privKeyTxt.split("\n");
	var private_key = "";
	for(var i=0;i<str.length-1;i++){
			var x = str[i];
			x[x.length-1] = '';
			x += '\\'+'n';
			private_key += x ;
	}
	var file = "";
	if($scope.open_card){
		file = new Blob([private_key], {type: 'text/plain'});
	}
	else{
		file = new Blob([$scope.privKeyTxt], {type: 'text/plain'});
	}
		var url = window.URL.createObjectURL(file);
		var a = document.createElement("a");
		document.body.appendChild(a);
		a.href = url;
		a.download = "newfile.pem";
		a.click();
		setTimeout(function() { window.URL.revokeObjectURL(url); console.log("sadfds"); },0);
};
$scope.change_format = function(){
	$scope.download_priv();
}
	$scope.downloadPrivateKey = function(){
		$("#my_iframe").contents("#downloadFile").click();
	};
	$scope.reloadCtrlr = function(){
		$route.reload();
	};
	
	$scope.getAPIKey = function(){
		var obj = Object.create(null);
		obj.instn_id                     = $cookies['xinstn_id'];
		obj.token                       = $cookies['xtoken'];
		obj.user_id                      = $cookies['xuser_id'];
		console.log(JSON.stringify(obj));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$scope.loading1 = true;
		$http({
   	        method : "POST",
   	        url : path +"/get/apikey",
   	        data : JSON.stringify(obj),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			$scope.loading1 = false;
   	        console.log(JSON.stringify(response));
   	        if(response.data.response_code == '0000') {
				$timeout(function(){
					$scope.api_generated = true;
					$scope.generatedAPIKey = response.data.api_key;
				});
   	        }else {
   	        	$timeout(function(){
					$scope.api_generated = true;
					$scope.generatedAPIKey = 'It seems you\'re not allowed to fetch API key!';
				});
			}
   	    }, function myError(response) {
			$scope.loading1 = false;
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    });
	};
	$scope.generateAPIKey = function(){
		var obj = Object.create(null);
		obj.instn_id                     = $cookies['xinstn_id'];
		obj.token                       = $cookies['xtoken'];
		obj.user_id                      = $cookies['xuser_id'];
		console.log(JSON.stringify(obj));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$scope.loading1 = true;
		$http({
   	        method : "POST",
   	        url : path +"/generate/apikey",
   	        data : JSON.stringify(obj),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			$scope.loading1 = false;
   	        console.log(JSON.stringify(response));
   	        if(response.data.response_code == '0000') {
				$timeout(function(){
					$scope.api_generated = true;
					$scope.generatedAPIKey = response.data.api_key;
				});
   	        }else {
   	        	$timeout(function(){
					$scope.api_generated = true;
					$scope.generatedAPIKey = 'It seems you\'re not allowed to generate API key!';
				});
			}
   	    }, function myError(response) {
			$scope.loading1 = false;
			$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    });
	};
	$scope.submit = function(isValid){
		authData.fmt_user_id                 = $cookies['xfmt_user_id'];
		authData.instn_id                    = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.device_id                   = $cookies['xdevice_id'];
		authData.user_id                     = $cookies['xuser_id'];
		$scope.loading1 = true;
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$http({
   	        method : "POST",
   	        url : path +"/merchant/rsa/keypair",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			$scope.loading1 = false;
   	        console.log(JSON.stringify(response));
   	        if(response.data.resp_code == '0000') {
				$("#errorBox").html("<i class='fa fa-check'></i>"+" Key-Pair Generated Successfully<br><br>").removeClass("error-found hidden").addClass("success-found");
				$timeout(function(){
					$scope.dwn_disable = false;
					$scope.privKeyTxt = response.data.private_key;
					//$scope.download_priv();
				});
   	        }else {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" " + response.data.resp_msg).removeClass("success-found hidden").addClass("error-found ");
			}
   	    }, function myError(response) {
			$scope.loading1 = false;
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    });
	};
	$scope.download_public = function( ) {
	var str = $scope.fp_public_key.split("\n");
	var public_key = "";
	for(var i=0;i<=str.length-1;i++){
			var x = str[i];
			x[x.length-1] 	 = 	'';
			x 				+=	'\\'+'n';
			public_key 		+= 	x ;
	}
	var file = "";
	console.log(public_key);
	console.log(public_key);
	if($scope.open_card){
		file = new Blob([public_key], {type: 'text/plain'});
	}
	else{
		file = new Blob([$scope.fp_public_key], {type: 'text/plain'});
	}
	console.log(file);
		var url = window.URL.createObjectURL(file);
		var a = document.createElement("a");
		document.body.appendChild(a);
		a.href = url;
		a.download = "fonepaisa_public_key.pub";
		a.click();
		setTimeout(function() { window.URL.revokeObjectURL(url); },0);
};
	$scope.download_fp_pub_key = function(){
		authData.fmt_user_id                 = $cookies['xfmt_user_id'];
		authData.instn_id                    = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.device_id                   = $cookies['xdevice_id'];
		authData.user_id                     = $cookies['xuser_id'];
		$scope.loading1 = true;
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$http({
   	        method : "POST",
   	        url : path +"/download/decrkey",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			$scope.loading1 = false;
			console.log(response);
			$scope.fp_public_key = response.data; 
			console.log($scope.fp_public_key);
			$scope.download_public();
		}, function myError(response) {
			console.log(response);
			$scope.loading1 = false;
		});

	}
}]);
