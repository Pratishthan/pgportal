
angular.module('theme.demos.CalcTdrHandler', [])
.controller('CalcTdrHandler', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.init = function(){
		$scope.loading = false;
		$( "#errorBox1").html("").addClass("hidden");
		$( "#datepicker" ).datepicker({dateFormat:'dd/mm/yy'}).datepicker("setDate", new Date());
	};
  $scope.process_calc_src = function(){
	  console.log("HELLO");
	  $( "#errorBox1").html("").addClass("hidden");
	  $scope.obj_to_send = Object.create(null);
	  $scope.obj_to_send.token 				= $cookies['token'];
	  $scope.obj_to_send.user_id 			= $cookies['xuser_id'];
	  $scope.obj_to_send.instn_id 			= $cookies['xinstn_id'];
	  $scope.obj_to_send.fmt_user_id		= $cookies['xfmt_user_id'];
	  $scope.obj_to_send.payout_date		= moment($( "#datepicker" ).datepicker("getDate")).format("YYYY-MM-DD");
	  $scope.obj_to_send.incl_already_calc 	= document.getElementsByName("tdr_calculated")[0].checked == true ? "Y":"N";
	  $scope.obj_to_send.merchant_list = $scope.merchInclusion;
	  console.log(JSON.stringify($scope.obj_to_send));
	   var arr = window.location.pathname.split('/');
	   var path='/'+arr[1];
	   $scope.loading = true;
	   $http({
			method : "POST",
			url : path+"/tdr/calc",
			data : JSON.stringify($scope.obj_to_send),
			dataType: 'json'
		}).then(function mySucces(response) {
			$scope.loading = false;
			console.log(JSON.stringify(response));
			if(response.data.response_code == "0000"){
					$( "#errorBox1").html("<i class='fa fa-check'></i>"+" Request successful").removeClass("hidden error-found").addClass("success-found");
			}
			else{
				$( "#errorBox1").html("<i class='fa fa-exclamation-circle'></i>"+ " "+response.data.response_message).removeClass("hidden success-found").addClass("error-found");
			}
		},function mySucces(response) {
			$scope.loading = false;
			console.log(JSON.stringify(response));
			$( "#errorBox1").html("<span><i class='fa fa-exclamation-circle'></i>Internal Server Error !!!</span>").removeClass("hidden success-found").addClass("error-found");
		});		
  };
}]);