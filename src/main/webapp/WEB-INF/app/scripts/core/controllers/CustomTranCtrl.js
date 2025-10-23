angular.module('theme.demos.CustomTranCtrl', [])
    .controller('CustomTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$window', '$location', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $window, $locaton, $compile) {
        'use strict';
        $scope.loading = false;
        $("#loader_1").hide();
        $scope.resend = {};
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
			"Z": "All"
        };
       $scope.statusMap	= {"A":"all","E":"expired","F":"failed","I":"pending","R":"reversed","C":"successful","U":"unclaimed","Z":"attempted"};
		$scope.rev_statusMap = {
                                "A": "Approved",
                                "I": "Open",
                                "F": "Failed",
                                "U": "Insufficient Fund",
                                "D": "Deleted",
                                "R": "Reversed",
                                "H": "On Hold"
                            };
        $scope.init = function() {
            $scope.loader_resend = false;
            $scope.resend_all = false;
            $rootScope.navigated = true;
            $scope.merchant_name = "";
            var cur_url = document.URL.split("?");
            $scope.status = (cur_url[cur_url.length - 1]).split("=")[1];
            ($scope.status == 'A') ? $("#ALL").show(): $("#ALL").hide();
            $("#TranType").html($scope.headingMap[$scope.status] + ' ');
            $scope.status = $scope.statusMap[$scope.status];
            $rootScope.bindDataTable($("#tabletoolsAll"),true);
            $rootScope.tabletoolsAll.rows().remove().draw();
            $scope.tableHeadingMap();
			$timeout(function(){
				$('input[type=search]').val("");
			},2000);
			$('input[type=search]').val("");
        };
        $('input.toggle-vis').on('click', function(e) {
            var column = $rootScope.tabletoolsAll.column($(this).attr('data-column'));
            column.visible(!column.visible());
			$rootScope.recompile();
        });
        $scope.go_to_reverse = function() {
            $window.location.href = $location.absUrl().split("#")[0] + "#/MTran?status=R";
        };
        $scope.pay_ref_for_cancel = "";
        $scope.submitDate = function(x) {
        	$scope.more_exists =false;
			$('input[type=search]').val("");
            $rootScope.navigated = false;
            $scope.errorFound = false;
            $("#errorBox").html("").removeClass("error-found").addClass("success-found hidden");
            $scope.unclaimedTxn.name = "merchant_inquire_payments";
            $scope.unclaimedTxn.user_id = $cookies['xuser_id'];
            $scope.unclaimedTxn.status = $scope.status;
            $scope.unclaimedTxn.sub_status = $scope.sub_status;
            $scope.unclaimedTxn.ign_status = $scope.ign_status;
            var cur_url = document.URL.split("?");
            $scope.unclaimedTxn.txn_list_ref = (cur_url[cur_url.length - 1]).split("=")[1];
            $scope.unclaimedTxn.instn_id = $cookies['xinstn_id'];
            if (x == 'U') {
                ref_index = 0;
                $rootScope.tabletoolsAll.rows().remove().draw();
                $scope.unclaimedTxn.last_index = "" ;
            	$scope.unclaimedTxn.from_date    = $scope.date_range_start;
    		   	$scope.unclaimedTxn.to_date      = $scope.date_range_end;
                $scope.total_amount = 0;
                $("#total_amount").html("Total Amount : ");
				$scope.unclaimedTxn.payment_reference = $("#payment_reference").val().trim();
				if($scope.unclaimedTxn.payment_reference != undefined && $scope.unclaimedTxn.payment_reference != null && $scope.unclaimedTxn.payment_reference.trim() != ""){
				   $scope.unclaimedTxn.from_date    = "";
				   $scope.unclaimedTxn.to_date      = "";
			    }
            } else {
                //$scope.unclaimedTxn.start_num += 20;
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
                if ((cur_url[cur_url.length - 1]).split("=")[1] == $scope.unclaimedTxn.txn_list_ref) {
                    $scope.loading = false;
                    $scope.more_exists_loading = false;
                    console.log(JSON.stringify(response));
                    if(response.data.requests != null){
						$scope.filter_data(response.data.requests);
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
                }
            }, function myError(response) {
                $scope.errorFound = true;
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                console.log(JSON.stringify(response));
                $("#submit").prop('disabled', false);
                $timeout(function() {
                    $scope.loading = false;
                    $scope.more_exists_loading = false;
                });
            });
        };
        $scope.tableHeadingMap = function() {
            $("#total_amount").html("").addClass("hidden");
            $("#cancel_invoice").hide();
            $scope.revd_amt_show 	   = false;
            $scope.card_hold_name_show = false;
            $scope.additional_data	   = true;
			$scope.txn_id_required	   = false;
 			
			$rootScope.tabletoolsAll.column(3).visible(false);
			$rootScope.tabletoolsAll.column(9).visible(false);
			$rootScope.tabletoolsAll.column(10).visible(false);
			$rootScope.tabletoolsAll.column(11).visible(false);
            $rootScope.tabletoolsAll.column(12).visible(false);
			$rootScope.tabletoolsAll.column(14).visible(false);
            $rootScope.tabletoolsAll.column(13).visible(false);
            $rootScope.tabletoolsAll.column(15).visible(false);
			$rootScope.tabletoolsAll.column(16).visible(false);
			$rootScope.tabletoolsAll.column(17).visible(false);
			$rootScope.tabletoolsAll.column(18).visible(false);
			
			$rootScope.tabletoolsAll.column(21).visible(false);
			$rootScope.tabletoolsAll.column(22).visible(false);
			$rootScope.tabletoolsAll.column(23).visible(false);
			$rootScope.tabletoolsAll.column(24).visible(false);
			
			$($rootScope.tabletoolsAll.column(12).header()).addClass("noExport");
            $($rootScope.tabletoolsAll.column(15).header()).addClass("noExport");
            $($rootScope.tabletoolsAll.column(25).header()).addClass("noExport");
            if ($("#TranType").html().split(" ")[0] == "All") {
                $rootScope.tabletoolsAll.column(25).visible(false);
                $rootScope.tabletoolsAll.column(12).visible(false);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(17).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(18).header()).addClass("noExport");
            } else if ($("#TranType").html().split(" ")[0] == "Expired") {
                $scope.sub_status = "D";
                $rootScope.tabletoolsAll.column(25).visible(false);
                $($rootScope.tabletoolsAll.column(12).header()).text('Description');
				$($rootScope.tabletoolsAll.column(12).header()).removeClass("noExport");
                $("#fund_source").html("Description");
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
				$rootScope.tabletoolsAll.column(15).visible(true);
                $scope.sub_status = "D";
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(17).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(18).header()).addClass("noExport");
				document.getElementById("checkbox-15").checked = true;
            } else if ($("#TranType").html().split(" ")[0] == "Failed") {
                $scope.ign_status = "D";
                $rootScope.tabletoolsAll.column(25).visible(false);
                $($rootScope.tabletoolsAll.column(12).header()).text('Description');
				$($rootScope.tabletoolsAll.column(12).header()).removeClass("noExport");
                $rootScope.tabletoolsAll.column(12).visible(true);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
				$rootScope.tabletoolsAll.column(15).visible(true);
                $("#fund_source").html("Description");
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(17).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(18).header()).addClass("noExport");
				document.getElementById("checkbox-15").checked = true;
            } else if ($("#TranType").html().split(" ")[0] == "Pending") {
                $scope.resend_all = true;
                $scope.sub_status = "I";
                $("#cancel_invoice").show();
                $rootScope.tabletoolsAll.column(25).visible(true);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $rootScope.tabletoolsAll.column(11).visible(false);
                $rootScope.tabletoolsAll.column(4).visible(false);
                $rootScope.tabletoolsAll.column(10).visible(false);
				$rootScope.tabletoolsAll.column(12).visible(true);
                document.getElementById("checkbox-4").checked = false;
                document.getElementById("checkbox-10").checked = false;
                document.getElementById("checkbox-11").checked = false;
                $($rootScope.tabletoolsAll.column(12).header()).text('Payment URL');
                $($rootScope.tabletoolsAll.column(25).header()).text('Cons. Email/ Mobile');
                document.getElementById("checkbox-12").checked = true;
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(12).header()).removeClass("noExport");
				$($rootScope.tabletoolsAll.column(17).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(18).header()).addClass("noExport");
                $("#fund_source").html("Payment URL");
            } else if ($("#TranType").html().split(" ")[0] == "Reversed") {
                $scope.sub_status = "E";
                $rootScope.tabletoolsAll.column(25).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
                $rootScope.tabletoolsAll.column(10).visible(false);
                $rootScope.tabletoolsAll.column(11).visible(false);
                document.getElementById("checkbox-10").checked = false;
                document.getElementById("checkbox-11").checked = false;
            } else if ($("#TranType").html().split(" ")[0] == "Successful") {
                $scope.card_hold_name_show = true;
                $("#total_amount").html("").removeClass("hidden");
                $scope.ign_status = "E";
                $scope.revd_amt_show = true;
                $scope.show_reverse_button = true;
				$scope.txn_id_required	   = true;
				$rootScope.tabletoolsAll.column(7).visible(false);
                $rootScope.tabletoolsAll.column(10).visible(false);
                $rootScope.tabletoolsAll.column(11).visible(false);
				$rootScope.tabletoolsAll.column(17).visible(true);
				$rootScope.tabletoolsAll.column(18).visible(true);
				$rootScope.tabletoolsAll.column(25).visible(true);
                document.getElementById("checkbox-10").checked = false;
                document.getElementById("checkbox-11").checked = false;
				document.getElementById("checkbox-17").checked = true;
				document.getElementById("checkbox-18").checked = true;
				
            } else if ($("#TranType").html().split(" ")[0] == "Unclaimed") {
                $scope.sub_status = "N";
                $scope.show_claim_button = true;
                $rootScope.tabletoolsAll.column(25).visible(true);
                $rootScope.tabletoolsAll.column(10).visible(false);
                $rootScope.tabletoolsAll.column(11).visible(false);
                document.getElementById("checkbox-10").checked = false;
                document.getElementById("checkbox-11").checked = false;
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(17).header()).addClass("noExport");
				$($rootScope.tabletoolsAll.column(18).header()).addClass("noExport");
            }
        };
        $scope.filter_data = function(tran_list) {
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
        };
		var get_addnl_info_data = function(obj,str){
			try{
				obj = JSON.parse(obj);
			}catch(err) {
				return "N/A";
			}
			if(obj[str] == undefined){
				return "N/A";
			}
			return obj[str];
		}
        $scope.update_all = function(tran_list) {
			var data = [];
            for (var i = 0; i < tran_list.length; i++) {
                if (tran_list[i].sub_status != "E" && tran_list[i].sub_status != "N"){
						var row  = [];
						row.push('');
						row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
						row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
						row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
						row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
						row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
						row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
						row.push(get_formatted_data(tran_list[i].revd_amt, AMOUNT));
						row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
						row.push(get_formatted_data(tran_list[i].store_id));
						row.push(get_formatted_data(tran_list[i].fmt_operator_id));
						row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
						row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
						row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
						row.push(' ');
						row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
						row.push(get_formatted_data(tran_list[i].remarks));
						
						row.push(get_formatted_data(tran_list[i].confirm_id));
						row.push(get_formatted_data(tran_list[i].auth_id));
						row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
						row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
						row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
						row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
						row.push('');
						data.push(row);
                    ref_index++;
            }
        }
		$rootScope.tabletoolsAll.rows.add(data).draw();
	}
        $scope.update_expired = function(tran_list) {
			var data = [];
            for (var i = 0; i < tran_list.length; i++) {
				var row  = [];
					row.push('');
                    row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
                    row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
                    row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
                    row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].revd_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
                    row.push(get_formatted_data(tran_list[i].store_id));
                    row.push(get_formatted_data(tran_list[i].fmt_operator_id));
                    row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
                    row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_FAILED_DESCRIPTION));
                    row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
                    row.push('');
					row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
					row.push(get_formatted_data(tran_list[i].remarks));
					
					row.push(get_formatted_data(tran_list[i].confirm_id));
					row.push(get_formatted_data(tran_list[i].auth_id));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
					row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
					row.push('');
					data.push(row);
                ref_index++;
            }
			$rootScope.tabletoolsAll.rows.add(data).draw();
        };
        $scope.update_failed = function(tran_list) {
			var data = [];
            for (var i = 0; i < tran_list.length; i++) {
				var row  = [];
				row.push('');
                    row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
                    row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
                    row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
                    row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].revd_amt, AMOUNT));
					row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
                    row.push(get_formatted_data(tran_list[i].store_id));
                    row.push(get_formatted_data(tran_list[i].fmt_operator_id));
                    row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
                    row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_FAILED_DESCRIPTION));
                    row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
                    row.push('');
					row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
					row.push(get_formatted_data(tran_list[i].remarks));
					row.push(get_formatted_data(tran_list[i].confirm_id));
					row.push(get_formatted_data(tran_list[i].auth_id));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
					row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
					row.push('');
					data.push(row);
                ref_index++;
            }
			$rootScope.tabletoolsAll.rows.add(data).draw();
        }
        $scope.update_pending = function(tran_list) {
			var data = [];
            for (var i = 0; i < tran_list.length; i++) {
				var row  = [];
					row.push('');
                    row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
                    row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
                    row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
                    row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].revd_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
                    row.push(get_formatted_data(tran_list[i].store_id));
                    row.push(get_formatted_data(tran_list[i].fmt_operator_id));
                    row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
                    row.push(get_formatted_data(tran_list[i].pg_url_shortcode));
					row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
                    row.push('');
					row.push(get_formatted_data(tran_list[i],REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
					row.push(get_formatted_data(tran_list[i].remarks));
                    row.push(get_formatted_data(tran_list[i].confirm_id));
					row.push(get_formatted_data(tran_list[i].auth_id));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
					row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
					row.push(get_formatted_data(tran_list[i], ACTION, FUNC_RESEND, ref_index));
					data.push(row);
                ref_index++;
            }
			$rootScope.tabletoolsAll.rows.add(data).draw();
        }
        $scope.update_reversed = function(tran_list) {
			var data = [];
            for (var i = 0; i < tran_list.length; i++) {
				var row  = [];
					row.push('');
                    row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
                    row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
                    row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
                    row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i].revd_amt, AMOUNT));
                    row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
                    row.push(get_formatted_data(tran_list[i].store_id));
                    row.push(get_formatted_data(tran_list[i].fmt_operator_id));
                    row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
                    row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
                    row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
                    row.push('');
					row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
					row.push(get_formatted_data(tran_list[i].remarks));
					
					row.push(get_formatted_data(tran_list[i].confirm_id));
					row.push(get_formatted_data(tran_list[i].auth_id));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
					row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
					row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
					row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
					row.push('');
					data.push(row);
                ref_index++;
            }
			$rootScope.tabletoolsAll.rows.add(data).draw();
        };
        $scope.update_success = function(tran_list) {
			var data = [];
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
					var row  = [];
                    if (tran_list[i].sub_status == "C" || tran_list[i].sub_status == "R" || tran_list[i].sub_status == "V") {
                        if (tran_list[i].sub_status == "C") {
                            $scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt);
                        } else if (tran_list[i].sub_status == "V") {
                            $scope.total_amount = $scope.total_amount + parseFloat(tran_list[i].invoice_amt) - parseFloat(tran_list[i].revd_amt);
                        }
						row.push('');
                            row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
                            row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
                            row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
                            row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
                            row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
                            row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
                            row.push(get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index));
                            row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
                            row.push(get_formatted_data(tran_list[i].store_id));
                            row.push(get_formatted_data(tran_list[i].fmt_operator_id));
                            row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
                            row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
                            row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
                            row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
							row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
							row.push(get_formatted_data(tran_list[i].remarks));
                            row.push(get_formatted_data(tran_list[i].confirm_id));
    						row.push(get_formatted_data(tran_list[i].auth_id));
							row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
							row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
							row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
							row.push(get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index));
							data.push(row);
                        ref_index++;
                    }
                }
            }
			$rootScope.tabletoolsAll.rows.add(data).draw();
        };
        $scope.update_unclaimed = function(tran_list) {
			var data = [];
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (!(tran_list[i].sub_status == "E" || tran_list[i].sub_status == "V")) {
						var row  = [];
							row.push('');
                            row.push(get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP));
                            row.push(get_formatted_data(tran_list[i].payment_date, DATE_TIME));
                            row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index));
                            row.push(get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP));
                            row.push(get_formatted_data(tran_list[i].invoice_amt, AMOUNT));
                            row.push(get_formatted_data(tran_list[i].total_amt, AMOUNT));
                            row.push(get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index));
                            row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index));
                            row.push(get_formatted_data(tran_list[i].store_id));
                            row.push(get_formatted_data(tran_list[i].fmt_operator_id));
                            row.push(get_formatted_data(tran_list[i], CUSTOMER_REF));
                            row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
                            row.push(get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL));
							row.push(' ');
							row.push(get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_ADDITIONAL_DATA, ref_index));
							row.push(get_formatted_data(tran_list[i].remarks));
                            row.push(get_formatted_data(tran_list[i].confirm_id));
    						row.push(get_formatted_data(tran_list[i].auth_id));
							row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Product Offered"));
							row.push(get_addnl_info_data(JSON.parse(JSON.stringify(tran_list[i].addnl_info)),"Customer Name")),
							row.push(get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_TYPE));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_PAYMENT_ADDRESS));
							row.push(get_formatted_data(tran_list[i],DESCRIPTION,FUNC_GET_INSTRUMENT_ADDRESS));
							row.push(get_formatted_data(tran_list[i], ACTION_CLAIM_CHECKBOX, ' ', ref_index));
							data.push(row);
                        ref_index++;
                    }
                }
            }
			$rootScope.tabletoolsAll.rows.add(data).draw();
        };
        $scope.clear = function(test) {
            if (test == 'A') {
                $scope.cancel.supId = "";
            } else if (test == 'B') {
                $scope.cancel.password = "";
            } else if (test == 'C') {
                $scope.cancel.amount = 0;
            } else if (test == 'D') {
                $scope.cancel.request_id = "";
            } else {
            	$scope.cancel = {amount:0,supId:"",password:"",request_id:""};
            }
        };
        $scope.check_number_operation = function() {
            $scope.authorize = false;
            $scope.c_data = [{flag:false}];
            $scope.proceed = false;
            $("#errorBox1").addClass("hidden");
            $("#authorize").hide();
            $("#reverse_process").hide();
            $scope.show_previous_reversal = false;
            if ($scope.cancelData == undefined) {
                $scope.cancelData = {
                    "payerList": [],
                    "payeeList": []
                };
            }
		$scope.validate_request = function(){
			//console.log("P"+$("#request_id").val()+"P");
			$("#errorBox1").html("");
			var request_id = $("#request_id").val();
			if(request_id === undefined || request_id == null || request_id == ""){
				$scope.clear('D');
			}
		};
            $scope.single_reversal = false;
            var index = $("input[name='RadioboxName']:checked").val();
			var store_id = "";
            if (index == undefined) {
                $("#errorBox1").html(get_formatted_data("You have not seleced any transaction to reverse.", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else {
                var obj = $("#tabletoolsAll").DataTable().row(index).data()[13];
				//$("#tabletoolsAll").DataTable().row(0).data()[13].data.store_id
				store_id = obj.data.store_id;
                $scope.cancel.amount 		= parseFloat(obj.total_amt) - parseFloat(obj.data.revd_amt);
                $scope.cancel.actual_amount = $scope.cancel.amount;
                $scope.fetch_previous_reversal_request(obj.data.payment_reference);
            }
			if(store_id != undefined && $rootScope.p_role != undefined && $rootScope.p_role != null && store_id != null && store_id != "" && $rootScope.p_role == "003"){
				console.log("USSER ROLE"+$rootScope.p_role);
				$scope.authorize = true;
				$("#authorize").show();
			}
		};
        $scope.fetch_previous_reversal_request = function(payment_reference) {
            $("#previous_reversal > tbody").empty();
            var request_object = {
                "merchant_id": $cookies['xinstn_id'],
                "orig_pay_ref": payment_reference,
                "ver": "1.0"
            };
            $scope.reversal_loading = true;
            $http({
                method: "POST",
                url: '/' + window.location.pathname.split('/')[1] + "/inquire/reversal",
                data: JSON.stringify(request_object),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.reversal_loading = false;
                //console.log("Request Successful"+JSON.stringify(response));
                if (response.data.resp_code == "0000") {
                    var rev_list = response.data.rev_list;
                    if (rev_list.length == 0) {
                        //$('#partial_detail tbody').append('</br><th colspan="5" align=left class="child pull-left"><td>Unable to fetch reversed data!!!</td></th>');
                    } else {
                        $scope.show_previous_reversal = true;
                        for (var i = 0; i < rev_list.length; i++) {
                            rev_list[i].event_id = (rev_list[i].event_id == "RMER") ? "Merchant initiated" : "EMI interest component";
							rev_list[i].created_at = getFormattedDate2(rev_list[i].created_at).split(" ");
                            var amount = parseFloat(rev_list[i].reverse_amt).toFixed(2);
                            var invoice_amt = parseFloat(rev_list[i].invoice_amt).toFixed(2);
                            if (amount == 0.0 || amount == invoice_amt) {
                                rev_list[i].reverse_amt = "Complete reversal";
                            } else {
                                rev_list[i].reverse_amt = "Partial reversal : " + get_formatted_data(parseFloat(rev_list[i].reverse_amt).toFixed(2), RECON_AMT) + "(&#8377)";
                            }
                            $('#previous_reversal tbody').append('<tr class="child"><td>' + get_formatted_data(rev_list[i].rev_pay_ref, NOWRAP) +
								'</td><td>' + get_formatted_data(rev_list[i].rev_reference) +
                                '</td><td>' + get_formatted_data(rev_list[i].created_at[0], NOWRAP) + '</td><td>' + get_formatted_data(rev_list[i].created_at[1], NOWRAP) +
                                '</td><td>' + get_formatted_data($scope.rev_statusMap[rev_list[i].state], NOWRAP) + '</td><td>' + get_formatted_data(rev_list[i].reverse_amt, NOWRAP) +
                                '</td><td>' + get_formatted_data(rev_list[i].event_id, NOWRAP) + '</td></tr>');
                        };
                    }
                }
            }, function myFailure(response) {
                $scope.reversal_loading = false;
                //console.log("Request Failed"+JSON.stringify(response));
                $("#errorBox1").html(get_formatted_data("Reversal request failed.", MESSAGE, '', FAILURE)).removeClass("hidden");
            });
        };
        $scope.cancelData = {
            "payerList": [],
            "payeeList": []
        };
        $scope.process_reversal = function() {
			console.log("DEBUG"+JSON.stringify($scope.cancel));
            $scope.c_data = [];
            $scope.cancelData.payeeList = [];
            if ($scope.authorize) {
                if ($scope.cancel.supId == null || $scope.cancel.supId == "" ) {
                    $("#errorBox1").html(get_formatted_data("Please enter supervisor id to process reversal.", MESSAGE, '', FAILURE)).removeClass("hidden");
                    return;
                }
				if($scope.cancel.password == null || $scope.cancel.password == ""){
					$("#errorBox1").html(get_formatted_data("Please enter supervisor password to process reversal.", MESSAGE, '', FAILURE)).removeClass("hidden");
					return;
				}
            }
			if($scope.cancel.amount == undefined){
					$("#errorBox1").html(get_formatted_data("Please enter valid reversal amount.", MESSAGE, '', FAILURE)).removeClass("hidden");
					return;
			}
			if($scope.cancel.request_id == undefined){
					$("#errorBox1").html(get_formatted_data("Request id length cannot be more than 32.", MESSAGE, '', FAILURE)).removeClass("hidden");
					return;
			}
            if(!($scope.cancel.actual_amount >= $scope.cancel.amount) || !($scope.cancel.amount > 0)){
				$("#errorBox1").html(get_formatted_data("Please enter valid reversal amount.", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            var index = $("input[name='RadioboxName']:checked").val();
            if (index == undefined) {
                $("#errorBox1").html(get_formatted_data("You have not seleced any transaction to reverse.", MESSAGE, '', FAILURE)).removeClass("hidden");
            } else {
                var obj = $("#tabletoolsAll").DataTable().row(index).data()[13];
                $scope.cancelData.payeeList.push(obj.data);
                $scope.c_data.push(obj.data);
                $scope.c_data[0].flag = true;
                $scope.c_data[0].status = "Processing";
                $scope.c_data[0].action = false;
            }
            var obj = $scope.cancelData.payeeList[0];
			console.log($scope.cancel.request_id);
            obj.rev_amt = $scope.cancel.amount;
            obj.request_id = $("#request_id").val();
            console.log($scope.cancelData.payeeList);
            $scope.show_load_reverse = true;
            $("#errorBox1").html(" ");
            $scope.errorFound = false;
            if ($scope.cancelData.payeeList == undefined || $scope.cancelData.payeeList == null || $scope.cancelData.payeeList.length == 0) {
                $("#errorBox1").html(get_formatted_data("You have not seleced any transaction to reverse.", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            $scope.cancelData.supId = $scope.cancel.supId;
            $scope.cancelData.password = $scope.cancel.password;
            $scope.cancelData.token = $cookies['xtoken'];
            $scope.cancelData.userId = $cookies['xuser_id'];
            $scope.cancelData.instnId = $cookies['xinstn_id'];
            console.log(JSON.stringify($scope.cancelData));
            console.log($scope.c_data);
            var arr = window.location.pathname.split('/');
            $("#reverse_process").show();
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/merchant/reverse/payments",
                data: JSON.stringify($scope.cancelData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.proceed = true;
                $scope.show_load_reverse = false;
                for (var i = 0; i < $scope.c_data.length; i++) {
                    $scope.c_data[i].flag = false;
                }
                if (response.data.respCode == "0000") {
                    console.log(JSON.stringify($scope.c_data));
                    for (var i = 0; i < response.data.successArr.length; i++) {
                        var x = response.data.successArr[i];
                        console.log(x);
                        console.log(x[1]);
                        console.log(x[1] == "9095");
                        $scope.c_data[i].status = (x[2] == "Reversal Successful") ? "Reversal Requested" : x[2];
                        $scope.c_data[i].action = (x[3] === "hide") ? false : true;
                        $scope.failed = true;
                        if (x[1] == "9095") {
		    	    //$("#reverse_process").hide();
                            $("#authorize").show();
                            if ($scope.authorize == false) {
                                $("#errorBox1").html(get_formatted_data("Please enter supervisor id and password to process reversal", MESSAGE, '', FAILURE)).removeClass("hidden");
                            } else {
                                $("#errorBox1").html(get_formatted_data("Invalid supervisor id or password ", MESSAGE, '', FAILURE)).removeClass("hidden");
                            }
                            $scope.authorize = true;
                        }
                    }
                } else {
	    	    $("#reverse_process").hide();
                    for (var i = 0; i < response.data.payeeList.length; i++) {
                        $scope.c_data[i].flag = true;
                        $scope.c_data[i].status = "failed";
                    }
                    $("#errorBox1").html(get_formatted_data(response.data.respMsg, MESSAGE, '', FAILURE)).removeClass("hidden");
                }
            }, function myError(response) {
                $scope.show_load_reverse = false;
                $("#errorBox1").html(get_formatted_data("Something went wrong...!", '', FAILURE)).removeClass("hidden");
                //console.log(JSON.stringify(response));
            });
        };
        $scope.claimTxn = function() {
            $scope.claimData = {
                "payerList": []
            };
            for (var i = 0; i < ref_index; i++) {
                var obj = $("#tabletoolsAll").DataTable().row(i).data()[13];
                console.log("checkbox " + i + " checked = " + obj.clicked);
                if (obj.clicked) {
		    obj.clicked = false;
                    //console.log("Checkbox at index " + i + " is checked.");
                    var claim_data = new Object();
                    //$scope.u_data[i].index = i;
                    claim_data.payment_reference = obj.data.payment_reference;
                    claim_data.invoice_id = obj.data.invoice_id;
                    claim_data.store_id = $("#myStore").val();
                    claim_data.address = $cookies['xinstn_id'];
                    claim_data.address_type = "M";
                    claim_data.index = i;
                    $scope.claimData.payerList.push(claim_data);
                }
            }
            if ($scope.claimData.payerList.length == 0) {
                $scope.loading = false;
                $scope.errorFound = false;
                $("#errorBox1").html("Please select checkbox for the reversal").removeClass("success-found hidden").addClass("error-found");
                return;
            }
            $scope.claimData.token = $cookies['xtoken'];
            $scope.claimData.userId = $cookies['xuser_id'];
            $scope.claimData.instnId = $cookies['xinstn_id'];
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
	    console.log(JSON.stringify($scope.claimData));
            //return;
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
                        var nth = (parseInt(x[0])+1).toString();

                        console.log(typeof x[1] + "  " + x[1] + "  " + (x[1] == "0000") + " " + nth + " " + JSON.stringify(x));
                        if (x[1] == "0000") {
                            $(".table-striped>tbody>tr:nth-child(" + nth + ")").css({
                                "background-color": "green",
                                "color": "white"
                            });
                        } else {
                            $(".table-striped>tbody>tr:nth-child(" + nth + ")").css({
                                "background-color": "red",
                                "color": "white"
                            });
                        }
                    }
                    $scope.errorFound = false;
                    $("#errorBox").html(" <span style='color:green'>Green</span> and <span style='color:red'>Red</span><p style='color:blue'> colors represent success and failure respectively</p>");
                } else {
                    $scope.errorFound = true;
                    $("#errorBox1").html(" " + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $scope.errorFound = true;
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                //console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        };
        $scope.resend_sms_or_email = function() {
            $("#resend").html("");
            var myCookies = getCookies();
            var enqData = Object.create(null);
            enqData.userId = myCookies[' xuser_id'];;
            enqData.instnId = myCookies[' xinstn_id'];
            enqData.token = myCookies['xtoken'];
            enqData.device_id = myCookies[' xdevice_id'];
            enqData.fmt_user_id = myCookies[' xfmt_user_id'];
            var additional_data = "";
            if (logged_in_type == "S") {
                additional_data = $("#tabletoolsAll").DataTable().row(cur_index).data()[16];
            } else {
                additional_data = $("#tabletoolsAll").DataTable().row(cur_index).data()[13];
            }
            if ($('input[name=typeofmessage]:checked').val() == "email") {
                console.log("REACED" + $scope.resend.email_id)
                enqData.emailId = $scope.resend.email_id;
            }
            if ($('input[name=typeofmessage]:checked').val() == "mobile") {
                console.log("REACED" + $scope.resend.mobile_number)
                enqData.mobileNo = $scope.resend.mobile_number;
            }
            enqData.invoiceId = additional_data.invoice_id;
            console.log(JSON.stringify(enqData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            var data;
            $("#loader_1").show();
            $.ajax({
                type: "POST",
                url: path + "/resend/message",
                data: JSON.stringify(enqData),
                contentType: "application/json; charset=utf-8",
                dataType: 'application/json'
            }).done(function(response) {
                $("#loader_1").hide();
                var responseData = JSON.parse(response.responseText);
                if (responseData.respCode == "0000") {
                    $("#resend").html("<p>SMS/Email has been sent successfully.</p>");
                } else {
                    $("#resend").html("<p>SMS/Email has not been sent.Please try again.</p>");

                }
            }).fail(function(response) {
                $("#loader_1").hide();
                //console.log(JSON.stringify(response));
                var responseData = JSON.parse(response.responseText);
                if (responseData.respCode == "0000") {
                    $("#resend").html("<p>SMS/Email has been sent successfully.</p>");
                } else {
                    console.log("TEST" + $scope.loader_1);
                    $("#resend").html("<p>SMS/Email has not been sent.Please try again.</p>");
                }
            });
        };

        function setDates(fd, td) {
            console.log(typeof fd + "  " + td);
            if (typeof fd == "undefined" || typeof td == "undefined") {
                $scope.errorFound = true;
                $("#errorBox").html(" Please check entered dates").removeClass("success-found hidden").addClass("error-found");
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
    	    	"timePicker24Hour": true,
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

        $scope.resend_to_all = function() {
            $("#errorBox").html("");
            var comma_seperated_payment_reference = "";
            var index_value = "";
            if (logged_in_type == "S") {
                index_value = 16;
            } else {
                index_value = 13;
            }
            for (var i = 0; i < $rootScope.tabletoolsAll.rows()[0].length; i++) {
                if (i != 0) {
                    comma_seperated_payment_reference += ",";
                }
                comma_seperated_payment_reference += $rootScope.tabletoolsAll.row(i).data()[index_value].value;
            }
            var enqData = Object.create(null);
            enqData.bulk_payment_reference_csv = comma_seperated_payment_reference;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/resend/message",
                data: JSON.stringify(enqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("TESE" + JSON.stringify(response));
                if (response.data.respCode == "7000") {

                    $("#errorBox").html("Request Successful").removeClass("error-found hidden").addClass("success-found");
                } else {
                    $("#errorBox").html("Request Failed").removeClass("success-found hidden").addClass("error-found");
                }
            }, function myError(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    $("#errorBox").html("Request Successful").removeClass("error-found hidden").addClass("success-found");
                } else {
                    $("#errorBox").html("Request Failed").removeClass("success-found hidden").addClass("error-found");
                }
            });
            $timeout(function() {
                $("#errorBox").html("");
            }, 5000);
        };
        $scope.check_channel = function() {
            $scope.loader_resend = false;
            $("#resend").html("");
            if ($('input[name=typeofmessage]:checked').val() == "email") {
                $scope.show_email = true;
                $scope.show_mobile = false;
                return;
            }
            if ($('input[name=typeofmessage]:checked').val() == "mobile") {
                $scope.show_email = false;
                $scope.show_mobile = true;
                return;
            }
            $scope.show_email = false;
            $scope.show_mobile = false;
        };
        $scope.showEasyPayData = function(index){
			
    		var additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13];
			console.log("1234"+additional_data);
    		var addnl_data = JSON.parse(additional_data.data.addnl_info);
    		var displayDiv = "";
			console.log(additional_data.data.addnl_info);
    		for (var i in addnl_data){
    			displayDiv += "<tr><td>"+i+"</td>";
    			displayDiv += "<td>"+addnl_data[i]+"</td></tr>";
    		}
    		$("#addnl_data").html(displayDiv);
        }
    	$rootScope.recompile = function() {
            //console.log("fvhf");
            $compile($(".relcomplieNeeded"))($scope);
            $(".relcomplieNeeded").removeClass("relcomplieNeeded").addClass("compileDone");
        };

    }]);
