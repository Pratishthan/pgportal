angular.module('theme.demos.payout_transaction_ctrl', [])
   .controller('payout_transaction_ctrl', ['$scope', '$rootScope','$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $rootScope,$theme, $http, $cookies, $rootScope, $timeout){
	   $scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($scope.merchant_name);
	   };
	   $scope.init = function(){
		   $scope.merchant_name = "";
		   $scope.u_data = [];
		   $rootScope.bindDataTable($("#tabletoolsPayout"));
		   $("a.dt-button.buttons-excel.buttons-html5").hide();
		   $("a.dt-button.buttons-csv.buttons-html5").hide();
		   $("a.dt-button.buttons-print").hide();
	   };
	   $('input.toggle-vis').on( 'click', function (e) {
	        var column = $rootScope.tabletoolsPayout.column( $(this).attr('data-column') );
	        column.visible( ! column.visible() );
	    });
	   $scope.merchants = $rootScope.merchants; 
	   $('#auto').autocomplete({'source':
		$rootScope.dataX
		});
		$scope.cr_or_dr_type_map = {"C":"Credit","D":"Debit"};
		$scope.account_type_map = {"N":"Nodal","Y":"Escrow"};
		$scope.submitClicked = function(){
		   $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		   $scope.payout 					= Object.create(null);
		   $scope.payout.fmt_user_id 		= $cookies['xfmt_user_id'];
		   $scope.payout.instn_id 			= $cookies['xinstn_id'];
		   $scope.payout.token 				= $cookies['token'];
		   $scope.payout.utr_number 		=  $scope.utr_number === undefined ? null :$scope.utr_number;
		   $scope.payout.type				= 'T';
		   var dates                        = $("#date_range").html().replace(" to ",",").split(",");
		   console.log($("#date_range").html());
		   var date1 = $scope.payout.payout_start_date 	= dates[0] + " 00:00:00";
		   var date2 = $scope.payout.payout_end_date 	= dates[1] + " 23:59:59";
		   var d1 = new Date();
		   var d2 = new Date();
		   d1.setDate(parseInt(date1.split("-")[2]));
		   d2.setDate(parseInt(date2.split("-")[2]));
		   d1.setMonth(parseInt(date1.split("-")[1])-1);
		   d2.setMonth(parseInt(date2.split("-")[1])-1);
		   d1.setYear(parseInt(date1.split("-")[0]));
		   d2.setYear(parseInt(date2.split("-")[0]));
		   console.log((d2-d1)%(60*60*24*1000));
		   console.log((d2-d1)/(60*60*24*1000));
		   var merch_id = $('#auto').val();
		   $scope.autoComplete = merch_id.includes(' ') ? false:true;
		   var has_merchant = false;
		   if(merch_id !== undefined && merch_id !== ""){
			   has_merchant = true;
			   $scope.payout.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
		   }
		   if($scope.merchant_list != undefined && $scope.merchant_list != ""){
			   has_merchant = true;
				$scope.payout.merchant_list = $scope.merchant_list.split(",");
				if($scope.payout.merchant_list.length > 1){
					has_merchant = false;
				}
			}
			if(document.getElementsByName("criteria")[1].checked && has_merchant == true){
       			if((d2-d1)/(60*60*24*1000) > 365){
    				$("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.1em'>Please enter date range within one year</span>").removeClass("success-found  hidden").addClass("error-found ");
    				return;
    		   }
		   }
		   else{
			   if((d2-d1)/(60*60*24*1000) > 30){
					$("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.1em'>Please enter date range within one month</span>").removeClass("success-found  hidden").addClass("error-found ");
					return;
			   }
		   }
			$scope.loading = true;
			var arr=window.location.pathname.split('/');
			var path='/'+arr[1];
			if($rootScope.tabletoolsPayout!==undefined){
				$rootScope.tabletoolsPayout.rows().remove().draw();
			}
			console.log(JSON.stringify($scope.payout));
			$("input").prop('disabled', true);
			$http({
	   	        method : "POST",
	   	        url : path+"/Payout/indInq",
	   	        data : JSON.stringify($scope.payout),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
				$scope.loading = false;
				$("input").prop('disabled', false);
				console.log(JSON.stringify(response.data.tran_detail_list));
				$scope.data = [];
				if(response.data.response_code == "0000"){
					for(var i=0;i<response.data.tran_detail_list.length;i++){
						response.data.tran_detail_list[i].nodal_or_escrow_acct = $scope.account_type_map[response.data.tran_detail_list[i].nodal_or_escrow_acct];
						response.data.tran_detail_list[i].nodal_or_escrow_acct = response.data.tran_detail_list[i].nodal_or_escrow_acct == null ?"N/A":response.data.tran_detail_list[i].nodal_or_escrow_acct;
						response.data.tran_detail_list[i].tdr_amt =  parseFloat(response.data.tran_detail_list[i].tdr_amt).toFixed(2);
						response.data.tran_detail_list[i].invoice_amt =  parseFloat(response.data.tran_detail_list[i].invoice_amt).toFixed(2);
						response.data.tran_detail_list[i].tdr_tax_amt =  parseFloat(response.data.tran_detail_list[i].tdr_tax_amt).toFixed(2);
						response.data.tran_detail_list[i].convenience_fee =  parseFloat(response.data.tran_detail_list[i].convenience_fee).toFixed(2);
						response.data.tran_detail_list[i].payout_amt =  parseFloat(response.data.tran_detail_list[i].payout_amt).toFixed(2);
						//response.data.tran_detail_list[i].customer_ref = (response.data.tran_detail_list[i].customer_ref == null || response.data.tran_detail_list[i].customer_ref == "")?response.data.tran_detail_list[i].consumer_ID :"";
						//response.data.tran_detail_list[i].consumer_id = (response.data.tran_detail_list[i].consumer_id == null) ? "" :response.data.tran_detail_list[i].consumer_id;
						response.data.tran_detail_list[i].fp_tran_id = (response.data.tran_detail_list[i].fp_tran_id == null) ?"":response.data.tran_detail_list[i].fp_tran_id;
						//response.data.tran_detail_list[i].dr_or_cr = $scope.cr_or_dr_type_map[response.data.tran_detail_list[i].dr_or_cr];
						$scope.data.push(response.data.tran_detail_list[i]);
					}
					if(document.getElementsByName("criteria")[1].checked){
                                		$scope.download_clicked();
                                		$("#panel-tabletools").css("display","none");
                                		$("#coler_match").hide();
                   	}
           			if(document.getElementsByName("criteria")[0].checked){
                 		 	$scope.view_clicked();
                  			$("#panel-tabletools").css("display","block");
                  			$("#coler_match").show();

           			}
				}
			}, function myError(response) {
				$("input").prop('disabled', false);
				$scope.loading = false;
			if(document.getElementsByName("criteria")[1].checked){
                                		$scope.download_clicked();
                                		$("#panel-tabletools").css("display","none");
                                		$("#coler_match").hide();
                   			}
           			if(document.getElementsByName("criteria")[0].checked){
                 		 	$scope.view_clicked();
                  			$("#panel-tabletools").css("display","block");
                  			$("#coler_match").show();

           			}
				$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.response_message).removeClass("success-found  hidden").addClass("error-found ");
				console.log(JSON.stringify(response));
			});
	   };
	   $scope.submitClicked();
	     $(function() {
    function cb(start, end) {
        $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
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
	
	$scope.download_clicked = function() {
    var csv = 'merchant_id,merchant_name,store_id,fp_tran_id,consumer_id,invoice_id,invoice_date,invoice_amt,tdr_amt,tdr_tax_amt,convenience_fee,payout_amt,payout_date,settlement_date,cr_or_dr,source_of_fund,acct_type,card_number,remarks\n';
    /*data.forEach(function(row) {
            csv += row.merchant_id.join(',');
            csv += "\n";
    });*/
	for(var i = 0;i<$scope.data.length;i++){
		$scope.data[i].customer_ref = ($scope.data[i].customer_ref == null) ? $scope.data[i].consumer_id :$scope.data[i].customer_ref;
		$scope.data[i].customer_ref = ($scope.data[i].customer_ref == null) ? " ":$scope.data[i].customer_ref;
		csv += $scope.data[i].merchant_id +','+$scope.data[i].merchant_name+','+$scope.data[i].store_id+','+$scope.data[i].fp_tran_id+','+$scope.data[i].customer_ref+','+$scope.data[i].invoice_id+ ','+$rootScope.getFormattedDate($scope.data[i].invoice_date)+','+$scope.data[i].invoice_amt+
		','+$scope.data[i].tdr_amt+','+$scope.data[i].tdr_tax_amt+','+$scope.data[i].convenience_fee+','+$scope.data[i].payout_amt+','+ $rootScope.getFormattedDate($scope.data[i].payout_date)+','+ 
		$rootScope.getFormattedDate($scope.data[i].settlement_date) +','+ $scope.data[i].dr_or_cr+','+ $rootScope.address_typeMap[$scope.data[i].source_of_fund]+','+ $scope.data[i].nodal_or_escrow_acct+','+
		$scope.data[i].dispaly_number+','+ $scope.data[i].remarks +'\n';
	}
    var hiddenElement = document.createElement('a');
    hiddenElement.href = 'data:text/csv;charset=utf-8,' + encodeURI(csv);
    hiddenElement.target = '_blank';
    hiddenElement.download = 'payout_transaction.csv';
    hiddenElement.click();
	};
	$scope.view_clicked = function(){
		var table = $rootScope.tabletoolsPayout;
		if(table !== undefined){
			table.rows().remove().draw();
			for(var i=0;i<$scope.data.length;i++){
				$scope.data[i].customer_ref = ($scope.data[i].customer_ref == null) ? $scope.data[i].consumer_id :$scope.data[i].customer_ref;
				$scope.data[i].customer_ref = ($scope.data[i].customer_ref == null) ? " ":$scope.data[i].customer_ref;
				table.row.add([
								'<span style="white-space: nowrap">'+$scope.data[i].fp_tran_id+'</span>',
								'<span style="white-space: nowrap">'+$scope.data[i].customer_ref+'</span>',
								'<span style="white-space: nowrap">'+$scope.data[i].invoice_id+'</span>',
								'<span style="white-space: nowrap">'+$rootScope.getFormattedDate($scope.data[i].invoice_date)+'</span>',
								'<span class="pull-right">'+$rootScope.changeCurrencyFormat($scope.data[i].invoice_amt)+'</span>',
								'<span class="pull-right">'+$rootScope.changeCurrencyFormat($scope.data[i].tdr_amt)+'</span>',
								'<span class="pull-right">'+$rootScope.changeCurrencyFormat($scope.data[i].tdr_tax_amt)+'</span>',
								'<span class="pull-right">'+$rootScope.changeCurrencyFormat($scope.data[i].convenience_fee)+'</span>',
								'<span class="pull-right">'+$rootScope.changeCurrencyFormat($scope.data[i].payout_amt)+'</span>',
								$rootScope.getFormattedDate($scope.data[i].settlement_date),
								$scope.data[i].dr_or_cr,
								$rootScope.address_typeMap[$scope.data[i].source_of_fund],
								$scope.data[i].nodal_or_escrow_acct,
								$scope.data[i].store_id,
								$scope.data[i].dispaly_number,
								$scope.data[i].remarks
							]).draw();	
			}
			$timeout(function(){
					$("#checkbox-1").click();
					$("#checkbox-1").click();
			},100);
		}
	};
	$scope.data = [];
   }]); 
	   
