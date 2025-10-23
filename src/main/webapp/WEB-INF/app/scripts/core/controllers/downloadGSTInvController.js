angular.module('theme.demos.downloadGSTInvController', [])
   .controller('downloadGSTInvController', ['$scope','$rootScope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', function($scope,$rootScope, $theme, $http, $cookies, $rootScope, $timeout){
     $scope.init = function(){
		   var arr = window.location.pathname.split('/');
	       var path = '/' + arr[1];
	       $scope.projectName = path;
	       $scope.fileArray = [];
		   $scope.file_instn_id = '';
    	   $scope.file_user_id = '';
    	   $scope.file_token = '';
    	   $scope.file_merchant_id = '';
           $scope.merch_id = '';
    	   $("#available_invoice_desc").hide();
    };
	   $scope.submitClicked = function(){
		   $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		   $scope.fileArray = [];
		   $scope.file_instn_id = '';
    	   $scope.file_user_id = '';
    	   $scope.file_token = '';
    	   $scope.file_merchant_id = '';
		   var gstObj = Object.create(null);
		   gstObj.instn_id = $cookies['xinstn_id'];
		   gstObj.fmt_user_id = $cookies['xfmt_user_id'];
		   gstObj.token = $cookies['token'];
		   gstObj.merchant_id = $cookies['xinstn_id'];
		   gstObj.filePath = $scope.hash_code + "/"+$cookies['xinstn_id'];;
		   gstObj.sendFlg = '';
		   var arr = window.location.pathname.split('/');
           var path = '/' + arr[1];
           $scope.loading = true;
           $http({
               method: "POST",
               url: path + "/list/merchant/gst/invoice/",
               data: JSON.stringify(gstObj),
               dataType: 'json',
           }).then(function mySucces(response) {
               console.log(JSON.stringify(response));
               if (response.data.resp_code == "7000") {
                   console.log('data '+JSON.stringify(response.data));
                   if(response.data.fileArray.length>0){
                	   $("#available_invoice_desc").show();
                	   $("#no_invoices").hide();
                	   $(".fa-file-pdf-o").css("color","red");
                	   $scope.fileArray = response.data.fileArray;
                	   $scope.file_instn_id = response.data.instn_id;
                	   $scope.file_user_id = response.data.fmt_user_id;
                	   $scope.file_token = response.data.token;
                	   $scope.file_merchant_id = response.data.merchant_id;
                   }else{
                	   $("#available_invoice_desc").hide();
                	   $("#no_invoices").show();
                	   $("#no_invoices").html("Invoices have been not generated for this month");
                   }
                   $("#errorBox").html("<i class='fa fa-check'></i>"+"Successfully fetch invoices").removeClass("error-found  hidden").addClass("success-found ");
               } else {
                 console.log('error');
                   $("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
               }
               $timeout(function() {
                   $scope.loading = false;
               });
           }, function myError(response) {
               $("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
               console.log(JSON.stringify(response));
               $timeout(function() {
                   $scope.loading = false;
               });
           });
	   };
	   $scope.sendClicked = function(){
		   $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
		   $scope.fileArray = [];
		   $scope.file_instn_id = '';
    	   $scope.file_user_id = '';
    	   $scope.file_token = '';
    	   $scope.file_merchant_id = '';
		   var gstObj = Object.create(null);
           var institution = '';
           try{
               institution = $('#viewMerchID').val().trim().split(/\s+/)[0];
           }catch(e){}
           console.log(institution);
           institution = (institution != '') ? institution : $cookies['xinstn_id'];
		   gstObj.instn_id = institution;
		   gstObj.fmt_user_id = $cookies['xfmt_user_id'];
		   gstObj.token = $cookies['token'];
		   gstObj.merchant_id = institution;
		   gstObj.filePath = $scope.hash_code+ "/"+institution+"/*";
		   gstObj.sendFlg = 'Y';
		   var arr = window.location.pathname.split('/');
           var path = '/' + arr[1];
           $scope.loading = true;
           $http({
               method: "POST",
               url: path + "/list/merchant/gst/invoice/",
               data: JSON.stringify(gstObj),
               dataType: 'json',
           }).then(function mySucces(response) {
               console.log(JSON.stringify(response));
               if (response.data.resp_code == "7000") {
                   console.log('data '+JSON.stringify(response.data));
                   $("#available_invoice_desc").hide();
            	   $("#no_invoices").show();
                   $("#no_invoices").html("Request to send invoices has been taken");
                   $("#errorBox").html("<i class='fa fa-check'></i>"+"Successfully fetch invoices").removeClass("error-found  hidden").addClass("success-found ");
               } else {
                 console.log('error');
                   $("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
               }
               $timeout(function() {
                   $scope.loading = false;
               });
           }, function myError(response) {
               $("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
               console.log(JSON.stringify(response));
               $timeout(function() {
                   $scope.loading = false;
               });
           });
	   };
     $("#due_date").on('focusin',function(){
       $('.ui-datepicker-calendar').css('display','none') ;
     })
	$(function() {
	    $('#due_date').datepicker({
	    	changeMonth: true,
	        changeYear: true,
	        showButtonPanel: true,
	        dateFormat: 'MM yy',
          defaultDate : new Date(),
	        onClose: function(dateText, inst) {
              $scope.hash_code = "";
	            $(this).datepicker('setDate', new Date(inst.selectedYear, inst.selectedMonth, 1));
              $scope.hash_code = ""+inst.selectedYear;
              $scope.hash_code += ((inst.selectedMonth.toString()).length==1 && inst.selectedMonth != 9) ? "0"+(inst.selectedMonth+1) : (inst.selectedMonth+1);
              //$scope.hash_code += "/"+$cookies['xinstn_id'];
              //console.log($scope.hash_code);
	        }
	    });
	});
    
	   $scope.SearchMerchant2 = function() {
           $rootScope.SearchMerchant($('#viewMerchID').val(), sucess_data2, failed_data);
       };
       var sucess_data2 = function(data) {
           $scope.merch_id = data;
           $('#viewMerchID').autocomplete({
               'source': $scope.merch_id
           });
           console.log("called second function");
       }
       var failed_data = function(data) {
           console.log("called failed function");
       }

 }]);
