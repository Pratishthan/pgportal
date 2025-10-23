
angular.module('theme.demos.bulk_tran_credit_upload', [])
.controller('BulkTranCreditUploadController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout,$route) {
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
	    	var url = window.location.href;
            console.log(url);
            $scope.evt_id = getParameterByName("evt_id", url);
            if(isEmpty($scope.evt_id)){
            	$scope.evt_id = "C"
            }
		};
		$scope.reset = reset_bulk;

        function reset_bulk() {
            angular.forEach(
                angular.element("input[type='file']"),
                function(inputElem) {
                    angular.element(inputElem).val(null);
                });
            document.getElementById("upload-file-info").innerHTML = "";
            $scope.submitDisabled = true;
        }

	$scope.reloadCtrlr = function(){
		$("#errorBox").html(" ");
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
		    if($scope.evt_id =="R"){
		    	xhr.open("POST", path+"/subsidy/limits/reset/BAGRI");
		    }else{
	        	xhr.open("POST", path+"/subsidy/credits/BAGRI");
	        }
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
	        var response_data = {};
	        if(typeof evt.target.responseText == "string") {
	        	response_data = JSON.parse(evt.target.responseText);
	        }else {
	        	response_data = evt.target.responseText;
	        }
			reset_bulk();
	        $scope.submitDisabled = true;
			if (response_data.resp_code == "7000") {
            	$("#errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully for " + response_data.record_count + " record(s). Use the following reference "+response_data.request_id+" for queries or getting approved").removeClass("error-found  hidden").addClass("success-found ");
            }else if(response_data.resp_code == "7436") {
            	$("#errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully with " 
					+ response_data.success_count + " success record(s) and "+ response_data.error_count +"record(s) have failed. Use the following reference "+response_data.request_id+" for queries or getting approved").removeClass("error-found  hidden").addClass("success-found ");
			}else if(response_data.resp_code == "7406" && response_data.requests.length==1){
				$("#errorBox").html("<i class='fa fa-warning'></i>" + response_data.requests[0].resp_msg).removeClass("success-found  hidden").addClass("error-found ");
			}else{
                $("#errorBox").html("<i class='fa fa-warning'></i>" + response_data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                $scope.submitDisabled = false;
                return;
            }
          };

	    function uploadFailed(evt) {
	    	$rootScope.session_expired();
	    	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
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