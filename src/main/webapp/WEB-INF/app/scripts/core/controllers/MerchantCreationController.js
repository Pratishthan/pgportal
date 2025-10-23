angular.module('theme.demos.MerchantCreation', ['datatables'])
    .controller('MerchantCreationController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        var inst = $cookies['xinstn_id'];

        $scope.Form_Data = [];
        $scope.addForm_Data_modal = addForm_Data_modal;
        $scope.submitDisabled = true;
        $scope.eventId = 'BAM';
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($('#auto').val());
        };
        $rootScope.dataX = [];
        $('#auto').autocomplete({
            'source': $rootScope.dataX
        });
        $scope.init = function() {
            console.log(inst);
            if (inst == "FPOPER") {
                $scope.fpoper_tab = true;
            } else {
                $scope.submitID();
            }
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
            $("#M_errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            $scope.createUser_data = Object.create(null);
            if ($scope.fpoper_tab) {
                var merch_id = $('#auto').val();
                merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
                if (merch_id != undefined && merch_id != null && merch_id != "") {
                    $scope.createUser_data.merchantId_TBC = merch_id;
                } else {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please enter a Merchant ID").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
            }
            if ($scope.createUser.user_id == undefined || $scope.createUser.user_id == null || $scope.createUser.user_id == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please enter a Merchant ID ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log($scope.createUser.role);
            /*if($scope.createUser.role == "" ||$scope.createUser.role == undefined || $scope.createUser.role == null){
            	   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please select a role").removeClass("success-found  hidden").addClass("error-found ");
            	   return;
            }
            if($scope.createUser.password == null || $scope.createUser.password == undefined  || $scope.createUser.password == ""){
            	   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please enter a password").removeClass("success-found  hidden").addClass("error-found ");
            	   return;
            }
            if($scope.createUser.re_password == null || $scope.createUser.re_password == undefined  || $scope.createUser.re_password == ""){
            	   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please renter the password").removeClass("success-found  hidden").addClass("error-found ");
            	   return;
            }*/
            if ($scope.createUser.mobile_no == null || $scope.createUser.mobile_no == undefined || $scope.createUser.mobile_no == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please enter a Mobile Number").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            if ((RegExCompare('[^0-9]', $scope.createUser.mobile_no)) || $scope.createUser.mobile_no.length != 10) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Mobile number is invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            if ($scope.createUser.email != null && $scope.createUser.email != "" && $scope.createUser.email != undefined) {
                if (!(RegExCompare('[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$', $scope.createUser.email)) || $scope.createUser.email.length > 64) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Email is invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
            if ((RegExCompare('[^0-9A-Za-z_ ]', $scope.createUser.user_id)) || $scope.createUser.user_id.length > 32) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Vendor id is invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            if ($scope.createUser.name != null && $scope.createUser.name != "" && $scope.createUser.name != undefined) {
                if ((RegExCompare('[^0-9A-Za-z ]', $scope.createUser.name)) || $scope.createUser.user_id.name > 100) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "name is invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
            if ($scope.createUser.acct_number == null || $scope.createUser.acct_number == undefined || $scope.createUser.acct_number == "") {
                $("#M_errorBox").html(get_formatted_data("Account number is mandatory", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else if (RegExCompare($scope.createUser.acct_number, '[^A-Z0-9]') || $scope.createUser.acct_number.length > 24) {
                $("#M_errorBox").html(get_formatted_data("Account number is invalid", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            if ($scope.createUser.ifsc_code == null || $scope.createUser.ifsc_code == undefined || $scope.createUser.acct_number == "") {
                $("#M_errorBox").html(get_formatted_data("IFSC code is mandatory", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else if (RegExCompare($scope.createUser.ifsc_code, '[^A-Z0-9]') || $scope.createUser.ifsc_code.length != 11) {
                $("#M_errorBox").html(get_formatted_data("IFSC code is invalid", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            /*
                        if ($scope.createUser.re_password != $scope.createUser.password) {
                            $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Passwords doesnt match").removeClass("success-found  hidden").addClass("error-found ");
                            return;
                        }
            */
            $scope.createUser_data.user_id_TBC = $scope.createUser.user_id;
            $scope.createUser_data.name_TBC = $scope.createUser.name;
            $scope.createUser_data.role_TBC = '014';
            $scope.createUser_data.email_TBC = $scope.createUser.email;
            $scope.createUser_data.mobileNo_TBC = $scope.createUser.mobile_no;
            $scope.createUser_data.cashout_account_no = $scope.createUser.acct_number;
            $scope.createUser_data.cashout_ifsc_code = $scope.createUser.ifsc_code;
            $scope.createUser_data.addWallet_TBC = 'Y';
            $scope.createUser_data.user_category = 'FERT';

            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/create/singleuser",
                data: JSON.stringify($scope.createUser_data),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));	
                if (response.data.respCode == "0000") {
                    $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Merchant created successfully").removeClass("error-found  hidden").addClass("success-found  ");
                } else {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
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
            fd.append("eventId", $scope.eventId);
            fd.append("reqType", "N");
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            xhr.open("POST", path + "/bulkupload");
            $scope.submitDisabled = true;
            $scope.B_loading = true;
            $("#B_errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            xhr.send(fd);
        };

        $scope.uploadComplete = function(evt) {
            /* This event is raised when the server send back a response */
            $timeout(function() {
                $scope.B_loading = false;
            });
            if (xhr.status !== 200) {
                $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Error occured, Possible Reasons: Uploaded file format,<br>Duplicate  record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log(evt.target.responseText);
            var r = JSON.parse(evt.target.responseText);
            if (r.resp_code == "7006" | r.resp_code == "7009" | r.resp_code == "2007") {
                $rootScope.session_expired();
            }
            var x = {};
            if (typeof evt.target.responseText == "string") {
                x = JSON.parse(evt.target.responseText);
            } else {
                x = evt.target.responseText;
            }
            reset_bulk();
            if (x.successCnt > 0) {
                if (x.successCnt == x.recordCnt) {
                    failedCount = 0;
                } else {
                    failedCount = x.errorCnt;
                }
                createBulkUsers(x.sequence);
            } else {
                $scope.submitDisabled = false;
                $("#B_errorBox").html("<i class='fa fa-warning'></i>" + "None of the records got uploaded").removeClass("success-found  hidden").addClass("error-found  ");
            }
        };

        function uploadFailed(evt) {
            $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
            console.log("There was an error attempting to upload the file.");
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                $scope.B_loading = false;
                $scope.submitDisabled = false;
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }

        function createBulkUsers(file_ser_no) {
            $scope.createUser = Object.create(null);
            $scope.createUser.file_ser_no = file_ser_no;
            $scope.createUser.act_usr = 'Y';
            $scope.createUser.add_wallet = 'Y';
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.B_loading = true;
            $http({
                method: "POST",
                url: path + "/create/bulkcreateusers",
                data: JSON.stringify($scope.createUser),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));	
                $scope.submitDisabled = false;
                $scope.B_loading = false;
                if (response.data.respCode == "0000") {
                    if (response.data.totalRecords > 0) {
                        if (failedCount == 0) {
                            $("#B_errorBox").html("<i class='fa fa-check'></i>" + "We have started creating " + response.data.totalRecords + " Merchants.").removeClass("error-found  hidden").addClass("success-found ");
                        } else {
                            $("#B_errorBox").html("<i class='fa fa-check'></i>" + failedCount + "records failed to upload . Rest " + response.data.totalRecords + " records are being processed.").removeClass("error-found  hidden").addClass("success-found ");
                        }
                    } else {
                        $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Sorry we couldn't find any vendor records to be created").removeClass("success-found  hidden").addClass("error-found ");
                    }
                } else {
                    $("#B_errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $scope.B_loading = false;
                $scope.submitDisabled = false;
            });
        };
        $scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }

    }]);