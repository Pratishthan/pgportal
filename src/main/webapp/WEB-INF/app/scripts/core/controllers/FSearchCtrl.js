angular.module('theme.demos.fsearch', [])
    .controller('FSearchCtrl', ['$rootScope', '$scope', '$theme', '$timeout', '$window', '$http', '$cookies', '$location', function($rootScope, $scope, $theme, $timeout, $window, $http, $cookies, $location) {
        'use strict';
        /* --------------Constructor ----------------*/
        $scope.dto_dfn = function() {
            var dto = new Object(null);
            
            dto.reference = " ";
            dto.pay_ref = " ";
            dto.status = " ";
            dto.instnId = " ";
            dto.date = " ";
            dto.userId = " ";
            dto.storeId = " ";
            dto.time = " ";
            dto.amount = " ";
            dto.pgId = " ";
            dto.source = " ";
            dto.storeName = " ";
            dto.instnName = " ";
            dto.numberOfAttempt = " ";
            dto.finalStatus = " ";
            return dto;
        };
        $scope.vrbl_dfn = function() {
            var vrbl = new Object(null);
            vrbl.loading = false;
            vrbl.currentStatus = "";
            vrbl.attemptStatus = "";
            vrbl.requestStatus = "";
            vrbl.reconDisable = true;
            vrbl.chkReconStatusIntervalHandle = false;
            vrbl.numTries = 0;
            vrbl.externalEvt ="";
            vrbl.evt ="";
            return vrbl;
        };
        $scope.cnst_dfn = function() {
            var cnst = new Object(null);
            //Payment source  Flag definition for external pg reference
            cnst.sourceTypeMap = {
                "CC": "Credit Card",
                "DC": "Debit Card",
                "NB": "Net Banking",
                "TA": "Trade Account",
                "OW": "Other Wallet",
                "AM": "Debit Card With ATM",
                "IP": "IP",
                "EM": "EMI",
                "MW": "Merchant Wallet",
                "WT": "fonePaisa Wallet",
                "UP": "UPI"
            };

            //Status definition for external pg reference
            cnst.statusMap = {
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

            //Original status definition for a payment reference
            cnst.orgStatusMap = {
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
            //ReconMap which gives information on which states disable the Reconcile Button
            cnst.reconcileMap = {
                "W": false,
                "R": true,
                "I": false,
                "C": true,
                "A": true,
                "E": true,
                "S": true,
                "F": false,
                "T": true,
                "P": true,
                "V": true,
                "X": false
            };
            return cnst;
        };
        $scope.evt_ctrl_dfn = function() {
            var evt_ctrl = new Object(null);
            evt_ctrl.eventsMap = {
                "INITIATE": "initiate",
                "FETCHATTEMPT": "fetchAttempt",
                "INVOKERECON": "invokeRecon",
                "REDIRECTMERCHANT": "redirectMerchantInfo",
                "GETMERCHANTINFO": "getMerchantInfo",
                "FETCHPAYMENTDATA":"fetchPaymentData"
            };
            evt_ctrl.invokeEvent = function(event) {
                console.log("Invoke event" + event);
                $scope.vrbl.evt=event;
                return $scope.internalEvnt[$scope.evt_ctrl.eventsMap[event]].invoke();
            };
            return evt_ctrl;
        };
        
        $scope.evt_dfn = function() {
            var evt = new Object(null);
            evt.invokeExternalEvent=function(event){
            	$scope.vrbl.externalEvt =event;
            	$scope.evt_ctrl.invokeEvent(event);
            }
            evt.fetchPGAttempt = function() {
            	$scope.evt.invokeExternalEvent("FETCHATTEMPT");
            };

            evt.reconcile = function() {
                $scope.evt.invokeExternalEvent("INVOKERECON");
            };

            evt.gotToMerchantInfo = function() {
                $scope.evt.invokeExternalEvent("REDIRECTMERCHANT");
            };
            
            evt.fetchPaymentData = function() {
                $scope.evt.invokeExternalEvent("FETCHPAYMENTDATA");
            };
            return evt;
        }
        $scope.util_dfn = function() {
            var util = new Object(null);
            util.init = function() {
                $scope.dto = $scope.dto_dfn();
                $scope.vrbl = $scope.vrbl_dfn();
                return;
            };

            util.clearPage = function() {
                $("#tab2").show();
                $("#tab1").hide();
                $scope.dto = $scope.dto_dfn();
                return;
            };

            util.invokeFailed = function(data) {
                $scope.vrbl.reconDisable = true;
                $scope.vrbl.loading = false;
                $scope.util.showErrorMsg("Unable to complete request. Please try after sometime");
                $scope.vrbl.loading = false;
                return;
            };
            
            util.showErrorMsg = function(errorMsg) {
                $("#tab1").show(); ////DB Error
                $("#tab2").hide();
                $("#tab1").html("<p align=center>" + errorMsg + "</p>").addClass("col-md-12 error-found icon-warning-sign");
                return;
            };
            util.fetchPgAttempt = function(reference,successFn, failFn) {
                var inp = Object.create(null);
                inp.ver = 1;
                inp.msgVer = "1.0";
                inp.sessionId = reference;
                $rootScope.CommonServerCall(inp, "/fetch/external_pg_reference", successFn, failFn);
            };
            util.reconcilePgAttempt = function(reference,successFn, failFn) {
                var inp = Object.create(null);
                inp.ver = 1;
                inp.msgVer = "1.0";
                inp.ver = "1.0";
                inp.pgTxnId = reference;
                $rootScope.CommonServerCall(inp, "/pg/attempt/reconcile", successFn, failFn);
                return;
            };
            util.fetchMerchantName = function(merchantId,successFn,failFn) {
            	var inp = Object.create(null);
        		inp.merchantId = merchantId.toUpperCase();
        		inp.searchType = 'N';
        		$rootScope.CommonServerCall(inp,"/merchant/info",successFn,failFn);
        		return;
            };
            util.setValuesFromResponse = function(data,event) {
                console.log("INQUIRY RESPONSE :>" + JSON.stringify(data));
                var responseData = data.responseData;
                $scope.dto.pay_ref = responseData.Reference;
                $scope.vrbl.attemptStatus = responseData.State;
                $scope.dto.status = responseData.State == null ? "N/A" : $scope.cnst.statusMap[responseData.State];
                console.log("payment state " + responseData.State);
                console.log("to be reconciled " + responseData.State);
                $scope.dto.instnId = responseData.InstnId == null ? "N/A" : responseData.InstnId;
                var x = responseData.CreatedAt;
                if (x != null) {
                    $scope.dto.date = get_formatted_data(x.split(" ")[0], DATE);
                    $scope.dto.time = (x.split(" ")[1]).split("\.")[0];
                } else {
                    $scope.dto.date = "N/A";
                    $scope.dto.time = "N/A";
                }
                
                $scope.dto.storeName = (responseData.storeName == null || responseData.storeName == "[]") ? "N/A" : responseData.StoreName;
                $scope.dto.finalStatus = $scope.cnst.orgStatusMap[(responseData.OriginalStatus == null || responseData.OriginalStatus == "") ? "N/A" : responseData.OriginalStatus];
                $scope.vrbl.requestStatus=responseData.OriginalStatus;
                $scope.dto.numberOfAttempt = (responseData.NumberOfAttempt == null || responseData.NumberOfAttempt == "") ? "N/A" : responseData.NumberOfAttempt;
                if ($scope.dto.numberOfAttempt != "N/A")
                    $scope.dto.numberOfAttempt = ($scope.dto.numberOfAttempt.split("[")[1]).split("]")[0];
                
                $scope.dto.storeId = (responseData.storeID == null || responseData.StoreID == "" || responseData.StoreID == "[]") ? "N/A" : responseData.StoreID;
                $scope.dto.userId = (responseData.UserID == "" || responseData.UserID == null) ? "N/A" : responseData.UserID;
                $scope.dto.payoutFlag = responseData.PayoutStatus == null ? "N/A" : $scope.cnst.payoutFlagMap[responseData.PayoutStatus];
                $scope.dto.amount = data.total == null ? "N/A" : $rootScope.changeCurrencyFormat(data.total);
                console.log(data.total);
                console.log(responseData.PGID);
                $scope.dto.pgId = responseData.PGID == null ? "N/A" : responseData.PGID;
                responseData.PaymentType = $scope.cnst.sourceTypeMap[responseData.PaymentType];
                $scope.dto.source = responseData.PaymentType == null ? "N/A" : responseData.PaymentType;
                if ( event !=="INVOKERECON" ){
                	$scope.vrbl.reconDisable = $scope.cnst.reconcileMap[responseData.State];
                	$scope.evt_ctrl.invokeEvent("GETMERCHANTINFO");
                }
                return;
            };
            return util;
        };
        
        $scope.internalEvnt_dfn = function() {
            var internalEvnt = new Object(null);
            var initiate_dfn = function() {
                var initiate = new Object(null);
                initiate.invoke = function() {
                    $scope.util.init();
                    $scope.util.clearPage();
                };
                return initiate;
            };

            var redirectMerchantInfo_dfn = function() {
                var redirectMerchantInfo = new Object(null);
                redirectMerchantInfo.invoke = function() {
                    $rootScope.merchant_id_for_info = $scope.dto.instnId;
                    $window.location.href = $location.absUrl().split("#")[0] + "#/merchantInfo";
                    return;
                };
                return redirectMerchantInfo;
            };
            
            var fetchAttempt_dfn = function() {
                var fetchAttempt = new Object();
                
                fetchAttempt.fetchAttemptSuccess = function(data) {
                    $scope.vrbl.loading = false;
                    if (data.responseCode == "0000") {
                        if (data.responseData.Reference != null) {
                            $scope.util.setValuesFromResponse(data,$scope.vrbl.externalEvt);

                        } else {
                            $scope.util.showErrorMsg("Invalid External PG Reference");
                        }
                    } else if (data.responseCode == "9999") {
                        $scope.util.showErrorMs(data.responseMsg);
                    } else {
                        $scope.util.invokeFailed(data);
                    }
                    $scope.vrbl.loading = false;
                    return;
                };

                fetchAttempt.invoke = function() {
                    $scope.vrbl.loading = true;
                    $scope.util.clearPage();
                    $scope.util.fetchPgAttempt($scope.reference,$scope.internalEvnt.fetchAttempt.fetchAttemptSuccess, $scope.util.invokeFailed);
                };
                return fetchAttempt;
            };
            
            var invokeRecon_dfn = function() {
                var invokeRecon = Object(null);
                invokeRecon.invoke = function() {
                    $scope.vrbl.loading = true;
                    $scope.vrbl.reconDisable = true;
                    $scope.vrbl.numTries = 0;
                    $scope.vrbl.currentStatus = $scope.vrbl.attemptStatus;
                    $scope.util.reconcilePgAttempt($scope.reference,$scope.internalEvnt.invokeRecon.invokeReconSuccess, $scope.util.invokeFailed);
                    return;
                };
                invokeRecon.invokeReconSuccess = function(data) {
                    console.log(JSON.stringify(data));
                    if (data.resp_code == "7000") {
                        $scope.vrbl.numTries = 0;
                        $scope.chkReconStatusIntervalHandle = setInterval($scope.internalEvnt.invokeRecon.chkReconStatusChange, 3000);
                    } else if (data.resp_code == "9999") {
                        $scope.loading = false;
                        $("#tab1").show();
                        $("#tab1").html(response.data.responseMsg).addClass("col-md-12 error-found icon-warning-sign");
                    } else {
                        $scope.util.invokeFailed(data);
                    }
                    
                    return;

                };
                invokeRecon.fetchAttemptSuccess = function(data) {
                    if (data.responseCode == "0000") {
                        if (data.responseData.Reference != null) {
                            $scope.util.setValuesFromResponse(data,$scope.vrbl.externalEvt);
                        }
                    }
                    return;
                };
                invokeRecon.chkReconStatusChange = function() {
                    console.log("New Status" + $scope.vrbl.attemptStatus + "- Old Status" + $scope.vrbl.currentStatus + " No of tries" + $scope.numTries);
                    if ($scope.vrbl.attemptStatus !== $scope.vrbl.currentStatus || $scope.vrbl.numTries == 3) {
                        clearInterval($scope.vrbl.chkReconStatusIntervalHandle);
                        $scope.vrbl.loading = false;
                    }
                    $scope.util.fetchPgAttempt($scope.reference,$scope.internalEvnt.invokeRecon.fetchAttemptSuccess, $scope.util.invokeFailed);
                    $scope.vrbl.numTries = $scope.vrbl.numTries + 1;
                }
                return invokeRecon;
            };
            var getMerchantInfo_dfn=function(){
            	var getMerchantInfo = new Object(null);
            	getMerchantInfo.invoke = function() {
            		$scope.util.fetchMerchantName($scope.dto.instnId,$scope.internalEvnt.getMerchantInfo.getMerchantInfoSuccess, $scope.internalEvnt.getMerchantInfo.getMerchantInfoFailed);
            		return;
            	};
            	getMerchantInfo.getMerchantInfoSuccess=function(data){
            		$scope.dto.instnName=data.merchantName;
            		return;
            	};
            	getMerchantInfo.getMerchantInfoFailed=function(data){
            		return;
            	};
            	return getMerchantInfo;
        	}
            var fetchPaymentData_dfn=function(){
            	var fetchPaymentData = new Object(null);
            	fetchPaymentData.invoke=function(){
            		 if ($scope.vrbl.requestStatus !== "N"){
            			 $window.location.href = $location.absUrl().split("#")[0] + "#/FTran?status=A&pay_ref=" + $scope.dto.pay_ref;
            		 }
            		 else {
            			 $window.location.href = $location.absUrl().split("#")[0] + "#/FTran?status=U&pay_ref=" + $scope.dto.pay_ref;
            		 }
            	}
            	return fetchPaymentData;
            };
            internalEvnt.initiate = initiate_dfn();
            internalEvnt.redirectMerchantInfo = redirectMerchantInfo_dfn();
            internalEvnt.fetchAttempt = fetchAttempt_dfn();
            internalEvnt.invokeRecon = invokeRecon_dfn();
            internalEvnt.getMerchantInfo = getMerchantInfo_dfn();
            internalEvnt.fetchPaymentData = fetchPaymentData_dfn();
            return internalEvnt;
        };
        $scope.init=function(){
        	 console.log("___INIT_____");
             $scope.dto = $scope.dto_dfn();
             $scope.vrbl = $scope.vrbl_dfn();
             $scope.cnst = $scope.cnst_dfn();
             $scope.evt_ctrl = $scope.evt_ctrl_dfn();
             $scope.evt = $scope.evt_dfn();
             $scope.util = $scope.util_dfn();
             $scope.internalEvnt = $scope.internalEvnt_dfn();
        };
        
        $scope.init();
    }]);
