angular.module('theme.demos.famListing', ['datatables'])
    .controller('FAMListingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        var inst = $cookies['xinstn_id'];

        $scope.Form_Data = [];
        $scope.dtOptions_1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('responsive', true);
        $scope.dtColumnDefs_1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4).notSortable()
        ];
        $scope.SearchMerchant = function() {
            $rootScope.SearchMerchant($('#auto').val());
        };
        $rootScope.dataX = [];
        $('#auto').autocomplete({
            'source': $rootScope.dataX
        });
        $scope.init = function() {
            console.log(inst);
            if (inst == "FPOPER") {
                $scope.fpoper_tab = true;
            } else {
                $scope.submitID();
            }

        };
        $scope.roleMap = new Object();

        $scope.roleMap['001'] = "001";
        $scope.roleMap['002'] = "Supervisor";
        $scope.roleMap['003'] = "Operator";
        $scope.roleMap['004'] = "Admin";
        $scope.roleMap['014'] = "Vendor";


        $scope.submitID = function() {
            $scope.Form_Data = [];
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.fetchUserData = Object.create(null);
            $scope.fetchUserData.inclRoles        = "014";
            $("#add_user").show();
            if ($scope.fpoper_tab) {
                var merch_id = $('#auto').val();
                merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
                if (merch_id != undefined && merch_id != null && merch_id != "") {
                    $scope.fetchUserData.merchantId = merch_id;
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + "Merchant ID is mandatory").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
            }
            console.log("HELLL");
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/fetch/users",
                data: JSON.stringify($scope.fetchUserData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));	
                if (response.data.respCode == "7000") {
                    var fetchedList= response.data.users_list;
                    var printableList = [];
                    for(p in fetchedList){
                    	if(fetchedList[p].role == "014"){
							if(fetchedList[p].user_category !=null){
								if(fetchedList[p].user_category == 'FERT'){
									fetchedList[p].role_name = 'Merchant';
								}else{
									fetchedList[p].role_name = 'Farmer';
								}
							}else{
								fetchedList[p].role_name = 'Farmer';
							}
                    		printableList.push(fetchedList[p]);
                    	}
                    }
                    $scope.Form_Data = printableList;
                    $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        };

    }]);