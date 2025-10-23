angular.module('theme.demos.merchant_search', [])
	.controller('invOnboardMerch', ['$rootScope', '$scope', '$theme', '$timeout', '$window', '$http', '$cookies', '$location', 
		function($rootScope, $scope, $theme, $timeout, $window, $http, $cookies, $location) {
	'use strict';
	$scope.init = function() {
		$scope.loading = false;
		$scope.dispResult = false;
	};
	
	$scope.messages = {
		"success" : "The merchant has been on-boarded successfully",
		"failure" : "Some error faced while on-boarding the merchant"
	}
	
	$scope.searchMerchant = function() {
		alert("In searchMerchant");
	};
			
	$scope.onBoardMerch = function() {
		alert("In onBoardMerch");
	};
}]);