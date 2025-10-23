angular.module('theme.demos.benef_mgmt_ctrl', ['datatables', 'datatables.buttons'])
.controller('BenefMgmtController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.User_list = [];
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{extend:'csv'}]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7),
		DTColumnDefBuilder.newColumnDef(8),
		DTColumnDefBuilder.newColumnDef(9)
      ];
    $scope.init = function(){
		$scope.verify_bene = false;
    	$scope.fetchBenefs();
	};
	
	$scope.fetchBenefs = function() {
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		   $scope.bene_list						   =  [];
           $scope.FailedReqFetchSchool             = Object.create(null);
           if($scope.verify_bene){
        	   $scope.FailedReqFetchSchool.inclVerified = "Y";
           }else{
        	   $scope.FailedReqFetchSchool.inclVerified = "N";
           }
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/fetch/benefs",
	   	        data : JSON.stringify($scope.FailedReqFetchSchool),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.respCode == "7000") {
		   	        var benefs= response.data.benefs;
					for(var i in benefs){
						console.log(i +" "+benefs[i].kyc_done);
						if(benefs[i].kyc_done  == 'Y'){
							benefs[i].kyc_done_flag =  true;
						}else {
							benefs[i].kyc_done_flag =  false;
						}
					}
					$scope.bene_list = benefs;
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
	  $scope.switchStatus = function(index){
		  console.log(1  );
		  console.log(2 +" "+ $scope.bene_list[index].kyc_done_flag);
		  $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
           $scope.updateBeneKyc 				  	  = Object.create(null);
           $scope.updateBeneKyc.merchant_id 		  = $scope.bene_list[index].merchant_id;
           $scope.updateBeneKyc.bene_id 		  	  = $scope.bene_list[index].bene_id;
		   $scope.updateBeneKyc.mod_count 		  	  = $scope.bene_list[index].mod_count;
           if($scope.bene_list[index].kyc_done_flag){
        	   $scope.updateBeneKyc.kyc_status		  =  'Y';   
           }else{
        	   $scope.updateBeneKyc.kyc_status		  =  'N';   
           }
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/benefs/kycStatusUpdate",
	   	        data : JSON.stringify($scope.updateBeneKyc),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.respCode == "7000") {
					$scope.bene_list[index].mod_count++;
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				}else{
					$scope.bene_list[index].kyc_done_flag = !$scope.bene_list[index].kyc_done_flag;
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.loading = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		         $scope.loading = false;
	   	    });
	  }
	  
}]);
