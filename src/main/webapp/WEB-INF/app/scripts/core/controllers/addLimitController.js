angular.module('theme.demos.add_limits', [])
    .controller('addLimitsController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {
        'use strict';
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $scope.instnId = $cookies['xinstn_id'];
        $scope.init = function() {
        	$scope.cr_txn 		= Object.create(null);
        	$scope.cr_txn.value = "credit";
        	$scope.cr_txn.key 	= "Add";
        	$scope.dr_txn 		= Object.create(null);
        	$scope.dr_txn.value = "debit";
        	$scope.dr_txn.key   = "Withdraw";
        	$scope.add_credits  = {};
            var url = window.location.href;
            console.log(url);
            $scope.merch_id  = getParameterByName("merch_id", url);
            $scope.wallet_id = getParameterByName("wallet_id", url);
            $scope.pg_id = getParameterByName("pg_id", url);
            $scope.txn = getParameterByName("txn", url);
            if(isEmpty($scope.merch_id)){
            	$scope.merch_id = "BAGRI";
            }
            if(isEmpty($scope.wallet_id)){
            	$scope.wallet_id = $scope.merch_id;
            }
            if(isEmpty($scope.pg_id)){
            	$scope.pg_id = "IBL";
            }
            if(isEmpty($scope.txn)){
            	$scope.txn_types 		= [];
            	$scope.txn_types.push($scope.cr_txn);
            	$scope.txn_types.push($scope.dr_txn);
            	$scope.add_credits.type = $scope.cr_txn.value;
            	$scope.txn_type_tag 	= "Add / Withdraw *";
            }else if($scope.txn=='C'){
            	$scope.txn_types = [];
            	$scope.txn_types.push($scope.cr_txn);
            	$scope.add_credits.type = $scope.cr_txn.value;
            	$scope.txn_type_tag 	= "Add *";
            }else if($scope.txn=='D'){
            	$scope.txn_types = [];
            	$scope.txn_types.push($scope.dr_txn);
            	$scope.add_credits.type = $scope.dr_txn.value;
            	$scope.txn_type_tag 	= "Withdraw *";
            }
            $scope.walBal = 0;
            $scope.getBal();
            $scope.added = false;
        };
        
        $scope.reloadCtrlr = function() {
            $route.reload();
        };
        $scope.getBal = function() {
            $("#errorBox").html("").addClass("hidden");
            var authData = Object.create(null);
            authData.req_instn_id = $scope.merch_id;
            authData.account_id = "";
            authData.wallet_fmt_id = $scope.wallet_id;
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
        $scope.add_credits_fun = function() {
            console.log($("#pay_date").val());
            if ($scope.add_credits.utr_no == null || $scope.add_credits.utr_no == undefined || $scope.add_credits.utr_no == "") {
                $("#errorBox").html(get_formatted_data("Bank Ref. No cannot be blank", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else if (RegExCompare($scope.add_credits.utr_no, '[^0-9A-Za-z_\\-]') || $scope.add_credits.utr_no.length > 16) {
                $("#errorBox").html(get_formatted_data("Bank Ref. No invalid", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else if ($scope.add_credits.amt == null || $scope.add_credits.amt == undefined || $scope.add_credits.amt == "" || $scope.add_credits.amt == 0) {
                $("#errorBox").html(get_formatted_data("Amount should not be blank or 0 or contains invalid chars", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } else if (RegExCompare($scope.add_credits.amt, '[^0-9.]') || $scope.add_credits.amt < 0) {
                $("#errorBox").html(get_formatted_data("Invalid amount", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } /*else if ($("#pay_date").val() == null || $("#pay_date").val() == undefined || $("#pay_date").val() == "") {
                $("#errorBox").html(get_formatted_data("Please select a transfer date", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            } */else if ($scope.add_credits.type == null || $scope.add_credits.type == undefined || $scope.add_credits.type == "") {
                $("#errorBox").html(get_formatted_data("Please select a type", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            
            $("#errorBox").html("").addClass("hidden");
            var authData = Object.create(null);
            authData.request_id = $scope.add_credits.utr_no;
            authData.amount = $scope.add_credits.amt;
            //authData.payment_date = $("#pay_date").val();
            authData.pg_id 		 = $scope.pg_id;
            authData.wallet_id   = $scope.wallet_id;
            authData.merchant_id = $scope.merch_id;
            console.log("upsert form input data" + JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1] + '/' + 'advice/wallet/' + $scope.add_credits.type;

            $scope.loading = true;
            $http({
                method: "POST",
                url: path ,
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                $scope.loading = false;
                if (response.data.resp_code == "7000") {
                    $("#errorBox").html(get_formatted_data("Succesfully requested", MESSAGE, '', SUCCESS)).removeClass("hidden");
                    $scope.added = true;
                } else {
                    $("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.loading = false;
                }, 1000);
            });
        };

        /*$(function() {
            $('#pay_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    maxDate: new Date()
			},
                function(start, end, label) {

                });
        });*/

        function checkForBlank(val) {
            if (val == null || val == undefined || val == "") {
                return true;
            }
            return false;
        }

        function RegExCompare(text, reg) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
    }]);