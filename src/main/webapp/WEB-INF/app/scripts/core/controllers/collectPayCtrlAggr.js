angular.module('theme.demos.collect_pay_aggr', [])
    .controller('CollectPayCtrlAggr', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {
        var authData = new Object();
        $scope.loading = false;
        $scope.submitDisabled = false;
        $scope.paymentRequested = false;
        $scope.submitted = false;
        $scope.show_store = false;
        var date = new Date();
        $scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };
        $scope.reloadCtrlr = function() {
            $("#errorBox").html(" ");
            $route.reload();
        };
        $("#datePicker").change(function() {
            if ($scope.pay_req.date < new Date((new Date).valueOf() + 86350989)) {
                $("#dateMessage").html("Expiry date cannot be set in the past");
                return;
            } else {
                $("#dateMessage").html("The default expiry is 23:59 hrs tomorrow.Please change if required.");
            }
        });
        $scope.showAdvOpn = function() {
            $scope.advanceOptionEnabled = true;
        }
        $scope.showAdvOpn1 = function() {
            $scope.advanceOptionEnabled = false;
        }
        $scope.init = function() {
            $scope.advanceOptionEnabled = false;
            $timeout(function() {
                $scope.subvent = $rootScope.subvent;
            }, 2000);
            var upto_date = new Date();
            upto_date.setDate(upto_date.getDate() + 1);
            upto_date.setHours(23, 59, 59);
            $("#errorBox").hide();
            $scope.merchant_id_name_list = [];
            $scope.pay_req = {
                reference: "",
                invoice_amt: "",
                mobNum: "",
                agMobNum: "",
                remarks: "",
                store_name: "",
                date: new Date(upto_date),
                store_addr: "",
                emailId: "",
                merchant_id: ""
            };
            $http({
                method: "POST",
                url: '/' + window.location.pathname.split('/')[1] + "/merchant/info",
                data: JSON.stringify({
                    "searchType": "A"
                }),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("Reqest successfull" + JSON.stringify(response));
                if (response.data.respCode == "0000") {
                    for (var i = 0; i < response.data.id_and_name.length; i++) {
                        var str = response.data.id_and_name[i];
                        $scope.merchant_id_name_list.push({
                            "id": str.split(",")[0],
                            "value": str.substr(str.indexOf(",") + 1) + " " + str.split(",")[0]
                        });
                    }
                    console.log("merchant list fetched succesfully" + $scope.merchant_id_name_list);
                }
            }, function myError(response) {
                console.log("Reqest failed" + JSON.stringify(response));
            });
        };
        $scope.store_id_name_list = [];
        $scope.fetching_store = false;
        $scope.SearchStore = function() {
            $("#search_store").val("");
            var merchant_id = $scope.merchant_id_name_list[$("select#merchant_id").val()].id;
            console.log("Entered merchant ID" + merchant_id);
            if ($scope.fetching_store) {
                $scope.show_store = false;
                return;
            }
            if (merchant_id == null || merchant_id == "") {
                $("#errorBox").html(get_formatted_data("Please Enter Merchant ID.",MESSAGE,'',FAILURE));
                return;
            }
            if ($rootScope.merchant_store[merchant_id] == undefined || $rootScope.merchant_store[merchant_id] == null || $rootScope.merchant_store[merchant_id].length == 0) {
                console.log("Not Found in cache");
            } else {
                console.log("Found in cache" + $rootScope.merchant_store[merchant_id]);
                if ($rootScope.merchant_store[merchant_id].length > 1) {
                    $scope.store_id_name_list = $rootScope.merchant_store[merchant_id];
                    $scope.show_store = true;
                } else {
                    $scope.show_store = false;
                    $('select#store_id').val($rootScope.merchant_store[merchant_id][0].value);
                }
                return;
            }
            $('select').prop("disabled", "disabled");
            $scope.fetching_store = true;
            $scope.loading = true;
            $('select').prop("disabled", "disabled")
            $("#errorBox").html("").removeClass("error-found fa-warning");
            $http({
                method: "POST",
                url: "/" + window.location.pathname.split('/')[1] + "/get/store/info",
                data: JSON.stringify({
                    "merchId": merchant_id
                }),
                dataType: 'json'
            }).then(function mySucces(response) {
                $('select').prop("disabled", "")
                $scope.loading = false;
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    var store_list = response.data.stores;
                    $scope.store_id_name_list = [];
                    for (var i = 0; i < store_list.length; i++) {
                        console.log(store_list[i]);
                        if (isEmpty(store_list[i].storeName)) {
                        	$scope.store_id_name_list.push({
                                "id": store_list[i].storeId,
                                "value": store_list[i].storeId + " " + store_list[i].storeId,
                                "name" : store_list[i].storeId
                            });
                        } else {
                        	$scope.store_id_name_list.push({
                                "id": store_list[i].storeId,
                                "value": store_list[i].storeName + " " + store_list[i].storeId,
                                "name" : store_list[i].storeName
                            });
                        }
                    }
                    $rootScope.merchant_store[response.data.merchId] = $scope.store_id_name_list;
                    if ($scope.store_id_name_list.length > 1) {
                        $scope.show_store = true;
                    } else {
                        $scope.show_store 		= false;
                    }
                    $scope.payForm.store_id = $scope.store_id_name_list[0].id;
                    $scope.fetching_store   = false;
                }
            }, function myError(response) {
                $('select').prop("disabled", "")
                $scope.loading = false;
                console.log(JSON.stringify(response));
                $scope.fetching_store = false;
            });
        }
        Date.prototype.julianDate = function() {
            var j = parseInt((this.getTime() - new Date('Dec 30,' + (this.getFullYear() - 1) + ' 23:00:00').getTime()) / 86400000).toString(),
                i = 3 - j.length;
            while (i-- > 0) j = 0 + j;
            return j;
        };
        $scope.submit = function(flag) {
            $("#errorBox").show();
            $("#errorBox").html("").removeClass("error-found fa-warning");
            $("#dateMessage").html("The default expiry is 23:59 hrs tomorrow.Please change if required.");
            if ($scope.payForm.$invalid) {
				$("#errorBox").html(get_formatted_data("Please check entered values.",MESSAGE,'',FAILURE));
                return;
            }
            if ($("select#merchant_id").val() == null) {
				$("#errorBox").html(get_formatted_data("Please Select Merchant ID.",MESSAGE,'',FAILURE));
            }
            var merchant_id = $scope.merchant_id_name_list[$("select#merchant_id").val()].id;
            console.log("Entered merchant ID" + merchant_id);
            var payee_details = new Object();
            payee_details.addressType = "M";
            payee_details.address = merchant_id;
            payee_details.amt = $scope.pay_req.invoice_amt;
            payee_details.addnlInfo = "";
            var payer_details = new Object();
            payer_details.mobileNo = $scope.pay_req.mobNum;
            payer_details.amt = $scope.pay_req.invoice_amt;
            payer_details.instnId = "FP";
            payer_details.email = $scope.pay_req.emailId;
            authData.msgType = "O";
            authData.origDeviceType = "7";
            authData.acquiringDevice = "7";
            authData.date = $rootScope.formatDate(date, "MMdd");
            authData.time = $rootScope.formatDate(date, "HHmmss");
            authData.stan = "" + (Math.floor(Math.random() * 900000) + 100000);
            authData.fmtUserId = $cookies['xfmt_user_id'];
            authData.instnId = $cookies['xinstn_id'];
            authData.token = $cookies['xtoken'];
            authData.userId = $cookies['xuser_id'];
            authData.mobileNum = $scope.pay_req.agMobNum;
            authData.total = $scope.pay_req.invoice_amt;
            authData.invoiceAmt = $scope.pay_req.invoice_amt;
            authData.reference = $scope.pay_req.reference;
            authData.payeeList = [payee_details];
            authData.payerList = [payer_details];
            authData.note = $scope.pay_req.remarks;
            authData.store_id = $scope.payForm.store_id;
            console.log("STORE ID" + authData.store_id);
            if (isEmpty(authData.store_id)) {
				$("#errorBox").html(get_formatted_data("Please Select Store ID.",MESSAGE,'',FAILURE));
                return;
            }
            if ($scope.pay_req.date != undefined) {
                if ($scope.pay_req.date < new Date((new Date).valueOf() + 86350989)) {
                    $("#dateMessage").html("Expiry date cannot be set in the past");
                    return;
                }
                authData.invoiceUptoDate = $rootScope.formatDate($scope.pay_req.date, "yyyy-MM-dd HH:mm:ss");
            } else {
                var upto_date = new Date();
                upto_date.setDate(upto_date.getDate() + 1);
                upto_date.setHours(23, 59, 59);
                authData.invoiceUptoDate = $rootScope.formatDate(upto_date, "yyyy-MM-dd HH:mm:ss");
            }
            if(!isEmpty(authData.store_id)){
	            authData.addnlInfo = JSON.stringify({
	                "store_name": fetchStoreName(authData.store_id),
	                "store_id": authData.store_id
	            });
            }else{
           		 authData.addnlInfo = "";
            }
            console.log(JSON.stringify(authData));
            if (authData.total == "") {
				$("#errorBox").html(get_formatted_data("Invoice amount can not be empty.",MESSAGE,'',FAILURE));
                return;
            }
            if (($scope.pay_req.emailId == null && $scope.pay_req.mobNum == null) || ($scope.pay_req.emailId == "" && $scope.pay_req.mobNum == "")) {
				$("#errorBox").html(get_formatted_data("Please enter either a mobile no or email address.",MESSAGE,'',FAILURE));
                return;
            }
            $scope.submitted = true;
            $scope.loading = true;
            $('select').prop("disabled", "disabled")
            $http({
                method: "POST",
                url: "/"+window.location.pathname.split('/')[1] + "/merchant/collect/payment",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.responseCode == "9000") {
                    $(".form-group input").prop('disabled', true);
                    $("#invoiceEnable").prop('disabled', false);
                    $("#checkStatus").prop('disabled', false);
                    $rootScope.paymentReference = response.data.paymentReference;
                    $rootScope.invoiceAmount = $scope.pay_req.invoice_amt;
                    $rootScope.invoiceId = $scope.pay_req.reference;
                    $rootScope.mobileNo = $scope.pay_req.mobNum;
                    $scope.paymentRequested = true;
                    $("#errorBox").html("<i class='fa fa-rocket'></i> Your payment request is on its way.<br>Ref no: " +
                        " <span style='font-weight:500;font-size:1.4em'>" +
                        response.data.paymentReference +
                        "</span><br>Short code:  <span style='font-weight:500;font-size:1.4em'>" +
                        response.data.shortPaymentReference).removeClass("error-found hidden").addClass("success-found ");
                } else {
					$("#errorBox").html(get_formatted_data(response.data.responseMsg,MESSAGE,'',FAILURE));
					$scope.submitDisabled = false;
                }
				$scope.loading = false;
            }, function myError(response) {
				$("#errorBox").html(get_formatted_data("Something wrong has happened!!!",'',FAILURE));
                console.log(JSON.stringify(response));
                $scope.loading = false;
                $scope.submitDisabled = false;
            });
        };
        
        function fetchStoreName(store_id){
        	for(var i in $scope.store_id_name_list){
        		if($scope.store_id_name_list[i].id == store_id){
        			return $scope.store_id_name_list[i].name;
        		}
        	}
        } 
        $scope.enquiryPayment = function() {
            $scope.enquireStatus = "";
            var enqData = Object.create(null);
            enqData.userId = $cookies['xuser_id'];
            enqData.instnId = $cookies['xinstn_id'];
            enqData.token = $cookies['xtoken'];
            enqData.paymentReference = $rootScope.paymentReference;
            enqData.invoiceAmt = $rootScope.invoiceAmount;
            enqData.invoiceId = $rootScope.invoiceId;
            $("#errorBox").show();
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading1 = true;
            $http({
                method: "POST",
                url: path + "/payment/inquiry",
                data: JSON.stringify(enqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $(".form-group input").prop('disabled', true);
                $("#invoiceEnable").prop('disabled', false);
                $("#checkStatus").prop('disabled', false);
                //$scope.submitDisabled = false;
                $scope.paymentRequested = true;
                $scope.payable = true;
                console.log(JSON.stringify(response));
                if (response.data.respCode == "0000") {
                    $timeout(function() {
                        $scope.enquireStatus = "Payment Status: " + $rootScope.subStatusMap[response.data.status];
                    });
                } else {
                    $timeout(function() {
                        $scope.enquireStatus = "Payment Status: " + response.data.respMsg;
                    });
                }
                $timeout(function() {
                    $scope.loading1 = false;
                });
            }, function myError(response) {
                $scope.enquireStatus = "Something went wrong....";
                console.log(JSON.stringify(response));
                $scope.loading1 = false;
            });
        };
    }]);