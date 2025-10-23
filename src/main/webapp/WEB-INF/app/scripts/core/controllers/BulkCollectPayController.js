angular.module('theme.demos.BulkCollectPay', [])
    .controller('BulkCollectPayController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {

        var inst = $cookies['xinstn_id'];

        $scope.submitDisabled = true;
        $scope.init = function() {
        	
            var url = window.location.href;
            console.log(url);
            $scope.type = getParameterByName("type", url);
            if (isEmpty($scope.type)) {
                $scope.type = "A";
            }
            $scope.redirect_url = "#/BRLlisitngAndVerProc?evt_id=BCP&menuName=Bulk_upload_Status";
            if($rootScope.p_instnClass == "04"){
            	$scope.merchant_id_name_list = [];
            	$scope.subMerchs();
            }
        };

       $scope.subMerchs = function(){ 
    	   $http({
	            method: "POST",
	            url: '/' + window.location.pathname.split('/')[1] + "/merchant/info",
	            data: JSON.stringify({
	                "searchType": "A"
	            }),
	            dataType: 'json'
	        }).then(function mySucces(response) {
	            console.log("Reqest successfull" + JSON.stringify(response));
	            if (response.data.respCode == "0000") {
	                for (var i = 0; i < response.data.id_and_name.length; i++) {
	                    var str = response.data.id_and_name[i];
	                    $scope.merchant_id_name_list.push({
	                        "id": str.split(",")[0],
	                        "value": str.substr(str.indexOf(",") + 1) + " " + str.split(",")[0]
	                    });
	                }
	                console.log("merchant list fetched succesfully" + $scope.merchant_id_name_list);
	            }
	        }, function myError(response) {
	            console.log("Reqest failed" + JSON.stringify(response));
	        });
       }
        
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
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_name_opr);
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX,
            "minLength": 2
        });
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
        	var merchant_id_entered="";
        	if($rootScope.p_instnClass == "01"){
				   var merch_id = $('#auto').val();
				   merchant_id_entered  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
				   if(isEmpty(merchant_id_entered)){
					   $("#B_errorBox").html("<i class='fa fa-warning'></i>" + "Please enter a merchant id").removeClass("success-found  hidden").addClass("error-found ");
					   return;
				   }
        	} else if($rootScope.p_instnClass == "04"){
        		if(isEmpty($scope.merchant_id_agg)){
        			$("#B_errorBox").html("<i class='fa fa-warning'></i>" + "Please select a merchant id").removeClass("success-found  hidden").addClass("error-found ");
        			return;
        		}else{
        			merchant_id_entered = $scope.merchant_id_name_list[$("#merchant_id_agg").val()].id;
        		}
        	}
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("fileName", $scope.files[0].name);
            fd.append("merchant_id", merchant_id_entered);
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            xhr.open("POST", path + "/bulk/collect/pay");
            $scope.submitDisabled = true;
            $scope.B_loading = true;
            $("#B_errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            xhr.send(fd);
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