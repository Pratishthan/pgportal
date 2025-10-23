angular.module('theme.demos.POSRegistrationCtrl', [])
    .controller('POSRegistrationCtrl', ['$scope', '$rootScope', '$theme', '$http', '$cookies', '$timeout','$compile', function($scope, $rootScope, $theme, $http, $cookies, $timeout,$compile) {
		$scope.init = function(){
			$scope.merchant_id = $rootScope.device_merchant_id;
			//console.log("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXx"+$scope.merchant_id);
			$scope.pos_type = {"D": "Digital POS","P":"Paper POS"};
			$scope.international_type = {"Y": "Allowed","N":"Not Allowed"};
			$scope.active_flag = {"N": "Active","Y":"Not Active"};
			$scope.available_type = ["Y","N"];
			$scope.pos_type_list =  ["D","P"];
			$scope.sim_provier_list = ["Airtel","Vodafone","Idea","JIO","Aircel","Reliance","Telenor","BSNL","Tata DoCoMo","MTNL"];
			$scope.pos_provider_list= ["MRL"];
			$scope.fetching_store = false;
			$scope.loading = false;
			$scope.can_inquire 	= false;
			$scope.can_reg		= true;
			$scope.store_id_name_list  = [ ];
			$('#auto').autocomplete({'source':$rootScope.dataX,select: function( event, ui ) { $scope.store_id = "";  } });
			$rootScope.bindDataTable($("#tabletoolsAll"));
			$rootScope.tabletoolsAll.rows().remove().draw();
			$scope.inquireDevice(true);
		};
		$scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };
		$scope.SearchMerchant = function(){
			$scope.fetching_store = true;
			$scope.store_id = "";
		   $rootScope.SearchMerchant($('#auto').val());
		};
		$scope.bind_store = function(){
			$scope.loadingC = false;
			$("#infoBoxC").html("");
			$('#store_id_c').autocomplete({'source':$scope.store_id_name_list});
			//$('#store_id_m').autocomplete({'source':$scope.store_id_name_list});
			$( '#store_id_c').autocomplete( "option", "appendTo", ".eventInsForm");
			//$( '#store_id_m').autocomplete( "option", "appendTo", ".eventInsForm");
			$scope.dev_id_c				= "";
			$scope.store_id_c			= "";
			$scope.terminal_id_c		= "";
			$scope.dev_srl_num_c		= "";
			$scope.device_provider_c	= "";
			$scope.device_type_c		= "";
			$scope.device_active_c		= "";
			$scope.sim_provider_c		= "";
			$scope.sim_number_c			= "";
			$scope.mobile_number_c		= "";
			$scope.international_card_allowed_c = "";
		};
		$scope.SearchStore = function(){
            var merchant_id = $('#auto').val();
			merchant_id  = merchant_id.includes(' ') ? merchant_id.split(" ")[0]:merchant_id;
            //console.log("Entered merchant ID" + merchant_id);
            if (merchant_id == undefined || merchant_id == null || merchant_id == ""){
                $("#errorBox").html(get_formatted_data("Please Enter Merchant ID.",MESSAGE,'',FAILURE));
				//console.log("Entered merchant ID" + merchant_id);
                return;
            }
			$scope.store_id_name_list = [];
            $("#errorBox").html("");
            $http({
                method: "POST",
                url: "/" + window.location.pathname.split('/')[1] + "/get/store/info",
                data: JSON.stringify({
                    "merchId": merchant_id
                }),
                dataType: 'json'
            }).then(function onSucces(response) {
                $('select').prop("disabled", "")
                //console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    $scope.store_list = response.data.stores;
					var len = $scope.store_list.length;
					for (var i = 0; i < len; i++) {
                        //console.log($scope.store_list[i]);
                        if ($scope.store_list[i].storeName == null || $scope.store_list[i].storeName == undefined) {
                            $scope.store_id_name_list.push({
                                "id": $scope.store_list[i].storeId,
                                "value": $scope.store_list[i].storeId + " " + $scope.store_list[i].storeId
                            });
                        } else {
                            $scope.store_id_name_list.push({
                                "id": $scope.store_list[i].storeId,
                                "value": $scope.store_list[i].storeName + " " + $scope.store_list[i].storeId
                            });
                        }
                    }
					//console.log("Fetched this place "+$scope.store_id_name_list);
					$('#auto_store_c').autocomplete({'source':$scope.store_id_name_list});
					$('#auto_store_m').autocomplete({'source':$scope.store_id_name_list});
                    $scope.fetching_store = false;
					$scope.loading = false;
                }
            }, function onError(response) {
                $scope.loading = false;
                //console.log(JSON.stringify(response));
                $scope.fetching_store = false;
            });
        }
		$scope.check_prev_merc_id = function(){
			var merchant_id = $('#auto').val();
			merchant_id  = merchant_id.includes(' ') ? merchant_id.split(" ")[0]:merchant_id;
            //console.log("Entered merchant ID" + merchant_id);
            if (merchant_id == undefined || merchant_id == null || merchant_id == ""){
                $scope.can_inquire 	= false;
				$scope.can_reg		= true;
                return;
            }
			if(merchant_id == $scope.merchant){
				//console.log("Both merchant are same")
				$scope.can_inquire 	= true;
				$scope.can_reg		= false;
			}else{
				//console.log("Both merchant are different")
				$scope.can_inquire 	= false;
				$scope.can_reg		= true;
			}
		}
		$scope.inquireDevice = function(flag){
			var merchant_id = $scope.merchant_id;
			merchant_id  = merchant_id.includes(' ') ? merchant_id.split(" ")[0]:merchant_id;
			//console.log("MERCHANT ID"+$scope.merchant_id);
			//console.log("MERCHANT ID"+$scope.merchant_id);
            //console.log("Entered merchant ID" + merchant_id);
			//console.log("Entered merchant ID" + merchant_id);
            if (merchant_id == undefined || merchant_id == null || merchant_id == ""){
                $("#errorBox").html(get_formatted_data("Please Enter Merchant ID.",MESSAGE,'',FAILURE));
				//console.log("Entered merchant ID" + merchant_id);
                return;
            }
			$scope.merchant = merchant_id;
			$scope.loading = true;
            $("#errorBox").html("");
			$rootScope.tabletoolsAll.rows().remove().draw();
            $http({
                method: "POST",
                url: "/" + window.location.pathname.split('/')[1] + "/pos/list",
                data: JSON.stringify({
                    "pos_instn_id": merchant_id,
					"device_id":"7"
                }),
                dataType: 'json'
            }).then(function onSucces(response) {
				$scope.loading = false;
					if(flag){
						$scope.SearchStore();
					}
                //console.log(JSON.stringify(response));
				$scope.device_list = response.data.request_list;
				//console.log($scope.device_list);
				if(response.data.resp_code == "7144"){
					$scope.can_inquire 	= true;
					$scope.can_reg		= false;
				}
                if (response.data.resp_code == "7000") {
					$scope.can_inquire 	= true;
					$scope.can_reg		= false;
					for(var i = 0;i<$scope.device_list.length;i++){
					$rootScope.tabletoolsAll.row.add([(i+1),
								get_formatted_data($scope.device_list[i].store_id),
								get_formatted_data($scope.device_list[i].terminal_id_number),
								get_formatted_data($scope.device_list[i].pos_serial_number ),
								get_formatted_data($scope.device_list[i].pos_provider ),
								get_formatted_data($scope.pos_type[$scope.device_list[i].tid_type]),
								get_formatted_data($scope.active_flag[$scope.device_list[i].disable_flag]),
								get_formatted_data($scope.device_list[i].sim_provider),
								get_formatted_data($scope.device_list[i].sim_number),
								get_formatted_data($scope.device_list[i].mobile_number),	
								'<button type="button" class="btn btn-primary relcomplieNeeded" data-toggle="modal" data-target="#POS_MODIFY_MODEL" ng-click="populate_device_info(\''+i+'\')"  ng-disabled="can_reg" >Modify</button>'
							]).draw();
					}
					$rootScope.recompile();
					$rootScope.tabletoolsAll.on( 'order.dt search.dt', function () {
						$rootScope.tabletoolsAll.column(0, {search:'applied', order:'applied'}).nodes().each( function (cell, i) {
							cell.innerHTML = i+1;
						});
					}).draw();
                }
            }, function onError(response) {
                $scope.loading = false;
                //console.log(JSON.stringify(response));
                $scope.fetching_store = false;
            });
		};
		$scope.populate_device_info = function(index){
			//console.log("Index"+index);
			$scope.loadingM = false;
			$("#infoBoxM").html("");
			//console.log("Device Information"+JSON.stringify($scope.device_list[index]));
			$scope.dev_id_m				= $scope.device_list[index].pos_id;
			$scope.store_id_m			= $scope.device_list[index].store_id;
			$scope.terminal_id_m		= $scope.device_list[index].terminal_id_number;
			$scope.dev_srl_num_m		= $scope.device_list[index].pos_serial_number;
			$scope.device_provider_m	= $scope.device_list[index].pos_provider;
			$scope.device_type_m		= $scope.device_list[index].tid_type;
			$scope.device_active_m		= $scope.device_list[index].disable_flag;
			$scope.sim_provider_m		= $scope.device_list[index].sim_provider;
			$scope.sim_number_m			= $scope.device_list[index].sim_number;
			$scope.mobile_number_m		= $scope.device_list[index].mobile_number;
			$scope.international_card_allowed_m = $scope.device_list[index].international_card_allowed;
		}
		$scope.register_device = function(){
            var merchant_id = $('#auto').val();
			$scope.loadingC = false;
			$("#infoBoxC").html("");
			merchant_id  = merchant_id.includes(' ') ? merchant_id.split(" ")[0]:merchant_id;
            //console.log("Entered merchant ID" + merchant_id);
			if(!isSet($scope.store_id_c)) { $("#infoBoxC").html(get_formatted_data("Please Select Store ID.",MESSAGE,'',FAILURE)); return; }
			if($scope.terminal_id_c == "") { $("#infoBoxC").html(get_formatted_data("Please Enter Device Terminal ID.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.terminal_id_c) || $scope.terminal_id_c.includes(" ")) { $("#infoBoxC").html(get_formatted_data("Invalid Device Terminal ID.",MESSAGE,'',FAILURE)); return; }
			//if(!isSet($scope.dev_srl_num_c)||$scope.dev_srl_num_c.includes(" ")) { $("#infoBoxC").html(get_formatted_data("Invlaid Device Serial Number.Only alphanumeric allowed",MESSAGE,'',FAILURE)); return;}
			if(!isSet(merchant_id)) { $("#infoBoxC").html(get_formatted_data("Invalid Merchant ID.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.device_provider_c)) { $("#infoBoxC").html(get_formatted_data("Please Select Device Provider.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.device_type_c)) { $("#infoBoxC").html(get_formatted_data("Please Select Device Type.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.device_active_c)) { $("#infoBoxC").html(get_formatted_data("Please Select Device Active Flag.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.international_card_allowed_c)) { $("#infoBoxC").html(get_formatted_data("Please Select International card allowed.",MESSAGE,'',FAILURE)); return; }
			//if(!isSet($scope.sim_provider_c)) { $("#infoBoxC").html(get_formatted_data("Please Select SIM Provider.",MESSAGE,'',FAILURE)); return; }
			//if(!isSet($scope.sim_number_c)) { $("#infoBoxC").html(get_formatted_data("Invalid SIM Number.",MESSAGE,'',FAILURE)); return; }
			//if($scope.mobile_number_c == "") { $("#infoBoxC").html(get_formatted_data("Please Enter Mobile Number.",MESSAGE,'',FAILURE)); return; }
			//if(!isSet($scope.mobile_number_c)||$scope.mobile_number_c.includes(" ")) { $("#infoBoxC").html(get_formatted_data("Invalid Mobile Number.Only numbers are allowed.",MESSAGE,'',FAILURE)); return; }
			if(isSet($scope.mobile_number_c) && $scope.mobile_number_c.length < 10) { $("#infoBoxC").html(get_formatted_data("Mobile number should contain 10 digit.",MESSAGE,'',FAILURE)); return; }
			
			

			//console.log("Device provider"+$scope.device_provider_c);
			$scope.loadingC = true;
            $("#errorBox").html("");
            $http({
                method: "POST",
                url: "/" + window.location.pathname.split('/')[1] + "/pos/add",
                data: JSON.stringify({
					    "pos_instn_id":	merchant_id,
						"pos_provider": $scope.device_provider_c,
						"tid_type":		$scope.device_type_c,
						"pos_serial_number": $scope.dev_srl_num_c,
						"terminal_id_number": $scope.terminal_id_c,
						"international_card_allowed": "Y",
						"sim_provider": $scope.sim_provider_c,
						"sim_number": $scope.sim_number_c,
						"mobile_number": $scope.mobile_number_c,
						"addnl_info": "",
						"store_id": $scope.store_id_c,
						"disable_flag": "N"
                }),
                dataType: 'json'
            }).then(function onSucces(response) {
                $('select').prop("disabled", "")
                if (response.data.resp_code == "7000"){
					$scope.inquireDevice(true);
					$scope.loadingC = false;
					$("#infoBoxC").html(get_formatted_data("Device got registered successfully.",MESSAGE,'',SUCCESS));
                }else{
					$scope.loadingC = false;
					$("#infoBoxC").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE));
				}
            }, function onError(response) {
				$("#infoBoxC").html(get_formatted_data("Something wont wrong.",MESSAGE,'',FAILURE));
                $scope.loadingC = false;
            });
        }
		$scope.modify_device_info = function(){
			$("#infoBoxM").html("");
			$scope.loadingM = false;
            var merchant_id = $('#auto').val();
			merchant_id  = merchant_id.includes(' ') ? merchant_id.split(" ")[0]:merchant_id;

			if(!isSet($scope.store_id_m)) { $("#infoBoxM").html(get_formatted_data("Please Enter Select Store ID.",MESSAGE,'',FAILURE)); return; }
			if($scope.sim_number_m == "") { $("#infoBoxM").html(get_formatted_data("Please Enter Device Terminal ID.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.terminal_id_m)) { $("#infoBoxM").html(get_formatted_data("Invalid Device Terminal ID.",MESSAGE,'',FAILURE)); return; }
			
			if(!isSet(merchant_id)) { $("#infoBoxM").html(get_formatted_data("Please Enter Merchant ID.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.dev_id_m)) { $("#infoBoxM").html(get_formatted_data(" Invalid Device ID.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.device_provider_m)) { $("#infoBoxM").html(get_formatted_data("Please Select Device Provider.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.device_type_m)) { $("#infoBoxM").html(get_formatted_data("Please Select Device Type.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.device_active_m)) { $("#infoBoxM").html(get_formatted_data("Please Select Device Active Flag.",MESSAGE,'',FAILURE)); return; }
			if(!isSet($scope.international_card_allowed_m)) { $("#infoBoxM").html(get_formatted_data("Please Select International card allowed.",MESSAGE,'',FAILURE)); return; }
			$scope.loadingM = true;
            $http({
                method: "POST",
                url: "/" + window.location.pathname.split('/')[1] + "/pos/modify",
                data: JSON.stringify({
						"pos_id":		$scope.dev_id_m,
					    "pos_instn_id":	merchant_id,
						"pos_provider": $scope.device_provider_m,
						"tid_type":		$scope.device_type_m,
						"pos_serial_number": $scope.dev_srl_num_m,
						"terminal_id_number": $scope.terminal_id_m,
						"international_card_allowed": $scope.international_card_allowed_m,
						"sim_provider": $scope.sim_provider_m,
						"sim_number": $scope.sim_number_m,
						"mobile_number": $scope.mobile_number_m,
						"addnl_info": "",
						"store_id": $scope.store_id_m,
						"disable_flag": $scope.device_active_m
                }),
                dataType: 'json'
            }).then(function onSucces(response) {
                $('select').prop("disabled", "");
                if (response.data.resp_code == "7000"){
					$scope.loadingM = false;
					$scope.inquireDevice(false);
					$("#infoBoxM").html(get_formatted_data("Device detail modified successfully.",MESSAGE,'',SUCCESS));
                }else{
					$scope.loadingM = false;
					$("#infoBoxM").html(get_formatted_data(response.data.resp_msg,MESSAGE,'',FAILURE));
				}
            }, function onError(response) {
				$("#infoBoxM").html(get_formatted_data("Something wont wrong.",MESSAGE,'',FAILURE));
                $scope.loadingM = false;
            });
        };
		var isSet = function(inputVal){
			if(inputVal == undefined || inputVal == null || inputVal == "")
			{
				return false;
			};
			return true;
		};
		$rootScope.recompile = function() {
            $compile($(".relcomplieNeeded"))($scope);
            $(".relcomplieNeeded").removeClass("relcomplieNeeded").addClass("compileDone");
        };
    }]);