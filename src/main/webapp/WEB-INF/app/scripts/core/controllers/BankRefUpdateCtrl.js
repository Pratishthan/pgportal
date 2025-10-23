
angular.module('theme.demos.bank_ref_update', [])
.controller('BankRefUpdateCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
	   'use strict';

	    var xhr;
	    $scope.submitDisabled = true;
		$scope.processDisabled = true;
	    $("#B_errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	   	$scope.loading = false;
	   	$scope.merchId = $cookies['xmerch_id'];
	   	$scope.instnId = $cookies['xinstn_id'];
	   	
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
	    	$scope.redirect_url 	 = "#/BRLlisitngAndVerProc?OCR=Y&evt_id=BRF&merch_id=IBL&menuName=Settlement_upload_Status";
		};

	$scope.reloadCtrlr = function(){
		$("#B_errorBox").html(" ");
		$route.reload();
	};

	    $scope.uploadFile = function() {
	    	var fd = new FormData();
	        fd.append("file", $scope.files[0]);
			fd.append("fileName", $scope.files[0].name);
	        xhr = new XMLHttpRequest();
	        xhr.addEventListener("load", $scope.uploadComplete, false);
	        xhr.addEventListener("error", uploadFailed, false);
	        xhr.addEventListener("abort", uploadCanceled, false);
	        var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
	        xhr.open("POST", path+"/bank/ref/update/IBL");
	        $scope.progressVisible = true;
		    $scope.submitDisabled = true;
	        $scope.B_loading = true;
	        xhr.send(fd);
	    };		
	    $scope.uploadComplete = function(evt) {
	        /* This event is raised when the server send back a response 
	        $timeout(function(){
	            $scope.B_loading = false;
	            $scope.submitDisabled = false;
	        });*/
	    	if(xhr.status !== 200) {
	    		$("#B_errorBox").html("<i class='fa fa-warning'></i> Error occured, Possible Reasons: Uploaded file format,<br>Dulplicate record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found ");
	    		return;
	    	}
	        console.log(evt.target.responseText);
	        var r = JSON.parse(evt.target.responseText);
			if(r.resp_code=="7006"|r.resp_code=="7009"|r.resp_code=="2007"){
				$rootScope.session_expired();
			}
			$scope.processDisabled = false;
	        var response_data = {};
	        if(typeof evt.target.responseText == "string") {
	        	response_data = JSON.parse(evt.target.responseText);
	        }else {
	        	response_data = evt.target.responseText;
	        }
	        $scope.submitDisabled = true;
	        if (response_data.resp_code == "0000") {
            	$("#B_errorBox").html("<i class='fa fa-check'></i>" + response_data.resp_msg+". Use batch no :"+
            	 response_data.request_id+" for any queries. <a href='"+$scope.redirect_url+"'> Click  here </a>"
                   +" to check status").removeClass("error-found  hidden").addClass("success-found ");
            }else if (response_data.resp_code == "7000") {
            	$("#B_errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully for "
            	 + response_data.record_count + " record(s). Use batch no :"+
            	 response_data.request_id+" for any queries. <a href='"+$scope.redirect_url+"'> Click  here </a>"
                   +" to check status").removeClass("error-found  hidden").addClass("success-found ");
            }else if(response_data.resp_code == "7436") {
 	            $("#B_errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully with " 
					+ response_data.success_count + " success record(s) and "+
					 response_data.error_count 
					 +"record(s) have failed. Use batch no :"+
					 response_data.request_id+" for any queries. <a href='"+$scope.redirect_url+"'>Click here </a>"
                   +" to check status").removeClass("error-found  hidden").addClass("success-found ");
			} else if(response_data.resp_code == "7406" && response_data.requests.length==1){
				$("#B_errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the "
					+"following error :" + response_data.requests[0].resp_msg+ ". Use batch no :"+response_data.request_id
					+" for any queries. <a href='"+$scope.redirect_url+"'> Click  here </a>"
		            +" to download file").removeClass("success-found  hidden").addClass("error-found ");
			}else{
				if(response_data.requests.length>1){
					var err_msg = response_data.requests[0].resp_msg;
					var same_error = true;
					/*if(response_data.requests.length<200)*/
						for(var i=0;i<response_data.requests.length;i++){
							if(err_msg != response_data.requests[i].resp_msg){
								same_error = false;
								break;
							}
						}
						if(same_error){
							$("#B_errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the following error :"
							+ err_msg + ". Use batch no :"+response_data.request_id
							+" for any queries. <a href='"+$scope.redirect_url+"'> Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found ");
						}else{
		               		 $("#B_errorBox").html("<i class='fa fa-warning'></i> Upload failed with multiple"
		               		 + " reasons. Use batch no :"+response_data.request_id
							+" . <a href='"+$scope.redirect_url+"'> Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found");
		                }
	    			/*}else{
	    				$("#B_errorBox").html("<i class='fa fa-warning'></i> All records validation failed. With the following reference "+response_data.request_id
							+" . <a href='"+$scope.redirect_url+"'>Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found ");
	    			}*/
	            }else{
                	$("#B_errorBox").html("<i class='fa fa-warning'></i>" + response_data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.submitDisabled = false;
            }
			$timeout(function() {
                $scope.B_loading = false;
            });
          };

	    function uploadFailed(evt) {
	    	$rootScope.session_expired();
	    	$("#B_errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	    	console.log("There was an error attempting to upload the file.");
	    	$scope.submitDisabled = false;
	    }

	    function uploadCanceled(evt) {
	        $timeout(function(){
	            $scope.progressVisible = false;
	            $scope.submitDisabled = false;
	        });
	        console.log("The upload has been canceled by the user or the browser dropped the connection.");
	    }
}]);