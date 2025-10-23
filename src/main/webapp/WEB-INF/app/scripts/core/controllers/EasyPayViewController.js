angular.module('theme.demos.EasyPayView', ['datatables'])
    .controller('EasyPayViewController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        $scope.View_Forms = [];
        $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1)
        ];

        $scope.Form_Data = [];
        $scope.dtOptions_1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('bFilter', false).withOption('paging', false);;
        $scope.dtColumnDefs_1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5),
            DTColumnDefBuilder.newColumnDef(6),
            DTColumnDefBuilder.newColumnDef(7),
            DTColumnDefBuilder.newColumnDef(8),
            DTColumnDefBuilder.newColumnDef(9),
            DTColumnDefBuilder.newColumnDef(10).notSortable()
        ];
        $scope.Form_Datatobeadded = _Form_Data(1);
        $scope.addForm_Data_modal = addForm_Data_modal;
        $scope.modifyForm_Data_modal = modifyForm_Data_modal;
        $scope.add_new = add_new;
        $scope.modifyForm_data = modifyForm_data;
        $scope.removeForm_data = removeForm_data;

        function _Form_Data(id) {
            return {
                ID: 'A' + id,
                fieldName: 'Name',
                fieldMandatory_c: true,
                minLen: 5,
                maxLen: 25,
                type: 'input_box',
                IP_TYPE: 'text',
                placeholder: 'Name',
                desc: 'Name of the customer',
                editable_c: true
            };
        }

        function add_new() {
            $scope.modifyForm_data_flag = false;
            $scope.modifyForm_data_index = null;
            var length = Object.keys($scope.Form_Data).length;
            $scope.Form_Datatobeadded = _Form_Data(length + 1);
        }

        function addForm_Data_modal() {
            $("#M_errorBox").html("").removeClass("error-found").addClass("hidden");
            $scope.M_loading = true;
            if (!checkParamData()) {
                $scope.M_loading = false;
                return;
            }
            $scope.M_loading = false;
            $scope.Form_Data.push(angular.copy($scope.Form_Datatobeadded));
            $('#data_model_close').click();
        }

        function modifyForm_Data_modal() {
            $("#M_errorBox").html("").removeClass("error-found").addClass("hidden");
            $scope.M_loading = true;
            if (!checkParamData()) {
                $scope.M_loading = false;
                return;
            }
            $scope.M_loading = false;
            $scope.Form_Data.splice($scope.modifyForm_data_index, 1);
            $scope.Form_Data.push(angular.copy($scope.Form_Datatobeadded));
            $('#data_model_close').click();
        }

        function modifyForm_data(index) {
			$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_flag = true;
            $scope.modifyForm_data_index = index;
            $scope.Form_Datatobeadded = angular.copy($scope.Form_Data[index]);
            $scope.selectOption = false;
            if ($scope.Form_Datatobeadded.IP_TYPE != "dropdown") {
                $("#modal_value").prop('type', $scope.Form_Datatobeadded.IP_TYPE);
                $scope.Form_Datatobeadded.value = "";
            } else {
                $scope.selectOption = true;
            }
        }

        function removeForm_data(index) {
            $scope.Form_Data.splice(index, 1);
        }

        $scope.IPTypehasChanged = function IPTypehasChanged() {
            $scope.selectOption = false;
            if ($scope.Form_Datatobeadded.IP_TYPE != "dropdown") {
                $("#modal_value").prop('type', $scope.Form_Datatobeadded.IP_TYPE);
            } else {
                $("#modal_value").prop('type', 'text');
                $scope.Form_Datatobeadded.minLen = 1;
                $scope.Form_Datatobeadded.maxLen = 100;
                $scope.selectOption = true;
            }
        };
        $scope.init = function() {
            $scope.Formsfetch();

        };

        $scope.Formsfetch = function() {
            $scope.M_URL_show = false;
            $scope.Form_modify = false;
            $scope.Update_flag = false;
            $scope.View_Forms = [];
            $("#errorBox").html(" ");
            $scope.EasyPayFormFetch = Object.create(null);
            $scope.EasyPayFormFetch.instn_id = $cookies['xinstn_id'];
            $scope.EasyPayFormFetch.user_id = $cookies['xuser_id'];
            $scope.EasyPayFormFetch.device_type = "7";
            $scope.EasyPayFormFetch.token = $cookies['xtoken'];
            $scope.EasyPayFormFetch.merchant_id = $cookies['xinstn_id'];
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/EasyPay/ListForms",
                data: JSON.stringify($scope.EasyPayFormFetch),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));	
                if (response.data.respCode == "7000") {
                    $scope.View_Forms = response.data.form_list;
                    $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                    var Portal_url = window.location.origin;
                    var arr = window.location.pathname.split('/');
                    Portal_url += '/' + arr[1];
                    Portal_url += '/fpsecure/*{form_id}*';
                    $scope.Portal_url = Portal_url;
                    $("#Mdeatiled_url1").text('<a href="' + Portal_url + '">');
                    $("#Mdeatiled_url2").text('<img src="https://res.cloudinary.com/dffr0nets/image/upload/btn_ae2ctu.png" style="width:8em">');
                    $("#Mdeatiled_url3").text('</a>');
                    $scope.M_URL_show = true;
                } else if (response.data.respCode == "7153") {
                    $scope.View_Forms = response.data.form_list;
                    $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        };
        $scope.newForm = function() {
            clearTheContents();
            $scope.Form_modify = true;
            $scope.Update_flag = false;
            $scope.Form_Data = [{
                "fieldName": "email",
                "fieldMandatory_c": true,
                "minLen": 1,
                "maxLen": 65,
                "type": "input_box",
                "IP_TYPE": "email",
                "value": "",
                "placeholder": "Email",
                "desc": "Email of the customer",
                "editable_c": true,
                "ID": "A1",
                "class": ""
            }, {
                "fieldName": "mobile_no",
                "fieldMandatory_c": true,
                "minLen": 10,
                "maxLen": 10,
                "type": "input_box",
                "IP_TYPE": "tel",
                "value": "",
                "placeholder": "Mobile Number",
                "desc": "Mobile number of the customer",
                "editable_c": true,
                "ID": "A2",
                "class": ""
            }];
            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            $("#final_URL").addClass("hidden");
            $scope.new_form_created = false;
        };
        $scope.view_forms = function() {
            $scope.new_form_created = false;
            clearTheContents();
            $scope.Formsfetch();
            $scope.Form_modify = false;
            $scope.Update_flag = true;
            $scope.Form_Data = [];
            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            $("#final_URL").addClass("hidden");
        };

        $scope.modify = function(form_id) {
            $scope.Form_modify = true;
            $scope.Update_flag = true;
            clearTheContents();
            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            $("#final_URL").addClass("hidden");
            $scope.EasyPayFormModify = Object.create(null);
            $scope.EasyPayFormModify.instn_id = $cookies['xinstn_id'];
            $scope.EasyPayFormModify.user_id = $cookies['xuser_id'];
            $scope.EasyPayFormModify.device_type = "7";
            $scope.EasyPayFormModify.token = $cookies['xtoken'];
            $scope.EasyPayFormModify.merchant_id = $cookies['xinstn_id'];
            $scope.EasyPayFormModify.form_id = form_id;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/EasyPay/view",
                data: JSON.stringify($scope.EasyPayFormModify),
                dataType: 'json'
            }).then(function mySucces(response) {
                //console.log(JSON.stringify(response.data));	
                if (response.data.respCode == "7000") {
                    $scope.Form_ID = response.data.form_id;
                    $scope.S_URL = response.data.callback_success_url;
                    $scope.F_URL = response.data.callback_failure_url;
                    $scope.M_name = response.data.merch_disp_name;
                    var Form_elements = Object.create(null);
                    Form_elements = JSON.parse(response.data.form_elements);
					$scope.data_preview_flag = BooleanValueConversion(Form_elements.data_preview_flag);
					if($scope.data_preview_flag){
						$scope.terms_cond_flag = BooleanValueConversion(Form_elements.terms_cond_flag);
						if($scope.terms_cond_flag){
							$scope.html_content_flag = BooleanValueConversion(Form_elements.html_content_flag);
							$scope.t_and_c_data      = Form_elements.t_and_c_data;
						}else{
							$scope.html_content_flag = false;
							$scope.t_and_c_data      = "";
						}
					}else{
							$scope.terms_cond_flag   = false;
							$scope.html_content_flag = false;
							$scope.t_and_c_data      = "";
					}
                    var Order_details = Object.create(null);
                    Order_details = Form_elements.order;
                    $scope.Form_desc = Order_details[0].desc;
                    $scope.Amount_editable_flag = BooleanValueConversion(Order_details[1].editable);				
                    $scope.Invoice_amount = Order_details[1].value;
                    var ayou = Object.create(null);
                    ayou = Form_elements.ayou;
                    var formed_ab_you = [];
                    for (var i in ayou) {
                        ayou[i].fieldMandatory_c = BooleanValueConversion(ayou[i].fieldMandatory);
                        ayou[i].editable_c = BooleanValueConversion(ayou[i].editable);
                        if(ayou[i].fieldName == "merchant_email"){
                        	$scope.merchant_email = ayou[i].value;
                        }else{
                        	formed_ab_you[i] = ayou[i];
                        }
                    }
                    $scope.Form_Data = formed_ab_you;
                    $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                } else {
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        };



        $scope.create = function() {
            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            $("#final_URL").addClass("hidden");
            if (checkvalues()) {
                $scope.EasyPayFormCreate = Object.create(null);
                $scope.EasyPayFormCreate.instn_id = $cookies['xinstn_id'];
                $scope.EasyPayFormCreate.user_id = $cookies['xuser_id'];
                $scope.EasyPayFormCreate.device_type = "7";
                $scope.EasyPayFormCreate.token = $cookies['xtoken'];
                $scope.EasyPayFormCreate.merchant_id = $cookies['xinstn_id'];
                $scope.EasyPayFormCreate.description = $scope.Form_desc;
                $scope.EasyPayFormCreate.callback_success_url = $scope.S_URL;
                $scope.EasyPayFormCreate.callback_failure_url = $scope.F_URL;
                $scope.EasyPayFormCreate.merch_disp_name = $scope.M_name;
                $scope.EasyPayFormCreate.form_elements = generateJSONofFormElements();
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.loading = true;
                $http({
                    method: "POST",
                    url: path + "/EasyPay/create",
                    data: JSON.stringify($scope.EasyPayFormCreate),
                    dataType: 'json'
                }).then(function mySucces(response) {
                    //console.log(JSON.stringify(response.data));	
                    if (response.data.respCode == "7000") {
                        $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                        $("#final_URL").removeClass("hidden");
                        var final_url_disp = response.data.final_url;
                        paintThe_final_URL_Data(final_url_disp);
                        $scope.new_form_created = true;
                    } else {
                        $("#final_URL").addClass("hidden");
                        $("#errorBox1").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found hidden").addClass("error-found");
                    }
                    $scope.loading = false;
                }, function myError(response) {
                    $("#final_URL").addClass("hidden");
                    $("#errorBox1").html("<i class='fa fa-warning'></i> Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                    console.log(JSON.stringify(response));
                    $scope.loading = false;
                });
            }
        };

        $scope.update = function() {
            if (checkvalues()) {
                $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                $scope.EasyPayFormCreate = Object.create(null);
                $scope.EasyPayFormCreate.instn_id = $cookies['xinstn_id'];
                $scope.EasyPayFormCreate.user_id = $cookies['xuser_id'];
                $scope.EasyPayFormCreate.device_type = "7";
                $scope.EasyPayFormCreate.token = $cookies['xtoken'];
                $scope.EasyPayFormCreate.merchant_id = $cookies['xinstn_id'];
                $scope.EasyPayFormCreate.form_id = $scope.Form_ID;
                $scope.EasyPayFormCreate.description = $scope.Form_desc;
                $scope.EasyPayFormCreate.callback_success_url = $scope.S_URL;
                $scope.EasyPayFormCreate.callback_failure_url = $scope.F_URL;
                $scope.EasyPayFormCreate.merch_disp_name = $scope.M_name;
                $scope.EasyPayFormCreate.form_elements = generateJSONofFormElements();
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.loading = true;
                $http({
                    method: "POST",
                    url: path + "/EasyPay/update",
                    data: JSON.stringify($scope.EasyPayFormCreate),
                    dataType: 'json'
                }).then(function mySucces(response) {
                    //console.log(JSON.stringify(response.data));	
                    if (response.data.respCode == "7000") {
                        $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
                        $("#final_URL").removeClass("hidden");
                        var f_url = response.data.final_url;
                        paintThe_final_URL_Data(f_url);
                    } else {
                        $("#final_URL").addClass("hidden");
                        $("#errorBox1").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found hidden").addClass("error-found ");
                    }
                    $scope.loading = false;
                }, function myError(response) {
                    $("#final_URL").addClass("hidden");
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
                    console.log(JSON.stringify(response));
                    $scope.loading = false;
                });
            }
        };

        function checkvalues() {
			            $("#errorBox1").html("").removeClass("error-found ").addClass("hidden");
            $("#final_URL").addClass("hidden");
            if (checkValueNull($scope.Form_desc)) {
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Form description cannot be blank or empty").removeClass("success-found hidden").addClass("error-found");
                return false;
            } else if (checkValueNull($scope.S_URL)) {
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Success URL cannot be blank or empty").removeClass("success-found hidden").addClass("error-found");
                return false;
            } else if (checkValueNull($scope.F_URL)) {
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Failure URL cannot be blank or empty").removeClass("success-found hidden").addClass("error-found ");
                return false;
            } else if (checkValueNull($scope.M_name)) {
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Merchant name cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if (!checkValueNull($scope.merchant_email)) {
				if (!RegExCompare('(([a-zA-Z0-9\._%\+\-]+@[a-zA-Z0-9\.\-]+\.[a-zA-Z]{2,},?)+)$',$scope.merchant_email)) {
	                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Invalid email").removeClass("success-found  hidden").addClass("error-found ");
	                return false;
                }
            } else if (Object.keys($scope.Form_Data).length == 0) {
                $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Please add atleast one field for consumer details").removeClass("success-found  hidden").addClass("error-found");
                return false;
            } else if ($scope.Amount_editable_flag == false) {
                if ($scope.Invoice_amount == "" || $scope.Invoice_amount == null || $scope.Invoice_amount == 0 || $scope.Invoice_amount == 0.0 || $scope.Invoice_amount == undefined) {
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Default Amount cannot be blank or 0 if amount is not editable").removeClass("success-found hidden").addClass("error-found ");
                    return false;
                }
            } else if ($scope.Invoice_amount != null && $scope.Invoice_amount != undefined) {
                if (!RegExCompare('[0-9]\w*(.?[0-9]\w*)?', $scope.Invoice_amount)) {
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Invalid Default Amount").removeClass("success-found hidden").addClass("error-found");
                    return false;
                } else if ($scope.Invoice_amount <= 0.0) {
                    $("#errorBox1").html("<i class='fa fa-warning'></i>" + "Amount cannot be zero").removeClass("success-found hidden").addClass("error-found ");
                    return false;
                }
            } else {

            }
			if($scope.data_preview_flag){
				if ($scope.terms_cond_flag) {
					if(isEmpty($scope.t_and_c_data)){
						$("#errorBox1").html("<i class='fa fa-warning'></i>" + "Terms and conditions are enabled and no data is entered. Please enter the data.").removeClass("success-found hidden").addClass("error-found");
						return false;
					}
				} 
			}

            return true;
        }

        function checkParamData() {
			$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            if (checkValueNull($scope.Form_Datatobeadded.ID)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "ID cannot be empty").removeClass("success-found hidden").addClass("error-found");
                return false;
            } else if (checkValueNull($scope.Form_Datatobeadded.fieldName)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Field Name cannot be empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else if($scope.Form_Datatobeadded.fieldName == "merchant_email"){
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Field Name cannot be merchant_email this is a system specific field please use any other field name ").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }else if($scope.Form_Datatobeadded.fieldName == "reference"){
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Field Name cannot be reference this is a system specific field please use any other field name ").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }  else if (checkValueNull($scope.Form_Datatobeadded.type)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please select the type of field").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }else if (checkValueNull($scope.Form_Datatobeadded.IP_TYPE)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please select the Input Type of field").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            }else if (checkValueNull($scope.Form_Datatobeadded.placeholder)) {
                $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Hint Text cannot be empty").removeClass("success-found  hidden").addClass("error-found ");
                return false;
            } else {
                //do nothing
            }
            if ($scope.selectOption) {
                if (checkValueNull($scope.Form_Datatobeadded.value)) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Value cannot be empty in case of a dropdown").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
                if ($scope.Form_Datatobeadded.value.split(",").length < 2) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Atleast two values are requried for a dropdown").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
				var indValuesOfDD = $scope.Form_Datatobeadded.value.split(",");
				console.log(indValuesOfDD);
				for (var i = 0; i < indValuesOfDD.length; i++) {
					console.log(indValuesOfDD[i].toString().length);
					if (indValuesOfDD[i].toString().length < $scope.Form_Datatobeadded.minLen) {
						$("#M_errorBox").html("<i class='fa fa-warning'></i>" + indValuesOfDD[i]+ " dropdown value is smaller than  minimum length").removeClass("success-found  hidden").addClass("error-found ");
						return;
					} else if (indValuesOfDD[i].toString().length > $scope.Form_Datatobeadded.maxLen) {
						$("#M_errorBox").html("<i class='fa fa-warning'></i>" + indValuesOfDD[i]+ " dropdown value is longer than maximum length").removeClass("success-found  hidden").addClass("error-found ");
						return;
                    }
                }
            } else {
                if (checkValueNull($scope.Form_Datatobeadded.minLen) || $scope.Form_Datatobeadded.minLen == 0) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Minimum length cannot be empty or 0").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                } else if (checkValueNull($scope.Form_Datatobeadded.maxLen) || $scope.Form_Datatobeadded.maxLen == 0) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Maximum length cannot be empty or 0 ").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
                if ($scope.Form_Datatobeadded.minLen > $scope.Form_Datatobeadded.maxLen) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Minimum length cannot be greater than maximum length").removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
                if ($scope.Form_Datatobeadded.editable == false) {
                    if (checkValueNull($scope.Form_Datatobeadded.value)) {
                        $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value cannot be empty in case of field not editable").removeClass("success-found  hidden").addClass("error-found ");
                        return false;
                    }
                }
				if (!checkValueNull($scope.Form_Datatobeadded.value)) {
						if ($scope.Form_Datatobeadded.IP_TYPE == "email") {
							if (!RegExCompare('^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$', $scope.Form_Datatobeadded.value)) {
								$("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value is invalid").removeClass("success-found  hidden").addClass("error-found ");
								return;
							}
						} else if ($scope.Form_Datatobeadded.IP_TYPE == "tel") {
							if (!RegExCompare('^[0-9]+$', $scope.Form_Datatobeadded.value)) {
								$("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value is invalid").removeClass("success-found  hidden").addClass("error-found ");
								return;
							}
						} else if ($scope.Form_Datatobeadded.IP_TYPE == "number") {
							if (!RegExCompare('^[0-9]*(\.?[0-9]*)?$*)?', $scope.Form_Datatobeadded.value)) {
								$("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value is invalid").removeClass("success-found  hidden").addClass("error-found ");
								return;
							}
						} else if ($scope.Form_Datatobeadded.IP_TYPE == "text") {
							if (!RegExCompare('^[a-zA-Z0-9 \-\/\\\\_#,\.]*$', $scope.Form_Datatobeadded.value)) {
								$("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value is invalid").removeClass("success-found  hidden").addClass("error-found ");
								return;
							}
						}
						if ($scope.Form_Datatobeadded.value.toString().length < $scope.Form_Datatobeadded.minLen) {
							$("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value is smaller than  minimum length").removeClass("success-found  hidden").addClass("error-found ");
							return;
						} else if ($scope.Form_Datatobeadded.value.toString().length > $scope.Form_Datatobeadded.maxLen) {
							$("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Default value is longer than maximum length").removeClass("success-found  hidden").addClass("error-found ");
							return;
						}
                }
            }
            for (p in $scope.Form_Data) {
                console.log("TBC " + JSON.stringify($scope.Form_Data[p]) + " EV" + $scope.modifyForm_data_index);
                if ($scope.modifyForm_data_flag) {
                    if ($scope.Form_Data[p].ID == $scope.Form_Datatobeadded.ID) {
                        if (p != $scope.modifyForm_data_index) {
                            $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please change the ID.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
                            return false;
                        }
                    }
                } else {
                    if ($scope.Form_Data[p].ID == $scope.Form_Datatobeadded.ID) {
                        $("#M_errorBox").html("<i class='fa fa-warning'></i>" + "Please change the ID.It has To be unique").removeClass("success-found  hidden").addClass("error-found ");
                        return false;
                    }
                }
            }
            $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            return true;
        }

        function generateJSONofFormElements() {
            var order_details = [];
            order_details[0] = Object.create(null);
            order_details[0].fieldName = "header";
            order_details[0].fieldMandatory = "N";
            order_details[0].type = "banner";
            order_details[0].value = "";
            order_details[0].editable = "N";
            order_details[0].ID = "O1";
            order_details[0].class = "payment_header";
            order_details[0].desc = $scope.Form_desc;
            order_details[1] = Object.create(null);
            order_details[1].fieldName = "invoice_amt";
            order_details[1].fieldMandatory = "Y";
            order_details[1].maxLen = "9";
            order_details[1].minLen = "1";
            order_details[1].type = "input_box";
            order_details[1].IP_TYPE = "number";
            order_details[1].value = $scope.Invoice_amount;
            order_details[1].placeholder = "Amount";
            order_details[1].editable = BooleanValueConversion($scope.Amount_editable_flag);
            order_details[1].desc = "Amount To be Paid",
            order_details[1].ID = "O2";
            order_details[1].class = "rupee";
            var about_you = [];
			angular.copy($scope.Form_Data, about_you);
            for (var i in about_you) {
                about_you[i].fieldMandatory = BooleanValueConversion(about_you[i].fieldMandatory_c);
                about_you[i].editable		= BooleanValueConversion(about_you[i].editable_c);
                console.log(about_you[i].value);
                if (checkValueNull(about_you[i].value)) {
                    about_you[i].value = "";
                }
                about_you[i].class = "";
            }
            about_you.sort(sortAlphaNum);
			if(!checkValueNull($scope.merchant_email)){
				console.log(about_you.length);
				var ayl 				 = about_you.length;
				about_you[ayl]           = Object.create(null);
				about_you[ayl].fieldName = "merchant_email";
				about_you[ayl].value	 = $scope.merchant_email;
				about_you[ayl].type	  	 = "system";
			}
            var Form_elements = Object.create(null);
            Form_elements.order = order_details;
            Form_elements.ayou = about_you;
			Form_elements.data_preview_flag = BooleanValueConversion($scope.data_preview_flag);
			if($scope.data_preview_flag){
				Form_elements.terms_cond_flag = BooleanValueConversion($scope.terms_cond_flag);
				if($scope.terms_cond_flag){
					Form_elements.html_content_flag = BooleanValueConversion($scope.html_content_flag);
					Form_elements.t_and_c_data 		= $scope.t_and_c_data;
				}
			}
            return JSON.stringify(Form_elements);
        }

        function BooleanValueConversion(val) {
            switch (val) {
                case "N":
                    return false;
                case "Y":
                    return true;
                case true:
                    return "Y";
                case false:
                    return "N";
				case null : 
				    return false;
				case undefined : 
				    return false;
				case '': 
				    return false;
            }

        }

        function clearTheContents() {
            $scope.Form_ID = "";
            $scope.Form_desc = "";
            $scope.S_URL = "";
            $scope.F_URL = "";
            $scope.M_name = "";
            $scope.Form_Data = [];
            $scope.Invoice_amount = null;
            $scope.Amount_editable_flag = false;
			$scope.data_preview_flag = false;
			$scope.terms_cond_flag = false;	
			$scope.html_content_flag = false;	
			$scope.t_and_c_data = "";
			$scope.merchant_email = "";
        }

        function paintThe_final_URL_Data(f_url) {
            $("#deatiled_urlD").text("Please Copy the following Lines of code into your html Page to enable Easy Pay");
            $("#deatiled_url1").text('<a href="' + f_url + '">');
            $("#deatiled_url2").text('<img src="https://res.cloudinary.com/dffr0nets/image/upload/btn_ae2ctu.png" style="width:8em">');
            $("#deatiled_url3").text('</a>');
        }
        $scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };

        function checkValueNull(val) {
            if (val == null || val == undefined || val == "" || val.toString().trim() == " ") {
                return true;
            }
            return false;
        }

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
		$scope.addOrEditTermsAndCond = function(){			
			$scope.t_and_c_data_temp      = "";
			$scope.html_content_flag_temp = false;
			if(!isEmpty($scope.html_content_flag)){
				$scope.html_content_flag_temp =  $scope.html_content_flag;
			}
			console.log($scope.t_and_c_data_temp);
			if(isEmpty($scope.t_and_c_data)){
				$scope.t_and_c_data_temp = "";
			}else{
				if($scope.html_content_flag){
					$scope.t_and_c_data_temp  =  $scope.t_and_c_data;
				}else{
					$scope.t_and_c_data_temp  = $scope.t_and_c_data.replace(/<br>/ig, "\n");
				}
			}
		}
		$scope.update_t_and_c = function(){
			$scope.html_content_flag =  $scope.html_content_flag_temp;
			if($scope.html_content_flag_temp){
				$scope.t_and_c_data  =  $scope.t_and_c_data_temp;
			}else{
				$scope.t_and_c_data  =  $scope.t_and_c_data_temp.replace(/\n/ig, "<br>");
			}
		}
		function sortAlphaNum(a,b) {
		    var reA = /[^a-zA-Z]/g;
		    var reN = /[^0-9]/g;
		    var aA = a["ID"].replace(reA, "");
		    var bA = b["ID"].replace(reA, "");
		    if(aA === bA) {
		        var aN = parseInt(a["ID"].replace(reN, ""), 10);
		        var bN = parseInt(b["ID"].replace(reN, ""), 10);
		        return aN === bN ? 0 : aN > bN ? 1 : -1;
		    } else {
		        return aA > bA ? 1 : -1;
		    }
		}

		
    }]);

function allowNumeric(evt) {
    evt = (evt) ? evt : window.event;
    var charCode = (evt.which) ? evt.which : evt.keyCode;
    if (charCode > 31 && (charCode < 48 || charCode > 57)) {
        return false;
    }
    return true;
}