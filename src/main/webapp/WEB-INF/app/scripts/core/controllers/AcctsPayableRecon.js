
angular.module('theme.demos.accts_payable_recon_upd', [])
    .controller('AcctsPayableRecon', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {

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
        $scope.init = function() {};


        $scope.uploadFile = function() {
			 if (isEmpty($scope.event_id)) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + "Please select a bank").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            $("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("fileName", $scope.files[0].name);
            fd.append("merchId", $scope.merchId);
            fd.append("instnId", $scope.instnId);
            fd.append("token", $cookies['xtoken']);
            fd.append("fmtUserId", $cookies['xfmt_user_id']);
            fd.append("userId", $cookies['xuser_id']);
            fd.append("eventId", $scope.event_id);
            fd.append("reqType", "N");
            fd.append("schemaName", "C");
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
           	xhr.open("POST", path + "/acctspayable/recon/modify/"+$scope.event_id);
            $scope.progressVisible = true;
            $scope.submitDisabled = true;
            $scope.loading = true;
            xhr.send(fd);
        };
        $scope.uploadComplete = function(evt) {
            $("#errorBox").html("").removeClass("success-found error-found").addClass("hidden");
            /* This event is raised when the server send back a response */
            $timeout(function() {
                $scope.loading = false;
                $scope.submitDisabled = false;
            });
            if (xhr.status !== 200) {
                $("#errorBox").html("<i class='fa fa-warning'></i> Error occured, Possible Reasons: Uploaded file format,<br>Dulplicate record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log(evt.target.responseText);
            var response_data = {};
            if (typeof evt.target.responseText == "string") {
            	response_data = JSON.parse(evt.target.responseText);
            } else {
            	response_data = evt.target.responseText;
            }
            if (response_data.resp_code == "7006" | response_data.resp_code == "7009" | response_data.resp_code == "2007") {
                $rootScope.session_expired();
            }
            
            if (response_data.resp_code == "7000") {
            	$("#errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully for " + response_data.record_count + " record(s). Use the following reference "+response_data.request_id+" for queries.").removeClass("error-found  hidden").addClass("success-found ");
            }else if(response_data.resp_code == "7436") {
            	$("#errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully and started processing for " 
					+ response_data.success_count + " record(s)."+ response_data.error_count +" record(s) failed .Use the following reference "+response_data.request_id+" for queries.").removeClass("error-found  hidden").addClass("success-found ");
			}else {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + "File upload failed").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
        };

        function uploadFailed(evt) {
            $rootScope.session_expired();
            $("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
            console.log("There was an error attempting to upload the file.");
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                $scope.progressVisible = false;
                $scope.submitDisabled = false;
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }
    }]);