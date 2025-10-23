angular.module('theme.demos.BulkPartyController', [])
    .controller('BulkPartyController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {

        var inst = $cookies['xinstn_id'];
        $scope.submitDisabled = true;
        $scope.init = function() {
        	var merchant_id = $cookies['master_instn'];
        	$scope.merchant_id = merchant_id;
            var url = window.location.href;
            console.log(url);
            $scope.type = getParameterByName("type", url);
            if (isEmpty($scope.type)) {
                $scope.type = "A";
            }
            $scope.redirect_url = "#/BRLlisitngAndVerProc?evt_id=BOU&menuName=Bulk_Party_upload_Status";
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.statelist = Object.create(null);
            $scope.statelist.id = $cookies['master_instn'];
   		 $scope.statelist.instn_id = $cookies['master_instn'];
            $scope.statelist.refType="";
            $http({
    			method: "POST",
    			url: path + "/reftype/list",
    			data: JSON.stringify($scope.statelist),
    			dataType: 'json'
    		}).then(function mySucces(response) {
    			console.log(JSON.stringify(response));
           	$scope.loading = false;
           	var arr = [];
               $scope.arr_listx = [];
   			if(response.data.resp_code == "7000") {
   				console.log("respose data"+JSON.stringify(response));
   				$scope.arr_listx = response.data.requests;
            console.log($scope.arr_listx);
   			}
   		}, function myError(response) {
               $timeout(function() {
               	$scope.loading = false;
               }, 1000);
           });
        };
        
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
        
        $scope.reloadCtrlr = function() {
            $("#errorBox").html(" ");
            $route.reload();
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

        $scope.uploadFile = function() {
   
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("fileName", $scope.files[0].name);
            fd.append("merchant_id",$scope.merchant_id );
            console.log("request:"+console.log(JSON.stringify(fd)));
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            xhr.open("POST", path + "/bulk/party");
            $scope.submitDisabled = true;
            $scope.B_loading = true;
            $("#B_errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            xhr.send(fd);
        };
        
   	 $scope.displaydialog = function() {
		 $(".ui-autocomplete").css('z-index', '2147483647');
         $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
         $scope.pay_disable_flag = false;
         $scope.update_data_flag = 0;
     };

        $scope.uploadComplete = function(evt) {
            /* This event is raised when the server send back a response */
            if (xhr.status !== 200) {
                $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Error occured, Possible Reasons: Uploaded file format,<br>Duplicate  record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log(evt.target.responseText);
            var r = JSON.parse(evt.target.responseText);
            if (r.resp_code == "7006" | r.resp_code == "7009" | r.resp_code == "2007") {
                $rootScope.session_expired();
            }
            var response_data = {};
            if (typeof evt.target.responseText == "string") {
                response_data = JSON.parse(evt.target.responseText);
            } else {
                response_data = evt.target.responseText;
            }
            reset_bulk();
            $scope.submitDisabled = true;
            if (response_data.resp_code == "0000") {
                $("#B_errorBox").html("<i class='fa fa-check'></i>" + response_data.resp_msg + ". Use batch no :" +
                    response_data.request_id + " for any queries. <a href='" + $scope.redirect_url + "'> Click  here </a>" +
                    " to check status").removeClass("error-found  hidden").addClass("success-found ");
            } else if (response_data.resp_code == "7000") {
                $("#B_errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully for " +
                    response_data.record_count + " record(s). Use batch no :" +
                    response_data.request_id + " for any queries. <a href='" + $scope.redirect_url + "'> Click  here </a>" +
                    " to check status").removeClass("error-found  hidden").addClass("success-found ");
            } else if (response_data.resp_code == "7436") {
                $("#B_errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully with " +
                    response_data.success_count + " success record(s) and " +
                    response_data.error_count +
                    "record(s) have failed. Use batch no :" +
                    response_data.request_id + " for any queries. <a href='" + $scope.redirect_url + "'>Click here </a>" +
                    " to check status").removeClass("error-found  hidden").addClass("success-found ");
            } else if (response_data.resp_code == "7406" && response_data.requests.length == 1) {
                $("#B_errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the " +
                    "following error :" + response_data.requests[0].resp_msg + ". Use batch no :" + response_data.request_id +
                    " for any queries. <a href='" + $scope.redirect_url + "'> Click  here </a>" +
                    " to download file").removeClass("success-found  hidden").addClass("error-found ");
            } else {
                if (response_data.requests.length > 1) {
                    var err_msg = response_data.requests[0].resp_msg;
                    var same_error = true;
                    /*if(response_data.requests.length<200)*/
                    for (var i = 0; i < response_data.requests.length; i++) {
                        if (err_msg != response_data.requests[i].resp_msg) {
                            same_error = false;
                            break;
                        }
                    }
                    if (same_error) {
                        $("#B_errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the following error :" +
                            err_msg + ". Use batch no :" + response_data.request_id +
                            " for any queries. <a href='" + $scope.redirect_url + "'> Click here </a>" +
                            " to download file").removeClass("success-found  hidden").addClass("error-found ");
                    } else {
                        $("#B_errorBox").html("<i class='fa fa-warning'></i> Upload failed with multiple" +
                            " reasons. Use batch no :" + response_data.request_id +
                            " . <a href='" + $scope.redirect_url + "'> Click here </a>" +
                            " to download file").removeClass("success-found  hidden").addClass("error-found");
                    }
                    /*}else{
	    				$("#B_errorBox").html("<i class='fa fa-warning'></i> All records validation failed. With the following reference "+response_data.request_id
							+" . <a href='"+$scope.redirect_url+"'>Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found ");
	    			}*/
                } else {
                    $("#B_errorBox").html("<i class='fa fa-warning'></i>" + response_data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.submitDisabled = false;
            }
            $timeout(function() {
                $scope.B_loading = false;
            });

        };

        function uploadFailed(evt) {
            $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
            console.log("There was an error in response. Please check the sattus after a while to see if the file is uploaded or no.");
            $scope.submitDisabled = false;
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                $scope.B_loading = false;
                $scope.submitDisabled = false;
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }


    }]);