angular.module('theme.demos.funds_statement_inq', ['datatables', 'datatables.buttons', 'ngSanitize'])
    .controller('FundsStatementInq', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$sce', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder, $sce) {

        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv',
            'print',
            'excel'
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4)
        ];
        $scope.instnId = $cookies['xinstn_id'];
        $scope.merchants = $rootScope.merchants;
        
        $scope.init = function() {
        	$scope.merchant_name = "";
        	if ($scope.instnId == "FPOPER") {
                $scope.fpoper_tab = true;
            } else {
            	$scope.getBal();
                $scope.fpoper_tab = false;
            }
            $scope.more_exists = false;
            $scope.walBal = get_formatted_data(0.0, AMOUNT, FUNC_GET_AMT);
        };
        var authObj = Object.create(null);
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_name);
        };
        $scope.getBal = function() {
            $("#errorBox").html("").addClass("hidden");
            var getBalData = Object.create(null);
            console.log("upsert form input data" + JSON.stringify(getBalData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/funds/transfer/balance",
                data: JSON.stringify(getBalData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                $scope.loading = false;
                if (response.data.resp_code == "0000") {
                    $scope.walBal = get_formatted_data(response.data.balance, AMOUNT, FUNC_GET_AMT);
                } else {
                    $scope.walBal = get_formatted_data(0.0, AMOUNT, FUNC_GET_AMT);
                }
            }, function myError(response) {
                    $scope.loading = false;
            });
        };
        
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_name);
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX,
            "minLength": 2
        });
        $scope.fetchRecs = function(fetch_next_data) {
        	
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.more_exists_loading = false;
            $scope.more_exists = false;
            if (fetch_next_data == undefined) {
                $scope.tran_list = [];
                authObj.start_date = $scope.date_range_start;
                authObj.end_date = $scope.date_range_end;
                authObj.account_id = $cookies['xinstn_id'];
                authObj.last_index = "";
            	var merch_id = $('#auto').val();
                if($scope.fpoper_tab==true){
                   if (merch_id == undefined || merch_id == null || merch_id == "") {
                    	$("#errorBox").html("<i class='fa fa-warning'></i>" + " Merchant Id is mandatory! ").removeClass("success-found  hidden").addClass("error-found ");
                    	return;
                                
                    } else {
                        authObj.merchant_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
                    }
                }
            }
            if ($scope.tran_list.length > 1) {
                $scope.more_exists_loading = true;
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/funds/transfer/acct/statement/list",
                data: JSON.stringify(authObj),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
               
                    $scope.walBal = get_formatted_data(response.data.avail_bal, AMOUNT, FUNC_GET_AMT);
                   

                if (response.data.resp_code == "7000") {
                    var tran_list = response.data.tran_list;
                    if (response.data.more_exists == "Y") {
                        authObj.last_index = response.data.last_index;
                        $scope.more_exists = true;
                    }
                                       for (var i in tran_list) {
                        if (tran_list[i].cr_dr_ind == "D") {
                            tran_list[i].dr_tran_amt_for = get_formatted_data(tran_list[i].tran_amt, AMOUNT, FUNC_GET_AMT_WITH);
                            tran_list[i].cr_tran_amt_for = " ";
                        } else {
                            tran_list[i].cr_tran_amt_for = get_formatted_data(tran_list[i].tran_amt, AMOUNT, FUNC_GET_AMT_WITH);
                            tran_list[i].dr_tran_amt_for = " ";
                        }
                         var tran_date_with_time = tran_list[i].tran_date.split(" ")[0]+" "+tran_list[i].created_at.split(" ")[1];
                        tran_list[i].created_date_for = $sce.trustAsHtml(get_formatted_data(tran_date_with_time, DATE_TIME));
                    }
                    $scope.tran_list = $scope.tran_list.concat(tran_list);
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.loading = false;
                $scope.more_exists_loading = false;
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                $scope.more_exists_loading = false;
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        };
        $scope.clearForm = function() {
             $route.reload();
        }

        $(function() {
    		function cb(start, end) {
    			$scope.date_range_start = setDateStartForMoment(start).format('YYYY-MM-DD HH:mm:ss');
    			$scope.date_range_end = setDateEndForMoment(end).format('YYYY-MM-DD HH:mm:ss');
    			$('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
    		}
    		cb(moment(), moment());

    		$('#reportrange').daterangepicker({
    			"startDate": moment(),
    			"endDate": moment(),
    			"ranges": {
    				'Today': [moment(), moment()],
    				'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
    				'Last 7 Days': [moment().subtract(6, 'days'), moment()],
    				'Last 30 Days': [moment().subtract(29, 'days'), moment()],
    				'This Month': [moment().startOf('month'), moment().endOf('month')],
    				'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
    			}
    		}, cb);
    	});


    }]);