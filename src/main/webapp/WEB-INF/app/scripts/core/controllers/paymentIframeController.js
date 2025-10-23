
angular.module('theme.demos.payment', [])
   .controller('PaymentIframeController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
	   'use strict';
	   var arr=window.location.pathname.split('/');
	   var path='/'+arr[1];
	   var src = path+"/pay/" + $rootScope.paymentReference + "?payment_types=|CC|DC|";
	   $scope.init = function() {
		   $theme.set('fullscreen', true);
		   $("iframe").attr("src", src);
	   };
	   $scope.$on('$destroy', function() {
	      $theme.set('fullscreen', false);
	    });
}]);