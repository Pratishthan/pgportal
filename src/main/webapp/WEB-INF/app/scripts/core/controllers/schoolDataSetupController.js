angular.module('theme.demos.schoolDataSetup', [])
.controller('schoolDataSetupController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
	   'use strict';

	    var xhr;
	    $scope.submitDisabled = true;
		$scope.processDisabled = true;
	    $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	   	$scope.projectName = path;
	   	$scope.loading = false;
	    $scope.setFiles = function(element) {
		    $scope.$apply(function($scope) {
			      console.log('files:', element.files);
			      // Turn the FileList object into an Array
			        $scope.files = [];
			        for (var i = 0; i < element.files.length; i++) {
			        	$scope.files.push(element.files[i]);
			        }
			      $scope.progressVisible = false;
			      $scope.submitDisabled = false;
		      });
	    };
	    
	    $scope.init = function(){
	    	fetchstdandsecs();
	    };
	function fetchstdandsecs(){
		var authData = new Object();
		authData.merchantId                  = $cookies['xmerch_id'];
		authData.instn_id                    = $cookies['xinstn_id'];
		authData.fmt_user_id                 = $cookies['xfmt_user_id'];
		authData.user_id                     = $cookies['xuser_id'];
		authData.device_type                 = "7";
		authData.token                       = $cookies['xtoken'];
		authData.columns_needed              = "Standard|Section|Fee_types";		
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/fetchFrom/SchoolParams",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			console.log(JSON.stringify(response));
			if(response.data.respCode == "7000") {
   	        	console.log(JSON.stringify(response.data));
   	        	  var json_returned  = Object.create(null);
   	        	$timeout(function(){
   	        		console.log("values "+response.data.valuesInString);
   	        		json_returned =  JSON.parse(response.data.valuesInString);
   	        		var std_json  = Object.create(null);
   	        		std_json =  JSON.parse(json_returned.Standard);
					var sec_json  = Object.create(null);
					sec_json =  JSON.parse(json_returned.Section);
					var Fee_types_json  = Object.create(null);
					Fee_types_json =  JSON.parse(json_returned.Fee_types);
					console.log(Fee_types_json);
					$scope.all_standards = [];
					$.each(std_json, function(index, item) {
						$scope.all_standards.push(item);
					});
					$scope.all_sections = [];
					$.each(sec_json, function(index, item) {
						$scope.all_sections.push(item);
					});
					$scope.all_Fee_types = [];
					$.each(Fee_types_json, function(index, item) {
						$scope.all_Fee_types.push(item);
					});
   	        	});
	   	        //console.log("result"+response.data.response_code);
				$timeout(function(){
						$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				});
			}else{
				$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
			}
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
			$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
     }

	
	$scope.GenerateFeeRecords = function(){
		var authData = new Object();
		authData.instn_id                     = $cookies['xinstn_id'];
		authData.user_id                      = $cookies['xuser_id'];
		authData.fmt_user_id                  = $cookies['xfmt_user_id'];
		authData.device_id                    = "7";
		authData.device_type                  = "7";
		authData.token                        = $cookies['xtoken'];
		authData.school_Standard              = $scope.School_Standard;
		authData.school_Section               = $scope.School_Section;
		authData.store_id		              = $scope.myStore;
		authData.amount              		  = $scope.fees_amt;
		authData.remarks             		  = $scope.fee_req;
		authData.due_date           		  = document.getElementById("due_date").value;
		authData.merchID           		  	  = $scope.merchId;
		authData.eventID					  = $scope.eventId;
		console.log(JSON.stringify(authData));
		
		$("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/create/school_fees_list",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			console.log(JSON.stringify(response));
   	        if(response.data.respCode == "7000") {
   	             if(response.data.total_records>0){
   	            	$("#errorBox").html("<i class='fa fa-check'></i>"+response.data.total_records+" fee requests has been created goto process multiple fee requests to raise them").removeClass("error-found  hidden").addClass("success-found ");
   	             }else{ 	
   	        		$("#errorBox").html("<i class='fa fa-check'></i>"+response.data.respMsg).removeClass("error-found  hidden").addClass("success-found ");
   	             }
   	        }else {
   	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
   	        }
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
	};
}]);