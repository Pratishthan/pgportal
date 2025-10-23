
angular.module('theme.demos.collect_pay', [])
.controller('CollectPayController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	var authData = new Object();
	$scope.loading = false;
	$scope.payable = false;
	$scope.submitDisabled = false;
	$scope.paymentRequested = false;
	$scope.submitted = false;
	$scope.skipThis = false;
	$scope.navigateToPG = false;
	$scope.isSaving = false;
	console.log($scope.skipThis);
	var date = new Date();
	$scope.clear = function(name) {
		$('input[name='+name+']').val('');
	};
	$scope.reloadCtrlr = function(){
		$("#errorBox").html(" ");
		$route.reload();
	};


function formatDateandTime(invoiceExpiryDateTime){
					var x=invoiceExpiryDateTime.trim();
					var tmp = x.split(" ");
					var dte=tmp[0];
					var splitDate=dte.split("-");
					var finalDate=splitDate[2]+"-"+splitDate[1]+"-"+splitDate[0];
					var finalDateTime=finalDate+" "+tmp[1];
					console.log("DT:"+finalDateTime);
					return finalDateTime;
}

			function  correctInvoiceTomDateTime(){

							var d1 = new Date(), n1;
							n1 = d1.getTime();
							var server_time_cal_epoch = parseInt($cookies['timeDifference']) + n1;
							var upto_date =new Date(server_time_cal_epoch);
							upto_date.setDate(upto_date.getDate() + 1);
							var xx=$rootScope.formatDate(upto_date,"dd-MM-yyyy")+" 23:59:59";
							console.log("xxxx:"+xx);
							return xx;
			}

			function  todayDate(){
						  console.log("time diff:"+$cookies['timeDifference']);
							var d1 = new Date(), n1;
							n1 = d1.getTime();
							console.log("n1: "+Number(n1));
							var server_time_cal_epoch =parseInt($cookies['timeDifference']) + n1;
							console.log("server_time_cal_epoch"+server_time_cal_epoch);
							var upto_date =new Date(server_time_cal_epoch);
							console.log("upto date"+upto_date);
						  var h = upto_date.getHours();
 	        		h = (h < 10) ? ("0" + h) : h ;

 	        		var m = upto_date.getMinutes();
 	            m = (m < 10) ? ("0" + m) : m ;

 	            var s = upto_date.getSeconds();
 	            s = (s < 10) ? ("0" + s) : s ;

							var xx=$rootScope.formatDate(upto_date,"dd-MM-yyyy")+" "+ h + ":" + m + ":" + s;
							return xx;
			}

	$scope.showAdvOpn = function(){
		$scope.advanceOptionEnabled = true;
	}
	$scope.showAdvOpn1 = function(){
		$scope.advanceOptionEnabled = false;
	}


			function dateToMilliSecond(day,hrs){
					var dayMilli=day*24*60*60*1000;
					var hrsMilli=hrs*60*60*1000;
					var ans= Number(dayMilli) + Number(hrsMilli);
					console.log("milli:"+ans);
					return ans;
		  }

			function addDayAndHour(dt,millis){
		       var dateComponet=dt.split(" ")[0];
					 var timeComponet=dt.split(" ")[1];
					 var date_obj= new Date();

					 date_obj.setDate(dateComponet.split("-")[0]);
		       date_obj.setMonth(dateComponet.split("-")[1]-1);
		       date_obj.setYear(dateComponet.split("-")[2]);
		       date_obj.setHours(timeComponet.split(":")[0]);
		       date_obj.setMinutes(timeComponet.split(":")[1]);
		       date_obj.setSeconds(timeComponet.split(":")[2]);
			      var new_date = new Date(date_obj.getTime() + (millis));
			      console.log("new date:"+new_date);
			      return new_date;

			}

  function   timeToDayHrs(currentDate,tomDate){
           var currentDate= todayDate();
	         var tomDate   = correctInvoiceTomDateTime();

					 var dateComponet=currentDate.split(" ")[0];
					 var timeComponet=currentDate.split(" ")[1];
					 var date_obj= new Date();

						date_obj.setDate(dateComponet.split("-")[0]);
						date_obj.setMonth(dateComponet.split("-")[1]-1);
						date_obj.setYear(dateComponet.split("-")[2]);
						date_obj.setHours(timeComponet.split(":")[0]);
						date_obj.setMinutes(timeComponet.split(":")[1]);
						date_obj.setSeconds(timeComponet.split(":")[2]);

           var x = new Date(date_obj.getTime());

			       var dateComponet1=tomDate.split(" ")[0];
						 var timeComponet1=tomDate.split(" ")[1];
						 var date_obj1= new Date();

						 date_obj1.setDate(dateComponet1.split("-")[0]);
						 date_obj1.setMonth(dateComponet1.split("-")[1]-1);
						 date_obj1.setYear(dateComponet1.split("-")[2]);
						 date_obj1.setHours(timeComponet1.split(":")[0]);
						 date_obj1.setMinutes(timeComponet1.split(":")[1]);
						 date_obj1.setSeconds(timeComponet1.split(":")[2]);


				     var y = new Date(date_obj1.getTime());

						 var ans= Number(y)-Number(x);
						 console.log("ada"+ans);
						 var tmp=ans/3600000;
						 var day= parseInt(tmp/24);
						 var hrs= parseInt(tmp%24);
						 console.log("day:"+day);
						 console.log("hrs:"+hrs);
						 $("#aa").val(day);
						 $("#bb").val(hrs);
						 $scope.check1=day;
						 $scope.check2=hrs;
				     $scope.validDay= day;
						 $scope.validHrs= hrs;
						 console.log("sdhff"+typeof day);
	}



	$scope.init = function(){
		$scope.showProductField=false;
		$scope.fetchProductForNotification();
		console.log("inside init");
		$scope.hours=[];
		$scope.days=[];
		for(var i=0;i<10;i++){
			   $scope.days.push(i);
    }
    for(var i=0;i<24;i++){
			   $scope.hours.push(i);
    }
		var localValidDay = localStorage.getItem('localValidDay');
		var localValidHrs = localStorage.getItem('localValidHrs');
		console.log("before con days"+localValidDay);
		console.log("before con hrs"+localValidHrs);
		console.log("bvv1:"+$scope.validDay);
		console.log("bvv2:"+$scope.validHrs);
		if(localValidDay == null && localValidHrs == null){
		timeToDayHrs();
		}else {
			console.log("inside else");
			console.log(typeof localValidDay);
			var localValidDay =Number(localValidDay);
			var localValidHrs =Number(localValidHrs);
			$scope.validDay=localValidDay;
			$scope.validHrs=localValidHrs;
		}
    console.log("vv1:"+$scope.validDay);
		console.log("vv2:"+$scope.validHrs);

		$scope.advanceOptionEnabled = false;
		$timeout(function(){
		$scope.subvent = $rootScope.subvent;
		},2000);


		$("#errorBox").hide();
		$scope.pay_req = {
			reference: "",
			invoice_amt: "",
			mobNum: "",
			agMobNum:"",
			remarks: "",
			store_name:"",
			store_addr:"",
			emailId:"",
			agentEmailId:""
		};
	};
	Date.prototype.julianDate=function(){
		var j = parseInt((this.getTime()-new Date('Dec 30,'+(this.getFullYear()-1)+' 23:00:00').getTime())/86400000).toString(),
		i=3-j.length;
		while(i-->0)j=0+j;
		return j;
	};
	$scope.continueRequest = function(){
		$scope.skipThis = true;
		if($scope.navigateToPG) {
			$scope.submit('paynow');
		}else {
			$scope.submit('');
		}
	};
	$scope.fetchProductForNotification = function(){
		var enqData                = Object.create(null);
		enqData.user_id            = $cookies['xuser_id'];
		enqData.instn_id           = $cookies['xinstn_id'];
		enqData.token              = $cookies['xtoken'];
		enqData.merch_id           = $cookies['xinstn_id'];
		var arr=window.location.pathname.split('/');
			var path='/'+arr[1];
		$http({
						method : "POST",
						url : path+"/notification/template/master/details/fetch",
						data : JSON.stringify(enqData),
						dataType: 'json'
				}).then(function mySucces(response){
					if(response.data.resp_code == '7000'){
						$scope.productList = JSON.parse(response.data.notif_data);
					  console.log("value::"+JSON.stringify($scope.productList));
						$scope.showProductField= true;
					}else {
						console.log("Something Went Wrong");
						$scope.showProductField= false;
					}
				}, function myError(response) {
					console.log("ERROR:"+JSON.stringify(response));
				});
	};
	$scope.submit = function(flag){
		$("#errorBox").show();
		$("#errorBox").html("").removeClass("error-found fa-warning");
		$("#dateMessage").html("The default expiry is 23:59 hrs tomorrow.Please change if required.");
		if($scope.payForm.$invalid){
			$("#errorBox").html("<i class='fa fa-exclamation-circle' style='color:red;font-weight:500;font-size:1.2em;'></i>"+"<span align=right style='color:red;font-weight:500;font-size:1.1em;'> Please check entered values!</span>").removeClass("success-found hidden");
			return;}
		var payee_details = new Object();
		payee_details.addressType            = "M";
		payee_details.address                = $cookies['xinstn_id'];
		payee_details.amt                    = $scope.pay_req.invoice_amt;
		payee_details.addnlInfo              = "";
		var payer_details                    = new Object();
		payer_details.mobileNo               = $scope.pay_req.mobNum;
		payer_details.amt                    = $scope.pay_req.invoice_amt;
		payer_details.instnId                = "FP";
		payer_details.email                  = $scope.pay_req.emailId;
		authData.msgType                     = "O";
		authData.origDeviceType              = "7";
		authData.acquiringDevice             = "7";
		authData.agentEmail                  = $scope.pay_req.agentEmailId;
		authData.date                        = $rootScope.formatDate(date,"MMdd");
		authData.time                        = $rootScope.formatDate(date,"HHmmss");
		authData.stan                        = ""+(Math.floor(Math.random() * 900000) + 100000);
		authData.fmtUserId                   = $cookies['xfmt_user_id'];
		authData.instnId                     = $cookies['xinstn_id'];
		authData.token                       = $cookies['xtoken'];
		authData.userId                      = $cookies['xuser_id'];
		authData.mobileNum                   = $scope.pay_req.agMobNum;
		authData.total                       = $scope.pay_req.invoice_amt;
		authData.invoiceAmt                  = $scope.pay_req.invoice_amt;
		authData.reference                   = $scope.pay_req.reference;
		authData.payeeList                   = [payee_details];
		authData.payerList                   = [payer_details];
		authData.store_id					 = $("#myStore").val();
		authData.note                        = $scope.pay_req.remarks;
		authData.subVent		     = ($("#Subvention").prop("checked")) ? "Y":"N";
		if(authData.store_id === undefined || ! authData.store_id){
			$("#errorBox").html(" <i class='fa fa-warning'></i><span style='font-weight:500;font-size:1.1em'>Please select valid store from top-right corner drop-down</span>").removeClass("success-found hidden").addClass("error-found");
			return;
		}

			var dd='';
			localStorage.setItem('localValidDay',$scope.validDay );
			localStorage.setItem('localValidHrs',$scope.validHrs );
         if($scope.validDay == 0 && $scope.validHrs== 0 ){
					 $("#alertBox1").modal("show");
					 $scope.alertBoxError="Please select correct value in  Valid For field ";
					 return;
				 }
        if($scope.validDay !=undefined && $scope.validHrs !=undefined ){

          if($scope.validDay == $scope.check1 && $scope.validHrs ==  $scope.check2){
						var dd1=correctInvoiceTomDateTime();
						  dd =  formatDateandTime(dd1);
						 console.log("ans1::"+dd);
					}else {
                  var today_date=todayDate();
									console.log("tt:"+today_date);
									var mm=dateToMilliSecond($scope.validDay,$scope.validHrs);
				          var n_date=addDayAndHour(today_date,mm);
									 dd=$rootScope.formatDate(n_date,"yyyy-MM-dd HH:mm:ss");
									console.log("ans::"+dd);
						}
				}
		authData.invoiceUptoDate= dd;
		
		var addnl_info		= new Object();
		addnl_info["store_name"]	= $('#myStore :selected').text();
		addnl_info["store_id"]		= $("#myStore").val();
		if($scope.product != null && $scope.product.trim() != ""){
			addnl_info["Product Offered"] = $scope.product;
		}
		if($scope.pay_req.customerName != null && $scope.pay_req.customerName.trim() != ""){
			addnl_info["Customer Name"] = $scope.pay_req.customerName;
		}
		authData.addnlInfo	= JSON.stringify(addnl_info);
		
		if(authData.total == "") {
			$("#errorBox").html("<i class='fa fa-warning'></i> Invoice amount can not be empty!").removeClass("success-found hidden").addClass("error-found ");
			return;
		}
		authData.notify=$scope.product;
		console.log($scope.skipThis);
		if(($scope.skipThis == false) && (($scope.pay_req.emailId == "" &&  $scope.pay_req.mobNum == "")|| ($scope.pay_req.emailId == null &&  $scope.pay_req.mobNum == null)) ){
			$("#modalBtn").click();
			return;
	    }
		$scope.submitted = true;
		console.log("data before call:"+JSON.stringify(authData));

		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/merchant/collect/payment",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	        console.log(JSON.stringify(response));
   	        if(response.data.responseCode == "9000") {
				$(".form-group input").prop('disabled', true);
				$("#invoiceEnable").prop('disabled',false);
				$("#checkStatus").prop('disabled', false);
   	        	$rootScope.paymentReference = response.data.paymentReference;
   	        	$rootScope.invoiceAmount = $scope.pay_req.invoice_amt;
   	        	$rootScope.invoiceId = $scope.pay_req.reference;
   	        	$rootScope.mobileNo = $scope.pay_req.mobNum;
   	   	        $("#errorBox").html("<i class='fa fa-rocket'></i> Your payment request is on its way.<br>Ref no: " +
   	   	        		" <span style='font-weight:500;font-size:1.4em'>"+
   	   	        		response.data.paymentReference +
   	   	        		"</span><br>Short code:  <span style='font-weight:500;font-size:1.4em'>"+
   	   	        		response.data.shortPaymentReference).removeClass("error-found hidden").addClass("success-found ");
   	   	        $timeout(function(){$scope.paymentRequested = true;});
   	   	        if(flag == "paynow") {
   	   	        	 $scope.tempFunction();
   	   	        	$scope.loading = false;
   	   	        	$scope.payable = true;
   	   	        	$scope.submitDisabled = true;
   	   	        	return;
   	   	        }
   	        }
   	        else
   	        {
   	        	$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.responseMsg).removeClass("success-found hidden").addClass("error-found");;
	            $timeout(function(){$scope.submitDisabled = false;});
   	        }
   	        $timeout(function(){
	            $scope.loading = false;
	            $scope.payable = false;
	        });
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+"Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");;
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	            $scope.payable = true;
	            $scope.submitDisabled = false;
	        });
   	    });
	};
	$scope.savePaymentContext = function() {

	};

	$scope.enquiryPayment = function(){
		$scope.enquireStatus       = "";
		var enqData                = Object.create(null);
		enqData.userId             = $cookies['xuser_id'];
		enqData.instnId            = $cookies['xinstn_id'];
		enqData.token              = $cookies['xtoken'];
		enqData.paymentReference   = $rootScope.paymentReference;
		enqData.invoiceAmt         = $rootScope.invoiceAmount;
		enqData.invoiceId          = $rootScope.invoiceId;
		$("#errorBox").show();
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading1 = true;
		$http({
   	        method : "POST",
   	        url : path+"/payment/inquiry",
   	        data : JSON.stringify(enqData),
   	        dataType: 'json'
   	    }).then(function mySucces(response){
			$(".form-group input").prop('disabled', true);
			$("#invoiceEnable").prop('disabled',false);
			$("#checkStatus").prop('disabled', false);
			//$scope.submitDisabled = false;
			$scope.paymentRequested = true;
			$scope.payable = true;
   	        console.log(JSON.stringify(response));
   	        if(response.data.respCode == "0000") {
   	   	        $timeout(function(){
   	   	        	$scope.enquireStatus = "Payment Status: "+$rootScope.subStatusMap[response.data.status];
   		        });
   	        }else {
   	         $timeout(function(){
    	        	$scope.enquireStatus = "Payment Status: "+response.data.respMsg;
		        });
   	        }
   	       $timeout(function(){
	            $scope.loading1 = false;
	        });
   	    }, function myError(response) {
   	    	$scope.enquireStatus = "Internal Server Error!";
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading1 = false;
	        });
   	    });
	};
	$scope.payNow = function(){
		/*if($scope.paymentRequested) {

		}*/
		$scope.skipThis = false;
		$scope.navigateToPG = true;
		$scope.submit("paynow");
	};
	$scope.windowclosed = function(){
		$timeout(function(){
			$scope.isSaving = false;
			$scope.enquiryPayment();
		});
	};
	$scope.tempFunction = function() {
		$scope.navigateToPG = false;
		$scope.isSaving = true;
		$timeout(function(){$scope.payable = true;});
		var arr=window.location.pathname.split('/');
		   var path='/'+arr[1];
		   var src = path+"/pay/" + $rootScope.paymentReference + "?payment_types=|CC|DC|OW|EM|UP|CI|";
		   console.log("arr0= "+arr[0]+"   arr1= "+arr[1] + "  arr2= " + arr[2]);
		   var my_window = window.open(arr[0]+"/"+arr[1]+"/pay/" + $rootScope.paymentReference + "?payment_types=", 'Payment Window', "width=1366,height=768");
		  console.log(1);
		  if(my_window == undefined){
			  $scope.isSaving = false;
			  return;
		  }
		  var pollTimer = window.setInterval(function() {
		  console.log(2);
			if (my_window.closed !== false) { // !== is required for compatibility with Opera
				window.clearInterval(pollTimer);
				console.log(3);
				$scope.windowclosed();
			}
		}, 1000);
	};

}]);
