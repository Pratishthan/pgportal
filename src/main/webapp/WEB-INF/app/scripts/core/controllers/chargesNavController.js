//create_merch_c removal side effects handling
/*angular.module('theme.demos.create_merch_c', [])
.controller('createChargeController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
		if($rootScope.onboard_context != "edit_old") {
			$rootScope.onboard_context = "create_merch";
		}
	};
	document.location.replace("#/charges");
}]);*/

angular.module('theme.demos.in_progress_c', [])
.controller('inProgressControllerC', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
	};
	$scope.loadAllFormIds = function(){
		var authData = Object.create(null);
		authData.type  = "load_all";
		authData.formStatus = "N";
		authData.form_type = "CHARGES";
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
		var path='/'+arr[1];
		$http({
			method : "POST",
			url : path +"/load/form_ids",
			data : JSON.stringify(authData),
			dataType: 'json'
		}).then(function mySucces(response) {
			console.log(JSON.stringify(response.data));
			$timeout(function(){
				$scope.merchant_form_ids = [];
				if(response.data.ids != null) {
					response.data.ids.forEach(function(obj){
						$scope.merchant_form_ids.push({created_for_name: obj.created_for_name, created_for: obj.created_for,form_id : obj.form_id,last_edited_at : obj.last_edited_at, status: (obj.verified_flag == "N"?"Partially Saved" : "Saved"), type: obj.action});
					});
				}
				if($scope.merchant_form_ids.length == 0) {
					if($scope.formStatus == "S") {
						alert("No record found.");
					} else if($scope.formStatus == "N") {
						alert("No record found.");
					}
				}
			});
		}, function myError(response) {
			
		});
	};
	
	
	$scope.loadAllFormIds();
	$scope.openFormForEdit = function(form_id) {
		$rootScope.form_id_to_load = form_id;
		$rootScope.onboard_context = "in_progress";
		document.location.replace("#/charges?hist=in_progress_c");
	};
}]);

angular.module('theme.demos.verify_c', [])
.controller('verifyControllerC', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
		
	};
	$scope.loadAllFormIds = function(){
		var authData = Object.create(null);
		authData.type  = "load_all";
		authData.formStatus = "S";
		authData.form_type = "CHARGES";
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
		var path='/'+arr[1];
		$http({
			method : "POST",
			url : path +"/load/form_ids",
			data : JSON.stringify(authData),
			dataType: 'json'
		}).then(function mySucces(response) {
			console.log(JSON.stringify(response.data));
			$timeout(function(){
				$scope.merchant_form_ids = [];
				if(response.data.ids != null) {
					response.data.ids.forEach(function(obj){
						$scope.merchant_form_ids.push({created_for_name: obj.created_for_name, created_for: obj.created_for,form_id : obj.form_id,last_edited_at : obj.last_edited_at,user_id: obj.user_id, type: obj.action});
					});
				}
				if($scope.merchant_form_ids.length == 0) {
					if($scope.formStatus == "S") {
						alert("No record found.");
					} else if($scope.formStatus == "N") {
						alert("No record found.");
					}
				}
			});
		}, function myError(response) {
			
		});
	};
	$scope.loadAllFormIds();
	$scope.openFormForEdit = function(form_id) {
		$rootScope.onboard_context = "verify";
		$rootScope.form_id_to_load = form_id;
		document.location.replace("#/charges?hist=verify_c");
	};
}]);