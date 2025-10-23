
angular.module('theme.demos.merimg_upload', [])
.controller('MerImgUploadController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {
	   'use strict';

	    var xhr;
	    $scope.submitDisabled = true;
		$scope.processDisabled = true;
	    $("#errorBox").html(" ").addClass("success-found").removeClass("error-found");
	   	$scope.loading = false;
	   	$scope.merchId = $cookies['xinstn_id'];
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
	    	$scope.proc_credits = {
	    			eventKey:"",
	    			tranDateLL:"",
	    			tranDateUL:"",
	    			eventType:"",
	    			developerId:"",
	    			userCreditsLL:"0",
	    			userCreditsUL:"9999999",
	    			referType:""
	    	};
	    };

	    $scope.uploadFile = function() {
	    	$("#errorBox").html(" ");
	    	var fd = new FormData();
	        fd.append("file", $scope.files[0]);
			fd.append("fileName", $scope.files[0].name);
	        fd.append("merchantId", $scope.merchId);
	        fd.append("instn_id", $scope.instnId);
	        fd.append("token", $cookies['xtoken']);
	        fd.append("fmt_user_id", $cookies['xfmt_user_id']);
	        fd.append("user_id", $cookies['xuser_id']);
	        fd.append("eventId", $scope.eventId);
	        xhr = new XMLHttpRequest();
	        xhr.addEventListener("load", $scope.uploadComplete, false);
	        xhr.addEventListener("error", uploadFailed, false);
	        xhr.addEventListener("abort", uploadCanceled, false);
	        var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
	        xhr.open("POST", path+"/uploadMerImg");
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
	    		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Error occured, Possible Reasons: Uploaded file format,<br>Dulplicate record(s)  or internet connection").removeClass("success-found hidden").addClass("error-found");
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
	        if(x.respCode ==  "7000"){
	        		$("#errorBox").html("<i class='fa fa-check'></i>"+x.respMsg).removeClass("error-found hidden").addClass("success-found ");
	        }else{
	        	$("#errorBox").html("<i class='fa fa-warning'></i>"+x.respMsg).removeClass("success-found hidden").addClass("error-found ");
	        }
	    };

	    function uploadFailed(evt) {
	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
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