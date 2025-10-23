angular.module('theme.demos.PayoutCalc', ['datatables'])
.controller('PayoutCalcController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {
  
	$scope.Form_Data = [];
    $scope.dtOptions_1 =  DTOptionsBuilder.newOptions().withButtons([
            'csv',
            'print',
			'excel']).withPaginationType('full_numbers').withOption('order', []).withOption('responsive', true);
    $scope.dtColumnDefs_1 = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7)
    ];
    $scope.modifyForm_data = modifyForm_data;
	$scope.modifyForm_Data_modal = modifyForm_Data_modal;
    function modifyForm_data(index) {
    	$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.modifyForm_data_flag  = true;
		$scope.modifyForm_data_index = index;
		$scope.Form_Data_tobeadded = angular.copy($scope.Form_Data[index]);
		if($scope.Form_Data_tobeadded.tax_AMT != 0  && $scope.Form_Data_tobeadded.payout_FLG == 'C'){
			$scope.Form_Data_tobeadded.taxAppl = true;
			populateCalcSrc();
		}else{
			$scope.Form_Data_tobeadded.taxAppl = false;
			$scope.Form_Data_tobeadded.taxApplSrc = "";	
		}
    }
    function populateCalcSrc(){
    	switch($scope.Form_Data_tobeadded.address_TYPE){
    		case "BANK_ACCOUNT" 			:  $scope.Form_Data_tobeadded.taxApplSrc = "VA";
    			break;
    		case "NETBANKING" 				:  $scope.Form_Data_tobeadded.taxApplSrc = "NB";
			   break;
    		case "OTHER_WALLETS" 			:  $scope.Form_Data_tobeadded.taxApplSrc = "OW";
			   break;
    		case "IMPS" 					:  $scope.Form_Data_tobeadded.taxApplSrc = "IP";
			   break;
    		case " FONEPAISA_WALLET" 		:  $scope.Form_Data_tobeadded.taxApplSrc = "WT";
			   break;
    		case "DEBIT_CARD_WITH_ATM" 		:  $scope.Form_Data_tobeadded.taxApplSrc = "AM";
			   break;
    		case "UPI" 						:  $scope.Form_Data_tobeadded.taxApplSrc = "UP";
			   break;
    		case "EMI" 						:  $scope.Form_Data_tobeadded.taxApplSrc = "EM";
			   break;
    		case "DEBIT_CARD" 				:  $scope.Form_Data_tobeadded.taxApplSrc = "DC";
			   break;
    		case "CREDIT_CARD" 				:  $scope.Form_Data_tobeadded.taxApplSrc = "CC";
			   break;
			default							:  $scope.Form_Data_tobeadded.taxApplSrc = "AA";
    	}
    }
	$scope.init = function(){
	};
	$('#auto').autocomplete({'source':
		$rootScope.dataX
	});
	$scope.SearchMerchant = function(){
	   var y = $rootScope.SearchMerchant($('#auto').val());
	}
	$scope.getMerchantName = function(){
	   if($scope.autoComplete){
			$rootScope.getMerchantInfo($('#auto').val());
			$timeout(function(){
				$scope.MerchantName = $rootScope.institutionName;
			},3000);
	   }
	};
	 $(function() {

		    function cb(start, end) {
		        $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
		    }
		    cb(moment().subtract(0, 'days'), moment());
		    $('#reportrange').daterangepicker({
		        ranges: {
		           'Today'		  : [moment(), moment()],
		           'Tomorrow'	  : [moment().add(1, 'days'), moment().add(1, 'days')],
		           'Next 7 Days'  : [ moment(),moment().add(6, 'days')],
		           'Next 30 Days' : [moment(),moment().add(29, 'days')],
		           'This Month'   : [moment().startOf('month'), moment().endOf('month')]
		        }
		    }, cb);

		});
	$scope.submitDate = function() {
		   $scope.Form_Data= [];
		   $("#errorBox").html(" ");
           $scope.payoutInq             		 = Object.create(null);
           var dates                        	 = $("#date_range").html().replace(" to ",",").split(",");
           $scope.payoutInq.from_date    		 = dates[0] + " 00:00:00";
           $scope.payoutInq.to_date      		 = dates[1] + " 23:59:59";
           var merch_id = $('#auto').val();
		   $scope.autoComplete = merch_id.includes(' ') ? false:true;
		   $scope.payoutInq.merchantId  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;

		   $scope.payoutInq.mdr_calculated       = true;
           var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/fetch/payoutDetail",
	   	        data : JSON.stringify($scope.payoutInq),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
				if(response.data.respCode == "7000") {
					$scope.Form_Data= response.data.tran_list;
					$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				}else{
					$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.loading = false;
	   	    }, function myError(response) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		        $scope.loading = false;
	   	    });
      };
      $scope.submitDate();
  	function modifyForm_Data_modal() {
		
		$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		if($scope.Form_Data_tobeadded.tdr==null || $scope.Form_Data_tobeadded.tdr==undefined){
			$scope.Form_Data_tobeadded.tdr = 0;
		}
		if(!RegExCompare('[0-9]\w*(.?[0-9]\w*)?',$scope.Form_Data_tobeadded.tdr)){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>Invalid amount please enter a valid tdr").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}else if($scope.Form_Data_tobeadded.tdr >= $scope.Form_Data_tobeadded.invoice_AMT){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>tdr should be less than invoice amount").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}else if($scope.Form_Data_tobeadded.tdr < 0 ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>tdr cannot be less than 0 ").removeClass("success-found  hidden").addClass("error-found ");
			return;
		}
        $scope.updData		             = Object.create(null);
        updList		             		 = [];
        updObj							 = Object.create(null);
        updObj.payment_reference         = $scope.Form_Data_tobeadded.payment_REFERENCE;
        updObj.tdr			         	 = $scope.Form_Data_tobeadded.tdr;
		if($scope.Form_Data_tobeadded.taxAppl){
			updObj.tax_applicable	     	 = "Y";
			updObj.tax_calc_source		     	 = $scope.Form_Data_tobeadded.taxApplSrc;
			if($scope.Form_Data_tobeadded.taxApplSrc == ""){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>Please select the source of fund for tax").removeClass("success-found  hidden").addClass("error-found ");
				return;
			}
		}else{
			updObj.tax_applicable	     	 = "N";
		}
        updList.push(updObj);
        $scope.updData.updList			 = updList;
        console.log(JSON.stringify($scope.updData));
        var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.M_loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/update/tdrandtax",
	   	        data : JSON.stringify($scope.updData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
				if(response.data.respCode == "0000") {
					$scope.Form_Data_tobeadded.merchant_PAYOUT_AMT = response.data.updList[0].merchant_payout_amt;
					$scope.Form_Data_tobeadded.tax_AMT			   = response.data.updList[0].tax_amt;
					$scope.Form_Data_tobeadded.payout_FLG 		   = 'C';
					$scope.Form_Data.splice($scope.modifyForm_data_index, 1);
			        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
			        $scope.Form_Data.splice($scope.modifyForm_data_index, 0,angular.copy($scope.Form_Data_tobeadded));
					$('#data_model_close').click();
				}else{
					$("#M_errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
				}
		            $scope.M_loading = false;
	   	    }, function myError(response) {
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    	console.log(JSON.stringify(response));
		        $scope.M_loading = false;
	   	    });
   };
      $scope.clear = function(name) {
		$('input[name='+name+']').val('');
      };
	
	function RegExCompare(reg,text){
			var regex = new RegExp(reg);
			return regex.test(text);
	}
}]);
