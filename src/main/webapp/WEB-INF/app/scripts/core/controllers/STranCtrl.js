angular.module('theme.demos.STranCtrl', ['datatables'])
    .controller('STranCtrl', ['$scope', '$compile', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $compile, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {
        'use strict';
        $rootScope.dtOptionsMain = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $rootScope.dtColumnDefsMain = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1)
        ];
        $scope.loading = false;
        $scope.merchants = $rootScope.merchants;
        $scope.unclaimedTxn = Object.create(null);
        $scope.unclaimedTxn.start_num = 0;
        $scope.status = "";
        $scope.headingMap = {
            "A": "All",
            "E": "Expired",
            "F": "Failed",
            "I": "Pending",
            "R": "Reversed",
            "C": "Successful",
            "U": "Unclaimed",
            "G": "Others"
        };
	   $scope.statusMap	= {"A":"all","E":"expired","F":"failed","I":"pending","R":"reversed","C":"successful","U":"unclaimed","G":"logged"};
        $scope.init = function() {
            $rootScope.navigated 		= true;
            logged_in_type 				= "S";
            $scope.merchant_name 		= "";
            $scope.unclaimedFlag   		= false;
            var cur_url = document.URL.split("?");
            $scope.status = (cur_url[cur_url.length - 1]).split("=")[1];
            $scope.page_id = $scope.status;
            ($scope.status == 'A') ? $("#ALL").show(): $("#ALL").hide();
            $("#TranType").html($scope.headingMap[$scope.status] + ' ');
            $scope.status = $scope.statusMap[$scope.status];
            $rootScope.bindDataTable($("#tabletoolsAll"),true);
            $rootScope.tabletoolsAll.rows().remove().draw();
            $scope.tableHeadingMap();
            fetchStdFTandSecs();
            $scope.submitDate("U");
        };
        $('input.toggle-vis').on('click', function(e) {
            var column = $rootScope.tabletoolsAll.column($(this).attr('data-column'));
            column.visible(!column.visible());
            $rootScope.recompile();
        });
        $scope.go_to_reverse = function() {
            $window.location.href = $location.absUrl().split("#")[0] + "#/STran?status=R";
        };
        $scope.submitDate = function(x) {
        	$scope.more_exists =false;
            $rootScope.navigated = false;
            $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
            $scope.unclaimedTxn.name = "merchant_inquire_payments";
            $scope.unclaimedTxn.user_id = $cookies['xuser_id'];
            $scope.unclaimedTxn.status = $scope.status;
            $scope.unclaimedTxn.sub_status = $scope.sub_status;
            $scope.unclaimedTxn.ign_status = $scope.ign_status;
            $scope.unclaimedTxn.search = fetchSearchCriteria(x);
            $scope.unclaimedTxn.instn_id = $cookies['xinstn_id'];
            var cur_url = document.URL.split("?");
            $scope.unclaimedTxn.txn_list_ref = (cur_url[cur_url.length - 1]).split("=")[1];
            var cur_url = document.URL.split("?");
            var page_id = (cur_url[cur_url.length - 1]).split("=")[1];
		    if(page_id == $scope.page_id){
				if (x == 'U') {
					$scope.total_amount = 0;
					ref_index = 0;
					$rootScope.tabletoolsAll.rows().remove().draw();
					$scope.unclaimedTxn.last_index = "" ;
			   	    $scope.unclaimedTxn.from_date    = $scope.date_range_start;
			   	    $scope.unclaimedTxn.to_date      = $scope.date_range_end;
					$("#total_amount").html("Total Amount : ");
				} else {
					//$scope.unclaimedTxn.start_num += 20;
				}
		    }
		    $scope.loading = true;
		    if($rootScope.tabletoolsAll.rows()[0].length>1){
		    	$scope.more_exists_loading = true;
		    }
            $("#submit").prop('disabled', true);
            $rootScope.tabletoolsAll.buttons().disable();
            console.log(JSON.stringify($scope.unclaimedTxn));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
				url : path+"/payment/requests/inquire",
                data: JSON.stringify($scope.unclaimedTxn),
                dataType: 'json'
            }).then(function mySucces(response) {
                var cur_url = document.URL.split("?");
                var page_id = (cur_url[cur_url.length - 1]).split("=")[1];
                $scope.loading = false;
                $scope.more_exists_loading = false;
                if (page_id == $scope.page_id) {
                    console.log(JSON.stringify(response));
                    if(response.data.requests != null){
						$scope.filter_data(response.data.requests);
					}else{
                    	$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                    }
                    if(response.data.more_exists == "Y"){
						$scope.unclaimedTxn.last_index = response.data.last_index;
						$scope.more_exists =true;
						$("#tbl_footer").text("More data exists.");
					}else{
							$scope.no_more_data ="noExport";
							$("#total_amount").html("Total Amount : "+get_formatted_data($scope.total_amount,AMOUNT));
							$("tbl_footer").val("");
					}
					$("#submit").prop('disabled', false);
					$rootScope.tabletoolsAll.buttons().enable();
	             } else {
	                	$("#submit").prop('disabled', false);
		                $rootScope.tabletoolsAll.buttons().enable();
		                $("#total_amount").html("Total Amount : ");
		         }
	         }, function myError(response) {
	                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	                console.log(JSON.stringify(response));
	                $scope.more_exists_loading = false;
	                $("#submit").prop('disabled', false);
	                $rootScope.tabletoolsAll.buttons().enable();
            });
        };
        $scope.tableHeadingMap = function() {
            $("#total_amount").html("").addClass("hidden");
            nodisplayAndExportCol(15);
            nodisplayAndExportCol(16);
            nodisplayAndExportCol(17);
            nodisplayAndExportCol(18);
            nodisplayAndExportCol(9);
            nodisplayAndExportCol(10);
            if ($("#TranType").html().split(" ")[0] == "All") {
                hideCol(11);
                hideCol(12);
                hideCol(14);
                $("#rev_btn").removeClass("hidden");
            } else if ($("#TranType").html().split(" ")[0] == "Successful") {
                $("#total_amount").html("").removeClass("hidden");
                $scope.show_reverse_button = true;
                $("#wo_revd").addClass("hidden");
                $("#wi_revd").removeClass("hidden");
                displayAndExportCol(9);
                displayAndExportCol(10);
                hideCol(7);
                hideCol(10);
                hideCol(14);
                $rootScope.tabletoolsAll.column(17).visible(true);
            } else if ($("#TranType").html().split(" ")[0] == "Failed") {
                nodisplayAndExportCol(12);
                displayAndExportCol(15);
                hideCol(14);
                hideCol(15);
                $("#wo_revd #checkbox_h-12").addClass("hidden");
                $("#wo_revd #checkbox_h-15").removeClass("hidden");
            } else if ($("#TranType").html().split(" ")[0] == "Pending") {
                displayAndExportCol(15);
                //hideCol(11);
                hideCol(14);
                hideCol(15);
                hideCol(6);
                $("#wo_revd #checkbox_h-15").removeClass("hidden");
                $($rootScope.tabletoolsAll.column(12).header()).text('Payment URL');
                $("#wo_revd #checkbox_l-12").html("Payment URL");
                hideCol(12);
                $($rootScope.tabletoolsAll.column(17).header()).text('Resend');
                $rootScope.tabletoolsAll.column(17).visible(true);
                $rootScope.tabletoolsAll.column(18).visible(true);
            } else if ($("#TranType").html().split(" ")[0] == "Reversed") {
                $("#wo_revd").addClass("hidden");
                $("#wi_revd").removeClass("hidden");
                hideCol(7);
                hideCol(14);
                displayAndExportCol(9);
                displayAndExportCol(10);
            } else if ($("#TranType").html().split(" ")[0] == "Expired") {
                nodisplayAndExportCol(12);
                displayAndExportCol(15);
                hideCol(14);
                hideCol(15);
                $("#wo_revd #checkbox_h-12").addClass("hidden");
                $("#wo_revd #checkbox_h-15").removeClass("hidden");
            } else if ($("#TranType").html().split(" ")[0] == "Unclaimed") {
                //$scope.show_claim_button = true;
                hideCol(4);
                hideCol(5);
				hideCol(6);
                hideCol(13);
                hideCol(14);
                $($rootScope.tabletoolsAll.column(17).header()).text('Claim');
                $rootScope.tabletoolsAll.column(17).visible(true);
                $scope.unclaimedFlag   		= true;
            } else if ($("#TranType").html().split(" ")[0] == "Others") {
                hideCol(11);
                hideCol(12);
                hideCol(14);
            }
        }
        $rootScope.recompile = function() {
            //console.log("fvhf");
            $compile($(".relcomplieNeeded"))($scope);
            $(".relcomplieNeeded").removeClass("relcomplieNeeded").addClass("compileDone");
        };
        $scope.filter_data = function(tran_list) {
            for (var i = 0; i < tran_list.length; i++) {
                var additional_info = tran_list[i].addnl_info;
                tran_list[i].school_data = Object.create(null);
                tran_list[i].school_data = checkParams(additional_info);
            }
            if ($("#TranType").html().split(" ")[0] == "All") {
                $scope.update_all(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Expired") {
                $scope.update_expired(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Failed") {
                $scope.update_failed(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Pending") {
                $scope.update_pending(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Reversed") {
                $scope.update_reversed(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Unclaimed") {
                $scope.update_unclaimed(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Successful") {
                $scope.update_success(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Others") {
                $scope.update_others(tran_list);
            }
            $rootScope.tabletoolsAll.on('order.dt search.dt', function() {
                $rootScope.tabletoolsAll.column(0, {
                    search: 'applied',
                    order: 'applied'
                }).nodes().each(function(cell, i) {
                    cell.innerHTML = i + 1;
                });
                $rootScope.recompile();
            }).draw();
            $rootScope.recompile();
        }

        $scope.update_all = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (tran_list[i].sub_status != "E" && tran_list[i].sub_status != "N") {
                        $rootScope.tabletoolsAll.row.add(['',
                            get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                            get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                            get_formatted_data(tran_list[i].school_data.Adm_no),
                            get_formatted_data(tran_list[i].school_data.std),
                            get_formatted_data(tran_list[i].school_data.sect),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                            get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                            get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                            '',
                            '',
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                            get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
                            get_formatted_data(tran_list[i].school_data.name),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                            '',
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            '',
                            ''
                        ]).draw();
                        ref_index++;
                    }
                }
            }
        }
        $scope.update_success = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (tran_list[i].sub_status == "C" || tran_list[i].sub_status == "R" || tran_list[i].sub_status == "V") {
                        if (tran_list[i].sub_status == "C") {
                            $scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt);
                        } else if (tran_list[i].sub_status == "V") {
                            $scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
                        }
                        $rootScope.tabletoolsAll.row.add(['',
                            get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                            get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                            get_formatted_data(tran_list[i].school_data.Adm_no),
                            get_formatted_data(tran_list[i].school_data.std),
                            get_formatted_data(tran_list[i].school_data.sect),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                            get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                            get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                            get_formatted_data(tran_list[i].total_amt, AMOUNT),
                            get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                            get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
                            get_formatted_data(tran_list[i].school_data.name),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                            '',
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            get_formatted_data(tran_list[i], ACTION_REVERSE_CHECKBOX, ' ', ref_index),
                            ''
                        ]).draw();
                        ref_index++;
                    }
                }
            }
        }
        $scope.update_failed = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (tran_list[i].sub_status != "Expired") {
                        $rootScope.tabletoolsAll.row.add(['',
                            get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                            get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                            get_formatted_data(tran_list[i].school_data.Adm_no),
                            get_formatted_data(tran_list[i].school_data.std),
                            get_formatted_data(tran_list[i].school_data.sect),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                            get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                            get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                            get_formatted_data(tran_list[i].total_amt, AMOUNT),
                            get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                            get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
                            get_formatted_data(tran_list[i].school_data.name),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                            get_formatted_data(tran_list[i], CUSTOMER_REF),
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            '',
                            ''
                        ]).draw();
                        ref_index++;
                    }
                }
            }
        }

        $scope.update_pending = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (tran_list[i].sub_status != "N" && tran_list[i].sub_status != "P") {
                        $rootScope.tabletoolsAll.row.add(['',
                            get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                            get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                            get_formatted_data(tran_list[i].school_data.Adm_no),
                            get_formatted_data(tran_list[i].school_data.std),
                            get_formatted_data(tran_list[i].school_data.sect),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                            get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                            get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                            '',
                            '',
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                            get_formatted_data(tran_list[i].pg_url_shortcode),
                            get_formatted_data(tran_list[i].school_data.name),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                            get_formatted_data(tran_list[i], CUSTOMER_REF),
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FEE_RESEND, ref_index),
                            get_formatted_data(tran_list[i], ACTION, FUNC_PAY_FEE_CASH_CHQ, ref_index)
                        ]).draw();
                        ref_index++;
                    }
                }
            }
        }

        $scope.update_reversed = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    $rootScope.tabletoolsAll.row.add(['',
                        get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                        get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                        get_formatted_data(tran_list[i].school_data.Adm_no),
                        get_formatted_data(tran_list[i].school_data.std),
                        get_formatted_data(tran_list[i].school_data.sect),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                        get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                        get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                        get_formatted_data(tran_list[i].total_amt, AMOUNT),
                        get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                        get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
                        get_formatted_data(tran_list[i].school_data.name),
                        get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                        '',
                        get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                        '',
                        ''
                    ]).draw();
                    ref_index++;
                }
            }
        };
        $scope.update_expired = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    $rootScope.tabletoolsAll.row.add(['',
                        get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                        get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                        get_formatted_data(tran_list[i].school_data.Adm_no),
                        get_formatted_data(tran_list[i].school_data.std),
                        get_formatted_data(tran_list[i].school_data.sect),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                        get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                        get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                        get_formatted_data(tran_list[i].total_amt, AMOUNT),
                        get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                        get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
                        get_formatted_data(tran_list[i].school_data.name),
                        get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                        get_formatted_data(tran_list[i], CUSTOMER_REF),
                        get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                        '',
                        ''
                    ]).draw();
                    ref_index++;
                }
            }
        }

        $scope.update_others = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    $rootScope.tabletoolsAll.row.add(['',
                        get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                        get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                        get_formatted_data(tran_list[i].school_data.Adm_no),
                        get_formatted_data(tran_list[i].school_data.std),
                        get_formatted_data(tran_list[i].school_data.sect),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                        get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                        get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                        '',
                        '',
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                        get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_STATUS),
                        get_formatted_data(tran_list[i].school_data.name),
                        get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                        '',
                        get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                        '',
                        ''
                    ]).draw();
                    ref_index++;
                }
            }
        }


        $scope.update_unclaimed = function(tran_list) {
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (!(tran_list[i].sub_status == "E" || tran_list[i].sub_status == "V")) {
                        $rootScope.tabletoolsAll.row.add(['',
                            get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                            get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                            get_formatted_data(tran_list[i].consumer_id),
                            get_formatted_data(tran_list[i].school_data.std),
                            get_formatted_data(tran_list[i].school_data.sect),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                            get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                            get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                            '',
                            '',
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
                            get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
                            get_formatted_data(tran_list[i].school_data.name),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FECTH_FEE_DATA),
                            '',
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            get_formatted_data(tran_list[i], ACTION, FUNC_FEE_CLAIM, ref_index),
                            ''
                        ]).draw();
                        ref_index++;
                    }
                }
            }
        }
        $scope.clear_cdata = function() {
            $scope.c_data = [];
        };
        $('#myModal1').on('shown.bs.modal', function() {
            $("#errorbox2").html(" ").addClass(" hidden");
            $scope.c_data = [];
            $scope.cancelData = {
                "payerList": [],
                "payeeList": []
            };
            var Index = 0;
            for (var i = 0; i < ref_index; i++) {
                var obj = "";
                if (logged_in_type == "S") {
                    obj = $("#tabletoolsAll").DataTable().row(i).data()[16];
                } else {
                    obj = $("#tabletoolsAll").DataTable().row(i).data()[13];
                }
                console.log("checkbox " + i + " checked = " + obj.clicked);
                if (obj.clicked) {
                    $scope.cancelData.payeeList.push(obj.data);
                    $scope.c_data.push(obj)
                    $scope.c_data[Index].flag = true;
                    $scope.c_data[Index].status = "Processing";
                    $scope.c_data[Index].action = false;
                    Index++;
                }
            }
            if ($scope.cancelData.payeeList.length == 0) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Select at least one checkbox for this operation").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            $scope.cancelData.supId = $scope.pay_req.supId;
            $scope.cancelData.password = $scope.pay_req.password;
            $scope.cancelData.token = $cookies['xtoken'];
            $scope.cancelData.userId = $cookies['xuser_id'];
            $scope.cancelData.instnId = $cookies['xinstn_id'];
            console.log(JSON.stringify($scope.cancelData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/merchant/reverse/payments",
                data: JSON.stringify($scope.cancelData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //$(".checkbox").prop("checked", false);
                //put_data();
                if (response.data.respCode == "0000") {
                    //console.log(JSON.stringify($scope.c_data));
                    $timeout(function() {
                        for (var i = 0; i < response.data.successArr.length; i++) {
                            var x = response.data.successArr[i];
                            //console.log(i+" th " + $scope.c_data[i].flag);
                            $scope.c_data[i].flag = false;
                            $scope.c_data[i].status = (x[2] == "Reversal Successful") ? "Reversal Request Successful" : x[2];
                            $scope.c_data[i].action = (x[3] === "hide") ? false : true;
                        }
                    });
                } else {
                    for (var i = 0; i < response.data.payeeList.length; i++) {
                        $scope.c_data[i].flag = false;
                        $scope.c_data[i].status = "failed";
                    }
                    $("#errorbox2").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass(" hidden").addClass("error-found fa ");
                    //$("#errorBox").html(" " + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                //console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        });
        $scope.claimTxn = function() {
            $scope.claimData = {
                "payerList": []
            };
            for (var i = 0; i < ref_index; i++) {
                var obj = "";
                if (logged_in_type == "S") {
                    obj = $("#tabletoolsAll").DataTable().row(i).data()[16];
                } else {
                    obj = $("#tabletoolsAll").DataTable().row(i).data()[13];
                }
                console.log("checkbox " + i + " checked = " + obj.clicked);
                if (obj.clicked) {
                    //console.log("Checkbox at index " + i + " is checked.");

                    var claim_data = new Object();
                    //$scope.u_data[i].index = i;
                    claim_data.payment_reference = obj.data.payment_reference;
                    claim_data.invoice_id = obj.data.invoice_id;
                    claim_data.store_id = obj.data.store_id;
                    claim_data.address = $cookies['xinstn_id'];
                    claim_data.address_type = "M";
                    claim_data.index = ref_index;
                    $scope.claimData.payerList.push(claim_data);
                }
            }
            if ($scope.claimData.payerList.length == 0) {
                $("#errorBox").html(" Select at least one checkbox for this operation").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            $scope.claimData.token = $cookies['xtoken'];
            $scope.claimData.userId = $cookies['xuser_id'];
            $scope.claimData.instnId = $cookies['xinstn_id'];
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/merchant/claim/payments",
                data: JSON.stringify($scope.claimData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response));
                $(".checkbox").prop("checked", false);
                if (response.data.respCode == "0000") {
                    $("#panel-tabletools").css("display", "block");
                    for (var i = 0; i < response.data.successArr.length; i++) {
                        var x = response.data.successArr[i];
                        var nth = (parseInt(x[0]) + 1).toString();
                        //console.log(typeof x[1] + "  " + x[1] + "  " + (x[1] == "0000") + " " + nth + " " + JSON.stringify(x));
                        if (x[1] == "0000") {
                            $(".table-striped>tbody>tr:nth-child(" + nth + ")").css({
                                "background-color": "#8bc34a",
                                "color": "white"
                            });
                            $(".table-striped>tbody>tr:nth-child(" + nth + ") input:nth-child(1)").attr('disabled', 'disabled');
                        } else {
                            $(".table-striped>tbody>tr:nth-child(" + nth + ")").css({
                                "background-color": "#dd191d",
                                "color": "white"
                            });
                        }
                    }
                    $("#errorBox").html(" <span style='color:green'>Green</span> and <span style='color:red'>Red</span><p style='color:blue'> colors represent success and failure respectively</p>");
                } else {
                    $("#errorBox").html(" " + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                //console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        };

        function setDates(fd, td) {
            console.log(typeof fd + "  " + td);
            if (typeof fd == "undefined" || typeof td == "undefined") {
                $("#errorBox").html(" Please check entered dates").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            $scope.unclaimedTxn.from_date = $rootScope.formatDate(fd, "yyyy") + "-" + $rootScope.formatDate(fd, "MM") + "-" + $rootScope.formatDate(fd, "dd") + " 00:00:00";
            $scope.unclaimedTxn.to_date = $rootScope.formatDate(td, "yyyy") + "-" + $rootScope.formatDate(td, "MM") + "-" + $rootScope.formatDate(td, "dd") + " 23:59:59";

        }
  	  $(function() {
  	    function cb(start, end) {
  	    	 $scope.date_range_start = start.format('YYYY-MM-DD HH:mm:ss'); 
  	    	 $scope.date_range_end   = end.format('YYYY-MM-DD HH:mm:ss');
  	         $('#reportrange span').html(start.format('DD-MM-YYYY HH:mm:ss') + ' to ' + end.format('DD-MM-YYYY  HH:mm:ss'));
  	    }
  	    cb(setDateStartForMoment(moment()).subtract(0, 'days'), setDateEndForMoment(moment()));
  	
  	    $('#reportrange').daterangepicker({
  	    	"timePicker": true,
  	    	"timePicker12Hour": false,
  	        "timePickerSeconds": true,
  	    	"timePickerIncrement":1,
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


        $scope.chequeMode = false;
        $scope.ddMode = false;
        $scope.settlementMode = "";

        function checkParams(addnl_info) {
            var addnl_inf_json = Object.create(null);
            if (addnl_info != "") {
                addnl_inf_json = JSON.parse(addnl_info);
                if (addnl_inf_json.Adm_no == null || addnl_inf_json.Adm_no == undefined) {
                    addnl_inf_json.Adm_no = "NA";
                } else {

                }
                if (addnl_inf_json.std == null || addnl_inf_json.std == undefined) {
                    addnl_inf_json.std = "NA";
                }
                if (addnl_inf_json.sect == null || addnl_inf_json.sect == undefined) {
                    addnl_inf_json.sect = "NA";
                }
                if (addnl_inf_json.sect == null || addnl_inf_json.sect == undefined) {
                    addnl_inf_json.sect = "NA";
                }
                if (addnl_inf_json.name == null || addnl_inf_json.name == undefined) {
                    addnl_inf_json.name = "NA";
                }
            } else {
                addnl_inf_json.Adm_no = "NA";
                addnl_inf_json.sect = "NA";
                addnl_inf_json.std = "NA";
                addnl_inf_json.name = "NA";
            }
            return addnl_inf_json;
        }
        var search_criteria = "";

        function fetchSearchCriteria(x) {
            if (x == undefined || x == "" || x == null) {
                return search_criteria;
            }
            if ($scope.school_Standard == undefined && $scope.school_Section == undefined && $scope.fee_req == undefined && $scope.admission_No == undefined) {
                search_criteria = "";
                return search_criteria;
            }
            var search_term = "";
            if ($scope.admission_No != undefined) {
                search_term += $scope.admission_No + "-";
            } else {
                search_term += ".*-";
            }
            if ($scope.school_Standard != undefined) {
                search_term += $scope.school_Standard + "-";
            } else {
                search_term += ".*-";
            }
            if ($scope.school_Section != undefined) {
                search_term += $scope.school_Section + "-";
            } else {
                search_term += ".*-";
            }
            if ($scope.fee_req != undefined) {
                search_term += ".*|" + $scope.fee_req + "|.*";
            } else {
                search_term += ".*";
            }
            search_criteria = ".*search.*" + search_term + ".*";
            console.log("search term " + search_criteria);
            return search_criteria;

        }


        function fetchStdFTandSecs() {
            var authData = new Object();
            authData.merchantId = $cookies['xmerch_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.user_id = $cookies['xuser_id'];
            authData.device_type = "7";
            authData.token = $cookies['xtoken'];
            authData.columns_needed = "Standard|Section|Fee_types";
            //console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/fetchFrom/SchoolParams",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    //console.log(JSON.stringify(response.data));
                    var json_returned = Object.create(null);
                    $timeout(function() {
                        console.log("values " + response.data.valuesInString);
                        json_returned = JSON.parse(response.data.valuesInString);
                        var std_json = Object.create(null);
                        std_json = JSON.parse(json_returned.Standard);
                        var sec_json = Object.create(null);
                        sec_json = JSON.parse(json_returned.Section);
                        var Fee_types_json = Object.create(null);
                        Fee_types_json = JSON.parse(json_returned.Fee_types);
                        console.log(Fee_types_json);
                        $scope.all_standards = [];
                        $scope.all_sections = [];
                        $scope.all_Fee_types = [];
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
                        for (var i in Fee_types_json) {
                            var Fee_types_json_obj = new Object();
                            Fee_types_json_obj.fee = Fee_types_json[i].value;
                            Fee_types_json_obj.fee_desc = Fee_types_json[i].desc;
                            if (Fee_types_json[i].hasOwnProperty("fee_amt")) {
                                Fee_types_json_obj.fee_amt = Fee_types_json[i].fee_amt;
                            } else {
                                Fee_types_json_obj.fee_amt = "";
                            }
                            if (Fee_types_json[i].hasOwnProperty("fee_temp")) {
                                Fee_types_json_obj.fee_temp = Fee_types_json[i].fee_temp;
                            } else {
                                Fee_types_json_obj.fee_temp = "N";
                            }
                            if (Fee_types_json[i].hasOwnProperty("disc")) {
                                if (Fee_types_json[i].disc == "Y") {
                                    Fee_types_json_obj.disc_flag = true;
                                } else {
                                    Fee_types_json_obj.disc_flag = false;
                                }
                            } else {
                                Fee_types_json_obj.disc_flag = false;
                            }
                            //console.log("vfvdf "+JSON.stringify(Fee_types_json_obj));
                            $scope.all_Fee_types.push(angular.copy(Fee_types_json_obj));
                        };
                    });
                    // console.log("result"+response.data.response_code);
                    $timeout(function() {
                        $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                    });
                } else {
                    $("#errorBox").html(response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        }

        function hideCol(id) {
            $rootScope.tabletoolsAll.column(id).visible(false);
            $('#checkbox-' + id).prop('checked', false);
            $('#checkbox-' + id + 'i').prop('checked', false);
        }

        function nodisplayAndExportCol(id) {
            $rootScope.tabletoolsAll.column(id).visible(false);
            $($rootScope.tabletoolsAll.column(id).header()).addClass("noExport");
        }

        function displayAndExportCol(id) {
            $rootScope.tabletoolsAll.column(id).visible(true);
            $($rootScope.tabletoolsAll.column(id).header()).removeClass("noExport");
        }


        $scope.getFeeDetial_main = function(payRef, status, statusDate, payMode) {
            console.log("hello " + payMode);
            $('#merchImage').html("");
            $("#mainErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            $rootScope.feeData = [];
            $rootScope.feesList = [];
            $rootScope.successFeeData = false;
            $scope.statusDate = statusDate;
            $scope.payMode = payMode;
            var fetchFeeData = Object.create(null);
            fetchFeeData.pay_ref = payRef;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $rootScope.mainLoading = true;
            $http({
                method: "POST",
                url: path + "/fetch/school_fee_data",
                data: JSON.stringify(fetchFeeData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    var feeData = response.data.feeData[0];
                    feeData.status_msg = status;
                    feeData.totalForAmt = get_formatted_data(feeData.fees, AMOUNT);
                    feeData.inWords = get_formatted_data(feeData.fees, AMOUNT_TO_WORDS);
                    var feeList = response.data.feeList;
                    for (var f in feeList) {
                        feeList[f].formatted_fees = get_formatted_data(feeList[f].fees, AMOUNT);
                        for (var e in $scope.all_Fee_types) {
                            if (feeList[f].fee_type == $scope.all_Fee_types[e].fee) {
                                feeList[f].fee_type_str = $scope.all_Fee_types[e].fee_desc;
                                break;
                            }
                        }
                    }
                    for (var e in $scope.all_standards) {
                        if (feeData.standard == $scope.all_standards[e].std) {
                            feeData.std_desc = $scope.all_standards[e].std_desc;
                            break;
                        }
                    }
                    for (var e in $scope.all_sections) {
                        if (feeData.section == $scope.all_sections[e].sect) {
                            feeData.sect_desc = $scope.all_sections[e].sect_desc;
                            break;
                        }
                    }
                    $scope.imgUrl = response.data.img_url;
                    $scope.merchName = response.data.merch_Name;
                    $scope.merchAddress = response.data.merch_address;
                    feeData.payMode = $scope.payMode;
                    $rootScope.feeData = feeData;
                    $rootScope.feesList = feeList;
                    console.log("2" + JSON.stringify($rootScope.feeData));
                    $.get($scope.imgUrl, function(data) {
                        $('#merchImage').html("<img src='" + $scope.imgUrl + "' class='logo'>");
                    }).fail(function() {
                        $("#merchImage").html('<span style="font-weight:700"> ' + $scope.merchName + '</span> ');
                    })
                    if (status == "Completed" || status == "Others") {
                        $rootScope.successFeeData = true;
                    }
                    $("#mainErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                } else {
                    $("#mainErrorBox").html('<i class="fa fa-warning"></i>' + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $rootScope.mainLoading = false;
            }, function myError(response) {
                $("#mainErrorBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $rootScope.mainLoading = false;
            });
        }
		$scope.popualteDetailsForGuaUpdate = function(){
			if($rootScope.mainLoading){
				return;
			}
			$scope.gu_upd_details 		  = new Object();
			$scope.gu_upd_details.g_name  = $rootScope.feeData.guardian_name;
			$scope.gu_upd_details.g_ph_no = $rootScope.feeData.guardian_phone_no;
			$scope.gu_upd_details.g_email = $rootScope.feeData.guardian_email;
		}
		
		$scope.guardian_update_details = function() {
            $("#guaUpdErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            if (checkBlank($scope.gu_upd_details.g_name)) {
                $("#guaUpdErrorBox").html("<i class='fa fa-warning'></i>" + "Please enter a Guardian name ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }else if (RegExCompare('[^A-z. ]',$scope.gu_upd_details.g_name) || $scope.gu_upd_details.g_name.length >64) {
                $("#guaUpdErrorBox").html("<i class='fa fa-warning'></i>" + "Please enter a valid Guardian name ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }else if (checkBlank($scope.gu_upd_details.g_ph_no)) {
                $("#guaUpdErrorBox").html("<i class='fa fa-warning'></i>" + "Please enter a Guardian Phone number ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }else if (RegExCompare('[^0-9]',$scope.gu_upd_details.g_ph_no) || $scope.gu_upd_details.g_ph_no.toString().length >10) {
                $("#guaUpdErrorBox").html("<i class='fa fa-warning'></i>" + "Please enter a valid Guardian Phone number  ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }else if (checkBlank($scope.gu_upd_details.g_email)) {
                $("#guaUpdErrorBox").html("<i class='fa fa-warning'></i>" + "Please enter a Guardian Email ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }else if (!RegExCompare('^(([a-zA-Z0-9\\._%\\+\\-]+@[a-zA-Z0-9\\.\\-]+\\.[a-zA-Z]{2,},?)+)$',$scope.gu_upd_details.g_email) || $scope.gu_upd_details.g_email.length >128) {
                $("#guaUpdErrorBox").html("<i class='fa fa-warning'></i>" + "Please enter a valid Guardian Email ").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            var guaUpdDetails         		= new Object();
            guaUpdDetails.ser_no 		= $scope.feeData.ser_no;
            guaUpdDetails.guardian_name = $scope.gu_upd_details.g_name;
            guaUpdDetails.guardian_mobile_no = $scope.gu_upd_details.g_ph_no;
            guaUpdDetails.guardian_email = $scope.gu_upd_details.g_email;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.guaUpdLoading = true;
            $http({
                method: "POST",
                url: path + "/fee/master/details/modify",
                data: JSON.stringify(guaUpdDetails),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.resp_code == "7000") {
					$rootScope.feeData.guardian_name     = $scope.gu_upd_details.g_name;
					$rootScope.feeData.guardian_phone_no = $scope.gu_upd_details.g_ph_no;
					$rootScope.feeData.guardian_email    = $scope.gu_upd_details.g_email;
                    $("#guaUpdErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                    $("#modifyGuaDone").click();
                } else{
                	$("#guaUpdErrorBox").html('<i class="fa fa-warning"></i>' + response.data.resp_msg).removeClass("success-found hidden").addClass("error-found");
                }
                $rootScope.guaUpdLoading = false;
            }, function myError(response) {
                $("#guaUpdErrorBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                $rootScope.guaUpdLoading = false;
            });
        }
        $scope.resendFeeReq = function(payRef) {
            var resendFeeReq = Object.create(null);
            resendFeeReq.paymentReference = payRef;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $rootScope.mainLoading = true;
            $http({
                method: "POST",
                url: path + "/resend/feeReq",
                data: JSON.stringify(resendFeeReq),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                $("#resendData_modal_open").click();
                if (response.data.respCode == "7000") {
                    $("#resend_status").html("Fee request sent successfully");
                } else {
                    $("#resend_status").html("OOPS!! We were unable to resend your request please retry");
                }

                /*$timeout(function() {
                	$("#resendData_modal_close").click();
                },5000);*/
                $rootScope.mainLoading = false;
            }, function myError(response) {
                $("#mainErrorBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                console.log(JSON.stringify(response));
                $rootScope.mainLoading = false;
            });
        }

        $scope.setFeeDataToPayByOtherOption = function(payRef, amount) {
            $scope.dtlsBlk = false;
            $("#settlErrorBox").html("");
            $scope.settlementMode = "";
            $scope.settelmentData = Object.create(null);
            $scope.settelmentData.amt = amount;
            $scope.settelmentData.payRef = payRef;
            $scope.paymentSetteled = false;
            $scope.dtl = Object.create(null);
            console.log(JSON.stringify($scope.settelmentData))
        }

        $scope.settlChanged = function() {
            $scope.dtlsBlk = false;
            var mode = $scope.settlementMode;
            if (mode == "cq" || mode == "dd") {
                $scope.dtlsBlk = true;
            }
        }

        $(function() {
            $('#pay_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY'
                },
                function(start, end, label) {

                });
        });
        $scope.settlePayment = function() {
            $("#settlErrorBox").html("");
            var mode = $scope.settlementMode;
            var payerDtlJSON = Object.create(null);
            var payer_details = new Object();
            payer_details.amt = $scope.settelmentData.amt;
            if (mode == "" || mode == null || mode == undefined) {
                $("#settlErrorBox").html('<i class="fa fa-warning"></i>' + " Please Select a Payment Mode!").removeClass("success-found hidden").addClass("error-found");
                return;
            } else if (mode == "ot") {
                var arr = window.location.pathname.split('/');
                var my_window = window.open(arr[0] + "/" + arr[1] + "/pay/" + $scope.settelmentData.payRef + "?payment_types=", 'Payment Window', "width=1366,height=768");
                var pollTimer = window.setInterval(function() {
                    if (my_window.closed !== false) { // !== is required for compatibility with Opera
                        window.clearInterval(pollTimer);
                        $scope.enquiryPayment();
                    }
                }, 1000);
                return;
            } else if (mode == "cq" || mode == "dd") {
                if (checkBlank($scope.dtl.num) || $scope.dtl.num.length > 32 || RegExCompare('[\"\'\;\(\)]', $scope.dtl.num)) {
                    $("#settlErrorBox").html('<i class="fa fa-warning"></i>' + " Invalid cheque number!").removeClass("success-found hidden").addClass("error-found");
                    return;
                }
                if (checkBlank($scope.dtl.bank) || $scope.dtl.bank.length > 50 || RegExCompare('[\"\'\;\(\)]', $scope.dtl.bank)) {
                    $("#settlErrorBox").html('<i class="fa fa-warning"></i>' + " Invalid Bank Name!").removeClass("success-found hidden").addClass("error-found");
                    return;
                }
                if (checkBlank($scope.dtl.branch) || $scope.dtl.branch.length > 50 || RegExCompare('[\"\'\;\(\)]', $scope.dtl.branch)) {
                    $("#settlErrorBox").html('<i class="fa fa-warning"></i>' + " Invalid Branch Name!").removeClass("success-found hidden").addClass("error-found");
                    return;
                }
                if (mode == "cq") {
                    payerDtlJSON.mode = "Cheque";
                    payer_details.addressType = "Q";
                } else {
                    payerDtlJSON.mode = "Demand Draft";

                    payer_details.addressType = "R";
                }
                payerDtlJSON.number = $scope.dtl.num;
                payerDtlJSON.branch = $scope.dtl.branch;
                payerDtlJSON.bank = $scope.dtl.bank;
                payer_details.payment_date = $('#pay_date').val();

            } else if (mode == "ca") {
                payerDtlJSON.mode = "Cash";
                payer_details.addressType = "S";
                var date = new Date();
                payer_details.payment_date = $rootScope.formatDate(date, "dd/MM/yyyy");;
            }
            payer_details.addnlInfo = JSON.stringify(payerDtlJSON);
            var authData = new Object();
            authData.msgType = "O";
            authData.origDeviceType = "7";
            authData.acquiringDevice = "7";
            var date = new Date();
            authData.date = $rootScope.formatDate(date, "MMdd");
            authData.time = $rootScope.formatDate(date, "HHmmss");
            authData.stan = "" + (Math.floor(Math.random() * 900000) + 100000);
            authData.fmtUserId = $cookies['xfmt_user_id'];
            authData.instnId = $cookies['xinstn_id'];
            authData.token = $cookies['xtoken'];
            authData.userId = $cookies['xuser_id'];
            authData.total = $scope.settelmentData.amt;
            authData.invoiceAmt = $scope.settelmentData.amt;
            authData.paymentReference = $scope.settelmentData.payRef;
            authData.payerList = [payer_details];
            authData.channel = "SCHOOL";
            //console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.settlLoading = true;
            $http({
                method: "POST",
                url: path + "/payment/capture",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.responseCode == "0000") {
                    $("#settlErrorBox").html("<i class='fa fa-check'></i>Payment successful").removeClass("success-found  hidden").addClass("success-found");
                    $scope.paymentSetteled = true;
                    $("tr:contains('" + $scope.settelmentData.payRef + "')").each(function() {
                        $rootScope.tabletoolsAll.row(this).remove().draw();
                    });
                } else {
                    $("#settlErrorBox").html("<i class='fa fa-warning'></i>" + response.data.responseMsg).removeClass("success-found  hidden").addClass("error-found ");;
                }
                $timeout(function() {
                    $scope.settlLoading = false;
                    $scope.payable = false;
                });
            }, function myError(response) {
                $("#settlErrorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");;
                console.log(JSON.stringify(response));
                $scope.settlLoading = false;
            });
        }

        $scope.enquiryPayment = function() {
            $scope.enquireStatus = "";
            var enqData = Object.create(null);
            enqData.userId = $cookies['xuser_id'];
            enqData.instnId = $cookies['xinstn_id'];
            enqData.token = $cookies['xtoken'];
            enqData.paymentReference = $scope.settelmentData.payRef;
            enqData.invoiceAmt = $scope.settelmentData.amt;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.settlLoading = true;
            $http({
                method: "POST",
                url: path + "/payment/inquiry",
                data: JSON.stringify(enqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "0000") {
                    $timeout(function() {
                        $("#settlErrorBox").html("<i class='fa fa-check'></i>" + get_formatted_data(response.data.status, DESCRIPTION, FUNC_GET_STATUS_MAP)).removeClass("success-found  hidden").addClass("success-found");
                        if (response.data.status == "C") {
                            $scope.paymentSetteled = true;
                            $("tr:contains('" + $scope.settelmentData.payRef + "')").each(function() {
                                $rootScope.tabletoolsAll.row(this).remove().draw();
                            });
                        }
                    });
                } else {
                    $timeout(function() {
                        $("#settlErrorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");;
                    });
                }
                $timeout(function() {
                    $scope.settlLoading = false;
                });
            }, function myError(response) {
                $("#settlErrorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");;
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.settlLoading = false;
                });
            });
        };
        $scope.getFeeDetial_pend = function(payRef) {
            $("#pendFeeErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            $rootScope.feeData = [];
            $rootScope.feesList = [];
            $('#due_date').val("");
            $('#over_due_date').val("");
            var fetchFeeData = Object.create(null);
            fetchFeeData.pay_ref = payRef;
            $scope.late_Fee_Appl = false;
            $scope.satisfyFlag = false;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $rootScope.pendFeeLoading = true;
            $http({
                method: "POST",
                url: path + "/fetch/school_fee_data",
                data: JSON.stringify(fetchFeeData),
                dataType: 'json'
            }).then(function mySucces(response) {
                // console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    var feeData = response.data.feeData[0];
                    feeData.status_msg = status;
                    var feeList = response.data.feeList;
                    for (var f in feeList) {
                        feeList[f].disabled = true;
                    }
                    for (var e in $scope.all_standards) {
                        if (feeData.standard == $scope.all_standards[e].std) {
                            feeData.std_desc = $scope.all_standards[e].std_desc;
                            break;
                        }
                    }
                    for (var e in $scope.all_sections) {
                        if (feeData.section == $scope.all_sections[e].sect) {
                            feeData.sect_desc = $scope.all_sections[e].sect_desc;
                            break;
                        }
                    }
                    $scope.imgUrl = response.data.img_url;
                    $scope.merchName = response.data.merch_Name;
                    $scope.merchAddress = response.data.merch_address;
                    feeData.payMode = $scope.payMode;
                    $rootScope.feeData = feeData;
                    $rootScope.feesList = feeList;
                    //console.log(feeData.expiry_date);
                    var exp_date_str = feeData.expiry_date.split("-");
                    $("#due_date").val(exp_date_str[2] + "/" + exp_date_str[1] + "/" + exp_date_str[0]);
                    if ($rootScope.feeData.late_fee_appl_flag == "Y") {
                        $scope.late_Fee_Appl = true;
                        var over_due_date_str = feeData.over_due_date.split("-");
                        $("#over_due_date").val(over_due_date_str[2] + "/" + over_due_date_str[1] + "/" + over_due_date_str[0]);
                        $(function() {
                            $('#over_due_date').daterangepicker({
                                    singleDatePicker: true,
                                    showDropdowns: true,
                                    format: 'DD/MM/YYYY',
                                    minDate: new Date()
                                },
                                function(start, end, label) {});
                        });
                    }
                    $scope.TotFeeCalculate();
                    $("#pendFeeErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                } else {
                    $("#pendFeeErrorBox").html('<i class="fa fa-warning"></i>' + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $rootScope.pendFeeLoading = false;
            }, function myError(response) {
                $("#pendFeeErrorBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $rootScope.pendFeeLoading = false;
            });
        }
        $scope.add_new_fee_type = function() {
            var newFeeType = new Object();
            newFeeType.fee_type = "";
            newFeeType.fees = "";
            newFeeType.disabled = false;
            $scope.feesList.push(newFeeType);
            $scope.TotFeeCalculate();
        }

        $(function() {
            $('#due_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    minDate: new Date()
                },
                function(start, end, label) {
                    if ($scope.late_Fee_Appl) {
                        var date = new Date(start.format('YYYY-MM-DD'));
                        var over_due_date = new Date($('#over_due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
                        if (over_due_date < date) {
                            var minOverDueDate = date;
                            minOverDueDate.setDate(minOverDueDate.getDate() + 1);
                            var overDueDateStr = $rootScope.formatDate(minOverDueDate, "dd/MM/yyyy");
                            //console.log("over_due_date11 "+overDueDateStr);	
                            $('#over_due_date').val(overDueDateStr);
                        }
                        var minOverDueDate = new Date();
                        minOverDueDate.setDate(date.getDate() + 1);
                        $('#over_due_date').daterangepicker({
                            singleDatePicker: true,
                            showDropdowns: true,
                            format: 'DD/MM/YYYY',
                            minDate: minOverDueDate
                        })
                    }
                });
        });
        $(function() {
            $('#over_due_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    minDate: new Date()
                },
                function(start, end, label) {

                });
        });
        $scope.feeTypeChanged = function(index) {
            var amount = $scope.feesList[index].fees;
            if (amount == "" || amount == undefined || amount == null) {
                var fee_types = $scope.all_Fee_types;
                for (var e in fee_types) {
                    if (fee_types[e].fee == $scope.feesList[index].fee_type) {
                        $scope.feesList[index].fees = fee_types[e].fee_amt;
                        return;
                    }
                }
            }
        }
        $scope.removeTemp = function(index) {
            $("#pendFeeErrorBox").html("").removeClass("error-found ").addClass("hidden");
            if ($scope.feesList.length > 1 && !$scope.feesList[index].disabled) {
                $scope.feesList.splice(index, 1);
                $scope.TotFeeCalculate();
            } else {
                $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + "Atleast one fee type is needed in template based fee type").removeClass("success-found  hidden").addClass("error-found ");
            }
        };
        $scope.modify_fee_details = function(payRef) {
            $("#pendFeeErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            var arr = window.location.pathname.split('/');
            var fetchFeeData = Object.create(null);
            fetchFeeData.serNo = $rootScope.feeData.ser_no;
            fetchFeeData.admNo = $rootScope.feeData.admission_no;
            fetchFeeData.payRef = $rootScope.feeData.payment_reference;
            fetchFeeData.std = $rootScope.feeData.standard;
            fetchFeeData.sect = $rootScope.feeData.section;
            fetchFeeData.name = $rootScope.feeData.name;
            fetchFeeData.g_name = $rootScope.feeData.guardian_name;
            fetchFeeData.yoa = $rootScope.feeData.year_of_admission;
            fetchFeeData.exp_date = document.getElementById("due_date").value;
            if ($scope.late_Fee_Appl) {
                fetchFeeData.late_Fee_Appl = 'Y';
                fetchFeeData.over_due_date = $("#over_due_date").val();
            } else {
                fetchFeeData.late_Fee_Appl = 'N';
            }
            if (checkBlank(fetchFeeData.exp_date) || fetchFeeData.exp_date.length < 10 || fetchFeeData.exp_date.length > 10) {
                $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Please select a proper due date</span>").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            if ($scope.late_Fee_Appl) {
                if (checkBlank(fetchFeeData.over_due_date) || fetchFeeData.over_due_date.length != 10) {
                    $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Please select a proper over due date</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                var due_date = new Date($('#due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
                var over_due_date = new Date($('#over_due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
                if (due_date.getTime() > over_due_date.getTime()) {
                    $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Over due date cannot be less than due date  </span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
            }
            fetchFeeData.feeList = [];
            var amt = 0;
            var feeTypes = "|";
            for (var i in $scope.feesList) {
                for (var e in $scope.feesList) {
                    if (i != e) {
                        if ($scope.feesList[i].fee_type == $scope.feesList[e].fee_type) {
                            if ($scope.feesList[i].disabled != $scope.feesList[e].disabled) {
                                for (var f in $scope.all_Fee_types) {
                                    if ($scope.all_Fee_types[f].fee == $scope.feesList[e].fee_type) {
                                        $("#pendFeeErrorBox").html('<i class="fa fa-warning"></i>Fee Type ' + $scope.all_Fee_types[f].fee_desc + ' is selected twice ').removeClass("success-found hidden").addClass("error-found");
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            for (var i in $scope.feesList) {
                if (checkBlank($scope.feesList[i].fee_type)) {
                    $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Please enter a valid fee type for " + e + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                if (checkBlank($scope.feesList[i].fees)) {
                    $scope.feesList[i].fees = 0;
					$scope.TotFeeCalculate();
                }
                if (RegExCompare('[^0-9.]', $scope.feesList[i].fees) && !$scope.feesList[i].disc_flag) {
                    $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i><span style='font-weight:500;font-size:1.4em'>Invalid amount for " + $scope.feesList[e].fee_desc).removeClass("success-found  hidden").addClass("error-found ");
                    return;
                } else if (RegExCompare('[^\-0-9.]', $scope.feesList[i].fees) && $scope.feesList[e].disc_flag) {
                    $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + "Invalid Amount for " + $scope.feesList[e].fee_desc).removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                var feeObj = Object.create(null);
                feeObj.feeType = $scope.feesList[i].fee_type;
                feeObj.fees = $scope.feesList[i].fees;
                if ($scope.feesList[i].disabled) {
                    feeObj.serNo = $scope.feesList[i].ser_no;
                    feeObj.newFlag = 'N';
                } else {
                    feeObj.newFlag = 'Y';
                }
                feeTypes += feeObj.feeType + "|";
                fetchFeeData.feeList.push(feeObj);
                amt += feeObj.fees;
            }
            if (amt <= 0.0) {
                $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Total sum cannot be 0 or less than 0 </span>").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            if ($scope.satisfyFlag) {
                fetchFeeData.satisfyPayment = "Y";
                fetchFeeData.newPayRef = $scope.stdInvData.pay_ref;
                fetchFeeData.oldInvoiceId = $rootScope.feeData.invoice_id;
                if (amt != $scope.stdInvData.invAmt) {
                    $("#pendFeeErrorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Total sum Does not match the invoice amount it has to satisfy with</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
            } else {
                fetchFeeData.satisfyPayment = "N";
            }
            fetchFeeData.feeTypesList = feeTypes;
            fetchFeeData.fees = amt;
            var path = '/' + arr[1];
            $rootScope.pendFeeLoading = true;
            $http({
                method: "POST",
                url: path + "/pendFee/modify",
                data: JSON.stringify(fetchFeeData),
                dataType: 'json'
            }).then(function mySucces(response) {
                // console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    if ($scope.satisfyFlag) {
                        $("tr:contains('" + $scope.stdInvData.pay_ref + "')").each(function() {
                            $rootScope.tabletoolsAll.row(this).remove().draw();
                        });
                        $scope.paymentCalimed = true;
                        $("#settleClaim1").click();
                        $("#settleClaim2").click();
                    } else {
                        $("#pendFeeErrorBox").html("<i class='fa fa-check'></i>" + "Modified the fee Request successfully").removeClass("error-found hidden").addClass("success-found ");
                        var row_id = 0;
                        $(".feeAmt").each(function() {
                            console.log("ind " + $(this).index())
                            row_id = $(this).index()
                        });
                        $("tr:contains('" + $rootScope.feeData.payment_reference + "')").each(function() {
                            //console.log(this);
                            var foundVal = $(this).children("td:nth-child(" + (row_id + 1) + ")").text();
                            //console.log("fn val "+foundVal);
                            var cellToBeModified = $rootScope.tabletoolsAll.cell($(this).children("td:nth-child(" + (row_id + 1) + ")"));
                            //console.log("cell data "+cellToBeModified);
                            cellToBeModified.data(get_formatted_data(response.data.fees, AMOUNT)).draw();
                            //$rootScope.tabletoolsAll.row(this).remove().draw();
                        });
                    }
                } else {
                    $("#pendFeeErrorBox").html('<i class="fa fa-warning"></i>' + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $rootScope.pendFeeLoading = false;
            }, function myError(response) {
                $("#pendFeeErrorBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $rootScope.pendFeeLoading = false;
            });
        }

        $scope.fetchPendFeesForAdm = function(payRef, consId, invAmt) {
            $("#feeClaimErrBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            $scope.stdInvData = new Object();
            $scope.pendListForClaim = [];
            var fetchFeeData = Object.create(null);
            fetchFeeData.admNo = consId;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $rootScope.claimFeeLoading = true;
            $scope.paymentCalimed = false;
            $http({
                method: "POST",
                url: path + "/pendFee/fetch",
                data: JSON.stringify(fetchFeeData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    var feeData = response.data.pendList;
                    $scope.stdInvData.admission_no = consId;
                    $scope.stdInvData.pay_ref = payRef;
                    $scope.stdInvData.invAmt = invAmt;
                    $scope.stdInvData.invAmtHTML = get_formatted_data(invAmt, AMOUNT, FUNC_GET_AMT);
                    $scope.stdInvData.name = feeData[0].name;
                    for (var e in $scope.all_standards) {
                        if (feeData[0].standard == $scope.all_standards[e].std) {
                            $scope.stdInvData.std_desc = $scope.all_standards[e].std_desc;
                            break;
                        }
                    }
                    for (var e in $scope.all_sections) {
                        if (feeData[0].section == $scope.all_sections[e].sect) {
                            $scope.stdInvData.sect_desc = $scope.all_sections[e].sect_desc;
                            break;
                        }
                    }
                    for (var i in feeData) {
                        feeData[i].formatted_fees = get_formatted_data(feeData[i].fees, AMOUNT);
                        var created_at_str = feeData[i].created_at.split("-");
                        feeData[i].created_at_str = created_at_str[2] + "/" + created_at_str[1] + "/" + created_at_str[0];
                    }
                    $scope.pendListForClaim = feeData;
                    $("#feeClaimErrBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                } else if (response.data.respCode == "7196") {
                	 $scope.stdInvData.admission_no = consId;
                     $scope.stdInvData.pay_ref = payRef;
                     $scope.stdInvData.invAmt = invAmt;
                     $scope.stdInvData.invAmtHTML = get_formatted_data(invAmt, AMOUNT, FUNC_GET_AMT);
                    $("#feeClaimErrBox").html('<i class="fa fa-warning"></i> No pending requests against this admission number. Please Raise a request against this admission number and then satisfy that with this').removeClass("success-found hidden").addClass("error-found");
                }else{
                	$("#feeClaimErrBox").html('<i class="fa fa-warning"></i>' + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $rootScope.claimFeeLoading = false;
            }, function myError(response) {
                $("#feeClaimErrBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $rootScope.claimFeeLoading = false;
            });
        }
        $scope.satisfyThisPayment = function(index) {
            var paymentToBeMatched = $scope.pendListForClaim[index];
            $("#pendFeeErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            $rootScope.feeData = [];
            $rootScope.feesList = [];
            $scope.satisfyFlag = true;
            var feeData = paymentToBeMatched;
            feeData.status_msg = status;
            var feeList = paymentToBeMatched.feeTypesList;
            for (var f in feeList) {
                feeList[f].disabled = true;
            }
            for (var e in $scope.all_standards) {
                if (feeData.standard == $scope.all_standards[e].std) {
                    feeData.std_desc = $scope.all_standards[e].std_desc;
                    break;
                }
            }
            for (var e in $scope.all_sections) {
                if (feeData.section == $scope.all_sections[e].sect) {
                    feeData.sect_desc = $scope.all_sections[e].sect_desc;
                    break;
                }
            }
            feeData.payMode = $scope.payMode;
            $rootScope.feeData = feeData;
            $rootScope.feesList = feeList;
            var exp_date_str = feeData.expiry_date.split("-");
            $("#due_date").val(exp_date_str[2] + "/" + exp_date_str[1] + "/" + exp_date_str[0]);
            if ($rootScope.feeData.late_fee_appl_flag == "Y") {
                $scope.late_Fee_Appl = true;
                var over_due_date_str = feeData.over_due_date.split("-");
                $("#over_due_date").val(over_due_date_str[2] + "/" + over_due_date_str[1] + "/" + over_due_date_str[0]);
                $(function() {
                    $('#over_due_date').daterangepicker({
                            singleDatePicker: true,
                            showDropdowns: true,
                            format: 'DD/MM/YYYY',
                            minDate: new Date()
                        },
                        function(start, end, label) {});
                });
            }
            $scope.TotFeeCalculate();
        }
        $scope.TotFeeCalculate = function() {
            var amt = 0;
            for (var i in $scope.feesList) {
                amt += $scope.feesList[i].fees;
            }
            $scope.feeData.totalForAmt = get_formatted_data(amt, AMOUNT);
        }

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }

        function checkBlank(value) {
            if ( value == null || value == undefined || value == "" ) {
                return true;
            }
            return false;
        }
        $scope.resend_receipt = function() {
        	$("#mainErrorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            var resendReciptData 	 		  = Object.create(null);
            resendReciptData.paymentReference = $rootScope.feeData.payment_reference;
            resendReciptData.receiptResend	  = "Y";
			$rootScope.mainLoading 			  = true;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/resend/feeReq",
                data: JSON.stringify(resendReciptData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
	                if (response.data.respCode == "7000") {
	                	 $("#mainErrorBox").html("<i class='fa fa-check'></i>" + response.data.respMsg).removeClass("error-found hidden").addClass("success-found ");
	                }else{
	                	 $("#mainErrorBox").html('<i class="fa fa-warning"></i>' + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
	                }
					$rootScope.mainLoading 			  = false;
                }, function myError(response) {
                    $("#mainErrorBox").html('<i class="fa fa-warning"></i>' + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                    console.log(JSON.stringify(response));
					$rootScope.mainLoading 			  = false;
                });
        };
        $scope.print_fee_data = function() {
            var popupWinindow = window.open('', '_blank', 'width=1000,height=700,scrollbars=no,menubar=no,toolbar=no,location=no,status=no,titlebar=no');
            popupWinindow.document.open();
            var displayDiv = "";
            displayDiv = '<!DOCTYPE html>';
            displayDiv += "<html>";
            displayDiv += "<head>";
            displayDiv += "<meta name='viewport' content='width=device-width, initial-scale=1, maximum-scale=1.0, user-scalable=no'>";
            displayDiv += "<meta http-equiv='Content-Type' content='text/html; charset=ISO-8859-1'>";
            displayDiv += "		<META HTTP-EQUIV='CACHE-CONTROL' CONTENT='NO-CACHE'>";
            displayDiv += "<META HTTP-EQUIV='Pragma' CONTENT='no-cache'>";
            displayDiv += "<META HTTP-EQUIV='Expires' CONTENT='-1'>";
            displayDiv += "</head>";
            displayDiv += "<style>";
            displayDiv += "body{ font-size: 1em;line-height: 1.3;margin: 0 auto ;font-family: 'Roboto Condensed', sans-serif;width :800px; border:1px solid black;margin-top:20px;padding:15px }";
            displayDiv += ".sch-blk{width:100%;margin-top:15px;}";
            displayDiv += ".logo-div{width:15%;height:30%;}";
            displayDiv += ".logo{width	: 100px;margin: 1% 0% 0% 0%;background-repeat: no-repeat; background-size: contain;}";
            displayDiv += ".sch_data{text-align:center;width:60%;margin:0 auto;height:30%;}";
            displayDiv += ".left{float:left;}";
            displayDiv += ".right{float:right;}";
            displayDiv += ".sch-name{font-size:1.3em;text-transform: uppercase;}";
            displayDiv += ".receipt{text-transform: uppercase;text-decoration: underline;margin-top:3px;font-size:1.2em;width:100%;text-align:center}";
            displayDiv += ".small {font-size:0.8em}";
            displayDiv += ".pay-data{width:25%;height:30%;}";
            displayDiv += ".header{font-weight: 700;}";
            displayDiv += ".std_data{margin-top:10px}";
            displayDiv += ".inline{display:inline;}";
            displayDiv += ".inline-blk{display:inline-block;}";
            displayDiv += ".to-upper{text-transform: uppercase;}";
            displayDiv += ".underline{text-decoration: underline;}";
            displayDiv += ".left_text{text-align:left}";
            displayDiv += ".center_text{text-align:center}";
            displayDiv += ".right_text{text-align:right}";
            displayDiv += ".header-blk{margin-bottom:15px}";
            displayDiv += ".std-left{float:left;width:35%;text-align:left}";
            displayDiv += ".std-center{float:left;width:35%;text-align:center}";
            displayDiv += ".std-right{float:right;width:30%;text-align:right}";
            displayDiv += ".fee-left{width:10%;text-align:center}";
            displayDiv += ".fee-center{width:60%;text-align:left}";
            displayDiv += ".fee-right{width:30%;text-align:right}";
            displayDiv += ".fee-data {width:100%;}";
            displayDiv += "table {border-collapse: collapse;}";
            displayDiv += "table,th,td{border: 1px solid black;}";
            displayDiv += "</style>";
            displayDiv += "<body>";
            displayDiv += "	<div class='sch-blk'>";
            displayDiv += "		<div class='logo-div left'>";
            displayDiv += $('#merchImage').html();
            displayDiv += "		</div>";
            displayDiv += "		<div class='sch_data left'> ";
            displayDiv += "			<span class='sch-name'>" + $scope.merchName + "</span><br>";
            displayDiv += "			<span class='small'>" + $scope.merchAddress + "</span><br>";
            displayDiv += "			";
            displayDiv += "		</div>";
            displayDiv += "		<div class='pay-data right right_text'> ";
            displayDiv += "			<span class='small'>Ref : &nbsp</span><span>" + $rootScope.feeData.payment_reference + "</span><br>";
            displayDiv += "			<span class='small'>Date : &nbsp</span><span>" + $scope.statusDate + " &nbsp &nbsp &nbsp &nbsp &nbsp </span><br>";
            displayDiv += "		</div>";
            displayDiv += "	</div>";
            displayDiv += "	<br><br><br>";
            displayDiv += "	<div class='receipt'><span >Receipt</span></div>";
            displayDiv += "	<div class='std_data'>";
            displayDiv += "		<div class=''>";
            displayDiv += "			<div class='std-left'>";
            displayDiv += "				<span>Student Name : </span>";
            displayDiv += "				<span id='name'>" + $rootScope.feeData.name + " </span>";
            displayDiv += "			</div>";
            displayDiv += "			<div class='std-left'>";
            displayDiv += "				<span>Parent Name : </span>";
            displayDiv += "				<span id='parent_name'>" + $rootScope.feeData.guardian_name + "</span>";
            displayDiv += "			</div>";
            displayDiv += "			<div class='std-right'>";
            displayDiv += "				<span>Admission No : </span>";
            displayDiv += "				<span id='parent_name'>" + $rootScope.feeData.admission_no + "</span>";
            displayDiv += "			</div>";
            displayDiv += "		</div><br><br>";
            displayDiv += "		<div class=''>";
            displayDiv += "			<div class='std-left'>";
            displayDiv += "				<span>Standard : </span>";
            displayDiv += "				<span id='std'>" + $rootScope.feeData.std_desc + " </span>";
            displayDiv += "			</div>";
            displayDiv += "			<div class='std-left'>";
            displayDiv += "				<span>Section : </span>";
            displayDiv += "				<span id='sect'>" + $rootScope.feeData.sect_desc + " </span>";
            displayDiv += "			</div>";
            displayDiv += "			<div class='std-right'>";
            displayDiv += "				<span>Year Of Admission : </span>";
            displayDiv += "				<span id='parent_name'>" + $rootScope.feeData.year_of_admission + "</span>";
            displayDiv += "			</div>";
            displayDiv += "		</div><br>		";
            displayDiv += "	</div>";
            displayDiv += "	<br><br><br>";
            displayDiv += "	<div >";
            displayDiv += "		<table class='fee-data' >";
            displayDiv += "			<tr>";
            displayDiv += "				<th class='fee-left'>Sl. No.</th>";
            displayDiv += "				<th class='fee-center'>Fee type</th>";
            displayDiv += "				<th class='fee-right'>Amount (Rs.)</th>";
            displayDiv += "			</tr>";
            var incr = 1;
            for (var e in $rootScope.feesList) {
                displayDiv += "			<tr>";
                displayDiv += "				<td class='fee-left'>" + incr++ + "</td>";
                displayDiv += "				<td class='fee-center'>" + $rootScope.feesList[e].fee_type_str + "</td>";
                displayDiv += "				<td class='fee-right'>" + $rootScope.feesList[e].formatted_fees + "</td>";
                displayDiv += "			</tr>";
            }
            displayDiv += "			<tr>";
            displayDiv += "				<td class='fee-left'></td>";
            displayDiv += "				<td class='fee-center'>Total<br> Payment Mode : " + $scope.feeData.payMode + "</td>";
            displayDiv += "				<td class='fee-right'>" + $rootScope.feeData.totalForAmt + "<br> </td>";
            displayDiv += "			</tr>";
            displayDiv += "		</table>";
            displayDiv += "	</div><br><br>";
            displayDiv += "	<div>";
            displayDiv += "		<span class=''>In words :<span>";
            displayDiv += "		<span class='header center'>" + $rootScope.feeData.inWords + "<span>";
            displayDiv += "	</div><br>";
            displayDiv += "	<div class='center_text'>(N.B : Fees once paid will not be refunded under any circumstances)</div><br>";
            displayDiv += "	<div class='right_text'>For : \"" + $scope.merchName + " \"</div> ";
            displayDiv += "</body>";
            displayDiv += '<script>';
            displayDiv += '	window.onload = function(){';
            displayDiv += '		window.print();';
            displayDiv += '		setTimeout(function(){';
            displayDiv += '		window.close();';
            displayDiv += '		},500);';
            displayDiv += '	}';
            displayDiv += '</script>';
            displayDiv += '</html>';
            console.log(displayDiv);
            popupWinindow.document.write(displayDiv);
            popupWinindow.document.close();
        }
    }]);