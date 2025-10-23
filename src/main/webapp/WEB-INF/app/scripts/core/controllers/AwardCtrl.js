angular.module('theme.demos.AwardCtrl', [])
    .controller('AwardCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$window', '$location', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $window, $locaton, $compile) {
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
            "R": "Awarded",
            "C": "Award Management",
            "U": "Unclaimed"
        };
        $scope.statusMap = {
            "A": "A",
            "E": "F",
            "F": "F",
            "I": "I",
            "R": "C",
            "C": "C",
            "U": "I"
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
            var cur_url = document.URL.split("?");
            $scope.status = (cur_url[cur_url.length - 1]).split("=")[1];
            ($scope.status == 'A') ? $("#ALL").show(): $("#ALL").hide();
            $("#TranType").html($scope.headingMap[$scope.status] + ' ');
            $scope.status = $scope.statusMap[$scope.status];
            $rootScope.bindDataTable($("#tabletoolsAll"));
            $scope.fetchClosedTenders();
            $rootScope.tabletoolsAll.rows().remove().draw();
            $scope.tableHeadingMap();
        };
        
        $scope.fetchClosedTenders = function(){
           var fetchClosedTenders 			= Object.create(null);
           fetchClosedTenders.instn_id 		= $cookies['xinstn_id'];
		   fetchClosedTenders.purpose  		= 'A';
           $scope.tenders					= [];
  	   	   var arr=window.location.pathname.split('/');
  	   	   var path='/'+arr[1];
  	   	   $scope.loading = true;
  	   	   $http({
  	   	        method : "POST",
  	   	        url : path+"/enquire/tender",
  	   	        data : JSON.stringify(fetchClosedTenders),
  	   	        dataType: 'json'
  	   	    }).then(function mySucces(response) {
  	   	        if(response.data.resp_code == "7000") {
  					if(response.data.tender_list.length >0){
  						for(var i=0;i<response.data.tender_list.length;i++){
  							$scope.tenders.push(response.data.tender_list[i].tender_id);	
  						}
						$("#tender_id").autocomplete({
							source: $scope.tenders
						});
  					}else{
						$("#errorBox").html(get_formatted_data("No closed Tenders", MESSAGE, '', FAILURE)).removeClass("hidden");
					}
  				}else{
  					$("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
  				}
  		        $scope.loading = false;
  	   	    }, function myError(response) {
  				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
  	   	    	console.log(JSON.stringify(response));
  	   	    });
        }
       
      /*  $timeout(function() {
            $scope.submitDate("U");
        });*/
        $('input.toggle-vis').on('click', function(e) {
            var column = $rootScope.tabletoolsAll.column($(this).attr('data-column'));
            column.visible(!column.visible());
        });
        $scope.go_to_reverse = function() {
            $window.location.href = $location.absUrl().split("#")[0] + "#/MTran?status=R";
        };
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
                $rootScope.tabletoolsAll.rows().remove().draw();
                var dates = $("#date_range").html().replace(" to ", ",").split(",");
                $scope.unclaimedTxn.start_num = 0;
				if($scope.tender_id == null || $scope.tender_id == undefined || $scope.tender_id == ""){
					$scope.unclaimedTxn.from_date = dates[0] + " 00:00:00";
					$scope.unclaimedTxn.to_date = dates[1] + " 23:59:59";
					
				}else{
					var search_criteria = ".*search.*\"" + $scope.tender_id + "\".*";
					$scope.unclaimedTxn.search = search_criteria; 
					$scope.unclaimedTxn.from_date = "2017-01-01 00:00:00";
					$scope.unclaimedTxn.to_date = "2099-12-31 23:59:59";
				}
                $scope.loading = true;
                $scope.total_amount = 0;
                $("#total_amount").html("Total Amount : ");				
            } else {
                //$scope.unclaimedTxn.start_num += 20;
            }
            $("#submit").prop('disabled', true);
            $rootScope.tabletoolsAll.buttons().disable();
            console.log(JSON.stringify($scope.unclaimedTxn));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/merchant/inquire/payments",
                data: JSON.stringify($scope.unclaimedTxn),
                dataType: 'json'
            }).then(function mySucces(response) {
                var cur_url = document.URL.split("?");
                if ((cur_url[cur_url.length - 1]).split("=")[1] == $scope.unclaimedTxn.txn_list_ref) {
                    $scope.loading = false;
                    console.log(JSON.stringify(response));
                    $scope.filter_data(response.data.pay_list);
                    if (response.data.more_exists == "Y") {
                        $scope.unclaimedTxn.start_num = response.data.end_num + 1;
                        $scope.submitDate();
                    } else {
                        $compile($(".relcomplieNeeded"))($scope);
                        $("#submit").prop('disabled', false);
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
			$rootScope.tabletoolsAll.column(9).visible(false);
            $($rootScope.tabletoolsAll.column(13).header()).addClass("noExport");
            if ($("#TranType").html().split(" ")[0] == "All") {
                $rootScope.tabletoolsAll.column(13).visible(false);
                $rootScope.tabletoolsAll.column(9).visible(false);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
            } else if ($("#TranType").html().split(" ")[0] == "Expired") {
                $scope.sub_status = "D";
                $rootScope.tabletoolsAll.column(13).visible(false);
                $($rootScope.tabletoolsAll.column(9).header()).text('Description');
                $("#fund_source").html("Description");
                $rootScope.tabletoolsAll.column(9).visible(false);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
            } else if ($("#TranType").html().split(" ")[0] == "Failed") {
                $scope.ign_status = "D";
                $rootScope.tabletoolsAll.column(13).visible(false);
                $($rootScope.tabletoolsAll.column(9).header()).text('Description');
                $rootScope.tabletoolsAll.column(9).visible(false);
                $("#fund_source").html("Description");
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
            } else if ($("#TranType").html().split(" ")[0] == "Pending") {
                $scope.resend_all = true;
                $scope.sub_status = "I";
                $("#cancel_invoice").show();
                $rootScope.tabletoolsAll.column(13).visible(true);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $rootScope.tabletoolsAll.column(4).visible(false);
                document.getElementById("checkbox-4").checked = false;
                document.getElementById("checkbox-12").checked = true;
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
            } else if ($("#TranType").html().split(" ")[0] == "Reversed") {
                $scope.sub_status = "E";
                $rootScope.tabletoolsAll.column(13).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
                document.getElementById("checkbox-9").checked = true;
            } else if ($("#TranType").html().split(" ")[0] == "Award") {
                $("#total_amount").html("").removeClass("hidden");
                $scope.ign_status = "E";
                $scope.revd_amt_show = true;
                $rootScope.tabletoolsAll.column(7).visible(false);
                $scope.show_reverse_button = true;
                $rootScope.tabletoolsAll.column(13).visible(true);
                document.getElementById("checkbox-9").checked = true;
            } else if ($("#TranType").html().split(" ")[0] == "Unclaimed") {
                $scope.sub_status = "N";
                $scope.show_claim_button = true;
                $rootScope.tabletoolsAll.column(13).visible(true);
                $rootScope.tabletoolsAll.column(6).visible(false);
                $rootScope.tabletoolsAll.column(7).visible(false);
                document.getElementById("checkbox-9").checked = true;
                $($rootScope.tabletoolsAll.column(6).header()).addClass("noExport");
                $($rootScope.tabletoolsAll.column(7).header()).addClass("noExport");
            }
        };
        $scope.filter_data = function(tran_list) {
			var tempList = [];
            for (var i = 0; i < tran_list.length; i++) {
                var additional_info = tran_list[i].addnl_info;
                tran_list[i].tender_data = Object.create(null);
                tran_list[i].tender_data = checkParams(additional_info);
				console.log(" parsed "+tran_list[i]);
				for(var j=0;j<$scope.tenders.length;j++){
					console.log(" checking with  "+$scope.tenders[j]+" against "+ tran_list[i].tender_data.tender_id);
					if($scope.tenders[j] == tran_list[i].tender_data.tender_id){
						tempList.push(tran_list[i]);
						break;
					}
					console.log("checking next ");
				}
            }
			tran_list =tempList;
			console.log("filtered data "+JSON.stringify(tran_list));
            if ($("#TranType").html().split(" ")[0] == "All") {
                $scope.update_all(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Expired") {
                $scope.update_expired(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Failed") {
                $scope.update_failed(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Pending") {
                $scope.update_pending(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Awarded") {
                $scope.update_reversed(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Unclaimed") {
                $scope.update_unclaimed(tran_list);
            } else if ($("#TranType").html().split(" ")[0] == "Award") {
                $scope.update_success(tran_list);
            }
            $rootScope.tabletoolsAll.on('order.dt search.dt', function() {
                $rootScope.tabletoolsAll.column(0, {
                    search: 'applied',
                    order: 'applied'
                }).nodes().each(function(cell, i) {
                    cell.innerHTML = i + 1;
                });
            }).draw();
        };
        $scope.update_all = function(tran_list) {
            /*if(!$rootScope.navigated){ */
            for (var i = 0; i < tran_list.length; i++) {
                if (tran_list[i].sub_status != "E" && tran_list[i].sub_status != "N") {
                    $rootScope.tabletoolsAll.row.add(['',
                        get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                        get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                        get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                        get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                        get_formatted_data(tran_list[i].total_amt, AMOUNT),
                        get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                        get_formatted_data(tran_list[i], REFERENCE_DETAIL),
                        get_formatted_data(tran_list[i].address_type, DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
                        get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                        get_formatted_data(tran_list[i].tender_data.tender_id),
                        get_formatted_data(tran_list[i].tender_data.name),
                        ''
                    ]).draw();
                    ref_index++;
                }
            }
            /*}*/
        }
        $scope.update_expired = function(tran_list) {
            /*if(!$rootScope.navigated){*/
            for (var i = 0; i < tran_list.length; i++) {
                $rootScope.tabletoolsAll.row.add(['',
                    get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                    get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                    get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                    get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                    get_formatted_data(tran_list[i].total_amt, AMOUNT),
                    get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL),
                    get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_FAILED_DESCRIPTION),
                    get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                    get_formatted_data(tran_list[i].tender_data.tender_id),
                    get_formatted_data(tran_list[i].tender_data.name),
                    ''
                ]).draw();
                ref_index++;
            }
            /*}*/
        };
        $scope.update_failed = function(tran_list) {
            /*if(!$rootScope.navigated){*/
            for (var i = 0; i < tran_list.length; i++) {
                /*if(tran_list[i].sub_status != "D"){*/
                $rootScope.tabletoolsAll.row.add(['',
                    get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                    get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                    get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                    get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                    get_formatted_data(tran_list[i].total_amt, AMOUNT),
                    get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL),
                    get_formatted_data(tran_list[i], DESCRIPTION, FUNC_GET_FAILED_DESCRIPTION),
                    get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                    get_formatted_data(tran_list[i].tender_data.tender_id),
                    get_formatted_data(tran_list[i].tender_data.name),
                    ''
                ]).draw();
                ref_index++;
                /*}*/
            }
            /*}*/
        }
        $scope.update_pending = function(tran_list) {
            /*if(!$rootScope.navigated){*/
            for (var i = 0; i < tran_list.length; i++) {
                /*if(tran_list[i].sub_status != "N" && tran_list[i].sub_status != "P"){*/
                $rootScope.tabletoolsAll.row.add(['',
                    get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                    get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                    get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                    get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                    get_formatted_data(tran_list[i].total_amt, AMOUNT),
                    get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL),
                    get_formatted_data(tran_list[i].pg_url_shortcode),
                    get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                    get_formatted_data(tran_list[i].tender_data.tender_id),
                    get_formatted_data(tran_list[i].tender_data.name),
                    get_formatted_data(tran_list[i], ACTION, FUNC_RESEND, ref_index)
                ]).draw();
                ref_index++;
                /*}*/
            }
            /*}*/
        }

        $scope.update_reversed = function(tran_list) {
            /*if(!$rootScope.navigated){*/
            for (var i = 0; i < tran_list.length; i++) {
                $rootScope.tabletoolsAll.row.add(['',
                    get_formatted_data(tran_list[i].sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP),
                    get_formatted_data(tran_list[i].payment_date, DATE_TIME),
                    get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                    get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                    get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                    get_formatted_data(tran_list[i].total_amt, AMOUNT),
                    get_formatted_data(tran_list[i].revd_amt, AMOUNT),
                    get_formatted_data(tran_list[i].payment_reference),
                    get_formatted_data(tran_list[i].address_type, DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
                    get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                    get_formatted_data(tran_list[i].tender_data.tender_id),
                    get_formatted_data(tran_list[i].tender_data.name),
                    ''
                ]).draw();
                ref_index++;
            }
            /*}*/
        }
        $scope.update_success = function(tran_list) {
            console.log("TESTER2");
            if (!$rootScope.navigated) {
                for (var i = 0; i < tran_list.length; i++) {
                    if (tran_list[i].sub_status == "C") {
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
                            get_formatted_data(tran_list[i].address_type, DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            get_formatted_data(tran_list[i].tender_data.tender_id),
                            get_formatted_data(tran_list[i].tender_data.name),
                            get_formatted_data(tran_list[i], ACTION_REVERSE_RADIOBOX, ' ', ref_index)
                        ]).draw();
                        ref_index++;
                    }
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
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL, FUNC_GET_INVOICE_DETAIL, ref_index),
                            get_formatted_data(get_formatted_data(tran_list[i].invoice_date, DATE), NOWRAP),
                            get_formatted_data(tran_list[i].invoice_amt, AMOUNT),
                            get_formatted_data(tran_list[i].total_amt, AMOUNT),
                            get_formatted_data(tran_list[i], AMOUNT, FUNC_GET_REVD_AMT_DETAIL, ref_index),
                            get_formatted_data(tran_list[i], REFERENCE_DETAIL),
                            get_formatted_data(tran_list[i].address_type, DESCRIPTION, FUNC_GET_PAYMENT_STATUS),
                            get_formatted_data(tran_list[i], META_DATA, FUNC_GET_ATTEMPT_DETAIL),
                            get_formatted_data(tran_list[i].tender_data.tender_id),
                            get_formatted_data(tran_list[i].tender_data.name),
                            get_formatted_data(tran_list[i], ACTION_CLAIM_CHECKBOX, ' ', ref_index),
                        ]).draw();
                        ref_index++;
                    }
                }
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
			var index = $("input[name='RadioboxName']:checked").val();
			if(index == undefined || index == null || index == ""){
				$("#errorBox").html(get_formatted_data("You have not seleced any bidder ID.", MESSAGE, '', FAILURE)).removeClass("hidden");
				return;
			}			
			console.log("Index"+index);
			$scope.obj_to_send = Object.create(null);
			$scope.obj_to_send.token 			= $cookies['token'];
			$scope.obj_to_send.user_id 			= $cookies['xuser_id'];
			$scope.obj_to_send.instn_id 		= $cookies['xinstn_id'];
			$scope.obj_to_send.fmt_user_id		= $cookies['xfmt_user_id'];
			$scope.obj_to_send.status			= "A";
			$scope.obj_to_send.tender_id		= $("#tabletoolsAll").DataTable().row(index).data()[10].data.tender_data.tender_id;
			$scope.obj_to_send.bidder_id_list	= [];
			var app_number = $("#tabletoolsAll").DataTable().row(index).data()[10].data.tender_data.app_number;
			console.log("App Number"+app_number);
			$scope.obj_to_send.bidder_id_list.push(app_number);
			console.log(JSON.stringify($scope.obj_to_send));
			var arr = window.location.pathname.split('/');
			var path='/'+arr[1];
			$scope.loading = true;
			$http({
				method : "POST",
				url : path+"/modify/tender",
				data : JSON.stringify($scope.obj_to_send),
				dataType: 'json'
			}).then(function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				if(response.data.resp_code == "7000"){
						$("#errorBox").html(get_formatted_data("Bidder Got Awaded Successfully", MESSAGE, '', SUCCESS)).removeClass("hidden");
						$scope.temp_tenders = $scope.tenders;
						$scope.tenders = [];
						for(var i=0;i<$scope.temp_tenders.length;i++){
							if($scope.temp_tenders[i]!=$scope.obj_to_send.tender_id){
								$scope.tenders.push($scope.temp_tenders[i]);
							}
						}
				}
				else{
					$("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
				}
			},function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				$("#errorBox").html(get_formatted_data("Setup error", MESSAGE, '', FAILURE)).removeClass("hidden");
			});
		}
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
    }]);