//create_merch removal side effects handling
/*angular.module('theme.demos.create_merch', [])
.controller('createMerchController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
    if($rootScope.onboard_context != "edit_old") {
			$rootScope.onboard_context = "create_merch";
		}
	};
	document.location.replace("#/onboarding");
}]);*/

angular.module('theme.demos.in_progress', [])
.controller('inProgressController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
	};
	$rootScope.charges_for_merchant = "";
	$scope.loadAllFormIds = function(){
		var authData = Object.create(null);
		authData.type  = "load_all";
		authData.formStatus = "N";
		//authData.form_type = "REGULAR";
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
						$scope.merchant_form_ids.push({form_type:(obj.form_type=='REGULAR'?"Merchant":"Charges"),created_for_name: obj.created_for_name, created_for: obj.created_for,form_id : obj.form_id,last_edited_at : obj.last_edited_at, status: (obj.verified_flag == "N"?"Partially Saved" : "Saved"), type: obj.action});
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

	$scope.fetchFormId = function(merch_id) {
		var authData = Object.create(null);
		authData.merchantId = merch_id;
		var arr=window.location.pathname.split('/');
		var path='/'+arr[1];
		$http({
			method : "POST",
			url : path +"/fetch/form_id",
			data : JSON.stringify(authData),
			dataType: 'json'
		}).then(function mySucces(response) {
		console.log(JSON.stringify(response.data));
			if(response.data.form_id == null || response.data.form_id == "") {
				$scope.setupChargesWrapper(response.data.merchantId);
			} else {
				$scope.openChargesForEdit(response.data.form_id);
			}
		}, function myError(response) {

		});
	};

	$scope.openChargesForEdit = function(form_id) {
		$rootScope.form_id_to_load = form_id;
		$rootScope.onboard_context = "in_progress";
		document.location.replace("#/charges?hist=in_progress");
	};

	$scope.openChargesForEditUpdate = function(form_id) {
		$rootScope.form_id_to_load = form_id;
		$rootScope.onboard_context = "in_progress_update";
		document.location.replace("#/charges?hist=in_progress");
	};

	$scope.loadAllFormIds();

	$scope.setupChargesWrapper = function(created_for){
		$rootScope.charges_for_merchant = created_for;
		$scope.navigateToCharges();
	};

	$scope.navigateToCharges = function(){
		$('#setupCharges').modal("hide");
		$timeout(function(){
			//create_merch_c removal side effects handling
            //document.location.replace("#/create_merch_c");
            document.location.replace("#/charges?hist=in_progress");
		}, 200);
	};
	$scope.openFormForEditMerchant= function(form_id) {
		$rootScope.form_id_to_load = form_id;
		$rootScope.onboard_context = "in_progress";
		document.location.replace("#/onboarding?hist=in_progress");
	};
	$scope.openFormForEditCharges = function(form_id) {
		$rootScope.form_id_to_load = form_id;
		$rootScope.onboard_context = "in_progress";
		document.location.replace("#/charges?hist=in_progress");
	};
}]);

angular.module('theme.demos.verify', [])
.controller('verifyController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){

	};
	$rootScope.charges_for_merchant = "";
	$scope.loadAllFormIds = function(){
		var authData = Object.create(null);
		authData.type  = "load_all";
		authData.formStatus = "S";
		authData.form_type = "REGULAR";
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
						$scope.merchant_form_ids.push({verified_flag:(obj.verified_flag == "N"?"Partially Saved" : "Saved"),action:obj.action,form_type:(obj.form_type=='REGULAR'?"Merchant":"Charges"),created_for_name: obj.created_for_name, created_for: obj.created_for,form_id : obj.form_id,last_edited_at : obj.last_edited_at,user_id: obj.user_id, type: obj.action});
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
		document.location.replace("#/onboarding?hist=verify");
	};
	$scope.openMerchantFormForCreation = function(form_id) {
	 $rootScope.onboard_context = "MerchantCreate";
	 $rootScope.form_id_to_load = form_id;
	 document.location.replace("#/onboarding?hist=verify");
 };
	$scope.openChargesFormForEdit = function(form_id) {
		$rootScope.onboard_context = "verify";
		$rootScope.form_id_to_load = form_id;
		document.location.replace("#/charges?hist=verify");
	};
	$scope.jsonArrayToString = function(str) {
			var jobj = JSON.parse(str);
			var output = "";
			for(var i=0; i<jobj.length; i++) {
					output += String.fromCharCode(jobj[i]);
			}
			return output;
	};
$scope.convertCharges= function(form_id){
console.log("form id is "+form_id);
var authData = Object.create(null);
authData.form_id  = form_id;
authData.type  = "load_one";
var arr=window.location.pathname.split('/');
var path='/'+arr[1];
//$scope.hideLoaderInfo = false;
//$scope.loader_info = "Fetching Form Data";
$http({
		method : "POST",
		url : path +"/load/form_ids",
		data : JSON.stringify(authData),
		dataType: 'json'
}).then(function mySucces(response) {
	console.log("json response::"+JSON.stringify(response.data));
$scope.mainObject = JSON.parse($scope.jsonArrayToString(response.data.main_object));
    console.log("main object ::\n"+JSON.stringify($scope.mainObject));
		  $scope.copyOfFormData=$scope.mainObject;
			$scope.copyOfFormId=form_id;
			$scope.merch_id=response.data.ids[0].created_for;
			$scope.errorMsg = "swapping charges from\n "+$scope.mainObject.fromChargeType+" to "+$scope.mainObject.toChargeType+" \nfor merchant "+$scope.merch_id+"\n. Are you sure about it?";
  $("#alertBox").modal("show");
}, function myError(response) {
		$timeout(function(){
				$scope.hideLoaderInfo = true;
		}, 1000);
});
};
$scope.refreshPage=function(){
	$timeout(function(){
		document.location.replace("#/onboarding_dash");
	}, 1000);
};
$scope.finallySwapCharges= function(){
	var authData = Object.create(null);
	authData.fromTypeCharge=$scope.copyOfFormData.fromChargeType;
	authData.toTypeCharge =$scope.copyOfFormData.toChargeType;
	authData.form_id=$scope.copyOfFormId;
	authData.merch_id=$scope.merch_id;
	if($scope.copyOfFormData.fromChargeType == 'TDR' &&  $scope.copyOfFormData.toChargeType == 'CONVFEE')
	authData.convRatioIndicator='C';
	else if($scope.copyOfFormData.fromChargeType == 'CONVFEE' &&  $scope.copyOfFormData.toChargeType == 'TDR')
	authData.convRatioIndicator='R';
	console.log("data before calling final swap"+JSON.stringify(authData));
   var arr=window.location.pathname.split('/');
	var path='/'+arr[1];
	$http({
		method : "POST",
		url : path +"/swap/charges",
		data : JSON.stringify(authData),
		dataType: 'json'
		}).then(function mySucces(response) {
		console.log("json response::"+JSON.stringify(response.data));
		if(response.data.respCode == "0000"){
			$scope.alertBoxError = "swapping charges from\n "+$scope.mainObject.fromChargeType+" to "+$scope.mainObject.toChargeType+" for merchant "+$scope.merch_id+" is done successfully";
			$("#alertBox1").modal("show");
		}else {
			$scope.alertBoxError = "Something went wrong.We are working hard to fix it.";
			$("#alertBox1").modal("show");
		}
	}, function myError(response) {
			$timeout(function(){
			$scope.hideLoaderInfo = true;
	}, 1000);
});
};
}]);
