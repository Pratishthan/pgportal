
angular.module('theme.demos.add_credits_apprvl', ['datatables', 'datatables.buttons'])
.controller('addCreditsApprvlController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.User_list = [];
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5)
      ];
    $scope.init = function(){
		$scope.verify_bene = false;
    	$scope.fetchApprCredits();
	};
	
	$scope.fetchApprCredits = function() {
		   $scope.tran_list      = [];	
		   $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
           $scope.FailedReqFetchSchool             = Object.create(null);
           $scope.FailedReqFetchSchool.event_id	   = "CSHIN";
           $scope.FailedReqFetchSchool.status	   = "I";
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/funds/enquire/bkp",
	   	        data : JSON.stringify($scope.FailedReqFetchSchool),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response.data));	
				if(response.data.resp_code == "0000") {
		   	        var tran_list= response.data.tran_list;
					for(var i in tran_list){
						console.log(i +" "+tran_list[i].status);
						if(tran_list[i].status  == 'I'){
							tran_list[i].approve 	=  "Approve";
							tran_list[i].reject 	=  "Reject";
						}else {
							tran_list[i].approve 	=  "";
							tran_list[i].reject 	=  "";
						}
						tran_list[i].invoice_date_for 	= get_formatted_data(tran_list[i].invoice_date_str,DATE);
						var created_at_date				= new Date(tran_list[i].created_at);
						tran_list[i].created_date_for 	= $rootScope.formatDate(created_at_date,"dd/MM/yyyy");
						tran_list[i].amt_for			= get_formatted_data(tran_list[i].transfer_amount, AMOUNT, FUNC_GET_AMT);
					}
					$scope.tran_list = tran_list;
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				}else if(response.data.resp_code == "7286"){
					$("#errorBox").html("<i class='fa fa-warning'></i> No Requests pending for approval").removeClass("success-found  hidden").addClass("error-found ");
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
	  $scope.switchStatus = function(index,status){
		  console.log(1  );
		  console.log("2 "+ $scope.tran_list[index].status_flag);
		  if($scope.tran_list[index].status != 'I'){
			  return;
		  }
		  if(status == 'R'){
			  if (confirm("Are you sure you want to reject because this wont be available later to approve")) {
					console.log("approved");
				} else {
					console.log("rejected");
					return;
				}  
		  }
		  if($scope.tran_list[index].transfer_amount >100000 && status == 'S'){
			if (confirm("The amount your are going to approve is "+$scope.tran_list[index].amt_for+" Click yes to continue")) {
					console.log("approved");
				} else {
					console.log("rejected");
					return;
				}  
		  }
		  $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		  var authData 			= Object.create(null);
          authData.urn 			= $scope.tran_list[index].reference;
          authData.merchant_id	= $scope.tran_list[index].instn_id;
          authData.status		= status;
          $scope.tran_list[index].approve = "";
  		  $scope.tran_list[index].reject  = "";
          console.log("upsert form input data"+JSON.stringify(authData));
          var arr = window.location.pathname.split('/');
          var path = '/' + arr[1];
          $scope.loading = true;
          $http({
              method: "POST",
              url: path + "/funds/add",
              data: JSON.stringify(authData),
              dataType: 'json'
          }).then(function mySucces(response) {
          	console.log(JSON.stringify(response));
          	$scope.loading = false;
  			if(response.data.resp_code == "0000" || response.data.resp_code == "7000") {
  				console.log("success");
  				if(response.data.urn == $scope.tran_list[index].reference){
  					$scope.tran_list[index].status  = response.data.status;
  				}else{
  					for(i in $scope.tran_list){
  						if(response.data.urn == $scope.tran_list[i].reference){
  		  					$scope.tran_list[i].status  = response.data.status;
  		  					
  		  				}		
  					}
  				}
  			}else{
	  			if(response.data.urn == $scope.tran_list[index].reference){
	  					$scope.tran_list[index].approve = "Approve";
	  					$scope.tran_list[index].reject  = "Reject";
	  				}else{
	  					for(i in $scope.tran_list){
	  						if(response.data.urn == $scope.tran_list[i].reference){
	  		  					$scope.tran_list[i].approve = "Approve";
	  		  					$scope.tran_list[i].reject  = "Reject";
	  		  				}		
	  					}
	  				}
  				$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
  			}
          }, function myError(response) {
              $timeout(function() {
              	$scope.loading = false;
              }, 1000);
          });
	  }
	  
}]);
