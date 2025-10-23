angular.module('theme.demos.SubPartyData', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('SubPartyData', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
			        extend: 'csv',
			        exportOptions: {
			            columns: ['th:not(.noExport)']
			        }
			    },
			    {
			        extend: 'print',
			        exportOptions: {
			            columns: ['th:not(.noExport)']
			        }
			    },
			    {
			        extend: 'excel',
			        exportOptions: {
			            columns: ['th:not(.noExport)']
			        }
			    }
			]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
	];
    $scope.init = function(){
    	$scope.party_reqd   = true;
    	$scope.party_id     = "";
		$scope.tran_list	=  [];
		$scope.parties		=  [];
		$scope.subPartiesDataList = [];
		//$scope.getBal();
    	//$scope.fetchRecs(0);
		$rootScope.fetchSubPartyList($scope,'',"errorBox",'',"loading");
		$scope.printData();
		
	};
	
	$scope.printData = function(){
		if(isEmpty($rootScope.partiesFetched) || $rootScope.partiesFetched ==false){
			$timeout(function(){
				console.log("going to sleep");
				$scope.printData();
			},1000);
		}else{
			console.log("printing data");
			$timeout(function(){
				$scope.subPartiesDataList = $rootScope.subParties;
			},500);
		}
	}
	  
	$scope.showAgents  = function(index){
		
		$("#M_errorBox").html("").addClass("hidden");
		$scope.agentList = [];
		var reqData = {};
		$scope.sub_party_id = $rootScope.subParties[index].party_instn_id;
		reqData.sub_party_instn_id = $rootScope.subParties[index].party_instn_id;
		console.log("fetchAuthorizedAgents, reqData : " + JSON.stringify(reqData));
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		$scope.M_loading = true;
		$http({
			method: "POST",
			url: path + "/sub/party/agent/fetch/list",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function success(response) {
			$scope.M_loading = false;
			if(response.data.resp_code == "7000") {
				$scope.agentList = response.data.requests;
			}else {
				$("#M_errorBox").html(get_formatted_data("No authorized agents found",MESSAGE, '',FAILURE)).removeClass("hidden");
			}
   	    }, function myError(response) {
   	    	$("#M_errorBox").html(get_formatted_data("Internal server error",MESSAGE, '',FAILURE)).removeClass("hidden");
   	    });
	}
}]);
