angular.module('theme.demos.payout_rev_ctrl', ['datatables', 'datatables.buttons', 'ngSanitize'])
    .controller('PayoutRevController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', '$sce', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder, $sce) {

        $scope.init = function() {
            $scope.tran_list = [];
            var arr = window.location.pathname.split('/');
            $scope.projectName = '/' + arr[1];
            var url = window.location.href;
            console.log(url);
            $scope.merch_id = getParameterByName("merch_id", url);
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
            var dates = $scope.date_range.replace(" to ", ",").split(",");
            var from_date = dates[0]+ " 00:00:00";
            var end_date = dates[1]+ " 23:59:59";
            authData.from_date = from_date;
            authData.end_date = end_date;

            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/payout/reversal/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));

                if (response.data.resp_code == "7000") {
                    var tran_list = response.data.requests;
                    for (var i in tran_list) {
                        tran_list[i].final_payout_amt_for  = get_formatted_data(tran_list[i].final_payout_amt, AMOUNT);
                        tran_list[i].h2h_generation_ts_for = get_formatted_data(tran_list[i].h2h_generation_ts, DATE);
                        tran_list[i].bpih_date_for		   = get_formatted_data(tran_list[i].bpih_date, DATE);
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