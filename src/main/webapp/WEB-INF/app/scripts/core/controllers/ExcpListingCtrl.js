angular.module('theme.demos.excp_listing', ['datatables', 'datatables.buttons'])
    .controller('excpListingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        $scope.User_list = [];
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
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
                    columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5)
        ];
        $scope.init = function() {
            $scope.status = "";

        };
        var appTypes = {
            "1": "PG",
            "8": "Gen EPG",
            "6": "Notifier",
            "0": "C",
            "9": "Payment Server"
        };

        $scope.fetchApprCredits = function() {
            $scope.tran_list = [];
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.EHTReqData = Object.create(null);
            var dates = $scope.date_range.replace(" to ", ",").split(",");
            $scope.EHTReqData.raisedFromDate = dates[0] + " 00:00:00";
            $scope.EHTReqData.raisedEndDate = dates[1] + " 23:59:59";
            $scope.EHTReqData.statusList = $scope.status;

            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/eht/list",
                data: JSON.stringify($scope.EHTReqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                    console.log(JSON.stringify(response.data));
                    if (response.data.resp_code == "7000") {
                        var tran_list = response.data.requests;
                        for (var i in tran_list) {
                            console.log(i + " " + tran_list[i].status_flg);
                            tran_list[i].handled = false; //"";
                            tran_list[i].reject = false; //"";
                            tran_list[i].view = true;
                            tran_list[i].device_type_for = appTypes[tran_list[i].device_type];
                            tran_list[i].raised_on_for = get_formatted_data(tran_list[i].raised_on, DATE_TIME);
                            tran_list[i].handled_on_for = get_formatted_data(tran_list[i].handled_on, DATE_TIME);
                            if (tran_list[i].status_flg == "RA") {
                                tran_list[i].handled = true; //"";
                                tran_list[i].reject = true; //"";
                            }
                        }
                        $scope.tran_list = tran_list;
                        $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                    } else if (response.data.resp_code == "7286") {
                        $("#errorBox").html("<i class='fa fa-warning'></i> No Requests with this status").removeClass("success-found  hidden").addClass("error-found ");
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

        function populateJsonData(data) {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            var jsArr = [];
            try {
                var jsonData = JSON.parse(data);
                for (var i in jsonData) {
                    var json = Object.create(null);
                    json.key = i;
                    json.data = jsonData[i];
                    jsArr.push(json);
                }

            } catch (err) {
                var jsonData = Object.create(null);
                jsonData.data = data;
                jsArr.push(jsonData);
            }
            $scope.tran_list2 = jsArr;
        }
        $scope.view = function(index) {

            $scope.remarks_upd = false;
            $scope.tran_list2 = [];
            populateJsonData($scope.tran_list[index].data);
        }
        $scope.enterRem = function(index, action) {
            $scope.remarks_upd = true;
            $scope.handle_flag = false;
            $scope.reject_flag = false;
            $scope.excpData = $scope.tran_list[index];
            $scope.tran_list2 = [];
            $scope.action = action;
            $scope.index = index;
            populateJsonData($scope.tran_list[index].data);
            if (action == "HA") {
                $scope.handle_flag = true;

            } else if (action == "IG") {
                $scope.reject_flag = true;
            }
        }

        $scope.action_func = function() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");

            if (isEmpty($scope.excpData.remarks)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + " Please enter remarks").removeClass("success-found  hidden").addClass("error-found ");
                return;
            } else if (RegExValidation($scope.excpData.remarks, "\"';&") || $scope.excpData.remarks.length > 1024) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please enter a valid remarks").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            var authData = Object.create(null);
            authData.session_id = $scope.excpData.session_id;
            authData.remarks = $scope.excpData.remarks;
            authData.action = $scope.action;
            console.log("upsert form input data" + JSON.stringify(authData));
            $scope.M_loading = true;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/excp/modify",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                $scope.loading = false;
                if (response.data.resp_code == "0000" || response.data.resp_code == "7000") {
                    console.log("success");
                    $scope.tran_list[$scope.index].handled = false;
                    $scope.tran_list[$scope.index].reject = false;
                    $scope.tran_list[$scope.index].handled_by = response.data.user_id;
                    $("#M_errorBox").html("<i class='fa fa-check'></i> request successful").removeClass("error-found  hidden").addClass("success-found ");
                } else {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.M_loading = false;
            }, function myError(response) {
                $("#M_errorBox").html("<i class='fa fa-check'></i> Internal server error").removeClass("success-found  hidden").addClass("error-found ");
                $timeout(function() {
                    $scope.M_loading = false;
                }, 100);
            });
        }

        $scope.showEasyPayData = function(index) {
            var additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13];
            console.log("1234" + additional_data);
            var addnl_data = JSON.parse(additional_data.data.addnl_info);
            var displayDiv = "";
            console.log(additional_data.data.addnl_info);
            for (var i in addnl_data) {
                displayDiv += "<tr><td>" + i + "</td>";
                displayDiv += "<td>" + addnl_data[i] + "</td></tr>";
            }
            $("#addnl_data").html(displayDiv);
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
