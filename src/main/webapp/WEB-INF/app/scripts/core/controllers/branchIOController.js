
angular.module('theme.demos.branch_io', [])
.controller('BranchIOController', ['$scope', '$theme', '$http', '$cookies', '$timeout', function($scope, $theme, $http, $cookies, $timeout) {
	   'use strict';

	    var xhr;
	    $scope.submitDisabled = true;
	   	$scope.loading = false;
	   	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	   	$scope.merchId = $cookies['xmerch_id'];
	   	$scope.instnId = $cookies['xinstn_id'];
	   	$scope.eventId = "B_IO";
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

	    $scope.uploadFile = function() {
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
	        xhr.open("POST", path+"/bulkupload");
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
	    		$("#errorBox").html("<i class='fa fa-warning'></i> Error occured, Possible Reasons: Uploaded file format, Dulplicate record(s).").removeClass("success-found hidden").addClass("error-found");
	    		return;
	    	}
	        console.log(evt.target.responseText);
	        var x = {};
	        if(typeof evt.target.responseText == "string") {
	        	x = JSON.parse(evt.target.responseText);
	        }else {
	        	x= evt.target.responseText;
	        }
	        $("#errorBox").html("<i class='fa fa-check'></i>"+x.successCnt + " records successfully processed out of " + x.recordCnt+"\n\
	        		Please navigate to process credits section for processing uploaded records").removeClass("error-found hidden").addClass("success-found");
	    };

	    function uploadFailed(evt) {
	    	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
	    	console.log("There was an error attempting to upload the file.");
	    }

	    function uploadCanceled(evt) {
	        $timeout(function(){
	            $scope.progressVisible = false;
	            $scope.submitDisabled = false;
	        });
	        console.log("The upload has been canceled by the user or the browser dropped the connection.");
	    }
}]);