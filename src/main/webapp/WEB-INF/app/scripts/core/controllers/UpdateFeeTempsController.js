angular.module('theme.demos.UpdateFeeTemps', ['datatables', 'datatables.buttons'])
    .controller('UpdateFeeTempsController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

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
                index: id,
                fee: "",
                fee_desc: "",
                fee_amt: "",
                late_Fee_appl : false,
                late_Fee_Outer_Limit : "",
                fee_temps: createTemp(id)
            };
        }

        function createTemp(id) {
            fee_temps = [];
            fee_temps_obj = new Object();
            fee_temps_obj.fee = "";
            fee_temps_obj.fee_amt = "";
            fee_temps.push(fee_temps_obj);
            return fee_temps;
        }

        function add_new() {
            console.log("1");
            //formNonTempFeeTypes();
            console.log("2");
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_flag = false;
            $scope.modifyForm_data_index = null;
            var length = Object.keys($scope.all_Fee_temps).length;
            $scope.Form_Datatobeadded = _Form_Data(length + 1);
            console.log("3");
        }

        function addForm_Data_modal() {
            console.log("1");
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.M_loading = true;
            if (!checkParamData()) {
                $scope.M_loading = false;
                return;
            }
            console.log("2");
            $scope.M_loading = false;
            console.log("2  " + JSON.stringify($scope.all_Fee_temps));
            $scope.all_Fee_temps.push(angular.copy($scope.Form_Datatobeadded));
            console.log("3");
            $('#data_model_close').click();
            console.log("4");
        }

        function modifyForm_Data_modal() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.M_loading = true;
            if (!checkParamData()) {
                $scope.M_loading = false;
                return;
            }
			$scope.all_Fee_temps.splice($scope.modifyForm_data_index, 1);
            $scope.M_loading = false;
            $scope.all_Fee_temps.splice($scope.modifyForm_data_index, 0, angular.copy($scope.Form_Datatobeadded));
            $('#data_model_close').click();
        }

        function modifyForm_data(index) {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_flag = true;
            $scope.modifyForm_data_index = index;
            $scope.Form_Datatobeadded = angular.copy($scope.all_Fee_temps[index]);
            console.log(JSON.stringify($scope.Form_Datatobeadded));
        }

        function removeForm_data(index) {
            $scope.all_Fee_temps.splice(index, 1);
        }
        $scope.clear = function(name) {
            if (!$scope.modifyForm_data_flag) {
                $scope.Form_Datatobeadded[name] = "";
            }
        };

        function checkParamData() {
            if ($scope.Form_Datatobeadded.index == "" || $scope.Form_Datatobeadded.index == null || $scope.Form_Datatobeadded.index == undefined) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Index cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if ($scope.Form_Datatobeadded.fee == "" || $scope.Form_Datatobeadded.fee == null || $scope.Form_Datatobeadded.fee == undefined) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if ($scope.Form_Datatobeadded.fee_desc == "" || $scope.Form_Datatobeadded.fee_desc == null || $scope.Form_Datatobeadded.fee_desc == undefined) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type Description cannot be blank").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^0-9A-Za-z_\\-]', $scope.Form_Datatobeadded.fee) || $scope.Form_Datatobeadded.fee.length > 5) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type is invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (RegExCompare('[^0-9A-Za-z_\\- ]', $scope.Form_Datatobeadded.fee_desc) || $scope.Form_Datatobeadded.fee_desc.length > 50) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Fee Type description is invalid").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }
            for (p in $scope.all_Fee_types) {
				if($scope.all_Fee_types[p].index == $scope.Form_Datatobeadded.index && $scope.all_Fee_types[p].fee == $scope.Form_Datatobeadded.fee){
					break;
				}
                if ($scope.all_Fee_types[p].index == $scope.Form_Datatobeadded.index) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Index.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
                if ($scope.all_Fee_types[p].fee == $scope.Form_Datatobeadded.fee) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Fee Type.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
                if ($scope.all_Fee_types[p].fee_desc == $scope.Form_Datatobeadded.fee_desc) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Please change the Fee Type description.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
            }
           if($scope.Form_Datatobeadded.late_Fee_appl){
        	   if ( $scope.Form_Datatobeadded.late_Fee_Outer_Limit == undefined || $scope.Form_Datatobeadded.late_Fee_Outer_Limit == null || $scope.Form_Datatobeadded.late_Fee_Outer_Limit == "") {
                   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Enter max no of days late fee can be applied ").removeClass("success-found  hidden").addClass("error-found ");
                   return false;
               } else if (RegExCompare('[^0-9]', $scope.Form_Datatobeadded.late_Fee_Outer_Limit)) {
                   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid max no of days ").removeClass("success-found  hidden").addClass("error-found ");
                   return false;
               }
           } 
            var amt = 0;
            for (j in $scope.Form_Datatobeadded.fee_temps) {
                sub_fee = $scope.Form_Datatobeadded.fee_temps[j];
				index  = parseInt(j)+1;
                if (sub_fee.fee == "" || sub_fee.fee == undefined || sub_fee.fee == null) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Sub fee Type  for " + index + " is not selected ").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                } else if ( sub_fee.fee_amt == undefined || sub_fee.fee_amt == null) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Amount for " + index + " is not entered ").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                } 
                for (q in $scope.all_Fee_types) {
                	if(sub_fee.fee == $scope.all_Fee_types[q].fee){
						console.log($scope.all_Fee_types[q].disc_flag);
						if (RegExCompare('[^0-9.]', sub_fee.fee_amt) && !$scope.all_Fee_types[q].disc_flag) {
							$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid Amount for " + index).removeClass("success-found  hidden").addClass("error-found ");
							return false;
						}else if(RegExCompare('[^\-0-9.]', sub_fee.fee_amt) && $scope.all_Fee_types[q].disc_flag) {
							$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Invalid Amount for " + index).removeClass("success-found  hidden").addClass("error-found ");
							return false;
						}
                		$scope.Form_Datatobeadded.fee_temps[j].fee_desc =  $scope.all_Fee_types[q].fee_desc;
						if($scope.all_Fee_types[q].disc_flag){
							$scope.Form_Datatobeadded.fee_temps[j].disc  = 'Y';
						}else{
							$scope.Form_Datatobeadded.fee_temps[j].disc  = 'N';
						}
                	}
                }
                amt += sub_fee.fee_amt;
            }
			if(amt <0){
                   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Sum of Amounts is less than 0 ").removeClass("success-found  hidden").addClass("error-found ");
                   return false;				
			}
            $scope.Form_Datatobeadded.fee_amt = amt;
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            return true;
        }
        $scope.init = function() {
            fetchParams();
        };

        function fetchParams() {
            var authData = new Object();
            authData.merchantId = $cookies['xmerch_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.user_id = $cookies['xuser_id'];
            authData.device_type = "7";
            authData.token = $cookies['xtoken'];
            authData.columns_needed = "Fee_types|Fee_temps";
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/fetchFrom/SchoolParams",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                if (response.data.respCode == "7000") {
                    var json_returned = Object.create(null);
                    $timeout(function() {
                        json_returned = JSON.parse(response.data.valuesInString);
                        $scope.all_Fee_temps = [];
                        var Fee_temps_json = Object.create(null);
                        Fee_temps_json = JSON.parse(json_returned.Fee_temps);
                        var i = 1;
                        for (var j in Fee_temps_json) {
                            var Fee_types_json_obj = new Object();
                            Fee_types_json_obj.index = i++;
                            Fee_types_json_obj.fee = Fee_temps_json[j].value;
                            Fee_types_json_obj.fee_desc = Fee_temps_json[j].desc;
                            Fee_types_json_obj.fee_temps = Fee_temps_json[j].fee_temps;
                            Fee_types_json_obj.fee_temp = Fee_temps_json[j].fee_temp;
                            if(Fee_temps_json[j].hasOwnProperty("late_Fee_appl_flag")){
                            	if(Fee_temps_json[j].late_Fee_appl_flag == 'Y'){
                            		Fee_types_json_obj.late_Fee_appl = true;
                            	}else{
                            		Fee_types_json_obj.late_Fee_appl = false;
                            	}
                            }else {
                            	Fee_types_json_obj.late_Fee_appl = false;
                            }
                            if(Fee_types_json_obj.late_Fee_appl){
                            	Fee_types_json_obj.late_Fee_Outer_Limit = Fee_temps_json[j].late_Fee_Outer_Limit;
                            }
                            Fee_types_json_obj.fee_amt = Fee_temps_json[j].fee_amt;
                            $scope.all_Fee_temps.push(angular.copy(Fee_types_json_obj));
                        };
                        var Fee_types_json = Object.create(null);
                        Fee_types_json = JSON.parse(json_returned.Fee_types);

                        $scope.all_Fee_types = [];
                        for (var j in Fee_types_json) {
                            var Fee_types_json_obj = new Object();
                            Fee_types_json_obj.fee = Fee_types_json[j].value;
                            Fee_types_json_obj.fee_desc = Fee_types_json[j].desc;
                            Fee_types_json_obj.fee_amt = Fee_types_json[j].fee_amt;
							if(Fee_types_json[j].hasOwnProperty("disc")){
								if(Fee_types_json[j].disc =="Y"){
									Fee_types_json_obj.disc_flag = true;
								}else{
									Fee_types_json_obj.disc_flag = false;
								}
							}else{
								Fee_types_json_obj.disc_flag = false;
								
							}
                        $scope.all_Fee_types.push(angular.copy(Fee_types_json_obj));
                        };
                        
                    });
                    //console.log("result"+response.data.response_code);
                    $timeout(function() {
                        $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                    });
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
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

        $scope.updateParams = function() {
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            var authData = new Object();
            authData.device_type = "7";
            var param_json = Object.create(null);
            param_json.key = "Fee_temps";
            var values = [];
            for (p in $scope.all_Fee_temps) {
                var fee_temps_json_obj = new Object();
                fee_temps_json_obj.value = $scope.all_Fee_temps[p].fee;
                fee_temps_json_obj.desc = $scope.all_Fee_temps[p].fee_desc;
                fee_temps_json_obj.fee_amt = $scope.all_Fee_temps[p].fee_amt;
                fee_temps_json_obj.fee_temp = "Y";
                if($scope.all_Fee_temps[p].hasOwnProperty("late_Fee_appl")){
                	if($scope.all_Fee_temps[p].late_Fee_appl){
                		fee_temps_json_obj.late_Fee_appl_flag = 'Y' ;
                	}else{
                		fee_temps_json_obj.late_Fee_appl_flag = 'N' ;
                	}
                }else {
                	fee_temps_json_obj.late_Fee_appl_flag = 'N';
                }
                if(fee_temps_json_obj.late_Fee_appl_flag == 'Y' ){
                	fee_temps_json_obj.late_Fee_Outer_Limit = $scope.all_Fee_temps[p].late_Fee_Outer_Limit;
                }
                fee_temps_json_obj.fee_temps = $scope.all_Fee_temps[p].fee_temps;
                console.log(fee_temps_json_obj);
                values.push(fee_temps_json_obj);
            }
            param_json.values = JSON.stringify(values);
            authData.param_list = [];
            console.log(JSON.stringify(param_json));
            authData.param_list.push(param_json);
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/Update/SchoolParams",
                data: JSON.stringify(authData),
                dataType: 'json',
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    console.log(JSON.stringify(response.data));
                    $("#errorBox").html("<i class='fa fa-check'></i>"+"Successfully updated new Fee Types list").removeClass("error-found  hidden").addClass("success-found ");
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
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

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }

        $scope.addNewTemp = function() {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            index = $scope.Form_Datatobeadded.fee_temps.length;
            $scope.Form_Datatobeadded.fee_temps[index] = new Object();
            $scope.Form_Datatobeadded.fee_temps[index].fee = "";
            $scope.Form_Datatobeadded.fee_temps[index].fee_amt = "";
            console.log("2" + JSON.stringify($scope.Form_Datatobeadded.fee_temps));
            console.log("0" + JSON.stringify($scope.Form_Datatobeadded.fee_temps.length));
        };
        $scope.removeTemp = function(index) {
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            if ($scope.Form_Datatobeadded.fee_temps.length > 1) {
                $scope.Form_Datatobeadded.fee_temps.splice(index, 1);
            } else {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Atleast one fee type is needed in template based fee type").removeClass("success-found  hidden").addClass("error-found ");
            }
        };
        $scope.feeTypeChanged = function(index) {
            var amount = $scope.Form_Datatobeadded.fee_temps[index].fee_amt;
            if (amount == "" || amount == undefined || amount == null) {
                fee_types = $scope.all_Fee_types;
                for (e in fee_types) {
                    if (fee_types[e].fee == $scope.Form_Datatobeadded.fee_temps[index].fee) {
                        $scope.Form_Datatobeadded.fee_temps[index].fee_amt = fee_types[e].fee_amt;
                        return;
                    }
                }
            }
        };

    }]);