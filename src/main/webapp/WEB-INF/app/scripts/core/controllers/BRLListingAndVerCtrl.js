angular.module('theme.demos.brl_listing_Ver', ['datatables', 'datatables.buttons'])
    .controller('brlListingAndVerController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        $scope.User_list = [];
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5)
        ];
        $scope.init = function() {
            $scope.entity_flag = false;
            $scope.maker_checker = true;
            $scope.verify_bene = false;
            var url = window.location.href;
            console.log(url);
            $scope.evt_id = getParameterByName("evt_id", url);
            $scope.verify_flag = getParameterByName("verify_flag", url);
            $scope.verify_scr = getParameterByName("verify", url);
            $scope.onlyCurUser = getParameterByName("OCR", url);
            $scope.merch_id = getParameterByName("merch_id", url);
            $scope.menuName = getParameterByName("menuName", url);
            $scope.actionFlag = getParameterByName("action_flag", url);
            $scope.entity_id = getParameterByName("entity_id", url);
            $scope.maker_checker = getParameterByName("mc", url);
            console.log($scope.maker_checker);
            console.log("parsed params evt_id " + $scope.evt_id + " verify_flag " + $scope.verify_flag + " $scope.verify_scr " + $scope.verify_scr +
                " $scope.onlyCurUser " + $scope.onlyCurUser + " $scope.merch_id " + $scope.merch_id + " $scope.selectedMenuName" +
                $scope.menuName)
            if (checkValueEmpty($scope.verify_flag)) {
                $scope.pendingRec = false;
                $scope.allPendingRecIncl = false;
            } else if ($scope.verify_flag == "P") {
                $scope.pendingRec = true;
                $scope.allPendingRecIncl = true;
            } else {
                $scope.pendingRec = false;
                $scope.allPendingRecIncl = false;
            }
            if (checkValueEmpty($scope.verify_scr)) {
                $scope.verify_scr_flag = false;
                $scope.verify_scr = 'N';
            } else if ($scope.verify_scr == 'Y') {
                $scope.verify_scr_flag = true;
            } else {
            	$scope.verify_scr_flag = false;
            }
            if (checkValueEmpty($scope.onlyCurUser)) {
                $scope.onlyCurUser = 'N';
            }
            if (checkValueEmpty($scope.merch_id)) {
                $scope.merch_id = "";
            }
            if (checkValueEmpty($scope.actionFlag)) {
                $scope.actionFlag = "";
            }
            console.log($scope.menuName);
            if (!checkValueEmpty($scope.menuName)) {
                $timeout(function() {
                    $rootScope.selectedMenuName = $scope.menuName.replace(/_/g, ' ');
                    console.log($scope.selectedMenuName);
                }, 5);
            }
            if ($scope.entity_id =='Y') {
            	
                $scope.entity_flag = true;
            }
            if ($scope.maker_checker=='N') {
                $scope.approved_flag = false;
            }
           
            $scope.redirectUrlOnVerify = "#/BRLlisitngAndVerProc?evt_id=" +
                $scope.evt_id + "&merch_id=" + $scope.merch_id +
                "&menuName=Upload_Status";
            $scope.session_id = "";
            $scope.batch_id = "";
            $scope.event_id = "";
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.projectName = path;
            $scope.fetchApprCredits();

        };

        $scope.fetchApprCredits = function() {
            $scope.tran_list = [];
           
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.BRLReqData = Object.create(null);
            if (checkValueEmpty($scope.evt_id)) {
                $("#errorBox").html("<i class='fa fa-warning'></i> Invalid Screen Nothing to be fetched").removeClass("success-found  hidden").addClass("error-found ");
                return;
            } else if ($scope.evt_id == "FC") {
                $scope.BRLReqData.event_id = "/farmer/create";
            } else if ($scope.evt_id == "SA") {
                $scope.BRLReqData.event_id = "/subsidy/credits";
            } else if ($scope.evt_id == "MC") {
                $scope.BRLReqData.event_id = "/merchant/create";
            } else if ($scope.evt_id == "ME") {
                $scope.BRLReqData.event_id = "/merchant/edit";
            } else if ($scope.evt_id == "BRF") {
                $scope.BRLReqData.event_id = "/bank/ref/update";
            } else if ($scope.evt_id == "SLR") {
                $scope.BRLReqData.event_id = "/subsidy/limits/reset";
            } else if ($scope.evt_id == "ACFM") {
                $scope.BRLReqData.event_id = "/accounts/verify";
            } else if ($scope.evt_id == "PPAY") {
                $scope.BRLReqData.event_id = "/pos/payments";
            } else if ($scope.evt_id == "FRS") {
                $scope.BRLReqData.event_id = "/farmer/sms/resend";
            } else if ($scope.evt_id == "CBE") {
                $scope.BRLReqData.event_id = "/merchant/bulk/charges/edit";
            } else if ($scope.evt_id == "ACR") {
                $scope.BRLReqData.event_id = "/acctspayable/recon";
            } else if ($scope.evt_id == "BUA") {
                $scope.BRLReqData.event_id = "/bulk/user/activate";
            } else if ($scope.evt_id == "BUD") {
                $scope.BRLReqData.event_id = "/bulk/user/deactivate";
            } else if ($scope.evt_id == "BRU") {
                // $scope.entity_flag=true;
                $scope.BRLReqData.event_id = "/payments/recon";
            } else if ($scope.evt_id == "BCP") {
                $scope.BRLReqData.event_id = "/bulk/collect/pay";
            } else if ($scope.evt_id == "BCU") {
                $scope.BRLReqData.event_id = "/accounts/cashout";
            } else if ($scope.evt_id == "BIU") {
                $scope.BRLReqData.event_id = "/bulk/invoice";
            } else if ($scope.evt_id == "BEAMU") {
                $scope.BRLReqData.event_id = "/bulk/entity/mapping";
            } else if ($scope.evt_id == "BOU") {
                $scope.BRLReqData.event_id = "/bulk/party";
            } else if ($scope.evt_id == "BAU") {
                $scope.BRLReqData.event_id = "/bulk/user/add";
            } else {
                $("#errorBox").html("<i class='fa fa-warning'></i> Invalid Screen Nothing to be fetched").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            if (!checkValueEmpty($scope.verify_flag)) {
                $scope.BRLReqData.verify_flag = $scope.verify_flag;
            } else {

            }
            $scope.BRLReqData.merchant_id = $scope.merch_id;
            var dates = $scope.date_range.replace(" to ", ",").split(",");
            $scope.BRLReqData.from_date = dates[0] + " 00:00:00";
            $scope.BRLReqData.end_date = dates[1] + " 23:59:59";

            if ($scope.verify_flag == "P") {
                if ($scope.allPendingRecIncl) {
                    $scope.BRLReqData.from_date = "";
                    $scope.BRLReqData.end_date = "";
                }
            }
            if ($scope.onlyCurUser == 'N') {
                if ($scope.verify_scr_flag && $scope.verify_flag == "P") {
                    $scope.BRLReqData.cur_user = "I";
                } else {
                    $scope.BRLReqData.cur_user = "";
                }
            } else {
                $scope.BRLReqData.cur_user = "C";
            }
           if (!checkValueEmpty($scope.actionFlag)) {
                $scope.BRLReqData.action_flag = $scope.actionFlag;
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/brl/list",
                data: JSON.stringify($scope.BRLReqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                    console.log(JSON.stringify(response.data));
                    if (response.data.resp_code == "7000") {
                        var tran_list = response.data.requests;
                        for (var i in tran_list) {
                            console.log(i + " " + tran_list[i].status);
                            tran_list[i].approve = false; //"";
                            tran_list[i].reject = false; //"";
                            tran_list[i].verif_possible = false;
                            console.log($scope.verify_scr_flag)
                            if ($scope.verify_scr_flag) {
                                console.log("verify screen");
                                if (tran_list[i].user_id != response.data.user_id || tran_list[i].instn_id != response.data.instn_id) {
                                    console.log("new user");
                                    if (!checkValueEmpty(tran_list[i].verify_flg)) {
                                        console.log("verify flag set");
                                        if (tran_list[i].verify_flg == 'P') {
                                            console.log("verify flag set");
                                            tran_list[i].verif_possible = true;
                                        }
                                    }
                                }
                            }


                            tran_list[i].download = true;
                            tran_list[i].created_at_for = get_formatted_data(tran_list[i].created_at, DATE_TIME);
                            if (tran_list[i].status_flg == 'V') {
                                var statemet_arr = tran_list[i].validation_summary.split(',');
                                tran_list[i].total = statemet_arr[0];
                                tran_list[i].success = statemet_arr[1];
                                tran_list[i].failure = statemet_arr[2];
                            } else if (tran_list[i].status_flg == 'P') {
                                var statemet_arr = tran_list[i].process_summary.split(',');
                                tran_list[i].total = statemet_arr[0];
                                tran_list[i].success = statemet_arr[1];
                                tran_list[i].failure = statemet_arr[2];
                            } else if (tran_list[i].status_flg == 'E') {
                                var statemet_arr = tran_list[i].edit_summary.split(',');
                                tran_list[i].total = statemet_arr[0];
                                tran_list[i].success = statemet_arr[1];
                                tran_list[i].failure = statemet_arr[2];
                            }
                            if (tran_list[i].status_flg == 'I') {
                                tran_list[i].status = "Initiated";
                                tran_list[i].download = false;
                            } else if (tran_list[i].verify_flg == null && tran_list[i].total == tran_list[i].failure) {
                                tran_list[i].status = "Validation Failed";
                            } else if (tran_list[i].verify_flg == null) {
                                if (response.data.final_status != tran_list[i].status_flg) {
                                    tran_list[i].status = "Processing";
                                    tran_list[i].download = false;
                                } else {
                                    if (tran_list[i].failure == tran_list[i].total) {
                                        tran_list[i].status = "Process Failed";
                                    } else if (tran_list[i].success != tran_list[i].total) {
                                        tran_list[i].status = "Partial Success";
                                    } else {
                                        tran_list[i].status = "Successfully processed";
                                    }
                                }
                            } else if (tran_list[i].verify_flg == 'P') {
                                tran_list[i].status = "Waiting for Approval";
                            } else if (tran_list[i].verify_flg == 'V') {
                                if (tran_list[i].status_flg == 'V') {
                                    tran_list[i].status = "In Process";
                                } else {
                                    if (tran_list[i].failure == tran_list[i].total) {
                                        tran_list[i].status = "Process Failed";
                                    } else if (tran_list[i].success != tran_list[i].total) {
                                        tran_list[i].status = "Partial Success";
                                    } else {
                                        tran_list[i].status = "Successfully processed";
                                    }
                                }
                            } else if (tran_list[i].verify_flg == 'R') {
                                tran_list[i].status = "Rejected";
                            } else {
                                tran_list[i].status = "Uploaded";
                            }
                        }
                        $scope.tran_list = tran_list;
                        $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                    } else if (response.data.resp_code == "7286") {
                        $("#errorBox").html("<i class='fa fa-warning'></i> No Requests with this status").removeClass("success-found  hidden").addClass("error-found ");
                    } else {
                        $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                    }
                    $scope.loading = false;
                },
                function myError(response) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                    console.log(JSON.stringify(response));
                    $scope.loading = false;
                });
        };
        $scope.download = function(index) {
            $scope.session_id = $scope.tran_list[index].session_id;
            $scope.batch_id = $scope.tran_list[index].batch_id;
            $scope.event_id = $scope.tran_list[index].event_id;
            if ($scope.verify_scr_flag && $scope.tran_list[index].verif_possible) {
                console.log("setting");
                $scope.tran_list[index].approve = true; //"Approve";
                $scope.tran_list[index].reject = true; //"Reject";
            }
            $timeout(function() {
                $("#dataDownload").submit()
            }, 5);
        }

        $scope.switchStatus = function(index, status) {
            console.log(index);
            console.log("2 " + $scope.tran_list[index].verify_flg);
            if ($scope.tran_list[index].verify_flg != 'P') {
                return;
            }
            /*if(status == 'R'){
			  if (confirm("Are you sure you want to reject because this wont be available later to approve")) {
					console.log("approved");
				} else {
					console.log("rejected");
					return;
				}  
		  }*/
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            if (status == 'R') {
                path += "/batch/request/reject";
                if (confirm("Please Confirm to reject?")) {
                    console.log("approved");
                } else {
                    console.log("rejected");
                    return;
                }
            } else if (status == 'V') {
                path += "/batch/request/verify";
                if (confirm("Please Confirm to approve?")) {
                    console.log("approved");
                } else {
                    console.log("rejected");
                    return;
                }
            }

            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            var authData = Object.create(null);
            authData.session_id = $scope.tran_list[index].session_id;
            $scope.tran_list[index].approve = false; //"";
            $scope.tran_list[index].reject = false; //"";
            $scope.tran_list[index].verif_possible = false;
            console.log("upsert form input data" + JSON.stringify(authData));
            $scope.loading = true;
            $http({
                method: "POST",
                url: path,
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                $scope.loading = false;
                if (response.data.resp_code == "0000" || response.data.resp_code == "7000") {
                    console.log("success");

                    if (response.data.session_id == $scope.tran_list[index].session_id) {
                        $scope.tran_list[index].status = "In Progress.  <a href='" + $scope.redirectUrlOnVerify + "'> Click here </a> to check status";
                        $scope.tran_list[index].verif_possible = false;
                    } else {
                        for (i in $scope.tran_list) {
                            if (response.data.session_id == $scope.tran_list[i].session_id) {
                                $scope.tran_list[i].status = "In Progress. <a href='" + $scope.redirectUrlOnVerify + "'> Click here </a> to check status";
                                $scope.tran_list[i].verif_possible = false;
                            }
                        }
                    }
                } else {
                    if ($scope.verify_flag) {
                        if (response.data.session_id == $scope.tran_list[index].session_id) {
                            $scope.tran_list[index].approve = true; //"Approve";
                            $scope.tran_list[index].reject = true; //"Reject";
                        } else {
                            for (i in $scope.tran_list) {
                                if (response.data.session_id == $scope.tran_list[i].session_id) {
                                    $scope.tran_list[i].approve = true; //"Approve";
                                    $scope.tran_list[i].reject = true; //"Reject";
                                }
                            }
                        }
                    }
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.loading = false;
                }, 1000);
            });
        }

        function checkValueEmpty(val) {
            if (val == null || val == undefined || val == "" || val.toString().trim() == "") {
                return true;
            }
            return false;
        }
        $(function() {

            function cb(start, end) {
                $scope.date_range = (start.format('YYYY-MM-DD')) + ' to ' + (end.format('YYYY-MM-DD'));
                $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
            }
            cb(moment().subtract(0, 'days'), moment());

            $('#reportrange').daterangepicker({
                ranges: {
                    'Today': [moment(), moment()],
                    'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
                    'Last 7 Days': [moment().subtract(6, 'days'), moment()],
                    'Last 30 Days': [moment().subtract(29, 'days'), moment()],
                    'This Month': [moment().startOf('month'), moment().endOf('month')],
                    'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
                },
                maxDate: new Date()
            }, cb);
        });

    }]);