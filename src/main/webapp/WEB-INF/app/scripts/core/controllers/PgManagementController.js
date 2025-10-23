angular.module('theme.demos.PgManagementController', [])
    .controller('PgManagementController', ['$scope', '$rootScope', '$theme', '$http', '$cookies', '$timeout', '$route', function($scope, $rootScope, $theme, $http, $cookies, $timeout, $route) {
        'use strict';
        $scope.init = function() {
            $scope.PGIDList = [];
            $scope.is_save = true;
            $scope.priorityListMap = {
                0: "Enable",
                11: "Disable"
            };
            $rootScope.bindDataTable($("#tabletoolsAll"));
            $("#errorBox").addClass("hidden");
            $scope.enable_pre_process();
            $scope.loading = true;
            $rootScope.CommonServerCall(Object.create(null), "/get/recon/epgid", $scope.fetchSuccessEPGID, $scope.callFailed);
        };
        $scope.enable_pre_process = function() {
            $("#PRE_PROCESS :input").attr("disabled", false);
            $("#POST_PROCESS :input").attr("disabled", true);
        };
        $scope.enable_post_process = function() {
            $("#PRE_PROCESS :input").attr("disabled", true);
            $("#POST_PROCESS :input").attr("disabled", false);
        };
        $scope.reload_ctrl = function() {
            $scope.enable_pre_process();
            $scope.merchant_id = "";
            $scope.relation_id = "";
            $scope.pg_id = "";
            document.getElementsByName("disable_flag")[0].checked = true;
        };
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_id);
        };
        $('#auto').autocomplete({
            'source': $rootScope.dataX,
            "minLength": 2
        });
        $scope.fetchMerchantPg = function() {
            $("#infoBox").html("");
            if (!$scope.isSet($scope.merchant_id)) {
                $("#infoBox").html(get_formatted_data("Please Enter Mercahnt ID", MESSAGE, '', FAILURE));
                return;
            }
            if (!$scope.isSet($scope.pg_id)) {
                $("#infoBox").html(get_formatted_data("Please Select PG ID ", MESSAGE, '', FAILURE));
                return;
            }
            var obj = Object.create(null);
            obj.pg_id = $scope.pg_id;
            obj.merchant_id = $scope.merchant_id.split(" ")[0];
            $scope.loading = true;
            $rootScope.CommonServerCall(obj, "/merchant/pg/fetch", $scope.fetchSuccessMerchantPg, $scope.callFailed);
        };
        $scope.fetchSuccessMerchantPg = function(data) {
            $scope.loading = false;
            $("#priority").val("");
            $scope.partner_id = "";
            if (data.resp_code != "7144" && data.resp_code != "7000") {
                $("#infoBox").html(get_formatted_data(data.resp_msg, MESSAGE, '', FAILURE));
                return;
            }
            if (data.resp_code == "7144") {
                $scope.is_save = true;
            } else {
                $scope.is_save = false;
            }
            if (data.resp_code == "7000") {
                if (data.priority == "0") {
                    document.getElementsByName("disable_flag")[0].checked = true;
                } else if (data.priority == "11") {
                    document.getElementsByName("disable_flag")[1].checked = true;
                } else {
                    document.getElementsByName("disable_flag")[0].checked = false;
                    document.getElementsByName("disable_flag")[1].checked = false;
                }
                if (data.relation_id != null) {
                    $scope.relation_id = data.relation_id;
                }
            }
            $scope.enable_post_process();
        };
        $scope.fetchSuccessEPGID = function(data) {
            if (data.epgid.length == undefined) {
                return;
            }
            for (var i = 0; i < data.epgid.length; i++) {
                if (data.epgid[i].merchOnbReqd == "Y") {
                    $scope.PGIDList.push(data.epgid[i].pgid);
                }
            }
            $scope.loading = false;
        };
        $scope.callFailed = function(data) {
            $scope.loading = false;
        };
        $scope.save_or_update = function() {
            var obj = Object.create(null);
            obj.pg_id = $scope.pg_id;
            obj.merchant_id = $scope.merchant_id.split(" ")[0];
            obj.relation_id = $scope.relation_id;
            if (document.getElementsByName("disable_flag")[0].checked == true) {
                obj.priority = "0";
            } else {
                obj.priority = "11";
            }
            if ($scope.priority == "") {
                $("#infoBox").html(get_formatted_data("Please Select Priority", MESSAGE, '', FAILURE));
            }
            $scope.loading = true;
            if ($scope.is_save) {
                $rootScope.CommonServerCall(obj, "/merchant/pg/add", $scope.saveOrUpdateSucess, $scope.callFailed);
            } else {
                $rootScope.CommonServerCall(obj, "/merchant/pg/modify", $scope.saveOrUpdateSucess, $scope.callFailed);
            }
        };
        $scope.saveOrUpdateSucess = function(data) {
            $scope.loading = false;
            if (data.resp_code == "7000") {
                $("#infoBox").html(get_formatted_data(data.resp_msg, MESSAGE, '', SUCCESS));
                $scope.reload_ctrl();
            } else {
                $("#infoBox").html(get_formatted_data(data.resp_msg, MESSAGE, '', FAILURE));
            }
            $timeout(function() {
                $("#infoBox").html("");
            }, 5000);
        };
        $scope.inquireMerchantPG = function() {
            $("#infoBox").html("");
            var obj = Object.create(null);
            $rootScope.tabletoolsAll.rows().remove().draw();
            if (!$scope.isSet($scope.pg_id) && !$scope.isSet($scope.getMerchantId())) {
                $("#infoBox").html(get_formatted_data("Please provide mercahnt id or pg id", MESSAGE, '', FAILURE));
                return;
            }
            obj.pg_id = $scope.pg_id;
            obj.merchant_id = $scope.getMerchantId();
            $scope.loading = true;
            $rootScope.CommonServerCall(obj, "/pg/merchant/list", $scope.inquireMerchPGSuccess, $scope.callFailed);
        };
        $scope.inquireMerchPGSuccess = function(data) {
            $scope.loading = false;
            if (data.resp_code == "7000") {
                for (var i = 0; i < data.merch_dmn_list.length; i++) {
                    $rootScope.tabletoolsAll.row.add([
                        get_formatted_data(data.merch_dmn_list[i].merchant_id),
                        get_formatted_data(data.merch_dmn_list[i].pg_id),
                        get_formatted_data(data.merch_dmn_list[i].addnl_params),
                        get_formatted_data($scope.priorityListMap[data.merch_dmn_list[i].priority]),
                    ]).draw();;
                }
            } else {
                $("#infoBox").html(get_formatted_data(data.resp_msg, MESSAGE, '', FAILURE));
            }
            $timeout(function() {
                $("#infoBox").html("");
            }, 5000);
        };
        $scope.getMerchantId = function() {
            if ($scope.merchant_id == undefined || $scope.merchant_id == null || $scope.merchant_id == "") {
                return null;
            }
            return $scope.merchant_id.split(" ")[0];
        };
        $scope.isSet = function(input) {
            if (input == undefined || input == null || input == "") {
                return false;
            }
            return true;
        };
    }]);