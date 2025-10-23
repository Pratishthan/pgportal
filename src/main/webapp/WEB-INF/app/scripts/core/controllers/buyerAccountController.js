angular.module('theme.demos.buyerAccountController', ['datatables', 'datatables.buttons'])
.controller('buyerAccountController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
	$scope.init = function() {
		$scope.search();
	};
	$scope.search = function() {
		$scope.loading = true;
		$scope.vam = {};
		$scope.vam.seller_instn_id = $cookies['master_instn'];
		$scope.vam.buyer_instn_id = $cookies['xinstn_id'];
		console.log("buyer_instn_id"+$scope.vam.buyer_instn_id);
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$http({
			method: "POST",
			url: path + "/buyer/va/fetch",
			data: JSON.stringify($scope.vam),
			dataType: 'json'
		}).then(function mySucces(response) {
			if(response.data.resp_code == "7000"){
				$scope.virtual_address_data  = [];
				$scope.upi_address_data = [];
				var virtual_dtls = response.data.virtual_addr_data;
				for (var i in virtual_dtls) {
					if (virtual_dtls.length == 1) {
						virtual_dtls[i].header_name = 'Bank Account Details';
					} else {
						virtual_dtls[i].header_name = 'Bank Account Details ' + (Number(i)+1);
					}
				}
				$scope.virtual_address_data = virtual_dtls;
			
				var upi_dtls = response.data.upi_addr_data;
				for (var i in upi_dtls) {
					if (upi_dtls.length == 1) {
						upi_dtls[i].header_name = 'UPI Details';
					} else {
						upi_dtls[i].header_name = 'UPI Details ' + (Number(i)+1);
					}
				}
				$scope.upi_address_data = upi_dtls;
				$scope.loading = false;
			} else {
				$scope.loading = false;
				showError("errorBox",response.data.resp_msg);
			}
		},  function myError(response){
			showError("errorBox"," Internal Server Error!");
			console.log(JSON.stringify(response));
			$timeout(function(){
				$scope.loading = false;
			});
		});
	};
}]).config(['$compileProvider',
	  function($compileProvider) {
	    $compileProvider.aHrefSanitizationWhitelist(/^\s*(https?|upi):/);
	  }
]);