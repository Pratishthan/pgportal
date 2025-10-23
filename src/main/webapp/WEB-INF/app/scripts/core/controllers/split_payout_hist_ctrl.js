angular.module('theme.demos.split_payout_hist_ctrl', [])
.controller('split_payout_hist_ctrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$route','$compile', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,$compile) {
	$scope.init = function(){
		$scope.merchant_list =  Object.create(null);
		$scope.merchant_list.id = null;
		console.log("role is:::::"+$rootScope.p_role);
        console.log("instn class is:::::"+$rootScope.p_instnClass);
		if($rootScope.p_instnClass == undefined){
				$scope.p_instnClass = '04';
				console.log("TEST"+$scope.p_instnClass);
		}else{
				$scope.p_instnClass = $rootScope.p_instnClass;
		}
		$scope.merchant_id	= "";
		$rootScope.bindDataTable($("#tabletoolsAll"));
		$rootScope.tabletoolsAll.rows().remove().draw();
		$rootScope.tabletoolsAll.column(10).visible(false);
		  $($rootScope.tabletoolsAll.column(10).header()).addClass("noExport");
		  $("#remarks").hide();
		$scope.initializeDetailTable();
	};
		$rootScope.recompile = function() {
            $compile($(".relcomplieNeeded1"))($scope);
            $(".relcomplieNeeded1").removeClass("relcomplieNeeded1").addClass("compileDone");
			$compile($(".relcomplieNeeded"))($scope);
            $(".relcomplieNeeded").removeClass("relcomplieNeeded").addClass("compileDone");
        };
		$("#tabletoolsPayout").on('click', function(e) {
            $rootScope.recompile();
        });
	$scope.initializeDetailTable = function(){
			$rootScope.tabletoolsPayout_detail =  $("#tabletoolsPayoutDetail").DataTable();
			  new $.fn.dataTable.Buttons( $rootScope.tabletoolsPayout_detail, {
		            "buttons": [
		               "excel",
		               "csv",
			       "print",
		           ],
		           "aaSorting": []
		       });
		       $('#panel-tabletools1 #panel-ctrls').append($('#tabletoolsPayoutDetail_filter').addClass("pull-right"));
		       $('#panel-tabletools1 #panel-ctrls  #tabletoolsPayoutDetail_filter').find("label").addClass("panel-ctrls-center");
		       $('#panel-tabletools1 #panel-ctrls ').append("<i class='separator pull-right '></i>");
		       $('#panel-tabletools1 #panel-ctrls ').append($('#tabletoolsPayoutDetail_length').addClass("pull-right"));
		       $('#panel-tabletools1 #panel-ctrls  #tabletoolsPayoutDetail_length label').addClass("mb0");
		       $('#panel-tabletools1 #panel-ctrls ').append("<i class='separator pull-right '></i>");
		       $( $rootScope.tabletoolsPayout_detail.buttons().container()).appendTo('#panel-tabletools1 .panel-ctrls').addClass("pull-right mt10");
		   	
		       $('#panel-tabletools .panel-footer').append($(".dataTable+.row"));
		       $('.dataTables_paginate>ul.pagination').addClass("pull-right");
			   $("#hidden_table").addClass("hidden");
			   $rootScope.tabletoolsPayout_detail.column(14).visible(false);
			   $rootScope.tabletoolsPayout_detail.column(13).visible(false);
			   $rootScope.tabletoolsPayout_detail.column(1).visible(false);
			   $rootScope.tabletoolsPayout_detail.column(0).visible(false);
		}
		var fun_sucess = function(data){
			$('#auto').autocomplete({'source':
				data,
				"minLength": 2
			});
		};
		$scope.SearchMerchant = function(){
			$rootScope.SearchMerchant($('#auto').val(),fun_sucess);
		};
	$('input.toggle-vis').on( 'click', function (e) {
		/*
	        var column = $rootScope.tabletoolsAll.column( $(this).attr('data-column') );
	        column.visible( ! column.visible() );
		*/
			var data_column_number = $(this).attr('data-column');
			var column;
			if(data_column_number < 20){
			  column = $rootScope.tabletoolsAll.column($(this).attr('data-column'));
			}
			else{
				column = $rootScope.tabletoolsPayout_detail.column(data_column_number % 20);
			}
            column.visible(!column.visible());
	    });
$scope.transfer_type = {"N":"NEFT","I":"IMPS","X":"FUND TRANSFER","R":"RTGS"};
$scope.cr_dr_type = {"C":"Credit","I":"Debit"};
		$scope.submitDate = function(){
			$("#hidden_table").hide();
			if($scope.p_instnClass != "01" && $scope.p_instnClass != "04" && (split_instr_enabled==null || split_instr_enabled=="N")){
				$("#split").click();
				return;
			}
			var request_obj = Object.create(null);
			var dates = $("#date_range").html().replace(" to ", ",").split(",");
			request_obj.start_date = dates[0];
			request_obj.end_date   = dates[1];
			request_obj.exclude_merchant = $('#checkbox-ex').is(':checked');
			request_obj.merchant_id_list = [];
			var merch_id = $('#auto').val();
			if(merch_id != undefined){
					merch_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
					if (merch_id != undefined && merch_id != null && merch_id != "") {
						request_obj.merchant_id = merch_id;
					}
			}
			if($scope.merchant_list.id != null && $scope.merchant_list.id != "" ) {
				$scope.merchant_ids = $scope.merchant_list.id.split(",");
				for(var i = 0;i<$scope.merchant_ids.length;i++){
						request_obj.merchant_id_list.push($scope.merchant_ids[i]);
				}
			}
			$rootScope.tabletoolsAll.rows().remove().draw();
			$("#submit").prop('disabled', true);
			$rootScope.tabletoolsAll.buttons().disable();
	   	  console.log(JSON.stringify(request_obj));
	   	   var arr = window.location.pathname.split('/');
	   	   $scope.loading = true;
	   	   var path='/'+arr[1];
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/split/payout/inquire",
	   	        data : JSON.stringify(request_obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	    	$scope.loading = false;
				$("#submit").prop('disabled', false);
				$rootScope.tabletoolsAll.buttons().enable();
				console.log(JSON.stringify(response));
				console.log(response.data.tran_list);
				var tran_list = response.data.tran_list;
				$scope.u_data = response.data.tran_list;
				for(var i=0;i<tran_list.length;i++){
					$rootScope.tabletoolsAll.row.add(['',
													  get_formatted_data(tran_list[i].instn_id),
													  get_formatted_data(tran_list[i].beneficiary_name),
													  get_formatted_data(tran_list[i],LINK, FUNC_GET_SPLIT_PAYOUT_DETAIL_ON_AMT),
													  get_formatted_data(tran_list[i].payout_for_date,DATE),
													  get_formatted_data(tran_list[i].h2h_generation_ts,DATE),
													  get_formatted_data(tran_list[i].ben_bank_account_num),
													  get_formatted_data(tran_list[i].ifsc_code),
													  get_formatted_data($scope.cr_dr_type[tran_list[i].payment_amt_dr_cr_ind]),
													  get_formatted_data($scope.transfer_type[tran_list[i].transfer_type]),
													  '<span data-toggle="tooltip" class="relcomplieNeeded1" data-placement="left"'
													  +'tooltip-smart=true title= "'+get_formatted_data(tran_list[i].remarks)+'" tooltip-placement="left">...</span>',
											]).draw();
				}
				$rootScope.tabletoolsAll.on( 'order.dt search.dt', function () {
						$rootScope.tabletoolsAll.column(0, {search:'applied', order:'applied'}).nodes().each( function (cell, i) {
						cell.innerHTML = i+1;
						});
				}).draw();
			},function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				$("#submit").prop('disabled', false);
				$rootScope.tabletoolsAll.buttons().enable();
			});
		};
		//$scope.submitDate();
      $scope.fetch_detail = function(urn) {
		  $("#hidden_table").removeClass("hidden").show();
		  console.log("TEST"+urn);
          $("#payoutDetail_entries").css("display","block");
          $scope.URN_tobefetched = urn;
          $("html, body").animate({ scrollTop: $(document).height() }, 100);
          $timeout(function(){
                  for(var i=0;i<$scope.u_data.length;i++) {
                          if($scope.u_data[i].urn == urn){
                          $scope.Amount_tobefetched   = get_formatted_data($scope.u_data[i].payment_amt,AMOUNT,FUNC_GET_AMT);
                          $scope.merch_id_tobefetched = $scope.u_data[i].instn_id;
                          $scope.Payout_tobefetched   = get_formatted_data($scope.u_data[i].payout_for_date,DATE);
                          break;
                          }
                  }
          },1);
           $scope.payoutIndInq = Object.create(null);
                   $scope.payoutIndInq.instn_id     = $cookies['xinstn_id'];
                   $scope.payoutIndInq.device_id    = $cookies['xdevice_id'];
                   $scope.payoutIndInq.user_id      = $cookies['xuser_id'];
                   $scope.payoutIndInq.fmt_user_id  = $cookies['xfmt_user_id'];
                   $scope.payoutIndInq.token        = $cookies['xtoken'];
                   $scope.payoutIndInq.split_payout_reference   = urn;
				   $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                   console.log(JSON.stringify($scope.payoutIndInq));
                   var arr=window.location.pathname.split('/');
                   var path='/'+arr[1];
                   $scope.detail_loading = true;
					if($rootScope.tabletoolsPayout_detail.rows() != undefined && $rootScope.tabletoolsPayout_detail.rows() != null ){
						$rootScope.tabletoolsPayout_detail.rows().remove().draw();
						}
                   $http({
                        method : "POST",
                        url : path+"/split/payout/inquire/detail",
                        data : JSON.stringify($scope.payoutIndInq),
                        dataType: 'json'
                    }).then(function mySucces(response) {
						$scope.detail_loading = false;
                        console.log(JSON.stringify(response));
                        if(response.data.resp_code == "7000") {
									$scope.detail_data = response.data.tran_list;
									for(var i=0;i<$scope.detail_data.length;i++) {
											$rootScope.tabletoolsPayout_detail.row.add([
													get_formatted_data($scope.detail_data[i].bene_id),
													get_formatted_data($scope.detail_data[i].name),
													get_formatted_data($scope.detail_data[i].invoice_id,NOWRAP),
													get_formatted_data($scope.detail_data[i].payment_reference,NOWRAP),
													get_formatted_data(get_formatted_data($scope.detail_data[i].payment_date,DATE),NOWRAP),
													get_formatted_data($scope.detail_data[i].invoice_amt,AMOUNT),
													get_formatted_data($scope.detail_data[i].tdr,AMOUNT),
													get_formatted_data($scope.detail_data[i].tax_amt,AMOUNT),
													get_formatted_data($scope.detail_data[i].payout_amt,AMOUNT),
													get_formatted_data($scope.cr_dr_type[$scope.detail_data[i].dr_cr_ind]),
													get_formatted_data($scope.detail_data[i].nodal_or_virtual,DESCRIPTION,FUNC_GET_ACCOUNT_TYPE_MAP),
													get_formatted_data(get_formatted_data($scope.detail_data[i].payout_date,DATE),NOWRAP),
													get_formatted_data(get_formatted_data($scope.detail_data[i].payout_done_date,DATE),NOWRAP),
													get_formatted_data($scope.detail_data[i].store_id),
													get_formatted_data($scope.detail_data[i].address_type,NOWRAP)
								  ]).draw();
									}
									$compile($(".relcomplieNeeded"))($scope);
									$("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                                }else{
                                        $("#errorBox1").html("<i class='fa fa-warning'></i>"+response.data.response_message).removeClass("success-found hidden").addClass("error-found");
                                }
                    }, function myError(response) {
								$scope.detail_loading = false;
                                $("#errorBox1").html("<i class='fa fa-warning'></i>"+"Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                    });

      };
	  
	  $scope.showFullDetails = function(pg_id){
		  console.log("HELLO"+pg_id)
    	  $scope.sof = [];
    	  for(var i=0;i<$scope.detail_data.length;i++) {
				if($scope.detail_data[i].payment_reference == pg_id){
					console.log("found")
					var arr_text = $scope.detail_data[i].sof_dtls.split(";");
					var j = 0;
					if(arr_text.length>0){
						for(j=0;j<arr_text.length;j++){
							var detail_array_text= arr_text[j].split("|");
							$scope.sof[j]=Object.create(null);
							 if(detail_array_text[0]!=""){
                                 $scope.sof[j].sof = $rootScope.address_typeMap[detail_array_text[0]];
							 }else{
							 		$scope.sof[j].sof = "NA";
							 }
							 if(detail_array_text[1]!=""){
                                 $scope.sof[j].total = detail_array_text[1];
							 }else{
                                 $scope.sof[j].total = "NA";
							 }//tdr
							 if(detail_array_text[4]!=""){
                                 $scope.sof[j].tdr = detail_array_text[4];
							 }else{
                                 $scope.sof[j].tdr = "NA";
							 }//tdr tax
							 if(detail_array_text[5]!=""){
                                 $scope.sof[j].tax_on_tdr = detail_array_text[5];
							 }else{
                                 $scope.sof[j].tax_on_tdr = "NA";
							 }//conv_fee 
							 if(detail_array_text[6]!=""){
                                 $scope.sof[j].conv_fee = detail_array_text[6];
							 }else{
                                 $scope.sof[j].conv_fee = "NA";
							 }
							 $scope.sof[j].amount = parseFloat($scope.sof[j].total) - parseFloat($scope.sof[j].conv_fee);
							 if(isNaN($scope.sof[j].amount))
                             $scope.sof[j].amount = "NA";
						}
						if(j>1){
                            $scope.sof[j]=Object.create(null);
                            $scope.sof[j].sof = "Total";
                            $scope.sof[j].amount = 0.0;
                            $scope.sof[j].conv_fee = 0.0;
                            $scope.sof[j].total = 0.0;
                            for(var i=0;i<$scope.sof.length-1;i++){
                                    $scope.sof[j].sof = "Total";
                                    $scope.sof[j].amount += parseFloat($scope.sof[i].amount) ;
                                    $scope.sof[j].total += parseFloat($scope.sof[i].total);
                                    $scope.sof[j].conv_fee += parseFloat($scope.sof[i].conv_fee);
                                    }
                            }
                    }else{
                            $scope.sof[0]=Object.create(null);
                            $scope.sof[0].sof = "NA";
                            $scope.sof[0].amount = "NA";
                            $scope.sof[0].total = "NA";
                            $scope.sof[0].conv_fee = "N/A";
                    }
                    break;

				} 
			}
      };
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
}]);
