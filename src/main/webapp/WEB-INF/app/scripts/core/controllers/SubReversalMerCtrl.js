
angular.module('theme.demos.SubReversalMerCtrl',['datatables', 'datatables.buttons','ngSanitize'])
   .controller('SubReversalMerCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {
   $scope.init = function(){
		   $scope.loader = false;
		   $scope.merchant_name = "";
		   $scope.submitClicked();
		   $(".daterangepicker").addClass('notranslate');
	   };
	   $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1,2,3,4,5,6]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1,2,3,4,5,6]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1,2,3,4,5,6]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4)
	];
	   
	   $scope.changeCurrencyFormat = function(x){
			return $rootScope.changeCurrencyFormat(x);
	   };
	   $scope.getFormattedDate = function(x){
		   	x = new Date(x);
			var date = (x.getDate() > 9) ?  x.getDate() : "0" + x.getDate().toString() ;
			var month = (x.getMonth() > 8) ?  x.getMonth()+1 : "0" + (x.getMonth()+1).toString();
			var hour  = (x.getHours() > 9) ? x.getHours() : "0" + x.getHours();
			var Minutes  = (x.getMinutes() > 9) ? x.getMinutes() : "0" + x.getMinutes();
			var Seconds  = (x.getSeconds() > 9) ? x.getSeconds() : "0" + x.getSeconds();			
			return (date +"/" + month+ "/" + x.getFullYear() +" "+ hour + ":" + Minutes + ":" + Seconds);
	   };
		$scope.c_data = [];
		$scope.reversal_list = [];
	   $scope.statusMap = {"A":"Approved","I":"Open","F":"Failed","U":"Insufficient Fund","D":"Deleted","R":"Reversed","H":"On Hold"};
	   $scope.submitClicked = function(){
		   $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		   $scope.req_obj 				= Object.create(null);
		   $scope.req_obj.ver 			= "1.0";
		   $scope.req_obj.user_id		= $cookies['xfmt_user_id'];
		   $scope.req_obj.instn_id 		= $cookies['xinstn_id'];
		   $scope.req_obj.token 		= $cookies['token'];
	   	   $scope.req_obj.merchant_id   = $cookies['xinstn_id'];
		   var dates                 =  $scope.date_range.replace(" to ", ",").split(","); //$("#date_range").html().replace(" to ",",").split(",");
		   $scope.req_obj.start_date  	= (new Date(dates[0] + " 00:00:00")).getTime();
		   $scope.req_obj.end_date 	  	= (new Date(dates[1] + " 23:59:59")).getTime();
		   $scope.req_obj.status 		= ($("#STATUS").prop('value') == "Z")?' ':$("#STATUS").prop('value');
		   console.log($scope.req_obj);
		   $scope.tran_list      = [];
		   console.log($("#STATUS").prop('value'));
		   $scope.loader = true;
	   	   $http({
	   	        method : "POST",
	   	        url : '/'+window.location.pathname.split('/')[1]+"/inquire/reversal",
	   	        data : JSON.stringify($scope.req_obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
				$scope.loader = false;
				console.log(JSON.stringify(response.data.rev_list));
				$scope.reversal_list = response.data.rev_list;
				for(var i = 0; i<$scope.reversal_list.length;i++){
					$scope.reversal_list[i].created_at = $scope.getFormattedDate($scope.reversal_list[i].created_at);
					$scope.reversal_list[i].reverse_amt = ($scope.reversal_list[i].reverse_amt == 0.0) ? $scope.reversal_list[i].invoice_amt:$scope.reversal_list[i].reverse_amt;
					if($scope.reversal_list[i].state == "D" || $scope.reversal_list[i].state == "A" || $scope.reversal_list[i].state == "R" || $scope.reversal_list[i].state == "H"){
							$scope.reversal_list[i].opr = false;
					}
					else{
						$scope.reversal_list[i].opr = true;
					}
					$scope.reversal_list[i].sel = false;
					$scope.reversal_list[i].rev_pay_ref_for = get_formatted_data($scope.reversal_list[i].rev_pay_ref);
					$scope.reversal_list[i].orig_pay_ref_for = get_formatted_data($scope.reversal_list[i].orig_pay_ref);
					$scope.reversal_list[i].status_for = $scope.statusMap[get_formatted_data($scope.reversal_list[i].state)];
					$scope.reversal_list[i].invoice_amt_for = get_formatted_data($scope.reversal_list[i].invoice_amt,AMOUNT);
					$scope.reversal_list[i].reverse_amt_for = get_formatted_data($scope.reversal_list[i].reverse_amt,AMOUNT);
					$scope.reversal_list[i].req_date_for     = get_formatted_data($scope.reversal_list[i].created_at,DATE_TIME_REV);
				}
				$scope.tran_list = $scope.reversal_list;
			}, function myError(response) {
				$scope.loader = false;
				console.log(JSON.stringify($scope.req_obj));
			});
	   };
	   $scope.setAction = function(x){
		   $scope.action = x;
	   };
	   $scope.setSelectInfo = function(index){
		   $scope.reversal_list[index].sel = document.getElementsByName("Checkbox"+index)[0].checked;
		   console.log($scope.reversal_list[index]);
	   };
	   $scope.setDeleteData = function() {
		   $scope.c_data = [];
		   for(var i = 0;i<$scope.tran_list.length;i++){
			   if($scope.tran_list[i].sel != undefined && $scope.tran_list[i].sel == true){
			   console.log($scope.reversal_list[i].rev_pay_ref +" has been selected ="+$scope.reversal_list[i].sel);
					$scope.approve_obj 					= Object.create(null);
					$scope.approve_obj.rev_pay_ref 		= $scope.reversal_list[i].rev_pay_ref;
					$scope.approve_obj.orig_pay_ref 	= $scope.reversal_list[i].orig_pay_ref;
					$scope.approve_obj.invoice_amt 		= $scope.reversal_list[i].invoice_amt;
					$scope.approve_obj.flag  			= true;	
					$scope.approve_obj.state  			= "";
					$scope.c_data.push($scope.approve_obj);
			   }
			}
	   };
	   $('#myModal').on('shown.bs.modal', function (){ 
		   $scope.setDeleteData();
		   console.log("Hello");
		   console.log($scope.c_data);
		   $scope.approve_obj 				= Object.create(null);
		   $scope.approve_obj.ver 			= "1.0";
		   $scope.approve_obj.user_id		= $cookies['xfmt_user_id'];
		   $scope.approve_obj.instn_id 		= $cookies['xinstn_id'];
		   $scope.approve_obj.token 		= $cookies['token'];
	   	   $scope.approve_obj.merchant_id  = $cookies['xinstn_id'];
		   var rev_pro_list = [];
		   for(var i=0; i<$scope.c_data.length;i++){
			   obj 				= Object.create(null);
			   obj.rev_pay_ref			= $scope.c_data[i].rev_pay_ref;
			   obj.action				= $scope.action;
			   rev_pro_list.push(obj);
		   }
		   $scope.approve_obj.rev_pro_list = rev_pro_list;
		   console.log(JSON.stringify($scope.approve_obj));
		   $http({
	   	        method : "POST",
	   	        url : '/'+window.location.pathname.split('/')[1]+"/process/reversal",
	   	        data : JSON.stringify($scope.approve_obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
				var list = response.data.rev_pro_list;
				console.log(JSON.stringify(response.data.rev_pro_list));
				for(var i=0;i<list.length;i++){
					for(var j=0;j<$scope.c_data.length;j++){
						if($scope.c_data[j].rev_pay_ref == list[i].rev_pay_ref){
							$scope.c_data[j].flag 	= false;
						$scope.c_data[j].status = (list[i].resp_code == "0000") ? (list[i].resp_msg=="")?"Request Successful":list[i].resp_msg:"Request Failed";
							$scope.c_data[j].state = (list[i].resp_code == "0000") ? "Successful" :"Failed";
						}
					}
				}
			}, function myError(response) {
				console.log(JSON.stringify(response.data));
			});
		   
	   });
	  $(function() {
		function cb(start, end) {
		$scope.date_range = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');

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
    },cb);
	});
}]);