angular.module('theme.demos.logout', [])
    .controller('logoutController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {
        $scope.init = function() {
        	$rootScope.session_expired();
        };
}]);
	