angular.module('theme.demos.activateDeactivateEntityCrtl', [])
    .controller('ActivateDeactivateEntityCtrl', ['$rootScope', '$scope', '$theme', '$timeout', '$window', '$http', '$cookies', '$location', function($rootScope, $scope, $theme, $timeout, $window, $http, $cookies, $location) {
        'use strict';
        $scope.init = function() {
            $scope.loading = false;
            $scope.dispResult = false;
        };
        $scope.showActivateButton = false;
        $scope.showDeactivateButton = false;
        $scope.showMerchantDetail = false;
        $scope.payout_blocked = false;
        $scope.act_or_deact_req = false;
        $scope.payout_block_or_rel_req = false;
        $scope.hideMerDiv = false;
        $scope.merch_mgmt = "";
        $scope.viewMerchantInfo = function(obj) {
            $rootScope.merchant_id_for_info = obj.id;
            $window.location.href = $location.absUrl().split("#")[0] + "#/merchantInfo";
        }
        $scope.viewQuickMerchantInfo = function(obj) {
            console.log(obj.id);
            //$rootScope.merch_for_edit= obj.id;
            $scope.hideMerDiv = true;
            $scope.instn_id = obj.id;
            $scope.payout_blocked = false;
            $scope.fetchExistingMerchant();
            $("#errorBox_s").html("").addClass("hidden");
            /*	$rootScope.onboard_context = "mer_view";
      document.location.replace("#/quick_onboarding"); */
            return;
        }


        $scope.process = function() {
            $("#errorBox_s").html("").addClass("hidden");
            console.log("merch_id:" + $scope.instn_id);
            if (isEmpty($scope.merch_mgmt)) {
                $("#errorBox_s").html(get_formatted_data("Select a radio button", MESSAGE, '', FAILURE)).removeClass("hidden");
            }
            var authData = Object.create(null);
            authData.merchant_id = $scope.instn_id;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            var sub_url = "";
            var quest = "";
            if ($scope.merch_mgmt == "deactivate") {
                sub_url = "/merchant/deactivate";
                quest = "Please Confirm to deactivate?";
            } else if ($scope.merch_mgmt == "activate") {
                sub_url = "/merchant/activate";
                quest = "Please Confirm to activate?";
            } else if ($scope.merch_mgmt == "payout_block") {
                sub_url = "/merchant/payout/block";
                quest = "Please Confirm to  block payout?";
            } else if ($scope.merch_mgmt == "payout_release") {
                sub_url = "/merchant/payout/release";
                quest = "Please Confirm to  release payout?";
            } else {
                $("#errorBox_s").html(get_formatted_data("Invalid Option selected", MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            if (confirm(quest)) {
                console.log("approved");
            } else {
                console.log("rejected");
                return;
            }
            $scope.requested = true;
            $scope.hideLoaderInfo = false;
            $scope.requested = true;
            $http({
                method: "POST",
                url: path + sub_url,
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("dataxx:" + JSON.stringify(response.data));
                if (response.data.resp_code == '7000') {
                    $("#errorBox_s").html(get_formatted_data("Requested for approval", MESSAGE, '', SUCCESS)).removeClass("hidden");
                    if ($scope.merch_mgmt == "deactivate" || $scope.merch_mgmt == "activate") {
                        $scope.act_or_deact_req = true;
                    } else if ($scope.merch_mgmt == "payout_block" || $scope.merch_mgmt == "payout_release") {
                        $scope.payout_block_or_rel_req = true;
                    }
                    $scope.merch_mgmt = "";
                } else {
                    $("#errorBox_s").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
                }
                $scope.requested = false;
            }, function myError(response) {
                $("#errorBox_s").html(get_formatted_data("Internal Server error", MESSAGE, '', FAILURE)).removeClass("hidden");
                $timeout(function() {
                    $scope.requested = false;
                }, 1000);
            });

        };
        $scope.showRadioButtons = function() {
            console.log("dfd:" + $scope.main_object.disable_flag);
            if ($scope.main_object.disable_flag == '0') {
                $scope.showActivateButton = false;
                $scope.showDeactivateButton = true;
            } else if ($scope.main_object.disable_flag == '1') {
                $scope.showActivateButton = true;
                $scope.showDeactivateButton = false;
            } else {
                $scope.showActivateButton = false;
                $scope.showDeactivateButton = true;
            }
            if (isEmpty($scope.main_object.block_payout_flg) || $scope.main_object.block_payout_flg == 'N') {
            	$scope.payout_blocked = false;
            }else{
            	$scope.payout_blocked = true;
            }
        };
        $scope.user_role = {
            "Options": [{
                Name: "OPERATOR",
                ID: "003"
            }, {
                Name: "SUPERVISOR",
                ID: "002"
            }, {
                Name: "ADMIN",
                ID: "004"
            }],
            "SelectedOption": {
                Name: "SUPERVISOR",
                ID: "002"
            }
        };
        $scope.settlement_freq = {
            "Options": [{
                Name: "DAILY",
                ID: "D"
            }, {
                Name: "WEEKLY",
                ID: "W"
            }]
        };
        $scope.settlement_days_json = {
            "Options": [{
                Name: "SUNDAY",
                ID: 0
            }, {
                Name: "MONDAY",
                ID: 1
            }, {
                Name: "TUESDAY",
                ID: 2
            }, {
                Name: "WEDNESDAY",
                ID: 3
            }, {
                Name: "THURSDAY",
                ID: 4
            }, {
                Name: "FRIDAY",
                ID: 5
            }, {
                Name: "SATURDAY",
                ID: 6
            }]
        };
        $scope.settlement_term_json = {
            "Options": [{
                Name: "NET",
                ID: "N"
            }, {
                Name: "GROSS",
                ID: "G"
            }]
        };
        $scope.settlement_type_json = {
            "Options": [{
                Name: "NEFT",
                ID: "N"
            }, {
                Name: "IMPS",
                ID: "I"
            }]
        };
        $scope.getUserRole = function(role) {
            console.log("role : " + role);
            for (var i in $scope.user_role.Options) {
                var usr = $scope.user_role.Options[i];
                if (usr.ID == role) {
                    return usr;
                }
            }
        };
        $scope.fetchExistingMerchant = function() {
            console.log("ins:" + $scope.instn_id);
            var authData = Object.create(null);
            authData.created_for = $scope.instn_id;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/fetch/existing/merchant",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                var json = JSON.parse(response.data.main_object);
                var main_object = json.map;
                $scope.db_tables = ["INMT", "LEMT", "MEMT", "MEST", "UAUT", "MOF", "IEMP", "MPT", "PG_MPT"];
                $scope.db_tables.forEach(function(elem) {
                    $scope[elem] = [];
                });
                if (main_object["MOF"].myArrayList != undefined && main_object["MOF"].myArrayList != null && main_object["MOF"].myArrayList.length > 0) {
                      $scope.duplicateFormErr = "Warning: " + main_object["MOF"].myArrayList[0].map.user_id + " is editing this merchant.\nDo you want to continue?";
                      $('#duplicateForm').modal({
                          backdrop: 'static',
                          keyboard: false
                      });
                  }
                $scope.db_tables.forEach(function(elem) {
                	console.log(elem)
                    if (main_object[elem].myArrayList == undefined || main_object[elem].myArrayList == null || main_object[elem].myArrayList.length <= 0) {
                        return;
                    }
                    if (elem == 'UAUT' || elem == 'MEST' || elem == 'IEMP') {
                        for (var i in main_object[elem].myArrayList) {
                            $scope[elem].push(main_object[elem].myArrayList[i].map);
                        }
                    } else {
                        $scope[elem] = main_object[elem].myArrayList[0].map;
                    }

                    console.log(elem + "  \n" + JSON.stringify($scope[elem]));
                });
                $scope.disabled_stores_len = $scope["MEST"].length;
                if ($scope.MEMT.additional_detail1 == undefined || $scope.MEMT.additional_detail1 == "" || $scope.MEMT.additional_detail1 == null) {
                    $scope.add_info1 = "";
                } else {
                    $scope.add_info1 = JSON.parse($scope.MEMT.additional_detail1);
                }
                try {
                    var x = {
                        "Users": (function() {
                            var arr = [];
                            $scope.UAUT.forEach(function(user) {
                                var role = $scope.getUserRole(user.roles);
                                var temp = {
                                    user_id: user.user_Id,
                                    user_role: role
                                };
                                arr.push(temp);
                            });
                            return arr;
                        })(),
                        "entered_on": (function() {
                            if ($scope.MEMT.created_at == null || $scope.MEMT.created_at == undefined || $scope.MEMT.created_at == "") {
                                console.log("inside uaut ");
                                return $scope.UAUT[0].active_from_date;
                            } else {
                                console.log("inside memt ");
                                return $scope.MEMT.created_at;
                            }
                        })(),
                        "last_edited_at": new Date(),
                        "entered_by": $scope.MEMT.created_by == null ? "" : $scope.MEMT.created_by,
                        "instn_class": $scope.INMT.instn_class == null ? "" : $scope.INMT.instn_class,
                        "pg_instn_class": $scope.PG_MPT.instn_class == null ? "" : $scope.PG_MPT.instn_class,
                        "use_older_le": $scope.LEMT.legal_entity_id == null ? true : false,
                        "disableGenMerchId": true,
                        "showVerifyButton": false,
                        "hideCheckAvail": false,
                        "merchantAvailable": true,
                        "claim_required": $scope.MEMT.pmt_claim_reqd == 'Y' ? true : false,
                        "emi_subvent": $scope.MEMT.emi_subvent == 'Y' ? true : false,
                        "split_payout": $scope.MEMT.split_payout_allowed == 'Y' ? true : false,
                        "auto_reverse": $scope.MEMT.auto_reverse == 'Y' ? true : false,
                        "accts_pay_wallet": $scope.MEMT.accts_payable_wallet == 'Y' ? true : false,
                        "apply_conv_fee": true,
                        "bc_gender_options": "Mr.",
                        "dir_gender_options": "Mr.",
                        "b_entity_type": $scope.INMT.type,
                        "dir_country": $scope.INMT.dir_1_res_country,
                        "le_country": $scope.INMT.regd_country,
                        "license_no": $scope.LEMT.license_no,
                        "aadhaar_no": $scope.LEMT.aadhaar_no,
                        "settlement_freq": $scope.MEMT.payout_freq_type,
                        "documentaion_status": $scope.MEMT.documentation_status,
                        "settlement_days": $scope.MEMT.payout_freq_day,
                        "settlement_term": $scope.MEMT.chrg_appl_mthd,
                        "settlement_type": $scope.MPT.payout_transfer_type,
                        "block_payout_flg" :$scope.MPT.block_payout_flg,
                        "license_validity": $scope.LEMT.license_validity,
                        "disable_flag": $scope.MEMT.disable_flg,
                        "channel_id": (function() {
                            var emp = $scope.MEMT.emp_id;
                            var dsa = $scope.MEMT.direct_sales_agent;
                            if ((emp == undefined || emp == "" || emp == null) && (dsa == undefined || dsa == "" || dsa == null)) {
                                return "EMPLOYEE";
                            } else if ((emp == undefined || emp == "" || emp == null)) {
                                return "DSA(DIRECT SALES AGENT)";
                            } else if ((dsa == undefined || dsa == "" || dsa == null)) {
                                return "EMPLOYEE";
                            } else {
                                return "EMPLOYEE";
                            }
                        })(),
                        "store_details": (function() {
                            var temp = [];
                            for (var i in $scope.MEST) {
                                console.log("::" + JSON.stringify($scope.MEST[i].store_pin));
                                temp.push({
                                    "store_id": $scope.MEST[i].store_id == 'null' ? "" : $scope.MEST[i].store_id,
                                    "store_name": $scope.MEST[i].store_name == 'null' ? "" : $scope.MEST[i].store_name,
                                    "store_address": $scope.MEST[i].store_addr_line1 == 'null' ? "" : $scope.MEST[i].store_addr_line1,
                                    "store_locator": $scope.MEST[i].store_addr_line2 == 'null' ? "" : $scope.MEST[i].store_addr_line2,
                                    "store_telephone": $scope.MEST[i].store_phone == 'null' ? "" : $scope.MEST[i].store_phone,
                                    "store_mobile": $scope.MEST[i].store_mobile == 'null' ? "" : $scope.MEST[i].store_mobile,
                                    "store_mobile2": "",
                                    "store_email": $scope.MEST[i].store_email == 'null' ? "" : $scope.MEST[i].store_email,
                                    "store_email2": "",
                                    "ec_merchant_email": "",
                                    "store_contact_name": $scope.MEST[i].store_contact_name == 'null' ? "" : $scope.MEST[i].store_contact_name,
                                    "store_country": $scope.MEST[i].store_country == 'null' ? "" : $scope.MEST[i].store_country,
                                    "store_state": $scope.MEST[i].store_state == 'null' ? "" : $scope.MEST[i].store_state,
                                    "store_city": $scope.MEST[i].store_city == 'null' ? "" : $scope.MEST[i].store_city,
                                    "store_pin": $scope.MEST[i].store_pin == 'null' ? "" : $scope.MEST[i].store_pin,
                                    "delight_program": ""
                                });
                            }
                            return temp;
                        })(),
                        "virtualAccount_details": (function() {
                            var temp = [];
                            for (var i in $scope.IEMP) {
                                temp.push({
                                    "bank_id": $scope.IEMP[i].bank_id == null ? "" : $scope.IEMP[i].bank_id + '-' + $scope.IEMP[i].bank_acct_number,
                                    "event_id": $scope.IEMP[i].event_id == null ? "" : $scope.IEMP[i].event_id,
                                    "virtual_id": $scope.IEMP[i].virtual_id == null ? "" : $scope.IEMP[i].virtual_id,
                                    "virtual_string": $scope.IEMP[i].virtual_str == null ? "" : $scope.IEMP[i].virtual_str.substring(5, $scope.IEMP[i].virtual_str.length),
                                });
                            }
                            return temp;
                        })(),
                        "bank_names": {
                            "Name": (function() {
                                var tmp = $scope.MEMT.bank_branch_name;
                                if (tmp == undefined || tmp == "" || tmp == null) {} else
                                    return $scope.MEMT.bank_branch_name;
                            })()
                        },
                        "instn_id": $scope.MEMT.merchant_id,
                        "app_number": $scope.INMT.appl_num,
                        "older_le_id": $scope.MEMT.legal_entity + ", " + $scope.LEMT.name,
                        "legal_entity_name": $scope.LEMT.name,
                        "trading_name": $scope.MEMT.name,
                        "merchant_class": $scope.MEMT.merchant_category_code,
                        "agg_merch_id": $scope.MEMT.merchant_aggregator,
                        "le__addr_line1": $scope.INMT.regd_address1,
                        "le_addr_line2": $scope.INMT.regd_address2,
                        "le_state_val": $scope.INMT.regd_state,
                        "le_city_val": $scope.INMT.regd_city,
                        "le_pin": $scope.INMT.regd_pincode,
                        "le_website": $scope.INMT.website,
                        "bc_first_name": $scope.INMT.business_contact_first_name,
                        "dir_first_name": $scope.INMT.dir_1_first_name,
                        "bc_last_name": $scope.INMT.business_contact_last_name,
                        "dir_last_name": $scope.INMT.dir_1_last_name,
                        "bc_mobile_number": $scope.INMT.business_contact_mobile,
                        "bc_mobile_number2": $scope.MEMT.business_contact_mobile2,
                        "dir_mobile_number": $scope.INMT.dir_1_mobile,
                        "dir_email": $scope.INMT.dir_1_email,
                        "dir_pan": $scope.INMT.dir_1_id_proof_no,
                        "bc_landline_number": $scope.INMT.business_contact_landline,
                        "bc_email": $scope.INMT.business_contact_email,
                        "bc_email2": $scope.MEMT.business_contact_email2,
                        "ec_email": $scope.MEMT.email_communication,
                        "dir_addr_1": $scope.INMT.dir_1_res_address1,
                        "dir_addr_2": $scope.INMT.dir_1_res_address2,
                        "dir_state_val": $scope.INMT.dir_1_res_state,
                        "dir_city_val": $scope.INMT.dir_1_res_city,
                        "dir_pin_code": $scope.INMT.dir_1_res_pincode,
                        "kyc_crn": $scope.INMT.creg_no,
                        "gst_no": $scope.INMT.gst_no,
                        "kyc_stn": $scope.INMT.st_no,
                        "kyc_tin": $scope.INMT.tin_bus_no,
                        "kyc_pan": $scope.INMT.pan_no,
                        "bd_ian": $scope.MEMT.account_no,
                        "bd_ifsc": $scope.MEMT.bank_ifsc_code,
                        "bd_ban": $scope.MEMT.account_name,
                        "offset": $scope.MEMT.payout_freq_offset.toString(),
                        "empl_id": $scope.MEMT.emp_id,
                        "report_email": $scope.MEMT.email_grp1,
                        "developer_detail1": $scope.add_info1[0],
                        "developer_detail2": $scope.add_info1[1],
                        "direct_sales_agent": $scope.MEMT.direct_sales_agent,
                        "relationship_manager": $scope.MEMT.relationship_manager,
                        "ownership": $scope.LEMT.ownership
                    };
                    $timeout(function() {
                        $scope.main_object = x;
                        $scope.main_object.action = "update";
                        console.log(JSON.stringify($scope.main_object));
                        $scope.showRadioButtons();
                        $scope.showMerchantDetail = true;

                    });
                } catch (e) {
                    console.log(e.message);
                }
                if (angular.isDefined($scope.Timer)) {
                    $interval.cancel($scope.Timer);
                }
                $timeout(function() {}, 500);
            }, function myError(response) {
                $timeout(function() {}, 500);
                console.log(JSON.stringify(response.data));
            });
        };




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
            "T": "Partial Reversa Requested.",
            "P": "Partial reversal request sent to EPG",
            "V": "Reversal request failed",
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

        $scope.loader = false;
        $scope.enquirySearch = function() {
            console.log("PG Refernce");
            $scope.loading = true;
            $("#tab2").show();
            $("#tab1").hide();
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
                $("#tab1").html("Intnernal Server Error").addClass("col-md-12 error-found icon-warning-sign");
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
            //$scope.hideMerDiv=false;
            $scope.showMerchantDetail = false;
            $scope.showActivateButton = false;
            $scope.showDeactivateButton = false;

            $scope.payout_blocked = false;
            $scope.act_or_deact_req = false;
            $scope.payout_block_or_rel_req = false;
            $scope.hideMerDiv = false;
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