angular.module('theme.demos.sub_recon', ['datatables', 'datatables.buttons', 'ngSanitize'])
    .controller('subReconController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$sce', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder, $sce) {

        $scope.init = function() {
            $scope.tran_list = [];
            var arr = window.location.pathname.split('/');
            $scope.projectName = '/' + arr[1];
            var url = window.location.href;
            console.log(url);
            $scope.merch_id = getParameterByName("merch_id", url);
            if(isEmpty($scope.merch_id)){
            	$scope.merch_id = 'BAGRI';
            }

        };
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv',
            'print',
            'excel'
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3)
        ];


        $scope.fetchData = function() {

            $scope.tran_list = [];
            $("#errorBox").html("").addClass("hidden");
            var authData = Object.create(null);
            authData.merchant_id = $scope.merch_id;
            authData.entity_type = 'A';
            var dates = $scope.date_range.replace(" to ", ",").split(",");
            var from_date = dates[0];
            var end_date = dates[1];
            authData.from_date = from_date;
            authData.end_date = end_date;

            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/entity/eod/bal/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));

                if (response.data.resp_code == "7000") {
                    var tran_list = response.data.requests;
                    for (var i in tran_list) {
                        tran_list[i].tot_cr_amt_for = get_formatted_data(tran_list[i].tot_cr_amt, AMOUNT);
                        tran_list[i].tot_dr_amt_for = get_formatted_data(tran_list[i].tot_dr_amt, AMOUNT);
                        tran_list[i].payout_amt_for = get_formatted_data(tran_list[i].payout_amt, AMOUNT);
                        tran_list[i].payout_rev_amt_for = get_formatted_data(tran_list[i].payout_rev_amt, AMOUNT);
                        tran_list[i].cr_adv_amt_for = get_formatted_data(tran_list[i].cr_adv_amt, AMOUNT);
                        tran_list[i].dr_adv_amt_for = get_formatted_data(tran_list[i].dr_adv_amt, AMOUNT);
                        tran_list[i].adv_diff_amt_for = get_formatted_data(tran_list[i].adv_diff_amt, AMOUNT);
                        
                        if (tran_list[i].closing_bal_dr_cr_ind == 'D') {
                            tran_list[i].closing_bal = -1 * tran_list[i].closing_bal;
                        }
                        tran_list[i].closing_bal_for = get_formatted_data(tran_list[i].closing_bal, AMOUNT);
                        if (tran_list[i].opening_bal_dr_cr_ind == 'D') {
                            tran_list[i].opening_bal = -1 * tran_list[i].opening_bal;
                        }
                        tran_list[i].opening_bal_for = get_formatted_data(tran_list[i].opening_bal, AMOUNT);
                    }
                    $scope.tran_list = tran_list;
                } else {
                    $("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
                }
                $scope.loading = false;
            }, function myError(response) {
                $timeout(function() {
                    $scope.loading = false;
                }, 1000);
            });
        }

        $(function() {

            function cb(start, end) {
                $scope.date_range = (start.format('YYYY-MM-DD')) + ' to ' + (end.format('YYYY-MM-DD'));
                $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
            }
            var minDate = moment().subtract(1, 'days');
            cb(minDate, minDate);

            $('#reportrange').daterangepicker({
                ranges: {
                    'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
                    'Last 7 Days': [moment().subtract(7, 'days'), moment().subtract(1, 'days')],
                    'Last 30 Days': [moment().subtract(30, 'days'), moment().subtract(1, 'days')],
                    'This Month': [moment().startOf('month'), moment().subtract(1, 'days')],
                    'Last Month': [moment().subtract(1, 'days').subtract(1, 'month').subtract(1, 'days').startOf('month'), moment().subtract(1, 'month').endOf('month')]
                },
            	maxDate: new moment().subtract(1, 'days'),
            	endDate : new moment().subtract(1, 'days'),
            	startDate : new moment().subtract(1, 'days')
            }, cb);
        });

    }]);