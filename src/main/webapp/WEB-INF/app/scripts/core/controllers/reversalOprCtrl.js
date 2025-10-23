angular.module('theme.demos.ReversalOprCtrl', [])
   .controller('ReversalOprCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope, $theme, $http, $cookies, $rootScope, $timeout) {      
   $scope.init = function(){
		   $scope.loader = false;
		   $scope.merchant_name = "";
		   $rootScope.bindDataTable($("#tabletoolsReversal"));
		   $rootScope.tabletoolsReversal.column(9).visible(false);
	   };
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
			return (date+"/" + month + "/" + x.getFullYear()+" "+ hour + ":" + Minutes + ":" + Seconds);
	   };
	   $scope.SearchMerchant = function(){
		   $rootScope.SearchMerchant($('#auto').val());
	   };
	   $('#auto').autocomplete({'source':
		$rootScope.dataX
		});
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
		   var merch_id = $('#auto').val();
	   	   $scope.req_obj.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;
		   if($scope.req_obj == undefined || $scope.req_obj.merchant_id == undefined || $scope.req_obj.merchant_id ==""||$scope.req_obj.merchant_id==null){
			   $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.1em'>Please Enter valid merchant id</span>").removeClass("success-found  hidden").addClass("error-found ");
				return;
		   }
		   var dates                    = $("#date_range").html().replace(" to ",",").split(",");
		   $scope.req_obj.start_date  	= (new Date(dates[0] + " 00:00:00")).getTime();
		   $scope.req_obj.end_date 	  	= (new Date(dates[1] + " 23:59:59")).getTime();
		   $scope.req_obj.status 		= ($("#STATUS").prop('value') == "Z")?' ':$("#STATUS").prop('value');
		   console.log($scope.req_obj);
		   console.log($("#STATUS").prop('value'));
		   if($rootScope.tabletoolsReversal.rows() != undefined && $rootScope.tabletoolsReversal.rows() != null){
				$rootScope.tabletoolsReversal.rows().remove().draw();
		   }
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
					if($scope.reversal_list[i].state == "U"  || $scope.reversal_list[i].state == "F" || $scope.reversal_list[i].state == "H"){
						$scope.reversal_list[i].opr = true;
					}
					else{
						$scope.reversal_list[i].opr = false;
					}
					$scope.reversal_list[i].sel = false;
					$rootScope.tabletoolsReversal.row.add([
                            get_formatted_data($scope.reversal_list[i].rev_pay_ref),
                            get_formatted_data($scope.reversal_list[i].orig_pay_ref),
                            get_formatted_data($scope.reversal_list[i].reference),
							$scope.statusMap[get_formatted_data($scope.reversal_list[i].state)],
                            get_formatted_data($scope.reversal_list[i].invoice_amt,AMOUNT),
                            get_formatted_data($scope.reversal_list[i].reverse_amt,AMOUNT),
							get_formatted_data($scope.reversal_list[i].created_at,DATE_TIME_REV),
                            get_formatted_data($scope.reversal_list[i].modifier_fmt_id),
                            $scope.reversal_list[i].opr == true ? '<span class="relcomplieNeeded" onclick="setSelectInfo('+i+')"><input type="checkbox" class="checkbox" name="Checkbox'+i+'"></input></span>' :" ",
							'',
                        ]).draw();
				}
			}, function myError(response) {
				$scope.loader = false;
				console.log(JSON.stringify($scope.req_obj));
			});
	   };
	   $scope.setDeleteData = function() {
		   $scope.c_data = [];
		   for(var i = 0;i<$scope.reversal_list.length;i++){
			   if($scope.reversal_list[i].sel != undefined && $rootScope.tabletoolsReversal.row(i).data()[9] == true){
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
	   $scope.setAction = function(x){
		   $scope.action = x;
		   console.log("TEST"+x)
	   }
	   $('#myModal').on('shown.bs.modal', function (){ 
			$("#errorBox1").html(" ");
			$scope.setDeleteData();
			console.log("Hello");
			console.log($scope.c_data);
		   $scope.approve_obj 				= Object.create(null);
		   $scope.approve_obj.ver 			= "1.0";
		   $scope.approve_obj.user_id		= $cookies['xfmt_user_id'];
		   $scope.approve_obj.instn_id 		= $cookies['xinstn_id'];
		   $scope.approve_obj.token 		= $cookies['token'];
		   var merch_id = $('#auto').val();
		   if(merch_id != undefined && merch_id != null){
			$scope.approve_obj.merchant_id  = merch_id.includes(' ') ? merch_id.split(" ")[0]:merch_id;   
		   }
		  if($scope.req_obj == undefined){
			   $("#errorBox1").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.1em'>Look like you have not selected checkbox</span>").removeClass("success-found  hidden").addClass("center error-found ");
				return;
		   }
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
				console.log(JSON.stringify(response.data.rev_pro_list))
				for(var i=0;i<list.length;i++){
					for(var j=0;j<$scope.c_data.length;j++){
						if($scope.c_data[j].rev_pay_ref == list[i].rev_pay_ref){
							$scope.c_data[j].flag 	= false;
							$scope.c_data[j].status = (list[i].resp_code == "0000") ? list[i].action:"F";
							$scope.c_data[j].state = (list[i].resp_code == "0000") ? "Successful" :"Failed";
						}
					}
				}
			}, function myError(response) {
				console.log(JSON.stringify(response.data))
			});
		   
	   });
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
    },cb);
	});
}]);