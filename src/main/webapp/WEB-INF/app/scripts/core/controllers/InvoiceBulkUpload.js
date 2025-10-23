
angular.module('theme.demos.Inv_bulk', [])
.controller('Inv_bulk_upload', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.processDisabled = false;
	$scope.eventId = "IBU";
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
	    	$("#errorBox").html("").removeClass("error-found success-found ").addClass("hidden");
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
    	var fd = new FormData();
    	fd.append("InstnId", $cookies['xinstn_id']);
    	fd.append("userId", $cookies['xuser_id']);
    	fd.append("fmtUserId", $cookies['xfmt_user_id']);
    	fd.append("deviceId", "7");
    	fd.append("deviceType", "7");
    	fd.append("token", $cookies['xtoken']);
    	fd.append("fileName", $scope.files[0].name);
    	fd.append("file", $scope.files[0]);
        fd.append("eventId", $scope.eventId);
        console.log(fd);
/*        for (var pair of fd.entries()) {
            console.log(pair[0]+ ', ' + pair[1]); 
        }*/
        xhr = new XMLHttpRequest();
        xhr.addEventListener("load", $scope.uploadComplete, false);
        xhr.addEventListener("error", uploadFailed, false);
        xhr.addEventListener("abort", uploadCanceled, false);
        var invoice_war = fetchInv_url();
        xhr.open("POST", invoice_war+"/bulkupload");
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
    		$("#errorBox").html("<i class='fa fa-warning'></i>"+"Error occured, In uploading the file please try after sometime").removeClass("success-found hidden").addClass("error-found");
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
        if(x.responseCode==5000){
        	$("#errorBox").html("<i class='fa fa-check'></i>"+"Succefully uuploaded the file check the bulk upload status to check the status of the process").removeClass("error-found hidden").addClass("success-found");
        }else{
        	$("#errorBox").html("<i class='fa fa-warning'></i>"+x.responseMsg).removeClass("success-found hidden").addClass("error-found");
        };
    };

    function uploadFailed(evt) {
    	resetFields();
    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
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