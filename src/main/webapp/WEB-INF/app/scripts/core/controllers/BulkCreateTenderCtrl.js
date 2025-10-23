angular.module('theme.demos.BulkCreateTenderCtrl', [])
.controller('BulkCreateTenderCtrl',['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout){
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
			$scope.eventFetching			= true;
			$scope.defaultTmp 				= true;
			var authData 					= new Object();
			authData.instn_id               = $cookies['xmerch_id'];
			console.log(JSON.stringify(authData));
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
		    $scope.loading = true;
			$http({
	   	        method : "POST",
	   	        url : path+"/bulkTmplt/fetch",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
				console.log(JSON.stringify(response));
				if(response.data.respCode == "7000") {
					if(response.data.tmplt_id!=null && response.data.tmplt_id!=""){
						$scope.eventId = response.data.tmplt_id;
						if($scope.eventId == "CP"){
							$scope.defaultTmp = true;
						}else{
							$scope.defaultTmp = false;
						}
					}else{
						$scope.eventId = "CP";
						$scope.defaultTmp = true;
					}
				}else{
					$scope.eventId = "CP";
					$scope.defaultTmp = true;
				}
	   	    	$timeout(function(){
		            $scope.loading = false;
		        });
	   	    	$scope.eventFetching			= false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
	   	    	$timeout(function(){
		            $scope.loading = false;
		        });
	   	    });
	    };


	$scope.processRecord = function(){
		var authData = new Object();
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.user_id                      = $cookies['xuser_id'];
		authData.deviceType                  = "7";
		//authData.developerId                 = $scope.proc_credits.developerId;
		authData.userCreditsLL               = parseFloat($scope.proc_credits.userCreditsLL);
		authData.userCreditsUL               = parseFloat($scope.proc_credits.userCreditsUL);
		//var dates                            = $("#date_range").html().replace(" to ",",").split(",");
	   	//authData.tranDateLL                  = dates[0] + " 00:00:00";
	   	//authData.tranDateUL                  = dates[1] + " 23:59:59";
	   	authData.addnlInfo                   = JSON.stringify({"store_name":$('#myStore :selected').text(), "store_id":$("#myStore").val()});
		console.log(JSON.stringify(authData));
		if($("#myStore").val() == "default" || $("#myStore").val() == null) {
			$("#errorBox").html(" <i class='fa fa-warning'></i><span style='font-weight:500;font-size:1.1em'>Please select valid store from top-right corner drop-down</span>").removeClass("success-found hidden").addClass("error-found");
			return;
		}
		$scope.processDisabled = true;
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/merchant/jobs/bulkCollectPay",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			console.log("pass1");
			console.log(JSON.stringify(response));
   	        if(response.data.responseCode == "0000") {
   	        	/*if(response.data.successRecords > 0 && response.data.invalidInvoice == 0) {
   	        		$("#errorBox").html("<i class='fa fa-check'></i> We've successfully processed "+ response.data.successRecords + " payment requests.").removeClass("error-found hidden").addClass("success-found");
   	        	}else if(response.data.successRecords > 0 && response.data.invalidInvoice > 0) {
   	        		$("#errorBox").html("<i class='fa fa-check'></i> We've successfully processed "+ response.data.successRecords + " payment requests.<br>Also " +
   	        				response.data.invalidInvoice+ " duplicate invoices found, we couldn't process them.").removeClass("error-found hidden").addClass("success-found");
   	        	}else if(response.data.successRecords == 0 && response.data.invalidInvoice > 0){
   	        		$("#errorBox").html("<i class='fa fa-warning'></i>No fresh invoices found.").removeClass("success-found hidden").addClass("error-found ");
   	        	}else {
   	        		$("#errorBox").html("<i class='fa fa-warning'></i>Sorry we couldn't find any record in our database to raise payment request.").removeClass("success-found hidden").addClass("error-found ");
   	        	}*/
   	        	if(response.data.totalRecords>0){
   	        		$("#errorBox").html("<i class='fa fa-check'></i>"+"We have started processing "+response.data.totalRecords+" records . Please check transaction reports pending tab for successfully raised requests and Failed multiple requests tab for failed requests.").removeClass("error-found  hidden").addClass("success-found ");
   	        	}else {
   	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Sorry we couldn't find any records to raise payment request.").removeClass("success-found  hidden").addClass("error-found ");
   	        	}
   	        }else {
   	        	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error.").removeClass("success-found hidden").addClass("error-found ");
   	        }
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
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
	        fd.append("eventId", "BTCP");
			fd.append("schemaName", "C");
			fd.append("status","N");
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
	        if(x.resp_code =="0000"){
	        	$("#errorBox").html("<i class='fa fa-check'></i> <span style='font-weight:500;font-size:1.4em'>" + x.successCnt + " out of " + x.recordCnt + " tender(s) successfully added").removeClass("error-found hidden").addClass("success-found");
	        }else{
	        	if(x.resp_msg=="Unknown Error"){
	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+"Tender id cannot be duplicate").removeClass("success-found  hidden").addClass("error-found ");
	        	}else{
	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+"Something is broken").removeClass("success-found  hidden").addClass("error-found ");
	        	}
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
