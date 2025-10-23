angular.module('theme.demos.homeOprController', [])
.controller('homeOprController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder','$compile' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$compile) {
	$scope.dashDisplay=[];
	$scope.dash=[];
	$scope.dash1=[];
	$scope.addFeatures = function(table){
	table = table.not('.initialized').addClass('initialized').DataTable({
				"fnDrawCallback": function( oSettings ) {
				//    console.log("redraw ");
					$rootScope.recompile();
				}
			  },{
				  "fnInfoCallback": function( oSettings, iStart, iEnd, iMax, iTotal, sPre ) {
					//  console.log("info ");
					$rootScope.recompile();
			  }
			});
			table.on( 'responsive-display', function ( e, datatable, row, showHide, update ) {
				$rootScope.recompile();
			} );			
		       //DOM Manipulation to move datatable elements integrate to panel
		   	new $.fn.dataTable.Buttons( table, {
		           "buttons": [
			       {
	                    extend: 'excel',
	                    title: 'excel',
	                    exportOptions: {
	                        columns: [ 2, 3, 4 ]
	                    }
	                },{
	                    extend: 'csv',
	                    title: 'csv',
	                    exportOptions: {
	                        columns: [ 2, 3, 4 ]
	                    }
	                }, {
	                    extend: 'print',
	                    title: 'print',
	                    exportOptions: {
	                         columns: [ 2, 3, 4 ]
	                    }
	                }
		           ],
		           "aaSorting": []
		       });
		
		       $('#panel-tabletools .panel-ctrls').append($('.dataTables_filter').addClass("pull-right"));
		       $('#panel-tabletools .panel-ctrls .dataTables_filter').find("label").addClass("panel-ctrls-center");
		       $('#panel-tabletools .panel-ctrls').append("<i class='separator pull-right '></i>");
		   
		    	
		       $('#panel-tabletools .panel-ctrls').append($('.dataTables_length').addClass("pull-right"));
		       $('#panel-tabletools .panel-ctrls .dataTables_length label').addClass("mb0");
		       $('#panel-tabletools .panel-ctrls').append("<i class='separator pull-right '></i>");
		     
		       $( table.buttons().container()).appendTo('#panel-tabletools .panel-ctrls').addClass("pull-right mt10");
		   
		   	
		       $('#panel-tabletools .panel-footer').append($(".dataTable+.row"));
		       $('.dataTables_paginate>ul.pagination').addClass("pull-right");
			   return table;
	}
	$scope.init = function(){
		$rootScope.onboard_context = "create_merch";
		$rootScope.tabletoolsAll = $scope.addFeatures($("#tabletoolsAll"));
		//$rootScope.bindDataTable($("#tabletoolsAll"));
		$("#panel-tabletools").hide();
	};
	   $scope.getMenuList = function(){
	   var authData         = new Object();
	   var arr=window.location.pathname.split('/');
	     var path='/'+arr[1];
	     console.log("path is :"+path);
		 $scope.loadingHome = true;
	   $http({
	           method : "POST",
	           url : path+"/get/menuList",
	           data : JSON.stringify(authData),
	           dataType: 'json'
	       }).then(function mySucces(response){
			   $scope.loadingHome = false;
	       if(response.data.respCode == "0000"){
	         console.log("response from fetch menu list(dashboard) "+JSON.stringify(response.data));
	         console.log("length of menus is::"+response.data.menus.length);
	         $rootScope.portal_role=response.data.role;
	         $rootScope.portal_instnCls=response.data.instnClass;
	           for(var i=0;i<response.data.menus.length ; i++){
	              if((response.data.menus[i]).panelId == '2'){
	                $scope.dash.push(response.data.menus[i]);
	              }
	              if((response.data.menus[i]).panelId == '3'){
	                $scope.dash1.push(response.data.menus[i]);
	              }
	           }
	           for(var i=0;i<$scope.headers.length ;i++ ){
	                  for(var j=0; j<$scope.dash1.length ;j++){
	                    if(($scope.headers[i]).title == ($scope.dash1[j]).menuName)
	                    $scope.dashDisplay.push($scope.headers[i]);
	                  }
	           }
			   $scope.update();
	          // console.log("abc::"+JSON.stringify($scope.dashDisplay));
	          // console.log("A::"+JSON.stringify($scope.dash1));
	          // console.log("B::"+JSON.stringify($scope.headers));
	         }
	      }
	       , function myError(response) {
			   $scope.loadingHome = false;
	         $("#errorBox").html("Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
	       });
	   };
	//$scope.getMenuList();
	$scope.headers = [
						{
							"title":"TODAY",
							"number":0,
							"amount":$rootScope.changeCurrencyFormat(0.0)
						},
						{
							"title":"WTD",
							"number":0,
							"amount":$rootScope.changeCurrencyFormat(0.0)
						},
						{
							"title":"MTD",
							"number":0,
							"amount":$rootScope.changeCurrencyFormat(0.0)
						},
						{
							"title":"YTD",
							"number":0,
							"amount":$rootScope.changeCurrencyFormat(0.0)
						}
					];
	$scope.update = function(){
		//for today
		var today_count = 0;
		var today_amount = 0;
		$(jQuery.parseJSON(JSON.stringify($rootScope.dash_txn_data))).each(function() {  
			if(this.merchant_id != "WEEK" && this.merchant_id != "MONTH" && this.merchant_id != "YEAR"){
				today_count += this.tran_count;
				today_amount += this.invoice_amt;
			}
		});
		$scope.headers[0].number = today_count;
		$scope.headers[0].amount = $rootScope.changeCurrencyFormat(parseFloat(today_amount).toFixed(2));
		
		//For a Week
		var count = 0;
		var amount = 0;
		$(jQuery.parseJSON(JSON.stringify($rootScope.dash_txn_data))).each(function() {  
			if(this.merchant_id == "WEEK"){
				count += this.tran_count;
				amount += this.invoice_amt;
			}
		});
		$scope.headers[1].number = count;
		$scope.headers[1].amount = $rootScope.changeCurrencyFormat(parseFloat(amount).toFixed(2));
		
		//For a month
		count = 0;
		amount = 0;
		$(jQuery.parseJSON(JSON.stringify($rootScope.dash_txn_data))).each(function() {  
			if(this.merchant_id == "MONTH"){
				count += this.tran_count;
				amount += this.invoice_amt;
			}
		});
		$scope.headers[2].number = count;
		$scope.headers[2].amount = $rootScope.changeCurrencyFormat(parseFloat(amount).toFixed(2));
		
		//For a year
		count = 0;
		amount = 0;
		$(jQuery.parseJSON(JSON.stringify($rootScope.dash_txn_data))).each(function() {  
			if( this.merchant_id == "YEAR" ){
				count 	+= this.tran_count;
				amount 	+= this.invoice_amt;
			}
		});
		$scope.headers[3].number = count;
		$scope.headers[3].amount = $rootScope.changeCurrencyFormat(parseFloat(amount).toFixed(2));
	};					
	$(function () {
			/*if($rootScope.dash_txn_data.length > 0){
				console.log($rootScope.dash_txn_data);
				if($cookies['force_password_change'] == 'false'){
					console.log("fetching menu list");
				$scope.getMenuList();
				}
				return;
			}*/
		   $scope.obj = Object.create(null);
	   	   $scope.obj.instnId    	= $cookies['xinstn_id'];
	   	   $scope.obj.userId      	= $cookies['xuser_id'];
	   	   $scope.obj.token        	= $cookies['xtoken'];
	   	   $scope.obj.class_type 	= "FP";
	   	   console.log(JSON.stringify($scope.obj));
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loadingHome = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/dashboard/transactions",
	   	        data : JSON.stringify($scope.obj),
	   	        dataType: 'json'
	   	    }).then(function onSucces(response) {
				$scope.loadingHome = false;
	   	        console.log(JSON.stringify(response));
				$rootScope.dash_txn_data = response.data.txn_data;
				var today_count=0;
				var today_amount=0;
				for(var i=0;i<$rootScope.dash_txn_data.length;i++){
					var obj = $rootScope.dash_txn_data[i];
					if(obj.period_id != null){
						var date_str = obj.period_id +'';
						obj.period_id = date_str.substr(6,2)+'/'+date_str.substr(4,2)+'/'+date_str.substr(0,4);
					}
					if(obj.merchant_id != "WEEK" && obj.merchant_id != "MONTH" && obj.merchant_id != "YEAR"){
						today_count 	+= obj.tran_count;
						today_amount 	+= obj.invoice_amt;
					}
				}
				if(today_count != 0){
					var today = new Date();
					var dd = today.getDate();
					var mm = today.getMonth()+1;
					var yyyy = today.getFullYear();
					if(dd<10){
						dd='0'+dd;
					} 
					if(mm<10){
						mm='0'+mm;
					} 
					var week_obj         = new Object();
					week_obj.merchant_id = "WEEK";
					week_obj.period_id = dd+'/'+mm+'/'+yyyy;
					week_obj.tran_count =  today_count;
					week_obj.invoice_amt= today_amount;
					$rootScope.dash_txn_data.push(week_obj);
					
					var month_obj         = new Object();
					month_obj.merchant_id = "MONTH";
					month_obj.period_id = dd+'/'+mm+'/'+yyyy;
					month_obj.tran_count =  today_count;
					month_obj.invoice_amt= today_amount;
					$rootScope.dash_txn_data.push(month_obj);
					var test = false;
					for(var i=0;i<$rootScope.dash_txn_data.length;i++){
						if($rootScope.dash_txn_data[i].merchant_id == "YEAR" && parseInt($rootScope.dash_txn_data[i].mth) == parseInt(mm)){
							$rootScope.dash_txn_data[i].tran_count += today_count; 
							$rootScope.dash_txn_data[i].invoice_amt += today_amount;
							test = true;
						}
					}
					if(!test){
						var year_obj         = new Object();
						year_obj.merchant_id = "YEAR";
						year_obj.mth 		 = parseInt(mm);
						year_obj.tran_count  =  today_count;
						year_obj.invoice_amt = today_amount;
						$rootScope.dash_txn_data.push(year_obj);
					}
				}
				console.log($rootScope.dash_txn_data);
				console.log("headers data is\n"+JSON.stringify($scope.headers));
				if($cookies['force_password_change'] == 'false'){
					console.log("fetching menu list");
					$scope.getMenuList();
				}
				$scope.update();
	   	    }, function myError(response) {
				$scope.loadingHome = false;
	   	    	console.log(JSON.stringify(response));
	   	    });
    });
	var month_map = {	
						"1":"January","2":"February","3":"March","4":"April","5":"May",
						"6":"June","7":"July","8":"August","9":"September","10":"October",
						"11":"November","12":"December"
					};
	$scope.itemClicked = function(title){
		console.log(title);
		 $rootScope.tabletoolsAll.column(2).visible(false);
		$rootScope.tabletoolsAll.rows().remove().draw();
		$("#panel-tabletools").show();
		if(title === "TODAY"){
			$($rootScope.tabletoolsAll.column(1).header()).text('Merchant ID');
			$($rootScope.tabletoolsAll.column(2).header()).text('Merchant ID');
			for(var i=0;i<$rootScope.dash_txn_data.length;i++){
				var obj = $rootScope.dash_txn_data[i];
					if(obj.merchant_id != "WEEK" && obj.merchant_id != "MONTH" && obj.merchant_id != "YEAR"){
						$rootScope.tabletoolsAll.row.add([
															'',
															obj.merchant_id,
															obj.merchant_id,
															obj.tran_count,
															get_formatted_data(obj.invoice_amt,AMOUNT)
														]).draw();
					}
			}
		}
		else if(title === "WTD"){
			$($rootScope.tabletoolsAll.column(1).header()).text('Transaction Date');
			$($rootScope.tabletoolsAll.column(2).header()).text('Transaction Date');
			for(var i=0;i<$rootScope.dash_txn_data.length;i++){
				var obj = $rootScope.dash_txn_data[i];
				if(obj.merchant_id == "WEEK"){
					$rootScope.tabletoolsAll.row.add([
															'',
															'<p style="display: none;">'+ getDateStr(obj.period_id)+'</p>'+"   "+obj.period_id,
															obj.period_id,
															obj.tran_count,
															get_formatted_data(obj.invoice_amt,AMOUNT)
														]).draw();
				}
			}
		}
		else if(title === "MTD"){
			$($rootScope.tabletoolsAll.column(1).header()).text('Transaction Date');
			$($rootScope.tabletoolsAll.column(2).header()).text('Transaction Date');
			for(var i=0;i<$rootScope.dash_txn_data.length;i++){
				var obj = $rootScope.dash_txn_data[i];
				if(obj.merchant_id == "MONTH"){
					$rootScope.tabletoolsAll.row.add([
															'',
															'<p style="display: none;">'+ getDateStr(obj.period_id)+ '</p>'+"   "+obj.period_id,
															obj.period_id,
															obj.tran_count,
															get_formatted_data(obj.invoice_amt,AMOUNT)
														]).draw();
				}
			}
		}
		else if(title === "YTD"){
			$($rootScope.tabletoolsAll.column(1).header()).text('Month');
			$($rootScope.tabletoolsAll.column(2).header()).text('Month');
			for(var i=0;i<$rootScope.dash_txn_data.length;i++){
				var obj = $rootScope.dash_txn_data[i];
				if(obj.merchant_id == "YEAR"){
					$rootScope.tabletoolsAll.row.add([
															'',
															'<p style="display: none;">'+getYear(obj.mth,obj.fy) + pad(obj.mth) +'</p>'+"   "+month_map[obj.mth]+getYear(obj.mth,obj.fy),
															month_map[obj.mth]+getYear(obj.mth,obj.fy),
															obj.tran_count,
															get_formatted_data(obj.invoice_amt,AMOUNT)
														]).draw();
				}
			}
		}
		$compile($(".noExport"))($scope);
		$rootScope.tabletoolsAll.columns(1).order( 'asc' ).draw();
		$rootScope.tabletoolsAll.on( 'order.dt search.dt', function () {
			$rootScope.tabletoolsAll.column(0, {search:'applied', order:'applied'}).nodes().each( function (cell, i) {
				cell.innerHTML = i+1;
			});
		}).draw();
	};
	var getYear = function(month,fy){
		 if(fy==undefined){
             return " - "+(new Date()).getFullYear();
		 }
		if(month == 1 || month == 2 || month == 3 ){
			return " - "+fy.split("-")[1];
		}else{
			return " - "+fy.split("-")[0];
		}
	};
	var pad = function(x){
		if(x <10){
			return "0"+x;
		}
		return x;
	}
	var getDateStr = function(data){
		return data.split("/")[2]+data.split("/")[1]+data.split("/")[0];
	};
}]);