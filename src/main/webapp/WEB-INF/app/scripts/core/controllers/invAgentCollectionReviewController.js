angular.module('theme.demos.invoice_agent_collection_review',  ['datatables', 'datatables.buttons'])
.controller('invAgentCollReviewController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder', '$compile', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder, $compile) {
	$scope.loading = false;
	
	$scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
		extend: 'csv',
		exportOptions: {
			columns: ['th:not(.noExport)']
		}
	},
	{
		extend: 'print',
		exportOptions: {
			columns: ['th:not(.noExport)']
		}
	},
	{
		extend: 'excel',
		exportOptions: {
			columns: ['th:not(.noExport)']
		}
	}
	]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('destroy', true).withOption('paging', true).withOption('responsive', true).withOption('order', []);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(2).withOption('type', 'date-sort'),
		DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4),
		DTColumnDefBuilder.newColumnDef(5),
		DTColumnDefBuilder.newColumnDef(6),
		DTColumnDefBuilder.newColumnDef(7),
		DTColumnDefBuilder.newColumnDef(8)
	];
	$scope.init = function() {
		$scope.loading = false;
		
		$scope.party_reqd = true;
		$scope.party_id = "";
		$scope.parties =  [];
		
		$scope.party_disable_flag = false;
			
		$rootScope.fetchAgentList($scope,"agent_id","errorBox","agent_id","loading");
		
		$scope.coll_instr_list = [];
		$scope.coll_status = "";
	};
	
	 $scope.clearForm = function() {
		 $scope.agent_id = "";
		 $scope.coll_status = "";
		 $scope.coll_instr_list = [];
		 $scope.date_range = cb(moment().subtract(0, 'days'), moment());
		 $('#reportrange').daterangepicker(date_values.date_range, cb); 
     }
							
	$scope.searchPymtInstr = function (more_exists) {
		
		clearError("errorBox");
		$scope.more_exists = false;
		if(more_exists){
			$scope.more_exists_loading = true;
		}else{
			$scope.coll_instr_list 	  	= [];
			$scope.reqData 			   	= {};
			$scope.reqData.from_date   	= $scope.date_range_start;
			$scope.reqData.end_date    	= $scope.date_range_end;
			$scope.reqData.agent_id    	= $("#agent_id").val();
			$scope.reqData.coll_status 	= $scope.coll_status;			
		}
		
		$scope.loading = true;
		console.log("reqData : " + JSON.stringify($scope.reqData));
		
		var url = "/invoice/collection/instr/list";
		
		$rootScope.CommonServerCall($scope.reqData, url, $scope.searchCollInstrSuccess, $scope.searchCollInstrFailure);
	};
	
	$scope.searchCollInstrSuccess = function(responseData) {
		if(responseData.resp_code == "7000") {
			var collInstrListData = responseData.requests;
			for (var i in collInstrListData) {
				collInstrListData[i].submission_date_for = get_formatted_data(collInstrListData[i].submission_date,DATE);
				collInstrListData[i].verification_date_for = get_formatted_data(collInstrListData[i].verification_date,DATE);
				collInstrListData[i].cash_amt_tobe_collected_for = get_formatted_data(collInstrListData[i].cash_amt_tobe_collected,AMOUNT,FUNC_GET_AMT_WITH);
				collInstrListData[i].cash_amt_collected_for = get_formatted_data(collInstrListData[i].cash_amt_collected,AMOUNT,FUNC_GET_AMT_WITH);
				collInstrListData[i].chq_amt_for = get_formatted_data(collInstrListData[i].chq_amt,AMOUNT,FUNC_GET_AMT_WITH);
				collInstrListData[i].pg_amt_for = get_formatted_data(collInstrListData[i].pg_amt,AMOUNT,FUNC_GET_AMT_WITH);
				collInstrListData[i].account_amt_for = get_formatted_data(collInstrListData[i].account_amt,AMOUNT,FUNC_GET_AMT_WITH);
			}
			if(collInstrListData.length >= 20){
				$scope.coll_instr_list= $scope.coll_instr_list.concat(collInstrListData);
            }else{
                $timeout(function() {
                	$scope.coll_instr_list= $scope.coll_instr_list.concat(collInstrListData);
                }, 50);
            }
			if (responseData.more_exists == "Y") {
				$scope.last_index = responseData.last_index;
                $scope.more_exists = true;
            }
			$scope.more_exists = false;
			$scope.loading = false;
			$scope.more_exists_loading = false;
		} else {
			if($scope.coll_instr_list.length == 0){
				if(isEmpty(responseData.resp_msg)) {
					showError("errorBox","Payments could not be fetched successfully.");
				} else {
					showError("errorBox",responseData.resp_msg);
				}
				$scope.loading = false;
			}
		}
	};
	
	
	$scope.fetchCollData = function(index,mode){
		clearError("M_errorBox");
		console.log(" fetch data for "+index+" with ref "+JSON.stringify($scope.coll_instr_list));
		$scope.mode		    		= mode;
		$scope.CollFetched  		= $scope.coll_instr_list[index];
		$scope.showSplitUps 		= false;
		$scope.tot_cash_denom 	= 0;
		$scope.tot_cash_denom_for = get_formatted_data(0,AMOUNT,FUNC_GET_AMT);
		$scope.remarks 		 	= "";
		$scope.alertBoxError 	= "";
		$scope.alertBoxType  	= "";
		$scope.force_flag   	 	= "N";
		$scope.submitted     	= false;
		$scope.pmt_instr_list 	= [];
		$scope.chq_instr_list 	= [];
		$scope.requests 	  		= [];
		$scope.inv_instr_list 	= [];
		$scope.cons_amts			= {};
		var reqData 				=  {};
		reqData.coll_ref      	= $scope.CollFetched.coll_ref;
		reqData.agent_id		   	= $scope.CollFetched.agent_fmt_id;
		$scope.M_loading 	    	= true;
		console.log("req data "+JSON.stringify(reqData));
		$rootScope.CommonServerCall(reqData,'/inv/instr/coll/data',$scope.invCollData, $scope.resp_failure);
	}
	$scope.invCollData = function(response){
		 if(response.resp_code == '7000'){
			 $scope.cons_amts = response.cons_amts;
			 $scope.cons_amts.total_pymt_amt_for = get_formatted_data($scope.cons_amts.total_pymt_instr_amt,AMOUNT,FUNC_GET_AMT);
			 $scope.cons_amts.total_cash_amt_for = get_formatted_data($scope.cons_amts.total_cash_amt,AMOUNT,FUNC_GET_AMT);
			 $scope.cons_amts.total_cheque_amt_for = get_formatted_data($scope.cons_amts.total_cheque_amt,AMOUNT,FUNC_GET_AMT);
			 $scope.cons_amts.total_pg_amt_for = get_formatted_data($scope.cons_amts.total_pg_amt,AMOUNT,FUNC_GET_AMT);
			 $scope.cons_amts.total_account_amt_for = get_formatted_data($scope.cons_amts.total_account_amt,AMOUNT,FUNC_GET_AMT);
			 var requests = response.requests;
			 var inv_instr_list = [];
			 $scope.pmt_instr_list = [];
			 $scope.chq_instr_list = [];
			 for(i in requests){
				 requests[i].pmt_instr_orig_amt_for = get_formatted_data(requests[i].pmt_instr_orig_amt,AMOUNT,FUNC_GET_AMT_WITH);
				 requests[i].pmt_instr_total_amt_for = get_formatted_data(requests[i].pmt_instr_orig_amt+requests[i].wallet_amt,AMOUNT,FUNC_GET_AMT_WITH);
				 if(requests[i].pmt_mode == 'Q'){
					 console.log(requests[i].addnl_info);
					 requests[i].addnl_info_for     = JSON.parse(requests[i].addnl_info);
					 $scope.chq_instr_list.push(requests[i]);
				 }
				 $scope.pmt_instr_list.push(requests[i].pmt_instr_id);
				 for(j in requests[i].inv_data){
					 var inv_data = {};
					 inv_data.inv_id = requests[i].inv_data[j].inv_id;
					 inv_data.buyer_name = requests[i].buyer_name;
					 inv_data.inv_ref = requests[i].inv_data[j].inv_ref;
					 inv_data.inv_instr_amt = requests[i].inv_data[j].inv_instr_amt;
					 inv_data.inv_instr_amt_for = get_formatted_data(inv_data.inv_instr_amt,AMOUNT,FUNC_GET_AMT);
					 inv_instr_list.push(inv_data);
				 }
			 }
			 console.log("data created");
			 $scope.requests 	 	= requests;
			 $scope.inv_instr_list   = inv_instr_list;
			 $scope.showSplitUps 	= true;
			 var deno           		= JSON.parse($scope.CollFetched.cash_deno_submitted);
			 for(k in deno){
				 deno[k].value_sub     = deno[k].value;
			 }
			 console.log("deno "+JSON.stringify(deno));
			 $scope.denominatons	= deno;
			 $scope.recalc();
			 if($scope.mode == 'V'){
				 $scope.view_rss_form(); 
			 }
		 }else{
			 showError("M_errorBox",response.resp_msg);
		 }
		 $scope.M_loading = false;
	}
	
	$scope.resp_failure = function(response){
		showError("M_errorBox","Internal Server Error");
		$scope.M_loading = false;
	}
	$scope.recalc  = function(){
		var total = 0;
		for (i in $scope.denominatons){
			if(isNaN($scope.denominatons[i].value_sub) ||  $scope.denominatons[i].value_sub <0){
				showError("M_errorBox","Cash Denomination is invalid");
			}else{
				total += $scope.denominatons[i].denom *  $scope.denominatons[i].value_sub;
			}
		}
		$scope.tot_cash_denom 	  = total;
		$scope.tot_cash_denom_for = get_formatted_data(total,AMOUNT,FUNC_GET_AMT);
	}
	$scope.approveColl  = function(){
		clearError("M_errorBox");
		for (i in $scope.denominatons){
			if(isNaN($scope.denominatons[i].value_sub) ||  $scope.denominatons[i].value_sub <0){
				showError("M_errorBox","Cash Denomination is invalid");
				return;
			}
		}
		if($scope.tot_cash_denom == 0 && $scope.CollFetched.cash_amt_collected > 0){
			showError("M_errorBox","Cash Denomination Amount cannot be 0");
			return;
		}else if(($scope.tot_cash_denom != $scope.CollFetched.cash_amt_collected) &&
				isEmpty($scope.remarks)){
			showError("M_errorBox","Amount submitted and denominations do not match. Please add a remarks");
			return;
		}
		if(!isEmpty($scope.remarks) && !RegExValidation($scope.remarks,'\\w')){
			showError("M_errorBox","Enter atleast one alphabet or number ");
			return;
		}
		if($scope.tot_cash_denom != $scope.CollFetched.cash_amt_collected){
			$scope.alertBoxError = "Amount submitted and denominations do not match do you wish to approve?" ;
			$("#alertBox").modal("show");
			$scope.alertBoxType = "C";
			return;
		}
		$scope.alertBoxError = "On approving this the buyers invoices will be matched. Do you wish to continue?";
		$("#alertBox").modal("show");
		$scope.alertBoxType = "C";
	}
	$scope.submitCollInstr = function(){
		var reqData = {};
		reqData.pmt_instr_list = $scope.pmt_instr_list;
		reqData.coll_ref       = $scope.CollFetched.coll_ref;
		var denom              = [];
		for (var i in $scope.denominatons){
			var denomination   = {};
			denomination.denom = $scope.denominatons[i].denom;
			denomination.value = $scope.denominatons[i].value_sub;
			denom.push(denomination);
		}
		reqData.cash_denom     = denom;
		reqData.remarks        = $scope.remarks;
		reqData.force_flag     = $scope.force_flag;
		var path			   	   = "/invoice/agent/coll/instr/review";
		$scope.M_loading       = true; 
		$rootScope.CommonServerCall(reqData,path,$scope.collInstrCreated, $scope.resp_failure_m);	
	} 
	$scope.collInstrCreated = function(response){
		if(response.resp_code == "7000"){
			showSuccess("M_errorBox","Successfully Approved");
			$scope.submitted  = true;
		}else{
			showError("M_errorBox",response.resp_msg);
		}
		$scope.M_loading       = false;
		return;
	}
	$scope.resp_failure_m = function(response){
		showError("M_errorBox","Internal Server Error");
		$scope.M_loading       = false;
	}
	$scope.approved = function(){
		console.log(" approved "+$scope.alertBoxType);
		if($scope.alertBoxType == "AM"){
			$scope.force_flag = "Y";
			$scope.showSecondConfirmation();
		}else if($scope.alertBoxType == "C"){
			$scope.submitCollInstr();
		}
	}
	$scope.showInvModal = function(){
		$("#detail_modal").modal("show");	
	} 
	 date_values = {
				"date_range" : {	 
					"startDate": moment().subtract(0, 'days'),
					"endDate": moment(),
					"ranges": {
					       	'Today': [moment(), moment()],
					         'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
					         'Last 7 Days': [moment().subtract(6, 'days'), moment()],
					         'Last 30 Days': [moment().subtract(29, 'days'), moment()],
					         'This Month': [moment().startOf('month'), moment().endOf('month')],
					         'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]	
					     }
				}
		 };
		 		
	 function cb(start, end) {
	    	 $scope.date_range_start = setDateStartForMoment(start).format('YYYY-MM-DD HH:mm:ss'); 
	    	 $scope.date_range_end   = setDateEndForMoment(end).format('YYYY-MM-DD HH:mm:ss');
	         $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));  
	    };
		 
	 $(function() {
  	    cb(moment().subtract(0, 'days'), moment());
  	    $('#reportrange').daterangepicker(date_values.date_range, cb);
  	  });
	 
	 $scope.view_rss_form = function() {
         var popupWinindow = window.open('', '_blank', 'width=1400,height=700,scrollbars=no,menubar=no,toolbar=no,location=no,status=no,titlebar=no');
         popupWinindow.document.open();
         var displayDiv = "";
         displayDiv = '<!DOCTYPE html>';
         displayDiv += "<html>";
         displayDiv += "  <style>";
         displayDiv += "    body {width:1000px;margin:0 auto;}";
         displayDiv += "    table {border-collapse: collapse;}";
         displayDiv += "    table,th,td{border: 1px solid black; padding:5px;}";
         displayDiv += "    .right_text{text-align:right}";
         displayDiv += "    .center-text{text-align:center}";
         displayDiv += "    .table-center{margin:0 auto;}";
         displayDiv += "    .table-right{float:right; }";
         displayDiv += "    .width-100{width:100% }";
         displayDiv += "    .wordBreak{word-wrap: break-word;width :75px;)";
         displayDiv += "  </style>";
         displayDiv += "  <head>";
         displayDiv += "  </head>";
         displayDiv += "  <body>";
         displayDiv += "    <div class='center-text' id='print-btn'>";
         displayDiv += "        <input type='button' value='Print' onclick='print_form()'>";
         displayDiv += "    </div>";
         displayDiv += "    <div style='text-align:center'>";
         displayDiv += "      <h1>RSSM COLLECTION SHEET</h1>";
         displayDiv += "    </div>";
         displayDiv += "    <br>";
         displayDiv += "    <div style='text-align:right'>";
         displayDiv += "     "+$scope.CollFetched.submission_date_for;
         displayDiv += "    </div>";
         displayDiv += "    <br>";
         displayDiv += "    <div>";
         displayDiv += "        Agent Id  : "+$scope.CollFetched.agent_fmt_id;
         displayDiv += "    </div>";
         displayDiv += "    <br>";
         displayDiv += "    <div class='table-center'>";
         displayDiv += "      <table border='1' class='width-100'>";
         displayDiv += "            <thead>";
         displayDiv += "                <tr>";
         displayDiv += "                    <th>Sl. No.</th>";
         displayDiv += "                    <th>Invoice Id</th>";
         displayDiv += "                    <th>Buyer Name</th>";
         displayDiv += "                    <th>Invoice Amount</th>";
         displayDiv += "                    <th>Cash</th>";
         displayDiv += "                    <th>Cheque</th>";
         displayDiv += "                    <th>Digital Payments</th>";
         displayDiv += "                    <th>Account Payment</th>";
         displayDiv += "                </tr>";
         displayDiv += "            </thead>";
         displayDiv += "            <tbody>";
         var index   = 1;
         for(i in $scope.requests){
        	 		var req  = $scope.requests[i];
        	 		for(j in req.inv_data){
        	 			var inv_data = req.inv_data[j];
        	 	         displayDiv += "            	<tr>";
        	 	         displayDiv += "                  <td>"+index+"</td>";
        	 	         displayDiv += "              	  <td><div class='wordBreak'>"+inv_data.inv_id+"</div></td>";
        	 	         displayDiv += "                   <td><div class='wordBreak'>"+req.buyer_name+"</div></td>";
          	 	     displayDiv += "             	  <td class='right_text'>"+get_formatted_data(inv_data.inv_instr_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
        	 	         if(j == 0 ){
        	 	        	     var tdDiv   = "<td rowspan='"+req.inv_data.length+"' class='right_text'>";
        	 	        	     if(req.pmt_mode == 'S' && req.pmt_instr_type =='OSS'){
        	 	        	    	 	displayDiv += tdDiv+get_formatted_data(req.pmt_instr_orig_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
        	 	        	     }else{
        	 	        	    	    displayDiv += tdDiv+get_formatted_data(0.0,AMOUNT,FUNC_GET_AMT)+"</td>";
        	 	        	     }
        	 	        	    if(req.pmt_mode == 'Q' && req.pmt_instr_type =='OSS'){
	    	 	        	    	 	displayDiv += tdDiv+get_formatted_data(req.pmt_instr_orig_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
	    	 	        	     }else{
	    	 	        	    	    displayDiv += tdDiv+get_formatted_data(0.0,AMOUNT,FUNC_GET_AMT)+"</td>";
	    	 	        	     }
        	 	        	     if(req.pmt_mode != 'W' && req.pmt_instr_type =='FP'){
	   	 	        	    	 	displayDiv += tdDiv+get_formatted_data(req.pmt_instr_orig_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
	   	 	        	     }else{
	   	 	        	    	    displayDiv += tdDiv+get_formatted_data(0.0,AMOUNT,FUNC_GET_AMT)+"</td>";
	   	 	        	     }
        	 	        	    if(req.pmt_mode == 'W' && req.pmt_instr_type =='FP'){
	   	 	        	    	 	displayDiv += tdDiv+get_formatted_data(req.pmt_instr_orig_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
	   	 	        	     }else{
	   	 	        	    	    displayDiv += tdDiv+get_formatted_data(req.wallet_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
	   	 	        	     }
        	 	         }
        	 	         displayDiv += "              </tr>";
        	 	         index++; 
        	 		}
         }
         displayDiv += "            </tbody>";
         displayDiv += "            <tfoot>";
         displayDiv += "              <tr>";
         displayDiv += "                  <td></td>";
         displayDiv += "                  <td></td>";
         displayDiv += "                  <td>Total</td>";
         displayDiv += "                  <td class='right_text'>"+get_formatted_data($scope.cons_amts.total_inv_instr_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
         displayDiv += "                  <td class='right_text'>"+get_formatted_data($scope.cons_amts.total_cash_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
         displayDiv += "                  <td class='right_text'>"+get_formatted_data($scope.cons_amts.total_cheque_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
         displayDiv += "                  <td class='right_text'>"+get_formatted_data($scope.cons_amts.total_pg_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
         displayDiv += "                  <td class='right_text'>"+get_formatted_data($scope.cons_amts.total_account_amt,AMOUNT,FUNC_GET_AMT)+"</td>";
         displayDiv += "              </tr>";
         displayDiv += "            </tfoot>";
         displayDiv += "        </table>";
         displayDiv += "      </div >";
         displayDiv += "      <br>";
         displayDiv += "      <br>";
         displayDiv += "      <div class='table-right'>";
         displayDiv += "        <table>";
         displayDiv += "          <thead>";
         displayDiv += "            <tr>";
         displayDiv += "              <th colspan ='2'>Notes</th>";
         displayDiv += "            </tr>";
         displayDiv += "          </thead>";
         displayDiv += "          <tbody>";
         for(var i in $scope.denominatons){
        	 	 displayDiv += "            <tr>";
             displayDiv += "                <td class='center-text'>"+ $scope.denominatons[i].denom +"*"+ $scope.denominatons[i].value  +"</td>";
             displayDiv += "                <td class='right_text'>"+($scope.denominatons[i].denom * $scope.denominatons[i].value)+"</td>";
             displayDiv += "            </tr>";
         }
         displayDiv += "          </tbody>";
         displayDiv += "          <tfoot>";
         displayDiv += "            <tr>";
         displayDiv += "                <th>Total = </th>";
         displayDiv += "                <td class='right_text'>"+ get_formatted_data($scope.CollFetched.cash_amt_collected,AMOUNT,FUNC_GET_AMT) +"</td>";
         displayDiv += "            </tr>";
         displayDiv += "          </tfoot>";
         displayDiv += "        </table>";
         displayDiv += "      </div>";
         displayDiv += "      <br>";
         displayDiv += "  </body>";
         displayDiv += "  <script type='text/javascript'>";
         displayDiv += "    function print_form(){";
         displayDiv += "        document.getElementById('print-btn').style.display = 'none';";
         displayDiv += "        window.print();";
         displayDiv += "        setTimeout(function(){";
         displayDiv += "          document.getElementById('print-btn').style.display = 'block';";
         displayDiv += "        },50);";
         displayDiv += "    }";
         displayDiv += "";
         displayDiv += "  </script>";
         displayDiv += "</html>";
          console.log(displayDiv);
         popupWinindow.document.write(displayDiv);
         popupWinindow.document.close();
     }
	 
}]);