
angular.module('theme.demos.funds_tran_bulk_upld', [])
.controller('FundsTranBulkupldCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {

	    var xhr;
	    $scope.submitDisabled = true;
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
	      $scope.submitDisabled = false;
	      });
	    };
	    $scope.init = function(){
			$scope.defaultTmp 				= true;
			$scope.getBal();
	    };

	    $scope.getBal = function() {
        	$("#errorBox").html("").addClass("hidden");
            var getBalData 			= Object.create(null);
            console.log("upsert form input data"+JSON.stringify(getBalData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/funds/transfer/balance",
                data: JSON.stringify(getBalData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "0000") {
    				$scope.walBal = get_formatted_data(response.data.balance, AMOUNT, FUNC_GET_AMT);
    			}else{
    				$scope.walBal = get_formatted_data(0.0, AMOUNT, FUNC_GET_AMT);
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        };

        $scope.OTPReq = function(reqType){
			console.log(1);
        	 $timeout(function() {
             	$scope.resendBlocked = false;
             }, 60000);
        	$scope.resendBlocked 	= true;
        	$("#M_errorBox").html("").addClass("hidden");
        	var authData 			= Object.create(null);
            authData.txn_type 		= reqType;
            authData.otp	 		= $scope.bulk_upld_data.otp;
            authData.entity_type 	= "MV";
            authData.field_2 		= "CO";
            authData.template_id	= "CO";
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/otp/process",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.M_loading = false;
    			if(response.data.resp_code == "0000") {
    				if(response.data.txn_type == 'G'){
    					$("#M_errorBox").html(get_formatted_data("please enter the otp sent to the registered mobile number",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				}else if (response.data.txn_type == 'R'){
    					$("#M_errorBox").html(get_formatted_data("SMS resent to the registered mobile number",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				}else if (response.data.txn_type == 'V'){
    					$scope.requested        = true;
    					$("#close_mdl").click();
    					$scope.processRecords();
    				}
    			}else if(response.data.resp_code == "1405"){
    				$("#M_errorBox").html(get_formatted_data("Invalid OTP. Please enter the right OTP",MESSAGE,'',FAILURE)).removeClass("hidden");	
    			}else{
    				$("#M_errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    				if (response.data.txn_type != 'V'){
						 $scope.resendBlocked = false;
					 }
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }

	    $scope.fileCheck = function(){
			$("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
			var authData 					= new Object();
			authData.fileName               = $scope.files[0].name;
			authData.eventId               	= "FTB";
			console.log(JSON.stringify(authData));
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
		    $scope.loading = true;
			$http({
	   	        method : "POST",
	   	        url : path+"/exclarchvdata/fetch",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
				$scope.loading		 = false;
				console.log(JSON.stringify(response));
				if(response.data.resp_code == "7000") {
					$("#warn").click();
				}else if(response.data.resp_code == "7340") {
					$scope.uploadFile();
				}else {
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				}
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
	   	    	$timeout(function(){
		            $scope.loading = false;
		        });
	   	    });
	    }

	$scope.processRecords = function(){
		$("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
		var authData 			= new Object();
		authData.serNo		    = $scope.bulk_upld_data.serNo;
		authData.eventId        = "FTB";
		authData.proc_id        = "funds_tran";
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/bulkreq/process",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			console.log("pass1");
			console.log(JSON.stringify(response));
   	        if(response.data.resp_code == "7000") {
   	        	if(response.data.totalRecords>0){
   	        		$("#errorBox").html("<i class='fa fa-check'></i>"+"We have started processing "+response.data.totalRecords+" records . Please check transaction enquiry for status").removeClass("error-found  hidden").addClass("success-found ");
   	        	}else {
   	        		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Sorry we couldn't find any records to transfer .").removeClass("success-found  hidden").addClass("error-found ");
   	        	}
   	        } else {
   	        	$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found hidden").addClass("error-found ");
   	        }
   	        $timeout(function(){
	            $scope.loading = false;
	        });
   	        $timeout(function(){
   	        	$("#close_mdl").click();
	        },60000);
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
	};
	

	    $scope.uploadFile = function() {
	    	$("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
	    	var fd = new FormData();
	        fd.append("file", $scope.files[0]);
			fd.append("fileName", $scope.files[0].name);
	        fd.append("merchId", $scope.merchId);
	        fd.append("instnId", $scope.instnId);
	        fd.append("token", $cookies['xtoken']);
	        fd.append("fmtUserId", $cookies['xfmt_user_id']);
	        fd.append("userId", $cookies['xuser_id']);
	        fd.append("eventId", "FTB");
	        fd.append("reqType", "N");
	        fd.append("insertType", "N");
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
	    	$("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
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
	        var x = {};
	        if(typeof evt.target.responseText == "string") {
	        	x = JSON.parse(evt.target.responseText);
	        }else {
	        	x= evt.target.responseText;
	        }
	        if(x.resp_code =="0000"){
				if(x.successCnt >0){
					$scope.bulk_upld_data 				= {};
					$scope.bulk_upld_data.file_name 	= x.fileName;
					$scope.bulk_upld_data.total_records	= x.recordCnt;
					$scope.bulk_upld_data.succ_records 	= x.successCnt;
					$scope.bulk_upld_data.fail_records 	= x.errorCnt;
					$scope.bulk_upld_data.serNo 		= x.sequence;
					$("#otp").click();
					$scope.OTPReq('G');
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i> All record(s) uploaded are invalid").removeClass("success-found  hidden").addClass("error-found ");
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