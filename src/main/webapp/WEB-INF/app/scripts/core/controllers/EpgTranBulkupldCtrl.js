angular.module('theme.demos.epg_tran_bulk_upld', [])
    .controller('EpgTranBulkupldCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {

        var xhr;
        $scope.submitDisabled = true;
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $scope.epg_id_list = ["AXIS", "CCAVENUE", "fpupi","kotak", "PAYU", "RAZORPAY", "TEST_PUSH"]
        $scope.disable = true;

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
                console.log($scope.files[0].name);
            });
            $scope.getUpldFileInfo($scope.files[0].name);
        };
        $scope.init = function() {
            $("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
            $scope.required =true;
            $scope.redirect_url = "#/BRLlisitngAndVerProc?evt_id=BRU&entity_id=Y&mc=N&menuName=EPG_Tran_Upld_Status";
            $timeout(function() {
                var settlementDate = $rootScope.formatDate(new Date(), "dd/MM/yyyy");
                console.log("due_date11 " + settlementDate);
                $('#settlementDate').val(settlementDate)
            }, 50);

        };
        $scope.fileCheck = function() {
            if ($scope.event_id == null || $scope.event_id == undefined || $scope.event_id == "") {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + "Please select the EPG type").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            $("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");

            $scope.uploadFile();
        };
        $scope.getTranDate = function() {
        	$scope.required =true;
        	$("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
            console.log($scope.event_id);
            var authData = Object.create(null);
            authData.event_id = $scope.event_id;
            if($scope.event_id=='kotak'){
            	$scope.required =false;
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/lastupload/trandate",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("response data is :" + JSON.stringify(response.data));
                if (response.data.resp_code == '0000') {
                    $scope.tran_date = response.data.last_tran_upload_date;
                } else if (response.data.resp_code == '09') {
                    console.log("Date response Recieved as null");
                    $scope.tran_date = "No Records are Uploaded till Date";
                } 
            }, function myError(response) {
                console.log("ERROR");
            });
           
        };
      $scope.getUpldFileInfo = function(file_name){
    	  if($scope.event_id=='kotak'){
         	 var obj = Object.create(null);
         	 obj.merchant_id = $scope.event_id;
         	 obj.file_name = file_name;
         	var arr = window.location.pathname.split('/');
             var path = '/' + arr[1];
             $http({
                 method: "POST",
                 url: path + "/upload/file/info/qry",
                 data: JSON.stringify(obj),
                 dataType: 'json'
             }).then(function mySucces(response) {
                 console.log("response data is :" + JSON.stringify(response.data));
                 if (response.data.resp_code == '7000') {
                     $scope.param_info = response.data.param_info;
                     $scope.params = JSON.parse(response.data.param_info);
                     console.log("params"+$scope.params.dr_cr_ind);
                 } else {
                 	
                 }                    
             }, function myError(response) {
                 console.log("ERROR");
             });
         	
         } 
      }
        $scope.uploadFile = function() {
        	
            var settlementDate = $('#settlementDate').data('daterangepicker').startDate.format('YYYY-MM-DD HH:mm:ss');
            console.log("SDate" + settlementDate);
            if($scope.required == true){
            	settlementDate="";
            }
            $("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("settlement_date", settlementDate);
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            if($scope.event_id=="kotak"&&$scope.params.dr_cr_ind=='D'){
            	 xhr.open("POST", path + "/payments/recon/add/" + "kotak_rev");
            }else{
            xhr.open("POST", path + "/payments/recon/add/" + $scope.event_id);
            }
            $scope.submitDisabled = true;
            $scope.loading = true;
            xhr.send(fd);
        };
        $scope.uploadComplete = function(evt) {
            //$("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
            /* This event is raised when the server send back a response */
            $timeout(function() {
                $scope.loading = false;
                $scope.submitDisabled = false;
            });
            console.log(evt.target.responseText);
            var response_data = {};
            if (typeof evt.target.responseText == "string") {
                response_data = JSON.parse(evt.target.responseText);
            } else {
                response_data = evt.target.responseText;
            }
            if (response_data.resp_code == "0000") {
                $("#errorBox").html("<i class='fa fa-check'></i>" + response_data.resp_msg + ". Use batch no :" +
                    response_data.request_id + " for any queries. <a href='" + $scope.redirect_url + "'> Click  here </a>" +
                    " to check status").removeClass("error-found  hidden").addClass("success-found ");
            } else if (response_data.resp_code == "7000") {
                $("#errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully for " +
                    response_data.record_count + " record(s). Use batch no :" +
                    response_data.request_id + " for any queries. <a href='" + $scope.redirect_url + "'> Click  here </a>" +
                    " to check status").removeClass("error-found  hidden").addClass("success-found ");
            } else if (response_data.resp_code == "7235") {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + response_data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
            } else if (response_data.resp_code == "7436") {
                $("#errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully with " +
                    response_data.success_count + " success record(s) and " +
                    response_data.error_count +
                    "record(s) have failed. Use batch no :" +
                    response_data.request_id + " for any queries. <a href='" + $scope.redirect_url + "'>Click here </a>" +
                    " to check status").removeClass("error-found  hidden").addClass("success-found ");
            } else if (response_data.resp_code == "7406" && response_data.requests.length == 1) {
                $("#errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the " +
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
                        $("#errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the following error :" +
                            err_msg + ". Use batch no :" + response_data.request_id +
                            " for any queries. <a href='" + $scope.redirect_url + "'> Click here </a>" +
                            " to download file").removeClass("success-found  hidden").addClass("error-found ");
                    } else {
                        $("#errorBox").html("<i class='fa fa-warning'></i> Upload failed with multiple" +
                            " reasons. Use batch no :" + response_data.request_id +
                            " . <a href='" + $scope.redirect_url + "'> Click here </a>" +
                            " to download file").removeClass("success-found  hidden").addClass("error-found");
                    }
                    /*}else{
	    				$("#errorBox").html("<i class='fa fa-warning'></i> All records validation failed. With the following reference "+response_data.request_id
							+" . <a href='"+$scope.redirect_url+"'>Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found ");
	    			}*/
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response_data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
            }
        };

        function uploadFailed(evt) {
            $rootScope.session_expired();
            $("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
            console.log("There was an error attempting to upload the file.");
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                $scope.submitDisabled = false;
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }
        $(function() {
            $('#settlementDate').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    maxDate: new Date(),
                    startDate: new Date()
                },
                function(start, end, label) {

                });
        });
    }]);