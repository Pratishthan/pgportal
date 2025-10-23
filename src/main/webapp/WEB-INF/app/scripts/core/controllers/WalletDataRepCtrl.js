angular.module('theme.demos.wallet_data_rep', ['datatables', 'datatables.buttons', 'ngSanitize'])
    .controller('WalletDataRepCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$sce', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder, $sce) {

        $scope.init = function() {
            $scope.tran_list = [];
            var url = window.location.href;
            console.log(url);
            $scope.entity_id = getParameterByName("entity_id", url);
            $scope.act_user = getParameterByName("act_user", url);
            $scope.inact_user = getParameterByName("inact_user", url);
            $scope.acct_bal = getParameterByName("acct_bal", url);
            $scope.inact_scr = false;
            $scope.act_scr = false;
            $scope.acct_bal_scr = false;
            if (!isEmpty($scope.act_user)) {
                if ($scope.act_user == "Y") {
                    $scope.act_scr = true;
                }
            }
            if (!isEmpty($scope.inact_user)) {
                if ($scope.inact_user == "Y") {
                    $scope.inact_scr = true;
                }
            }
            if (!isEmpty($scope.acct_bal)) {
                if ($scope.acct_bal == "Y") {
                    $scope.fetchStatus();
                    $scope.acct_bal_scr = true;
                }
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.projectName = path;
        };

        $scope.fetchStatment = function() {
            var dates = $scope.date_range.replace(" to ", ",").split(",");
            var from_date = dates[0] + " 00:00:00";
            var end_date = dates[1] + " 23:59:59";
            console.log("dow");
            $scope.from_date = from_date;
            $scope.end_date = end_date;
            $scope.farmer_id = "";
            if (!isEmpty($("#farmer_id").val())) {
                $scope.farmer_id = $("#farmer_id").val();
            }
            $timeout(function() {
                $("#tranDownload").submit()
            }, 5);
            return;

        }

        $scope.fetchStatus = function() {
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.sub_status = Object.create(null);
            $scope.reqData = Object.create(null);
            $scope.reqData.merchant_id = $scope.entity_id;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/subsidy/info/qry",
                data: JSON.stringify($scope.reqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                if (response.data.resp_code == "7000") {
					var json 		  		= response.data;
					/*json.unallocated_subsidy_for     = get_formatted_data(json.unallocated_subsidy, AMOUNT);
					json.unutilized_subsidy_for   	   = get_formatted_data(json.unutilized_subsidy, AMOUNT);
					json.pending_merchant_payout_for   = get_formatted_data(json.pending_merchant_payout, AMOUNT);
					json.pending_merchant_payout_for_fu_for = get_formatted_data(json.pending_merchant_payout_for_fu, AMOUNT);
					json.total_amt_for 				 = get_formatted_data(json.total_amt, AMOUNT);*/
					json.wallet_tot_bal_for   	 	 = get_formatted_data(json.wallet_tot_bal, AMOUNT);
					json.total_paid_out_for   	 	 = get_formatted_data(json.total_paid_out, AMOUNT);
					json.diff_for   	 			 = get_formatted_data(json.diff, AMOUNT);
                    $scope.sub_status 				 = json;
                } else {
                    $("#errorBox").html(response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        }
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

    }]);