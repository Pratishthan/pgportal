angular.module('theme.demos.student_data_upload', ['datatables', 'datatables.buttons'])
    .controller('student_data_uploadController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {
        'use strict';

        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([
            'csv',
            'print',
            'excel'
        ]).withPaginationType('full_numbers').withOption('order', []).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5),
            DTColumnDefBuilder.newColumnDef(6),
            DTColumnDefBuilder.newColumnDef(7),
            DTColumnDefBuilder.newColumnDef(8),
            DTColumnDefBuilder.newColumnDef(9),
            DTColumnDefBuilder.newColumnDef(10).notSortable
        ];
        var xhr;
        $scope.submitDisabled = true;
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $("#ViewStdData").hide();
        $("#stduent_data").hide();
        $scope.viewDisabled = true;
        $scope.merchId = $cookies['xmerch_id'];
        $scope.instnId = $cookies['xinstn_id'];
        $scope.setFiles = function(element) {
            $scope.$apply(function($scope) {
                $("#ViewStdData").hide();
                $scope.viewDisabled = true;
                $("#stduent_data").hide();
                console.log('files:', element.files);
                // Turn the FileList object into an Array
                $scope.files = [];
                for (var i = 0; i < element.files.length; i++) {
                    $scope.files.push(element.files[i]);
                }
                $scope.submitDisabled = false;
            });
        };
        $scope.init = function() {
            fetchstdandsecs();
        };
        $scope.reset = function() {
            resetFields();
            $("#errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
        };
        $scope.clear = function(name) {
            $scope.stduentDataToBeModified[name] = "";
        };


        function fetchstdandsecs() {
            var authData = new Object();
            authData.merchantId = $cookies['xmerch_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.user_id = $cookies['xuser_id'];
            authData.device_type = "7";
            authData.token = $cookies['xtoken'];
            authData.columns_needed = "Standard|Section";
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/fetchFrom/SchoolParams",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    console.log(JSON.stringify(response.data));
                    var json_returned = Object.create(null);
                    $timeout(function() {
                        console.log("values " + response.data.valuesInString);
                        json_returned = JSON.parse(response.data.valuesInString);
                        var std_json = Object.create(null);
                        std_json = JSON.parse(json_returned.Standard);
                        var sec_json = Object.create(null);
                        sec_json = JSON.parse(json_returned.Section);
                        $scope.all_standards = [];
                        $scope.all_sections = [];
                        for (var i in std_json) {
                            var std_json_obj = new Object();
                            std_json_obj.std = std_json[i].value;
                            if (std_json[i].value == std_json[i].desc) {
                                std_json_obj.std_desc = std_json[i].desc;
                            } else {
                                std_json_obj.std_desc = std_json[i].value + " - " + std_json[i].desc;
                            }

                            $scope.all_standards.push(angular.copy(std_json_obj));
                        }
                        for (var i in sec_json) {
                            var sec_json_obj = new Object();
                            sec_json_obj.sect = sec_json[i].value;
                            if (sec_json[i].value == sec_json[i].desc) {
                                sec_json_obj.sect_desc = sec_json[i].desc;
                            } else {
                                sec_json_obj.sect_desc = sec_json[i].value + " - " + sec_json[i].desc;
                            }

                            $scope.all_sections.push(angular.copy(sec_json_obj));
                        }
                    });
                    //console.log("result"+response.data.response_code);
                    $timeout(function() {
                        $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                    });
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        }

        function resetFields() {
            angular.forEach(
                angular.element("input[type='file']"),
                function(inputElem) {
                    angular.element(inputElem).val(null);
                });
            document.getElementById("upload-file-info").innerHTML = "";
            $scope.submitDisabled = true;
            $scope.loading = false;
            $scope.files = "";
        }
        $scope.uploadFile = function() {
            $("#ViewStdData").hide();
            $scope.viewDisabled = true;
            $("#stduent_data").hide();
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("fileName", $scope.files[0].name);
            fd.append("merchantId", $scope.merchId);
            fd.append("instn_id", $scope.instnId);
            fd.append("token", $cookies['xtoken']);
            fd.append("fmt_user_id", $cookies['xfmt_user_id']);
            fd.append("user_id", $cookies['xuser_id']);
            if ($scope.new_data) {
                fd.append("new_flag", "Y");
            } else {
                fd.append("new_flag", "N");
            }
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            xhr.open("POST", path + "/Schooldata/Upload");
            $scope.progressVisible = true;
            $scope.submitDisabled = true;
            $scope.loading = true;
            $("#errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            xhr.send(fd);
        };

        $scope.uploadComplete = function(evt) {
            /* This event is raised when the server send back a response */
            $timeout(function() {
                resetFields();
            });
            if (xhr.status !== 200) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + "Error occured, Possible Reasons: Uploaded file format or internet connection").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log(evt.target.responseText);
            var x = {};
            if (typeof evt.target.responseText == "string") {
                x = JSON.parse(evt.target.responseText);
            } else {
                x = evt.target.responseText;
            }

            if (x.respCode == "7000") {
                $("#ViewStdData").show();
                $scope.viewDisabled = false;
                $scope.upld_data = x.student_data;
                if (x.updated_records > 0 && x.added_records > 0) {
                    $("#errorBox").html("<i class='fa fa-check'></i>" + "Successfully added " + x.added_records + " record(s) and updated " + x.updated_records + "record(s) out of " + x.total_records).removeClass("error-found  hidden").addClass("success-found ");
                }
                if (x.updated_records > 0 && x.added_records == 0) {
                    $("#errorBox").html("<i class='fa fa-check'></i>" + "Successfully updated " + x.updated_records + "record(s)").removeClass("error-found  hidden").addClass("success-found ");
                } else {
                    $("#errorBox").html("<i class='fa fa-check'></i>" + "Successfully added " + x.added_records + " record(s)").removeClass("error-found  hidden").addClass("success-found ");
                }
            } else if (x.respCode == "7072") {
                $("#ViewStdData").show();
                $scope.viewDisabled = false;
                $scope.upld_data = x.student_data;
                if (x.updated_records > 0 && x.added_records > 0) {
                    $("#errorBox").html("<i class='fa fa-check'></i>" + "Successfully added " + x.added_records + " record(s) and updated " + x.updated_records + " rest were failed from the addmission no " + x.failedAdmNo).removeClass("error-found  hidden").addClass("success-found ");
                }
                if (x.updated_records > 0 && x.added_records == 0) {
                    $("#errorBox").html("<i class='fa fa-check'></i>" + "Successfully updated " + x.updated_records + "record(s) rest were failed from the addmission no " + x.failedAdmNo).removeClass("error-found  hidden").addClass("success-found ");
                } else if (x.updated_records == 0 && x.added_records > 0) {
                    $("#errorBox").html("<i class='fa fa-check'></i>" + "Successfully added " + x.added_records + " record(s) rest were failed from the addmission no " + x.failedAdmNo).removeClass("error-found  hidden").addClass("success-found ");
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + "None of the records were added becuase it failed on the 1st addmission no " + x.failedAdmNo).removeClass("success-found  hidden").addClass("error-found ");
                }
            } else {
                $scope.upld_data = []
                $("#errorBox").html(x.respMsg).removeClass("success-found  hidden").addClass("error-found ");
            }
        };

        function uploadFailed(evt) {
            $timeout(function() {
                resetFields();
            });
            $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
            console.log("There was an error attempting to upload the file.");
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                resetFields();
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }

        $scope.ViewTable = function() {
            $("#ViewStdData").hide();
            $scope.viewDisabled = true;
            $("#stduent_data").show();
        };

        $scope.showGuardianDtls = function(adm_no) {
            for (var i = 0; i < $scope.upld_data.length; i++) {
                if ($scope.upld_data[i].admission_No == adm_no) {
                    $scope.student_data = $scope.upld_data[i].name;
                    $scope.Guardian_details = [];
                    $scope.Guardian_details[0] = Object.create(null);
                    $scope.Guardian_details[0].guardian1_name = $scope.upld_data[i].guardian1_name;
                    $scope.Guardian_details[0].guardian2_name = $scope.upld_data[i].guardian2_name;
                    $scope.Guardian_details[0].guardian1_Phone_No = $scope.upld_data[i].guardian1_Phone_No;
                    $scope.Guardian_details[0].guardian2_Phone_No = $scope.upld_data[i].guardian2_Phone_No;
                    $scope.Guardian_details[0].guardian1_Email = $scope.upld_data[i].guardian1_Email;
                    $scope.Guardian_details[0].guardian2_Email = $scope.upld_data[i].guardian2_Email;
                    $("#Student_modal_btn").click();
                    break;
                }
            }
        };
        $scope.upld_data = [];
        $scope.modifyForm_data = modifyForm_data;
        $scope.modifyForm_Data_modal = modifyForm_Data_modal;
        $scope.Form_Datatobeadded = _Form_Data();
        $scope.addForm_Data_modal = addForm_Data_modal;
        $scope.add_new = add_new;

        function _Form_Data() {
            return {
                admission_No: "",
                name: "",
                roll_No: "",
                date_of_birth: "",
                year_of_admission: "",
                standard: "",
                section: "",
                blood_group: "",
                guardian1_name: "",
                guardian2_name: "",
                guardian1_Phone_No: "",
                guardian2_Phone_No: "",
                guardian1_Email: "",
                guardian2_Email: ""
            };
        }

        function add_new() {
            $("#M_errorBox").html("").removeClass("error-found").addClass("hidden");
            $scope.modifyForm_data_flag = false;
            $scope.modifyForm_data_index = null;
            $scope.newUpdate = false;
            $scope.stduentDataToBeModified = _Form_Data();
            $(function() {
                $('#std_dob').daterangepicker({
                        singleDatePicker: true,
                        showDropdowns: true,
                        format: 'DD/MM/YYYY',
                        maxDate: new Date()
                    },
                    function(start, end, label) {
                    });
            });
        }

        function addForm_Data_modal() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.stduentDataToBeModified.date_of_birth = $("#std_dob").val();
            if (checkStudentData($scope.stduentDataToBeModified)) {
                $scope.update_data = Object.create(null);
                $scope.update_data.student_data = [];
                $scope.update_data.student_data.push($scope.stduentDataToBeModified);
                $scope.update_data.new_flag = "Y";
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.M_loading = true;
                $http({
                    method: "POST",
                    url: path + "/update/studentData",
                    data: JSON.stringify($scope.update_data),
                    dataType: 'json'
                }).then(function mySucces(response) {
                    if (response.data.respCode == "7000") {
                        $("#M_errorBox").html("<i class='fa fa-check'></i> Succcessfully Created the student").removeClass("error-found  hidden").addClass("success-found ");
                        $scope.modifyForm_data_flag = true;
                        $scope.newUpdate = true;
                    } else {
                        $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                    }
                    $scope.M_loading = false;
                }, function myError(response) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                    console.log(JSON.stringify(response));
                    $scope.M_loading = false;
                });
            }
        }

        function modifyForm_data(index) {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_index = index;
            $scope.modifyForm_data_flag = true;
            $scope.newUpdate = false;
            $scope.stduentDataToBeModified = Object.create(null);
            $scope.stduentDataToBeModified = angular.copy($scope.upld_data[index]);
            $("#std_dob").val($scope.stduentDataToBeModified.date_of_birth);
            $(function() {
                $('#std_dob').daterangepicker({
                        singleDatePicker: true,
                        showDropdowns: true,
                        format: 'DD/MM/YYYY',
                        maxDate: new Date()
                    },
                    function(start, end, label) {
                    });
            });
        }

        function modifyForm_Data_modal() {
            $("#M_errorBox").html("");
            $scope.stduentDataToBeModified.date_of_birth = $("#std_dob").val();
            if (checkStudentData($scope.stduentDataToBeModified)) {
                $scope.update_data = Object.create(null);
                $scope.update_data.student_data = [];
                $scope.update_data.student_data.push($scope.stduentDataToBeModified);
                $scope.update_data.new_flag = "N";
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.M_loading = true;
                $http({
                    method: "POST",
                    url: path + "/update/studentData",
                    data: JSON.stringify($scope.update_data),
                    dataType: 'json'
                }).then(function mySucces(response) {
                    if (response.data.respCode == "7000") {
                        if ($scope.newUpdate) {
                            $("#M_errorBox").html("<i class='fa fa-check'></i> Succcessfully updated the student").removeClass("error-found  hidden").addClass("success-found ");
                        } else {
                            $scope.upld_data.splice($scope.modifyForm_data_index, 1);
                            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
                            $scope.upld_data.splice($scope.modifyForm_data_index, 0, angular.copy($scope.stduentDataToBeModified));
                            $('#data_model_close').click();
                        }
                    } else {
                        $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                    }
                    $scope.M_loading = false;
                }, function myError(response) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                    console.log(JSON.stringify(response));
                    $scope.M_loading = false;
                });
            }
        }

        function checkStudentData(std_data) {
            if (!$scope.modifyForm_data_flag) {
                if (std_data.admission_No == "" || std_data.admission_No == null || std_data.admission_No.trim() == "" || std_data.admission_No.length > 32) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Admission number cannot be blank or greater than 64 chracters").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                } else if (RegExCompare('[^A-z0-9\\-_]', std_data.admission_No)) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Admission number  invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
            if (std_data.name == "" || std_data.name == null || std_data.name.trim() == "" || std_data.name.length > 64) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Student name cannot be blank or greater than 64 chracters").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^A-z. ]', std_data.name)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Student name invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (std_data.date_of_birth == "" || std_data.date_of_birth == null || std_data.date_of_birth.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Date of birth cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (std_data.year_of_admission == "" || std_data.year_of_admission == null || std_data.year_of_admission.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Year of admission cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^0-9]', std_data.year_of_admission) || std_data.year_of_admission.length != 4) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Year of admission invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (std_data.standard == "" || std_data.standard == null || std_data.standard.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Standard cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (std_data.section == "" || std_data.section == null || std_data.section.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Section cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (std_data.guardian1_name == "" || std_data.guardian1_name == null || std_data.guardian1_name.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 1 name cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^A-z. ]', std_data.guardian1_name) || std_data.guardian1_name.length > 64) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 1 name invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (std_data.guardian1_Phone_No == "" || std_data.guardian1_Phone_No == null || std_data.guardian1_Phone_No.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 1 Phone number cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^0-9]', std_data.guardian1_Phone_No) || std_data.guardian1_Phone_No.length != 10) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 1 Phone number invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            if (std_data.blood_group != null && std_data.blood_group != "") {
                console.log(std_data.blood_group.length);
                if (RegExCompare('[^A-z+]', std_data.blood_group) || std_data.blood_group.length > 5) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "blood group invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
            if (std_data.roll_No != null && std_data.roll_No != "") {
                if (RegExCompare('[^A-z0-9]', std_data.roll_No) || std_data.roll_No.length > 10) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "roll number invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }

            if (std_data.guardian1_Email == "" || std_data.guardian1_Email == null || std_data.guardian1_Email.trim() == "") {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 1 email id cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            if (!(RegExCompare('[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$', std_data.guardian1_Email)) || std_data.guardian1_Email.length > 64) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 1 email invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            if (std_data.guardian2_name != null && std_data.guardian2_name != "") {
                if (RegExCompare('[^A-z. ]', std_data.guardian2_name) || std_data.guardian2_name.length > 64) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 2 name invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
            if (std_data.guardian2_Phone_No != null && std_data.guardian2_Phone_No != "") {
                if (RegExCompare('[^0-9]', std_data.guardian2_Phone_No) || std_data.guardian2_Phone_No.length != 10) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 2 Phone number invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }

            if (std_data.guardian2_Email != null && std_data.guardian2_Email != "") {
                if (!(RegExCompare('[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$', std_data.guardian2_Email)) || std_data.guardian2_Email.length > 64) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Guardian 2 email invalid").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
            return true;
        }

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
    }]);