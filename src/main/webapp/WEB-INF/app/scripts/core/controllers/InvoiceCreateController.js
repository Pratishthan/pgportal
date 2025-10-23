
angular.module('theme.demos.Invoice_create', [])
.controller('InvCreateController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route) {
	$scope.loading = false;
	$scope.inv_cre = [];
	$scope.clear = function(name) {
		$('input[name='+name+']').val('');
	};
	$scope.reloadCtrlr = function(){
		$("#errorBox1").html(" ");
		$route.reload();
	};
	$scope.CreateInv = function () {
		   if(checkPrams()){
				   $scope.CreateInvObj = Object.create(null);
				   $scope.CreateInvObj.instnId     = $cookies['xinstn_id'];
				   $scope.CreateInvObj.userId      = $cookies['xuser_id'];
				   $scope.CreateInvObj.fmtUserId   = $cookies['xfmt_user_id'];
				   $scope.CreateInvObj.deviceId    = "7";
				   $scope.CreateInvObj.deviceType  = "7";
				   $scope.CreateInvObj.token       = $cookies['xtoken'];
				   $scope.CreateInvObj.merchant_id = $cookies['xinstn_id']; 
				   $scope.CreateInvObj.payerId	   = $scope.inv_cre.payer_id;
				  /* if($scope.inv_cre.inv_date!=null){
						var inv_date = $rootScope.formatDate($scope.inv_cre.inv_date,"");
						$scope.CreateInvObj.invDate	   = inv_date;
				   }
				   if($scope.inv_cre.exp_date!=null){
						var exp_date = $rootScope.formatDate($scope.inv_cre.exp_date,"dd-MM-yyyy HH:mm:ss");
						$scope.CreateInvObj.dueDate	   = exp_date;
				   }*/
				   $scope.CreateInvObj.invDate     = $('#InvoiceDate').val(); 
				   $scope.CreateInvObj.dueDate	   = $('#ExpiryDate').val();
				   $scope.CreateInvObj.invAmt	   = $scope.inv_cre.invoice_amt;
				   $scope.CreateInvObj.invoiceId   = $scope.inv_cre.inv_no;
				   console.log(JSON.stringify($scope.CreateInvObj));
				   var invoice_war = fetchInv_url();
				   $scope.loading = true;
				   $http({
						method : "POST",
						url : invoice_war+"/create",
						data : JSON.stringify($scope.CreateInvObj),
						dataType: 'json'
					}).then(function mySucces(response) {
						if(response.data.responseCode == "5000") {
							$("#errorBox1").html("<i class='fa fa-check'></i>"+response.data.responseMsg).removeClass("error-found hidden").addClass("success-found");
						}else{
							$("#errorBox1").html("<i class='fa fa-warning'></i>"+response.data.responseMsg).removeClass("success-found hidden").addClass("error-found");
						}
						$scope.loading = false;
					}, function myError(response) {
						$("#errorBox1").html("<i class='fa fa-warning'></i>"+"Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
							$scope.loading = false;
					});
			}else {
				return;
			}
    };
	
	function checkPrams(){
		if($scope.inv_cre.inv_no == "" || $scope.inv_cre.inv_no == null || $scope.inv_cre.inv_no.trim() == ""){
			$("#errorBox1").html("<i class='fa fa-warning'></i>"+"Invoice number cannot be blank or empty").removeClass("success-found hidden").addClass("error-found");
			return false;
		}
		if($scope.inv_cre.payer_id == "" || $scope.inv_cre.payer_id == null || $scope.inv_cre.payer_id.trim() == ""){
			$("#errorBox1").html("<i class='fa fa-warning'></i>"+"Payer Id  cannot be blank or empty").removeClass("success-found hidden").addClass("error-found");
			return false;
		}
		if($scope.inv_cre.invoice_amt == null || $scope.inv_cre.invoice_amt == 0){
			$("#errorBox1").html("<i class='fa fa-warning'></i>"+"invoice amount cannot be blank or 0").removeClass("success-found hidden").addClass("error-found");
			return false;
		}	
		if($('#InvoiceDate').val() == null ||$('#InvoiceDate').val().trim() == ""){
			$("#errorBox1").html("<i class='fa fa-warning'></i>"+"invoice date is mandatory").removeClass("success-found hidden").addClass("error-found");
			return false;
		}
		return true;
	}
	
	 $(function() {
    	  $('#ExpiryDate').daterangepicker({
    	        singleDatePicker: true,
    	        showDropdowns: true,
    	        format: 'DD-MM-YYYY HH:mm:ss'
    	    }, 
    	    function(start, end, label) {
    	      
    	    });
    	  $('#InvoiceDate').daterangepicker({
  	        singleDatePicker: true,
  	        showDropdowns: true,
  	        format: 'DD-MM-YYYY HH:mm:ss'
  	    }, 
  	    function(start, end, label) {
  	      
  	    });

    });
}]);