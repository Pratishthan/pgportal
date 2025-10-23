
angular.module('theme.demos.AcctVerifyTranCtrl',[])
   .controller('AcctVerifyTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout,$compile){
	    $scope.init = function(){
		   $scope.loader = false;
		   $scope.merchant_name = "";
		   $rootScope.bindDataTable($("#tabletoolsReversal"));
		   //$rootScope.tabletoolsReversal.column(9).visible(false);
		   //$scope.submitClicked();
	   };
	    $scope.statusMap = {"S":"Successful","I":"Pending","F":"Failed"};
	   $scope.submitClicked = function(){
		   $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		   $scope.req_obj 				= Object.create(null);
		   $scope.req_obj.ver 			= "1.0";
		   $scope.req_obj.user_id		= $cookies['xfmt_user_id'];
		   $scope.req_obj.instn_id 		= $cookies['xinstn_id'];
		   $scope.req_obj.token 		= $cookies['token'];
	   	   $scope.req_obj.merchant_id  	= $cookies['xinstn_id'];
		   $scope.req_obj.batch_id  	= $scope.batch_id;
		   $scope.req_obj.request_id  	= $scope.request_id;
		   $scope.req_obj.status 		= ($("#STATUS").prop('value') == "Z")?' ':$("#STATUS").prop('value');
		   console.log($scope.req_obj);
		   console.log($("#STATUS").prop('value'));
		   if($rootScope.tabletoolsReversal.rows() != undefined && $rootScope.tabletoolsReversal.rows() != null){
				$rootScope.tabletoolsReversal.rows().remove().draw();
		   }
		   if(isEmpty($scope.batch_id) && isEmpty($scope.request_id)){
			   	var dates                    = $("#date_range").html().replace(" to ",",").split(",");
				$scope.req_obj.start_date  	= dates[0] + " 00:00:00";
				$scope.req_obj.end_date 	  	= dates[1] + " 23:59:59";
		   }
		   var URL = '/'+window.location.pathname.split('/')[1]+"/accounts/verify/inquire?format=csv";
		   if(isEmpty($scope.request_id) == false){
			   URL = '/'+window.location.pathname.split('/')[1]+"/accounts/verify/inquire";
		   }
		   $scope.loader = true;
	   	   $http({
	   	        method : "POST",
	   	        url : URL,
	   	        data : JSON.stringify($scope.req_obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
				$scope.loader = false;
				if(isEmpty($scope.request_id)){
					var hiddenElement = document.createElement('a');
					hiddenElement.href = 'data:text/csv;charset=utf-8,' + encodeURI(response.data);
					hiddenElement.target = '_blank';
					hiddenElement.download = (new Date()).getTime()+'.csv';
					hiddenElement.click();
				}else{
						$scope.reversal_list = response.data.requests;
						for(var i = 0; i<$scope.reversal_list.length;i++){
							$scope.reversal_list[i].sel = false;
							$rootScope.tabletoolsReversal.row.add([
									get_formatted_data($scope.reversal_list[i].batch_id,NOWRAP),
									get_formatted_data($scope.reversal_list[i].request_id),
									get_formatted_data($scope.reversal_list[i].request_date,DATE),
									get_formatted_data($scope.reversal_list[i].payment_reference),
									get_formatted_data($scope.reversal_list[i].ifsc_code),
									get_formatted_data($scope.reversal_list[i].acct_number),
									get_formatted_data($scope.reversal_list[i].acct_name),
									get_formatted_data($scope.reversal_list[i].fee,AMOUNT),
									$scope.statusMap[get_formatted_data($scope.reversal_list[i].status)]
								]).draw();
						}
				}
			}, function myError(response) {
				$scope.loader = false;
				console.log(JSON.stringify($scope.req_obj));
			});
	   };
	   $(function() {
		function cb(start, end) {
		$('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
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
    },cb);
	});
}]);