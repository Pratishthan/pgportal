angular.module('theme.demos.onboarding_dash', [])
    .controller('OnboardingDashCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$route', '$location', '$window', function($scope, $theme, $http, $cookies, $rootScope, $route, $location, $window) {
        'use strict';
        $scope.init = function() {
            $scope.merch_id1 = [];
            $scope.merch_id12 = [];
            $scope.swapNA = true;
            return;
        };
        $scope.feeObj = [{
            "value": "TDR",
            "desc": "TDR"
        }, {
            "value": "CONVFEE",
            "desc": "Conv. Fee"
        }];
        $rootScope.merch_for_charge_edit = "";
        $rootScope.onboard_context = "";
        $scope.loadDashboardItems = function() {
            var authData = Object.create(null);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/onboarding/dashboard",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                $scope.main_object = JSON.parse(response.data.dash_data);
            }, function myError(response) {
                console.log(JSON.stringify(response.data));
            });
        };
        $scope.loadDashboardItems();
        $scope.viewMerchantDetails = function() {
            console.log($('#viewMerchantId').val());
            if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
                $scope.alertBoxError = "Please select from searchable dropdown only.";
                $("#alertBox1").modal("show");
                return;
            }
            $rootScope.merch_for_edit = $('#viewMerchantId').val().trim().split(/\s+/)[0];
            console.log($rootScope.merch_for_edit);
            if ($rootScope.merch_for_edit === "" || $rootScope.merch_for_edit === null) {
                return;
            } else {
                $rootScope.onboard_context = "edit_old";
                //document.location.replace("#/create_merch");
            	document.location.replace("#/onboarding?hist=onboarding_dash");

                return;
            }
        };

        $scope.viewMerchantInfo1 = function() {
            console.log($('#viewMerchantId').val());
            if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
                $scope.alertBoxError = "Please select from searchable dropdown only.";
                $("#alertBox1").modal("show");
                return;
            }
            $rootScope.merch_for_edit = $('#viewMerchantId').val().trim().split(/\s+/)[0];
            console.log($rootScope.merch_for_edit);
            if ($rootScope.merch_for_edit === "" || $rootScope.merch_for_edit === null) {
                return;
            } else {
                $rootScope.onboard_context = "mer_view";
                document.location.replace("#/onboarding?hist=onboarding_dash");
                return;
            }
        };

        var sucess_data1 = function(data) {
            $scope.merch_id1 = data;
            $('#viewMerchantId').autocomplete({
                'source': $scope.merch_id1
            });
            console.log("called first function");
        }
        var sucess_data2 = function(data) {
            $scope.merch_id2 = data;
            $('#veiwChargesId').autocomplete({
                'source': $scope.merch_id2
            });
            console.log("called second function");
        }
		var sucess_data4 = function(data) {
            $('#veiwdeviceMerchId').autocomplete({
                'source': data
            });
            console.log("called second function");
        }
        var sucess_data3 = function(data) {
            $scope.merch_id3 = data;
            $('#swapId').autocomplete({
                source: $scope.merch_id3,
                select: function(e, ui) {
                    var selectedMerch = ui.item.value;
                    console.log(selectedMerch);
                    $scope.fetchFeeType();
                }
            });
            console.log("called third function");
        }
        var failed_data = function(data) {
            console.log("called failed function");
        }
        $scope.SearchMerchant1 = function() {
            $rootScope.SearchMerchant($('#viewMerchantId').val(), sucess_data1, failed_data);
        };
        $scope.SearchMerchant2 = function() {
            $rootScope.SearchMerchant($('#veiwChargesId').val(), sucess_data2, failed_data);
        };
        $scope.SearchMerchant3 = function() {
            $rootScope.SearchMerchant($('#swapId').val(), sucess_data3, failed_data);
        };
		$scope.SearchMerchantForDevice = function(){
				$rootScope.SearchMerchant($('#veiwdeviceMerchId').val(), sucess_data4, failed_data);
		};
		$scope.viewDeviceDetails = function(){
			$rootScope.device_merchant_id = $('#veiwdeviceMerchId').val();
			document.location.replace("#/pos_registration");
		};

    $scope.dtOptions = { paging: false, searching: false ,"bInfo" : false};

    $scope.f_sources = [
            {"label": "BLEND RATE", "value": "AA", "parent": "AA",  "selected": true},
            {"label": "CREDIT CARD DEFAULT", "value": "CC", "parent": "CC",  "selected": true},
            {"label": "CREDIT CARD AMEX", "value": "CC-AMEX", "parent": "CC",  "selected": true},
			      {"label": "CREDIT CARD DINERS", "value": "CC-DCLUB", "parent": "CC",  "selected": true},
			      {"label": "CREDIT CARD JCB", "value": "CC-JCB", "parent": "CC",  "selected": true},
			      {"label": "CREDIT CARD DISCOVER", "value": "CC-DISCOVER", "parent": "CC",  "selected": true},
			      {"label": "CREDIT CARD MAESTRO", "value": "CC-MAESTRO", "parent": "CC",  "selected": true},
            {"label": "CREDIT CARD VISA", "value": "CC-VISA", "parent": "CC",  "selected": true},
            {"label": "CREDIT CARD MASTER", "value": "CC-MASTER", "parent": "CC",  "selected": true},
            {"label": "CREDIT CARD INTERNATIONAL", "value": "CI", "parent": "CC",  "selected": true},
            {"label": "DEBIT CARD DEFAULT", "value": "DC", "parent": "DC", "selected": true},
            {"label": "DEBIT CARD VISA", "value": "DC-VISA", "parent": "DC", "selected": true},
            {"label": "DEBIT CARD MASTER", "value": "DC-MASTER", "parent": "DC", "selected": true},
            {"label": "DEBIT CARD RUPAY", "value": "DC-RUPAY", "parent": "DC", "selected": true},
			      {"label": "DEBIT CARD MAESTRO", "value": "DC-MAESTRO", "parent": "DC", "selected": true},
            {"label": "UPI", "value": "UP", "parent": "UP", "selected": true},
            {"label": "NET BANKING", "value": "NB", "parent": "NB", "selected": true},
            {"label": "EMI", "value": "EM", "parent": "EM", "selected": true},
            {"label": "OTHER WALLET", "value": "OW", "parent": "OW", "selected": true},
            {"label": "VIRTUAL ACCOUNT", "value": "VA", "parent": "VA", "selected": true},
            {"label": "NB HDFC", "value": "NB-HDFC", "parent": "NB", "selected": true},
            {"label": "NB ICICI", "value": "NB-ICICI", "parent": "NB", "selected": true},
            {"label": "NB CITI", "value": "NB-CITI", "parent": "NB", "selected": true},
            {"label": "NB SBI", "value": "NB-SBI", "parent": "NB", "selected": true},
            {"label": "NB AXIS", "value": "NB-AXIS", "parent": "NB", "selected": true},
            {"label": "NB STANDARD CHARTERED", "value": "NB-SCB", "parent": "NB", "selected": true},
            {"label": "NB YES", "value": "NB-YES", "parent": "NB", "selected": true},
            {"label": "NB KOTAK MAHINDRA", "value": "NB-KOTMB", "parent": "NB", "selected": true},
            {"label":"CC COMMERCIAL","value":"CC-DE","parent":"CC-DE","selected":true},
            {"label":"CC PREMIUM","value":"CC-PR","parent":"CC-DE","selected":true},
            {"label":"CC SUPER PREMIUM","value":"CC-SP","parent":"CC-DE","selected":true},
            {"label":"CC INTERNATIONAL","value":"CC-CI","parent":"CC-DE","selected":true},
            {"label":"CC AMEX","value":"CC-AMEX","parent":"CC-DE","selected":true},
            {"label":"CASH@POS","value":"CASH-POS","parent":"CASH-POS","selected":true},
            {"label": "SI CREDIT CARD DEFAULT", "value": "SC", "parent": "SC",  "selected": true},
            {"label": "SI CREDIT CARD AMEX", "value": "SC-AMEX", "parent": "SC",  "selected": true},
			{"label": "SI CREDIT CARD DINERS", "value": "SC-DCLUB", "parent": "SC",  "selected": true},
			{"label": "SI CREDIT CARD JCB", "value": "SC-JCB", "parent": "SC",  "selected": true},
			{"label": "SI CREDIT CARD DISCOVER", "value": "SC-DISCOVER", "parent": "SC",  "selected": true},
			{"label": "SI CREDIT CARD MAESTRO", "value": "SC-MAESTRO", "parent": "SC",  "selected": true},
            {"label": "SI CREDIT CARD VISA", "value": "SC-VISA", "parent": "SC",  "selected": true},
            {"label": "SI CREDIT CARD MASTER", "value": "SC-MASTER", "parent": "SC",  "selected": true},
            {"label": "SI CREDIT CARD INTERNATIONAL", "value": "SI", "parent": "SC",  "selected": true},
            {"label": "SI DEBIT CARD DEFAULT", "value": "SD", "parent": "SD", "selected": true},
            {"label": "SI DEBIT CARD VISA", "value": "SD-VISA", "parent": "SD", "selected": true},
            {"label": "SI DEBIT CARD MASTER", "value": "SD-MASTER", "parent": "SD", "selected": true},
            {"label": "SI DEBIT CARD RUPAY", "value": "SD-RUPAY", "parent": "SD", "selected": true},
            {"label": "SI DEBIT CARD MAESTRO", "value": "SD-MAESTRO", "parent": "SD", "selected": true},
            {"label": "NEFT","value": "N","parent": "N","selected": true},
            {"label": "IMPS", "value": "I", "parent": "I", "selected": true},
            {"label": "RTGS", "value": "R", "parent": "R", "selected": true}
        ];

        $scope.invertFundSources1 = function (sources) {
            var x = {};
            sources.forEach (function (elem) {
                  x[elem.value] = elem;
            });
            return x;
        };

    $scope.viewActiveChargeDetails = function(){
      if ($('#veiwChargesId').val().trim().split(/\s+/).length <= 1) {
          $scope.alertBoxError = "Please select from searchable dropdown only.";
          $("#alertBox1").modal("show");
          return;
      }
       console.log("here");
       $scope.view_merchant=$('#veiwChargesId').val().trim().split(/\s+/)[0];
       if ($scope.view_merchant === "" || $scope.view_merchant === null) {
           return;
       }else {

         console.log($scope.view_merchant);
         $scope.obj = Object.create(null);
         $scope.obj.instn_id     = $cookies['xinstn_id'];
         $scope.obj.device_id    = $cookies['xdevice_id'];
         $scope.obj.user_id      = $cookies['xuser_id'];
         $scope.obj.fmt_user_id  = $cookies['xfmt_user_id'];
         $scope.obj.token        = $cookies['xtoken'];
         $scope.obj.device_type  = "7";
         $scope.obj.merch_id=$scope.view_merchant;
         console.log(JSON.stringify($scope.obj));
         var arr=window.location.pathname.split('/');
         var path='/'+arr[1];
         $http({
              method : "POST",
              url : path+"/get/merchant/info",
              data : JSON.stringify($scope.obj),
              dataType: 'json'
          }).then(function(response) {
                    $scope.loading = false;
                    $scope.chargesData= JSON.parse(response.data.charges_object);
                    console.log("charges data to view:"+JSON.stringify($scope.chargesData));
                    $scope.fs=  $scope.invertFundSources1($scope.f_sources);
                    if($scope.chargesData == null){
                     $scope.alertBoxError = "Error: Charges Is Not Set Up For This Merchant";
                     $("#alertBox1").modal("show");
                    }else {
                    $("#showCharges").modal("show");
                    }
                  },
                  function(error){
              console.log("ERROR");
              $timeout(function(){
      });
  });

 }

};

  $scope.check_calculation_type= {
    "P":"PERCENTAGE",
    "F":"FIXED"
  };

        $scope.viewChargeDetails = function() {
            console.log($('#veiwChargesId').val());
            if ($('#veiwChargesId').val().trim().split(/\s+/).length <= 1) {
                $scope.alertBoxError = "Please select from searchable dropdown only.";
                $("#alertBox1").modal("show");
                return;
            }
            $rootScope.merch_for_charge_edit = $('#veiwChargesId').val().trim().split(/\s+/)[0];
            console.log($rootScope.merch_for_charge_edit);
            if ($rootScope.merch_for_charge_edit === "" || $rootScope.merch_for_charge_edit === null) {
                return;
            } else {
                $rootScope.onboard_context = "edit_old";
                //create_merch_c removal side effects handling
                //document.location.replace("#/create_merch_c");
                document.location.replace("#/charges?hist=onboarding_dash");
                return;
            }
        };
        $scope.viewMerchantInfo = function() {
            if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
                $scope.alertBoxError = "Please select from searchable dropdown only.";
                $("#alertBox1").modal("show");
                return;
            }
            $rootScope.merchant_id_for_info = $("#viewMerchantId").val().split(" ")[0];
            $window.location.href = $location.absUrl().split("#")[0] + "#/merchantInfo";
        }
        $scope.fetchFeeType = function() {
            $scope.swapNA = true;
            var merchant_id_for_serach = $('#swapId').val().split(" ")[0];
            console.log("MID"+merchant_id_for_serach);
            if(merchant_id_for_serach =='' || merchant_id_for_serach=== null || merchant_id_for_serach == undefined)
            return;
            console.log("Merch dtls to be fetched" + merchant_id_for_serach);
            var json = new Object();
            json.merch_id = merchant_id_for_serach;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/charges/swap/validate",
                data: JSON.stringify(json),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    $scope.swap_from = response.data.chargeType;
                    $scope.swapNA = false;
                    $scope.form_id=response.data.formId;
                    $scope.mod_count=response.data.modCount;
                    console.log("mod count is:"+$scope.mod_count);
                } else {
                    $scope.swapNA = true;
                    $scope.alertBoxError = response.data.respMsg;
                    $("#alertBox1").modal("show");
                    $("#swapId").val("");
                    return;
                }
            }, function myError(response) {
                $scope.swapNA = true;
                $scope.alertBoxError = "system Error!!";
                $("#alertBox1").modal("show");
                return;

            });
        }
        $scope.swap = function() {
            if ($scope.swapNA) {
                $scope.alertBoxError = "Enter a valid merchant ID to be swapped";
                $("#alertBox1").modal("show");
                return;
            }
            if ($scope.swap_to == null || $scope.swap_to == "") {
                $scope.alertBoxError = "Please select a type to which the charges has to be swapped";
                $("#alertBox1").modal("show");
                return;
            }
            if ($scope.swap_to == $scope.swap_from) {
                $scope.alertBoxError = "from and to swap type cannot be same";
                $("#alertBox1").modal("show");
                return;
            }
            if ($scope.binary_semaphore == true) {
                return;
            }
            var authData = Object.create(null);
            $scope.form_id = "";
            var chars = ['A','B','C','D','E','F','G','H','I','J','K','L','M','N','0','1','2','3','4','5','6','7','8','9','O','P','Q','R','S','T','U','V','W','X','Y','Z'];
            for(var i = 0; i < 10; i++) {
                $scope.form_id = $scope.form_id + chars[Math.floor(Math.random() * (34)) + 1];
            }
            var main_object_data = Object.create(null);
            main_object_data.fromChargeType=$scope.swap_from;
            main_object_data.toChargeType=$scope.swap_to;
            authData.main_object =JSON.stringify(main_object_data);
            authData.form_id = $scope.form_id;

            var merchant_id_for_serach = $('#swapId').val().split(" ")[0];
            console.log("Merch dtls to be fetched" + merchant_id_for_serach);

            authData.created_for = merchant_id_for_serach;
            var d = new Date();
            var n = d.getTime();
            //authData.created_at = n;
            authData.last_edited_at=n;
            if($scope.mod_count == '' || $scope.mod_count == null || $scope.mod_count == undefined)
            authData.mod_count = 0;
            else
            authData.mod_count = $scope.mod_count;
            //authData.created_for_name = merchant_name;
            authData.form_type = "SWAP_CHARGES";

            authData.action = "swapRequest";

                authData.verified_flag = "S";

            authData.verified_by = "";
            console.log(JSON.stringify(authData));
          /*   $timeout(function() {
                $scope.binary_semaphore = true;
            }, 5); */
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/upsert/form",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
              console.log("upsert form response data"+JSON.stringify(response.data));
              $scope.alertBoxError = "Charge conversion requested successfully";
                        $("#alertBox1").modal("show");
                      $("#swapId").val("");
                      $("#swapFrom").val("");
                      $("#swapTo").val("");

            }, function myError(response) {
              /*  $timeout(function() {
                    $scope.binary_semaphore = false;
                }); */
                console.log("error");
            });
        };
    }]);
