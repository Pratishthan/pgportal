angular.module('theme.demos.feeReconController', [])
   .controller('feeReconController', ['$scope','$rootScope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope,$rootScope, $theme, $http, $cookies, $rootScope, $timeout){
	   $scope.init = function(){
		   $scope.from_date = "";
		   $scope.to_date   = "";  
		   var arr = window.location.pathname.split('/');
	       var path = '/' + arr[1];
	       $scope.projectName = path;
	      
	   };
	   $scope.submitClicked = function(){
		   $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		   $scope.payout 					= Object.create(null);
		   $scope.payout.fmt_user_id 		= $cookies['xfmt_user_id'];
		   $scope.payout.instn_id 			= $cookies['xinstn_id'];
		   $scope.payout.token 				= $cookies['token'];
		   $scope.payout.merchant_id 		= $cookies['xinstn_id'];
		   var dates                        = $("#date_range").html().replace(" to ",",").split(",");
		   $scope.from_date					= dates[0] ;
		   $scope.to_date 					= dates[1] ;
		   $timeout(function(){$("#fetchFeeReconData").submit()},5);
	   };
	$(function() {
		function cb(start, end) {
			$('#reportrange span').html(start.format('DD/MM/YYYY') + ' to ' + end.format('DD/MM/YYYY'));
		}
		cb(moment().subtract(0, 'days'), moment());

	    $('#reportrange').daterangepicker({
	        ranges: {
	           'Today': [moment(), moment()],
	           'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
	           'Last 7 Days': [moment().subtract(6, 'days'), moment()],
	           'Last 30 Days': [moment().subtract(29, 'days'), moment()],
	           'This Month': [moment().startOf('month'), moment().endOf('month')],
	           'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
	        }
	    }, cb);});
 }]); 
	
	   
