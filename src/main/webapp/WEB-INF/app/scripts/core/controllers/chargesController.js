angular.module('theme.demos.charges', [])
    .controller('ChargesController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', '$interval', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, $interval) {
        $scope.init = function() {
            var url = window.location.href;
            $scope.hist = getParameterByName("hist", url);
            if (!isEmpty($scope.hist)) {
                $scope.hist_aval = true;
                $scope.hist = "#/" + $scope.hist;
                console.log($scope.hist);
            }
            console.log($rootScope.onboard_context);
            if ($rootScope.onboard_context == "verify") {
                $scope.getMerch_id();
                $scope.showSaveButton = false;
                console.log("merchant form id is::" + $rootScope.merchant_form_id);
                console.log("charges form id is::" + $rootScope.form_id_to_load);
                console.log("merchant action is::" + $rootScope.merchant_action);
                console.log("merchant mod count is:" + $rootScope.merchant_mod_count);

                $scope.header_text = "Form Verification";
                $scope.showFeeSetupDiv = false;
                $scope.updateFlag = false;
                $scope.showVerifyButton = true;
                $scope.showFundSources = true;
                $scope.charge_tab = true;
                $scope.header_text = "Form Verification";
                $scope.loadOldForm($rootScope.form_id_to_load, 'unsaved');
            } else if ($rootScope.onboard_context == "in_progress") {
                console.log("inside in progress");
                $scope.updateFlag = false;
                $scope.getMerch_id();
                $scope.showVerifyButton = false;
                $scope.showSaveButton = true;
                $scope.loadOldForm($rootScope.form_id_to_load, 'unsaved');
                $scope.showFundSources = true;
                $scope.charge_tab = true;
                $scope.header_text = "Partially Saved";
                $scope.showFeeSetupDiv = true;
            } else if ($rootScope.onboard_context == "in_progress_update") {
                console.log("inside in progress update");
                $scope.updateFlag = true;
                $scope.getMerch_id();
                $scope.showVerifyButton = false;
                $scope.showSaveButton = true;

                $scope.loadOldForm($rootScope.form_id_to_load, 'unsaved');
                $scope.showFundSources = true;
                $scope.charge_tab = true;
                //$scope.header_text = "Partially Saved";
                $scope.showFeeSetupDiv = true;
            } else if ($rootScope.onboard_context == "edit_old") {
                $scope.updateFlag = true;
                $scope.showVerifyButton = false;
                $scope.getMerch_id();
                $scope.showSaveButton = true;

                $scope.showFundSources = true;
                $scope.charge_tab = true;
                $scope.header_text = "Edit Existing One";
                console.log("inside edit chrge");
                $scope.fetchExistingCharge();
                $scope.showFeeSetupDiv = false;
            } else {
                $scope.showVerifyButton = false;
                $scope.updateFlag = false;
                $scope.getMerch_id();
                //$scope.fetchConvFeePolicy();
                $scope.showSaveButton = false;
                $scope.header_text = "Create New Merchant";
                console.log("inside else part of charges");
                $scope.showFeeSetupDiv = true;
            }
        };

        //    $scope.updateFlag=false;
        $scope.binary_semaphore = false;
        $rootScope.payment_types = new Array();
        $scope.calc_type = ["PERCENTAGE", "FIXED", "BOTH"];
        $scope.activemenu = "CC";
        $scope.RANGE_MAX_VALUE = 999999999;
        $scope.showCharges_div = false;
        $scope.dontshowagain = false;
        $scope.hideLoaderInfo = true;
        $scope.trdsetupnotallowed = false;
        $scope.convenience_fee_available = false;
        $scope.err_warn = {
            "err_cnt": 1,
            "warn_cnt": 1
        };
        $scope.charges_data = {
            "AP": {
                "TDR": {}
            },
            "PG": {
                "TDR": {},
                "CONVFEE": {}
            },
            "POS": {
                "TDR": {}
            }
        };
        $scope.main_object = {
            "label": "CHARGES SETUP",
            "instn_id": $rootScope.charges_for_merchant,
            "hasCharges": false,
            "hasKeys": true,
            "keys": $rootScope.payment_types,
            "AA": {
                "label": "DEFAULT RATE",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["AA"],
                "options": [{
                    value: "AA",
                    desc: "DEFAULT RATE"
                }],
                "Selected": {
                    value: "AA",
                    desc: "DEFAULT RATE"
                },
                "AA": {
                    "label": "Default",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "AA",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "AA",
                            desc: "DEFAULT RATE"
                        }
                    }],
                    "hasKeys": false
                }
            },

            "N": {
                "label": "NEFT",
                "hasCharges": false,
                "hasKeys": false,
                "keys": [
                    "N"
                ],
                "N": {
                    "label": "NEFT",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "N",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": 999999999,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        "Selected": {
                            "value": "N",
                            "desc": "NEFT"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "I": {
                "label": "IMPS",
                "hasCharges": false,
                "hasKeys": false,
                "keys": [
                    "I"
                ],
                "I": {
                    "label": "IMPS",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "I",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": 999999999,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        "Selected": {
                            "value": "I",
                            "desc": "IMPS"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "R": {
                "label": "RTGS",
                "hasCharges": false,
                "hasKeys": false,
                "keys": [
                    "R"
                ],
                "R": {
                    "label": "RTGS",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "R",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": 999999999,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        "Selected": {
                            "value": "R",
                            "desc": "RTGS"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "CC": {
                "label": "CREDIT CARD",
                "hasCharges": false,
                "hasKeys": false,
                "keys": ["CC"],
                "CC": {
                    "label": "CC DEFAULT",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "CC",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "CC-AMEX",
                            desc: "CREDIT CARD AMEX"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "DC": {
                "label": "DEBIT CARD",
                "hasCharges": false,
                "hasKeys": false,
                "keys": ["DC"],
                "DC": {
                    "label": "DC DEFAULT",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "DC",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "DC-VISA",
                            desc: "DEBIT CARD VISA"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "NB": {
                "label": "NET BANKING",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["NB"],
                "NB": {
                    "label": "NET BANKING",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "NB",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "NB",
                            desc: "NET BANKING"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "SC": {
                "label": "SI CREDIT CARD",
                "hasCharges": false,
                "hasKeys": false,
                "keys": ["SC"],
                "SC": {
                    "label": "SC DEFAULT",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "SC",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "SC-AMEX",
                            desc: "CREDIT CARD AMEX"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "SD": {
                "label": "SI DEBIT CARD",
                "hasCharges": false,
                "hasKeys": false,
                "keys": ["SD"],
                "SD": {
                    "label": "SD DEFAULT",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "SD",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "SD-VISA",
                            desc: "DEBIT CARD VISA"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "EM": {
                "label": "EMI",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["EM"],
                "EM": {
                    "label": "EM",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "EM",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "EM",
                            desc: "EMI"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "OW": {
                "label": "OTHER WALLET",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["OW"],
                "OW": {
                    "label": "OTHER WALLET",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "OW",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "OW",
                            desc: "OTHER WALLET"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "UP": {
                "label": "UPI",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["UP"],
                "UP": {
                    "label": "UPI",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "UP",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "UP",
                            desc: "UPI"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "VA": {
                "label": "VIRTUAL ACCOUNT",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["VA"],
                "VA": {
                    "label": "VIRTUAL ACC.",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "VA",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "VA",
                            desc: "VIRTUAL ACCOUNT"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "WT": {
                "label": "FONEPAISA WALLET",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["WT"],
                "WT": {
                    "label": "FONEPAISA WALLET",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "WT",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "WT",
                            desc: "FONEPAISA WALLET"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "AM": {
                "label": "DEBIT CARD WITH PIN",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["AM"],
                "AM": {
                    "label": "DEBIT CARD WITH PIN",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "AM",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "AM",
                            desc: "DEBIT CARD WITH PIN"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "CC-DE": {
                "label": "CREDIT CARD",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["CC-DE"],
                "CC-DE": {
                    "label": "CC COMMERCIAL",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "CC-DE",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "CC-PR",
                            desc: "CC PREMIUM"
                        }
                    }],
                    "hasKeys": false
                }
            },
            "CASH-POS": {
                "label": "CASH@POS",
                "hasCharges": true,
                "hasKeys": false,
                "keys": ["CASH-POS"],
                "CASH-POS": {
                    "label": "CASH@POS",
                    "hasCharges": true,
                    "charge": [{
                        "code": "TDR-A315",
                        "calc_src": "CASH-POS",
                        "ver": "001",
                        "srl_num": "001",
                        "range_start_value": 0,
                        "range_end_value": $scope.RANGE_MAX_VALUE,
                        "calc_type": "PERCENTAGE",
                        "pct_value": 0.00,
                        "min_amt": 0,
                        "max_amt": 0,
                        "fix_value": 0.00,
                        "fixed_diff_flag": "F",
                        "mod_count": 1,
                        Selected: {
                            value: "CASH-POS",
                            desc: "CASH@POS"
                        }
                    }],
                    "hasKeys": false
                }
            }
        };

        $scope.saveInitialCharges = function() {
            $scope.initialCharges = angular.copy($scope.main_object);
            console.log("INITIAL CHARGES111:" + JSON.stringify($scope.initialCharges));
        };
        //first function to be called when loading this page
        $scope.saveInitialCharges();
        //data to display on initial charge set up
        $scope.charge_code_json = [{
                "label": "Account Payable",
                "event": "AP",
                "parent": "AP",
                "selected": true,
                "checked": false
            },
            {
                "label": "AP TDR",
                "event": "TDR",
                "parent": "AP",
                "selected": false,
                "checked": false
            },
            {
                "label": "Payment Gateway",
                "event": "PG",
                "parent": "PG",
                "selected": true,
                "checked": false
            },
            {
                "label": "PG TDR",
                "event": "TDR",
                "parent": "PG",
                "selected": false,
                "checked": false
            },
            //  {"label":"PG RTDR","event":"RTDR","parent":"PG","selected": false,"checked":false},
            {
                "label": "PG CONVFEE",
                "event": "CONVFEE",
                "parent": "PG",
                "selected": false,
                "checked": false
            },
            {
                "label": "POS Machine",
                "event": "POS",
                "parent": "POS",
                "selected": true,
                "checked": false
            },
            {
                "label": "POS TDR",
                "event": "TDR",
                "parent": "POS",
                "selected": false,
                "checked": false
            }
        ];


        $scope.main_object.fund_sources = [{
                "label": "DEFAULT RATE",
                "value": "AA",
                "parent": "AA",
                "selected": true
            },
            {
                "label": "NEFT",
                "value": "N",
                "parent": "N",
                "selected": true
            },
            {
                "label": "IMPS",
                "value": "I",
                "parent": "I",
                "selected": true
            },
            {
                "label": "RTGS",
                "value": "R",
                "parent": "R",
                "selected": true
            },
            {
                "label": "CREDIT CARD DEFAULT",
                "value": "CC",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD AMEX",
                "value": "CC-AMEX",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD DINERS",
                "value": "CC-DCLUB",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD JCB",
                "value": "CC-JCB",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD DISCOVER",
                "value": "CC-DISCOVER",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD MAESTRO",
                "value": "CC-MAESTRO",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD VISA",
                "value": "CC-VISA",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD MASTER",
                "value": "CC-MASTER",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "CREDIT CARD INTERNATIONAL",
                "value": "CI",
                "parent": "CC",
                "selected": true
            },
            {
                "label": "DEBIT CARD DEFAULT",
                "value": "DC",
                "parent": "DC",
                "selected": true
            },
            {
                "label": "DEBIT CARD VISA",
                "value": "DC-VISA",
                "parent": "DC",
                "selected": true
            },
            {
                "label": "DEBIT CARD MASTER",
                "value": "DC-MASTER",
                "parent": "DC",
                "selected": true
            },
            {
                "label": "DEBIT CARD RUPAY",
                "value": "DC-RUPAY",
                "parent": "DC",
                "selected": true
            },
            {
                "label": "DEBIT CARD MAESTRO",
                "value": "DC-MAESTRO",
                "parent": "DC",
                "selected": true
            },
            {
                "label": "UPI",
                "value": "UP",
                "parent": "UP",
                "selected": true
            },
            {
                "label": "NET BANKING",
                "value": "NB",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "EMI",
                "value": "EM",
                "parent": "EM",
                "selected": true
            },
            {
                "label": "OTHER WALLET",
                "value": "OW",
                "parent": "OW",
                "selected": true
            },
            /*{"label": "FONEPAISA WALLET", "value": "WT", "parent": "WT", "selected": true},*/
            {
                "label": "VIRTUAL ACCOUNT",
                "value": "VA",
                "parent": "VA",
                "selected": true
            },
            {
                "label": "NB HDFC",
                "value": "NB-HDFC",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB ICICI",
                "value": "NB-ICICI",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB CITI",
                "value": "NB-CITI",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB SBI",
                "value": "NB-SBI",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB AXIS",
                "value": "NB-AXIS",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB STANDARD CHARTERED",
                "value": "NB-SCB",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB YES",
                "value": "NB-YES",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "NB KOTAK MAHINDRA",
                "value": "NB-KOTMB",
                "parent": "NB",
                "selected": true
            },
            {
                "label": "CC COMMERCIAL",
                "value": "CC-DE",
                "parent": "CC-DE",
                "selected": true
            },
            {
                "label": "CC PREMIUM",
                "value": "CC-PR",
                "parent": "CC-DE",
                "selected": true
            },
            {
                "label": "CC SUPER PREMIUM",
                "value": "CC-SP",
                "parent": "CC-DE",
                "selected": true
            },
            {
                "label": "CC INTERNATIONAL",
                "value": "CC-CI",
                "parent": "CC-DE",
                "selected": true
            },
            {
                "label": "CC AMEX",
                "value": "CC-AMEX",
                "parent": "CC-DE",
                "selected": true
            },
            {
                "label": "CASH@POS",
                "value": "CASH-POS",
                "parent": "CASH-POS",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD DEFAULT",
                "value": "SC",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD AMEX",
                "value": "SC-AMEX",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD DINERS",
                "value": "SC-DCLUB",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD JCB",
                "value": "SC-JCB",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD DISCOVER",
                "value": "SC-DISCOVER",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD MAESTRO",
                "value": "SC-MAESTRO",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD VISA",
                "value": "SC-VISA",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD MASTER",
                "value": "SC-MASTER",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI CREDIT CARD INTERNATIONAL",
                "value": "SI",
                "parent": "SC",
                "selected": true
            },
            {
                "label": "SI DEBIT CARD DEFAULT",
                "value": "SD",
                "parent": "SD",
                "selected": true
            },
            {
                "label": "SI DEBIT CARD VISA",
                "value": "SD-VISA",
                "parent": "SD",
                "selected": true
            },
            {
                "label": "SI DEBIT CARD MASTER",
                "value": "SD-MASTER",
                "parent": "SD",
                "selected": true
            },
            {
                "label": "SI DEBIT CARD RUPAY",
                "value": "SD-RUPAY",
                "parent": "SD",
                "selected": true
            },
            {
                "label": "SI DEBIT CARD MAESTRO",
                "value": "SD-MAESTRO",
                "parent": "SD",
                "selected": true
            }
        ];
        $scope.main_object.applPaySources = [{
                "label": "Credit Card",
                "value": "CC",
                "selected": true
            },
            {
                "label": "Debit Card",
                "value": "DC",
                "selected": true
            },
            {
                "label": "Debit Card with Pin",
                "value": "AM",
                "selected": true
            },
            {
                "label": "UPI",
                "value": "UP",
                "selected": true
            },
            {
                "label": "Net Banking",
                "value": "NB",
                "selected": true
            },
            {
                "label": "EMI",
                "value": "EM",
                "selected": true
            },
            {
                "label": "Other Wallet",
                "value": "OW",
                "selected": true
            },
            {
                "label": "Virtual Account",
                "value": "VA",
                "selected": true
            },
            {
                "label": "Credit Card International",
                "value": "CI",
                "selected": true
            },
            {
                "label": "Credit Card Si",
                "value": "SC",
                "selected": true
            },
            {
                "label": "Debit Card Si",
                "value": "SD",
                "selected": true
            },
            {
                "label": "Si International",
                "value": "SI",
                "selected": true
            }
        ];

        $scope.reGenPmtTypesSupp = function() {
            console.log("clled");
            if ($rootScope.onboard_context == "edit_old") {
                console.log("inside edit fund sources");
                return;
            }

            for (var j in $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources) {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].selected = false;
            }
            for (var i in $scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources) {
                if ($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].selected) {
                    for (var j in $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources) {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == $scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].parent || $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == $scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].value) {
                            $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].selected = true;
                        }
                    }
                }
            }
            if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[1].selected) {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[2].selected = true;
            }
        };

        function payTypesSupported(enabled_pmt_types) {
            var payTypes = enabled_pmt_types.split('|');
            for (var j in $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources) {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].selected = false;
            }
            for (i in payTypes) {
                for (var j in $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources) {
                    if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == payTypes[i]) {
                        $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].selected = true;
                    }
                }
            }
        };
        $scope.criteria = function(src) {
            if ((src.value == src.parent && (src.value != 'CC-DE' && src.value != 'CASH-POS')))
                return true;
            else
                return false;
        };
        $scope.checkClicked = function(source) {
            console.log("clicked");
            var val = source.value;
            if (val == 'CC' || val == 'DC' || val == 'NB' || val == 'SC' || val == 'SD') {
                $scope.tmpArray = [];
                for (var i in $scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources) {
                    if (val == 'CC') {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].parent == val)
                            $scope.tmpArray.push($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i]);
                    } else if (val == 'DC') {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].parent == val) {
                            $scope.tmpArray.push($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i]);
                        }
                    } else if (val == 'NB') {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].parent == val)
                            $scope.tmpArray.push($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i]);
                    } else if (val == 'SC') {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].parent == val)
                            $scope.tmpArray.push($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i]);
                    } else if (val == 'SD') {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i].parent == val)
                            $scope.tmpArray.push($scope.charges_data[$scope.current_parent][$scope.current_child].fund_sources[i]);
                    }

                }
                $("#chargesCheckBox").modal("show");
            }
        };
        $scope.selectAllFunction = function(tmpArray) {
            console.log("array is:" + JSON.stringify(tmpArray));
            for (var i in tmpArray) {
                tmpArray[i].selected = true;
            }
            //making selection true after selecting all
            if ($rootScope.onboard_context == "edit_old") {
                console.log("inside select all");
                return;
            }
            for (var i in $scope.tmpArray) {
                if ($scope.tmpArray[i].selected) {
                    for (var j in $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources) {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == $scope.tmpArray[i].parent || $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == $scope.tmpArray[i].value) {
                            $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].selected = true;
                        }
                    }
                }
            }
            if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[1].selected) {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[2].selected = true;
            } else {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[2].selected = false;
            }
            console.log("Allowed payment types(select all)" + JSON.stringify($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources));
        };
        $scope.deSelectAllFunction = function(tmpArray) {
            console.log("array in deselect is:" + JSON.stringify(tmpArray));
            for (var i in tmpArray) {
                tmpArray[i].selected = false;
            }
            if ($rootScope.onboard_context == "edit_old") {
                console.log("inside de select all");
                return;
            }
            //making selection false after de-selecting
            for (var i in $scope.tmpArray) {
                console.log("temp:" + $scope.tmpArray[i].selected);
                if (!$scope.tmpArray[i].selected) {
                    console.log("inside 1st loop");
                    for (var j in $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources) {
                        if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == $scope.tmpArray[i].parent || $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].value == $scope.tmpArray[i].value) {
                            console.log("here inside deselect");
                            $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[j].selected = false;
                        }
                    }
                }
            }
            if ($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[1].selected) {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[2].selected = true;
            } else {
                $scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources[2].selected = false;
            }
            console.log("Allowed payment types(Remove all)" + JSON.stringify($scope.charges_data[$scope.current_parent][$scope.current_child].applPaySources));
        };
        $scope.main_object.conv_fee_policy = {
            "Options": [{
                Name: "Merchant",
                ID: "M",
                Label: "TDR"
            }, {
                Name: "Consumer",
                ID: "C",
                Label: "CONVENIENCE FEE"
            }],
            "SelectedOption": {
                Name: "Merchant",
                ID: "M",
                Label: "TDR"
            }
        };

        $scope.main_object.leftPanelVisited = {
            "AA": {
                "visited": false
            },
            "I": {
                "visited": false
            },
            "R": {
                "visited": false
            },
            "EM": {
                "visited": false
            },
            "N": {
                "visited": false
            },
            "CC": {
                "visited": false
            },
            "DC": {
                "visited": false
            },
            "NB": {
                "visited": false
            },
            "OW": {
                "visited": false
            },
            "UP": {
                "visited": false
            },
            "VA": {
                "visited": false
            },
            "WT": {
                "visited": false
            },
            "CC-DE": {
                "visited": false
            },
            "CASH-POS": {
                "visited": false
            },
            "SC": {
                "visited": false
            },
            "SD": {
                "visited": false
            }
        };

        $scope.randomId = function() {
            var chars = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'];
            var x = "";
            for (var i = 0; i < 8; i++) {
                x = x + chars[Math.floor(Math.random() * (34)) + 1];
            }
            return x;
        };

        $scope.saveForm = function() {
            //  $scope.err_warn = $scope.validateCharges();
            $scope.err_warn = $scope.validateChargesFinal();
            if ($scope.err_warn.err_cnt > 1 || $scope.err_warn.warn_cnt > 1) {
                return;
            } else {
                $scope.saveFormWithWarning();
            }
        };

        $scope.saveFormWithWarning = function() {
            $scope.form_invalid = false;
            if ($scope.form_invalid == true) {
                return false;
            } else {
                $scope.saved_flag = true;
                $scope.verify_flag = false;
                $scope.saveThisForm();
            }
        };

        $scope.saveFormWrapper = function() {
            //console.log("charges data in save:"+JSON.stringify($scope.charges_data));
            var err = "You have not visited";
            var err_cnt = 0;
            for (var index in $scope.main_object.keys) {
                var key = $scope.main_object.keys[index];
                if ($scope.main_object.leftPanelVisited[key].visited == false) {
                    err_cnt = err_cnt + 1;
                    err += " \"" + $scope.main_object[key].label + "\"";
                }
            }
            $scope.errorMsg = err + " section(s) do you want to continue?";
            err_cnt = 0; //comment this line when this validation block is actually needed (e.g. in case 0% pct_val is allowed)
            if (err_cnt > 0) {
                $("#alertBox").modal("show");
            } else {
                $scope.saveForm();
                $scope.errorMsg = "";
            }
        };

        $scope.loadThisSection = function(main_object, key) {
            /*console.log("current parent:"+$scope.current_parent);
            console.log("current child:"+$scope.current_child); */

            $scope.charges_data[$scope.current_parent][$scope.current_child].leftPanelVisited[key].visited = true;
            $scope.activemenu = key;
            $(".rwd-table").stop(true, true).fadeOut();
            $(".rwd-table").stop(true, true).fadeIn();
            $scope.table_data = main_object[key][main_object[key].keys[0]].charge;
            for (var index in $scope.table_data) {
                //$scope.table_data[index].Selected = main_object[key].Selected;
                $scope.table_data[index].options = main_object[key].options;
                t = $scope.randomId();
                $scope.table_data[index].id = t;
            }
            if ($scope.table_data.length == 1) {
                $scope.table_data[0].disable_slab = false;
            }
            console.log("table d:" + JSON.stringify($scope.table_data));
        };
        $scope.removeRow = function(index) {
            $scope.rowToRemoveIndex = index;
            console.log("min_range::" + $scope.table_data[index].range_start_value);
            var min_range = $scope.table_data[index].range_start_value;
            if (min_range == 0) {
                console.log("Not allowed to be deleted");
                $scope.alertBoxError = "Not Allowed To Delete";
                $("#alertBox1").modal("show");
            } else {
                if ($scope.dontshowagain == true) {
                    $scope.removeRowConfirmation();
                } else {
                    $('#delAlertBox').modal({
                        backdrop: 'static',
                        keyboard: false
                    });
                }
            }
        };
        $scope.removeRowConfirmation = function() {
            $scope.table_data.splice($scope.rowToRemoveIndex, 1);
            if ($scope.rowToRemoveIndex == 1) {
                $scope.table_data[0].range_end_value = $scope.RANGE_MAX_VALUE;
            }
        };

        $scope.nextSerialNumber = function(num) {
            var x = parseInt(num);
            x = x + 1;
            return (x <= 9 ? "00" + x : "0" + x);
        };

        $scope.calcSourceChanged = function(index) {
            var already_selected = $scope.findAlreadySelected($scope.table_data, 0, $scope.table_data.length - 2);
            if (already_selected[$scope.table_data[index].Selected.value] == true) {
                var available = false;
                for (var i in $scope.table_data[index].options) {
                    var option = $scope.table_data[index].options[i];
                    if (already_selected[option.value] != true) {
                        $scope.alertBoxError = "You can't select this option. Range already exhausted.";
                        $("#alertBox1").modal("show");
                        available = true;
                        $scope.table_data[index].Selected = option;
                        break;
                    }
                }
            }
        };

        $scope.findAlreadySelected = function(table_data, start, end) {
            var x = {};
            for (var i = start; i <= end; i++) {
                x[table_data[i].Selected.value] = true;
            }
            return x;
        };

        $scope.addNewRow = function(index) {
            var en = $scope.table_data[index].range_end_value,
                st = $scope.table_data[index].range_start_value;
            if (en == undefined || st == undefined || (en < st)) {
                return;
            }
            var x = angular.copy($scope.table_data[index]);
            var tableData = angular.copy($scope.table_data);
            //console.log("data:"+JSON.stringify($scope.table_data));
            t = $scope.randomId();
            x.id = t;
            if ($scope.table_data[index].range_end_value >= $scope.RANGE_MAX_VALUE) {
                var already_selected = $scope.findAlreadySelected($scope.table_data, 0, $scope.table_data.length - 1),
                    options_exhausted = true;
                for (var i in $scope.table_data[index].options) {
                    var option = $scope.table_data[index].options[i];
                    if (already_selected[option.value] != true) {
                        options_exhausted = false;
                        x.Selected = option;
                        break;
                    }
                }
                if (options_exhausted === true) {
                    $scope.alertBoxError = "No more options available to be added ";
                    $("#alertBox1").modal("show");
                    return;
                }
                x.range_start_value = 0;
                x.range_end_value = $scope.RANGE_MAX_VALUE;
                x.srl_num = "001";
                x.disable_slab = false;
            } else {
                console.log("insi else part");
                x.disable_slab = true;
                x.srl_num = $scope.nextSerialNumber($scope.table_data[index].srl_num);
                x.range_start_value = $scope.table_data[index].range_end_value;
                x.range_end_value = $scope.RANGE_MAX_VALUE;
                var y = angular.copy(x);
                var isDuplicate = $scope.checkDuplicateObject(tableData, y);
                console.log("flag:" + isDuplicate);
                if (isDuplicate == true) {
                    $scope.alertBoxError = "Data Already Available";
                    $("#alertBox1").modal("show");
                    return;
                }
            }
            $scope.table_data.push(x);
        };

        $scope.checkDuplicateObject = function(tableData, singleObject) {
            //var calcSrc= singleObject.calc_src;
            var calcSrc = singleObject.Selected.value;
            var startRange = singleObject.range_start_value;
            var endRange = singleObject.range_end_value;

            for (var i = 0; i < tableData.length; i++) {
                //  if( (tableData[i].calc_src == calcSrc) && (tableData[i].range_start_value == startRange)   ){
                if ((tableData[i].Selected.value == calcSrc) && (tableData[i].range_start_value == startRange)) {
                    console.log("inside if");
                    return true;
                }

            }

        };

        $scope.validateChargesFinal = function() {
            console.log("called final");
            var par = "";
            var child = "";
            var finalError = "";
            var error = "",
                err_cnt = 1,
                warn = "",
                warn_cnt = 1;
            for (var ii in $scope.charges_data) {
                for (var jj in $scope.charges_data[ii]) {
                    for (var kk in $scope.charge_code_json) {
                        if ($scope.charge_code_json[kk].parent == ii && $scope.charge_code_json[kk].event == jj && $scope.charge_code_json[kk].selected == true) {
                            par = ii;
                            child = jj;
                            console.log("par:" + par);
                            console.log("child:" + child);

                            error = error + par + "-" + child + " Errors:" + "\n\n";
                            warn = warn + par + "-" + child + " Warnings:" + "\n\n";
                            console.log("error here:" + error);
                            var unusedChargesArray = $scope.checkEditChargestmp(par, child);
                            if (unusedChargesArray.length > 0) {
                                err_cnt++;
                                error = error + "Please setup charges for  ";
                                for (var i in unusedChargesArray) {
                                    for (var j in $scope.charges_data[par][child].fund_sources) {
                                        if ($scope.charges_data[par][child].fund_sources[j].value == unusedChargesArray[i])
                                            error = error + $scope.charges_data[par][child].fund_sources[j].label + "  ,";
                                    }
                                }
                                error = error + "\n";
                            }
                            if (par == 'PG' && child == 'CONVFEE') {
                                if ($scope.charges_data[par][child].apply_conv_fee == false) {
                                    err_cnt++;
                                    error = error + "Please select apply conv fee flag for PG-CONVFEE\n";
                                }
                            }
                            var table_data = $scope.createTableDataForValidationtmp(par, child);
                            console.log("TB data:" + JSON.stringify(table_data));
                            table_data.sort(function(a, b) {
                                return parseFloat(a.srl_num) - parseFloat(b.srl_num);
                            });
                            for (var index in table_data) {}
                            table_data.sort(function(a, b) {
                                var temp = a.Selected.value.localeCompare(b.Selected.value);
                                return temp;
                            });
                            for (var index in table_data) {}
                            var i = 0,
                                j = 0,
                                len = table_data.length;
                            while (i < len) {
                                if (table_data[j].calc_type == "PERCENTAGE") {
                                    if (table_data[j].pct_value == undefined) {
                                        error += err_cnt + ". Percentage value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is undefined.\n";
                                        err_cnt++;
                                    } else if (table_data[j].pct_value === "" || table_data[j].pct_value < 0 || (table_data[j].calc_src == 'AA' && table_data[j].pct_value == 0)) {
                                        error += err_cnt + ". Percentage value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " must be greater than zero.\n";
                                        err_cnt++;
                                    } else if (table_data[j].pct_value == 0) {
                                        warn += warn_cnt + ". Percentage value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is zero.Do you really want to put value as 0?\n";
                                        warn_cnt++;
                                    }
                                } else if (table_data[j].calc_type == "FIXED") {
                                    console.log("inside Fixed");
                                    if (table_data[j].fix_value == undefined) {
                                        error += err_cnt + ". Fixed charge value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is undefined.\n";
                                        err_cnt++;
                                    } else if (table_data[j].fix_value === "" || table_data[j].fix_value < 0 || (table_data[j].calc_src == 'AA' && table_data[j].fix_value == 0)) {
                                        error += err_cnt + ". Fixed charge value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " must be greater than zero.\n";
                                        err_cnt++;
                                    } else if (table_data[j].fix_value == 0) {
                                        warn += warn_cnt + ". Fixed charge value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is zero.Do you really want to put value as 0?\n";
                                        warn_cnt++;
                                    }
                                } else {
                                    console.log("inside else");
                                    if (table_data[j].pct_value == undefined) {
                                        error += err_cnt + ". Percentage value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is undefined.\n";
                                        err_cnt++;
                                    } else if (table_data[j].pct_value === "" || table_data[j].pct_value < 0 || (table_data[j].calc_src == 'AA' && table_data[j].pct_value == 0)) {
                                        error += err_cnt + ". Percentage value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " must be greater than zero.\n";
                                        err_cnt++;
                                    } else if (table_data[j].pct_value == 0) {
                                        warn += warn_cnt + ". Percentage value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is zero.Do you really want to put value as 0?\n";
                                        warn_cnt++;
                                    }
                                    if (table_data[j].fix_value == undefined) {
                                        error += err_cnt + ". Fixed charge value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is undefined.\n";
                                        err_cnt++;
                                    } else if (table_data[j].fix_value === "" || table_data[j].fix_value < 0 || (table_data[j].calc_src == 'AA' && table_data[j].fix_value == 0)) {
                                        error += err_cnt + ". Fixed charge value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " must be greater than zero.\n";
                                        err_cnt++;
                                    } else if (table_data[j].fix_value == 0) {
                                        warn += warn_cnt + ". Fixed charge value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is zero.Do you really want to put value as 0?\n";
                                        warn_cnt++;
                                    }
                                }
                                if (table_data[j].min_amt == undefined) {
                                    warn += warn_cnt + ". Minimum chargable amount for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is undefined.\n";
                                    warn_cnt++;
                                }
                                if (table_data[j].max_amt == undefined) {
                                    warn += warn_cnt + ". Maximum chargable amount for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + " is undefined.\n";
                                    warn_cnt++;
                                }
                                if (table_data[j].range_end_value < table_data[j].range_start_value) {
                                    error += err_cnt + ". Range end value is less than start value for " + table_data[j].Selected.desc + " [" + table_data[j].range_start_value + "-" + table_data[j].range_end_value + "] " + "\n";
                                    err_cnt++;
                                }
                                if ((j + 1) < len && table_data[i].Selected.value == table_data[j + 1].Selected.value) {
                                    j++;
                                } else {
                                    var arr = table_data.slice(i, j + 1);
                                    arr.sort(function(a, b) {
                                        return parseFloat(a.srl_num) - parseFloat(b.srl_num);
                                    });
                                    var start = arr[0].range_start_value,
                                        end = arr[0].range_end_value;
                                    for (var k = 0; k < arr.length; k++) {
                                        if ((k == (arr.length - 1)) && (arr[k].range_end_value != $scope.RANGE_MAX_VALUE)) {
                                            error += err_cnt + ". End value of " + arr[k].Selected.desc + " is not matching with last boundary " + $scope.RANGE_MAX_VALUE + "\n";
                                            err_cnt++;
                                        } else {
                                            if (k > 0 && arr[k].range_start_value != end) {
                                                error += err_cnt + ". Range end value " + end + " of " + arr[k].Selected.desc + " is not matching with range start value " + arr[k].range_start_value + "\n";
                                                err_cnt++;
                                                end = arr[k].range_end_value;
                                            } else {
                                                end = arr[k].range_end_value;
                                            }
                                        }
                                    }
                                    i = j + 1;
                                    j++;
                                }
                            }

                            error = error + "\n\n";
                            warn = warn + "\n\n";




                        }
                    }
                }
            }
            console.log("errCnt" + err_cnt);
            console.log("wrnCnt" + warn_cnt);
            if (err_cnt > 1 || warn_cnt > 1) {
                if (warn_cnt == 1) {
                    $scope.chargesSetupWarn = "Nothing to show."
                } else {
                    $scope.chargesSetupWarn = warn;
                }
                if (err_cnt == 1) {
                    $scope.chargesSetupErr = "No errors found. Please check warning section for more."
                } else {
                    $scope.chargesSetupErr = error;
                }
                $("#chargesSetupValidation").modal("show");
            }

            return {
                "err_cnt": err_cnt,
                "warn_cnt": warn_cnt
            };


        };




        /*    $scope.createTableData = function() {
                $scope.all_table_data = [];
                for(var key in $scope.main_object.keys) {
                    var key_val = $scope.main_object.keys[key];
                    for(var sub_key in $scope.main_object[key_val].keys) {
                        var sub_key_val = $scope.main_object[key_val].keys[sub_key];
                        for(var charge in $scope.main_object[key_val][sub_key_val].charge) {
                            var charge_value = $scope.main_object[key_val][sub_key_val].charge[charge];
                            $scope.all_table_data.push(charge_value);
                        }
                    }
                }
                return $scope.all_table_data;
            }; */

        $scope.createTableDataForValidationtmp = function(par, child) {
            try {
                $scope.all_table_data = [];
                for (var key in $scope.charges_data[par][child].keys) {
                    var key_val = $scope.charges_data[par][child].keys[key];
                    for (var sub_key in $scope.charges_data[par][child][key_val].keys) {
                        var sub_key_val = $scope.charges_data[par][child][key_val].keys[sub_key];
                        for (var charge in $scope.charges_data[par][child][key_val][sub_key_val].charge) {
                            var charge_value = $scope.charges_data[par][child][key_val][sub_key_val].charge[charge];
                            $scope.all_table_data.push(charge_value);
                        }
                    }
                }
                return $scope.all_table_data;
            } catch (e) {
                console.log("error" + e);
            }

        };

        $scope.createTableData = function() {
            try {
                $scope.all_table_data = [];
                for (var key in $scope.charges_data[$scope.current_parent][$scope.current_child].keys) {
                    var key_val = $scope.charges_data[$scope.current_parent][$scope.current_child].keys[key];
                    for (var sub_key in $scope.charges_data[$scope.current_parent][$scope.current_child][key_val].keys) {
                        var sub_key_val = $scope.charges_data[$scope.current_parent][$scope.current_child][key_val].keys[sub_key];
                        for (var charge in $scope.charges_data[$scope.current_parent][$scope.current_child][key_val][sub_key_val].charge) {
                            var charge_value = $scope.charges_data[$scope.current_parent][$scope.current_child][key_val][sub_key_val].charge[charge];
                            $scope.all_table_data.push(charge_value);
                        }
                    }
                }
                return $scope.all_table_data;
            } catch (e) {
                console.log("error" + e);
            }

        };
        $scope.checkEditChargestmp = function(par1, child) {
            console.log("pp:" + par1);
            console.log("cc:" + child);

            $scope.arr = [];
            for (var fundSource in $scope.charges_data[par1][child].fund_sources) {
                var sel = $scope.charges_data[par1][child].fund_sources[fundSource].selected;
                if (sel == true) {
                    var par = $scope.charges_data[par1][child].fund_sources[fundSource].parent;
                    var value = $scope.charges_data[par1][child].fund_sources[fundSource].value;
                    var chrg = $scope.charges_data[par1][child][par][par].charge;
                    var found = false;
                    for (var j = 0; j < chrg.length; j++) {
                        var clc_src = chrg[j].Selected.value;
                        if (value == clc_src) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        $scope.arr.push(value);
                    }
                }
            }
            console.log("array is ::" + JSON.stringify($scope.arr));
            return $scope.arr;
        };


        $scope.showAllCharges = function() {
            $scope.createTableData();
            $("#allCharges").modal("show");
        };

        $scope.getMerch_id = function() {
            console.log("called");
            for (var i in $scope.charges_data) {
                if (i != 'action') {
                    for (var j in $scope.charges_data[i]) {
                        if (!isJsonObjectEmpty($scope.charges_data[i][j])) {
                            $rootScope.charges_for_merchant = $scope.charges_data[i][j].instn_id;
                            break;
                        }
                    }
                }
            }
            console.log("merc_id:" + $rootScope.charges_for_merchant);
        };

        $scope.saveThisForm = function() {
            $scope.getMerch_id();
            console.log("merchant id is :" + $rootScope.charges_for_merchant);
            console.log("form id:" + $scope.form_id);
            if (($rootScope.charges_for_merchant == null || $rootScope.charges_for_merchant == "") && ($scope.form_id == "")) {
                return;
            }
            if (($rootScope.charges_for_merchant != null && $rootScope.charges_for_merchant != "") && ($scope.form_id == "" || $scope.form_id == null)) {
                console.log("inside this1");
                $scope.form_id = "";
                var chars = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'];
                for (var i = 0; i < 10; i++) {
                    $scope.form_id = $scope.form_id + chars[Math.floor(Math.random() * (34)) + 1];
                }
                var d = new Date();
                var n = d.getTime();
                console.log("time type: " + typeof n);
                $scope.upsertForm($scope.form_id, $scope.charges_data, $rootScope.charges_for_merchant, n,
                    $scope.main_object.legal_entity_name, "", "");
            } else if ($scope.form_id != "" && $scope.form_id != null) {
                console.log("inside this2");
                var d = new Date();
                var n = d.getTime();
                $scope.upsertForm($scope.form_id, $scope.charges_data, $rootScope.charges_for_merchant, n,
                    $scope.main_object.legal_entity_name, "", "");
                console.log("saved data for form id: " + $scope.form_id + ", at time: " + new Date());
            }
        };


        $scope.upsertForm = function(form_id, charges_data, instn_id,
            last_edited_at, merchant_name, verified_by, verified_flag) {
            if ($scope.binary_semaphore == true) {
                return;
            }
            var authData = Object.create(null);
            authData.form_id = form_id;
            authData.main_object = JSON.stringify(charges_data);
            authData.created_for = instn_id;
            authData.last_edited_at = last_edited_at;
            authData.mod_count = $scope.mod_count;
            authData.created_for_name = merchant_name;
            authData.form_type = "CHARGES";


            if ($scope.updateFlag == true) {
                authData.action = "update";
            } else {
                authData.action = "insert";
            }
            if ($scope.saved_flag == true) {
                authData.verified_flag = "S";
            } else {
                authData.verified_flag = verified_flag;
            }
            authData.verified_by = verified_by;
            console.log("upsert form data:" + JSON.stringify(authData));
            $timeout(function() {
                $scope.binary_semaphore = true;
            }, 5);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/upsert/form",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.binary_semaphore = false;
                });
                $scope.mod_count = response.data.mod_count;
                $timeout(function() {
                    $scope.show_auto_save = true;
                    if ($scope.saved_flag == true) {
                        $scope.alertBoxError = "Charges have been successfully saved.";
                        if (angular.isDefined($scope.Timer)) {
                            $interval.cancel($scope.Timer);
                        }
                        $("#alertBox1").modal("show");
                        $scope.nav_timeout = $timeout(function() {
                            $("#alertBox1").modal("hide");
                            $timeout(function() {
                                document.location.replace("#/in_progress");
                            }, 1000);
                        }, 5000);
                        return;
                    }
                    if ($scope.verify_flag == true) {
                        $scope.alertBoxError = "Form has been verified and inserted into our database.";
                        $("#alertBox1").modal("show");
                        $scope.nav_timeout = $timeout(function() {
                            $route.reload();
                        }, 5000);
                        return;
                    }
                    $(".auto-saved").animate({
                        opacity: 1,
                    }, 500, function() {
                        $timeout(function() {
                            $(".auto-saved").animate({
                                opacity: 0,
                            }, 2000, function() {});
                            $scope.main_object.disableGenMerchId = true;
                        }, 3000);
                    });
                });
            }, function myError(response) {
                $timeout(function() {
                    $scope.binary_semaphore = false;
                });
            });
        };
        $scope.$on('$destroy', function() {
            if (angular.isDefined($scope.Timer)) {
                $interval.cancel($scope.Timer);
            }
            $timeout.cancel($scope.nav_timeout);
        });

        $scope.verifyCharges = function() {
            $scope.verify_flag = true;
            $scope.saved_flag = false;
            $scope.saveDataToServer();
        };

        $scope.saveDataToServer = function() {
            $scope.form_action = "verify";
            $scope.err_warn = $scope.validateChargesFinal();
            //console.log(JSON.stringify($scope.err_warn));
            if ($scope.err_warn.err_cnt > 1 || $scope.err_warn.warn_cnt > 1) {
                return;
            } else {
                $scope.submitVerifiedCharges();
            }
            //$scope.validateForm(true);
        };

        $scope.submitVerifiedCharges = function() {
            var authData = Object.create(null);
            console.log("operation_c::\n" + $scope.charges_action);
            //authData.main_object_c = $scope.main_object;
            authData.main_object_c = $scope.charges_data;
            authData.main_object = $rootScope.main_object_merchant;
            authData.form_id_c = $scope.form_id;
            authData.form_id = $rootScope.merchant_form_id;
            authData.mod_count = $rootScope.merchant_mod_count;
            authData.form_type = "REGULAR";
            //authData.operation_c   = $scope.main_object.action;
            authData.operation_c = $scope.charges_action;
            authData.operation = $rootScope.merchant_action;
            console.log("setup charges data is:\n" + JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            if ($rootScope.main_object_merchant == undefined)
                $scope.loader_info = "Verifying Charges";
            else
                $scope.loader_info = " Verifying Merchant and Charges...";

            $http({
                method: "POST",
                url: path + "/create/merchant",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("success data:" + JSON.stringify(response.data));
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                if (response.data.respCode == "0000") {
                    if (response.data.main_object == null) {
                        $scope.alertBoxError = "Charges Have Been Verified";
                        $("#alertBox1").modal("show");
                        $scope.nav_timeout = $timeout(function() {
                            $("#alertBox1").modal("hide");
                            $timeout(function() {
                                document.location.replace("#/verify");
                            }, 1000);
                        }, 3000);
                    } else {
                        $('#merchanCreatedModal').modal({
                            backdrop: 'static',
                            keyboard: false
                        });
                        var s = "";
                        if (response.data.success_data != null) {
                            for (var i = 0; i < response.data.success_data.length; i++) {
                                s += response.data.success_data[i] + "<br>\n";
                            }
                        }
                        $scope.getMerch_id();
                        $("#download_success_data").attr("href", 'data:application/octet-stream;charset=utf-8;base64,' + window.btoa(s.replace(/\n/g, '\r\n')).replace(/<br>/g, ''));
                        $("#download_success_data").attr("download", $rootScope.charges_for_merchant + ".txt");
                        $("#success_data").html(s);
                        $("#merchanCreatedModal").show();
                        if (response.data.errors != null && response.data.errors.length > 0) {
                            $timeout(function() {
                                $scope.errorsinmerchant = true;
                            });
                        } else {
                            $timeout(function() {
                                $scope.errorsinmerchant = false;
                            });
                        }
                    }

                } else {
                    $scope.alertBoxError = response.data.respMsg;
                    $("#alertBox1").modal("show");
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                $scope.alertBoxError = "Internal server error!<br> Please try after sometime.";
                $("#alertBox").modal("show");
            });
        };

        $scope.hideMerchantCreateModal = function() {
            $("#download_success_data")[0].click();
            $timeout(function() {
                $scope.hideLoaderInfo = true;
            }, 1000);
            $scope.goToVerifyPage();
        };
        $scope.goToVerifyPage = function() {
            $('#merchanCreatedModal').modal("hide");
            $timeout(function() {
                document.location.replace("#/verify");
            }, 200);
        };
        $scope.goToVerifyList = function() {
            $('#alertBox3').modal("hide");
            $timeout(function() {
                document.location.replace("#/verify");
            }, 200);
        };
        $scope.showPGProducts = false;
        $scope.ShowchargesEvents = function(event, selectedFlag, parent) {
            console.log("charge code json" + JSON.stringify($scope.charge_code_json));
            console.log("charge event is:" + event + " " + selectedFlag + " " + parent);
           

        };
       
        $scope.chargesHeadingFlag = false;
        $scope.charge_sub_tab = false;
        $scope.charge_tab = false;
        $scope.setup_charge_for_event = false;

        $scope.previous_event_child = "";
        $scope.previous_event_parent = "";
        $scope.tmpObject = Object.create(null);

        $scope.setupForEvent = function(current_parent, current_child) {

            console.log("sub tab clicked");
            $scope.setup_charge_for_event = true;
            $scope.enter_data = true;
            $scope.previous_event_child = $scope.current_child;
            $scope.previous_event_parent = $scope.current_parent;
            console.log("previous parent:" + $scope.previous_event_parent);
            console.log("previous child:" + $scope.previous_event_child);

            $scope.current_child = current_child;
            $scope.current_parent = current_parent;

            console.log("parent:" + $scope.current_parent);
            console.log("child:" + $scope.current_child);
            $scope.setFundSourcesForProduct(current_parent, current_child);
        };

        $scope.show_sub_tab = function(events) {
            console.log("main tab clicked");
            console.log("event::" + events);
            console.log("show_sub_tab" + JSON.stringify($scope.charge_code_json));
            $scope.setup_charge_for_event = false;
            $scope.charge_sub_tab = true;
            $scope.enter_data = true;
            for (var i in $scope.charge_code_json) {
                if ($scope.charge_code_json[i].event == $scope.charge_code_json[i].parent && $scope.charge_code_json[i].event == events) {
                    $scope.charge_code_json[i].checked = true;
                } else {
                    $scope.charge_code_json[i].checked = false;
                }
            }

        };

        $scope.setFundSourcesForProduct = function(product, events) {
            var x = product + "-" + events;
            console.log("product-event:" + x);
            switch (x) {
                case "PG-TDR":
                    for (var i in $scope.charges_data[product][events].fund_sources) {
                        var pp = $scope.charges_data[product][events].fund_sources[i].parent;
                        if (pp == 'CC-DE' || pp == 'CASH-POS' || pp == 'N' || pp == 'I' || pp == 'R') {
                            $scope.charges_data[product][events].fund_sources[i].selected = false;
                        }
                    }
                    break;
                case "PG-CONVFEE":
                    for (var i in $scope.charges_data[product][events].fund_sources) {
                        var pp = $scope.charges_data[product][events].fund_sources[i].parent;
                        if (pp == 'CC-DE' || pp == 'CASH-POS' || pp == 'N' || pp == 'I' || pp == 'R') {
                            $scope.charges_data[product][events].fund_sources[i].selected = false;
                        }
                    }
                    break;
                case "AP-TDR":
                    $scope.showCharges_div = false;
                    $scope.enter_data = false;
                    $scope.showFundSources = true;
                    for (var i in $scope.charges_data[product][events].fund_sources) {
                        var pp = $scope.charges_data[product][events].fund_sources[i].parent;
                        if (pp != 'AA' && pp != 'N' && pp != 'I' && pp != 'R' && pp != 'UP') {
                            $scope.charges_data[product][events].fund_sources[i].selected = false;
                        }
                    }
                    $scope.enableCreateNew(product, events);
                    break;
                case "POS-TDR":
                    $scope.showCharges_div = false;
                    $scope.enter_data = false;
                    $scope.showFundSources = true;
                    for (var i in $scope.charges_data[product][events].fund_sources) {
                        if ($scope.charges_data[product][events].fund_sources[i].parent != 'CC-DE') {
                            $scope.charges_data[product][events].fund_sources[i].selected = false;
                        }
                    }
                    for (var i in $scope.charges_data[product][events].fund_sources) {
                        var pp = $scope.charges_data[product][events].fund_sources[i].parent;
                        if (pp == 'DC' || pp == 'EM' || pp == 'CASH-POS') {
                            $scope.charges_data[product][events].fund_sources[i].selected = true;
                        }
                    }

                    $scope.enableCreateNew(product, events);
                    break;
            }

        }


        $scope.gotoSetupChargesPage = function() {
            $scope.showSaveButton = true;
            $scope.showFundSources = true;
            $scope.charge_tab = true;
            console.log("charge code json" + JSON.stringify($scope.charge_code_json));
            for (var i in $scope.charge_code_json) {
                if ($scope.charge_code_json[i].event != $scope.charge_code_json[i].parent && $scope.charge_code_json[i].selected == true) {
                    $scope.charges_data[$scope.charge_code_json[i].parent][$scope.charge_code_json[i].event] = angular.copy($scope.main_object);
                    $scope.charges_data[$scope.charge_code_json[i].parent][$scope.charge_code_json[i].event].fund_sources = angular.copy($scope.main_object.fund_sources);
                    $scope.charges_data[$scope.charge_code_json[i].parent][$scope.charge_code_json[i].event].applPaySources = angular.copy($scope.main_object.applPaySources);
                    if ($scope.charge_code_json[i].event == 'CONVFEE') {
                        $scope.charges_data[$scope.charge_code_json[i].parent][$scope.charge_code_json[i].event].apply_conv_fee = true;
                    } else {
                        $scope.charges_data[$scope.charge_code_json[i].parent][$scope.charge_code_json[i].event].apply_conv_fee = false;
                    }
                }

            }

        };

        $scope.enableCreateNew = function(product, events) {
            var x = product + "-" + events;
            switch (x) {
                case "PG-TDR":
                    console.log("got :" + product + " " + events);
                    $scope.PG_TDR_CONVFEE_SETUP(product, events);
                    break;
                case "PG-CONVFEE":
                    console.log("got :" + product + " " + events);
                    $scope.PG_TDR_CONVFEE_SETUP(product, events);
                    console.log("conv fee applied");
                    break;
                case "AP-TDR":
                    console.log("got :" + product);
                    $scope.PG_TDR_CONVFEE_SETUP(product, events);
                    break;
                case "POS-TDR":
                    console.log("got :" + product);
                    $scope.PG_TDR_CONVFEE_SETUP(product, events);
                    break;
                case 1:
                    $scope.showFundSources = true;
                    $scope.charge_tab = true;
                    break;
                case 2:
                    break;
            }

        };

        $scope.PG_TDR_CONVFEE_SETUP = function(product, events) {
            console.log("product:" + product + " event:" + events);
            $scope.charges_data[product][events].keys = [];
            var keys = {};

            console.log("ch data1:" + JSON.stringify($scope.charges_data[product][events])); //ap and event tdr

            // first delete deselected fund sources then insert selected one
            for (var index in $scope.charges_data[product][events].fund_sources) {
                var chargeArray = [];
                if ($scope.charges_data[product][events].fund_sources[index].selected == false) {
                    var par1 = $scope.charges_data[product][events].fund_sources[index].parent;
                    var val1 = $scope.charges_data[product][events].fund_sources[index].value;
                    chargeArray = $scope.charges_data[product][events][par1][par1].charge;
                 //   console.log("charges array" + JSON.stringify(chargeArray));

                    if (chargeArray.length > 0) {
                        for (var i = 0; i < chargeArray.length; ++i) {
                            if (chargeArray[i].Selected.value == val1) {
                                console.log("to be deleted object:" + i + ":" + JSON.stringify(chargeArray[i]));
                                var removed = chargeArray.splice(i, 1);
                                --i;
                            }
                        }
                    }
                }
            }
            //console.log("ch data after deletion:" + JSON.stringify($scope.charges_data[product][events]));
            for (var index in $scope.charges_data[product][events].fund_sources) {
                var par = $scope.charges_data[product][events].fund_sources[index].parent;
                if ($scope.charges_data[product][events].fund_sources[index].selected == true && keys[par] == null) {
                    $scope.charges_data[product][events]["keys"].push(par);
                    $scope.charges_data[product][events][par].options = [];
                    keys[par] = "v";
                    //console.log("keys:" + JSON.stringify($scope.charges_data[product][events]));

                }
                //console.log("object data:"+JSON.stringify($scope.charges_data[product][events][par][par].charge));
                if ($scope.charges_data[product][events].fund_sources[index].selected == true) {
                    console.log("flag::" + $scope.charges_data[product][events].fund_sources[index].selected + ":" + $scope.charges_data[product][events].fund_sources[index].value);
                    $scope.charges_data[product][events][par].options.push({
                        value: $scope.charges_data[product][events].fund_sources[index].value,
                        desc: $scope.charges_data[product][events].fund_sources[index].label
                    });
                    if ($scope.charges_data[product][events][par][par].charge.length == 0) {
                        $scope.charges_data[product][events][par][par].charge.push($scope.initialCharges[par][par].charge[0]);
                    }
                }
            }

            for (var index in $scope.charges_data[product][events].keys) {
                var key = $scope.charges_data[product][events].keys[index];
                $scope.charges_data[product][events][key].Selected = $scope.charges_data[product][events][key].options[0];
            }

            var defaultSelected = $scope.charges_data[product][events].keys[0];
            $scope.table_data = $scope.charges_data[product][events][defaultSelected][defaultSelected].charge;
            $scope.table_data[0].options = $scope.charges_data[product][events][defaultSelected].options;
            $scope.table_data[0].Selected = $scope.charges_data[product][events][defaultSelected].Selected;
            var t = $scope.randomId();
            $scope.table_data[0].id = t;
            $scope.activemenu = defaultSelected;
            $scope.charges_data[product][events].leftPanelVisited[defaultSelected].visited = true;
            //$scope.loadThisSection($scope.main_object.defaultSelected);
            if ($rootScope.onboard_context == "edit_old") {
                //loading in case of more than one data in data table
                $scope.loadThisSection($scope.charges_data[product][events], defaultSelected);
            }
            if (angular.isDefined($scope.Timer)) {
                $interval.cancel($scope.Timer);
            }
            $scope.Timer = $interval(function() {
                //Display the current time.
                $scope.Message = "Timer Ticked. ";
                $scope.saved_flag = false;
                $scope.verify_flag = false;
                $scope.saveThisForm();
            }, 60000);
            //console.log("ch data to be displayed:" + JSON.stringify($scope.charges_data[product][events]));

            $scope.showCharges_div = false;
            $scope.enter_data = false;
            $scope.showFundSources = true;
        };

        $scope.navigateToInProgress = function() {
            $('#alertBox2').modal("hide");
            $timeout(function() {
                document.location.replace("#/in_progress");
            }, 1000);
        };

        $scope.fetchConvFeePolicy = function() {
            console.log("also");
            if ($rootScope.charges_for_merchant == "" || $rootScope.charges_for_merchant == null) {
                console.log("this block");
                $scope.navigateToInProgress();
            }
            console.log("called2");
            var authData = new Object();
            authData.merchantId = $rootScope.charges_for_merchant;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching List...";
            $http({
                method: "POST",
                url: path + "/fetch/conv_fee_policy",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                    if (($rootScope.apply_conv_fee == "" || $rootScope.apply_conv_fee == null) || ($rootScope.conv_fee_policy == "" || $rootScope.conv_fee_policy == null)) {
                    } else {
                        $scope.convenience_fee_available = true;
                    }
                    if ($rootScope.apply_conv_fee == 'Y') {
                        $scope.main_object.apply_conv_fee = true;
                    } else {
                        $scope.main_object.apply_conv_fee = false;
                    }
                    if ($rootScope.conv_fee_policy == 'C') {
                        $scope.main_object.conv_fee_policy.SelectedOption = {
                            Name: "Consumer",
                            ID: "C",
                            Label: "CONVENIENCE FEE"
                        };
                    } else {
                        $scope.main_object.conv_fee_policy.SelectedOption = {
                            Name: "Merchant",
                            ID: "M",
                            Label: "TDR"
                        };
                    }
                }, 500);
                $scope.loading = false;
                if (response.data.respCode == "0000") {

                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
            });
        };

        $scope.submitUseExisting = function() {
            var authData = new Object();
            authData.chargeCode = $scope.main_object.existingChargesModel.split(",")[0];
            authData.merchantId = $scope.main_object.instn_id;
            authData.applyConvFee = $scope.main_object.apply_conv_fee;
            authData.searchType = $scope.main_object.conv_fee_policy.SelectedOption.ID;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching List...";
            $http({
                method: "POST",
                url: path + "/apply/existing/charge_code",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
                $scope.loading = false;
                if (response.data.respCode == "0000") {
                    $scope.alertBoxError = response.data.respMsg;
                    $("#alertBox1").modal("show");
                    $scope.nav_timeout = $timeout(function() {
                        $("#alertBox1").modal("hide");
                        $timeout(function() {
                            document.location.replace("#/in_progress_c");
                        }, 500);
                    }, 5000);
                } else {
                    $scope.alertBoxError = response.data.respMsg;
                    $("#alertBox1").modal("show");
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
            });
        };

        $scope.useExisting = function() {
            $scope.charges_data[$scope.current_parent][$scope.current_child].existingChargesModel = $("#existingCharges").val();
            if ($scope.charges_data[$scope.current_parent][$scope.current_child].existingChargesModel == "" || $scope.charges_data[$scope.current_parent][$scope.current_child].existingChargesModel == null) {
                $scope.alertBoxError = "Please type something then re-submit.";
                $("#alertBox1").modal("show");
            } else {
                if ($scope.charges_data[$scope.current_parent][$scope.current_child].existingChargesModel.indexOf(',') === -1) {
                    $scope.alertBoxError = "Please select from searchable dropdown only.";
                    $("#alertBox1").modal("show");
                } else {
                    $scope.errorMsg = "Do you really want to use " + $scope.charges_data[$scope.current_parent][$scope.current_child].SelectedOption.Label + " \"";
                    $scope.errorMsg += $scope.charges_data[$scope.current_parent][$scope.current_child].existingChargesModel.split(",")[0] + "\"";
                    $scope.errorMsg += " for merchant " + $scope.charges_data[$scope.current_parent][$scope.current_child].instn_id + "?";
                    $("#useExistingCharges").modal("show");
                }
            }
        };

        $scope.existingCharges = function() {
            if ($scope.main_object.existingChargesModel == "" || $scope.main_object.existingChargesModel == null) {
                return;
            }
            var authData = new Object();
            authData.merchantName = $scope.main_object.existingChargesModel.toUpperCase();
            authData.searchType = "I";
            var arr = window.location.pathname.split('/');
            //console.log(authData.toString());
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching List...";
            $http({
                method: "POST",
                url: path + "/existing/charge/ids",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
                $scope.loading = false;
                if (response.data.respCode == "0000") {
                    $timeout(function() {
                        var x = [];
                        if (response.data.respCode != null) {
                            if ($scope.main_object.apply_conv_fee) {
                                for (var index in response.data.id_and_name) {
                                    if (response.data.id_and_name[index].includes("CONV")) {
                                        x.push(response.data.id_and_name[index]);
                                    }
                                }
                            } else {
                                for (var index in response.data.id_and_name) {
                                    if (response.data.id_and_name[index].includes("TDR")) {
                                        x.push(response.data.id_and_name[index]);
                                    }
                                }
                            }
                        }

                        $("#existingCharges").autocomplete({
                            source: x
                        });

                    });
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
            });

        };
        $scope.jsonArrayToString = function(str) {
            var jobj = JSON.parse(str);
            var output = "";
            for (var i = 0; i < jobj.length; i++) {
                output += String.fromCharCode(jobj[i]);
            }
            return output;
        };

        function isJsonObjectEmpty(obj) {
            for (var key in obj) {
                if (obj.hasOwnProperty(key))
                    return false;
            }
            return true;
        }
        $scope.loadOldForm = function(id, listType) {
            var authData = Object.create(null);
            authData.form_id = id;
            authData.type = "load_one";
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching Form Data";
            $http({
                method: "POST",
                url: path + "/load/form_ids",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {}, 1000);
                $scope.hideLoaderInfo = true;
                console.log("dd:" + JSON.stringify(response.data));
                $scope.form_id = response.data.form_id;
                $scope.mod_count = response.data.mod_count;
                $scope.main_object.last_edited_at = new Date();
                // $scope.main_object.action = response.data.operation;
                $scope.charges_action = response.data.operation;
                $scope.charges_data = JSON.parse($scope.jsonArrayToString(response.data.main_object));
                console.log("data here is:" + JSON.stringify($scope.charges_data));
                $scope.getMerch_id();
                $scope.selectedProducts = [];
                //selecting list of products and events
                for (var i in $scope.charges_data) {
                    for (var j in $scope.charges_data[i]) {
                        if (!isJsonObjectEmpty($scope.charges_data[i][j])) {
                            var object = {};
                            object.key = i;
                            object.value = j;
                            $scope.selectedProducts.push(object);
                        }
                    }
                }
                for (var i in $scope.selectedProducts) {
                    var key = $scope.selectedProducts[i].key;
                    var value = $scope.selectedProducts[i].value;
                    for (var j in $scope.charge_code_json) {
                        if (($scope.charge_code_json[j].parent == key && $scope.charge_code_json[j].event == value) && ($scope.charge_code_json[j].parent != $scope.charge_code_json[j].event)) {
                            $scope.charge_code_json[j].selected = true;
                        }
                    }
                }
                if (listType == 'saved') {
                    $scope.main_object.showVerifyButton = true;
                    $scope.showCreateButton = false;
                    if (angular.isDefined($scope.Timer)) {
                        $interval.cancel($scope.Timer);
                    }
                } else if (listType == 'unsaved') {
                    $scope.showCreateButton = true;
                    $scope.main_object.showVerifyButton = false;
                    if (angular.isDefined($scope.Timer)) {
                        $interval.cancel($scope.Timer);
                    }
                    $scope.Timer = $interval(function() {
                        //Display the current time.
                        $scope.Message = "Timer Ticked. ";
                        $scope.saved_flag = false;
                        $scope.verify_flag = false;
                        $scope.saveThisForm();
                    }, 60000);
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
            });
        };

        $scope.goToOnbDash = function() {
            $timeout(function() {
                document.location.replace("#/onboarding_dash");
            }, 500);
        };

        $scope.invertFundSources = function(sources, product, evt) {
            var x = {};
            sources.forEach(function(elem) {
                if (elem.selected == true)
                    x[elem.value] = elem;
            });
            return x;
        };

        $scope.charge_code_conversion_json_in_edit = [{
                "chargeCode": "CASHOUT",
                "product": "AP",
                "event": "TDR"
            },
            {
                "chargeCode": "POSTDR",
                "product": "POS",
                "event": "TDR"
            },
            {
                "chargeCode": "TDR",
                "product": "PG",
                "event": "TDR"
            },
            {
                "chargeCode": "CONVFEE",
                "product": "PG",
                "event": "CONVFEE"
            }
        ];

        $scope.fetchExistingCharge = function() {
            var authData = Object.create(null);
            authData.created_for = $rootScope.merch_for_charge_edit;
            $scope.main_object.instn_id = $rootScope.merch_for_charge_edit;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/fetch/existing/charge",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //  console.log("resp:"+response.data);
                if (response.data.respCode == "7003") {
                    $scope.errorMsgNoCharges = "Error: You are trying to edit a non existing charge."
                    $('#noChargesSetup').modal({
                        backdrop: 'static',
                        keyboard: false
                    });
                } else if (response.data.respCode == "0000") {
                    $rootScope.charges_for_merchant = response.data.created_for;
                    var json = JSON.parse(response.data.main_object);
                    console.log("data::" + JSON.stringify(json));
                    var tmp = json.map;
                    for (var charge_code in tmp) {
                        if (charge_code == 'apply_conv_fee' || charge_code == 'enabled_pmt_types' || charge_code == 'conv_fee_policy') {
                            console.log("inside");
                            continue;
                        }

                        var product = "";
                        var evt = "";
                        for (var i in $scope.charge_code_conversion_json_in_edit) {
                            if ($scope.charge_code_conversion_json_in_edit[i].chargeCode == charge_code) {
                                product = $scope.charge_code_conversion_json_in_edit[i].product;
                                evt = $scope.charge_code_conversion_json_in_edit[i].event;
                            }
                        }
                        console.log("product::" + product);
                        console.log("evt::" + evt);
                        $scope.charges_data[product][evt] = angular.copy($scope.main_object);
                        if (product == 'PG') {
                            if (evt == 'CONVFEE') {
                                $scope.charges_data[product][evt].apply_conv_fee = true;
                            } else {
                                $scope.charges_data[product][evt].apply_conv_fee = false;
                            }
                        } else {
                            $scope.charges_data[product][evt].apply_conv_fee = false;
                        }

                        if (product == 'PG') {
                            if (json.map.conv_fee_policy == 'M') {
                                $scope.charges_data[product][evt].conv_fee_policy.SelectedOption = {
                                    Name: "Merchant",
                                    ID: "M",
                                    Label: "TDR"
                                };
                            } else {
                                $scope.charges_data[product][evt].conv_fee_policy.SelectedOption = {
                                    Name: "Consumer",
                                    ID: "C",
                                    Label: "CONVENIENCE FEE"
                                };
                            }

                        }

                        var main_object = tmp[charge_code].myArrayList;
                        console.log("mm::" + JSON.stringify(main_object));
                        var fund_s = {};
                        main_object.forEach(function(elem) {
                            fund_s[elem.map.calc_src] = true;
                        });
                        $scope.charges_data[product][evt].fund_sources.forEach(function(elem) {
                            elem.selected = false;
                        });
                        for (var i in $scope.charges_data[product][evt].fund_sources) {
                            var pt = $scope.charges_data[product][evt].fund_sources[i].parent;
                            var vl = $scope.charges_data[product][evt].fund_sources[i].value;

                            if (product == 'PG' && vl == 'CC-AMEX' && pt == 'CC-DE')
                                continue;
                            if (product == 'POS' && vl == 'CC-AMEX' && pt == 'CC')
                                continue;
                            var value = fund_s[$scope.charges_data[product][evt].fund_sources[i].value];

                            if (value == true) {
                                $scope.charges_data[product][evt].fund_sources[i].selected = true;
                            }
                        }
                        for (var i in $scope.charges_data[product][evt].fund_sources) {
                            var pt = $scope.charges_data[product][evt].fund_sources[i].parent;
                            var vl = $scope.charges_data[product][evt].fund_sources[i].value;

                            if (product == 'PG' && vl == 'CC-AMEX' && pt == 'CC-DE')
                                continue;
                            if (product == 'POS' && vl == 'CC-AMEX' && pt == 'CC')
                                continue;
                            if (fund_s[vl] == true) {
                                $scope.charges_data[product][evt].fund_sources[i].selected = true;
                            }
                        }

                        $scope.charges_data[product][evt].fund_sources.forEach(function(elem) {
                            $scope.charges_data[product][evt][elem.parent][elem.parent].charge = [];
                        });
                        $scope.current_parent = product;
                        $scope.current_child = evt;
                        if (json.map.enabled_pmt_types != null && json.map.enabled_pmt_types != "") {
                            payTypesSupported(json.map.enabled_pmt_types);
                        } else {
                            $scope.reGenPmtTypesSupp();
                        }

                        console.log("fS::" + JSON.stringify($scope.charges_data[product][evt].fund_sources));
                        var inverted_fs = $scope.invertFundSources($scope.charges_data[product][evt].fund_sources, product, evt);

                        main_object.forEach(function(elem) {
                            elem = elem.map;
                            var par;
                            try {
                                par = inverted_fs[elem.calc_src].parent;
                            } catch (e) {
                                console.log("inside catch");
                                return;
                            }
                            console.log("par here:" + par);
                            elem.Selected = {
                                value: elem.calc_src,
                                desc: inverted_fs[elem.calc_src].label
                            };
                            elem.calc_type = elem.calc_type == 'P' ? "PERCENTAGE" : (elem.calc_type == 'F' ? "FIXED" : "BOTH");
                            //console.log("elem.pct_value : " + elem.pct_val)
                            if (!(elem.pct_val == null || elem.pct_val == "")) {
                                elem.pct_value = elem.pct_val;
                            } else {
                                elem.pct_value = 0;
                            }
                            if (!(elem.fix_val == null || elem.fix_val == "")) {
                                elem.fix_value = Number(elem.fix_val.toFixed(2));
                            } else {
                                elem.fix_value = 0;
                            }
                            if ($scope.charges_data[product][evt].apply_conv_fee) {
                                elem.pct_value = Number(((elem.pct_value * 100) / (100 + elem.pct_value)).toFixed(2));
                            } else {
                                elem.pct_value = Number(elem.pct_value.toFixed(2));
                            }
                            console.log("elem::" + JSON.stringify(elem));
                            $scope.charges_data[product][evt][par][par].charge.push(elem);
                        });
                        $scope.selectedProducts = [];
                        for (var i in $scope.charges_data) {

                            for (var j in $scope.charges_data[i]) {
                                if (!isJsonObjectEmpty($scope.charges_data[i][j])) {
                                    var object = {};
                                    object.key = i;
                                    object.value = j;
                                    $scope.selectedProducts.push(object);
                                }
                            }
                        }
                        for (var i in $scope.selectedProducts) {
                            var key = $scope.selectedProducts[i].key;
                            var value = $scope.selectedProducts[i].value;
                            for (var j in $scope.charge_code_json) {
                                if (($scope.charge_code_json[j].parent == key && $scope.charge_code_json[j].event == value) && ($scope.charge_code_json[j].parent != $scope.charge_code_json[j].event)) {
                                    $scope.charge_code_json[j].selected = true;
                                }
                            }
                        }
                    }
                    console.log("final data:" + JSON.stringify($scope.charges_data));

                }



            }, function myError(response) {
                console.log(JSON.stringify(response.data));
            });
        };

        $scope.allowTDRSetup = function() {
            $scope.enter_data = false;
            $scope.showFundSources = true;
            $scope.trdsetupnotallowed = false;
        };

    }]);