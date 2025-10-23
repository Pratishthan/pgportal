angular.module('theme.demos.funds_tran_bu_pend', ['datatables', 'datatables.buttons'])
    .controller('fundTranBulkUpldPendCtrlr', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        $scope.User_list = [];
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
            extend: 'csv'
        }]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5)
        ];
        $scope.init = function() {
            $scope.fetchApprCredits();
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

        $scope.fetchApprCredits = function() {
            $scope.tran_list = [];
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            var authData = new Object();
            authData.status = "S";
            authData.eventId = "FTB";
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/exclarchvdata/fetch",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.resp_code == "7000") {
                    var file_list = response.data.fileList;
                    for (var i in file_list) {
                        file_list[i].requested = true;
                        file_list[i].processing = false;
                        file_list[i].process_error = "";
                        file_list[i].rejecting = false;
                        file_list[i].reject_error = "";
                    }
                    $scope.file_list = file_list;
                    $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                } else if (response.data.resp_code == "7340") {
                    $("#errorBox").html("<i class='fa fa-warning'></i> No Requests pending").removeClass("success-found  hidden").addClass("error-found ");
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        };


        $scope.reject = function($index) {
            var authData = new Object();
            authData.serNo = $scope.file_list[$index].serNo;
            authData.eventId = "FTB";
            authData.status = "R";
            $scope.file_list[$index].requested = false;
            $scope.file_list[$index].rejecting = true;
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/exclarchvdata/statUpd",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                var index;
                for (i in $scope.file_list) {
                    if ($scope.file_list[i].serNo == response.data.serNo) {
                        index = i;
                        break;
                    }
                }
                $scope.file_list[index].rejecting = false;
                if (response.data.resp_code == "7000") {
                    $scope.file_list[index].reject_error = "Rejected";
                } else {
                    $scope.file_list[index].reject_error = response.data.resp_msg;
                }
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        }

        $scope.process = function($index) {
            $scope.bulk_upld_data 					= {};
            $scope.bulk_upld_data.file_name 	    = $scope.file_list[$index].fileName;
            $scope.bulk_upld_data.total_records 	= $scope.file_list[$index].recordCount;
            $scope.bulk_upld_data.succ_records 		= $scope.file_list[$index].successCount;
            $scope.bulk_upld_data.fail_records 		= $scope.file_list[$index].failureCount;
			$scope.bulk_upld_data.created_date_for  = $scope.file_list[$index].created_at_for;
            $scope.bulk_upld_data.serNo 			= $scope.file_list[$index].serNo;
            $scope.OTPReq('G');
            $scope.file_list[$index].requested 		= false;
            $scope.file_list[$index].processing 	= true;
            $scope.file_list[$index].process_error 	= "";
        }

        $scope.close_mdl = function() {
            var index;
            for (i in $scope.file_list) {
                if ($scope.file_list[i].serNo == $scope.bulk_upld_data.serNo) {
                    index = i;
                    break;
                }
            }
            if ($scope.file_list[index].process_error == "") {
                $scope.file_list[index].requested = true;
            }
            $scope.file_list[index].processing = false;
        }

        $scope.OTPReq = function(reqType) {
            console.log(1);
            $timeout(function() {
                $scope.resendBlocked = false;
            }, 60000);
            $scope.resendBlocked = true;
            $("#M_errorBox").html("").addClass("hidden");
            var authData = Object.create(null);
            authData.txn_type = reqType;
            authData.otp = $scope.bulk_upld_data.otp;
            authData.entity_type = "MV";
            authData.field_2 = "CO";
            authData.template_id	= "CO";
            console.log("upsert form input data" + JSON.stringify(authData));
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
                if (response.data.resp_code == "0000") {
                    if (response.data.txn_type == 'G') {
                        $("#M_errorBox").html(get_formatted_data("please enter the otp sent to the registered mobile number", MESSAGE, '', SUCCESS)).removeClass("hidden");
                    } else if (response.data.txn_type == 'R') {
                        $("#M_errorBox").html(get_formatted_data("SMS resent to the registered mobile number", MESSAGE, '', SUCCESS)).removeClass("hidden");
                    } else if (response.data.txn_type == 'V') {
                        $scope.requested = true;
                        $scope.processRecords();
                    }
                } else if (response.data.resp_code == "1405") {
                    $("#M_errorBox").html(get_formatted_data("Invalid OTP. Please enter the right OTP", MESSAGE, '', FAILURE)).removeClass("hidden");
                } else {
                    $("#M_errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
                    if (response.data.txn_type != 'V') {
                        $scope.resendBlocked = false;
                    }
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.loading = false;
                }, 1000);
            });
        }


        $scope.processRecords = function() {
            var authData = new Object();
            authData.serNo = $scope.bulk_upld_data.serNo;
            authData.eventId = "FTB";
            authData.proc_id = "funds_tran";
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.M_loading = true;
            $http({
                method: "POST",
                url: path + "/bulkreq/process",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("pass1");
                console.log(JSON.stringify(response));
                for (i in $scope.file_list) {
                    if ($scope.file_list[i].serNo == response.data.serNo) {
                        index = i;
                        break;
                    }
                }
                if (response.data.resp_code == "7000") {
                    $scope.file_list[index].process_error = "Processed";
                    if (response.data.totalRecords > 0) {
                        $("#M_errorBox").html("<i class='fa fa-check'></i>" + "We have started processing " + response.data.totalRecords + " records . Please check transaction enquiry for status").removeClass("error-found  hidden").addClass("success-found ");
                    } else {
                        $("#M_errorBox").html("<i class='fa fa-warning'></i>" + " Sorry we couldn't find any records to transfer .").removeClass("success-found  hidden").addClass("error-found ");
                    }
                } else {
                    $scope.file_list[index].process_error = response.data.resp_msg;
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.M_loading = false;
                });
            }, function myError(response) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.M_loading = false;
                });
            });
        };
    }]);