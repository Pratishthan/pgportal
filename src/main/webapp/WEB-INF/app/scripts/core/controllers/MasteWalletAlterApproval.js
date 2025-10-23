angular.module('theme.demos.master_wallet_apprvl_ctrl', ['datatables', 'datatables.buttons'])
    .controller('MasterWallAlterApprvlCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

            $scope.User_list = [];
            $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 6, 7]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
            $scope.dtColumnDefs = [
                DTColumnDefBuilder.newColumnDef(0),
                DTColumnDefBuilder.newColumnDef(1),
                DTColumnDefBuilder.newColumnDef(2),
                DTColumnDefBuilder.newColumnDef(3),
                DTColumnDefBuilder.newColumnDef(4),
                DTColumnDefBuilder.newColumnDef(5)
            ];
            $scope.init = function() {
                var url = window.location.href;
                $scope.merch_id = getParameterByName("merch_id", url);
               $scope.merch_id = getParameterByName("merch_id", url);
                $scope.view_scr_flag = getParameterByName("view_scr", url);
                $scope.onlyCurUser = getParameterByName("OCR", url);
                if (isEmpty($scope.onlyCurUser)) {
                    $scope.onlyCurUser = 'N';
                }
                if (isEmpty($scope.view_scr_flag)) {
                    $scope.view_scr = false;
                } else if ($scope.view_scr_flag == 'Y') {
                    $scope.view_scr = true;
                }else{
                	$scope.view_scr = false;
                }
				$scope.walBal = 0;
                $scope.fetchApprCredits();
		        $scope.getBal();
            };

            $scope.fetchApprCredits = function() {
                $scope.tran_list = [];
                $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                $scope.VFTReqData = Object.create(null);
                $scope.VFTReqData.event_id = "advice/wallet/credit,advice/wallet/debit";
                $scope.VFTReqData.verify_flag = "P";
                $scope.VFTReqData.merchant_id = $scope.merch_id;
                var dates = $scope.date_range.replace(" to ", ",").split(",");
                $scope.VFTReqData.from_date = dates[0] + " 00:00:00";
                $scope.VFTReqData.end_date = dates[1] + " 23:59:59";
 				if ($scope.onlyCurUser == 'Y') {
                    $scope.VFTReqData.cur_user = "C";
                } else {
                	if (!$scope.view_scr) {
                        $scope.VFTReqData.cur_user = "I";
                    } else {
                        $scope.VFTReqData.cur_user = "";
                    }
                }
                if($scope.view_scr){
                	$scope.VFTReqData.verify_flag = "";
                }
                if ($scope.verify_flag == "P") {
                    if ($scope.allPendingRecIncl) {
                        $scope.VFTReqData.from_date = "";
                        $scope.VFTReqData.end_date = "";
                    }
                }
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.loading = true;
                $http({
                        method: "POST",
                        url: path + "/vft/list",
                        data: JSON.stringify($scope.VFTReqData),
                        dataType: 'json'
                    }).then(function mySucces(response) {
                            console.log(JSON.stringify(response.data));
                            if (response.data.resp_code == "7000") {
                                var tran_list = response.data.requests;
                                for (var i in tran_list) {
                                    console.log(i + " " + tran_list[i].status);
                                   	tran_list[i].approve = false;//"Approve";
									tran_list[i].reject  = false;//"Reject";                                                    
									
									if (tran_list[i].user_id != response.data.user_id || tran_list[i].instn_id != response.data.instn_id) {
										console.log("new user");
										if (!checkValueEmpty(tran_list[i].verify_flg)) {
											console.log("verify flag set");
											if (tran_list[i].verify_flg == 'P') {
												console.log("verify flag set");
												 tran_list[i].approve = true;//"Approve";
												 tran_list[i].reject  = true;//"Reject";                                                    
											}
										}
									}
                                    if (tran_list[i].verify_flg == 'P') {
                                        tran_list[i].status = "Waiting for Approval";
                                    } else if (tran_list[i].verify_flg == 'V') {
                                        tran_list[i].status = "Verified And Processed";
                                    } else if (tran_list[i].verify_flg == 'R') {
                                        tran_list[i].status = "Rejected";
                                    } else {
										tran_list[i].status = "Uploaded";
									}

                                tran_list[i].created_at_for = get_formatted_data(tran_list[i].created_at, DATE_TIME);
								tran_list[i].req_id			= get_formatted_data(tran_list[i].data.msg.request_id);
								tran_list[i].amount			= get_formatted_data(tran_list[i].data.msg.amount,AMOUNT);
								if(tran_list[i].event_id == "advice/wallet/credit"){
									tran_list[i].type 		= "Add"; 
								}else if(tran_list[i].event_id == "advice/wallet/debit"){
									tran_list[i].type 		= "Withdraw";
								}else {
									tran_list[i].type 		= tran_list[i].event_id;
								}
                            }
                            $scope.tran_list = tran_list;
                            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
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
        $scope.getBal = function() {
            $("#errorBox").html("").addClass("hidden");
            var authData = Object.create(null);
            authData.req_instn_id = $scope.merch_id;
            authData.account_id = "";
            authData.wallet_fmt_id = $scope.merch_id;
            console.log("upsert form input data" + JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/wallet/getbalance",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                $scope.loading = false;
                if (response.data.resp_code == "0000") {
                    $scope.walBal = get_formatted_data(response.data.acct_bal,AMOUNT);
                } else {
                    $scope.walBal = 0;
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.loading = false;
                }, 1000);
            });
        };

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
                path += "/process/request/reject";
	    		if (confirm("Please Confirm to reject?")) {
					console.log("approved");
				} else {
					console.log("rejected");
					return;
				}  
            } else if (status == 'V') {
                path += "/process/request/verify";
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
            authData.action     = "P";
            $scope.tran_list[index].approve = false;//"";
            $scope.tran_list[index].reject = false;//"";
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
                var sent_data = JSON.parse(response.config.data);
                if (response.data.resp_code == "0000" || response.data.resp_code == "7000") {
                    console.log("success "+$scope.tran_list[index].session_id);
					
                    if (sent_data.session_id == $scope.tran_list[index].session_id) {
						if(response.config.url=="/portal/process/request/verify"){
							$scope.tran_list[index].status = "Verified and Processed Successfully";
						}else{
							$scope.tran_list[index].status = "Rejected";
						}
                        //$scope.getBal();
                    } else {
                        for (i in $scope.tran_list) {
                            if (sent_data.session_id == $scope.tran_list[i].session_id) {
								if(response.config.url=="/portal/process/request/verify"){
									$scope.tran_list[i].status = "Verified and Processed Successfully";
								}else{
									$scope.tran_list[i].status = "Rejected";
								}
                            }
                        }
                 }
				} else {
                        if (sent_data.session_id == $scope.tran_list[index].session_id) {
                            //$scope.tran_list[index].approve = true;//"Approve";
                            //$scope.tran_list[index].reject = true;//"Reject";
							$scope.tran_list[index].status = response.data.resp_msg;
                        } else {
                            for (i in $scope.tran_list) {
                                if (sent_data.session_id == $scope.tran_list[i].session_id) {
                                    //$scope.tran_list[i].approve = true;//"Approve";
                                    //$scope.tran_list[i].reject = true;//"Reject";
									$scope.tran_list[i].status = response.data.resp_msg;
									
                                }
                            }
                        }
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.loading = false;
                }, 1000);
				$("#errorBox").html("<i class='fa fa-warning'></i> Internal Server Error").removeClass("success-found  hidden").addClass("error-found ");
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