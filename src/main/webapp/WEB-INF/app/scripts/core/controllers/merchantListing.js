
angular.module('theme.demos.merchant_listing', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('merchantListingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {

    $scope.init = function(){
		$scope.tran_list		     =  [];
		$scope.v_d_rd				 = "view";
		var arr = window.location.pathname.split('/');
        $scope.projectName = '/' + arr[1];

	};
  $scope.merStatus = {
          "Options": [{
              Name: "All",
              ID: "All"
          },{
              Name: "Deactivated",
              ID: "Deactivated"
          },
          {
              Name: "Inactive",
              ID: "Inactive"
          },
          {
              Name: "Active",
              ID: "Active"
          } ]
      };
      $scope.status = $scope.merStatus.Options[0].ID;
	 $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv',
            'print',
			'excel']).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3)
	];

	  $scope.fetchUsers = function(action){

        	$scope.tran_list = [];
        	$("#errorBox").html("").addClass("hidden");

           var authData 			= Object.create(null);
          //  authData.req_instn_id	= 'BAGRI';
            if(action=='S'){
	            if(isEmpty($("#farmer_id").val())){
	        		$("#errorBox").html(get_formatted_data("Farmer Reg. No. is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
	        		return;
	        	}else if(RegExCompare($("#farmer_id").val(),'[^A-z0-9]')){
	        		$("#errorBox").html(get_formatted_data("Farmer  Reg. No. is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
	        		return;
	        	}
            	authData.req_fmt_user_id= $("#farmer_id").val();
            }else{
            //	var dates = $("#date_range").html().replace(" to ", ",").split(",");
          var  dates = $scope.date_range1.replace(" to ", ",").split(",");
                var from_date = dates[0] + " 00:00:00";
                var end_date = dates[1] + " 23:59:59";
            	if($scope.v_d_rd == "download"){
            		$scope.from_date = from_date;
		            $scope.end_date = end_date;
                $scope.merchantStatus= $scope.status;
		            $timeout(function() {
		                $("#dataDownload").submit()
		            }, 5);
					return;
					console.log("dow");
            	}else if($scope.v_d_rd == "view"){
            		authData.from_date = from_date;
		            authData.end_date  = end_date;
                authData.merStatus=$scope.status;
		            //authData.roles     = "014";
		            authData.max_records = 500;
		         }else{
					 return;
				 }
            }
        //log.info("request data:"+JSON.stringify(authData));
        console.log("request data:"+JSON.stringify(authData));
			var arr = window.location.pathname.split('/');
			var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/merchants/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log("res:"+JSON.stringify(response.data));

    			if(response.data.resp_code == "7000") {
	    			 if(response.data.merchants.length ==0){
	    			 	$("#errorBox").html(get_formatted_data("No Merchants for this criteria",MESSAGE,'',FAILURE)).removeClass("hidden");
	    			 }else {
	    			var mer_list = response.data.merchants;
	    			 	for(var i in mer_list){
	    			 		mer_list[i].registration_no = get_formatted_data(mer_list[i].registration_no);
                mer_list[i].merchant_id = get_formatted_data(mer_list[i].merchant_id);
	    			 		mer_list[i].merchant_name = get_formatted_data(mer_list[i].merchant_name);
	    			 		mer_list[i].mobile_no = get_formatted_data(mer_list[i].mobile_no);
	    			 		mer_list[i].bank_name = get_formatted_data(mer_list[i].bank_name);
	    			 		mer_list[i].ifsc_code = get_formatted_data(mer_list[i].ifsc_code);
	    			 		mer_list[i].account_no = get_formatted_data(mer_list[i].account_no);
                mer_list[i].status = get_formatted_data(mer_list[i].status);
	    			 		mer_list[i].created_at = get_formatted_data(mer_list[i].created_at,DATE);
	    			 	}
						$scope.tran_list = mer_list;

	    			 }
    			}else if(response.data.resp_code=="7021"){
    				$("#errorBox").html(get_formatted_data("No Merchant for this criteria",MESSAGE,'',FAILURE)).removeClass("hidden");
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    			}
				$scope.loading = false;
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        }
        function RegExCompare(text,reg) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
        $(function() {

          function cb(start, end) {
              $scope.date_range1 = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');
              $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
            // $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
          }
          cb(moment().subtract(0, 'days'), moment());
          $timeout(function(){
          //  if($scope.ext_merch){
              cb(moment(new Date("01/01/2018")), moment());
          //  }
        },50);

          $('#reportrange').daterangepicker({
              ranges: {
                  'Today': [moment(), moment()],
                  'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
                  'Last 7 Days': [moment().subtract(6, 'days'), moment()],
                  'Last 30 Days': [moment().subtract(29, 'days'), moment()],
                  'This Month': [moment().startOf('month'), moment().endOf('month')],
                  'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
              }
          }, cb);
      });

}]);
