angular.module('theme.demos.FailedBulkCreateUsers', ['datatables', 'datatables.buttons'])
.controller('FailedBulkCreateUserController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.User_list = [];
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([
			{extend:'csv',
			 text:'To Retry',
			 exportOptions: 
				{columns:[2,3,4,5,6,8]}
			},
			{extend:'csv'}]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),        
        DTColumnDefBuilder.newColumnDef(2).notVisible(),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7),
		DTColumnDefBuilder.newColumnDef(8).notVisible(),
		DTColumnDefBuilder.newColumnDef(9)
      ];
    $scope.init = function(){
    	$scope.fetchFailedReq();
	};
	
	$scope.fetchFailedReq = function() {
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		   $scope.User_list 			= [];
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
	   	        url : path+"/fetch/userbulkrequests",
	   	        data : JSON.stringify($scope.FailedReqFetchSchool),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.respCode == "7000") {
					$scope.User_list= response.data.user_list;
					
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
