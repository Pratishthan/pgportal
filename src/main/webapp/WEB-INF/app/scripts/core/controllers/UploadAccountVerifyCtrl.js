angular.module('theme.demos.UploadAccountVerifyCtrl', [])
.controller('UploadAccountVerifyCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
	   'use strict';
	    var xhr;
	    $scope.submitDisabled = true;
		$scope.processDisabled = true;
	    $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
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
			$scope.loading = false;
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
			$("#errorBox").html("");
			$("#batchId").html("");
			xhr.open("POST", path+"/accounts/verify/upload/"+$scope.instnId);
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
	    		$("#errorBox").html("<i class='fa fa-warning'></i> Error occured, Possible Reasons: Uploaded file format,<br>Dulplicate record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found ");
	    		return;
	    	}
	        console.log(evt.target.responseText);
	        var r = JSON.parse(evt.target.responseText);
			if(r.resp_code=="7006"|r.resp_code=="7009"|r.resp_code=="2007"){
				$rootScope.session_expired();
			}
			$scope.processDisabled = false;
	        var x = {};
	        if(typeof evt.target.responseText == "string") {
	        	x = JSON.parse(evt.target.responseText);
	        }else {
	        	x= evt.target.responseText;
	        }
			$("#batchId").html("<span style='font-weight:500;font-size:1.4em'>"+"Your Batch ID : "+x.request_id+"</span>").removeClass(" error-found  hidden").addClass("success-found");
	        if(x.resp_code =="7000" || x.resp_code =="7406"|| x.resp_code =="7436"){
				if(x.resp_msg=="No records processed sucessfully"){
					$("#errorBox").html("<i class='fa fa-warning'></i>"+x.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				}else{
					$("#errorBox").html("<i class='fa fa-check'></i> <span style='font-weight:500;font-size:1.4em'>" + x.success_count + " out of " + x.record_count + " record(s) successfully uploaded.").removeClass("error-found hidden").addClass("success-found");
				}
	        }else{
	        	$("#errorBox").html("<i class='fa fa-warning'></i>"+x.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
	    		return;
	        }
	    };

	    function uploadFailed(evt) {
	    	$rootScope.session_expired();
	    	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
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