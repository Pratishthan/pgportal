angular.module('theme.demos.host_file_list', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('HostFileListCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv',
                                                                  'print',
                                                      			'excel']).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2)
	];
    $scope.init = function(){
		$scope.tran_list		     =  [];
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.projectName = path;

	};
	
  
	  $scope.download = function(index){
			console.log(JSON.stringify($scope.tran_list[index]));
  			$scope.urn 		 = $scope.tran_list[index].urn_list.split(',')[0];
            $scope.file_path = $scope.tran_list[index].file_path;
            $timeout(function() {
                $("#dataDownload").submit()
            }, 5);        
        }
	$scope.fetchHostFileList = function() {
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
           var authObj		         = Object.create(null);
		   var dates 				 = $scope.date_range.replace(" to ", ",").split(",");
           authObj.from_date = dates[0] + " 00:00:00";
           authObj.end_date  = dates[1] + " 23:59:59";

	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/host/file/list",
	   	        data : JSON.stringify(authObj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.resp_code == "7000") {
		   	        var tran_list = response.data.requests;
					for(var i in tran_list){
						tran_list[i].created_date_for = "Created on "+get_formatted_data(tran_list[i].file_created_date, DATE_TIME);
						tran_list[i].download         = "Download";
					}
					$scope.tran_list = tran_list;
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.loading = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		         $scope.loading = false;
	   	    });
      };
	  
	  $(function() {

          function cb(start, end) {
              $scope.date_range = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');
			  $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));	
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
      });

	  
}]);
