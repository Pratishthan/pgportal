
angular.module('theme.demos.payout_detail', [])
.controller('payoutDetailsController', ['$scope','$rootScope', '$theme', '$http', '$cookies', '$timeout', function($scope, $rootScope, $theme, $http, $cookies, $timeout) {
	   'use strict';
	    var xhr;
	    $scope.submitDisabled = true;
	   	$scope.loading = false;
	   	$("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
	   	$scope.merchId = $cookies['xmerch_id'];
	   	$scope.instnId = $cookies['xinstn_id'];
	   	$scope.eventId = "PAY_DE";
	   	var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	   	$scope.projectName = path;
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
		$scope.SearchMerchant = function(){
		$rootScope.SearchMerchant($('#auto').val());
	   };
	   $('#auto').autocomplete({'source':
		$rootScope.dataX
		});
	    
	    $scope.formSubmission_download  = function(){
			var merch_id = $('#auto').val();
			$scope.Merchant_Id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
	    	$scope.instnid_form         	 =  $scope.instnId;
	    	$scope.userid_form          	 =  $cookies['xuser_id'];
	    	$scope.deviceid_form             =  $cookies['xdevice_id'];
	    	$scope.fmtuserid_form            =  $cookies['xfmt_user_id'];
	    	$scope.devicetype_form           =  "7";
	    	$scope.token_form                =  $cookies['xtoken'];
	    	$timeout(function(){
	    		document.getElementById("payout_download_form").submit();
	    	});
	    	$timeout(function(){
	    		resetallfields();
	    	},2000);

		};
		
	    $scope.reset= function(){
	    	resetFields();
	    	$("#errorBox").html(x.respMsg).removeClass("error-found ").addClass("hidden");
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
	        fd.append("file", $scope.files[0]);
	        fd.append("fileName", $scope.files[0].name);
	    	var merch_id = $('#auto').val();
			$scope.merchId  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
	        fd.append("merchantId", $scope.merchId);
	        fd.append("instn_id", $scope.instnId);
	        fd.append("token", $cookies['xtoken']);
	        fd.append("fmt_user_id", $cookies['xfmt_user_id']);
	        fd.append("user_id", $cookies['xuser_id']);
	    	xhr = new XMLHttpRequest();
	        xhr.addEventListener("load", $scope.uploadComplete, false);
	        xhr.addEventListener("error", uploadFailed, false);
	        xhr.addEventListener("abort", uploadCanceled, false);
	        var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
	        xhr.open("POST", path+"/upload/payoutDetailCalculated");
		    $scope.progressVisible = true;
		    $scope.submitDisabled = true;
	        $scope.loading = true;
	        $("#errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
	        xhr.send(fd);
	    };

	    $scope.uploadComplete = function(evt) {
	        /* This event is raised when the server send back a response */
	        $timeout(function(){
	        	resetFields();
	        });
	    	if(xhr.status !== 200) {
	    		$("#errorBox").html("<i class='fa fa-warning'></i>"+" Error occured, Possible Reasons: Uploaded file format or internet connection").removeClass("success-found  hidden").addClass("error-found ");
	    		return;
	    	}
	        console.log(evt.target.responseText);
	        var x = {};
	        if(typeof evt.target.responseText == "string") {
	        	x = JSON.parse(evt.target.responseText);
	        }else {
	        	x= evt.target.responseText;
	        } 
	        
	        if(x.respCode ==  "7000"){
	        	$("#errorBox").html("<i class='fa fa-check'></i>"+x.respMsg).removeClass("error-found  hidden").addClass("success-found ");
	        }else{
	        	$("#errorBox").html("<i class='fa fa-warning'></i>"+x.respMsg).removeClass("success-found  hidden").addClass("error-found ");
	        }
	    };
       
	    function uploadFailed(evt) {
	    	 $timeout(function(){
		        	resetFields();
		        });
	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	    	console.log("There was an error attempting to upload the file.");
	    }

	    function uploadCanceled(evt) {
	    	 $timeout(function(){
		        	resetFields();
		        });
	        console.log("The upload has been canceled by the user or the browser dropped the connection.");
	    }
	    
	    $(function() {

		    function cb(start, end) {
		        $('#reportrange span').html(start.format('DD-MMM-YYYY') + ' to ' + end.format('DD-MMM-YYYY'));
		        $timeout(function(){
		        	$scope.submit_from_date = start.format('DD-MM-YYYY')+" 00:00:00";
		        	$scope.submit_to_date = end.format('DD-MM-YYYY')+" 23:59:59";
		        });
		    }
		    cb(moment().subtract(0, 'days'), moment());

		    $('#reportrange').daterangepicker({
		        ranges: {
		           'Today'		  : [moment(), moment()],
		           'Tomorrow'	  : [moment().add(1, 'days'), moment().add(1, 'days')],
		           'Next 7 Days'  : [ moment(),moment().add(6, 'days')],
		           'Next 30 Days' : [moment(),moment().add(29, 'days')],
		           'This Month'   : [moment().startOf('month'), moment().endOf('month')]
		        }
		    }, cb);

		});
}]);