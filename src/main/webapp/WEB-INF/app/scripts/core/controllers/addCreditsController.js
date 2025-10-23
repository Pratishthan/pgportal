angular.module('theme.demos.add_credits', [])
    .controller('addCreditsController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {
        'use strict';
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $scope.instnId = $cookies['xinstn_id'];
        $scope.init = function() {
        	$scope.walBal			= 0;
        	$scope.getBal();
        	$scope.add_credits	    = {};
        	$scope.added            = false;
        	
        };
        $scope.reloadCtrlr = function() {
            $route.reload();
        };
        $scope.getBal = function() {
        	$("#errorBox").html("").addClass("hidden");
            var getBalData 			= Object.create(null);
            console.log("upsert form input data"+JSON.stringify(getBalData));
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
    			if(response.data.resp_code == "0000") {
    				$scope.walBal = get_formatted_data(response.data.balance, AMOUNT, FUNC_GET_AMT);
    			}else{
    				$scope.walBal = get_formatted_data(0.0, AMOUNT, FUNC_GET_AMT);
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        };

        $scope.add_credits_fun = function() {
			console.log($("#pay_date").val());
        	if($scope.add_credits.utr_no == null ||$scope.add_credits.utr_no == undefined ||$scope.add_credits.utr_no == ""){
        		$("#errorBox").html(get_formatted_data("Bank Ref. No cannot be blank",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_credits.utr_no,'[^0-9A-Za-z_\\-]') || $scope.add_credits.utr_no.length >32){
        		$("#errorBox").html(get_formatted_data("Bank Ref. No invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if($scope.add_credits.amt == null ||$scope.add_credits.amt == undefined ||$scope.add_credits.amt == "" || $scope.add_credits.amt == 0){
        		$("#errorBox").html(get_formatted_data("Amount should not be blank or 0 or contains invalid chars",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_credits.amt,'[^0-9.]') || $scope.add_credits.amt <0){
        		$("#errorBox").html(get_formatted_data("Invalid amount",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if($("#pay_date").val()==null ||$("#pay_date").val()==undefined ||$("#pay_date").val() == ""){
        		$("#errorBox").html(get_formatted_data("Please select a transfer date",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= Object.create(null);
            authData.urn 			= $scope.add_credits.utr_no;
            authData.amount 		= $scope.add_credits.amt;
            authData.payment_date 	= $("#pay_date").val();
            authData.status			= "I";
            console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/funds/add",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "7000") {
    				$("#errorBox").html(get_formatted_data("Succesfully requested",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				$scope.added			=  true;
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        };

        $(function() {
            $('#pay_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    maxDate: new Date()
                },
                function(start, end, label) {
                	
                });
        });
        function checkForBlank(val) {
            if (val == null || val == undefined ||val == "") {
                return true;
            }
            return false;
        }
		function RegExCompare(text,reg) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
    }]);
	