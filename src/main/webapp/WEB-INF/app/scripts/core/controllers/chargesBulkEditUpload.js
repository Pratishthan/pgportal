
angular.module('theme.demos.chargesBulkEdit', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('bulkEditController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.init = function(){
      $scope.merch_id1 = [];
      $scope.merchants=[];
		$scope.tran_list	=  [];
		var url = window.location.href;
        console.log(url);
		$scope.entity_id 		= getParameterByName("entity_id", url);
		$scope.act_user 		= getParameterByName("act_user", url);
		$scope.inact_user 		= getParameterByName("inact_user", url);
		$scope.inact_scr		= false;
		$scope.act_scr 			= false;
		if(!isEmpty($scope.act_user)){
			if($scope.act_user=="Y"){
				$scope.act_scr = true;
			}
		}
		if(!isEmpty($scope.inact_user)){
			if($scope.inact_user=="Y"){
				$scope.inact_scr = true;
			}
		}
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$scope.projectName = path;

	};

  $scope.SearchMerchant1 = function() {
      $rootScope.SearchMerchant($('#viewMerchantId').val(), sucess_data1, failed_data);
  };
  var sucess_data1 = function(data) {
      $scope.merch_id1 = data;
      $('#viewMerchantId').autocomplete({
          'source': $scope.merch_id1
      });
      console.log("called first function");
  }
  var failed_data = function(data) {
      console.log("called failed function");
  }

   $scope.AddMerchants = function(){
     if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
         $scope.alertBoxError = "Please select from searchable dropdown only.";
         $("#alertBox1").modal("show");
         return;
     }
     $scope.mid= $("#viewMerchantId").val().split(" ")[0];
     $scope.merchants.push($scope.mid);

   }

   $scope.RemoveMerchants = function(index){
     console.log("index:"+index);
     var removed = $scope.merchants.splice(index, 1);
     console.log("removed:"+removed);
   }

	$scope.fetchStatment =function(){
    if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
        $scope.alertBoxError = "Please select from searchable dropdown only.";
        $("#alertBox1").modal("show");
        return;
    }
    $scope.merch_id = $("#viewMerchantId").val().split(" ")[0];

    console.log("merchant id :"+JSON.stringify($scope.merchants) );

        $timeout(function() {
            $("#tranDownload").submit()
        }, 5); 
		return;

	 }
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
