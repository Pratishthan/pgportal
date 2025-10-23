angular.module('theme.demos.agg_search',['datatables', 'datatables.buttons','ngSanitize'])
.controller('AggSearchCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {
  
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv','print','excel']).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3)
	];
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($scope.merchant_name);
        };
        $scope.merchant_name = "";
        $('#merch').autocomplete({
            'source': $rootScope.dataX,
            "minLength": 2
        });
        $scope.viewMerchantInfo = function(merch_id) {
            $rootScope.merchant_id_for_info = merch_id;
            document.location.replace("#/merchantInfo?hist=agg_search");
        }
        $scope.editMerchant     = function(merch_id){
        	$rootScope.merch_for_edit = merch_id;
            $rootScope.onboard_context = "edit_old";
            //create_merch removal side effects handling
            //document.location.replace("#/create_merch");
        	document.location.replace("#/onboarding?hist=agg_search");
            return;
        }
        $scope.editCharges     =  function(merch_id){
          $rootScope.merch_for_charge_edit = merch_id;
            $rootScope.onboard_context = "edit_old";
            //create_merch_c removal side effects handling
            //document.location.replace("#/create_merch_c");
            document.location.replace("#/charges?hist=agg_search");
            return;
        }
        $scope.merchantSearch = function() {
            $("#errorBox").html("").addClass("hidden");
            var authData = Object.create(null);
            var merch_id = $('#merch').val();
            authData.merchant_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
            if (isEmpty(authData.merchant_id)) {
                $("#errorBox").html(get_formatted_data('Please enter a merchant id', MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
            }
            $scope.agg_data = Object.create(null);
            $scope.tran_list = [];
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/aggregator/merchants/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $scope.loading = false;
                console.log(JSON.stringify(response.data));
                if (response.data.resp_code == "7000") {
                    $scope.agg_data = response.data;
                    $scope.agg_data.onboarding_date_for      =  get_formatted_data($scope.agg_data.onboarding_date,DATE);
                    
                    $scope.agg_data.ag_tot_vol_today_for     =  get_formatted_data($scope.agg_data.ag_tot_vol_today,AMOUNT);
					$scope.agg_data.ag_tot_vol_week_for      =  get_formatted_data($scope.agg_data.ag_tot_vol_week,AMOUNT);
					$scope.agg_data.ag_tot_vol_month_for     =  get_formatted_data($scope.agg_data.ag_tot_vol_month,AMOUNT);
					$scope.agg_data.ag_tot_vol_year_for      =  get_formatted_data($scope.agg_data.ag_tot_vol_year,AMOUNT);
					$scope.agg_data.ag_tot_vol_till_date_for =  get_formatted_data($scope.agg_data.ag_tot_vol_till_date,AMOUNT);
                    var tran_list = [];
                    for(var i=0;i<$scope.agg_data.requests.length;i++){
						tran_list[i]                     	=  $scope.agg_data.requests[i];
						tran_list[i].product_id_for			=  tran_list[i].product_id;
						tran_list[i].onboarding_date_for 	=  get_formatted_data(tran_list[i].onboarding_date,DATE);
						tran_list[i].tot_vol_today_for 		=  get_formatted_data(tran_list[i].tot_vol_today,AMOUNT);
						tran_list[i].tot_vol_week_for 		=  get_formatted_data(tran_list[i].tot_vol_week,AMOUNT);
						tran_list[i].tot_vol_month_for 		=  get_formatted_data(tran_list[i].tot_vol_month,AMOUNT);
						tran_list[i].tot_vol_year_for 		=  get_formatted_data(tran_list[i].tot_vol_year,AMOUNT);
						tran_list[i].tot_vol_till_date_for 	=  get_formatted_data(tran_list[i].tot_vol_till_date,AMOUNT);
                    }
                    $scope.tran_list = tran_list;
                } else {
                    $("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html(get_formatted_data('Internal Server Error!!', MESSAGE, '', FAILURE)).removeClass("hidden");
                return;
                $scope.loading = false;
            });
        };
    }]);