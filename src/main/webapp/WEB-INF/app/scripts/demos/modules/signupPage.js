angular
  .module('theme.demos.signup_page', [
    'theme.core.services'
  ])
  .controller('SignupPageController', ['$scope', '$theme', '$http', '$location', function($scope, $theme, $http, $location) {
    'use strict';
    console.log('asdkjasdlk');
    $theme.set('fullscreen', true);

    $scope.$on('$destroy', function() {
      $theme.set('fullscreen', false);
    });
	
	$scope.processLoginForm = function() {
		console.log($.param($scope.formData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$http({
	        method  : 'POST',
	        url     : path+'/submitLogin',
	        data    : $.param($scope.formData),  // pass in data as strings
	        headers : { 'Content-Type': 'application/x-www-form-urlencoded' }  // set the headers so angular passing info as form data (not request payload)
	    })
	        .success(function(data) {
	            console.log(typeof data + "  " + JSON.stringify(data));
	            $location.path((data.url).toString());
	        });
	};
  }]);
