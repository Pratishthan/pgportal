
angular.module('theme.demos.payouts', [])
.controller('PayoutsController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', function($scope, $theme, $http, $cookies, $rootScope) {
	'use strict';
	$scope.init = function(){
		$scope.payout_data = [
		                      {
		                    	  "payment_date":"2016-05-10 11:58:39",
		                    	  "utr_num":"1234",
		                    	  "settlement_id":"1234",
		                    	  "num_transaction":"20",
		                    	  "gross_amt":"3000",
		                    	  "fp_fees":"100",
		                    	  "settled_amt":"3100"
		                      },
		                      {
		                    	  "payment_date":"2016-05-10 11:58:39",
		                    	  "utr_num":"1234",
		                    	  "settlement_id":"1234",
		                    	  "num_transaction":"20",
		                    	  "gross_amt":"3000",
		                    	  "fp_fees":"100",
		                    	  "settled_amt":"3100"
		                      },
		                      {
		                    	  "payment_date":"2016-05-10 11:58:39",
		                    	  "utr_num":"1234",
		                    	  "settlement_id":"1234",
		                    	  "num_transaction":"20",
		                    	  "gross_amt":"3000",
		                    	  "fp_fees":"100",
		                    	  "settled_amt":"3100"
		                      },
		                      {
		                    	  "payment_date":"2016-05-10 11:58:39",
		                    	  "utr_num":"1234",
		                    	  "settlement_id":"1234",
		                    	  "num_transaction":"20",
		                    	  "gross_amt":"3000",
		                    	  "fp_fees":"100",
		                    	  "settled_amt":"3100"
		                      },
		                      {
		                    	  "payment_date":"2016-05-10 11:58:39",
		                    	  "utr_num":"1234",
		                    	  "settlement_id":"1234",
		                    	  "num_transaction":"20",
		                    	  "gross_amt":"3000",
		                    	  "fp_fees":"100",
		                    	  "settled_amt":"3100"
		                      },
		                      {
		                    	  "payment_date":"2016-05-10 11:58:39",
		                    	  "utr_num":"1234",
		                    	  "settlement_id":"1234",
		                    	  "num_transaction":"20",
		                    	  "gross_amt":"3000",
		                    	  "fp_fees":"100",
		                    	  "settled_amt":"3100"
		                      }
		                      ];

		setTimeout(function(){$rootScope.bindDataTable();},500);
	};
}]);