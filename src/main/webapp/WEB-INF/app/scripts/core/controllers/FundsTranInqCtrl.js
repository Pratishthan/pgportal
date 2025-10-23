angular.module('theme.demos.fund_tran_inq', ['datatables', 'datatables.buttons'])
    .controller('FundTranInqController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13,14]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true).withOption('order', []);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1).withOption('type', 'date-time-sort'),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5),
            DTColumnDefBuilder.newColumnDef(6),
            DTColumnDefBuilder.newColumnDef(7),
            DTColumnDefBuilder.newColumnDef(8),
            DTColumnDefBuilder.newColumnDef(9),
            DTColumnDefBuilder.newColumnDef(10),
            DTColumnDefBuilder.newColumnDef(11),
            DTColumnDefBuilder.newColumnDef(12),
            DTColumnDefBuilder.newColumnDef(13),
            DTColumnDefBuilder.newColumnDef(14),
            DTColumnDefBuilder.newColumnDef(15).notSortable()
        ];
        $scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', false).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4)
        ];
        $scope.dtOptions2 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs2 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2)

        ];

        $scope.dtInstanceCallback = function(instance) {
            $scope.dtInstance = instance;
        };
        $scope.settings = {
            selectAll: false
        };
        var edit_List = new Map();
        $scope.merchants = $rootScope.merchants;
        $scope.instnId = $cookies['xinstn_id'];
        $scope.init = function() {
            $scope.merchant_name = "";
            $scope.total_transfer = get_formatted_data(0, AMOUNT);
            $scope.transfer_amount = false;
            $scope.hide_button = true;
            if ($scope.instnId == "FPOPER") {
                $scope.fpoper_tab = true;
            } else {
                $scope.fpoper_tab = false;
            }
            $scope.more_exists = false;
        };
        var authObj = Object.create(null);
        var total_transferred_amt = 0;

        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_name);
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX,
            "minLength": 2
        });

        $scope.$watch('settings.selectAll', function(newVal, oldVal) {
            if (newVal == oldVal) return
            var api = $scope.dtInstance.DataTable;
            api.rows({
                search: 'applied'
            }).every(function() {
                if ($scope.tran_list[this.index()].reverse == true) {
                    $scope.tran_list[this.index()].result = $scope.settings.selectAll;
                    $scope.modifyForm_Data_modal($scope.tran_list[this.index()].result, this.index());
                }
            })
            $scope.dtInstance.DataTable.draw()
        });
        $scope.modifyForm_Data_modal = function(result, index) {
            $("#errorBox").html("").removeClass("error-found").addClass("hidden");

            if (result == true) {
                $scope.reverse_flg = false;
                $scope.reverse_with_chrg = false;
                $scope.Form_Datatobeadded = angular.copy($scope.tran_list[index]);
                $scope.Form_Datatobeadded.index = index;
                //$scope.Form_Datatobeadded.comment = "";
                edit_List.set(index, $scope.Form_Datatobeadded);
                if ($scope.more_exists == true && index == $scope.tran_list.length - 1) {
                    edit_List.delete(index);
                    $scope.tran_list[index].result = false;

                    var i = index - 1;
                    var count_of_ignored_record = 1;
                    while ($scope.tran_list[index].utr_number == $scope.tran_list[i].utr_number) {
                        count_of_ignored_record++;
                        edit_List.delete(i);
                        $scope.tran_list[i].result = false;
                        i--;
                    }
                    alert("Last " + count_of_ignored_record + " record(s) have been ignored!");
                }
            } else {
                $scope.not_selected_flag = true;
                edit_List.delete(index);
                if (edit_List.size == 0) {
                    $scope.reverse_flg = true;
                    $scope.reverse_with_chrg = true;
                } else {
                    $scope.reverse_flg = false;
                    $scope.reverse_with_chrg = false;
                }
            }

        };
        $scope.checkForCommonUrn = function(result, index) {
            var u = index;
            var l = index + 1;
            var count = 0;
            while (u >= 0) {
                if (u >= 0 && $scope.tran_list[u].utr_number == $scope.tran_list[index].utr_number) {
                    count++;
                    if (u == $scope.tran_list.length - 1 && result == true && $scope.more_exists == true) {
                        if (confirm("Please fetch more records!")) {
                            $scope.fetchRecs();
                            result = false;
                        } else {
                            result = false;
                        }
                    }
                    $scope.tran_list[u].result = result;
                    if (result == true) {
                        //$scope.disable_update_flag = false;
                        $scope.Form_Datatobeadded = angular.copy($scope.tran_list[u]);
                        $scope.Form_Datatobeadded.index = u;

                        edit_List.set(u, $scope.Form_Datatobeadded);
                        $scope.reverse_flg = false;
                        $scope.reverse_with_chrg = false;

                    } else {
                        edit_List.delete(u);
                        if (edit_List.size == 0) {
                            $scope.reverse_flg = true;
                            $scope.reverse_with_chrg = true;

                        } else {
                            $scope.reverse_flg = false;
                            $scope.reverse_with_chrg = false;
                        }
                    }
                    u--;
                } else {
                    break;
                }
            }
            while (l < $scope.tran_list.length) {
                count++;
                if (l < $scope.tran_list.length && $scope.tran_list[l].utr_number == $scope.tran_list[index].utr_number) {
                    if (l == $scope.tran_list.length - 1 && result == true && $scope.more_exists == true) {
                        if (confirm("Please fetch more records!")) {
                            $scope.fetchRecs();
                            result = false;
                        } else {
                            result = false;
                        }
                    }
                    $scope.tran_list[l].result = result;
                    if (result == true) {
                        //$scope.disable_update_flag = false;
                        $scope.Form_Datatobeadded = angular.copy($scope.tran_list[l]);
                        $scope.Form_Datatobeadded.index = l;
                        edit_List.set(l, $scope.Form_Datatobeadded);
                        $scope.reverse_flg = false;
                        $scope.reverse_with_chrg = false;
                    } else {
                        edit_List.delete(l);
                        if (edit_List.size == 0) {
                            $scope.reverse_flg = true;
                            $scope.reverse_with_chrg = true;
                        } else {
                            $scope.reverse_flg = false;
                            $scope.reverse_with_chrg = false;
                        }
                    }
                    l++;
                } else {
                    break;
                }
            }
        }

        $scope.fetchRecs = function(fetch_next_data) {
            $scope.reverse_tab = false;
            if ($scope.instnId == "FPOPER" && ($scope.status == "F" || $scope.status == "P" || $scope.status == "G" || isEmpty($scope.status))) {
                $scope.reverse_tab = true;
            }
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.hide_button = true;
            $scope.more_exists = false;
            $scope.show_check = true;
            $scope.transfer_amount = false;
            $scope.reverse_flg = true;
            $scope.reverse_with_chrg = true;

            $scope.search_flag = false;
            if (fetch_next_data == undefined) {
                edit_List.clear();
                $scope.tran_list = [];
                $scope.search_flag = true;
                authObj.event_id = "CSHOT";
                authObj.last_index = "";
                authObj.urn = $scope.urn;
                authObj.request_id = $scope.request_id;
                authObj.bank_reference = $scope.bank_reference;
                if ($scope.status == "FPF") {
                    authObj.status = 'F';
                    authObj.bpi_status = "";
                } else if (isEmpty($scope.status)) {
                    authObj.status = "";
                    authObj.bpi_status = "";
                } else {
                    authObj.status = 'S';
                    authObj.bpi_status = $scope.status;
                }
                if (isEmpty($scope.urn) && isEmpty($scope.request_id) && isEmpty($scope.bank_reference)) {
                    authObj.from_date = $scope.date_range_start;
                    authObj.to_date = $scope.date_range_end;
                } else {
                    authObj.from_date = "";
                    authObj.to_date = "";
                    authObj.bpi_status = "";
                    authObj.status = "";
                }
                if(!isEmpty($scope.request_id) && $scope.fpoper_tab){
                	if(isEmpty($scope.merchant_name)){
                $("#errorBox").html("<i class='fa fa-warning'></i>" + "Merchant id is mandatory!").removeClass("success-found  hidden").addClass("error-found ");
                        	return;
                	}
                }
                $scope.total_transfer = get_formatted_data(0, AMOUNT);
                total_transferred_amt = 0;
                if ($scope.fpoper_tab) {
                    var merch_id = $('#auto').val();
                    if (merch_id == undefined || merch_id == null || merch_id == "") {
                        authObj.merchant_id = "";
                    } else {
                        authObj.merchant_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
                    }
                }
            }
            if ($scope.tran_list.length > 1) {
                $scope.more_exists_loading = true;
            }
            if (isEmpty($scope.status) || $scope.status == "S") {
                $scope.transfer_amount = true;
            }
            if (!(isEmpty($scope.urn) && isEmpty($scope.request_id) && isEmpty($scope.bank_reference))) {
                $scope.transfer_amount = false;
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/funds/transfer/enquire/list",
                data: JSON.stringify(authObj),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.more_exists_loading = false;
                $scope.loading = false;
                if (response.data.resp_code == "0000") {
                    if (($scope.status == "F" || $scope.status == "P" || $scope.status == "G" || isEmpty($scope.status))&&$scope.fpoper_tab) {
                        $scope.hide_button = false;
                    }

                    if ($scope.search_flag == true) {
                        $scope.total_transfer = get_formatted_data(response.data.total_transfer_amount, AMOUNT);
                    }
                    if (response.data.more_exists == "Y") {
                        authObj.last_index = response.data.last_index;
                        $scope.more_exists = true;
                    }

                    var tran_list = response.data.tran_list;
                    for (var i in tran_list) {
                        if (tran_list[i].status == "S") {
                            if (tran_list[i].bpi_status == "F") {
                                tran_list[i].status_desc = "Failed at beneficiary bank";
                                tran_list[i].failure_reason = tran_list[i].bpi_bank_resp_msg;
                                tran_list[i].reverse = true;
                                tran_list[i].result = false;
                            } else if (tran_list[i].bpi_status == "S") {
                                tran_list[i].status_desc = " Transferred Successfully";
                                tran_list[i].failure_reason = "";
                                total_transferred_amt += tran_list[i].transfer_amount;
                                //console.log("amount" + total_transferred_amt);
                            } else if (tran_list[i].bpi_status == "D") {
                                tran_list[i].status_desc = "Deferred to next working Day";
                                tran_list[i].failure_reason = "";
                            } 
                            else if (tran_list[i].bpi_status == "R") {
                            	if(tran_list[i].retried_flag == "Y"){
                            	tran_list[i].status_desc = "Retried with NEFT";	
                            	}else{
                                tran_list[i].status_desc = "Reversed Transaction";
                            	}
                                if (tran_list[i].bpi_bank_resp_msg != "Successful") {
                                    tran_list[i].failure_reason = tran_list[i].bpi_bank_resp_msg;
                                }
                            } else if (tran_list[i].bpi_status == "B" && $scope.fpoper_tab == true) {
                                tran_list[i].status_desc = "Blocked for recovery";
                            } else {
                                if ((tran_list[i].bpi_status == "G" || isEmpty(tran_list[i].bpi_status)) && $scope.fpoper_tab == true) {
                                    tran_list[i].status_desc = "Pending with FP";
                                    tran_list[i].retry = true;
                                } else if (tran_list[i].bpi_status == "I" && $scope.fpoper_tab == true) {
                                    tran_list[i].status_desc = "Awaiting Response";
                                    tran_list[i].check_status = true;
                                } else {
                                    tran_list[i].status_desc = "Pending with Bank";
                                    tran_list[i].check_status = true;
                                }
                                tran_list[i].failure_reason = "";
                                tran_list[i].reverse = true;
                                tran_list[i].result = false;
                            }
                            if (tran_list[i].bank_reference == null || tran_list[i].bank_reference == "") {
                                tran_list[i].bank_ref = tran_list[i].utr_number;
                            } else {
                                tran_list[i].bank_ref = tran_list[i].bank_reference;
                            }
                        }
                        if (tran_list[i].status == "I") {
                            tran_list[i].status_desc = "Pending Process";
                            tran_list[i].failure_reason = "";
                        }
                        if (tran_list[i].status == "F") {
                            tran_list[i].status_desc = "Insufficient Wallet Balance";
                            tran_list[i].failure_reason = tran_list[i].response_msg;
                        }
                        if (tran_list[i].payee_addnl_info != null) {
                            var payeeAdnlInfoArr = tran_list[i].payee_addnl_info.split("#");
                            tran_list[i].acct_name = payeeAdnlInfoArr[1];
                            if (payeeAdnlInfoArr[0] == "N") {
                                tran_list[i].tran_type = "NEFT";
                            } else if(payeeAdnlInfoArr[0] == "I"){
                                tran_list[i].tran_type = "IMPS";
                            }else{
                            	tran_list[i].tran_type = "RTGS";
                            }
                        }
                        if (tran_list[i].payee_address != null) {
                            var payeeAddr = tran_list[i].payee_address.split("#");
                            tran_list[i].ifsc_code = payeeAddr[0];
                            tran_list[i].acct_number = payeeAddr[1];
                        }
                        
                        tran_list[i].remarks = get_formatted_data(tran_list[i].note);
                        tran_list[i].transfer_amount_for = get_formatted_data(tran_list[i].transfer_amount, AMOUNT, FUNC_GET_AMT);
                        tran_list[i].fees_for = get_formatted_data(tran_list[i].fee, AMOUNT, FUNC_GET_AMT);
                        tran_list[i].invoice_date_for = get_formatted_data(tran_list[i].invoice_date_str, DATE_TIME);
                    }
                    if(tran_list.length >= 20){
                    	$scope.tran_list = $scope.tran_list.concat(tran_list);
                    }else{
                        $timeout(function() {
                        	$scope.tran_list = $scope.tran_list.concat(tran_list);
                        }, 50);
                    }
                    $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                } else if (response.data.resp_code == "7286") {
                    $scope.more_exists_loading = false;
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + "No records found for this criteria").removeClass("success-found  hidden").addClass("error-found ");
                } else {
                    $scope.more_exists_loading = false;
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.loading = false;
            }, function myError(response) {
                $scope.more_exists_loading = false;
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                $scope.loading = false;
            });
        };
        $scope.clearForm = function() {
            $route.reload();
        }
        $scope.displayModalWindow = function(rev_charges_flag) {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.hide_error_table = true;
            $scope.reverse_flg = false;
            $scope.reverse_with_chrg = false;
            if (rev_charges_flag == 'Y') {
                $scope.reverse_flg = true;
            } else {
                $scope.reverse_with_chrg = true;
            }
            $scope.disable_flag = false;
            var arr = [];
            $scope.arr_listx = [];
            var i = 0;
            for (var e of edit_List.values()) {
                var temp_list = new Object();
                temp_list.instn_id = e.instn_id;
                temp_list.utr_number = e.utr_number;
                temp_list.reference = e.reference;
                temp_list.bank_ref = e.bank_ref;
                arr.push(temp_list);
                i++;
            }

            $scope.arr_listx = arr;
        };
        $scope.reverse_fn = function(rev_charges_flag) {
            $scope.hide_error_table = true;
            $scope.disable_flag = false;
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.M_loading = true;
            var tran_arr = [];
            var json_obj = {};
            for (var e of $scope.arr_listx) {
                if (!json_obj.hasOwnProperty(e.utr_number)) {
                    json_obj[e.utr_number] = 1;
                    var temp_list = new Object();
                    temp_list.urn = e.utr_number;
                    tran_arr.push(temp_list);
                }
            }
            var obj = Object.create(null);
            obj.request = [];
            obj.request = tran_arr;
            if (rev_charges_flag == 'Y') {
                obj.rev_charges = 'Y';
            }
            console.log(JSON.stringify(obj));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/bulk/cashout/reversal",
                data: JSON.stringify(obj),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.loading = false;
                $scope.reversed_flg = true;
                $scope.disable_flag = true;
                if (response.data.resp_code == "7000") {
                     $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Successfully Reversed Transaction").removeClass("error-found  hidden").addClass("success-found ");
                } else if ((response.data.error_count > 0 && response.data.success_count > 0) ||
                    (response.data.success_count == 0)) {

                    $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Transactions Reversed successfully with " + response.data.success_count + " success record(s) and " + response.data.error_count + "record(s) have failed. Refer the following table for errors:").removeClass("error-found  hidden").addClass("success-found ");
                    $scope.hide_error_table = false;
                    $scope.err_list = response.data.request;
                } else {
                    $("#M_errorBox").html(response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                    $scope.reversed_flg = false;
                }
                edit_List.clear();
                $scope.M_loading = false;

            }, function myError(response) {
                $("#M_errorBox").html(" Internal server error!").removeClass("success-found  hidden").addClass("error-found ");
                $timeout(function() {
                    $scope.M_loading = false;
                    $scope.reversed_flg = false;
                });
            });

        };
        $scope.closeModal = function() {
            if ($scope.reversed_flg == true) {
                $timeout(function() {
                    $route.reload();
                }, 500);

            }
            $scope.reverse_flg = false;
            $scope.reverse_with_chrg = false;
        };
        $scope.checkStatus = function(index) {
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.loading = true;
            var obj = Object.create(null);
            obj.urn = $scope.tran_list[index].utr_number;
            console.log(obj.urn);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/check/bpi/status/qry",
                data: JSON.stringify(obj),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.loading = false;
                if (response.data.resp_code == "7000") {
                    $scope.commonFunctionForRereshingStatus(response, index);
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal server error!").removeClass("success-found  hidden").addClass("error-found ");
                $timeout(function() {
                    $scope.loading = false;
                });

            });
        }
        $scope.retryCashout = function(index) {
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.loading = true;
            var obj = Object.create(null);
            obj.urn = $scope.tran_list[index].utr_number;
            console.log(obj.urn);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/repeat/cashout",
                data: JSON.stringify(obj),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.loading = false;
                if (response.data.resp_code == "7000") {
                    $scope.commonFunctionForRereshingStatus(response, index, 'Y');
                } else if (response.data.resp_code == "7444") {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + "Retry again after some time!").removeClass("success-found  hidden").addClass("error-found ");
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal server error!").removeClass("success-found  hidden").addClass("error-found ");
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        }
        $scope.commonFunctionForRereshingStatus = function(response, index, retry) {
            var status_desc;
            var action_flg;
            var check_status;
            var reverse_flg;
            console.log(response.data.status);
            if (response.data.status == "F") {
                status_desc = "Failed at beneficiary bank";
                action_flg = false;
                reverse_flg = true;

            } else if (response.data.status == "S") {
                status_desc = "Transferred Successfully";
                console.log("succsess")
                action_flg = false;
                reverse_flg = false;

            } else if (response.data.status == "D") {
                status_desc = "Deferred to next working Day";
                action_flg = false;
                reverse_flg = true;
            } else if (response.data.status == "R") {
                status_desc = "Reversed Transaction";
                action_flg = false;
                reverse_flg = false;

            } else {
                if (response.data.status == "G") {
                    status_desc = "Pending with FP";
                } else {
                    status_desc = "Pending with Bank";
                    if (retry == 'Y') {
                        check_status = true;
                        action_flg = false;
                    } else {
                        action_flg = true;
                    }
                    reverse_flg = true;
                }
            }
            var u = index;
            var l = index + 1;
            var count = 0;
            var updated_record1 = $scope.tran_list[u];
            console.log(status_desc);
            updated_record1.status_desc = status_desc;
            if (retry == 'Y') {
                updated_record1.retry = action_flg;
                updated_record1.check_status = check_status;

            } else {
                updated_record1.check_status = action_flg;
            }
            updated_record1.reverse = reverse_flg;
            console.log(index);
            $scope.tran_list.splice(index, 1, updated_record1);

            while (u >= 0) {
                if (u >= 0 && $scope.tran_list[u].utr_number == $scope.tran_list[index].utr_number) {
                    var updated_record = $scope.tran_list[u];
                    updated_record.status_desc = status_desc;
                    //updated_record.check_status = check_status;
                    if (retry == 'Y') {
                        //                      console.log("hello");
                        updated_record.retry = action_flg;
                        updated_record.check_status = check_status;

                    } else {
                        updated_record.check_status = action_flg;
                    }
                    updated_record.reverse = reverse_flg;
                    $scope.tran_list.splice(u, 1, updated_record);
                    //                  console.log("matched" + u);
                } else {
                    break;
                }
                count++;
                //                console.log(count);
                u--;

            }

            while (l < $scope.tran_list.length) {
                if (l < $scope.tran_list.length && $scope.tran_list[l].utr_number == $scope.tran_list[index].utr_number) {
                    var updated_record = $scope.tran_list[l];
                    updated_record.status_desc = status_desc;
                    //updated_record.check_status = check_status;
                    if (retry == 'Y') {
                        updated_record.retry = action_flg;
                        updated_record.check_status = check_status;

                    } else {
                        updated_record.check_status = action_flg;
                    }
                    $scope.tran_list.splice(l, 1, updated_record);
                    console.log("matched" + l);

                } else {
                    break;
                }
                count++;
                //            console.log(count);
                l++;
            }
        };

        function cb(start, end) {
            $scope.date_range_start = start.format('YYYY-MM-DD HH:mm:ss');
            $scope.date_range_end = end.format('YYYY-MM-DD HH:mm:ss');
            $('#reportrange span').html(start.format('DD-MM-YYYY HH:mm:ss') + ' to ' + end.format('DD-MM-YYYY  HH:mm:ss'));
        }
        $(function() {

            cb(setDateStartForMoment(moment()).subtract(0, 'days'), setDateEndForMoment(moment()));

            $('#reportrange').daterangepicker({
                "timePicker": true,
                "timePicker12Hour": false,
                "timePickerSeconds": true,
                "timePickerIncrement": 1,
                "startDate": setDateStartForMoment(moment()),
                "endDate": setDateEndForMoment(moment()),
                "ranges": {
                    'Today': [setDateStartForMoment(moment()), setDateEndForMoment(moment())],
                    'Yesterday': [setDateStartForMoment(moment()).subtract(1, 'days'), setDateEndForMoment(moment()).subtract(1, 'days')],
                    'Last 7 Days': [setDateStartForMoment(moment()).subtract(6, 'days'), setDateEndForMoment(moment())],
                    'Last 30 Days': [setDateStartForMoment(moment()).subtract(29, 'days'), setDateEndForMoment(moment())],
                    'This Month': [setDateStartForMoment(moment()).startOf('month'), setDateEndForMoment(moment()).endOf('month')],
                    'Last Month': [setDateStartForMoment(moment()).subtract(1, 'month').startOf('month'), setDateEndForMoment(moment()).subtract(1, 'month').endOf('month')]
                }

            }, cb);
        });
    }]);