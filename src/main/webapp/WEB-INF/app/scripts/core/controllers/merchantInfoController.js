angular.module('theme.demos.merchantInfoController', [])
.controller('merchantInfoController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {
    $scope.charges = [];
    $scope.charges2 = [];
    $scope.notAvailable = "-";
    $scope.merch = null;
    $scope.bank = null;
    $scope.kyc = null;
    $scope.settlement = null;
    $scope.notSet = "Info Not Available";
    $scope.loading = true;
    var carrier = [];

    $scope.column_00 = true;
    $scope.column_11 = true;
    $scope.column_22 = true;
    $scope.column_33 = true;
    $scope.column_44 = true;
    $scope.column_55 = true;
    $scope.column_66 = true;
    $scope.column_77 = true;
    $scope.column_88 = true;


    $scope.column_0 = true;
    $scope.column_1 = true;
    $scope.column_2 = true;
    $scope.column_3 = true;
    $scope.column_4 = true;
    $scope.column_5 = true;
    $scope.column_6 = true;
    $scope.column_7 = true;
    $scope.column_8 = true;

//for AP
/*
    $scope.column_AP_0 = true;
    $scope.column_AP_1 = true;
    $scope.column_AP_2 = true;
    $scope.column_AP_3 = true;
    $scope.column_AP_4 = true;
    $scope.column_AP_5 = true;
    $scope.column_AP_6 = true;
    $scope.column_AP_7 = true;
    $scope.column_AP_8 = true;
 */
    //for POS
 /*
        $scope.column_POS_0 = true;
        $scope.column_POS_1 = true;
        $scope.column_POS_2 = true;
        $scope.column_POS_3 = true;
        $scope.column_POS_4 = true;
        $scope.column_POS_5 = true;
        $scope.column_POS_6 = true;
        $scope.column_POS_7 = true;
        $scope.column_POS_8 = true;
 */
$scope.noData = false;
$scope.chargesFetched = false;
$scope.CONV_YN = [];
$scope.CONV_YN['Y'] = "CONVENIENCE FEES";
$scope.CONV_YN['N'] = "TDR";

$scope.FREQ = [];
$scope.FREQ['D'] = "Daily";
$scope.FREQ['W'] = "Weekly";
$scope.FREQ['S'] = "Simultaneously";

$scope.DOW = [];
$scope.DOW['0'] = "Sunday";
$scope.DOW['1'] = "Monday";
$scope.DOW['2'] = "Tuesday";
$scope.DOW['3'] = "Wednesday";
$scope.DOW['4'] = "Thursday";
$scope.DOW['5'] = "Friday";
$scope.DOW['6'] = "Saturday";

$scope.RT = [];
$scope.RT['P'] = "Percentage";
$scope.RT['F'] = "Fixed";



$scope.SOF = [];
$scope.SOF['CC'] = 'CREDIT CARD';
$scope.SOF['DC'] = 'DEBIT CARD';
$scope.SOF['NB'] = 'NET BANKING';
$scope.SOF['OW'] = 'OTHER WALLET';
$scope.SOF['UP'] = 'UPI';
$scope.SOF['WT'] = 'FP WALLET';
$scope.SOF['VA'] = 'VIRTUAL ACCOUNT';
$scope.SOF['BT'] = 'BANK ACCOUNT';
$scope.SOF['AM'] = 'ATM DEBIT CARD';
$scope.SOF['EM'] = 'EMI';
$scope.SOF['IM'] = 'IMPS';

$scope.toPercent = function(per){
    return per+'%';
}

var checkCharges2 = function(targes){
    console.log("HUHUHUHUH "+ targes);
    var ranges = null;
    var fundSrc = new Set();
    angular.forEach($scope.charges2, function(t){
      if(t.range_start_value != 0 ){
            ranges = true;
        }
        fundSrc.add(t.calc_type);
  });

    if(ranges == null || ranges == false){
        console.log("//hide ranges columns");
        $scope.column_11 = false;
        $scope.column_22 = false;
    }
    if(fundSrc.size == 1){
        console.log("//Hide fund Src");
        console.log(fundSrc);
        $scope.column_33 = false;
        if(fundSrc.has("P")){
        console.log("//Hide Fixed charge columns");

            $scope.column_55 = false;
            $scope.column_66 = false;
            $scope.column_77 = false;
        }
        if(fundSrc.has("F")){
        console.log("//Hide Percentage Columns");
        $scope.column_44 = false;
        }
    }
}

var checkCharges = function(targes){
    console.log("HUHUHUHUH "+ targes);
    var ranges = null;
    var fundSrc = new Set();
    angular.forEach($scope.charges, function(t){
        if(t.range_start_value != 0 ){
            ranges = true;
        }
        fundSrc.add(t.calc_type);
    });

    if(ranges == null || ranges == false){
        console.log("//hide ranges columns");
        $scope.column_1 = false;
        $scope.column_2 = false;
    }
    if(fundSrc.size == 1){
        console.log("//Hide fund Src");
        console.log(fundSrc);
        $scope.column_3 = false;
        if(fundSrc.has("P")){
        console.log("//Hide Fixed charge columns");

            $scope.column_5 = false;
            $scope.column_6 = false;
            $scope.column_7 = false;
        }
        if(fundSrc.has("F")){
        console.log("//Hide Percentage Columns");

            $scope.column_4 = false;
        }
    }
}

/*
var checkCharges_AP = function(targes){
    console.log("inside check AP");
    var ranges = null;
    var fundSrc = new Set();
    angular.forEach($scope.charges_AP, function(t){
        if(t.range_start_value != 0 ){
            ranges = true;
        }
        fundSrc.add(t.calc_type);
        console.log(fundSrc);
    });

    if(ranges == null || ranges == false){
        console.log("//hide ranges columns");
        $scope.column_AP_1 = false;
        $scope.column_AP_2 = false;
    }
    if(fundSrc.size == 1){
        console.log("//Hide fund Src");
        console.log(fundSrc);
        $scope.column_AP_3 = false;
        if(fundSrc.has("P")){
        console.log("//Hide Fixed charge columns");

            $scope.column_AP_5 = false;
            $scope.column_AP_6 = false;
            $scope.column_AP_7 = false;
        }
        if(fundSrc.has("F")){
        console.log("//Hide Percentage Columns");
        $scope.column_AP_4 = false;
        }
    }
}
 */
/*
var checkCharges_POS = function(targes){
    var ranges = null;
    var fundSrc = new Set();
    angular.forEach($scope.charges_POS, function(t){
        if(t.range_start_value != 0 ){
            ranges = true;
        }
        fundSrc.add(t.calc_type);
    });

    if(ranges == null || ranges == false){
        console.log("//hide ranges columns");
        $scope.column_POS_1 = false;
        $scope.column_POS_2 = false;
    }
    if(fundSrc.size == 1){
        console.log("//Hide fund Src");
        console.log(fundSrc);
        $scope.column_POS_3 = false;
        if(fundSrc.has("P")){
        console.log("//Hide Fixed charge columns");

            $scope.column_POS_5 = false;
            $scope.column_POS_6 = false;
            $scope.column_POS_7 = false;
        }
        if(fundSrc.has("F")){
        console.log("//Hide Percentage Columns");

            $scope.column_POS_4 = false;
        }
    }
} */


$scope.charges_POS_div=false;
$scope.charges_AP_div = false;
$scope.chargesP = false;
$scope.charges2P = false;
$scope.chargesFetched2 = false;
$scope.noData2 = false;

$scope.chargesFetched_POS = false;
$scope.noData_POS = false;
$scope.chargesFetched_AP = false;
$scope.noData_AP = false;


    var fetchMerchDetails = function(){
                   $scope.obj = Object.create(null);

                   $scope.obj.instn_id     = $cookies['xinstn_id'];
                   $scope.obj.device_id    = $cookies['xdevice_id'];
                   $scope.obj.user_id      = $cookies['xuser_id'];
                   $scope.obj.fmt_user_id  = $cookies['xfmt_user_id'];
                   $scope.obj.token        = $cookies['xtoken'];
                   $scope.obj.device_type  = "7";
				   if($rootScope.merchant_id_for_info == undefined || $rootScope.merchant_id_for_info == null || $rootScope.merchant_id_for_info == ""){
					   $scope.obj.merch_id     = $scope.obj.instn_id;
				   }
				   else{
					   $scope.obj.merch_id     = $rootScope.merchant_id_for_info;
				   }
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

                              var chargesData= JSON.parse(response.data.charges_object);
                              console.log("charges data:"+JSON.stringify(chargesData));
                                $scope.merch = response.data;

                                console.log($scope.merch);
                                $scope.charges = chargesData.CONVFEE;
                                $scope.charges2 = chargesData.TDR;
                              //  $scope.charges_POS=chargesData.POSTDR;
                              //  $scope.charges_AP= chargesData.CASHOUT;
                                if($scope.charges == null || $scope.charges.length == 0){
                                 $scope.chargesP = true;
                                }

                                if($scope.charges2 == null || $scope.charges2.length == 0){
                                 $scope.charges2P = true;
                                }

                            /*    if($scope.charges_POS == null || $scope.charges_POS.length == 0){
                                 $scope.charges_POS_div = true;
                                }

                                if($scope.charges_AP == null || $scope.charges_AP.length == 0){
                                 $scope.charges_AP_div = true;
                               } */
                                carrier =   chargesData.CONVFEE;
                                carrier2 =  chargesData.TDR;
                                $scope.kyc = response.data.kycInfo;
                                $scope.bank = response.data.bank;
                                console.log($scope.kyc);
                                $scope.settlement = response.data.settlementInfo;

                                if($scope.charges2 != null && $scope.charges2.length > 0){
                                    $scope.chargesFetched2 = true;
                                    $scope.noData2 = false;
                                    checkCharges2(carrier2);
                                }else{
                                    $scope.chargesFetched2 = false;
                                    $scope.noData2 = true;
                                }

                                if($scope.charges != null && $scope.charges.length > 0){
                                    $scope.chargesFetched = true;
                                    $scope.noData = false;
                                    checkCharges(carrier);
                                }else{
                                    $scope.chargesFetched = false;
                                    $scope.noData = true;
                                }

                            /*    if($scope.charges_POS != null && $scope.charges_POS.length > 0){
                                    $scope.chargesFetched_POS = true;
                                    $scope.noData_POS = false;
                                    checkCharges_POS();
                                }else{
                                    $scope.chargesFetched_POS = false;
                                    $scope.noData_POS = true;
                                }

                                if($scope.charges_AP != null && $scope.charges_AP.length > 0){
                                    console.log("inside AP");
                                    $scope.chargesFetched_AP = true;
                                    $scope.noData_AP = false;
                                    checkCharges_AP();
                                }else{
                                    $scope.chargesFetched_AP = false;
                                    $scope.noData_AP = true;
                                } */

                            },
                            function(error){
                               $("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                        console.log(JSON.stringify(response));
                        $timeout(function(){
       });
   });
}

