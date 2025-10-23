angular.module('theme.demos.HoldSettlementAmount', ['datatables', 'datatables.buttons'])
    .controller('HoldEPGSettlementAmountCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
        $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5),
            DTColumnDefBuilder.newColumnDef(6).notSortable(),
            DTColumnDefBuilder.newColumnDef(7).notSortable()
        ];
        $scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', false).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5)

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
        $scope.merchant_name = "";
        $scope.disable = true;

        $scope.settings = {
            selectAll: false,
            commentAll: ""
        };
        var amt = 0;
        var action_List = new Map();
        //var multiple_update_modal_list = new Map();
        var unsettled_tran = Object.create(null);

        $scope.$watch('settings.commentAll', function(newVal, oldVal) {
            if (newVal == oldVal) {
                return;
            }
            var api = $scope.dtInstance.DataTable;
            api.rows({
                search: 'applied'
            }).every(function() {
                if ($scope.tran_list[this.index()].result == true) {
                    $scope.tran_list[this.index()].comment = $scope.settings.commentAll;
                    $scope.addComment($scope.tran_list[this.index()].result, $scope.tran_list[this.index()].comment, this.index());
                }
            });
            $scope.dtInstance.DataTable.draw();
        });

        $scope.$watch('settings.selectAll', function(newVal, oldVal) {
            if (newVal == oldVal) return;
            var api = $scope.dtInstance.DataTable;
            api.rows({
                search: 'applied'
            }).every(function() {
                $scope.tran_list[this.index()].result = $scope.settings.selectAll;
                $scope.modifyForm_Data_modal_wr($scope.tran_list[this.index()].result, this.index());
            });
            $scope.sum();
            $scope.dtInstance.DataTable.draw();
        });
        $scope.init = function() {
            $scope.loading = false;
            $scope.hide_flag = false;
            $scope.total_amt = get_formatted_data(amt, AMOUNT);
            $scope.hide_hold_flag = true;
            $scope.hide_release_flag = true;
            $scope.more_exists = false;
            $scope.hold_flag = false;
            $scope.hold_rem_hide = true;
            $scope.rel_rem_hide = true;

        };
        $scope.clear_commentAll = function() {
            if ($scope.settings.selectAll == false) {
                $scope.settings.commentAll = "";
            }
        }
        $scope.modifyForm_Data_modal = function(result, index) {
            $scope.modifyForm_Data_modal_wr(result, index);
            $scope.sum();
        }
        $scope.modifyForm_Data_modal_wr = function(result, index) {
            $("#errorBox").html("").removeClass("error-found").addClass("hidden");

            if (result == true) {
                $scope.disable_update_flag = false;
                $scope.Form_Datatobeadded = angular.copy($scope.tran_list[index]);
                $scope.Form_Datatobeadded.index = index;
                if ($scope.settings.selectAll == true) {
                    $scope.tran_list[index].comment = $scope.settings.commentAll;
                }
                $scope.Form_Datatobeadded.comment = "";
                action_List.set(index, $scope.Form_Datatobeadded);
                if (action_List.size > 50) {
                    $scope.disable_update_flag = true;
                    $("#errorBox").html(get_formatted_data("Cannot Select more than 50 records!", MESSAGE, '', FAILURE)).removeClass("success-found  hidden").addClass("error-found ");
                }
            } else {
                $scope.not_selected_flag = true;
                action_List.delete(index);
                $scope.tran_list[index].comment = "";
                //$scope.tran_list[index].comment = "";

                if (action_List.size == 0) {
                    $scope.disable_update_flag = true;
                } else {
                    $scope.disable_update_flag = false;
                }
            }
        };
        $scope.sum = function() {
            var sum = 0;
            for (var e of action_List.values()) {
                sum = sum + e.invoice_amt;
            }
            $scope.total_amt = get_formatted_data(sum, AMOUNT);
        };

        $scope.addComment = function(result, value, index) {
            if (result == true) {
                $scope.disable_update_flag = false;
                $scope.Form_Datatobeadded = angular.copy($scope.tran_list[index]);
                $scope.Form_Datatobeadded.index = index;
                $scope.Form_Datatobeadded.comment = value;
                action_List.set(index, $scope.Form_Datatobeadded);
                if ($scope.Form_Datatobeadded.comment.length > 200) {

                    $("#errorBox").html(get_formatted_data("Remarks size is too large !", MESSAGE, '', FAILURE)).removeClass("success-found  hidden").addClass("error-found ");

                }
            }
        };

        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_name);
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX,
            "minLength": 2
        });

        $scope.fetchRecord = function(x) {
            $scope.more_exists = false;
            $scope.hold_rem_hide = true;
            $scope.rel_rem_hide = true;

            if (x == 'U') {
                $scope.disable_update_flag = true;
                action_List.clear();
                $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                $scope.settings.selectAll = false;
                $scope.hide_hold_flag = true;
                $scope.hide_release_flag = true;
                $scope.settings.commentAll = "";
                $scope.tran_list = [];
                action_List.clear();
                $scope.total_amt = get_formatted_data(0, AMOUNT);

                if (!($scope.isSet($scope.action))) {

                    $("#errorBox").html(get_formatted_data("Choose action to be performed !", MESSAGE, '', FAILURE)).removeClass("success-found  hidden").addClass("error-found ");

                    return;
                }
                if (!($scope.isSet($scope.merchant_name) || $scope.isSet($scope.payment_reference))) {
                    $("#errorBox").html(get_formatted_data("Either merchant name/id or payment reference is mandatory", MESSAGE, '', FAILURE)).removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                if ($scope.amount < 0) {
                    $("#errorBox").html(get_formatted_data("Amount cannot be negative !", MESSAGE, '', FAILURE)).removeClass("success-found  hidden").addClass("error-found ");

                    return;
                }

                if ($scope.isSet($scope.merchant_name)) {
                    unsettled_tran.merch_id = $scope.merchant_name.split(" ")[0];
                }
                unsettled_tran.status_flg = $scope.action;
                unsettled_tran.payment_reference = $scope.payment_reference;
                unsettled_tran.amount = $scope.amount;
                unsettled_tran.tran_start_date = $scope.date_range_start;
                unsettled_tran.tran_end_date = $scope.date_range_end;

                if ($scope.isSet($scope.payment_reference)) {
                    unsettled_tran.merch_id = "";
                    unsettled_tran.amount = "";
                    unsettled_tran.tran_start_date = "";
                    unsettled_tran.tran_end_date = "";
                }
                unsettled_tran.last_index = "";
                $scope.disable_submit = true;
            }
            $scope.loading = true;
            if ($scope.tran_list.length > 1) {
                $scope.more_exists_loading = true;
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/unsettled/trans/list",
                data: JSON.stringify(unsettled_tran),
                dataType: 'json'
            }).then(function mySuccess(response) {
                $scope.loading = false;
                $scope.disable_submit = false;
                if (response.data.resp_code == "7000") {
                    if (unsettled_tran.status_flg == 'H') {
                        $scope.hide_hold_flag = false;
                    } else {
                        $scope.hide_release_flag = false;
                    }
                    // $scope.disable_update_flag = true;
                    var arr_list = Object.create(null);
                    arr_list = response.data.requests;

                    if (response.data.more_exists == "Y") {
                        unsettled_tran.last_index = response.data.last_index;
                        $scope.more_exists = true;
                        $("#tbl_footer").text("More data exists.");
                    }

                    var arr = [];
                    for (var i in arr_list) {

                        arr_list[i].result = false;
                        arr_list[i].amount = get_formatted_data(arr_list[i].invoice_amt, AMOUNT);
                        arr_list[i].payment_date_str = get_formatted_data(arr_list[i].payment_date, DATE);
                        arr_list[i].comment = "";
                        if ($scope.action == 'R') {
                            $scope.hold_rem_hide = false;
                            console.log(i);
                            console.log(arr_list[i].payment_reference);
                            var hold_rel_remark = JSON.parse(arr_list[i].hold_rel_remarks);
                            console.log(arr_list[i].hold_rel_remarks);
                            if (hold_rel_remark != null) {
                                arr_list[i].hold_remark = hold_rel_remark.hold_remarks;
                            }
                            console.log(arr_list[i].hold_remark);
                        } else {

                            $scope.rel_rem_hide = false;
                            console.log(i);
                            console.log(arr_list[i].payment_reference);
                            var hold_rel_remark = JSON.parse(arr_list[i].hold_rel_remarks);
                            console.log(arr_list[i].hold_rel_remarks);
                            if (hold_rel_remark != null) {
                                arr_list[i].rel_remark = hold_rel_remark.release_remarks;
                            }
                            console.log(arr_list[i].hold_remark);

                        }
                        arr.push(arr_list[i]);
                    }
                    $scope.tran_list = $scope.tran_list.concat(arr);
                } else {
                    $scope.loading = false;
                    $scope.more_exists_loading = false;
                    $("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("success-found  hidden").addClass("error-found ");

                }

                $timeout(function() {
                    $scope.loading = false;
                    $scope.more_exists_loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html(get_formatted_data(" Internal server error!", MESSAGE, '', FAILURE)).removeClass("success-found  hidden").removeClass("hidden");

                $timeout(function() {
                    $scope.loading = false;
                    $scope.more_exists_loading = false;
                    $scope.disable_submit = false;
                });
            });
        };

        $scope.displayHoldReleasetransaction = function() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.hide_error_table = true;
            $scope.modal_total_amt = $scope.total_amt;
            // multiple_update_modal_list.clear();
            $scope.disable_flag = false;
            var arr = [];

            $scope.arr_listx = [];
            var i = 0;
            for (var e of action_List.values()) {
                var temp_list = new Object();
                temp_list.merchant_id = e.merchant_id;
                temp_list.payment_reference = e.payment_reference;
                temp_list.payment_date_str = e.payment_date_str;
                temp_list.amount = e.amount;
                temp_list.result = true;
                temp_list.invoice_amt = e.invoice_amt;
                temp_list.comment = e.comment;
                arr.push(temp_list);
                i++;
            }

            $scope.arr_listx = arr;
        };
        $scope.holdTransaction = function() {

            $scope.hide_error_table = true;
            $scope.hold_flag = false;
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.M_loading = true;
            var tran_arr = [];
            for (var e of $scope.arr_listx) {
                var temp_list = new Object();
                temp_list.payment_reference = e.payment_reference;
                temp_list.remarks = e.comment;
                tran_arr.push(temp_list);
            }
            var obj = Object.create(null);
            obj.payment_list = [];
            obj.payment_list = tran_arr;
            obj.txn_type = $scope.action;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/hold/release/trans",
                data: JSON.stringify(obj),
                dataType: 'json'
            }).then(function mySuccess(response) {
                $scope.M_loading = false;
                $scope.hold_flag = true;
                if (response.data.resp_code == "0000") {
                    if (response.data.failed_record == 0) {
                        if ($scope.action == 'H') {
                            $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Successfully held the transactions").removeClass("error-found  hidden").addClass("success-found ");
                        }
                        if ($scope.action == 'R') {
                            $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Succesfully released the transaction").removeClass("error-found  hidden").addClass("success-found ");
                        }
                    } else if ((response.data.failed_record > 0 && response.data.success_record > 0) ||
                        (response.data.success_record == 0)) {

                        $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Request processed successfully with " + response.data.success_record + " success record(s) and " + response.data.failed_record + "record(s) have failed. Refer the following table for errors:").removeClass("error-found  hidden").addClass("success-found ");
                        $scope.hide_error_table = false;

                        $scope.disable_flag = true;
                        var arr_list = Object.create(null);
                        arr_list = response.data.payment_err_list;
                        $scope.err_list = arr_list;
                    }
                } else {
                    $("#M_errorBox").html(response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }

            }, function myError(response) {
                $("#errorBox").html(" Internal server error!").removeClass("success-found  hidden").addClass("error-found ");
                $timeout(function() {
                    $scope.M_loading = false;
                    $scope.hold_flag = true;
                });
            });
        }

        $scope.isSet = function(input) {
            if (input == undefined || input == null || input == "") {
                return false;
            }
            return true;
        };
        $scope.closeModal = function() {
            if ($scope.hold_flag == true) {
                $timeout(function() {
                    $route.reload();
                }, 500);

            }
        };
        $scope.clearForm = function() {
            $timeout(function() {
                $route.reload();
            }, 500);
        }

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