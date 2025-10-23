angular.module('theme.demos.ExpectedReconController', ['datatables', 'datatables.buttons'])
    .controller('ExpectedReconController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {

    	$scope.init =function(){
    		$scope.epg_id_to_be_fetched = "";
    		$scope.epg_name_to_be_fetched = "";
    		$scope.expected_date_pg_for = "";
    		$scope.epg_id = "";
    		$scope.expecetd_amt = "0.00";
    		$scope.epg_tran_list = [];
    		$scope.pg_tran_list = [];
    		$scope.inb_tran_list = [];
    		$scope.pg_id_based_data = false;
    		$scope.more_exists_epg = false;
    		$scope.more_exists_pg = false;
    		$scope.induvidual_data = false;
    		$scope.pg_based_data  = false;
    		$scope.ind_epg_id_to_be_fetched = "";
    		$scope.ind_epg_name_to_be_fetched = "";
    		$scope.ind_pg_id_to_be_fetched = "";
    		$scope.refresh_epg_id_list();
    	}
    	$scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv'
    						,'print','excel']).withPaginationType('full_numbers').withOption('order'
    						, []).withOption('info', true).withOption('bFilter',
    						true).withOption('paging', true).withOption('responsive', true);
    	$scope.dtColumnDefs = [
    		DTColumnDefBuilder.newColumnDef(0),
    		DTColumnDefBuilder.newColumnDef(1),
    		DTColumnDefBuilder.newColumnDef(2),
    		DTColumnDefBuilder.newColumnDef(3),
    		DTColumnDefBuilder.newColumnDef(4)
    	];
    	$scope.dtOptions1 = DTOptionsBuilder.newOptions().withButtons(['csv'
					,'print','excel']).withPaginationType('full_numbers').withOption('order'
					, []).withOption('info', true).withOption('bFilter',
					true).withOption('paging', true).withOption('responsive', true);
    	$scope.dtColumnDefs1 = [
    		DTColumnDefBuilder.newColumnDef(0),
    		DTColumnDefBuilder.newColumnDef(1),
    		DTColumnDefBuilder.newColumnDef(2),
    		DTColumnDefBuilder.newColumnDef(3),
    		DTColumnDefBuilder.newColumnDef(4)
    	];
    	$scope.dtOptions2 = DTOptionsBuilder.newOptions().withButtons(['csv'
						,'print','excel']).withPaginationType('full_numbers').withOption('order'
					, []).withOption('info', true).withOption('bFilter',
					true).withOption('paging', true).withOption('responsive', true);
    	$scope.dtColumnDefs2 = [
    		DTColumnDefBuilder.newColumnDef(0),
    		DTColumnDefBuilder.newColumnDef(1),
    		DTColumnDefBuilder.newColumnDef(2),
    		DTColumnDefBuilder.newColumnDef(3),
    		DTColumnDefBuilder.newColumnDef(4)
    	];
    	
    	 $scope.refresh_epg_id_list = function() {
          	$scope.loading = true;
             $scope.epg_id_list = [];
             var url = window.location.href;
             var arr = window.location.pathname.split('/');
             var path = '/' + arr[1];
             $scope.EPGIDReqData = Object.create(null);
             $http({
                 method: "POST",
                 url: path + "/epgid/list",
                 data: JSON.stringify($scope.EPGIDReqData),
                 dataType: 'json'
             }).then(function mySuccess(response) {
                 if (response.data.resp_code == "7000") {
                     $scope.loading = false;
                     $scope.epg_id_list = response.data.epg_details;
                     
                     $scope.epg_id_list.sort(function(x,y){ 
      					 var a = String(x.epg_id).toUpperCase(); 
      					 var b = String(y.epg_id).toUpperCase(); 
      						 if (a > b) 
         					 return 1 
       						 if (a < b) 
          					 return -1 
       						 return 0; 
    					 }); 
                 }
             }, function myError(response) {
                 $("#errorBox").html("<i class='fa fa-warning'></i>" + " Unable to fetch EPG Id ").removeClass("success-found  hidden").addClass("error-found ");
                 $timeout(function() {
                     $scope.loading = false;
                 });
             });
         };
    	
    	$scope.fetchEpgRecs =function(fetch_next){
    		clearError("errorBoxEPG");
    		if(!fetch_next){
    			$scope.epg_tran_list 					= [];
    			$scope.fetchEpg_recs 					= {};
    			$scope.fetchEpg_recs.consolidate_on_epg = "Y";
    			$scope.fetchEpg_recs.epg_id 			= $scope.epg_id;
    			$scope.fetchEpg_recs.from_date 			= $scope.date_range_start +" 00:00:00";
    			$scope.fetchEpg_recs.end_date 			= $scope.date_range_end    +" 23:59:59";
    		}else{
    			$scope.more_exists_loading_epg = true;
    		}
    		$scope.pg_id_based_data = false;
    		$scope.induvidual_data = false;
    		$scope.more_exists_epg = false;
    		$scope.loading_epg = true;
    		$rootScope.CommonServerCall($scope.fetchEpg_recs,'/consolidated/expected/funds/list',$scope.epgDataFetchSuccess,
    				$scope.epgData_failure);
    	}
    	$scope.epgDataFetchSuccess = function(data){
    		var print_list = data.requests;
			for(i in data.requests){
				print_list[i].excp_payment_date_for = get_formatted_data(print_list[i].excp_payment_date,DATE);
				print_list[i].invoice_amt_for = get_formatted_data(print_list[i].invoice_amt,AMOUNT);
				print_list[i].tran_amt_for = get_formatted_data(print_list[i].tran_amt,AMOUNT);
				print_list[i].expected_amt_for = get_formatted_data(print_list[i].expected_amt,AMOUNT);
				print_list[i].chrg_amt_for = get_formatted_data(print_list[i].chrg_amt,AMOUNT);
				print_list[i].chrg_tax_amt_for = get_formatted_data(print_list[i].chrg_tax_amt,AMOUNT);
			}
			if(data.more_exists =='Y'){
				$scope.more_exists_epg = true;
				$scope.fetchEpg_recs.last_index = data.last_index;
			}
			if($scope.epg_tran_list.length == 0){
				$scope.epg_tran_list = print_list;
			}else{
				$scope.epg_tran_list = $scope.epg_tran_list.concat(print_list);
			}
			$scope.loading_epg = false;
			$scope.more_exists_loading_epg = false;
    	}
    	$scope.epgData_failure = function(data){
    		showError("errorBoxEPG",data.resp_msg);
    	}
    	
    	
    	$scope.fetchPgRecs =function(fetch_next,epg_id,expected_date,epg_name){
    		clearError("errorBoxEPG");
    		if(!fetch_next){
    			$scope.pg_tran_list = [];
    			$scope.fetchPg_recs = {};
    			$scope.fetchPg_recs.consolidate_on_epg = "N";
    			$scope.fetchPg_recs.epg_id = epg_id;
    			$scope.fetchPg_recs.from_date = expected_date +" 00:00:00";
    			$scope.fetchPg_recs.end_date  = expected_date +" 23:59:59";
    			$scope.epg_id_to_be_fetched = epg_id;
    			$scope.epg_name_to_be_fetched = epg_name;
    			$scope.expected_date_pg_for = get_formatted_data(expected_date,DATE);
    		}else{
    			$scope.more_exists_loading_pg = true;
    		}
    		$scope.pg_id_based_data = true;
    		$scope.induvidual_data = false;
    		$scope.more_exists_pg = false;
    		$scope.loading_pg = true;
    		$rootScope.CommonServerCall($scope.fetchPg_recs,'/consolidated/expected/funds/list',$scope.pgDataFetchSuccess,
    				$scope.epgData_failure);
    	}
    	$scope.pgDataFetchSuccess = function(data){
    		var print_list = data.requests;
			for(i in data.requests){
				print_list[i].excp_payment_date_for = get_formatted_data(print_list[i].excp_payment_date,DATE);
				print_list[i].invoice_amt_for = get_formatted_data(print_list[i].invoice_amt,AMOUNT);
				print_list[i].tran_amt_for = get_formatted_data(print_list[i].tran_amt,AMOUNT);
				print_list[i].expected_amt_for = get_formatted_data(print_list[i].expected_amt,AMOUNT);
				print_list[i].chrg_amt_for = get_formatted_data(print_list[i].chrg_amt,AMOUNT);
				print_list[i].chrg_tax_amt_for = get_formatted_data(print_list[i].chrg_tax_amt,AMOUNT);
			}
			if(data.more_exists =='Y'){
				$scope.more_exists_pg = true;
				$scope.fetchPg_recs.last_index = data.last_index;
			}
			if($scope.pg_tran_list.length == 0){
				$scope.pg_tran_list = print_list;
			}else{
				$scope.pg_tran_list = $scope.pg_tran_list.concat(print_list);
			}
			$scope.loading_pg = false;
			$scope.more_exists_loading_pg = false;
    	}
    	$scope.epgData_failure = function(data){
    		showError("errorBoxPG",data.resp_msg);
    	}
    	
    	$scope.fetchIndRecs =function(fetch_next,pg_based_fetch,epg_id,expected_date,epg_name,pg_id){
    		clearError("errorBoxInd");
    		if(!fetch_next){
    			$scope.ind_tran_list = [];
    			$scope.fetch_ind_recs = {};
    			if(pg_based_fetch){
    				$scope.pg_based_data = true;
    				$scope.fetch_ind_recs.pg_id = pg_id;
    				$scope.ind_pg_id_to_be_fetched = pg_id;
    			}else{
    				$scope.pg_based_data = false;
    				$scope.pg_id_based_data = false;
        			$scope.fetch_ind_recs.epg_id = epg_id;
    			}
    			$scope.fetch_ind_recs.consolidate_on_epg = "N";
    			$scope.fetch_ind_recs.from_date = expected_date +" 00:00:00";
    			$scope.fetch_ind_recs.end_date  = expected_date +" 23:59:59";
    			$scope.ind_epg_id_to_be_fetched = epg_id;
    			$scope.ind_epg_name_to_be_fetched = epg_name;
    			$scope.ind_expected_date_for = get_formatted_data(expected_date,DATE);
    		}else{
    			$scope.more_exists_loading_ind = true;
    		}
    		$scope.induvidual_data = true;
    		$scope.more_exists_ind = false;
    		$scope.loading_ind = true;
    		$rootScope.CommonServerCall($scope.fetch_ind_recs,'/individual/expected/funds/list',$scope.indDataFetchSuccess,
    				$scope.ind_Data_failure);
    	}
    	$scope.indDataFetchSuccess = function(data){
    		var print_list = data.requests;
			for(i in data.requests){
				print_list[i].payment_date_for = get_formatted_data(print_list[i].payment_date,DATE);
				print_list[i].invoice_amt_for = get_formatted_data(print_list[i].invoice_amt,AMOUNT);
				print_list[i].tran_amt_for = get_formatted_data(print_list[i].tran_amt,AMOUNT);
				print_list[i].expected_amt_for = get_formatted_data(print_list[i].expected_amt,AMOUNT);
				print_list[i].chrg_amt_for = get_formatted_data(print_list[i].chrg_amt,AMOUNT);
				print_list[i].chrg_tax_amt_for = get_formatted_data(print_list[i].chrg_tax_amt,AMOUNT);
				print_list[i].charge_to_merch_for = get_formatted_data(print_list[i].tdr+print_list[i].fee,AMOUNT);
				print_list[i].charge_tax_merch_for = get_formatted_data(print_list[i].tax_amt+print_list[i].fee_tax,AMOUNT);
				print_list[i].dr_cr_ind_for  = print_list[i].dr_cr_ind == 'C' ?'Credit':'Debit';
			}
			if(data.more_exists == 'Y'){
				$scope.more_exists_ind = true;
				$scope.fetch_ind_recs.last_index = data.last_index;
			}
			if($scope.ind_tran_list.length == 0){
				$scope.ind_tran_list = print_list;
			}else{
				$scope.ind_tran_list = $scope.ind_tran_list.concat(print_list);
			}
			$scope.loading_ind = false;
			$scope.more_exists_loading_ind = false;
    	}
    	$scope.ind_Data_failure = function(data){
    		showError("errorBoxInd",data.resp_msg);
    	}
        $(function() {

            function cb(start, end) {
                $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
                $scope.date_range_start = start.format('YYYY-MM-DD'); 
     	    	$scope.date_range_end   = end.format('YYYY-MM-DD');
            }
            cb(moment().subtract(0, 'days'), moment());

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