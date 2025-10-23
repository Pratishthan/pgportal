
angular.module('theme.demos.bulkUploadStatus', ['datatables', 'datatables.buttons'])
   .controller('bulkUploadStatusController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','DTOptionsBuilder', 'DTColumnDefBuilder' , function($scope, $theme, $http, $cookies, $rootScope, $timeout,DTOptionsBuilder, DTColumnDefBuilder) {	   
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([
            'csv',
            'print',
			'excel']).withPaginationType('full_numbers').withOption('order', []);
	$scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6)
    ];
	
	$scope.loading = false;
	$scope.init = function(){
	$scope.status_list = [];
	};
	   $scope.submitDate = function () {
		   $scope.status_list = [];
		  $("#errorBox").html(" ");
		  $scope.payoutInq = Object.create(null);

		   $scope.CreateInvObj			   = Object.create(null);
		   $scope.CreateInvObj.instnId     = $cookies['xinstn_id'];
		   $scope.CreateInvObj.userId      = $cookies['xuser_id'];
		   $scope.CreateInvObj.fmtUserId   = $cookies['xfmt_user_id'];
		   $scope.CreateInvObj.deviceId    = "7";
		   $scope.CreateInvObj.deviceType  = "7";
		   $scope.CreateInvObj.token       = $cookies['xtoken']; 

	   	   var dates                       = $("#date_range").html().replace(" to ",",").split(",");
		   console.log( $("#date_range").html() + dates[0]);
	   	   $scope.CreateInvObj.fromDate     = dates[0];
	   	   $scope.CreateInvObj.endDate      = dates[1];
	   	  
	   	   var invoice_war = fetchInv_url();
	   	   $scope.loading = true;
	   	 $http({
				method : "POST",
				url : invoice_war+"/bulkuploadstatus",
				data : JSON.stringify($scope.CreateInvObj),
				dataType: 'json'
			}).then(function mySucces(response) {
				if(response.data.responseCode == "5000") {
					$scope.status_list = response.data.status_list;
				}else{
					$("#errorBox1").html("<i class='fa fa-warning'></i>"+response.data.responseMsg).removeClass("success-found hidden").addClass("error-found");
				}
				$scope.loading = false;
			}, function myError(response) {
				$("#errorBox1").html("<i class='fa fa-warning'></i>Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
					$scope.loading = false;
			});
      };
      $(function() {

		  function cb(start, end) {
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