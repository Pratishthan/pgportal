angular.module('theme.demos.SubPayoutTranHistory', ['datatables', 'datatables.buttons'])
    .controller('SubPayoutHistController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder, $compile) {
		var inst = $cookies['xinstn_id'];
        $scope.init = function() {
			if(inst=="FPOPER" || inst=="INDUSOPER"){
				$scope.fpoper_tab=true;
			}else{
				$scope.fpoper_tab=false;
			}
			$scope.submitDate();
        };
		$scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: ':visible'
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: ':visible'
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: ':visible'
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
		$scope.dtColumnDefs = [
			DTColumnDefBuilder.newColumnDef(0),
			DTColumnDefBuilder.newColumnDef(1),
			DTColumnDefBuilder.newColumnDef(2),
			DTColumnDefBuilder.newColumnDef(3),
			DTColumnDefBuilder.newColumnDef(4)
		];
		$scope.dtOptions1 = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: ':visible'
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: ':visible'
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: ':visible'
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
		$scope.dtColumnDefs1 = [
			DTColumnDefBuilder.newColumnDef(0),
			DTColumnDefBuilder.newColumnDef(1),
			DTColumnDefBuilder.newColumnDef(2),
			DTColumnDefBuilder.newColumnDef(3),
			DTColumnDefBuilder.newColumnDef(4),
			DTColumnDefBuilder.newColumnDef(5),
			DTColumnDefBuilder.newColumnDef(6),
			DTColumnDefBuilder.newColumnDef(7),
			DTColumnDefBuilder.newColumnDef(8)
		];
		$scope.dtOptions2 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs2 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3)
        ];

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
        $scope.loading = false;

        $scope.submitDate = function(request_type) {
			$scope.payoutInq = Object.create(null);
			var merch_id;
			if($scope.fpoper_tab){
				merch_id = $('#auto').val();
			}else{
				merch_id = inst;
			}
            merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
			if (merch_id != undefined && merch_id != null && merch_id != "") {
				$scope.payoutInq.merchant_list = [];
				$scope.payoutInq.merchant_id_list = [];
				$scope.payoutInq.merchant_list.push(merch_id);
				$scope.payoutInq.merchant_id_list.push(merch_id);
				$scope.payoutInq.merchant_id = merch_id;
			}
			var dates = $scope.date_range.replace(" to ", ",").split(",");
			if (dates[1] != undefined) {
				$scope.payoutInq.payout_start_date = dates[0];
				$scope.payoutInq.payout_end_date = dates[1];
			} else {
				var date = $.datepicker.formatDate('yy-mm-dd', new Date());
				$scope.payoutInq.payout_start_date = date;
				$scope.payoutInq.payout_end_date = date;
			}
            if (request_type == undefined || request_type == null) {
				 $("#payoutDetail_entries").css("display", "none");
                $("#hidden_table").addClass("hidden");
                $("#errorBox").html(" ");
			    $scope.totalPayoutForTheDay = 0;
				$scope.tran_list = [];
            }else{
				$scope.payoutInq.last_index = $scope.start_index;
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
                        if($scope.u_data[i].payout_status =='B'){
                        	$scope.u_data[i].payout_status_for = "Payout Blocked";
                        }
						$scope.u_data[i].fp_ref_for = get_formatted_data($scope.u_data[i].bank_ref);
						$scope.u_data[i].bank_utr_for = get_formatted_data($scope.u_data[i].bank_utr);
						$scope.u_data[i].merchant_id_for = get_formatted_data($scope.u_data[i].merchant_id);
						$scope.u_data[i].merchant_name_for = get_formatted_data($scope.u_data[i].merchant_name)
						$scope.u_data[i].opening_bal_for = get_formatted_data($scope.u_data[i].opening_bal, AMOUNT);
						$scope.u_data[i].closing_bal_for = get_formatted_data($scope.u_data[i].closing_bal, AMOUNT);
						$scope.u_data[i].adj_amount_for = get_formatted_data($scope.u_data[i].adj_amount, AMOUNT),
						$scope.u_data[i].payout_amt_for = get_formatted_data($scope.u_data[i].tran_amt,AMOUNT);
						$scope.u_data[i].payout_for_date_for = get_formatted_data($scope.u_data[i].payout_for_date, DATE);
						$scope.u_data[i].tran_date_for = get_formatted_data($scope.u_data[i].tran_date, DATE);
						

                    }
                    $scope.totalPayoutForTheDay = get_formatted_data(parseFloat($scope.totalPayoutForTheDay).toFixed(2), AMOUNT, FUNC_GET_AMT);
                    $scope.totalPayoutShow = true;
                    $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                    if($scope.tran_list.length==0){
						$timeout(function() {
							$scope.tran_list = $scope.u_data;
						}, 500);
						
					}else{
						$timeout(function() {
							$scope.tran_list = $scope.tran_list.concat($scope.u_data);
						}, 500);
						
					}
                    if (response.data.more_exists == "Y") {
                        $scope.start_index = response.data.last_index;
                        $scope.submitDate("R");						
                    }else{
						$("#submit").prop('disabled', false);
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
        $scope.fetch_bank_detail = function(index) {
			
			$("#payoutDetail_entries").css("display", "none");
            $("#hidden_table").addClass("hidden");
            var request_obj = Object.create(null);
            request_obj.instn_id = $cookies['xinstn_id'];
            request_obj.device_id = $cookies['xdevice_id'];
            request_obj.user_id = $cookies['xuser_id'];
            request_obj.fmt_user_id = $cookies['xfmt_user_id'];
            request_obj.token = $cookies['xtoken'];
            request_obj.utr_number = $scope.tran_list[index].urn;
            request_obj.is_explode = true;
            $("#BerrorBox").html("").removeClass("error-found ").addClass("hidden");
            //console.log(JSON.stringify($scope.payoutIndInq));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
			$scope.tran_list2 = [];
            $scope.bank_detail_loading = true;
            $http({
                method: "POST",
                url: path + "/split/payout/inquire",
                data: JSON.stringify(request_obj),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.bank_detail_loading = false;
                console.log(JSON.stringify(response));
                var print_list = response.data.tran_list;
                console.log(JSON.stringify(print_list));
                if (response.data.resp_code == "7000") {
                    $scope.total_amount = 0;
			        for (var i = 0; i < print_list.length; i++) {
                    	if((print_list[i].payment_amt_dr_cr_ind =="D")){
                    		print_list[i].payment_amt_formatted = "-" + print_list[i].payment_amt ;
                    	}else{
                    		print_list[i].payment_amt_formatted = print_list[i].payment_amt ;
                    	}
                    	if((print_list[i].adj_amt_dr_cr_ind =="D")){
                    		print_list[i].adj_amt_formatted = "-" + print_list[i].adj_amt ;
                    	}else{
                    		print_list[i].adj_amt_formatted = print_list[i].adj_amt ;
                    	}
						print_list[i].ben_bank_account_num_for = get_formatted_data(print_list[i].ben_bank_account_num);
						print_list[i].ifsc_code_for = get_formatted_data(print_list[i].ifsc_code);
						print_list[i].instn_id_for = get_formatted_data(print_list[i].instn_id);
						print_list[i].bene_name_for =  get_formatted_data(print_list[i].beneficiary_name);
						print_list[i].payment_amt_for =  get_formatted_data(print_list[i].payment_amt_formatted, AMOUNT);
						print_list[i].dr_cr_ind_for =  get_formatted_data($scope.cr_dr_type[print_list[i].payment_amt_dr_cr_ind]);
						print_list[i].adj_amt_for =  get_formatted_data(print_list[i].adj_amt_formatted, AMOUNT);
						print_list[i].tran_type_for =  get_formatted_data($scope.transfer_type[print_list[i].transfer_type]) ;
                        $scope.total_amount += print_list[i].payment_amt;
                    }
					
                    if (print_list.length == 0) {
						$("#BerrorBox").html("<i class='fa fa-warning'></i>" +'Unable to fetch bank detail').removeClass("hidden").addClass("error-found ");
                    }
					$timeout(function() {
						$scope.tran_list2 = print_list;
					}, 500);
				} else {
					$("#BerrorBox").html("<i class='fa fa-warning'></i>" +response.data.resp_msg).removeClass("hidden").addClass("error-found ");
                }
            }, function myError(response) {
                $scope.bank_detail_loading = false;
                console.log(JSON.stringify(response));
            });
        }
        
        $scope.fetch_detail = function(index) {
			var urn = $scope.tran_list[index].urn;
            $("#hidden_table").removeClass("hidden");
            console.log("TEST" + urn);
            $("#payoutDetail_entries").css("display", "block");
            $scope.URN_tobefetched = urn;
            $("html, body").animate({
                scrollTop: $(document).height()
            }, 100);
            $timeout(function() {
                for (var i = 0; i < $scope.tran_list.length; i++) {
                    if ($scope.tran_list[i].urn == urn) {
                        $scope.Amount_tobefetched = $scope.tran_list[i].tran_amt;
                        $scope.merch_id_tobefetched = $scope.u_data[i].merchant_id_for;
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
			$scope.tran_list1 = [];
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
					var tran_list_print  = [];
                    for (var i = 0; i < $scope.detail_data.length; i++) {
						tran_list_print[i] = Object.create(null);
						tran_list_print[i].payment_ref_for = get_formatted_data($scope.detail_data[i].payment_REFERENCE, NOWRAP);
						tran_list_print[i].consumer_id_for = get_formatted_data($scope.detail_data[i].consumer_ID, NOWRAP);
						tran_list_print[i].payment_date_for = get_formatted_data(get_formatted_data($scope.detail_data[i].payment_DATE, DATE), NOWRAP);
						tran_list_print[i].inv_amt_for = get_formatted_data($scope.detail_data[i].invoice_AMT, AMOUNT);
						tran_list_print[i].dr_cr_for = get_formatted_data($scope.detail_data[i].dr_CR_IND);
						tran_list_print[i].n_or_v = get_formatted_data($scope.detail_data[i].nodal_OR_VIRTUAL, DESCRIPTION, FUNC_GET_ACCOUNT_TYPE_MAP);
						tran_list_print[i].payout_date_for = get_formatted_data(get_formatted_data($scope.detail_data[i].payout_DATE, DATE), NOWRAP)
						tran_list_print[i].payout_done_date_for  = get_formatted_data(get_formatted_data($scope.detail_data[i].payout_DONE_DATE, DATE), NOWRAP);
						tran_list_print[i].merchant_id_for		= get_formatted_data($scope.detail_data[i].merchant_ID);
						tran_list_print[i].merchant_name_for = get_formatted_data($scope.detail_data[i].name);
                    }
					$timeout(function() {
						$scope.tran_list1 = tran_list_print;
					}, 500);
                    $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                } else {
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + response.data.response_message).removeClass("success-found hidden").addClass("error-found");
                }
            }, function myError(response) {
                $scope.detail_loading = false;
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
            });

        };
        $(function() {

            function cb(start, end) {
                    $scope.date_range = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');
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