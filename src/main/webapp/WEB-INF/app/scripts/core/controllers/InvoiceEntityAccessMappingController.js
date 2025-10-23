angular.module('theme.demos.InvoiceEntityAccessMappingController', ['datatables', 'datatables.buttons','ngSanitize'])
.controller('InvoiceEntityAccessMappingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route','DTOptionsBuilder', 'DTColumnDefBuilder' ,'$sce',function($scope, $theme, $http, $cookies, $rootScope ,$timeout, $route,DTOptionsBuilder, DTColumnDefBuilder,$sce) {


    $scope.init = function(){
    	$scope.party_id     		= "";
    	$scope.temp_user_data_list  = {};
    	$scope.users_master_data    = {};
    	$scope.users_data_list      = {};
    	$scope.agentList            = [];
		$scope.fetched      		= false;
		$scope.assigned      		= false;
		$scope.newMappingAdded      = false;
		$scope.agent_dflt_len   	= 0;
		$scope.fetchBuyers();
		$scope.fetchUsers();
	};
	
	$scope.fetchBuyers =function(){
		if($rootScope.partiesForMapping == undefined || $rootScope.partiesForMapping == null
				|| $rootScope.partiesForMapping.length == 0){
			var fetchPartiesData = {};
			fetchPartiesData.for_mapping  = 'Y';
			$scope.loading = true;
			$rootScope.CommonServerCall(fetchPartiesData,'/sub/party/list',$scope.subPartyFetchSuccess, $scope.resp_failure);
		}else{
			$scope.autoSuggestSetup();
		}
	}
	$scope.subPartyFetchSuccess = function(response) {
		if(response.resp_code == "7000") {
			$rootScope.partiesForMapping = [];
			var partiesData = response.requests;
			for(var i in partiesData){
				$rootScope.partiesForMapping.push(partiesData[i].party_instn_id+"-"+partiesData[i].ext_id+"-"+partiesData[i].party_name);
			}
			$rootScope.partiesForMapping.push("ALL");
			$scope.autoSuggestSetup();
		}else{
			$("#errorBox").html(get_formatted_data(response.resp_msg,MESSAGE, '',FAILURE)).removeClass("hidden");
		}
		$scope.loading = false;
	}
	$scope.autoSuggestSetup = function(){
		$("#party_id").autocomplete({
            source: $rootScope.partiesForMapping,
            minlength: 2
        });
	}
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
	]).withPaginationType('full_numbers').withOption('order', []).withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
	$scope.dtColumnDefs = [
		DTColumnDefBuilder.newColumnDef(0),
		DTColumnDefBuilder.newColumnDef(1),
		DTColumnDefBuilder.newColumnDef(2),
		DTColumnDefBuilder.newColumnDef(3),
		DTColumnDefBuilder.newColumnDef(4)
	];
	
	$scope.reloadCtrlr = function() {
		$scope.party_id     		= "";
		$scope.temp_user_data_list  = {};
		$scope.fetched      		= false;
		$scope.assigned      		= false;
		$scope.agentList            = [];
	};	  
	
	//var final_list = mainList.filter(value => -1 === toSearchList.indexOf(value));
	$scope.fetchAgents  = function(){
		if(isEmpty($("#party_id").val())){
			$("#errorBox").html(get_formatted_data("Enter Buyer Id",MESSAGE, '',FAILURE)).removeClass("hidden");
		}else{
			$("#errorBox").html("").addClass("hidden");
			$scope.newMappingAdded 				= false;
			$scope.agentList 				    = [];
			var reqData                     	= {};
			reqData.sub_party_instn_id 			= $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
			reqData.incl_deactivated 			= "Y";
			$scope.temp_data_mapped_users       = angular.copy($scope.users_data_list);
			console.log("fetchAuthorizedAgents, reqData : " + JSON.stringify(reqData));
			$rootScope.CommonServerCall(reqData,'/sub/party/agent/fetch/list',$scope.subPartyAgentsFetchSuccess, $scope.resp_failure);
		}
	}
	
	$scope.subPartyAgentsFetchSuccess = function(response) {
		if(response.resp_code == "7000") {
			$("#errorBox").html("").addClass("hidden");
			 var reqs = response.requests;
			 for(i in reqs){
				if(reqs[i].disable_flg == "1"){
					reqs[i].status = "Deactivated";
				}else if(reqs[i].disable_flg == "0"){
					reqs[i].status = "Active";
				}
				reqs[i].role_for   = roleMap[reqs[i].udf_role];
				reqs[i].new_flg    = false;
				delete $scope.temp_data_mapped_users[generateKey(reqs[i].fmt_id,reqs[i].first_name)]; 
			 }
			 $scope.agentList 			= reqs;
			 $scope.agent_dflt_len      = i;
			 
		}else {
			$("#errorBox").html(get_formatted_data("No authorized agents found",MESSAGE, '',FAILURE)).removeClass("hidden");
		}
		$scope.fetched             = true;
	}
	
	$scope.resp_failure =function(response) {
	    $("#errorBox").html(get_formatted_data("Internal server error",MESSAGE, '',FAILURE)).removeClass("hidden");
	    $scope.loading = false;
	};
	$scope.addUser = function(){
		if(isEmpty($scope.user_id)){
			$("#M_errorBox").html(get_formatted_data("Enter a user id",MESSAGE, '',FAILURE)).removeClass("hidden");
		}else{
			$("#M_errorBox").html("").addClass("hidden");
			var user_id =  splitKey($scope.user_id);
			console.log(user_id);
			console.log($scope.users_master_data.hasOwnProperty(user_id));
			if($scope.users_master_data.hasOwnProperty(user_id)){
				var user_details  = $scope.users_master_data[user_id];
				if($scope.temp_data_mapped_users.hasOwnProperty(generateKey(user_details.fmt_user_id
						,user_details.user_first_name))){
					var obj 		= {};
					obj.status 		= "";
					obj.fmt_id 		= user_details.fmt_user_id;
					obj.first_name  = user_details.user_first_name;
					obj.role_for  	= roleMap[user_details.udf_role];
					obj.new_flg     = true;
					$scope.agentList[$scope.agentList.length] = obj;
					delete $scope.temp_data_mapped_users[generateKey(obj.fmt_id,obj.first_name)];
					$scope.newMappingAdded 				= true;
					$("#data_model_close").click();
				}else{
					$("#M_errorBox").html(get_formatted_data("Already mapped",MESSAGE, '',FAILURE)).removeClass("hidden");
				}
			}else{
				$("#M_errorBox").html(get_formatted_data("Invalid user id ",MESSAGE, '',FAILURE)).removeClass("hidden");
			}
		}
	}
	
	$scope.removeUserData = function(index){
		$scope.temp_data_mapped_users[generateKey($scope.agentList[index].fmt_id,$scope.agentList[index].first_name)] = ""; 
		$scope.agentList.splice(index, 1);
		var newEntryDone = false;
		for(i = $scope.agent_dflt_len;i<$scope.agentList.length;i++){
			if($scope.agentList[i].new_flg){
				var entityMappingdata = {};
				entityMappingdata.from_entity_fmt_id = $scope.agentList[i].fmt_id;
				entityMappingdata.to_instn_id        = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
				entityMappingData.requests[j] 		 = entityMappingdata;
				newEntryDone = true;
			}
		}		
		if(!newEntryDone){
			$scope.newMappingAdded 				= false;
		}
	}
	$scope.addNewMapping = function(){
		$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		$scope.user_id = "";
		$("#M_errorBox").html("").addClass("hidden");
		$("#user_inp").autocomplete({
	        source: Object.keys($scope.temp_data_mapped_users),
	        minlength: 2
	    });
	}
	$scope.updateMapping = function(){
		$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		var entityMappingData  = {};
		entityMappingData.requests = [];
		var j = 0;
		var newEntryDone = false;
		for(i = $scope.agent_dflt_len;i<$scope.agentList.length;i++){
			if($scope.agentList[i].new_flg){
				var entityMappingdata = {};
				entityMappingdata.from_entity_fmt_id = $scope.agentList[i].fmt_id;
				entityMappingdata.to_instn_id        = $rootScope.returnSubPartyInstnIdFromStr($("#party_id").val());
				entityMappingData.requests[j] 		 = entityMappingdata;
				newEntryDone = true;
			}
		}
		if(!newEntryDone){
			$("#errorBox").html(get_formatted_data("No new records to update mapping",MESSAGE, '',FAILURE)).removeClass("hidden");
			return;
		}
		$scope.loading = true;
		$scope.newMappingAdded 				= false;
		$rootScope.CommonServerCall(entityMappingData,'/bulk/entity/mapping/INV_RES/add',
				$scope.subMappingSuccess, $scope.resp_failure);
		
	}
	$scope.subMappingSuccess = function(response) {
		if(response.resp_code == "7000") {
			$("#errorBox").html(get_formatted_data("Successfully mapped",MESSAGE, '',SUCCESS)).removeClass("hidden");
			$scope.assigned = true;
		} else if (response.resp_code == "7436") {
                $("#errorBox").html(get_formatted_data("Mapping success with " +
            		response.success_count + " success record(s) and " +
            		response.error_count +
                    "record(s) have failed. ",MESSAGE, '',FAILURE)).removeClass("hidden");
            } else if (response_data.resp_code == "7406" && response_data.requests.length == 1) {
            	$("#errorBox").html(get_formatted_data("Mapping failed with " +
                    "following error :" + response.requests[0].resp_msg,MESSAGE, '',FAILURE)).removeClass("hidden");
            } else {
                if (response.requests!=null &&  response.requests.length > 1) {
                    var err_msg = response.requests[0].resp_msg;
                    var same_error = true;
                    for (var i = 0; i < response.requests.length; i++) {
                        if (err_msg != response.requests[i].resp_msg) {
                            same_error = false;
                            break;
                        }
                    }
                    if (same_error) {
                    	$("#errorBox").html(get_formatted_data("Mapping failed with the following error :" +
                            err_msg ,MESSAGE, '',FAILURE)).removeClass("hidden");
                    } else {
                    	$("#errorBox").html(get_formatted_data("Mapping failed with multiple" +
                            " reasons.",MESSAGE, '',FAILURE)).removeClass("hidden");
                    }
                } else {
                	$("#errorBox").html(get_formatted_data(response.resp_msg,MESSAGE, '',FAILURE)).removeClass("hidden");
                }
            }

		$scope.loading = false;
	}
	
	$scope.fetchUsers = function() {
	    $scope.Form_Data= [];
	    $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
        $scope.fetchUserData            	  = Object.create(null);
        $scope.fetchUserData.exclRoles        = "014,004"; 
        $rootScope.CommonServerCall($scope.fetchUserData,'/fetch/users',$scope.fetchUsersSuccess, $scope.resp_failure);
	};
	
	$scope.fetchUsersSuccess = function(response){
		console.log(JSON.stringify(response));
		if(response.respCode == "7000") {
			var users_list = response.users_list;
			for(var i in users_list){
				$scope.users_master_data[users_list[i].fmt_user_id]  = users_list[i];
				var key = generateKey(users_list[i].fmt_user_id ,users_list[i].user_first_name);
				$scope.users_data_list[key]  = "Internal Data";
			}
			$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
		}else{
			$("#errorBox").html(get_formatted_data(response.respMsg,MESSAGE, '',FAILURE)).removeClass("hidden");
		}
        $scope.loading = false;
	}
	function generateKey(fmt_user_id,name){
		if(isEmpty(name)){
			return fmt_user_id+"-"+"";
		}else{
			return fmt_user_id+"-"+name;
		}
	} 
	function splitKey(key){
		return key.split("-")[0];
	} 
}]);
