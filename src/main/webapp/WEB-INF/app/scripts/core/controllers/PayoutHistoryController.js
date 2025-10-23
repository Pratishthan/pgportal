angular.module('theme.demos.payoutTranHistory', ['datatables', 'datatables.buttons'])
    .controller('PayoutHistoryController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
        $scope.init = function() {
            $rootScope.bindDataTable($("#tabletoolsPayout"));
            $scope.initializeDetailTable();			
			      $rootScope.tabletoolsPayout.column(13).visible(false);
        };

        $rootScope.recompile = function() {
            $compile($(".relcomplieNeeded1"))($scope);
            $(".relcomplieNeeded1").removeClass("relcomplieNeeded1").addClass("compileDone");
            $compile($(".relcomplieNeeded"))($scope);
            $(".relcomplieNeeded").removeClass("relcomplieNeeded").addClass("compileDone");
        };
        $("#tabletoolsPayout").on('click', function(e) {
            $rootScope.recompile();
        });
        $scope.initializeDetailTable = function() {
            $rootScope.tabletoolsPayout_detail = $("#tabletoolsPayoutDetail").DataTable();
            new $.fn.dataTable.Buttons($rootScope.tabletoolsPayout_detail, {
                "buttons": [
                    {
	                    extend: 'excel',
	                    title: 'excel',
	                    exportOptions: {
	                    	columns: ['th:not(.noExport)']
	                    }
	                },{
	                    extend: 'csv',
	                    title: 'csv',
	                    exportOptions: {
	                    	columns: ['th:not(.noExport)']
	                    }
	                }, {
	                    extend: 'print',
	                    title: 'print',
	                    exportOptions: {
	                    	columns: ['th:not(.noExport)']
	                    }
	                }
                ],
                "aaSorting": []
            });
            $('#panel-tabletools1 #panel-ctrls').append($('#tabletoolsPayoutDetail_filter').addClass("pull-right"));
            $('#panel-tabletools1 #panel-ctrls  #tabletoolsPayoutDetail_filter').find("label").addClass("panel-ctrls-center");
            $('#panel-tabletools1 #panel-ctrls ').append("<i class='separator pull-right '></i>");
            $('#panel-tabletools1 #panel-ctrls ').append($('#tabletoolsPayoutDetail_length').addClass("pull-right"));
            $('#panel-tabletools1 #panel-ctrls  #tabletoolsPayoutDetail_length label').addClass("mb0");
            $('#panel-tabletools1 #panel-ctrls ').append("<i class='separator pull-right '></i>");
            $($rootScope.tabletoolsPayout_detail.buttons().container()).appendTo('#panel-tabletools1 .panel-ctrls').addClass("pull-right mt10");

            $('#panel-tabletools .panel-footer').append($(".dataTable+.row"));
            $('.dataTables_paginate>ul.pagination').addClass("pull-right");
            $("#hidden_table").addClass("hidden");
            $rootScope.tabletoolsPayout_detail.column(16).visible(false);
            $rootScope.tabletoolsPayout_detail.column(15).visible(false);
            $rootScope.tabletoolsPayout_detail.column(14).visible(false);
            $rootScope.tabletoolsPayout_detail.column(13).visible(false);
            $rootScope.tabletoolsPayout_detail.column(12).visible(false);
            $rootScope.tabletoolsPayout_detail.column(11).visible(false);
        }
        $scope.changeCurrencyFormat = function(x) {
            return $rootScope.changeCurrencyFormat(x);
        };
        $scope.SearchMerchant = function() {
            console.log($("#auto").val());
            $rootScope.SearchMerchant($("#auto").val());
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX
        });
        $('input.toggle-vis').on('click', function(e) {
            console.log(e)
            var data_column_number = $(this).attr('data-column');
            var column;
            if (data_column_number < 20) {
                column = $rootScope.tabletoolsPayout.column($(this).attr('data-column'));
            } else {
                column = $rootScope.tabletoolsPayout_detail.column(data_column_number % 20);
            }
            column.visible(!column.visible());
        });
        $scope.loading = false;

        $scope.submitDate = function(request_type) {
            if (request_type == undefined || request_type == null) {
                $("#payoutDetail_entries").css("display", "none");
                $("#hidden_table").addClass("hidden");
                $("#errorBox").html(" ");
                $scope.payoutInq = Object.create(null);
                $scope.payoutInq.name = "merchant_inquire_payout";
                $scope.payoutInq.ver = 1;
                $scope.payoutInq.msg_ver = "1.0";
                $scope.payoutInq.instn_id = $cookies['xinstn_id'];
                $scope.payoutInq.device_id = $cookies['xdevice_id'];
                $scope.payoutInq.user_id = $cookies['xuser_id'];
                $scope.payoutInq.fmt_user_id = $cookies['xfmt_user_id'];
                $scope.payoutInq.token = $cookies['xtoken'];
                var merch_id = $('#auto').val();
                $scope.totalPayoutForTheDay = 0;
                merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
                if (merch_id != undefined && merch_id != null && merch_id != "") {
                    $scope.payoutInq.merchant_list = [];
                    $scope.payoutInq.merchant_id_list = [];
                    $scope.payoutInq.merchant_list.push(merch_id);
                    $scope.payoutInq.merchant_id_list.push(merch_id);
                    $scope.payoutInq.merchant_id = merch_id;
                }
                $scope.payoutInq.device_type = "7";
                var dates = $("#date_range").html().replace(" to ", ",").split(",");
                if (dates[1] != undefined) {
                    $scope.payoutInq.payout_start_date = dates[0];
                    $scope.payoutInq.payout_end_date = dates[1];
                } else {
                    var date = $.datepicker.formatDate('yy-mm-dd', new Date());
                    $scope.payoutInq.payout_start_date = date;
                    $scope.payoutInq.payout_end_date = date;
                }
                if (dates[1] != undefined && $rootScope.tabletoolsPayout.rows() != undefined && $rootScope.tabletoolsPayout.rows() != null) {
                    $rootScope.tabletoolsPayout.rows().remove().draw();
                }
            }
            console.log(JSON.stringify($scope.payoutInq));

            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];

            $scope.loading = true;
            $("#submit").prop('disabled', true);

            
            $http({
                method: "POST",
                url: path + "/account/transfers/inquire",
                data: JSON.stringify($scope.payoutInq),
                dataType: 'json'
            }).then(function mySucces(response) {
                $("#submit").prop('disabled', false);
                $scope.loading = false;
                //console.log(JSON.stringify(response));
                if (response.data.resp_code == "7000") {
                    console.log(JSON.stringify(response.data));
                    console.log("result"+response.data.resp_code);
                    $scope.u_data = response.data.transaction_list;
                    for (var i = 0; i < $scope.u_data.length; i++) {
                        if ($scope.u_data[i].opening_bal_dr_cr_ind == "D") {
                            $scope.u_data[i].opening_bal = "-" + $scope.u_data[i].opening_bal;
                        }
                        if ($scope.u_data[i].closing_bal_dr_cr_ind == "D") {
                            $scope.u_data[i].closing_bal = "-" + $scope.u_data[i].closing_bal;
                        }
                        
                        if ($scope.u_data[i].cr_dr_ind == "D") {
                            $scope.u_data[i].tran_amt = '-' + $scope.u_data[i].tran_amt;
                            $scope.totalPayoutForTheDay -= parseFloat($scope.u_data[i].tran_amt);
                        } else {
                            $scope.totalPayoutForTheDay += parseFloat($scope.u_data[i].tran_amt);
                        }
                        if ($scope.u_data[i].adj_amount_dr_cr_ind == "D") {
                            $scope.u_data[i].adj_amount_formed = "-" + $scope.u_data[i].adj_amount;
                            $scope.totalPayoutForTheDay -= $scope.u_data[i].adj_amount;
                        }
                        if ($scope.u_data[i].adj_amount_dr_cr_ind == "C") {
                            $scope.u_data[i].adj_amount_formed = $scope.u_data[i].adj_amount;
                            $scope.totalPayoutForTheDay += $scope.u_data[i].adj_amount;
                        }
                        $rootScope.tabletoolsPayout.row.add([
                            '' /*get_formatted_data($scope.u_data[i],LINK, FUNC_GET_PAYOUT_DETAIL_ON_UTR)*/ ,
                            get_formatted_data($scope.u_data[i].fp_ref),
                            get_formatted_data($scope.u_data[i].bank_utr),
                            get_formatted_data($scope.u_data[i].merchant_id),
                            get_formatted_data($scope.u_data[i].merchant_name),
                            get_formatted_data($scope.u_data[i].opening_bal, AMOUNT),
                            get_formatted_data($scope.u_data[i].closing_bal, AMOUNT),
                            get_formatted_data($scope.u_data[i], LINK, FUNC_GET_PAYOUT_DETAIL_ON_AMT),
                            get_formatted_data($scope.u_data[i].adj_amount, AMOUNT),
                            get_formatted_data($scope.u_data[i].payout_for_date, DATE),
                            get_formatted_data($scope.u_data[i].tran_date, DATE),
                            '<span data-toggle="tooltip" class="relcomplieNeeded1" data-placement="left" tooltip-smart=true title= "' + $scope.u_data[i].remarks + '" tooltip-placement="left">...<button type="button" data-toggle="modal" class="relcomplieNeeded1" ng-click="modifyForm_data(' + i + ')" data-target="#EPIFRemarksUpdate" style="background-color: #e0e0e0; border-color: #e0e0e0"class="btn"><i class="fa fa-edit"></i></button></span>',
                            '<a class="fa fa-external-link relcomplieNeeded1" data-toggle="modal" data-target="#bank_detail_modal" ng-click="fetch_bank_detail(' + $scope.u_data[i].urn + ')"></a>',
							get_formatted_data($scope.u_data[i].remarks)
                        ]).draw();
                    }
                    $rootScope.recompile();
                    $scope.totalPayoutForTheDay = get_formatted_data(parseFloat($scope.totalPayoutForTheDay).toFixed(2), AMOUNT, FUNC_GET_AMT);
                    $scope.totalPayoutShow = true;
                    $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                    $rootScope.tabletoolsPayout.on('order.dt search.dt', function() {
                        $rootScope.tabletoolsPayout.column(0, {
                            search: 'applied',
                            order: 'applied'
                        }).nodes().each(function(cell, i) {
                            cell.innerHTML = i + 1;
                        });
                    }).draw();
                    if (response.data.more_exists == "Y") {
                        $scope.payoutInq.last_index = response.data.last_index;
                        $scope.submitDate("R");
                    }
                } else {
                    $scope.u_data = null;
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found hidden").addClass("error-found");
                }

            }, function myError(response) {
                $scope.loading = false;
                $("#submit").prop('disabled', false);
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                console.log(JSON.stringify(response));
            });
        };
        $scope.transfer_type = {
            "N": "NEFT",
            "I": "IMPS",
            "X": "FUND TRANSFER",
            "R": "RTGS",
            "F": "INTERNAL FUND TRANSFER"
        };
        $scope.cr_dr_type = {
            "C": "Credit",
            "D": "Debit"
        };
        $scope.fetch_bank_detail = function(utr_num) {
            var request_obj = Object.create(null);
            request_obj.instn_id = $cookies['xinstn_id'];
            request_obj.device_id = $cookies['xdevice_id'];
            request_obj.user_id = $cookies['xuser_id'];
            request_obj.fmt_user_id = $cookies['xfmt_user_id'];
            request_obj.token = $cookies['xtoken'];
            request_obj.utr_number = utr_num;
            request_obj.is_explode = true;
            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            //console.log(JSON.stringify($scope.payoutIndInq));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.bank_detail_loading = true;
            $("#bank_detail_table > tbody").empty();
            $http({
                method: "POST",
                url: path + "/split/payout/inquire",
                data: JSON.stringify(request_obj),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.bank_detail_loading = false;
                console.log(JSON.stringify(response));
                $scope.tran_list = response.data.tran_list;
                console.log(JSON.stringify($scope.tran_list));
                if (response.data.resp_code == "7000") {
                    $scope.total_amount = 0;
                    for (var i = 0; i < $scope.tran_list.length; i++) {
                    	if(($scope.tran_list[i].payment_amt_dr_cr_ind =="D")){
                    		$scope.tran_list[i].payment_amt_formatted = "-" + $scope.tran_list[i].payment_amt ;
                    	}else{
                    		$scope.tran_list[i].payment_amt_formatted = $scope.tran_list[i].payment_amt ;
                    	}
                    	if(($scope.tran_list[i].adj_amt_dr_cr_ind =="D")){
                    		$scope.tran_list[i].adj_amt_formatted = "-" + $scope.tran_list[i].adj_amt ;
                    	}else{
                    		$scope.tran_list[i].adj_amt_formatted = $scope.tran_list[i].adj_amt ;
                    	}
                        $('#bank_detail_table tbody').append(
                            '<tr>' +
                            '<td>' + get_formatted_data($scope.tran_list[i].ben_bank_account_num) + '</td>' +
                            '<td>' + get_formatted_data($scope.tran_list[i].ifsc_code) + '</td>' +
                            '<td>' + get_formatted_data($scope.tran_list[i].instn_id) + '</td>' +
                            '<td>' + get_formatted_data($scope.tran_list[i].beneficiary_name) + '</td>' +
                            '<td>' + get_formatted_data($scope.tran_list[i].payment_amt_formatted, AMOUNT) + '</td>'+ //for fpoper
                            '<td>' + get_formatted_data($scope.tran_list[i].adj_amt_formatted, AMOUNT) + '</td>'+
                            '<td>' + get_formatted_data($scope.cr_dr_type[$scope.tran_list[i].payment_amt_dr_cr_ind]) + '</td>' +
                            '<td>' + get_formatted_data($scope.transfer_type[$scope.tran_list[i].transfer_type]) + '</td>' +
                            '</tr>');
                        $scope.total_amount += $scope.tran_list[i].payment_amt;
                    }
                    if ($scope.tran_list.length !== undefined && $scope.tran_list.length > 1) {
                        $('#bank_detail_table tbody').append(
                            '<tr>' +
                            '<td colspan="4">Total Amount(&#8377)</td>' +
                            '<td colspan="3">' + get_formatted_data($scope.total_amount, AMOUNT) + '</td>' +
                            '</tr>');
                    }

                    if ($scope.tran_list.length == 0) {
                        $('#bank_detail_table tbody').append('<th colspan="5" class="center">Unable to fetch bank detail</th>');
                    }
                } else {
                    $('#bank_detail_table tbody').append('<th colspan="5" class="center">' + response.data.resp_msg + '</th>');
                }
            }, function myError(response) {
                $scope.bank_detail_loading = false;
                console.log(JSON.stringify(response));
            });
        }
        $scope.submitDate();
        $scope.fetch_detail = function(urn) {
            $("#hidden_table").removeClass("hidden");
            console.log("TEST" + urn);
            $("#payoutDetail_entries").css("display", "block");
            $scope.URN_tobefetched = urn;
            $("html, body").animate({
                scrollTop: $(document).height()
            }, 100);
            $timeout(function() {
                for (var i = 0; i < $scope.u_data.length; i++) {
                    if ($scope.u_data[i].urn == urn) {
                        $scope.Amount_tobefetched = get_formatted_data($scope.u_data[i].tran_amt, AMOUNT, FUNC_GET_AMT);
                        $scope.merch_id_tobefetched = $scope.u_data[i].merchant_id;
                        $scope.Payout_tobefetched = get_formatted_data($scope.u_data[i].tran_date, DATE);
                        break;
                    }
                }
            }, 1);
            $scope.cr_or_dr_type_map = {
                "C": "Credit",
                "D": "Debit"
            };
            $scope.payoutIndInq = Object.create(null);
            $scope.payoutIndInq.instn_id = $cookies['xinstn_id'];
            $scope.payoutIndInq.device_id = $cookies['xdevice_id'];
            $scope.payoutIndInq.user_id = $cookies['xuser_id'];
            $scope.payoutIndInq.fmt_user_id = $cookies['xfmt_user_id'];
            $scope.payoutIndInq.token = $cookies['xtoken'];
            $scope.payoutIndInq.utr_num = urn;
            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            //console.log(JSON.stringify($scope.payoutIndInq));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.detail_loading = true;
            if ($rootScope.tabletoolsPayout_detail.rows() != undefined && $rootScope.tabletoolsPayout_detail.rows() != null) {
                $rootScope.tabletoolsPayout_detail.rows().remove().draw();
            }
            $http({
                method: "POST",
                url: path + "/Payout/indInq",
                data: JSON.stringify($scope.payoutIndInq),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.detail_loading = false;
                console.log(JSON.stringify(response));
                if (response.data.response_code == "0000") {

                    $scope.detail_data = response.data.tran_list;
                    for (var i = 0; i < $scope.detail_data.length; i++) {
                        $rootScope.tabletoolsPayout_detail.row.add([
                            get_formatted_data($scope.detail_data[i], SOF_DETAIL_IN_INVOICE),
                            get_formatted_data($scope.detail_data[i].payment_REFERENCE, NOWRAP),
                            get_formatted_data($scope.detail_data[i].customer_ref, NOWRAP),
                            get_formatted_data(get_formatted_data($scope.detail_data[i].payment_DATE, DATE), NOWRAP),
                            get_formatted_data($scope.detail_data[i], SOF_DETAIL_IN_AMT),
                            get_formatted_data($scope.detail_data[i].tdr, AMOUNT),
                            get_formatted_data($scope.detail_data[i].tax_AMT, AMOUNT),
                            get_formatted_data($scope.detail_data[i].merchant_PAYOUT_AMT, AMOUNT),
                            get_formatted_data($scope.detail_data[i].dr_CR_IND),
                            get_formatted_data($scope.detail_data[i].nodal_OR_VIRTUAL, DESCRIPTION, FUNC_GET_ACCOUNT_TYPE_MAP),
                            get_formatted_data(get_formatted_data($scope.detail_data[i].payout_DATE, DATE), NOWRAP),
                            get_formatted_data(get_formatted_data($scope.detail_data[i].payout_DONE_DATE, DATE), NOWRAP),
                            get_formatted_data($scope.detail_data[i].store_ID),
                            get_formatted_data($scope.detail_data[i], DESCRIPTION, FUNC_GET_SOF_MAP),
                            get_formatted_data($scope.detail_data[i].merchant_ID),
                            get_formatted_data($scope.detail_data[i].name),
                            get_formatted_data($scope.detail_data[i].remarks)
                        ]).draw();
                    }
                    $compile($(".relcomplieNeeded"))($scope);
                    $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                } else {
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + response.data.response_message).removeClass("success-found hidden").addClass("error-found");
                }
            }, function myError(response) {
                $scope.detail_loading = false;
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
            });

        };
        $scope.showFullDetails = function(pg_id) {
            console.log("HELLO" + pg_id)
            $scope.sof = [];
            for (var i = 0; i < $scope.detail_data.length; i++) {
                if ($scope.detail_data[i].pg_PAYMENT_REFERENCE == pg_id) {
                    console.log("found")
                    var arr_text = $scope.detail_data[i].sof_DTLS.split(";");
                    var j = 0;
                    if (arr_text.length > 0) {
                        for (j = 0; j < arr_text.length; j++) {
                            var detail_array_text = arr_text[j].split("|");
                            $scope.sof[j] = Object.create(null);
                            if (detail_array_text[0] != "") {
                                $scope.sof[j].sof = $rootScope.address_typeMap[detail_array_text[0]];
                            } else {
                                $scope.sof[j].sof = "NA";
                            }
                            if (detail_array_text[1] != "") {
                                $scope.sof[j].total = detail_array_text[1];
                            } else {
                                $scope.sof[j].total = "NA";
                            } //tdr
                            if (detail_array_text[4] != "") {
                                $scope.sof[j].tdr = detail_array_text[4];
                            } else {
                                $scope.sof[j].tdr = "NA";
                            } //tdr tax
                            if (detail_array_text[5] != "") {
                                $scope.sof[j].tax_on_tdr = detail_array_text[5];
                            } else {
                                $scope.sof[j].tax_on_tdr = "NA";
                            } //conv_fee 
                            if (detail_array_text[6] != "") {
                                $scope.sof[j].conv_fee = detail_array_text[6];
                            } else {
                                $scope.sof[j].conv_fee = "NA";
                            }
                            $scope.sof[j].amount = parseFloat($scope.sof[j].total) - parseFloat($scope.sof[j].conv_fee);
                            if (isNaN($scope.sof[j].amount))
                                $scope.sof[j].amount = "NA";
                        }
                        if (j > 1) {
                            $scope.sof[j] = Object.create(null);
                            $scope.sof[j].sof = "Total";
                            $scope.sof[j].amount = 0.0;
                            $scope.sof[j].conv_fee = 0.0;
                            $scope.sof[j].total = 0.0;
                            for (var i = 0; i < $scope.sof.length - 1; i++) {
                                $scope.sof[j].sof = "Total";
                                $scope.sof[j].amount += parseFloat($scope.sof[i].amount);
                                $scope.sof[j].total += parseFloat($scope.sof[i].total);
                                $scope.sof[j].conv_fee += parseFloat($scope.sof[i].conv_fee);
                            }
                        }
                    } else {
                        $scope.sof[0] = Object.create(null);
                        $scope.sof[0].sof = "NA";
                        $scope.sof[0].amount = "NA";
                        $scope.sof[0].total = "NA";
                        $scope.sof[0].conv_fee = "N/A";
                    }
                    break;

                }
            }
        };
        $('#detail_modal').on('shown.bs.modal', function() {
            //console.log($scope.sof);
        });
        $(function() {

            function cb(start, end) {
                $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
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
                }
            }, cb);

        });
        $scope.modifyForm_data = modifyForm_data;
        $scope.modifyForm_Data_modal = modifyForm_Data_modal;

        function modifyForm_data(index) {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_index = index;
            $scope.payout_dtls_EPIF = Object.create(null);
            $scope.payout_dtls_EPIF = angular.copy($scope.u_data[index]);
            $scope.payout_dtls_EPIF.payout_for_date1 = get_formatted_data($scope.payout_dtls_EPIF.payout_for_date, DATE);
            $scope.payout_dtls_EPIF.tran_date1 = get_formatted_data($scope.payout_dtls_EPIF.tran_date, DATE);
            console.log(index);
            console.log($scope.u_data[index]);

        }

        function modifyForm_Data_modal() {
            $("#M_errorBox").html("");
            if (checkRemarks($scope.payout_dtls_EPIF)) {
                $scope.update_data = Object.create(null);
                $scope.update_data.update_data = [];
                $scope.update_data.update_data.push($scope.payout_dtls_EPIF);
                $scope.update_data.new_flag = "N";
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.M_loading = true;
                $http({
                    method: "POST",
                    url: path + "/update/EPIFremarks",
                    data: JSON.stringify($scope.update_data),
                    dataType: 'json'
                }).then(function mySucces(response) {
                    if (response.data.respCode == "7000") {
                        $scope.u_data.splice($scope.modifyForm_data_index, 1);
                        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
                        $scope.u_data.splice($scope.modifyForm_data_index, 0, angular.copy($scope.payout_dtls_EPIF));
                        $('#data_model_close').click();
                    } else {
                        $("#M_errorBox").html(response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                    }
                    $scope.M_loading = false;
                }, function myError(response) {
                    $("#M_errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                    console.log(JSON.stringify(response));
                    $scope.M_loading = false;
                });
            }
        }

        function checkRemarks(updateData) {
            if (updateData.remarks == "" || updateData.remarks == null || updateData.remarks.trim() == "") {
                $("#M_errorBox").html("Remarks cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^A-z0-9\[\]\/\-.:_ ]', updateData.remarks) || updateData.remarks.length > 256) {
                $("#M_errorBox").html("Remarks is  invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            return true;
        }

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
    }]);