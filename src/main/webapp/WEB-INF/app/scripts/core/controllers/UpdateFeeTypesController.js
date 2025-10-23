angular.module('theme.demos.UpdateFeeTypes', ['datatables', 'datatables.buttons'])
.controller('UpdateFeeTypesController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.all_Fee_types = [];
    $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
    $scope.dtColumnDefs = [
        DTColumnDefBuilder.newColumnDef(0),
        DTColumnDefBuilder.newColumnDef(1),        
        DTColumnDefBuilder.newColumnDef(2),
        DTColumnDefBuilder.newColumnDef(3),
      ];
    $scope.Form_Datatobeadded = _Form_Data(1);
    $scope.addForm_Data_modal = addForm_Data_modal;
	$scope.modifyForm_Data_modal = modifyForm_Data_modal;
	$scope.add_new = add_new;
    $scope.modifyForm_data = modifyForm_data;
    $scope.removeForm_data = removeForm_data;
	function _Form_Data(id) {
        return {
        	index 		: id,
        	fee   		: "",
        	fee_desc    : "",
        	fee_amt 	: "",
			disc_flag	: false
        };
    } 
	 function add_new() {
		 $scope.lateFee   =  false;
		 $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.modifyForm_data_flag  = false;
		$scope.modifyForm_data_index = null;
		var length=Object.keys($scope.all_Fee_types).length;
        $scope.Form_Datatobeadded = _Form_Data(length + 2);
    }
    function addForm_Data_modal() {
    	$scope.lateFee   =  false;
        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.M_loading = true;
		if(!checkParamData()){
			$scope.M_loading = false;
			return;
		}
		$scope.M_loading = false;
		$scope.all_Fee_types.push(angular.copy($scope.Form_Datatobeadded));
		$('#data_model_close').click();
    }
	function modifyForm_Data_modal() {
        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.M_loading = true;
		if(!checkParamData()){
			$scope.M_loading = false;
			return;
		}
		$scope.all_Fee_types.splice($scope.modifyForm_data_index, 1);
		$scope.M_loading = false;
		$scope.all_Fee_types.splice($scope.modifyForm_data_index, 0,angular.copy($scope.Form_Datatobeadded));
		$('#data_model_close').click();
    }
		
    function modifyForm_data(index) {
    	$scope.lateFee   =  false;
    	$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.modifyForm_data_flag  = true;
		$scope.modifyForm_data_index = index;
		console.log(JSON.stringify($scope.all_Fee_types[index]));
		if($scope.all_Fee_types[index].fee == "LATEF"){
			if($scope.all_Fee_types[index].freq == "" || $scope.all_Fee_types[index].freq == undefined ||$scope.all_Fee_types[index].freq == null){
				$scope.all_Fee_types[index].freq = "";
			};
			$scope.lateFee   =  true;	
		}
		$scope.Form_Datatobeadded = angular.copy($scope.all_Fee_types[index]);
    }
    function removeForm_data(index) {
        $scope.all_Fee_types.splice(index, 1);
    }
   function checkParamData(){
		if($scope.Form_Datatobeadded.index == "" || $scope.Form_Datatobeadded.index == null || $scope.Form_Datatobeadded.index ==undefined ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Index cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if($scope.Form_Datatobeadded.fee == "" || $scope.Form_Datatobeadded.fee == null || $scope.Form_Datatobeadded.fee ==undefined ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if($scope.Form_Datatobeadded.fee_desc == "" || $scope.Form_Datatobeadded.fee_desc == null || $scope.Form_Datatobeadded.fee_desc ==undefined ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type Description cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		} else if(RegExCompare('[^0-9A-Za-z_\\-]',$scope.Form_Datatobeadded.fee)||$scope.Form_Datatobeadded.fee.length>5){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type is invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;			
		} else if(RegExCompare('[^0-9A-Za-z_\\- ]',$scope.Form_Datatobeadded.fee_desc)||$scope.Form_Datatobeadded.fee_desc.length>50){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type description is invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;			
		}
		
		for (p in $scope.all_Fee_types){
			if($scope.all_Fee_types[p].index == $scope.Form_Datatobeadded.index && $scope.all_Fee_types[p].fee == $scope.Form_Datatobeadded.fee){
				break;
			}
			if($scope.all_Fee_types[p].index == $scope.Form_Datatobeadded.index){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Index.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
			if($scope.all_Fee_types[p].fee == $scope.Form_Datatobeadded.fee){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Fee Type.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
			if($scope.all_Fee_types[p].fee_desc == $scope.Form_Datatobeadded.fee_desc){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Fee Type description.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		if($scope.Form_Datatobeadded.fee_amt == null || $scope.Form_Datatobeadded.fee_amt ==undefined || $scope.Form_Datatobeadded.fee_amt == ""){
			if($scope.Form_Datatobeadded.fee == "LATEF"){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Late fee type Needs a defualt ammount in mandatory").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
			$scope.Form_Datatobeadded.fee_amt = "";
		}else if(RegExCompare('[^0-9.]',$scope.Form_Datatobeadded.fee_amt) && !$scope.Form_Datatobeadded.disc_flag){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid Amount").removeClass("success-found  hidden").addClass("error-found ");
			return false;			
		}else if(RegExCompare('[^\-0-9.]',$scope.Form_Datatobeadded.fee_amt) && $scope.Form_Datatobeadded.disc_flag){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid Amount").removeClass("success-found  hidden").addClass("error-found ");
			return false;			
		}
		if($scope.Form_Datatobeadded.fee =="LATEF"){
			if($scope.Form_Datatobeadded.freq =="" ||$scope.Form_Datatobeadded.freq ==null || $scope.Form_Datatobeadded.freq ==undefined){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Enter the frequency in which late fee will be applied").removeClass("success-found  hidden").addClass("error-found ");
					return false;
			}else if(RegExCompare('[^0-9]',$scope.Form_Datatobeadded.freq)){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid frequency").removeClass("success-found  hidden").addClass("error-found ");
				return false;			
			}
		}
		$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		return true;
	}
    $scope.init = function(){
    	fetchParams();
    	
	};
	$scope.clear = function(name) {
           if (!$scope.modifyForm_data_flag) {
               $scope.Form_Datatobeadded[name] = "";
           }
      };
	function fetchParams(){
		var authData 						 = new Object();
		authData.merchantId                  = $cookies['xmerch_id'];
		authData.instn_id                    = $cookies['xinstn_id'];
		authData.fmt_user_id                 = $cookies['xfmt_user_id'];
		authData.user_id                     = $cookies['xuser_id'];
		authData.device_type                 = "7";
		authData.token                       = $cookies['xtoken'];
		authData.columns_needed              = "Fee_types";		
		console.log(JSON.stringify(authData));
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $scope.loading = true;
		$http({
   	        method : "POST",
   	        url : path+"/fetchFrom/SchoolParams",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
			console.log(JSON.stringify(response));
			if(response.data.respCode == "7000") {
   	        	console.log(JSON.stringify(response.data));
   	        	  var json_returned  = Object.create(null);
   	        	$timeout(function(){
   	        		console.log("values "+response.data.valuesInString);
   	        		json_returned =  JSON.parse(response.data.valuesInString);
   	        		var Fee_types_json  = Object.create(null);
   	        		Fee_types_json =  JSON.parse(json_returned.Fee_types);
					
   	        		$scope.all_Fee_types = [];
   	        		var i=1;
   	        		for(var j in Fee_types_json ){
						var Fee_types_json_obj 	  = new Object();
						Fee_types_json_obj.index    = i++; 
						Fee_types_json_obj.fee      = Fee_types_json[j].value;
						Fee_types_json_obj.fee_desc = Fee_types_json[j].desc;
						if(Fee_types_json[j].hasOwnProperty("fee_amt")){
							Fee_types_json_obj.fee_amt = Fee_types_json[j].fee_amt;
						}else{
							Fee_types_json_obj.fee_amt = "";
							
						}
						if(Fee_types_json[j].hasOwnProperty("fee_temp")){
							Fee_types_json_obj.fee_temp = Fee_types_json[j].fee_temp;
						}else{
							Fee_types_json_obj.fee_temp = "N";
							
						}
						if(Fee_types_json[j].hasOwnProperty("disc")){
							if(Fee_types_json[j].disc =="Y"){
								Fee_types_json_obj.disc_flag = true;
							}else{
								Fee_types_json_obj.disc_flag = false;
							}
						}else{
							Fee_types_json_obj.disc_flag = false;
							
						}
						if(Fee_types_json_obj.fee == "LATEF"){
							if(Fee_types_json[j].hasOwnProperty("freq")){
								Fee_types_json_obj.freq = Fee_types_json[j].freq;
							}else{
								Fee_types_json_obj.freq = "";
								
							}
						}
						$scope.all_Fee_types.push(angular.copy(Fee_types_json_obj));
					};
   	        	});
	   	        //console.log("result"+response.data.response_code);
				$timeout(function(){
						$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				});
			}else{
				$("#errorBox").html(response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
			}
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    }, function myError(response) {
			$("#errorBox").html(" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading = false;
	        });
   	    });
     };
     
     $scope.updateParams= function(){
    	 $("#errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
 		var authData = new Object();
 		authData.device_type                 = "7";
 		var param_json    					 = Object.create(null);
 		param_json.key						 = "Fee_types";
 		var values   				 		 = [];
 		for (p in $scope.all_Fee_types){
 			var fee_type_json_obj 	   		= new Object();
 			fee_type_json_obj.value	   		= $scope.all_Fee_types[p].fee;
 			fee_type_json_obj.desc     		= $scope.all_Fee_types[p].fee_desc;
 			fee_type_json_obj.fee_amt  		= $scope.all_Fee_types[p].fee_amt;
			fee_type_json_obj.fee_temp 		=  "N";
			if($scope.all_Fee_types[p].disc_flag){
				fee_type_json_obj.disc 		=  "Y";
			}else{
				fee_type_json_obj.disc 		=  "N";
			}
			if($scope.all_Fee_types[p].fee == "LATEF"){
				if($scope.all_Fee_types[p].fee_amt == ""){
					$("#errorBox").html("<i class='fa fa-warning'></i> Late fee should have a default amount").removeClass("success-found  hidden").addClass("error-found ");
					return;
				}
				fee_type_json_obj.freq  	=  $scope.all_Fee_types[p].freq;	
			}
 			values.push(fee_type_json_obj);
		}
		param_json.values				    = JSON.stringify(values);
 		authData.param_list					= [];
		console.log(JSON.stringify(param_json));
 		authData.param_list.push(param_json);
 		console.log(JSON.stringify(authData));
 		var arr=window.location.pathname.split('/');
 	    var path='/'+arr[1];
 	    $scope.loading = true;
 		$http({
    	        method : "POST",
    	        url : path+"/Update/SchoolParams",
    	        data : JSON.stringify(authData),
    	        dataType: 'json',
    	    }).then(function mySucces(response) {
 			console.log(JSON.stringify(response));
 			if(response.data.respCode == "7000") {
    	        	console.log(JSON.stringify(response.data));
    	        	$("#errorBox").html("<i class='fa fa-check'></i>"+"Successfully updated new Fee Types list").removeClass("error-found  hidden").addClass("success-found ");
 			}else{
 				$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
 			}
    	    	$timeout(function(){
 	            $scope.loading = false;
 	        });
    	    }, function myError(response) {
 			$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
    	    	console.log(JSON.stringify(response));
    	    	$timeout(function(){
 	            $scope.loading = false;
 	        });
    	    });
      };
	 function RegExCompare(reg,text){
		var regex = new RegExp(reg);
		return regex.test(text);
	}

}]);
