angular
  .module('themesApp', [
    'theme',
    'theme.demos',
  ])
  .config(['$provide', '$routeProvider', '$locationProvider', function($provide, $routeProvider, $locationProvider) {
    'use strict';
    $routeProvider
      .when('/', {
        templateUrl: 'views/OprHome.html',
        resolve: {
          
        }
      })
      .when('/app-:templateFile', {
        templateUrl: function(param) {
          return 'views/app-' + param.templateFile + '.html';
        }
      })
      .when('/:templateFile', {
        templateUrl: function(param) {
          return 'views/' + param.templateFile + '.html';
        }
      })
      .when('#', {
        templateUrl: 'views/OprHome.html',
      })
      .when('index', {
    	  templateUrl: 'views/OprHome.html',
      })
      .otherwise({
        redirectTo: '/'
      });
  }])
  .directive('demoOptions', function () {
    return {
      restrict: 'C',
      link: function (scope, element, attr) {
        element.find('.demo-options-icon').click( function () {
          element.toggleClass('active');
        });
      }
    };
  });