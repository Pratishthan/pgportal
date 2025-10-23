angular.module('theme.demos.addBene', [])
    .controller('addBeneController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route) {
        'use strict';
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $scope.instnId = $cookies['xinstn_id'];
        $scope.init = function() {
        	$scope.add_bene		    		= {};
			$scope.add_bene.bene_country    = "India";
        	$scope.requested				= false;
        	if((split_instr_enabled == null || split_instr_enabled=="N")){
				$("#split").click();
				return;
			}
        };
        $scope.reloadCtrlr = function() {
            $route.reload();
        };


        $scope.add_beneficiary = function() {
        	if((split_instr_enabled == null || split_instr_enabled=="N")){
				$("#split").click();
				return;
			}
        	if($scope.add_bene.bene_id == null ||$scope.add_bene.bene_id == undefined ||$scope.add_bene.bene_id == ""){
         		$("#errorBox").html(get_formatted_data("Beneficiary id is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.bene_id,'[^0-9A-Za-z_]') || $scope.add_bene.bene_id.length >16){
        		$("#errorBox").html(get_formatted_data("Beneficiary id is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if($scope.add_bene.bene_id == $scope.instnId){
        		$("#errorBox").html(get_formatted_data("Beneficiary id and merchant id cannot be same",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.bene_name == null ||$scope.add_bene.bene_name == undefined ||$scope.add_bene.bene_name == ""){
        		$("#errorBox").html(get_formatted_data("Beneficiary name is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.bene_name,'[^A-z0-9 ]') || $scope.add_bene.bene_name.length >16){
        		$("#errorBox").html(get_formatted_data("Beneficiary name is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.account_name == null ||$scope.add_bene.account_name == undefined ||$scope.add_bene.account_name == ""){
        		$("#errorBox").html(get_formatted_data("Account name is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.account_name,'[^A-z0-9 \\& \\.]') || $scope.add_bene.account_name.length >100){
        		$("#errorBox").html(get_formatted_data("Account name is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.account_no == null ||$scope.add_bene.account_no == undefined ||$scope.add_bene.account_no == ""){
        		$("#errorBox").html(get_formatted_data("Account number is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.account_no,'[^A-Z0-9]') || $scope.add_bene.account_no.length >24){
        		$("#errorBox").html(get_formatted_data("Account number is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
			console.log($scope.add_bene.ifsc_code);
        	if($scope.add_bene.ifsc_code == null ||$scope.add_bene.ifsc_code == undefined ||$scope.add_bene.ifsc_code == ""){
        		$("#errorBox").html(get_formatted_data("IFSC code is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(!RegExCompare($scope.add_bene.ifsc_code,'[A-Za-z]{4}[a-zA-Z0-9]{7}') || $scope.add_bene.ifsc_code.length !=11){
        		$("#errorBox").html(get_formatted_data("IFSC code is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}        	
        	if($scope.add_bene.pin_code == null ||$scope.add_bene.pin_code == undefined ||$scope.add_bene.pin_code == ""){
        		$("#errorBox").html(get_formatted_data("Pin code is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.pin_code,'[^0-9]') || $scope.add_bene.pin_code.toString().length !=6){
        		$("#errorBox").html(get_formatted_data("Pin code is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.gstin == null ||$scope.add_bene.gstin == undefined ||$scope.add_bene.gstin == ""){
        		$("#errorBox").html(get_formatted_data("GSTIN is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.gstin,'[^A-z0-9]') || $scope.add_bene.gstin.length >16){
        		$("#errorBox").html(get_formatted_data("GSTIN is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.bene_email == null ||$scope.add_bene.bene_email == undefined ||$scope.add_bene.bene_email == ""){
        		$("#errorBox").html(get_formatted_data("Email is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(!RegExCompare($scope.add_bene.bene_email,'[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$') || $scope.add_bene.bene_email.length >128){
        		$("#errorBox").html(get_formatted_data("Email is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.bene_address1 == null ||$scope.add_bene.bene_address1 == undefined ||$scope.add_bene.bene_address1 == ""){
        		$("#errorBox").html(get_formatted_data("Address 1 is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.bene_address1,'[^A-z0-9 \\, \\.]') || $scope.add_bene.bene_address1.length >128){
        		$("#errorBox").html(get_formatted_data("Address 1 is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.bene_address2 == null ||$scope.add_bene.bene_address2 == undefined ||$scope.add_bene.bene_address2 == ""){
        		console.log("address 2 is blank")
        	}else if(RegExCompare($scope.add_bene.bene_address2,'[^A-z0-9 \\, \\.]') || $scope.add_bene.bene_address2.length >128){
        		$("#errorBox").html(get_formatted_data("Address 2 is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}        	
        	if($scope.add_bene.pan_no == null ||$scope.add_bene.pan_no == undefined ||$scope.add_bene.pan_no == ""){
        		$("#errorBox").html(get_formatted_data("Pan No. is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.pan_no,'[^A-z0-9]') || $scope.add_bene.pan_no.length >32){
        		$("#errorBox").html(get_formatted_data("Pan No. is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}        	
        	if($scope.add_bene.bene_city == null ||$scope.add_bene.bene_city == undefined ||$scope.add_bene.bene_city == ""){
        		$("#errorBox").html(get_formatted_data("City is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.bene_city,'[^A-z0-9]') || $scope.add_bene.bene_city.length >64){
        		$("#errorBox").html(get_formatted_data("City is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}        	
        	if($scope.add_bene.bene_country == null ||$scope.add_bene.bene_country == undefined ||$scope.add_bene.bene_country == ""){
        		$("#errorBox").html(get_formatted_data("Country is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}else if(RegExCompare($scope.add_bene.bene_country,'[^A-z0-9]') || $scope.add_bene.bene_country.length >64){
        		$("#errorBox").html(get_formatted_data("Country is invalid",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	if($scope.add_bene.bene_state == null ||$scope.add_bene.bene_state == undefined ||$scope.add_bene.bene_state == ""){
        		$("#errorBox").html(get_formatted_data("State is mandatory",MESSAGE,'',FAILURE)).removeClass("hidden");
        		return;
        	}
        	$("#errorBox").html("").addClass("hidden");
            var authData 			= $scope.add_bene;
            console.log("upsert form input data "+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/beneficiary/create",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
            	console.log(JSON.stringify(response));
            	$scope.loading = false;
    			if(response.data.resp_code == "7000") {
    				$("#errorBox").html(get_formatted_data("Succesfully added ",MESSAGE,'',SUCCESS)).removeClass("hidden");
    				$scope.requested			=  true;
    			}else{
    				$("#errorBox").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE)).removeClass("hidden");
    			}
            }, function myError(response) {
                $timeout(function() {
                	$scope.loading = false;
                }, 1000);
            });
        };
        function checkForBlank(val) {
            if (val == null || val == undefined ||val == "") {
                return true;
            }
            return false;
        }
		function RegExCompare(text,reg) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
        $.getJSON("assets/json/all_states.json", function(data) {
            $scope.states = [];
            for (var i = 0; i < data.length; i++) {
                var state = {};
                state.name = data[i].Name;
                state.code = data[i].code;
                $scope.states.push(state);
            }
        });

    }]);
	