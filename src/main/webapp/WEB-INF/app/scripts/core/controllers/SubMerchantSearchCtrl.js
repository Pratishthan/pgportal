angular.module('theme.demos.SubMerchantSearchCtrl', [])
    .controller('SubMerchantSearchCtrl', ['$rootScope', '$scope', '$theme', '$timeout', '$window', '$http', '$cookies', '$location', function($rootScope, $scope, $theme, $timeout, $window, $http, $cookies, $location) {
        'use strict';
        $scope.init = function() {
            $scope.loading = false;
            $scope.dispResult = false;
        };
        $scope.viewMerchantInfo = function(obj) {
            $rootScope.merchant_id_for_info = obj.id;
            $window.location.href = $location.absUrl().split("#")[0] + "#/merchantInfo?hist=merchant_search";
        }
        $scope.viewQuickMerchantInfo = function(obj) {
            console.log(obj.id);
            //$rootScope.merchant_id_for_info = obj.id;
            $rootScope.merch_for_edit = obj.id;
            $rootScope.onboard_context = "mer_view";
            document.location.replace("#/quick_onboarding");
            return;
        }

        //original status defination for a payment reference
        var orgStatusMap = {
            "I": "Initiated",
            "C": "Completed",
            "P": "Partial Pay",
            "X": "Cancelled",
            "R": "Reversed",
            "E": "Reversal",
            "F": "Failed",
            "N": "Pending Confirmation",
            "J": "Rejected",
            "V": "Partial Reversed",
            "D": "Expired",
            "N/A": "N/A"
        };

        //Status defination for external pg reference
        var statusMap = {
            "W": "Awaiting response from the EPG.",
            "R": "Reversal request sent to EPG.",
            "I": "Payment Initiated in payment server, yet to go to EPG.",
            "C": "Consumer has cancelled the transaction.",
            "A": "Consumer reversal request failed.",
            "E": "Reversal requested.",
            "S": "Successful",
            "F": "Received failure from the EPG.",
            "T": "Partial Reversal Requested.",
            "P": "Partial reversal request sent to EPG",
            "V": "Reversal request failed",
        };
        var reconcileMap = {
            "W": true,
            "R": false,
            "I": true,
            "C": true,
            "A": false,
            "E": false,
            "S": false,
            "F": true,
            "T": false,
            "P": false,
            "V": false,
        };

        //Payment source  Flag defination for external pg reference
        var sourceTypeMap = {
            "CC": "CREDIT_CARD",
            "DC": "DEBIT_CARD",
            "NB": "NET_BANKING",
            "UP": "UPI",
            "TA": "TRADE_ACCOUNT",
            "OW": "OTHERS_WALLET",
            "AM": "DEBIT_CARD_WITH_ATM",
            "IP": "IP",
            "EM": "EMI",
            "MW": "MERCHANT_WALLET",
            "UP": "UPI"
        };
        $scope.reconcile
        $scope.loader = false;
        $scope.reconSwitch = false;
        $scope.enquirySearch = function() {
            console.log("PG Refernce");
            $scope.loading = true;
            $("#tab2").show();
            $("#tab1").hide();
            $scope.reconSwitch = false;
            $scope.Reference = " ";
            $scope.status = " ";
            $scope.instnId = " ";
            $scope.date = " ";
            $scope.userId = " ";
            $scope.storeID = " ";
            $scope.time = " ";
            $scope.amount = " ";
            $scope.pgId = " ";
            $scope.source = " ";
            $scope.StoreName = " ";
            $scope.InstnName = " ";
            $scope.numberOfAttempt = " ";
            $scope.finalStatus = " ";
            $scope.search = Object.create(null);
            $scope.search.ver = 1;
            $scope.search.msgVer = "1.0";
            $scope.search.sessionId = $scope.reference;
            $scope.search.instnId = $cookies['xinstn_id'];
            $scope.search.deviceId = $cookies['xdevice_id'];
            $scope.search.userId = $cookies['xuser_id'];
            $scope.search.fmtUserId = $cookies['xfmt_user_id'];
            $scope.search.token = $cookies['xtoken'];
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/fetch/external_pg_reference",
                data: JSON.stringify($scope.search),
                dataType: 'json'
            }).then(function mySucess(response) {
                $scope.loading = false;
                console.log(JSON.stringify(response.data));
                if (response.data.responseCode == "0000") {
                    var responseData = response.data.responseData;
                    if (responseData.Reference != null) {
                        $scope.Reference = responseData.Reference;
                        $scope.status = responseData.State == null ? "N/A" : statusMap[responseData.State];
                        $scope.reconSwitch = reconcileMap[responseData.State];
                        $scope.instnId = responseData.InstnId == null ? "N/A" : responseData.InstnId;
                        var x = responseData.CreatedAt;
                        if (x != null) {
                            $scope.date = get_formatted_data(x.split(" ")[0], DATE);
                            $scope.time = (x.split(" ")[1]).split("\.")[0];
                        } else {
                            $scope.date = "N/A";
                            $scope.time = "N/A";
                        }
                        $scope.InstnName = (responseData.InstnName == null || responseData.InstnName == "") ? "N/A" : responseData.InstnName;
                        $scope.StoreName = (responseData.StoreName == null || responseData.StoreName == "[]") ? "N/A" : responseData.StoreName;
                        $scope.finalStatus = orgStatusMap[(responseData.OriginalStatus == null || responseData.OriginalStatus == "") ? "N/A" : responseData.OriginalStatus];
                        $scope.numberOfAttempt = (responseData.NumberOfAttempt == null || responseData.NumberOfAttempt == "") ? "N/A" : responseData.NumberOfAttempt;
                        if ($scope.numberOfAttempt != "N/A")
                            $scope.numberOfAttempt = ($scope.numberOfAttempt.split("[")[1]).split("]")[0];
                        if ($scope.StoreName != "N/A")
                            $scope.StoreName = $scope.StoreName;
                        if ($scope.InstnName != "N/A")
                            $scope.InstnName = $scope.InstnName;
                        $scope.storeID = (responseData.StoreID == null || responseData.StoreID == "" || responseData.StoreID == "[]") ? "N/A" : responseData.StoreID;

                        $scope.userId = (responseData.UserID == "" || responseData.UserID == null) ? "N/A" : responseData.UserID;
                        $scope.payoutFlag = responseData.PayoutStatus == null ? "N/A" : payoutFlagMap[responseData.PayoutStatus];
                        $scope.amount = response.data.total == null ? "N/A" : $rootScope.changeCurrencyFormat(response.data.total);
                        console.log("SDfsdgdsfg");
                        console.log(response.data.total);
                        console.log(responseData.PGID);
                        $scope.pgId = responseData.PGID == null ? "N/A" : responseData.PGID;
                        responseData.PaymentType = sourceTypeMap[responseData.PaymentType];
                        $scope.source = responseData.PaymentType == null ? "N/A" : responseData.PaymentType;
                    } else {
                    	
                        $("#tab1").show(); //error message when reference is not correct
                        $("#tab2").hide();
                        $("#tab1").html("<p align=center>Invalid External PG Reference</p>").addClass("col-md-12 error-found icon-warning-sign");
                    }
                } else if (response.data.responseCode == "9999") {
                    $("#tab1").show(); ////DB Error
                    $("#tab2").hide();
                    $("#tab1").html(response.data.responseMsg).addClass("col-md-12 error-found icon-warning-sign");
                } else {
                    $("#tab1").show();
                    $("#tab2").hide();
                    $("#tab1").html("Intnernal Server Error").addClass("col-md-12 error-found icon-warning-sign");
                }
            }, function myError(e) {
                $scope.loading = false;
                console.log("Failure" + e.toString()); //back end error
                $("#tab1").show();
                $("#tab2").hide();
                $("#tab1").html("Internal Server Error").addClass("col-md-12 error-found icon-warning-sign");
            });
        };
        $scope.timeToSend = new Date().getTime();;
        $scope.fetchPaymentData = function(pay_ref) {
            $window.location.href = $location.absUrl().split("#")[0] + "#/FTran?status=A&pay_ref=" + pay_ref;
        };
        $scope.gotToMerchantInfo = function(mid) {
            $rootScope.merchant_id_for_info = mid;
            $window.location.href = $location.absUrl().split("#")[0] + "#/merchantInfo";
        };
        $scope.SearchMerchant = function() {
            $scope.dispResult = true;
            $scope.institutionName = "";
            $scope.institutionName1 = "";
            if ($scope.merchantName == null || $scope.merchantName == "" || $scope.merchantName.length < 3 || 200 > (new Date().getTime() - $scope.timeToSend)) {
                $scope.merchantList = [];
                return;
            }
            $("#errorBox").html(" ").removeClass("error-found ").addClass("success-found hidden");
            $scope.timeToSend = new Date().getTime();
            var authData = new Object();
            authData.token = $cookies['xtoken'];
            authData.userId = $cookies['xuser_id'];
            authData.instnId = $cookies['xinstn_id'];
            authData.fmtUserId = $cookies['xfmt_usr_id'];
            authData.merchantName = $scope.merchantName.toUpperCase();
            authData.searchType = "I";
            var arr = window.location.pathname.split('/');
            console.log(authData.toString());
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/merchant/info",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.loading = false;
                console.log(JSON.stringify(response.data));
                if (response.data.respCode == "0000") {
                    $scope.merchantList = [];
                    var merch = response.data.id_and_name;
                    var obj;
                    if (merch.length === undefined || merch.length == 0) {
                        $("#errorBox").html("<i class='fa fa-warning'></i>" + "The entered text does not match any existing merchant. Please check").removeClass("success-found  hidden").addClass("error-found ");
                    }
                    for (var i = 0; i < merch.length; i++) {
                        obj = new Object();
                        obj.id = merch[i].split(",")[0];
                        obj.name = merch[i].split(",")[1];
                        obj.serNum = i + 1;
                        $scope.merchantList.push(obj);
                    }
                    if ($scope.merchantList[0].name == undefined || $scope.merchantList[0].name == "" || $scope.merchantList[0].name == null)
                        $scope.merchantList = [];
                    if (merch != "" && merch != null) {
                        $scope.institutionName = merch;
                        $scope.institutionName1 = "";
                    }
                } else {
                    $scope.institutionName = "";
                    $scope.institutionName1 = "Not Available";
                }
                console.log($scope.institutionName);
            }, function myError(response) {
                $scope.loading = false;
                $scope.institutionName = "";
                $scope.institutionName1 = "Internal Serve Error";

            });
        };
    }]);