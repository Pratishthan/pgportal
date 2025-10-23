angular.module('theme.demos.usersListing', ['datatables'])
.controller('usersListingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {
  
	var inst = $cookies['xinstn_id'];
	
	$scope.Form_Data = [];
 $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns:  ':visible'
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns:  ':visible'
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns:  ':visible'
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
	];
         
	$scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($('#auto').val());
	};
	$('#auto').autocomplete({'source':
		$rootScope.dataX
	});
	$scope.init = function(){
		console.log(inst);
		if(inst=="FPOPER" || inst=="INDUSOPER"){
			$scope.fpoper_tab=true;
		}
		if($scope.fpoper_tab && document.URL.split("/")[document.URL.split("/").length-1] == "UsersListing"){
			$rootScope.merchant_id_for_info = null;
		}else{
			$scope.submitID();
		}
		$scope.roleMap = roleMap;
	};
    
    
    
    
 
	$scope.submitID = function() {
		   $scope.Form_Data= [];
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
           $scope.fetchUserData            		 = Object.create(null);
           $scope.fetchUserData.exclRoles        = "014"; 
			if($rootScope.merchant_id_for_info == undefined || $rootScope.merchant_id_for_info == null || $rootScope.merchant_id_for_info == ""){
				$("#add_user").show();
				if($scope.fpoper_tab){                   
					var merch_id = $('#auto').val();
					merch_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
					if(merch_id != undefined && merch_id != null && merch_id != ""){
						$scope.fetchUserData.merchantId      	 =  merch_id;
					}else{
						$("#errorBox").html("<i class='fa fa-warning'></i>"+"Merchant ID is mandatory").removeClass("success-found  hidden").addClass("error-found ");
						return;
					}
				}else{
					$scope.fetchUserData.merchantId     = inst;
				}
			}
			else{
				$("#add_user").hide();
				$scope.fetchUserData.merchantId     = $rootScope.merchant_id_for_info;
			}
			console.log("HELLL");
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
			
}]);