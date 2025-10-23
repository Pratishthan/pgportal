angular.module('theme.demos.UpdateSects', ['datatables', 'datatables.buttons'])
.controller('UpdateSectsController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.all_sections = [];
    $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons(['csv','print','excel']).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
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
        	sect   		: '',
        	sect_desc    : '' 
        };
    } 
	 function add_new() {
		$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.modifyForm_data_flag  = false;
		$scope.modifyForm_data_index = null;
		var length=Object.keys($scope.all_sections).length;
        $scope.Form_Datatobeadded = _Form_Data(length + 1);
    }
    function addForm_Data_modal() {
        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.M_loading = true;
		if(!checkParamData()){
			$scope.M_loading = false;
			return;
		}
		$scope.M_loading = false;
		$scope.all_sections.push(angular.copy($scope.Form_Datatobeadded));
		$('#data_model_close').click();
    }
	function modifyForm_Data_modal() {
        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.M_loading = true;
		if(!checkParamData()){
			$scope.M_loading = false;
			return;
		}
		$scope.all_sections.splice($scope.modifyForm_data_index, 1);
		$scope.M_loading = false;
		$scope.all_sections.splice($scope.modifyForm_data_index, 0,angular.copy($scope.Form_Datatobeadded));
		$('#data_model_close').click();
    }
		
    function modifyForm_data(index) {
    	$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
    	$scope.modifyForm_data_flag  = true;
		$scope.modifyForm_data_index = index;
		console.log(JSON.stringify($scope.all_sections[index]));
		$scope.Form_Datatobeadded = angular.copy($scope.all_sections[index]);
    }
    function removeForm_data(index) {
        $scope.all_sections.splice(index, 1);
    }

	$scope.clear = function(name) {
		if(!$scope.modifyForm_data_flag){
			$scope.Form_Datatobeadded[name] = "";
		}
	};
	
    function checkParamData(){
		if($scope.Form_Datatobeadded.index == "" || $scope.Form_Datatobeadded.index == null || $scope.Form_Datatobeadded.index ==undefined ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Index cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if($scope.Form_Datatobeadded.sect == "" || $scope.Form_Datatobeadded.sect == null || $scope.Form_Datatobeadded.sect ==undefined ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Section cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if($scope.Form_Datatobeadded.sect_desc == "" || $scope.Form_Datatobeadded.sect_desc == null || $scope.Form_Datatobeadded.sect_desc ==undefined ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Section Description cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		} else if(RegExCompare('[^0-9A-Za-z_\\- ]',$scope.Form_Datatobeadded.sect)||$scope.Form_Datatobeadded.sect.length>4){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Section is invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;			
		} else if(RegExCompare('[^0-9A-Za-z_\\- ]',$scope.Form_Datatobeadded.sect_desc)||$scope.Form_Datatobeadded.sect_desc.length>10){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Section description is invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;			
		}
		$scope.Form_Datatobeadded.sect 		= $scope.Form_Datatobeadded.sect.toString().toUpperCase();
		for (p in $scope.all_sections){
			if($scope.all_sections[p].index == $scope.Form_Datatobeadded.index && $scope.all_sections[p].sect == $scope.Form_Datatobeadded.sect){
				break;
			}

			if($scope.all_sections[p].index == $scope.Form_Datatobeadded.index){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Index.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
			if($scope.all_sections[p].sect == $scope.Form_Datatobeadded.sect){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Standard.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
			if($scope.all_sections[p].sect_desc == $scope.Form_Datatobeadded.sect_desc){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Standard description.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
		return true;
	}
    $scope.init = function(){
    	fetchParams();
	};
	function fetchParams(){
		var authData = new Object();
		authData.merchantId                  = $cookies['xmerch_id'];
		authData.instn_id                    = $cookies['xinstn_id'];
		authData.fmt_user_id                   = $cookies['xfmt_user_id'];
		authData.user_id                     = $cookies['xuser_id'];
		authData.device_type                  = "7";
		authData.token                       = $cookies['xtoken'];
		authData.columns_needed              = "Section";		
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
   	        		var sec_json  = Object.create(null);
   	        		sec_json =  JSON.parse(json_returned.Section);
					
   	        		$scope.all_sections = [];
   	        		var i=1;
   	        		for(var j in sec_json ){
   	        			var sec_json_obj 	    = new Object();
   	        			sec_json_obj.index      = i++; 
   	        			sec_json_obj.sect       =  sec_json[j].value;
   	        			sec_json_obj.sect_desc  = sec_json[j].desc;
						$scope.all_sections.push(angular.copy(sec_json_obj));
					}
   	        	});
	   	        //console.log("result"+response.data.response_code);
				$timeout(function(){
						$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
				});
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
     
     $scope.updateParams= function(){
    	 $("#errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
 		var authData = new Object();
 		authData.device_type                 = "7";
 		var param_json    					 = Object.create(null);
 		param_json.key						 = "Section";
 		var values   				 		 = [];
 		for (p in $scope.all_sections){
 			var sec_json_obj 	  = new Object();
 			sec_json_obj.value	  = $scope.all_sections[p].sect.toString().toUpperCase();
 			sec_json_obj.desc     = $scope.all_sections[p].sect_desc; 
 			values.push(sec_json_obj);
		}
		param_json.values				    = JSON.stringify(values);
 		authData.param_list					= [];
		console.log(JSON.stringify(param_json))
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
    	        	$("#errorBox").html("<i class='fa fa-check'></i>"+"Successfully updated new Sections list").removeClass("error-found  hidden").addClass("success-found ");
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