fetchMerchDetails();

}]);
angular.module('theme.demos.resendmerchantCtrl', [])
.controller('resendmerchantCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {
		$scope.init = function(){
            var url = window.location.href;
            console.log(url);
            $scope.hist = getParameterByName("hist", url);
			if(!isEmpty($scope.hist)){
			  $scope.hist_aval = true;
			  $scope.hist = "#/"+$scope.hist;
			  console.log($scope.hist);
			}

			if($rootScope.merchant_id_for_info == undefined || $rootScope.merchant_id_for_info == null || $rootScope.merchant_id_for_info == ""){
				$(".resend_merchant_detail").hide();
			}
			else{
				console.log($rootScope.merchant_id_for_info);
				$(".resend_merchant_detail").show();
				$scope.merchant_id_for_info = $rootScope.merchant_id_for_info;
			}
           };
		$scope.send_merchant_detail = function(){
			$("#errorBox").html("").addClass("hidden").removeClass();
			var authData        = new Object();
	  		authData.token      = $cookies['xtoken'];
			authData.userId		= $cookies['user_id'];
			authData.instnId	= $cookies['instn_id'];
			if($scope.merchant_id_for_info == undefined || $scope.merchant_id_for_info == null || $scope.merchant_id_for_info == ""){
				return;
			}
			authData.merchantId	= $scope.merchant_id_for_info;
			var arr=window.location.pathname.split('/');
			console.log(authData.toString());
			$scope.loading = true;
		    var path='/'+arr[1];
			$http({
	   	        method : "POST",
	   	        url : path+"/notify/new_merchant",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
				$scope.loading = false;
				console.log(JSON.stringify(response));
				if(response.data.respCode == "7000"){
					$("#errorBox").html("<i class='fa fa-check'></i>"+" Resent merchant onboarding email successfully.").removeClass("hidden").addClass("success-found ");
				}else{
					$("#errorBox").html("<i class='fa fa-exclamation-circle'></i>"+" Resent merchant onboarding email  Failed.").removeClass("hidden").addClass("error-found");
				}
			},function myError(response){
				$scope.loading = false;
				console.log(JSON.stringify(response));
				$("#errorBox").html("<i class='fa fa-exclamation-circle'></i>"+" Resend merchant Detail request Failed.").removeClass("hidden").addClass("error-found");
			});
			$timeout(function(){
				$("#errorBox").html("").addClass("hidden").removeClass("success-found error-found");
			},10000)
		}
}]);
