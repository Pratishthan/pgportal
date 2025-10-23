angular.module('theme.demos.SubPartyInvDetails', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('SubPartyInvDetails', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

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
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4)
	];
    $scope.init = function(){
    	$scope.party_reqd   = true;
    	$scope.party_id     = "";
    	$scope.more_exists_loading = false;
		$scope.tran_list	=  [];
		
		$rootScope.fetchSubPartyList($scope,"party_id","errorBox","party_id","loading");
		//$scope.fetch();
	};
	
	$scope.fetch = function(type) {
		$scope.more_exists =false;
		$("#errorBox").html(" ");
		$scope.loading = true;
		var arr = window.location.pathname.split('/');
		var path = '/' + arr[1];
		if(type=='N'){
			$scope.fetchSubPartyInvDetails = Object.create(null);
			$scope.tran_list = [];
			if(!isEmpty($("#party_id").val())){
				$scope.fetchSubPartyInvDetails.sub_party_id = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
			}else{
				$scope.fetchSubPartyInvDetails.sub_party_id = "";
			}
		}
		if ($scope.tran_list.length != 0){
			$scope.more_exists_loading = true;	
		}
		$http({
			method: "POST",
			url: path + "/sub/party/pending/invoice/list",
			data: JSON.stringify($scope.fetchSubPartyInvDetails),
			dataType: 'json'
		}).then(function mySucces(response) {
			var tot_amt=0;
			if(response.data.resp_code == "7000"){
				arr_list = response.data.requests;
				for (var i in arr_list) {
					arr_list[i].pending_amount_for = get_formatted_data(arr_list[i].pending_amount,AMOUNT);
					arr_list[i].overdue_amount_for = get_formatted_data(arr_list[i].overdue_amount,AMOUNT);
				}
				if ($scope.tran_list.length == 0){
					$scope.tran_list = arr_list;
				}else{
					$scope.tran_list = $scope.tran_list.concat(arr_list);
				}
				if(response.data.more_exists == "Y"){
					$scope.fetchSubPartyInvDetails.last_index = response.data.last_index;
					$scope.more_exists =true;
					$("#tbl_footer").text("More data exists.");
				} else {
					$scope.no_more_data ="noExport";
					$("tbl_footer").val("");
				}
			}else{
				if(response.data.resp_code != "7340"){
					$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("success-found  hidden").addClass("error-found ");
				}
				if(response.data.resp_code == "7340" && $scope.tran_list.length == 0){
					$("#errorBox").html(get_formatted_data("No sub parties assigned to you",MESSAGE,'',FAILURE)).removeClass("success-found  hidden").addClass("error-found ");
				}
			}
			$("#submit").prop('disabled', false);
			$scope.loading = false;
			$scope.more_exists_loading = false;
		},  function myError(response){
			$("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
			$timeout(function(){
				$scope.loading = false;
				$scope.more_exists_loading = true;
			});
		});
	};
	
	  
}]);
