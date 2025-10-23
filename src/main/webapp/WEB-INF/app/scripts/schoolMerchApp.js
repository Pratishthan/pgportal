angular
  .module('themesApp', [
    'theme',
    'theme.demos',
  ])
  .config(['$provide', '$routeProvider', '$locationProvider', function($provide, $routeProvider, $locationProvider) {
    'use strict';
    $routeProvider
      .when('/', {
        templateUrl: 'views/School_index.html',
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
        templateUrl: 'views/School_index.html',
      })
      .when('School_index', {
    	  templateUrl: 'views/School_index.html',
    	  resolve: {
    		  loadChartsJs: ['$ocLazyLoad', function($ocLazyLoad) {
    	            return $ocLazyLoad.load([
    	              'scripts/core/controllers/dashboardController.js'
    	            ]);
    	          }],
            }
      })
      .when('pay_request', {
    	  templateUrl: 'views/pay_request.html',
    	  resolve: {
    		  loadChartsJs: ['$ocLazyLoad', function($ocLazyLoad) {
    	            return $ocLazyLoad.load([
    	              'scripts/core/controllers/collectPayController.js'
    	            ]);
    	          }],
            }
      })
      .when('bulk_upload', {
    	  templateUrl: 'views/bulk_upload.html',
    	  resolve: {
    		  loadChartsJs: ['$ocLazyLoad', function($ocLazyLoad) {
    	            return $ocLazyLoad.load([
    	              'scripts/core/controllers/bulkUploadController.js'
    	            ]);
    	          }],
            }
      })
      .when('payouts', {
    	  templateUrl: 'views/payouts.html',
    	  resolve: {
    		  loadChartsJs: ['$ocLazyLoad', function($ocLazyLoad) {
    	            return $ocLazyLoad.load([
    	              'scripts/core/controllers/payoutsController.js'
    	            ]);
    	          }],
            }
      })
      .when('transactions', {
    	  templateUrl: 'views/transactions.html',
    	  resolve: {
    		  loadChartsJs: ['$ocLazyLoad', function($ocLazyLoad) {
    	            return $ocLazyLoad.load([
    	              'scripts/core/controllers/transactionController.js'
    	            ]);
    	          }],
            }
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