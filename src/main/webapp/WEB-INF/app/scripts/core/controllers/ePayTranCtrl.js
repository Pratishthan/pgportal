angular.module('theme.demos.ePayTranCtrl', [])
    .controller('ePayTranCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$window', '$location', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $window, $locaton, $compile) {
        'use strict';
        $scope.loading = false;
        $("#loader_1").hide();
        $scope.resend = {};
        $scope.merchants = $rootScope.merchants;
        $scope.unclaimedTxn = Object.create(null);
        $scope.unclaimedTxn.start_num = 0;
        $scope.status = "";
		$scope.key_list = [];
        $scope.statusMap	= {"A":"all","E":"expired","F":"failed","I":"pending","R":"reversed","C":"successful","U":"unclaimed"};
        $scope.headingMap = {
            "A": "All",
            "E": "Expired",
            "F": "Failed",
            "I": "Pending",
            "R": "Reversed",
            "C": "Successful",
            "U": "Unclaimed"
        };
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
			logged_in_type = "T";
			$scope.parameters = document.URL.split("?");
			$scope.parameter_list = $scope.parameters[2].split("&")
            $scope.status 	= ($scope.parameter_list[0]).split("=")[1];
			$scope.form_type= ($scope.parameter_list[1]).split("=")[1];
			$scope.form_id	= ($scope.parameter_list[2]).split("=")[1];
            ($scope.status == 'A') ? $("#ALL").show(): $("#ALL").hide();
            $("#TranType").html($scope.form_type + ' ');
            $scope.status = $scope.statusMap[$scope.status];
			if($rootScope.tabletoolsAll != undefined && $rootScope.tabletoolsAll != null){
				$rootScope.tabletoolsAll.destroy();
			}
        };
		$timeout(function() {
            $scope.submitDate("U");
        });
        $('input.toggle-vis').on('click', function(e) {
            var column = $rootScope.tabletoolsAll.column($(this).attr('data-column'));
            column.visible(!column.visible());
        });
        $scope.go_to_reverse = function() {
            $window.location.href = $location.absUrl().split("#")[0] + "#/UnkTenTran?status=R";
        };
		$scope.transction_list = [];
        $scope.pay_ref_for_cancel = "";
        $scope.submitDate = function(x) {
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
				if($rootScope.tabletoolsAll != undefined)
                $rootScope.tabletoolsAll.rows().remove().draw();
                var dates = $("#date_range").html().replace(" to ", ",").split(",");
                $scope.unclaimedTxn.last_index = "" ;
				$scope.unclaimedTxn.from_date = dates[0] + " 00:00:00";
				$scope.unclaimedTxn.to_date = dates[1] + " 23:59:59";
				var search_criteria = ".*reference.*"+$scope.form_id+".*";
				$scope.unclaimedTxn.search = search_criteria; 
                $scope.loading = true;
                $scope.total_amount = 0;
                $("#total_amount").html("Total Amount : ");	
				$scope.transction_list = [];
            }
            $("#submit").prop('disabled', true);
			if($rootScope.tabletoolsAll != undefined)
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
                    console.log(JSON.stringify(response));
					if(response.data.requests != null){
						$scope.filter_data(response.data.requests);
					}else{
						if(response.data.requests == null || response.data.requests.length == 0){
							$("#errorBox").html(" No Data available!").removeClass("success-found hidden").addClass("error-found");
						}
					}
                    if (response.data.more_exists == "Y" && !isEmpty(response.data.last_index)) {
                    	$scope.unclaimedTxn.last_index =response.data.last_index ;
                        $scope.submitDate();
                    } else {
                        $compile($(".relcomplieNeeded"))($scope);
                        $("#submit").prop('disabled', false);
						if($rootScope.tabletoolsAll != undefined)
                        $rootScope.tabletoolsAll.buttons().enable();
                        $("#total_amount").html("Total Amount : " + get_formatted_data($scope.total_amount, AMOUNT));
                    }
                }
            }, function myError(response) {
                $scope.errorFound = true;
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        };
        $scope.tableHeadingMap = function() {
            $("#total_amount").html("").addClass("hidden");
            $("#cancel_invoice").hide();
            $scope.revd_amt_show = false;
            $rootScope.tabletoolsAll.column(10).visible(false);
			$rootScope.tabletoolsAll.column(6).visible(false);
			$rootScope.tabletoolsAll.column(7).visible(false);
			if($rootScope.p_role == "002"){
				$scope.show_reverse_button = true;
			}else{
				$("#tabletoolsAll").DataTable().column($("#tabletoolsAll").DataTable().columns()[0].length-1).visible(false);
			}			
            if ($scope.headingMap[$scope.status] == "Successful") {
                $("#total_amount").html("").removeClass("hidden");
            }
        };
		$scope.show_table = false;
        $scope.filter_data = function(tran_list){
			if(tran_list == null || tran_list.length == undefined || tran_list.length == 0){
				return;
			}
			if($scope.show_table == false){
				$scope.show_table = true;
				$scope.col_add = true;
				$scope.number_of_column = 1;
				var obj = JSON.parse(tran_list[0].addnl_info);
				var row = document.getElementById("myRow");
				for(var key in obj) {
						if(key != "reference"){
							$scope.number_of_column++;
							var cell = document.createElement("th");
							$scope.key_list.push(key);
							cell.innerHTML = key;
							row.appendChild(cell);
						}
						$scope.show_table = true;
				};
				var cell = document.createElement("th");
				cell.innerHTML = "Select";
				row.appendChild(cell);
				$rootScope.bindDataTable($("#tabletoolsAll"));
				$scope.tableHeadingMap();
			}
            $scope.update_success(tran_list);
            $rootScope.tabletoolsAll.on('order.dt search.dt', function() {
                $rootScope.tabletoolsAll.column(0, {
                    search: 'applied',
                    order: 'applied'
                }).nodes().each(function(cell, i) {
                    cell.innerHTML = i + 1;
                });
            }).draw();
        };
		var get_addnl_info_data = function(obj,index){
			var info = obj[$scope.key_list[index]]
			if(info != undefined){
				return info;
			}else{
				return "";
			}
		}
        $scope.update_success = function(tran_list) {
            console.log("TESTER2");
            if (!$rootScope.navigated){
				switch($scope.number_of_column-1){
					case 1:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 2:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 3:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 4:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 5:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),4),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 6:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),4),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),5),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 7:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),4),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),5),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),6),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 8:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),4),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),5),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),6),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),7),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 9:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),4),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),5),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),6),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),7),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),8),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
					case 10:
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
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
									get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
									get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
									get_formatted_data(tran_list[i].total_amt, AMOUNT),
									get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_PAYMENT_DETAIL, ref_index),
									get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
									get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),0),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),1),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),2),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),3),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),4),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),5),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),6),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),7),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),8),
									get_addnl_info_data(JSON.parse(tran_list[i].addnl_info),9),
									get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
								]).draw();
								ref_index++;
							}
						}
						break;
				}
				$timeout(function(){
					$("#checkbox-1").click();
					$("#checkbox-1").click();
				},100);
            }
        }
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
			console.log("P"+$("#request_id").val()+"P");
			$("#errorBox1").html("");
			var request_id = $("#request_id").val();
			if(request_id === undefined || request_id == null || request_id == ""){
				$scope.clear('D')
			}
		}
            $scope.single_reversal = false;
            var index = $("input[name='RadioboxName']:checked").val();
			var store_id = "";
            if (index == undefined) {
                $("#errorBox1").html(get_formatted_data("You have not seleced any transaction to reverse.", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else {
                var obj = $("#tabletoolsAll").DataTable().row(index).data()[10];
				//$("#tabletoolsAll").DataTable().row(0).data()[13].data.store_id
				store_id = obj.data.store_id;
                $scope.cancel.amount 		= parseFloat(obj.total_amt) - parseFloat(obj.data.revd_amt);
                $scope.cancel.actual_amount = $scope.cancel.amount;
                $scope.fetch_previous_reversal_request(obj.data.payment_reference);
            }
			if(store_id != undefined && $rootScope.p_role != undefined && $rootScope.p_role != null && store_id != null && store_id != "" && $rootScope.p_role == "003"){
				console.log("USSER ROLE"+$rootScope.p_role)
				$scope.authorize = true;
				$("#authorize").show();
			}
		};
        $scope.fetch_previous_reversal_request = function(payment_reference){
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
                console.log("Request Successful"+JSON.stringify(response));
                if (response.data.resp_code == "0000") {
                    var rev_list = response.data.rev_list;
                    if (rev_list.length == 0) {
                        $('#partial_detail tbody').append('</br><th colspan="5" align=left class="child pull-left"><td>Unable to fetch reversed data!!!</td></th>');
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
                console.log("Request Failed"+JSON.stringify(response));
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
                var obj = $("#tabletoolsAll").DataTable().row(index).data()[10];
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
                console.log(JSON.stringify(response));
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
                    console.log("Checkbox at index " + i + " is checked.");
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
            return;
            $http({
                method: "POST",
                url: path + "/merchant/claim/payments",
                data: JSON.stringify($scope.claimData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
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
                console.log(JSON.stringify(response));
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
                console.log(JSON.stringify(response));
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
        function checkParams(addnl_info) {
            var addnl_inf_json = Object.create(null);
            if (addnl_info != "") {
                addnl_inf_json = JSON.parse(addnl_info);
                if (addnl_inf_json.city == null || addnl_inf_json.city == undefined) {
                    addnl_inf_json.city = "NA";
                } 
                if (addnl_inf_json.name == null || addnl_inf_json.name == undefined) {
                    addnl_inf_json.name = "NA";
                }
                if (addnl_inf_json.mobile_no == null || addnl_inf_json.mobile_no == undefined) {
                    addnl_inf_json.mobile_no = "NA";
                }
                if (addnl_inf_json.tender_id == null || addnl_inf_json.tender_id == undefined) {
                    addnl_inf_json.tender_id = "NA";
                }
                if (addnl_inf_json.email == null || addnl_inf_json.email == undefined) {
                    addnl_inf_json.email = "NA";
                }
                if (addnl_inf_json.co_name == null || addnl_inf_json.co_name == undefined) {
                    addnl_inf_json.co_name = "NA";
                }
            } else {
                addnl_inf_json.city = "NA";
                addnl_inf_json.name = "NA";
                addnl_inf_json.mobile_no = "NA";
                addnl_inf_json.tender_id = "NA";
                addnl_inf_json.email = "NA";
                addnl_inf_json.co_name = "NA";
            }
            return addnl_inf_json;
        }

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
		
    }]);