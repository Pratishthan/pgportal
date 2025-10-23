angular.module('theme.demos.userCreation', ['datatables'])
    .controller('userCreationController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        var inst = $cookies['xinstn_id'];

        $scope.Form_Data = [];
        $scope.addForm_Data_modal = addForm_Data_modal;
        $scope.submitDisabled = true;
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($('#auto').val());
        };
        $scope.userRoles = [{
                "key": "O",
                "value": "Operator"
            },
            {
                "key": "S",
                "value": "Supervisor"
            },
            {
                "key": "A",
                "value": "Administrator"
            },
            {
                "key": "F",
                "value": "Finance"
            },
            {
                "key": "D",
                "value": "Delivery Agent"
            },
            {
                "key": "G",
                "value": "Agent"
            }
        ]
        $('#auto').autocomplete({
            'source': $rootScope.dataX
        });
        $scope.init = function() {
        	 $scope.redirect_url = "#/BRLlisitngAndVerProc?evt_id=BAU&menuName=Bulk_add_user_status";
            console.log(inst);
            if (inst == "FPOPER") {
                $scope.fpoper_tab = true;
            }
            $scope.password_msg = "";
            $scope.fetchPasswordPolicy();
        };

        $scope.fetchPasswordPolicy = function(isValid) {
            var authData = new Object();
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/password/policy/fetch",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.resp_code == "7000") {
                    $scope.regex = response.data.regex;
                    $scope.password_msg = response.data.err_msg;
                } else {
                    $.getJSON("assets/json/password_policy.json", function(data) {
                        console.log(JSON.stringify(data));
                        $scope.regexStr = "^";
                        for (var i = 0; i < data.length; i++) {
                            if (data[i].required == "Y") {
                                $scope.regexStr = $scope.regexStr + data[i].value;
                            }
                        }
                        $scope.regexStr = $scope.regexStr + "$";
                        console.log($scope.regexStr);
                        $scope.regex = $scope.regexStr;
                    });
                    $scope.password_msg = "New password should contain uppercase, lowercase, number, special character except &#40;&#34;&#44;&#39;&#41; with a minimum length 7.";
                }
                $timeout(function() {
                    $scope.M_loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error :(").removeClass("success-found hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.M_loading = false;
                });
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

        $scope.clear_form = function() {
            $scope.createUser = Object.create(null);
            $(".ui-autocomplete").css('z-index', '2147483647');
            $("#M_errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
        };

        function addForm_Data_modal() {
        	clearError("M_errorBox");
            
            user_data = Object.create(null);
            if ($scope.fpoper_tab) {
                var merch_id = $('#auto').val();
                merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
                if (merch_id != undefined && merch_id != null && merch_id != "") {
                    user_data.merchant_id = merch_id;
                } else {
                	showError("M_errorBox","Please enter a Merchant ID");
                    return;
                }
            }
            if (isEmpty($scope.createUser.user_id)) {
            	showError("M_errorBox", "Please enter a User ID ");
                return;
            }
            console.log($scope.createUser.role);
            if (isEmpty($scope.createUser.role)) {
            	showError("M_errorBox", "Please select a role");
                return;
            }
            if (isEmpty($scope.createUser.password)) {
                $scope.createUser.re_password = "";
            } else if (isEmpty($scope.createUser.re_password)) {
            	showError("M_errorBox", "Please renter the password");
                return;
            } else if (!RegExCompare($scope.regex, $scope.createUser.password)) {
            	showError("M_errorBox", $scope.password_msg);
                return;
            } else if ($scope.createUser.re_password != $scope.createUser.password) {
            	showError("M_errorBox", "Passwords doesnt match");
                return;
            }
            if (!isEmpty($scope.createUser.mobile_no)) {
            	 if ((RegExCompare('[^0-9]', $scope.createUser.mobile_no.toString())) || $scope.createUser.mobile_no.toString().length != 10) {
                 	showError("M_errorBox",  "Mobile number is invalid");
                     return false;
                 }
            } 
            if (!isEmpty($scope.createUser.email)) {
                if (!(RegExCompare('[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$', $scope.createUser.email)) || $scope.createUser.email.length > 64) {
                	showError("M_errorBox", "Email is invalid");
                    return false;
                }
            }
            if (isEmpty($scope.createUser.email)  && isEmpty($scope.createUser.mobile_no)) {
            	showError("M_errorBox", "Email id or mobile number is mandatory");
                return false;
            }
            if ((RegExCompare('[^0-9A-Za-z_ ]', $scope.createUser.user_id)) || $scope.createUser.user_id.length > 32) {
            	showError("M_errorBox", "User id is invalid");
                return false;
            }
            if (!isEmpty($scope.createUser.name)) {
                if ((RegExCompare('[^0-9A-Za-z ]', $scope.createUser.name)) || $scope.createUser.user_id.name > 100) {
                	showError("M_errorBox", "Name is invalid");
                    return false;
                }
            }
//            if (isEmpty($scope.createUser.aadhaar_no)) {
//                if ((RegExCompare('[^0-9A-Za-z ]', $scope.createUser.aadhaar_no)) || $scope.createUser.user_id.aadhaar_no > 16) {
//                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Aadhaar No. is invalid").removeClass("success-found  hidden").addClass("error-found ");
//                    return false;
//                }
//            }
            user_data.id 		= $scope.createUser.user_id;
            user_data.mobile_no = $scope.createUser.mobile_no;
            user_data.name 		= $scope.createUser.name;
            user_data.role 		= $scope.createUser.role;
            user_data.email 	= $scope.createUser.email;
            user_data.password  = $scope.createUser.password;
            var createUser_data = Object.create(null);
            createUser_data.user_data = user_data;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/user/add",
                data: JSON.stringify(createUser_data),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));	
                if (response.data.resp_code == "7000") {
                    $("#M_errorBox").html("<i class='fa fa-check'></i>" + "User created successfully").removeClass("error-found  hidden").addClass("success-found  ");
                } else {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.M_loading = false;
            }, function myError(response) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $scope.M_loading = false;
            });
        };
        var failedCount = 0;
        $scope.uploadFile = function() {
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("fileName", $scope.files[0].name);
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            xhr.open("POST", path + "/bulk/user/add");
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
            $timeout(function() {
                $scope.B_loading = false;
            });
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                $scope.B_loading = false;
                $scope.submitDisabled = false;
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }

        $scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };

        function RegExCompare(reg, text) {
            console.log(reg);
            console.log(text);
            var regex = new RegExp(reg);
            return regex.test(text);
        }

    }]);