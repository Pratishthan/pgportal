angular.module('theme.demos.gen_h2h', ['ui.bootstrap', 'datatables'])
    .controller('H2HGeneration', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
        var authData = new Object();
        $scope.genLoading = false;
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.clear = function(name) {
            if (!$scope.modifyForm_data_flag) {
                $scope.Form_Datatobeadded[name] = "";
            }
        };
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($('#auto').val());
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX
        });
        $scope.reloadCtrlr = function() {
            $route.reload();
        };
        $scope.merchId = '';
        $scope.init = function() {
			
            $scope.merchPayout = false;
            $scope.bank_dtl_payouts = [];
            $scope.merch_payout_cb = new Object();
            $scope.fetchBankDtlsDate = null;
            $scope.genDone = false;
            $(".ui-autocomplete").css('z-index', '2147483647');
            $scope.displayedBankDtls = null;
			$scope.int_tran 	 = new Object();
            var url = window.location.href;
            console.log(url);
            $scope.ext_opr = getParameterByName("ext", url);
			if( $scope.ext_opr == undefined || $scope.ext_opr == null || $scope.ext_opr == ""){
				$scope.ext_merch	 = false;
			}else if( $scope.ext_opr == 'Y'){
				$scope.ext_merch	 = true;
			}
			
			$scope.fetch_bank_accts();
        };
        $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5)
        ];
        $scope.dtOptions1 = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1,  2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2)
        ];

        $scope.Form_Datatobeadded = new Object();
        $scope.addForm_Data_modal = addForm_Data_modal;
        $scope.modifyForm_Data_modal = modifyForm_Data_modal;
        $scope.add_new = add_new;
        $scope.modifyForm_data = modifyForm_data;
        function _Form_Data(id) {
            return {};
        }

        function add_new() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_flag = false;
            $scope.modifyForm_data_index = null;
            $scope.Form_Datatobeadded = new Object();
        }

        function addForm_Data_modal() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            var merch_id = $('#auto').val();
            merch_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
              if(merch_id != undefined && merch_id != null && merch_id != ""){
                console.log(merch_id);
             }else{
                  $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please enter a Merchant ID").removeClass("success-found  hidden").addClass("error-found ");
                  return;
             }
           if ( $scope.Form_Datatobeadded.payment_amt == undefined ||$scope.Form_Datatobeadded.payment_amt == null || $scope.Form_Datatobeadded.payment_amt <= 0 ) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Amount is not entered or less than 0").removeClass("success-found  hidden").addClass("error-found ");
                    return ;
            }else if (RegExCompare('[^0-9\.]',$scope.Form_Datatobeadded.payment_amt)) {
              $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid amount ").removeClass("success-found  hidden").addClass("error-found ");
              return ;
            }else if ( $scope.Form_Datatobeadded.remarks == undefined ||$scope.Form_Datatobeadded.remarks == null ) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Remarks is not entered ").removeClass("success-found  hidden").addClass("error-found ");
                    return ;
            }else if ($scope.Form_Datatobeadded.tran_type == "" || $scope.Form_Datatobeadded.tran_type == undefined || $scope.Form_Datatobeadded.tran_type == null) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" Please select transfer type").removeClass("success-found  hidden").addClass("error-found ");
                    return;
            }else if (RegExCompare('[^A-z0-9\[\]\/\-.:_ ]', $scope.Form_Datatobeadded.remarks) || $scope.Form_Datatobeadded.remarks.length > 256) {
                $("#M_errorBox").html("Remarks is  invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
              var dataObj         = new Object();
              dataObj.merchant_id = merch_id;
              dataObj.req_type    = "I";
              dataObj.amount      = $scope.Form_Datatobeadded.payment_amt;
              dataObj.bank_acct_id= $scope.bank_dtl_payouts[$scope.displayedBankDtls].bankAcctId;
			  dataObj.remarks  	  = $scope.Form_Datatobeadded.remarks;
			  dataObj.tran_type	  = $scope.Form_Datatobeadded.tran_type;
              $scope.processBPI(dataObj);
        }

        function modifyForm_Data_modal() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            if ( $scope.Form_Datatobeadded.adj_amt == undefined ||$scope.Form_Datatobeadded.adj_amt == null || $scope.Form_Datatobeadded.adj_amt <= 0 ) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Adjustment amount is not entered or less than 0").removeClass("success-found  hidden").addClass("error-found ");
                    return ;
            }else  if (RegExCompare('[^0-9.]',$scope.Form_Datatobeadded.adj_amt)) {
							$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid adjustment amount ").removeClass("success-found  hidden").addClass("error-found ");
							return ;
			}else if ( $scope.Form_Datatobeadded.remarks == undefined ||$scope.Form_Datatobeadded.remarks == null ) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Remarks is not entered ").removeClass("success-found  hidden").addClass("error-found ");
                    return ;
            }else if (RegExCompare('[^A-z0-9\[\]\/\-.:_ ]', $scope.Form_Datatobeadded.remarks) || $scope.Form_Datatobeadded.remarks.length > 256) {
                $("#M_errorBox").html("Remarks is  invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }else if ($scope.Form_Datatobeadded.adj_amt_dr_cr_ind == "" || $scope.Form_Datatobeadded.adj_amt_dr_cr_ind == undefined ||$scope.Form_Datatobeadded.adj_amt_dr_cr_ind == null) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" Please select Adjustment Credit/Debit flag ").removeClass("success-found  hidden").addClass("error-found ");
                    return;
            }else if($scope.Form_Datatobeadded.adj_amt > $scope.Form_Datatobeadded.payment_amt && $scope.Form_Datatobeadded.adj_amt_dr_cr_ind == "D"){
              $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Adjustment amount cannot be less than payment amount").removeClass("success-found  hidden").addClass("error-found ");
							return ;

            }
              var dataObj         = new Object();
              dataObj.merchant_id = $scope.Form_Datatobeadded.merchId;
              dataObj.urn         = $scope.Form_Datatobeadded.urn;
              dataObj.req_type    = "U";
              dataObj.cr_dr       = $scope.Form_Datatobeadded.adj_amt_dr_cr_ind;
              dataObj.adj_amount  = $scope.Form_Datatobeadded.adj_amt;
			  dataObj.remarks  	  = $scope.Form_Datatobeadded.remarks;
              dataObj.bank_acct_id= $scope.bank_dtl_payouts[$scope.displayedBankDtls].bankAcctId;
              $scope.processBPI(dataObj);
        }

        function modifyForm_data(index) {
            $scope.lateFee = false;
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_flag = true;
            $scope.modifyForm_data_index = index;
            console.log(JSON.stringify($scope.merch_payout_arr[$scope.displayedBankDtls][index]));
            $scope.Form_Datatobeadded = angular.copy($scope.merch_payout_arr[$scope.displayedBankDtls][index]);
        }
        $scope.processBPI = function(dataObj) {
          $("#M_errorBox").html("").removeClass("success-found error-found").addClass("hidden");
		  $("#I_errorBox").html("").removeClass("success-found error-found").addClass("hidden");
          var arr = window.location.pathname.split('/');
          var path = '/' + arr[1];
          $scope.M_loading = true;
		  $scope.I_loading = true;
          $http({
              method: "POST",
              url: path + "/bpi/process",
              data: JSON.stringify(dataObj),
              dataType: 'json'
          }).then(function mySucces(response) {
              console.log(JSON.stringify(response));
              if (response.data.resp_code == "7000") {
                if(response.data.req_type=="I"){
				  response.data.bpiRecAdded.incl = true;
                  response.data.bpiRecAdded.payment_amt_for = get_formatted_data(response.data.bpiRecAdded.payment_amt, AMOUNT);
                  response.data.bpiRecAdded.adj_amt_for 	= get_formatted_data(response.data.bpiRecAdded.adj_amt, AMOUNT);
                  $scope.merch_payout_arr[$scope.displayedBankDtls].push(angular.copy(response.data.bpiRecAdded));
                  $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Added Successfully").removeClass("error-found hidden").addClass("success-found ");
				  $scope.reCalc();
                }else if(response.data.req_type=="U"){
                  $scope.merch_payout_arr[$scope.displayedBankDtls].splice($scope.modifyForm_data_index, 1);
                  $scope.Form_Datatobeadded.adj_amt_for = get_formatted_data($scope.Form_Datatobeadded.adj_amt, AMOUNT);
                  $scope.merch_payout_arr[$scope.displayedBankDtls].splice($scope.modifyForm_data_index, 0,angular.copy($scope.Form_Datatobeadded));
                  $("#M_errorBox").html("<i class='fa fa-check'></i>" + "Updated Successfully").removeClass("error-found hidden").addClass("success-found");
				  $scope.reCalc();
				}else if(response.data.req_type=="T"){
					console.log(response.data.bpiRecAdded.urn);
					$scope.generateHost(response.data.bpiRecAdded.urn);
				}
				
              } else {
                  $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				  $("#I_errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
              }
              $timeout(function() {
                  $scope.M_loading = false;
				  $scope.I_loading = false;
              });
          }, function myError(response) {
              $("#M_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error :(").removeClass("success-found  hidden").addClass("error-found ");
			  $("#I_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error :(").removeClass("success-found  hidden").addClass("error-found ");
              console.log(JSON.stringify(response));
              $timeout(function() {
                  $scope.M_loading = false;
				  $scope.I_loading = false;
              });
          });

        }

        $scope.generateHost = function(urn) {
            if ($scope.genLoading) {
                return;
            }
			console.log("123234  "+urn);
            $("#errorBox").html("").removeClass("success-found error-found ").addClass("hidden");
			$("#I_errorBox").html("").removeClass("success-found error-found").addClass("hidden");
			var authData 		 =new Object();
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.token = $cookies['xtoken'];
            authData.user_id = $cookies['xuser_id'];
            var dates = "";
            if ($scope.fetchBankDtlsDate == null) {
                dates = $scope.date_range.replace(" to ", ",").split(",");
            } else {
                dates = $scope.fetchBankDtlsDate.replace(" to ", ",").split(",");
            }
			if(urn == null || urn == undefined ||urn == ""){
				authData.from_date = dates[0];
				authData.to_date = dates[1];
				var inclList = "";
				var exclList = "";
				console.log("data " + JSON.stringify($scope.merch_payout_arr));
				for (i in $scope.merch_payout_arr) {
					for (j in $scope.merch_payout_arr[i]) {
						if ($scope.merch_payout_arr[i][j].incl) {
							if (inclList == "") {
								inclList += $scope.merch_payout_arr[i][j].urn;
							} else {
								inclList += "," + $scope.merch_payout_arr[i][j].urn;
							}
							console.log(inclList);
						} else {
							if (exclList == "") {
								exclList += $scope.merch_payout_arr[i][j].urn;
							} else {
								exclList += "," + $scope.merch_payout_arr[i][j].urn;
							}
							console.log(exclList);
						}
					}
				}
				console.log("incl " + inclList);
				console.log("excl " + exclList);
				if (exclList.length < 2000) {
					authData.excl_urn_list = exclList;
				} else if (inclList.length < 2000) {
					authData.incl_urn_list = inclList;
				} else {
					console.log("System Error!! the inclusion list is more than 2000 characters either remove from inclusion or add few for inclusion");
					return;
				}
				console.log("incl " + inclList);
				console.log("excl " + exclList);
				console.log(JSON.stringify(authData));
			}else{
				authData.incl_urn_list = urn;
			}
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.genLoading = true;
			$scope.I_loading = true;
            $http({
                method: "POST",
                url: path + "/generate/hostfile",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.response_code == "0000") {
                    $("#errorBox").html("<i class='fa fa-check'></i>" +"File Successfully Generated.").removeClass("error-found  hidden").addClass("success-found ");
					$("#I_errorBox").html("<i class='fa fa-check'></i>" +"File Successfully Generated.").removeClass("error-found  hidden").addClass("success-found ");
                    $scope.genDone = true;
					
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.response_display_message).removeClass("success-found  hidden").addClass("error-found ");
					$("#I_errorBox").html("<i class='fa fa-warning'></i>" + response.data.response_display_message).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.genLoading = false;
					$scope.I_loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error :(").removeClass("success-found  hidden").addClass("error-found ");
				$("#I_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error :(").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.genLoading = false;
					$scope.I_loading = false;
                });
            });
        };


        $scope.fetchBankPayoutRecs = function() {
            if ($scope.genLoading) {
                return;
            }
            $("#errorBox").html("").removeClass("success-found error-found ").addClass("hidden");
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.token = $cookies['xtoken'];
            authData.user_id = $cookies['xuser_id'];
            $scope.fetchBankDtlsDate = $scope.date_range;
            var dates = $scope.fetchBankDtlsDate.replace(" to ", ",").split(",");
            authData.payoutForDateStart = dates[0];
            authData.payoutForDateEnd = dates[1];
            $scope.merchPayout = false;
            $scope.bank_dtl_payouts = [];
            $scope.merch_payout_arr = [];
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.genLoading = true;
            $http({
                method: "POST",
                url: path + "/accpayoutdata/fetch",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    var bankPayoutDtls = response.data.payoutList;
                    for (i in bankPayoutDtls) {
                        bankPayoutDtls[i].txnAmtFor = get_formatted_data(bankPayoutDtls[i].txnAmt, AMOUNT);
                        bankPayoutDtls[i].adjAmtFor = get_formatted_data(bankPayoutDtls[i].adjAmt, AMOUNT);
                        bankPayoutDtls[i].totAmtFor = get_formatted_data(bankPayoutDtls[i].totAmt, AMOUNT);
                        bankPayoutDtls[i].payoutAmt = bankPayoutDtls[i].totAmtFor;
                        console.log(bankPayoutDtls[i].chkBalanceEnabled);
                        if (bankPayoutDtls[i].chkBalanceEnabled == 'Y') {
                            console.log("1 " + bankPayoutDtls[i].chkBalanceEnabled);
                            bankPayoutDtls[i].getBalEnabled = true;
                        } else {
                            console.log("2 " + bankPayoutDtls[i].chkBalanceEnabled);
                            bankPayoutDtls[i].getBalEnabled = false;
                        }
                        bankPayoutDtls[i].balance = "";
                        bankPayoutDtls[i].bal_amt = 0;
                        bankPayoutDtls[i].getBal = false;
                    }
                    $scope.bank_dtl_payouts = bankPayoutDtls;
                    $scope.merch_payout_arr = [];
                    $scope.genDone = false;
                } else {
                    $scope.fetchBankDtlsDate = null;
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.genLoading = false;
                });
            }, function myError(response) {
                $scope.fetchBankDtlsDate = null;
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error :(").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.genLoading = false;
                });
            });
        };

        $scope.getBalance = function($index) {
            var authData = new Object();
            authData.bank_acct_id = $scope.bank_dtl_payouts[$index].bankAcctId;
            $scope.bank_dtl_payouts[$index].getBal = true;
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/get/bank/balance",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                var index;
                for (i in $scope.bank_dtl_payouts) {
                    if ($scope.bank_dtl_payouts[i].bankAcctId == response.data.bank_acct_id) {
                        index = i;
                        break;
                    }
                }
                $scope.bank_dtl_payouts[index].getBal = false;
                if (response.data.resp_code == "8000") {
                    $scope.bank_dtl_payouts[index].bal_amt = response.data.balance;
                    $scope.bank_dtl_payouts[index].balance = get_formatted_data(response.data.balance, AMOUNT);
                } else {
                    $scope.bank_dtl_payouts[index].balance = response.data.resp_msg;
                }
            }, function myError(response) {
                for (i in $scope.bank_dtl_payouts) {
                    if ($scope.bank_dtl_payouts[i].serNo == response.data.bank_acct_id) {
                        index = i;
                        break;
                    }
                }
                $scope.bank_dtl_payouts[index].balance = "Internal Server Error!";
                $scope.bank_dtl_payouts[index].getBal = false;
            });
        }


        $scope.fetchMerchPayoutRec = function(index) {
            if ($scope.genLoading) {
                return;
            }
            $scope.merch_ind_payout_amt = "";
            console.log("indnd " + $scope.merch_payout_arr[index]);
            $scope.displayedBankDtls  =  index;
            if ($scope.merch_payout_arr[index] != undefined) {
                console.log("fetched before so adding that ");
                $scope.merch_dtl_payouts = $scope.merch_payout_arr[index];
                $scope.reCalc();
                return;
            }
            $("#errorBox").html("").removeClass("success-found error-found ").addClass("hidden");
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.token = $cookies['xtoken'];
            authData.user_id = $cookies['xuser_id'];
            var dates = $scope.fetchBankDtlsDate.replace(" to ", ",").split(",");
            authData.payoutForDateStart = dates[0];
            authData.payoutForDateEnd = dates[1];
            authData.bankAcctId = $scope.bank_dtl_payouts[index].bankAcctId;
            $scope.merchPayout = true;
            $scope.merch_dtl_payouts = [];
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.genLoading = true;
            $http({
                method: "POST",
                url: path + "/pendmerchpayoutrec/fetch",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    var merch_payout_dtls = response.data.payoutList;
                    for (i in merch_payout_dtls) {
                        merch_payout_dtls[i].incl = true;
                        merch_payout_dtls[i].payment_amt_for = get_formatted_data(merch_payout_dtls[i].payment_amt, AMOUNT);
						merch_payout_dtls[i].adj_amt_for 	 = get_formatted_data(merch_payout_dtls[i].adj_amt, AMOUNT);
						if(isEmpty(merch_payout_dtls[i].bank_resp_msg)){
							merch_payout_dtls[i].bank_resp_msg_for  = "Initiated"; 
						}else{
							console.log(merch_payout_dtls[i].bank_resp_msg);
							merch_payout_dtls[i].bank_resp_msg_for  = merch_payout_dtls[i].bank_resp_msg;
						}
						if(isEmpty(merch_payout_dtls[i].bank_urn)){
							merch_payout_dtls[i].urn_to_display = merch_payout_dtls[i].urn; 
						}else{
							merch_payout_dtls[i].urn_to_display = merch_payout_dtls[i].bank_urn;
						}
                    }
                    $scope.merch_dtl_payouts = merch_payout_dtls;
                    $scope.merch_payout_arr[index] = $scope.merch_dtl_payouts;
                    $scope.merch_payout_cb.selall = true;
                    $scope.merch_ind_payout_amt = $scope.bank_dtl_payouts[index].payoutAmt;
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.genLoading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error :(").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.genLoading = false;
                });
            });
        };
        $scope.selectAll = function() {
            if ($scope.genLoading) {
                return;
            }
            console.log("1" + $scope.merch_payout_cb.selall);
            for (i in $scope.merch_dtl_payouts) {
                $scope.merch_dtl_payouts[i].incl = $scope.merch_payout_cb.selall;                
            }
            $scope.reCalc();
        }
        $scope.reCalc = function() {
            var amount 	   = 0;
            var adj_amount = 0;
            var tot_amount = 0;
            for (i in $scope.merch_dtl_payouts) {
                if ($scope.merch_dtl_payouts[i].incl) {
                    if ($scope.merch_dtl_payouts[i].payment_amt_dr_cr_ind == 'D') {
                        amount 		-= $scope.merch_dtl_payouts[i].payment_amt;
                        tot_amount  -= $scope.merch_dtl_payouts[i].payment_amt;
                    } else {
                        amount 		+= $scope.merch_dtl_payouts[i].payment_amt;
                        tot_amount  += $scope.merch_dtl_payouts[i].payment_amt;
                    }
					if ($scope.merch_dtl_payouts[i].adj_amt_dr_cr_ind == 'D') {
						adj_amount -= $scope.merch_dtl_payouts[i].adj_amt;
                        tot_amount -= $scope.merch_dtl_payouts[i].adj_amt;
                    } else {
                    	adj_amount += $scope.merch_dtl_payouts[i].adj_amt;
                        tot_amount += $scope.merch_dtl_payouts[i].adj_amt;
                    }
                }
            }
            $scope.merch_ind_payout_amt 								= get_formatted_data(tot_amount	, AMOUNT);
           	$scope.bank_dtl_payouts[$scope.displayedBankDtls].txnAmtFor = get_formatted_data(amount		, AMOUNT);
            $scope.bank_dtl_payouts[$scope.displayedBankDtls].adjAmtFor = get_formatted_data(adj_amount , AMOUNT);
           	$scope.bank_dtl_payouts[$scope.displayedBankDtls].totAmtFor = get_formatted_data(tot_amount	, AMOUNT);
        }
        $scope.fetch_bank_accts = function(){
			console.log("shsysyhshshshhshsh ");
        	var authData 	= new Object();
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.genLoading = true;
			$scope.internal_transfer_accts = [];
            $http({
                method: "POST",
                url: path + "/bank/accounts/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
				if(response.data.resp_code = "7000"){
					for(var i in response.data.accts_list){
						if(response.data.accts_list[i].transfers_list!=null && response.data.accts_list[i].transfers_list!=""){
							$scope.internal_transfer_accts.push(response.data.accts_list[i]);
						}
					}
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
				}

                $timeout(function() {
                    $scope.genLoading = false;
                });
            }, function myError(response) {
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.genLoading = false;
                });
            });
        }
		$scope.fromAccChanged = function(){
			if($scope.int_tran.from == null ||$scope.int_tran.from == undefined ||$scope.int_tran.from == ""){
				$scope.to_tran_accts = [];	
			}else{
				for (var i in $scope.internal_transfer_accts){
					if($scope.internal_transfer_accts[i].bank_acct_id == $scope.int_tran.from){
						$scope.to_tran_accts = 	JSON.parse($scope.internal_transfer_accts[i].transfers_list);
						for(var j in $scope.to_tran_accts){
							if($scope.to_tran_accts[j].D == 'Y'){
								$scope.int_tran.to =  $scope.to_tran_accts[j].BA;
								break;
							}
						} 
					}
				}
				
			}
		}
		$scope.setup_int_tran = function(){
			$("#I_errorBox").html("").removeClass("success-found error-found").addClass("hidden");
			$scope.int_tran 	 = new Object();
			$scope.to_tran_accts = [];
		}
		$scope.transfer = function(){
			$("#I_errorBox").html("").removeClass("success-found error-found").addClass("hidden");
			if ($scope.int_tran.from == "" || $scope.int_tran.from == undefined || $scope.int_tran.from == null) {
                    $("#I_errorBox").html("<i class='fa fa-warning'></i>"+" Please select from account").removeClass("success-found  hidden").addClass("error-found ");
                    return;
            }else if ($scope.int_tran.to == "" || $scope.int_tran.to == undefined || $scope.int_tran.to == null) {
                    $("#I_errorBox").html("<i class='fa fa-warning'></i>"+" Please select to account").removeClass("success-found  hidden").addClass("error-found ");
                    return;
            } else if ( $scope.int_tran.payment_amt == undefined ||$scope.int_tran.payment_amt == null || $scope.int_tran.payment_amt <= 0 ) {
                    $("#I_errorBox").html("<i class='fa fa-warning'></i>"+"Amount is not entered or less than 0").removeClass("success-found  hidden").addClass("error-found ");
                    return ;
            }else if (RegExCompare('[^0-9\.]',$scope.int_tran.payment_amt)) {
              $("#I_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid amount ").removeClass("success-found  hidden").addClass("error-found ");
              return ;
            }else if ($scope.int_tran.tran_type == "" || $scope.int_tran.tran_type == undefined || $scope.int_tran.tran_type == null) {
                   $("#I_errorBox").html("<i class='fa fa-warning'></i>"+" Please select transfer type").removeClass("success-found  hidden").addClass("error-found ");
                    return;
            }else if ( $scope.int_tran.remarks == undefined ||$scope.int_tran.remarks == null ) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Remarks is not entered ").removeClass("success-found  hidden").addClass("error-found ");
                    return ;
            }else if (RegExCompare('[^A-z0-9\[\]\/\-.:_ ]', $scope.int_tran.remarks) || $scope.int_tran.remarks.length > 256) {
                $("#M_errorBox").html("Remarks is  invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
			  var dataObj         = new Object();
              dataObj.merchant_id = "A400";
              dataObj.req_type    = "T";
              dataObj.amount      = $scope.int_tran.payment_amt;
              dataObj.bank_acct_id= $scope.int_tran.from;
			  dataObj.tran_type	  = $scope.int_tran.tran_type;
			  dataObj.remarks	  = $scope.int_tran.remarks;
			  for(i in $scope.to_tran_accts){
					if($scope.to_tran_accts[i].BA == $scope.int_tran.to){
						dataObj.bene_code	  = $scope.to_tran_accts[i].BC;		
						dataObj.bene_no	 	  = $scope.to_tran_accts[i].BA;		
						dataObj.bene_ifsc	  = $scope.to_tran_accts[i].BI;		
						dataObj.bene_name	  = $scope.to_tran_accts[i].BN;		
						$scope.processBPI(dataObj);
						break;
					}
			  }
              
		}
        $(function() {
            function cb(start, end) {
				$scope.date_range = start.format('DD/MM/YYYY') + ' to ' + end.format('DD/MM/YYYY');
				$('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));	
            }
            
            cb(moment().subtract(0, 'days'), moment());
            $timeout(function(){
	            if($scope.ext_merch){
	            	cb(moment(new Date("01/01/2018")), moment());
	            	 $('#reportrange').daterangepicker({
	                     "ranges": {
	                         'Today': [moment(), moment()],
	                         'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
	                         'Last 7 Days': [moment().subtract(6, 'days'), moment()],
	                         'Last 30 Days': [moment().subtract(29, 'days'), moment()],
	                         'This Month': [moment().startOf('month'), moment()],
	                         'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
	                     },
	                     "maxDate" :new Date()
	     				
	                 }, cb);
	            }else{
	            	$('#reportrange').daterangepicker({
	                     "ranges": {
	                         'Today': [moment(), moment()],
	                         'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
	                         'Last 7 Days': [moment().subtract(6, 'days'), moment()],
	                         'Last 30 Days': [moment().subtract(29, 'days'), moment()],
	                         'This Month': [moment().startOf('month'), moment().endOf('month')],
	                         'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
	                     }
	     				
	                 }, cb);
	            }
	        },50);

           
        });
        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
    }]);
