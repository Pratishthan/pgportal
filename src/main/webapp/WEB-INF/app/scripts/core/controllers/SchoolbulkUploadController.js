
angular.module('theme.demos.schoolbulk_upload', [])
.controller('SchoolbulkUploadController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
	   'use strict';

	    var xhr;
	    $scope.submitDisabled = true;
		$scope.processDisabled = true;
	    $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	   	$scope.loading = false;
	   	$scope.merchId = $cookies['xmerch_id'];
	   	$scope.instnId = $cookies['xinstn_id'];
	   	$scope.eventId = "SCF";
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
	    $scope.reset= function(){
	    	resetFields();
	    	$("#errorBox").html("").removeClass("error-found fa-warning success-found ").addClass("hidden");
	    };
	    function resetFields(){
	    	angular.forEach(
	    			angular.element("input[type='file']"),
	    			function(inputElem) {
	    				angular.element(inputElem).val(null);
	          });
	    	document.getElementById("upload-file-info").innerHTML ="";
	    	$scope.submitDisabled = true;
	    	$scope.loading = false;
	    	$scope.files ="";
	    }
	    $scope.uploadFile = function() {
	    	$("#errorBox").html("").removeClass("error-found fa-warning success-found ").addClass("hidden");
	    	var fd = new FormData();
	        fd.append("file", $scope.files[0]);
			fd.append("fileName", $scope.files[0].name);
	        fd.append("merchId", $scope.merchId);
	        fd.append("instnId", $scope.instnId);
	        fd.append("token", $cookies['xtoken']);
	        fd.append("fmtUserId", $cookies['xfmt_user_id']);
	        fd.append("userId", $cookies['xuser_id']);
	        fd.append("eventId", $scope.eventId);
	        xhr = new XMLHttpRequest();
	        xhr.addEventListener("load", $scope.uploadComplete, false);
	        xhr.addEventListener("error", uploadFailed, false);
	        xhr.addEventListener("abort", uploadCanceled, false);
	        var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
	        xhr.open("POST", path+"/update/bulkupload");
	        $scope.progressVisible = true;
		    $scope.submitDisabled = true;
	        $scope.loading = true;
	        xhr.send(fd);
	    };		
	    $scope.uploadComplete = function(evt) {
	        /* This event is raised when the server send back a response */
	        $timeout(function(){
	            $scope.loading = false;
	            $scope.submitDisabled = false;
	        });
	    	if(xhr.status !== 200) {
	    		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Error occured, Possible Reasons: Uploaded file format,<br>Dulplicate record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found");
	    		return;
	    	}
	        console.log(evt.target.responseText);
			$scope.processDisabled = false;
	        var x = {};
	        if(typeof evt.target.responseText == "string") {
	        	x = JSON.parse(evt.target.responseText);
	        }else {
	        	x= evt.target.responseText;
	        }
	        resetFields();
	        if(x.resp_code=="0000"){
		        if(x.successCnt>0){
		        	$("#errorBox").html("<i class='fa fa-check'></i>"+" <span style='font-weight:500;font-size:1.4em'>" + x.successCnt + " out of " + x.recordCnt + " record(s) successfully uploaded"+". \n\
		        		To process them please navigate to process multiple payments section.</span>").removeClass("error-found fa-warning hidden").addClass("success-found ");
		        }else{
		        	$("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'> None of the records could be uploaded.</span>").removeClass("success-found  error-found hidden").addClass("error-found");
		        }
	        }else{
	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>"+x.resp_msg+"</span>").removeClass("success-found  hidden").addClass("error-found");	
	        }
	    };

	    function uploadFailed(evt) {
	    	resetFields();
	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found");
	    	console.log("There was an error attempting to upload the file.");
	    }

	    function uploadCanceled(evt) {
	        $timeout(function(){
	            $scope.progressVisible = false;
	            $scope.submitDisabled = false;
	        });
	        resetFields();
	        console.log("The upload has been canceled by the user or the browser dropped the connection.");
	    }
}]);