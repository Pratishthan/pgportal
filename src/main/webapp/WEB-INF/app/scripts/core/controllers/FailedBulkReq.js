angular.module('theme.demos.FailedBulkReq', ['datatables', 'datatables.buttons'])
.controller('FailedBulkReqController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.Pend_list = [];
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([
			{extend:'csv'}]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),        
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7)
      ];
    $scope.init = function(){
    	$scope.fetchFailedReq();
	};
	
	$scope.fetchFailedReq = function() {
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		   $scope.Pend_list 			= [];
           $scope.FailedReqFetchSchool = Object.create(null);
           $scope.FailedReqFetchSchool.status = "F";
           var dates                        = $("#date_range").html().replace(" to ",",").split(",");
		   $scope.FailedReqFetchSchool.from_date    = dates[0]+" 00:00:00";
		   $scope.FailedReqFetchSchool.to_date      = dates[1]+" 23:59:59";
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/fetch/SBulkRequests",
	   	        data : JSON.stringify($scope.FailedReqFetchSchool),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.respCode == "7000") {
					//$scope.Pend_list= response.data.pend_list;
					var student_data = response.data.pend_list;
					 for(var i=0;i<student_data.length;i++){
						   var str_date = student_data[i].exp_date.split("-");
						   student_data[i].expiry_date_str = str_date[2]+"/"+str_date[1]+"/"+str_date[0];
					 }
					 $scope.Pend_list = student_data;
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.loading = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		         $scope.loading = false;
	   	    });
      };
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
      }, cb);
}]);
