angular.module('theme.demos.homeAdminController', [])
.controller('homeAdminController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {
  
	var inst = $cookies['xinstn_id'];
	
	$scope.Form_Data = [];
	$scope.dtOptions_1 =  DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false);
    $scope.dtColumnDefs_1 = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4).notSortable()
    ];
	$scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($('#auto').val());
	};
	$('#auto').autocomplete({'source':
		$rootScope.dataX
	});
	$scope.init = function(){
		console.log(inst);
		if(inst=="FPOPER"){
			$scope.fpoper_tab=true;
		}else{
			$scope.submitID();
		}
	};
    $scope.roleMap = new Object();
    
    $scope.roleMap['001'] = "001";
    $scope.roleMap['002'] = "Supervisor";
    $scope.roleMap['003'] = "Operator";
    $scope.roleMap['004'] = "Admin";
    $scope.roleMap['014'] = "Consumer";
    
    
    
    
	$scope.submitID = function() {
		   $scope.Form_Data= [];
		   $("#errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
           $scope.fetchUserData            		 = Object.create(null);
           if($scope.fpoper_tab){                   
        	   var merch_id = $('#auto').val();
        	   merch_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
			if(merch_id != undefined && merch_id != null && merch_id != ""){
				$scope.fetchUserData.merchantId      	 =  merch_id;
			   }else{
				   $("#errorBox").html("<i class='fa fa-warning'></i>"+"Merchant ID is mandatory").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
				   return;
			   }
           }
           var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/fetch/users",
	   	        data : JSON.stringify($scope.fetchUserData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        //console.log(JSON.stringify(response.data));	
				if(response.data.respCode == "7000") {
					$scope.Form_Data= response.data.users_list;
					$("#errorBox").html("").removeClass("error-found").addClass("hidden");
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
				}
		            $scope.loading = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
	   	    	console.log(JSON.stringify(response));
		        $scope.loading = false;
	   	    });
      };
			
}]);