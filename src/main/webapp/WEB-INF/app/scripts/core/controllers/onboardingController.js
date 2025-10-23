angular.module('theme.demos.on_boarding', [])
    .controller('OnboardingController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$route', '$timeout', '$interval', function($scope, $theme, $http, $cookies, $rootScope, $route, $timeout, $interval) {
        $scope.storetablength = 0;
        $scope.virtualAccountDetailsLength = 0;
        $scope.main_object = {};
        $scope.main_object.abn_pmt_inst_flag = 'M';
        $scope.isEmpty =function(val){
        	return isEmpty(val);
        }
        $scope.main_object.Users = [{
                user_id: "ADMIN",
                user_role: {
                    Name: "SUPERVISOR",
                    ID: "002"
                }
            },
            {
                user_id: "INSTALL",
                user_role: {
                    Name: "SUPERVISOR",
                    ID: "002"
                }
            },
            {
                user_id: "opr_1",
                user_role: {
                    Name: "OPERATOR",
                    ID: "003"
                }
            },
            {
                user_id: "sup_1",
                user_role: {
                    Name: "SUPERVISOR",
                    ID: "002"
                }
            },
            {
                user_id: "administrator",
                user_role: {
                    Name: "ADMIN",
                    ID: "004"
                }
            }
        ];
        $scope.main_object.entered_on = new Date();
        $scope.main_object.last_edited_at = new Date();
        $scope.main_object.entered_by = $scope.merchant_name;
        $scope.user_id = "";
        $scope.form_id = "";
        $scope.main_object.instn_class = "02";
        $scope.main_object.pg_instn_class = "02";
        $scope.headOfficeForm_submitted = true;
        $scope.main_object.use_older_le = false;
        $scope.main_object.disableGenMerchId = false;
        $scope.main_object.showVerifyButton = false;
        $scope.showCreateButton = true;
        $scope.showNextButton = false;
        $scope.main_object.hideCheckAvail = false;
        $scope.main_object.merchantAvailable = false;
        $scope.main_object.claim_required = false;
        $scope.main_object.emi_subvent = false;
        $scope.main_object.split_payout = false;
        $scope.main_object.auto_reverse = false;
        $scope.main_object.accts_pay_wallet = false;
        $scope.hideLoaderInfo = true;
        $scope.main_object.apply_conv_fee = true;
        $scope.store_tab_click_counter = 0;
        $scope.loader_info = "Please Wait...";
        $scope.pay_modes = ["AA", "CC-AMEX", "CC-VISA", "CC-MASTER", "DEBIT CARD", "NET BANKING", "OTHER-WALLET"];
        $scope.errorsinmerchant = false;
        $scope.disabled_stores_len = 0;
        $scope.main_object.fort_days = 1;
        $scope.main_object.monthly = 1;

        $scope.addUserToStore = function(user, usr_role) {
            $scope.user_id_invalid = "";
            if (user == "" || user == null || user.length < 3) {
                $scope.user_id_invalid = "Minimum 3 characters required";
                return;
            }
            for (var i in $scope.main_object.Users) {
                var user_id = $scope.main_object.Users[i].user_id;
                if (user.trim().split(" ").join("") == user_id) {
                    $scope.user_id_invalid = "User Id can't be duplicate.";
                    return;
                }
            }
            $scope.main_object.Users.push({
                user_id: user.trim().split(" ").join(""),
                user_role: usr_role
            });
        };
        $scope.removeUserFromStore = function(index) {
            $scope.main_object.Users.splice(index, 1);
        };
        $("input").keyup(function(event) {
            event = event || window.event;
            var charCode = event.which || event.keyCode;
            if ((charCode == 186 || charCode == 220 || charCode == 219 || charCode == 221) || (event.shiftKey && (charCode == 49 || charCode == 55 || charCode == 222 || charCode == 51))) {
                event.preventDefault();
                if ((event.currentTarget.id == "legal_entity_name" || event.currentTarget.id == "trading_name" || event.currentTarget.id == "store_name") && event.keyCode == 55) {
                    return;
                }
                $scope.alertBoxError = "[#;\\!&] characters are prohibited.\n Please remove them.";
                $("#alertBox").modal("show");
                return;
            }
        });

        $scope.init = function() {
            var url = window.location.href;
            console.log(url);
            $scope.hist = getParameterByName("hist", url);
            if (!isEmpty($scope.hist)) {
                $scope.hist_aval = true;
                $scope.hist = "#/" + $scope.hist;
                console.log($scope.hist);
            }
            $scope.main_object.store_details = [{
                store_id: "",
                store_name: "",
                store_address: $scope.main_object.le_addr_line2,
                store_locator: $scope.main_object.le__addr_line1,
                store_telephone: $scope.main_object.bc_landline_number,
                store_mobile: $scope.main_object.bc_mobile_number,
                store_email: $scope.main_object.bc_email,
                store_contact_name: $scope.main_object.bc_first_name,
                store_country: $scope.store_country_json.Options[0].Name,
                store_state: $scope.main_object.le_state_val,
                store_city: $scope.main_object.le_city_val,
                store_pin: $scope.main_object.le_pin,
            }];
            $scope.storetablength = $scope.main_object.store_details.length;
            $timeout(function() {
                $(".store-headers").addClass("active");
            });

            $scope.main_object.virtualAccount_details = [{
                /*  bank_id:$scope.main_object.virtualAccount_details.bank_id,
                  event_id:$scope.main_object.virtualAccount_details.event_id,
                  virtual_id:$scope.main_object.virtualAccount_details.virtual_id,
                  virtual_string:$scope.main_object.virtualAccount_details.virtual_string, */
                bank_id: "",
                event_id: "",
                virtual_id: "",
                virtual_string: "",
            }];

            //   $scope.virtualAccountDetailsLength=$scope.main_object.virtualAccount_details.length;
            $scope.addVirtualAccountDetailBlock = function() {
                console.log("adding new virtual account details");
                $scope.main_object.virtualAccount_details.push({
                    bank_id: $scope.main_object.virtualAccount_details.bank_id,
                    event_id: $scope.main_object.virtualAccount_details.event_id,
                    virtual_id: $scope.main_object.virtualAccount_details.virtual_id,
                    virtual_string: $scope.main_object.virtualAccount_details.virtual_string,
                });
                $scope.virtualAccountDetailsLength = $scope.main_object.virtualAccount_details.length;
            };
            console.log("virtual account length:" + $scope.virtualAccountDetailsLength);
            $scope.removeVirtualAccountDetailBlock = function(index) {
                $scope.main_object.virtualAccount_details.splice(index, 1);
                $scope.virtualAccountDetailsLength = $scope.main_object.virtualAccount_details.length;
                console.log("index value::" + index);
            };
            $scope.merchant_form_ids = [];
            $rootScope.charges_for_merchant = "";

            //create_merch screen removal add
            /*if($rootScope.onboard_context != "edit_old") {
    			$rootScope.onboard_context = "create_merch";
	    	}*/

            if ($rootScope.onboard_context == "verify") {
                $scope.loadOldForm($rootScope.form_id_to_load, 'saved');
                $scope.header_text = "Form Verification";
                console.log("inside verify");
            } else if ($rootScope.onboard_context == "in_progress") {
                console.log("inside in+progress ");
                $scope.loadOldForm($rootScope.form_id_to_load, 'unsaved');
                $scope.header_text = "Partially Saved";
                console.log("inside in progress");
            } else if ($rootScope.onboard_context == "edit_old") {
                console.log("edit old");
                $scope.header_text = "Merchant Edit";
            } else if ($rootScope.onboard_context == "MerchantCreate") {
                $scope.loadOldForm($rootScope.form_id_to_load, 'create');
                $scope.header_text = "Merchant Creation Verify";
                console.log("inside MerchantCreate");
            } else if ($rootScope.onboard_context == "mer_view") {
                $scope.showCreateButton = false;
                $scope.header_text = "Merchant View";
                $scope.fetchExistingMerchant();
                console.log("inside Merchant view");
            } else {
                $scope.header_text = "Create New Merchant";
                console.log("Create New Merchant");

            }
        };
        $scope.incrementStoreTab = function() {
            console.log("stores data is:" + JSON.stringify($scope.main_object.store_details));
            console.log($scope.main_object.store_details.length);

            $scope.main_object.store_details.push({
                store_id: "",
                store_name: "",
                store_address: $scope.main_object.le_addr_line2,
                store_locator: $scope.main_object.le__addr_line1,
                store_telephone: $scope.main_object.bc_landline_number,
                store_mobile: $scope.main_object.bc_mobile_number,
                store_email: $scope.main_object.bc_email,
                store_contact_name: $scope.main_object.bc_first_name,
                store_country: $scope.store_country_json.Options[0].Name,
                store_state: $scope.main_object.le_state_val,
                store_city: $scope.main_object.le_city_val,
                store_pin: $scope.main_object.le_pin,
            });
            $scope.storetablength = $scope.main_object.store_details.length;
            $timeout(function() {
                $("#store_headers_id" + $scope.storetablength).click();
            }, 50);
        };

        /*    $scope.incrementStoreClicked = function() {
                $scope.store_tab_click_counter++;
                $scope.autoPopulateStoreInfo();
            };

            $scope.autoPopulateStoreInfo = function() {
                $scope.auto_pop_map = [
                    ['trading_name', 'store_name'],
                    ['le__addr_line1', 'store_locator'],
                    ['le_addr_line2', 'store_address'],
                    ['le_state_val', 'store_state'],
                    ['le_city_val', 'store_city'],
                    ['le_pin', 'store_pin'],
                    ['bc_first_name', 'store_contact_name'],
                    ['bc_mobile_number', 'store_mobile'],
                    ['bc_mobile_number2', 'store_mobile2'],
                    ['bc_landline_number', 'store_telephone'],
                    ['bc_email', 'store_email'],
                    ['bc_email2', 'store_email2'],
                    ['ec_email', 'ec_merchant_email']
                ];
                console.log($scope.store_tab_click_counter);
                $scope.auto_pop_map.forEach(function(pair) {
                    $scope.populateStoreData(pair[0], pair[1]);
                });
            };
            $scope.populateStoreData = function(source, dest) {
                for (var i = 0; i < $scope.main_object.store_details.length; i++) {
                    var x = $scope.main_object[dest][i];
                    if ($scope.store_tab_click_counter == 0 || (x == "" || x == null)) {
                        $scope.main_object[dest][i] = $scope.main_object[source];
                    }
                }
            }; */
        // new function for new store json
        $scope.populateStoreData = function(source, dest) {
            for (var i = 0; i < $scope.main_object.store_details.length; i++) {
                $scope.main_object.store_details[i][dest] = $scope.main_object[source];
            }
        };
        $scope.removeStoreTab = function(index) {
            $scope.main_object.store_details.splice(index, 1);
            $scope.storetablength = $scope.main_object.store_details.length;
            $timeout(function() {
                $("#store_headers_id" + $scope.storetablength).click();
            });
        };

        $scope.setAPflag = function(data) {
            console.log("instn data:" + data);
            if (data == '05'){
                $scope.main_object.accts_pay_wallet = true;
                for(var i in $scope.main_object.virtualAccount_details){
                	$scope.virtbankchanged(i);
                }
            }
        };

        $scope.generateRandomString = function() {
            var text = "";
            var possible = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

            for (var i = 0; i < 8; i++)
                text += possible.charAt(Math.floor(Math.random() * possible.length));

            return text;
        };

        $scope.populateOnBlur = function(source, dest) {
            if ($scope.main_object[dest] == "" || $scope.main_object[dest] == null) {
                $scope.main_object[dest] = $scope.main_object[source];
            }
        };

        $scope.checkAvailability = function() {
            var authData = Object.create(null);
            if ($scope.main_object.instn_id == null || $scope.main_object.instn_id.length < 3) {
                $scope.alertBoxError = "Minimum 3 characters required.";
                $("#alertBox").modal("show");
                return;
            }
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Checking Availability...";
            authData.merch_id = $scope.main_object.instn_id;
            var arr = window.location.pathname.split('/');
            console.log(JSON.stringify(authData));
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/merchant/availability",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                console.log(JSON.stringify(response.data));
                if (response.data.inmt_count > 0) {
                    $scope.alertBoxError = "This is an existing institution.\nPlease go to edit section if available.";
                    $("#alertBox").modal("show");
                    $timeout(function() {
                        $scope.main_object.merchantAvailable = false;
                    });
                } else if (response.data.mof_count > 0) {
                    $timeout(function() {
                        $scope.main_object.merchantAvailable = false;
                    });
                    $scope.alertBoxError = "This is an existing institution.\nPlease go to \"in progress\" section.";
                    $("#alertBox").modal("show");
                } else {
                    $scope.Timer = $interval(function() {
                        //Display the current time.
                        console.log("timer ticked 1");
                        $scope.Message = "Timer Ticked. ";
                        $scope.saved_flag = false;
                        $scope.verify_flag = false;
                        console.log("timer ticked 6");
                        $scope.saveThisForm();
                    }, 60000);
                    $timeout(function() {
                        $scope.main_object.merchantAvailable = true;
                    });
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
            });
        };

        $scope.enableValidateMerchId = function() {
            $scope.main_object.merchantAvailable = false;
            if ($scope.main_object.instn_id == null || $scope.main_object.instn_id == "") {
                $scope.main_object.hideCheckAvail = false;
            } else {
                $scope.main_object.hideCheckAvail = true;
            }
        };
        $scope.setAppNum = function(e) {
            $scope.setAppNumWithValue(e.target.value);
        };
        $scope.setAppNumWithValue = function(s) {
            if ($scope.main_object.app_number != "" && $scope.main_object.app_number != null) {
                return;
            }
            $scope.main_object.app_number = "";
            $timeout(function() {
                for (var i = 0; i < s.length; i++) {
                    if (s.charAt(i) >= '0' && s.charAt(i) <= '9') {
                        $scope.main_object.app_number = $scope.main_object.app_number + s.charAt(i);
                    }
                }
            });
        };
        //$scope.main_object.virtual_id = "";
        //$scope.main_object.virtual_string = "";
        $scope.event_id_iemp = [{
                dbData: "CSHIN",
                dataToShow: "CASH IN"
            },
            {
                dbData: "CLLCT",
                dataToShow: "COLLECT"
            }
        ]
        //  $scope.main_object.event_id = "";
        $scope.bank_id_iemp = [{
            value: 'IBL-251235251235'
        }, {
            value: 'YBL-002281300003993'
        }];
        
        $scope.bank_id_virtual_id_dtls = {
        		"IBL-251235251235" : {
        			"virtual_id_reg" : new RegExp("^[A-Z]{5}$"),
        			"virtual_str_reg" : new RegExp("^[A-Z]{1,2}$"),
        			"virtual_id_tt" :"Enter 5 distinct caps character",
        			"virtual_str_tt" :"Enter 2 distinct caps character",
        			"default_virt_id" : "",
        			"default_virt_str_ap" : ""
        		},
		        "YBL-002281300003993" : {
        			"virtual_id_reg" : new RegExp("^[0-9]{6}$"),
        			"virtual_str_reg" : new RegExp("^[0-9]{2,}$"),
        			"virtual_id_tt" :"Enter 5 distinct caps character",
        			"virtual_str_tt" :"Enter 2 distinct caps character",
        			"default_virt_id" : "123456",
        			"default_virt_str_ap" : "00"
				}
        };
        $scope.YBL_ACC_NO = "YBL-002281300003993";
        $scope.virtbankchanged = function($index){
        	console.log($scope.main_object.virtualAccount_details[$index]);
        	console.log($scope.main_object.instn_class);
        	if(!isEmpty($scope.main_object.virtualAccount_details[$index].bank_id)){
        		$scope.main_object.virtualAccount_details[$index].vbSelectedDtls = $scope.bank_id_virtual_id_dtls[$scope.main_object.virtualAccount_details[$index].bank_id];
	        	if($scope.main_object.virtualAccount_details[$index].bank_id==$scope.YBL_ACC_NO){
	        		if(isEmpty($scope.main_object.virtualAccount_details[$index].virtual_id)){
	        			$scope.main_object.virtualAccount_details[$index].virtual_id =  
	        				$scope.main_object.virtualAccount_details[$index].vbSelectedDtls.default_virt_id;
	        		}
	        		if($scope.main_object.instn_class == "05"){
	        			if(isEmpty($scope.main_object.virtualAccount_details[$index].virtual_str)){
	        				var merch_id = "";
	        				if(!isEmpty($scope.main_object.instn_id)){
	        					var numb = $scope.main_object.instn_id.match(/\d/g);
	        					merch_id = numb.join("");
	        				}
	        				console.log(merch_id);
	        				console.log($scope.main_object.virtualAccount_details[$index].vbSelectedDtls.default_virt_str_ap);
	            			$scope.main_object.virtualAccount_details[$index].virtual_string =  
	            				$scope.main_object.virtualAccount_details[$index].vbSelectedDtls.default_virt_str_ap +merch_id;
	            			console.log($scope.main_object.virtualAccount_details[$index].virtual_string);
	            		}
	        			if(isEmpty($scope.main_object.virtualAccount_details[$index].event_id)){
	        				$scope.main_object.virtualAccount_details[$index].event_id = "CSHIN";
	        			}
	        		}
	        	}else{
	        		console.log("ignore");
	        	}
        	}
        }
        
        //    $scope.main_object.bank_id = "";
        $scope.bc_gender_options_json = {
            "Options": [{
                Name: "Mr.",
                ID: 1
            }, {
                Name: "Mrs.",
                ID: 2
            }, {
                Name: "Ms.",
                ID: 3
            }]
        };
        $scope.main_object.bc_gender_options = $scope.bc_gender_options_json.Options[0].Name;
        $scope.dir_gender_options_json = {
            "Options": [{
                Name: "Mr.",
                ID: 1
            }, {
                Name: "Mrs.",
                ID: 2
            }, {
                Name: "Ms.",
                ID: 3
            }]
        };
        $scope.main_object.dir_gender_options = $scope.dir_gender_options_json.Options[0].Name;
        $scope.b_entity_type_json = {
            "Options": [{
                Name: "M",
                ID: 1
            }, {
                Name: "S",
                ID: 2
            }]
        };
        $scope.main_object.b_entity_type = $scope.b_entity_type_json.Options[0].Name;
        $scope.dir_country_json = {
            "Options": [{
                Name: "INDIA",
                ID: 1
            }]
        };
        $scope.main_object.dir_country = $scope.dir_country_json.Options[0].Name;
        $scope.le_country_json = {
            "Options": [{
                Name: "INDIA",
                ID: 1
            }]
        };
        $scope.main_object.le_country = $scope.le_country_json.Options[0].Name;
        /*  $scope.main_object.store_country.push({
              "Options": [{
                  Name: "INDIA",
                  ID: 1
              }],
              "SelectedOption": {
                  Name: "INDIA",
                  ID: 1
              }
          }); */

        $scope.store_country_json = {
            "Options": [{
                Name: "INDIA",
                ID: 1
            }]
        };



        $scope.settlement_freq = {
            "Options": [{
                Name: "DAILY",
                ID: "D"
            }, {
                Name: "WEEKLY",
                ID: "W"
            }, {
                Name: "FORTNIGHTLY",
                ID: "F"
            }, {
                Name: "MONTHLY",
                ID: "M"
            }]
        };




        $scope.settlement_days_json = {
            "Options": [{
                Name: "SUNDAY",
                ID: 0
            }, {
                Name: "MONDAY",
                ID: 1
            }, {
                Name: "TUESDAY",
                ID: 2
            }, {
                Name: "WEDNESDAY",
                ID: 3
            }, {
                Name: "THURSDAY",
                ID: 4
            }, {
                Name: "FRIDAY",
                ID: 5
            }, {
                Name: "SATURDAY",
                ID: 6
            }]
        };

        $scope.ownership_json = {
            "Options": [{
                Name: "Proprietorship",
                ID: 0
            }, {
                Name: "Partnership",
                ID: 1
            }, {
                Name: "Private Limited",
                ID: 2
            }, {
                Name: "Trust",
                ID: 3
            }, {
                Name: "society",
                ID: 4
            }, {
                Name: "HUF",
                ID: 5
            }, {
                Name: "NGO",
                ID: 6
            }, {
                Name: "Others",
                ID: 7
            }]
        };
        /*    $scope.main_object.settlement_term = {
                "Options": [{
                    Name: "GROSS",
                    ID: "G"
                }, {
                    Name: "NET",
                    ID: "N"
                }],
                "SelectedOption": {
                    Name: "NET",
                    ID: "N"
                }
            }; */
        $scope.fortnight_days = [];
        $scope.monthly_days = [];
        for (var i = 1; i <= 14; i++)
            $scope.fortnight_days.push(i);
        for (var i = 1; i <= 28; i++)
            $scope.monthly_days.push(i);

        $scope.settlement_term_json = {
            "Options": [{
                Name: "NET",
                ID: "N"
            }, {
                Name: "GROSS",
                ID: "G"
            }]
        };

        $scope.main_object.settlement_term = $scope.settlement_term_json.Options[0].ID;

        $scope.settlement_type_json = {
            "Options": [{
                Name: "NEFT",
                ID: "N"
            }, {
                Name: "IMPS",
                ID: "I"
            }]
        };
        $scope.main_object.settlement_type = $scope.settlement_type_json.Options[0].ID;
        $scope.user_role = {
            "Options": [{
                Name: "OPERATOR",
                ID: "003"
            }, {
                Name: "SUPERVISOR",
                ID: "002"
            }, {
                Name: "ADMIN",
                ID: "004"
            }],
            "SelectedOption": {
                Name: "SUPERVISOR",
                ID: "002"
            }
        };
        /*  $scope.main_object.channel_id = {
              "Options": [{
                  Name: "EMPLOYEE",
                  ID: 1
              }, {
                  Name: "AGENT",
                  ID: 2
              }],
              "SelectedOption": {
                  Name: "EMPLOYEE",
                  ID: 1
              }
          }; */

        $scope.channel_id_json = {
            "Options": [{
                Name: "EMPLOYEE",
                ID: 1
            }, {
                Name: "DSA(DIRECT SALES AGENT)",
                ID: 2
            }]
        };
        $scope.main_object.channel_id = $scope.channel_id_json.Options[0].Name;

        $scope.documentaion_status_json = {
            "Options": [{
                Name: "HARD COPY RECIEVED",
                ID: "HCR"
            }, {
                Name: "HARD COPY NOT RECIEVED",
                ID: "HCNR"
            }, {
                Name: "SOFT COPY  RECIEVED",
                ID: "SCR"
            }, {
                Name: "SOFT COPY NOT RECIEVED",
                ID: "SCNR"
            }]
        };

        $scope.settlementFreChanged = function() {
            $scope.main_object.settlement_days.SelectedOption = {
                Name: "Select---",
                ID: 10
            };
        };
        $scope.main_object.developer_detail2 = {};
        $scope.main_object.developer_detail1 = {};

        var str1 = "";
        var str = "";
        $scope.addEmail = function() {
            $("#addEmailModel").modal("show");
            /*if($scope.additional_email == undefined || $scope.additional_email == null || $scope.additional_email == ""){

            }else {
              str =str+$scope.main_object.bc_email;
            } */
        };
        $scope.emailArray = [];
        $scope.addEmailInJSON = function() {

            if ($scope.additional_email == undefined || $scope.additional_email == null || $scope.additional_email == "") {} else {

                for (var i = 0; i < $scope.emailArray.length; i++) {
                    str1 = str1 + $scope.emailArray[i] + ",";
                }
                if (str1.length >= 127) {
                    $scope.errorMsg = "Cannot Add More Email Id";
                } else {
                    console.log("data getting pushed:" + $scope.additional_email);
                    $scope.emailArray.push($scope.additional_email);
                    str = str + $scope.additional_email + ",";
                    $scope.additional_email = "";
                }
            }
            /*str=str.trim();
            var lastCharacter=str[str.length -1];
             console.log("last char:"+ str[str.length -1]); */
            $scope.main_object.bc_email = str;
            console.log($scope.emailArray);
        };
        $scope.getUserRole = function(role) {
            console.log("role : " + role);
            for (var i in $scope.user_role.Options) {
                var usr = $scope.user_role.Options[i];
                if (usr.ID == role) {
                    return usr;
                }
            }
        };

        $scope.fs_chkbox = {
            van: true
        };
        $.getJSON("assets/json/all_states.json", function(data) {
            $scope.states = [];
            for (var i = 0; i < data.length; i++) {
                var state = {};
                state.name = data[i].Name;
                state.code = data[i].code;
                $scope.states.push(state);
            }
            $.getJSON("assets/json/state_to_cities.json", function(cities) {
                $timeout(function() {
                    $scope.all_cities = cities;
                });
                //$scope.stateChanged($scope.states[0].ID,'',0);
            });
        });
        $.getJSON("assets/json/banks.json", function(banks) {
            $timeout(function() {
                /*          $scope.main_object.bank_names = {
                              "Options": banks,
                              "SelectedOption": banks[0]
                          }; */

                $scope.bankNames = {
                    "Options": banks
                }
                //  console.log("All banks are:"+JSON.stringify($scope.bankNames));
                //create_merch removal side effects handling
                /*if($rootScope.onboard_context != "edit_old") {
        			$rootScope.onboard_context = "create_merch";
        		}*/
                if ($rootScope.onboard_context == "edit_old") {
                    $scope.fetchExistingMerchant();
                }
            });
        });
        $scope.myfunc = function() {
            //alert(JSON.stringify($scope.main_object.dir_state_val));
        };
        $scope.stateChanged = function(id, type, index) {
            var first_state = $scope.all_cities[id];
            var cities = [];
            for (var i = 0; i < first_state.length; i++) {
                cities.push({
                    Name: first_state[i],
                    ID: i + 1
                });
            }
            $timeout(function() {
                var my_cities = {
                    "Options": cities,
                    "SelectedOption": cities[0]
                };
                switch (type) {
                    case "dir_state_changed":
                        //$scope.main_object.dir_city = my_cities;
                        break;
                    case "le_state_changed":
                        //$scope.main_object.le_city = my_cities;
                        break;
                    case "store_state_changed":
                        //$scope.main_object.store_city[index] = my_cities;
                        break;
                    default:
                        //$timeout(function(){$scope.main_object.store_city.push(my_cities);});
                        $scope.main_object.dir_city = my_cities;
                        $scope.main_object.le_city = my_cities;
                }
            });
        };
        $(function() {
            $("#due_date").val("01-JAN-1980");
            $('input[name="due_date"], input[name="form_rcvd_on"]').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD-MMM-YYYY'
                },
                function(start, end, label) {

                });
        });
        $scope.focusDateOfBirth = function() {
            $("#due_date").focus();
        };
        $scope.focusFormRcvdOn = function() {
            $("#form_rcvd_on").focus();
        };
        $scope.polpulateTradingName = function() {
            if ($scope.main_object.trading_name == "" || $scope.main_object.trading_name == null) {
                $scope.main_object.trading_name = $scope.main_object.legal_entity_name;
            }
            //      $scope.populateStoreData('trading_name', 'store_name');
        };
        $scope.jsonArrayToString = function(str) {
            var jobj = JSON.parse(str);
            var output = "";
            for (var i = 0; i < jobj.length; i++) {
                output += String.fromCharCode(jobj[i]);
            }
            return output;
        };
        $scope.loadOldForm = function(id, listType) {
            var authData = Object.create(null);
            authData.form_id = id;
            authData.type = "load_one";
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching Form Data";
            $http({
                method: "POST",
                url: path + "/load/form_ids",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                //console.log("dataxx:"+JSON.stringify(response.data));
                $scope.form_id = response.data.form_id;
                $scope.mod_count = response.data.mod_count;
                $rootScope.merchant_mod_count = response.data.mod_count;
                $scope.main_object.last_edited_at = new Date();
                $scope.main_object.action = response.data.operation;
                $scope.merchant_action1 = response.data.operation;
                $rootScope.merchant_action = response.data.operation;
                $scope.main_object = JSON.parse($scope.jsonArrayToString(response.data.main_object));
                if (listType == 'saved') {
                    $scope.main_object.showVerifyButton = true;
                    $scope.showCreateButton = false;
                    if (angular.isDefined($scope.Timer)) {
                        $interval.cancel($scope.Timer);
                    }
                } else if (listType == 'unsaved') {
                    $scope.showCreateButton = true;
                    $scope.main_object.showVerifyButton = false;
                    if (angular.isDefined($scope.Timer)) {
                        $interval.cancel($scope.Timer);
                    }
                    $scope.Timer = $interval(function() {
                        //Display the current time.
                        $scope.Message = "Timer Ticked 2 ";
                        $scope.saved_flag = false;
                        $scope.verify_flag = false;
                        $scope.saveThisForm();
                    }, 60000);
                } else if (listType == 'create') {
                    $scope.showNextButton = true;
                    $scope.showCreateButton = false;
                    $scope.main_object.showVerifyButton = false;
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
            });
        };
        $scope.loadPartiallySaved = function() {
            $scope.formStatus = "N";
            $scope.loadAllFormIds();
        };
        $scope.loadSavedForm = function() {
            $scope.formStatus = "S";
            $scope.loadAllFormIds();
        };
        $scope.loadAllFormIds = function() {
            var authData = Object.create(null);
            authData.type = "load_all";
            authData.formStatus = $scope.formStatus;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Loading Forms..."
            $http({
                method: "POST",
                url: path + "/load/form_ids",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                //console.log(JSON.stringify(response.data));
                $timeout(function() {
                    $scope.merchant_form_ids = [];
                    if (response.data.ids != null) {
                        response.data.ids.forEach(function(obj) {
                            $scope.merchant_form_ids.push({
                                created_for: obj.created_for,
                                form_id: obj.form_id,
                                last_edited_at: obj.last_edited_at
                            });
                        });
                    }
                    if ($scope.merchant_form_ids.length == 0) {
                        if ($scope.formStatus == "S") {
                            alert("No record found.");
                        } else if ($scope.formStatus == "N") {
                            alert("No record found.");
                        }
                    }
                });
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
            });
        };
        $scope.saveThisForm = function() {
            if ($scope.main_object.merchantAvailable == false && $scope.main_object.disableGenMerchId == false) {
                return;
            }
            $scope.main_object.older_le_id = $(".legal_entity_name").val();
            if (($scope.main_object.instn_id == null || $scope.main_object.instn_id == "") && ($scope.form_id == "")) {
                console.log("return");
                return;
            }
            if (($scope.main_object.instn_id != null && $scope.main_object.instn_id != "") && ($scope.form_id == "" || $scope.form_id == null)) {
                $scope.form_id = "";
                var chars = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'];
                for (var i = 0; i < 10; i++) {
                    $scope.form_id = $scope.form_id + chars[Math.floor(Math.random() * (34)) + 1];
                }
                var d = new Date();
                var n = d.getTime();
                console.log("time type: " + typeof n);
                $scope.upsertForm($scope.form_id, $scope.main_object, $scope.main_object.instn_id, n,
                    $scope.main_object.legal_entity_name, "", "");
            } else if ($scope.form_id != "" && $scope.form_id != null) {
                var d = new Date();
                var n = d.getTime();
                $scope.upsertForm($scope.form_id, $scope.main_object, $scope.main_object.instn_id, n,
                    $scope.main_object.legal_entity_name, "", "");
                console.log("saved data for form id: " + $scope.form_id + ", at time: " + new Date());
            }
        };

        $scope.isNull = function(data) {
            if (data == null || data == undefined || data == "")
                return true;
            else
                return false;
        };

        $scope.saveForm = function() {
            console.log("json before saving:" + JSON.stringify($scope.main_object));
            console.log("settlement freq is:" + $scope.main_object.settlement_freq);
            //console.log("Virtual data:"+JSON.stringify($scope.main_object.virtualAccount_details));


            $scope.form_action = "save";
            $scope.validateHeadOfficeForm(true);
            if ($scope.form_invalid == true) {
                return false;
            } else {
                $scope.saved_flag = true;
                $scope.verify_flag = false;

                if ($scope.main_object.bank_names == undefined || $scope.main_object.bank_names == "" || $scope.main_object.bank_names == "") {} else {
                    var bankName = $scope.main_object.bank_names.Name;
                }
                var accNo = $scope.main_object.bd_ian;
                var ifscCode = $scope.main_object.bd_ifsc;
                var acctName = $scope.main_object.bd_ban;
                if (isEmpty(bankName) && isEmpty(accNo) && isEmpty(ifscCode) && isEmpty(acctName)){ 
                    $scope.alertBoxError = "Warning!! \n No bank details available.No payout will be processed.";
                    $("#warningAlertBox").modal("show");
                    return;
                }else if (!isEmpty(bankName) && !isEmpty(accNo) && !isEmpty(ifscCode) && !isEmpty(acctName)){
                	console.log("bank details entered");
                }else{
                	/*if(isEmpty(bankName)){
                		$("#bank_name").css("border", "1px solid red");
                	}
                	if(isEmpty(accNo)){
                		$("#acct_num").css("border", "1px solid red");
                	}
                	if(isEmpty(ifscCode)){
                		$("#acct_ifsc").css("border", "1px solid red");
                	}
                	if(isEmpty(acctName)){
                		$("#acct_name").css("border", "1px solid red");
                	}*/
                    $scope.form_invalid = true;
                    $scope.alertBoxError = "Bank details not filled completely.";
                    $("#alertBox").modal("show");
                    return false;
                }

                $scope.saveThisForm();
            }

        };
        $scope.upsertForm = function(form_id, main_object, instn_id,
            last_edited_at, merchant_name, verified_by, verified_flag) {
            var authData = Object.create(null);
            authData.form_id = form_id;
            authData.main_object = JSON.stringify(main_object);
            authData.created_for = instn_id;
            authData.last_edited_at = last_edited_at;
            authData.mod_count = $scope.mod_count;
            authData.created_for_name = merchant_name;
            authData.form_type = "REGULAR";
            if ($scope.main_object.action == "update") {
                authData.action = "update";
            } else {
                authData.action = "insert";
            }
            if ($scope.saved_flag == true) {
                authData.verified_flag = "S";
            } else {
                authData.verified_flag = verified_flag;
            }
            authData.verified_by = verified_by;
            //console.log("main object::" + JSON.stringify(main_object));
            //console.log("upsert form input data"+JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Saving Form...";
            $http({
                method: "POST",
                url: path + "/upsert/form",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //	console.log("upsert form success data"+JSON.stringify(response.data));
                $scope.mod_count = response.data.mod_count;
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                $timeout(function() {
                    $scope.show_auto_save = true;
                    if ($scope.saved_flag == true) {
                        $rootScope.charges_for_merchant = response.data.created_for;
                        if ($scope.onboard_context == 'edit_old' || $scope.onboard_context == 'in_progress') {
                            $scope.setupChargesMsg = "Merchant Data saved successfully\n";
                        } else {
                            $scope.setupChargesMsg = "Form has been saved successfully.\n Do you want to setup Charges?";
                        }

                        if (angular.isDefined($scope.Timer)) {
                            $interval.cancel($scope.Timer);
                        }
                        $('#setupCharges').modal({
                            backdrop: 'static',
                            keyboard: false
                        });
                        return;
                    }
                    if ($scope.verify_flag == true) {
                        $scope.alertBoxError = "Form has been verified and inserted into our database.";
                        $("#alertBox").modal("show");
                        $timeout(function() {
                            $route.reload();
                        }, 5000);
                        return;
                    }
                    $(".auto-saved").animate({
                        opacity: 1,
                    }, 500, function() {
                        $timeout(function() {
                            $(".auto-saved").animate({
                                opacity: 0,
                            }, 2000, function() {
                                // Animation complete.
                            });
                            $scope.main_object.disableGenMerchId = true;
                        }, 3000);
                    });
                });
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
            });
        };
        $scope.$on('$destroy', function() {
            if (angular.isDefined($scope.Timer)) {
                $interval.cancel($scope.Timer);
            }
        });

        /*$scope.setupChargesWrapper = function(created_for){
        	$rootScope.charges_for_merchant = created_for;
        	$scope.navigateToCharges();
        };

        $scope.navigateToCharges = function(){
        	$('#setupCharges').modal("hide");
        	$timeout(function(){
        		merch_id = $scope.main_object.instn_id;
        		var authData = Object.create(null);
        		authData.merchantId = merch_id;
        		var arr=window.location.pathname.split('/');
        		var path='/'+arr[1];
        		$http({
        			method : "POST",
        			url : path +"/fetch/form_id",
        			data : JSON.stringify(authData),
        			dataType: 'json'
        		}).then(function mySucces(response) {
        		console.log(JSON.stringify(response.data));
        			if(response.data.form_id == null || response.data.form_id == "") {
        				$scope.setupChargesWrapper(response.data.merchantId);
        			} else {
        				$scope.openChargesForEdit(response.data.form_id);
        			}
        		}, function myError(response) {

        		});
        	}, 200);
        };*/

        $scope.openChargesForEdit = function(form_id) {
            $rootScope.form_id_to_load = form_id;
            $rootScope.onboard_context = "in_progress";
            document.location.replace("#/charges");
        };

        $scope.setupChargesWrapper = function(created_for) {
            $rootScope.charges_for_merchant = created_for;
            $scope.navigateToCharges();
        };

        $scope.navigateToCharges = function() {
            $('#setupCharges').modal("hide");
            $timeout(function() {
                //create_merch_c removal side effects handling
                //document.location.replace("#/create_merch_c");
                document.location.replace("#/charges");
            }, 200);
        };

        $scope.navigateToInProgress = function() {
            $('#setupCharges').modal("hide");
            $timeout(function() {
                document.location.replace("#/in_progress");
            }, 200);
        };

        $scope.navigateToverifyCharges = function() {
            $('#merchanCreatedModal').modal("hide");
            $timeout(function() {
                document.location.replace("#/verify");
            }, 200);
        };

        $scope.navigateToDashBoard = function() {
            $timeout(function() {
                document.location.replace("#/onboarding_dash");
            }, 200);
        };

        $scope.createNewForm = function() {
            var r = confirm("Any unsaved data will get lost.\n Do you want to continue?");
            if (r == true) {
                $route.reload();
            } else {
                return;
            }
        };
        $scope.checkSavedCharges = function(formId) {
            var authData = Object.create(null);
            authData.formId = formId;
            authData.action = "insert";
            authData.formType = "CHARGES";
            //console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/check/saved/charges",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                //	console.log(JSON.stringify(response.data));
                $scope.charges_flag = response.data.chargesSavedFlag;
                console.log("charges flag is ::" + $scope.charges_flag);
                if ($scope.charges_flag == 'S' || $scope.charges_flag == 'V') {
                    $scope.saveDataToServer();
                } else {
                    $scope.alertBoxError = "Charges for this merchant is not set.Please setup charges first";
                    $("#alertBox").modal("show");
                }
            }, function myError(response) {});
        };
        $scope.getChargesFormId = function(formId) {
            var authData = Object.create(null);
            authData.regularFormId = formId;
            //console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/get/charges/formId",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("charges form id:" + JSON.stringify(response.data));
                if (response.data.respCode == "0000") {
                    if (response.data.chargesFormId == null || response.data.chargesFormId == undefined || response.data.chargesFormId == "") {
                        /* $scope.main_object.showVerifyButton= true;
                         $scope.showNextButton= false; */
                        $scope.alertBoxError = "Charges are not set up for this merchant.Please setup charges first";
                        $("#alertBox").modal("show");
                    } else {
                        $rootScope.form_id_to_load = response.data.chargesFormId;
                        $rootScope.merchant_form_id = formId;
                        $rootScope.main_object_merchant = $scope.main_object;
                        document.location.replace("#/charges");
                    }
                }
            }, function myError(response) {});
        };
        $scope.goToChargesSetupPage = function() {
            $rootScope.onboard_context = "verify";
            //$rootScope.form_id_to_load = $scope.form_id;
            $scope.getChargesFormId($scope.form_id);
            //document.location.replace("#/charges");
        }
        $scope.verifyMerchant = function() {
            $scope.verify_flag = true;
            $scope.saved_flag = false;
            //$scope.checkSavedCharges($scope.form_id);
            $scope.saveDataToServer();
        };
        $scope.validateFormData = function() {
            $scope.form_action = "validate";
            $scope.validateHeadOfficeForm(true);
            if ($scope.form_invalid == true) {
                return false;
            }
        };
        $scope.saveDataToServer = function() {
            $scope.form_action = "verify";
            $scope.validateHeadOfficeForm(true);
        };
        $scope.validateHeadOfficeForm = function(isValid) {
            $scope.head_offc_form.submitted = true;
            console.log(isValid);
            for (var i = 1; i <= $scope.main_object.store_details.length; i++) {
                if ($("#storeform" + i).hasClass('ng-invalid')) {
                    console.log("invalid store : " + i);
                    $("#store_headers_id" + i).css("color", "red");
                    isValid = false;
                } else {
                    $("#store_headers_id" + i).css("color", "#263238");
                }
            }
            console.log("flag value::" + isValid);
            if ($("#address1").hasClass('ng-invalid') || $("#mob").hasClass('ng-invalid') ||
                $("#legal_entity_name").hasClass('ng-invalid') || $("#mcc_code_value").hasClass('ng-invalid') || $("#off_set").hasClass('ng-invalid'))
                isValid = false;

            if (!isValid) {
                $scope.form_invalid = true;
                $scope.alertBoxError = "Errors found please fix.";
                $("#alertBox").modal("show");
                return false;
            }


            var settlementFreq = $scope.main_object.settlement_freq;
            $scope.main_object.older_le_id = $(".legal_entity_name").val();
            if ($scope.main_object.older_le_id.indexOf(',') == -1 && $scope.main_object.use_older_le == true) {
                console.log("inside entity name");
                $scope.form_invalid = true;
                $scope.alertBoxError = "Select existing legal entity from search drop-down only.";
                $("#alertBox").modal("show");
                return;
            } else if ($scope.main_object.use_older_le && $rootScope.onboard_context != "verify"
            		&& $scope.le_id_fetched != $scope.main_object.older_le_id.split(",")[0].toUpperCase()) {
                $scope.form_invalid = true;
                $scope.alertBoxError = "Please validate the selected legal entity";
                $("#alertBox").modal("show");
                return;
            }
            if (!$scope.main_object.use_older_le) {
                if ($scope.main_object.le_state_val == null || $scope.main_object.le_state_val == undefined || $scope.main_object.le_state_val == "") {
                    console.log("inside state ");
                    $scope.form_invalid = true;
                    $scope.alertBoxError = "Select state for the legal entity";
                    $("#alertBox").modal("show");
                    return;
                }
            }
            if (settlementFreq == undefined || settlementFreq == "" || settlementFreq == null) {
                console.log("inside settelemet freq");
                $scope.form_invalid = true;
                $scope.alertBoxError = "Please select settlement frequency in settlement details";
                $("#alertBox").modal("show");
                return;
            }
            if (settlementFreq == "W") {
                var settlementDays = $scope.main_object.settlement_days;
                if (settlementDays == undefined || settlementDays == "" || settlementDays == null) {
                    console.log("inside settelemet days");
                    $scope.form_invalid = true;
                    $scope.alertBoxError = "Please select day of week in settlement details";
                    $("#alertBox").modal("show");
                    return;
                }
            }

            for (var i = 0; i < $scope.main_object.virtualAccount_details.length; i++) {
                if ((!$scope.isNull($scope.main_object.virtualAccount_details[i].bank_id)) && ($scope.isNull($scope.main_object.virtualAccount_details[i].virtual_id) || $scope.isNull($scope.main_object.virtualAccount_details[i].event_id))) {
                    if ($scope.isNull($scope.main_object.virtualAccount_details[i].virtual_id) && $scope.isNull($scope.main_object.virtualAccount_details[i].event_id)) {
                        $scope.alertBoxError = "Please Enter Mode and Virtual Id For  Virtual Account Detail " + (i + 1);
                        $("#alertBox").modal("show");
                    } else if ($scope.isNull($scope.main_object.virtualAccount_details[i].virtual_id)) {
                        $scope.alertBoxError = "Please Enter Virtual Id For  Virtual Account Detail " + (i + 1);
                        $("#alertBox").modal("show");
                    } else {
                        $scope.alertBoxError = "Please Enter Mode For  Virtual Account Detail " + (i + 1);
                        $("#alertBox").modal("show");
                    }
                    $scope.form_invalid = true;
                    return;
                }
            }

            if ($scope.form_action == "validate") {

                return false;
            }
            if ($scope.form_action == "save") {
                /*if($scope.main_object.merchantAvailable == false) {
                	$scope.alertBoxError = "Please generate or check availability of entered institution id.";
                	$("#alertBox").modal("show");
                	$scope.form_invalid = true;
                	return false;
                }*/
                $scope.form_invalid = false;
                return true;
            }
            console.log("about to verify merchant");
            var authData = Object.create(null);
            $scope.main_object.older_le_id = $(".legal_entity_name").val();
            authData.main_object = $scope.main_object;
            authData.form_id = $scope.form_id;
            authData.mod_count = $scope.mod_count;
            authData.form_type = "REGULAR";
            authData.operation = $scope.main_object.action;
            console.log("create merchant data \n" + JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            if ($scope.main_object.action == null || $scope.main_object.action == undefined || $scope.main_object.action == "")
                $scope.loader_info = "Creating Merchant..";
            else
                $scope.loader_info = "Verifying Merchant...";
            $http({
                method: "POST",
                url: path + "/create/merchant",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log("data from create merchant:" + JSON.stringify(response));
                if (response.data.respCode == "0000") {

                    if (response.data.operation == null || response.data.operation == undefined || response.data.operation == "") {

                        console.log("inside if");
                        $('#merchanCreatedModal').modal({
                            backdrop: 'static',
                            keyboard: false
                        });
                        var s = "";
                        if (response.data.success_data != null) {
                            for (var i = 0; i < response.data.success_data.length; i++) {
                                s += response.data.success_data[i] + "<br>\n";
                            }
                        }
                        $("#download_success_data").attr("href", 'data:application/octet-stream;charset=utf-8;base64,' + window.btoa(s.replace(/\n/g, '\r\n')).replace(/<br>/g, ''));
                        $("#download_success_data").attr("download", response.data.main_object.instn_id + ".txt");
                        $("#success_data").html(s);
                        $("#merchanCreatedModal").show();
                        /*   if(response.data.errors != null && response.data.errors.length > 0) {
                             $timeout(function () {
                               $scope.errorsinmerchant = true;
                             });
                           } else {
                             $timeout(function () {
                               $scope.errorsinmerchant = false;
                             });
                           } */
                    } else {
                        console.log("in else");
                        $timeout(function() {
                            $scope.hideLoaderInfo = true;
                        }, 1000);
                        $('#merchanCreatedModal1').modal({
                            backdrop: 'static',
                            keyboard: false
                        });

                        $("#success_data1").html("Your Changes Has Been Verified");
                        $("#merchanCreatedModal1").show();
                    }


                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                $scope.alertBoxError = "Internal server error!<br> Please try after sometime.";
                $("#alertBox").modal("show");
            });
        };
        $scope.hideMerchantCreateModal = function() {
            $("#download_success_data")[0].click();
            $scope.navigateToverifyCharges();
        };

        $scope.merchant_verified = function() {
            $('#merchanCreatedModal1').modal("hide");
            $timeout(function() {
                document.location.replace("#/verify");
            }, 1000);
        };

        $scope.createMerchantID = function() {
            $scope.generatingMerch = true;
            var authData = new Object();
            var arr = window.location.pathname.split('/');
            console.log(authData.toString());
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Generating Merchant Id...";
            $http({
                method: "POST",
                url: path + "/generate/merchant_id",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                $timeout(function() {
                    $scope.saved_flag = false;
                    $scope.verify_flag = false;
                    $scope.main_object.disableGenMerchId = true;
                    $scope.main_object.instn_id = response.data.merch_id;
                    $scope.setAppNumWithValue($scope.main_object.instn_id);
                    console.log("timer ticked 3");
                    $scope.saveThisForm();
                    if (angular.isDefined($scope.Timer)) {
                        $interval.cancel($scope.Timer);
                    }
                    $scope.Timer = $interval(function() {
                        //Display the current time.
                        $scope.Message = "Timer Ticked. ";
                        $scope.saved_flag = false;
                        $scope.verify_flag = false;
                        console.log("timer ticked 4");
                        $scope.saveThisForm();
                    }, 60000);
                });
                $timeout(function() {
                    $scope.generatingMerch = false;
                    $scope.main_object.merchantAvailable = true;
                });
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 1000);
                $timeout(function() {
                    $scope.main_object.merchantAvailable = false;
                    $scope.generatingMerch = false;
                }, 2000);
            });
        };
        $scope.complete = function() {
            var authData = new Object();
            authData.merchantName = $scope.main_object.older_le_id.toUpperCase();
            authData.searchType = "I";
            var arr = window.location.pathname.split('/');
            console.log(authData.toString());
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching List...";
            $http({
                method: "POST",
                url: path + "/fetch/legal_entity",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
                $scope.loading = false;
                if (response.data.respCode == "0000") {
                    $timeout(function() {
                        $(".legal_entity_name").autocomplete({
                            source: response.data.id_and_name
                        });
                    });
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
            });

        };


        $scope.populateLegalEntityData = function() {
            var authData = new Object();
            $scope.main_object.older_le_id = $(".legal_entity_name").val();
            if ($scope.main_object.older_le_id.indexOf(',') == -1 && $scope.main_object.use_older_le == true) {
                console.log("inside pop");
                $scope.form_invalid = true;
                $scope.alertBoxError = "Select existing legal entity from search drop-down only.";
                $("#alertBox").modal("show");
                return;
            } else {
                authData.legal_entity_id = $scope.main_object.older_le_id.split(",")[0].toUpperCase();
            }
            var arr = window.location.pathname.split('/');
            console.log(authData.toString());
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching Data...";
            $http({
                method: "POST",
                url: path + "/lemt/fetch",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
                $scope.loading = false;
                if (response.data.resp_code == "7000") {
                    $scope.main_object.le__addr_line1 = response.data.legal_entity_data.regd_address1;
                    $scope.main_object.le_addr_line2 = response.data.legal_entity_data.regd_address2;
                    $scope.main_object.le_website = response.data.legal_entity_data.website;
                    $scope.main_object.le_country = response.data.legal_entity_data.regd_country;
                    $scope.main_object.le_state_val = response.data.legal_entity_data.regd_state;
                    $scope.main_object.le_city_val = response.data.legal_entity_data.regd_city;
                    $scope.main_object.le_pin = response.data.legal_entity_data.regd_pincode;
                    $scope.populateStoreData('le__addr_line1', 'store_locator');
                    $scope.populateStoreData('le_addr_line2', 'store_address');
                    $scope.populateStoreData('le_state_val', 'store_state');
                    $scope.populateStoreData('le_city_val', 'store_city');
                    $scope.populateStoreData('le_pin', 'store_pin');
                    $scope.le_id_fetched = response.data.legal_entity_data.legal_entity_id;
                } else {
                    $scope.form_invalid = true;
                    $scope.alertBoxError = response.data.resp_msg;
                    $("#alertBox").modal("show");
                    return;
                }
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
            });

        };


        $scope.fetchExistingMerchant = function() {
            var authData = Object.create(null);
            authData.created_for = $rootScope.merch_for_edit;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.hideLoaderInfo = false;
            $scope.loader_info = "Fetching Merchant Details...";
            $http({
                method: "POST",
                url: path + "/fetch/existing/merchant",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                var json = JSON.parse(response.data.main_object);
                var main_object = json.map;
                //console.log(JSON.stringify(main_object));
                $scope.db_tables = ["INMT", "LEMT", "MEMT", "MEST", "UAUT", "MOF", "IEMP", "MPT", "PG_MPT", "PG_IIT_SYN"];
                $scope.db_tables.forEach(function(elem) {
                    $scope[elem] = [];
                });
                if (main_object["MOF"].myArrayList != undefined && main_object["MOF"].myArrayList != null && main_object["MOF"].myArrayList.length > 0) {
                    $scope.duplicateFormErr = "Warning: " + main_object["MOF"].myArrayList[0].map.user_id + " is editing this merchant.\nDo you want to continue?";
                    $('#duplicateForm').modal({
                        backdrop: 'static',
                        keyboard: false
                    });
                }
                $scope.db_tables.forEach(function(elem) {
                    if (main_object[elem].myArrayList == undefined || main_object[elem].myArrayList == null || main_object[elem].myArrayList.length <= 0) {
                        return;
                    }
                    if (elem == 'UAUT' || elem == 'MEST' || elem == 'IEMP') {
                        for (var i in main_object[elem].myArrayList) {
                            $scope[elem].push(main_object[elem].myArrayList[i].map);
                        }
                    } else {
                        $scope[elem] = main_object[elem].myArrayList[0].map;
                    }


                    console.log(elem + "  \n" + JSON.stringify($scope[elem]));
                });
                $scope.disabled_stores_len = $scope["MEST"].length;
                if ($scope.MEMT.additional_detail1 == undefined || $scope.MEMT.additional_detail1 == "" || $scope.MEMT.additional_detail1 == null) {
                    $scope.add_info1 = "";
                } else {
                    $scope.add_info1 = JSON.parse($scope.MEMT.additional_detail1);
                }
                //  console.log("active from data:"+$scope.UAUT[0].active_from_date);
                try {
                    var x = {
                        "Users": (function() {
                            var arr = [];
                            $scope.UAUT.forEach(function(user) {
                                var role = $scope.getUserRole(user.roles);
                                var temp = {
                                    user_id: user.fmt_user_id,
                                    user_role: role
                                };
                                arr.push(temp);
                            });
                            return arr;
                        })(),
                        "entered_on": (function() {
                            if ($scope.MEMT.created_at == null || $scope.MEMT.created_at == undefined || $scope.MEMT.created_at == "") {
                                console.log("inside uaut ");
                                return $scope.UAUT[0].active_from_date;
                            } else {
                                console.log("inside memt ");
                                return $scope.MEMT.created_at;
                            }
                        })(),
                        "last_edited_at": new Date(),
                        "entered_by": $scope.MEMT.created_by == null ? "" : $scope.MEMT.created_by,
                        "instn_class": $scope.INMT.instn_class == null ? "" : $scope.INMT.instn_class,
                        "pg_instn_class": $scope.PG_MPT.instn_class == null ? "" : $scope.PG_MPT.instn_class,
                        //"use_older_le": $scope.LEMT.legal_entity_id == null ? true : false,
                        "disableGenMerchId": true,
                        "showVerifyButton": false,
                        "hideCheckAvail": false,
                        "merchantAvailable": true,
                        "claim_required": $scope.MEMT.pmt_claim_reqd == 'Y' ? true : false,
                        "emi_subvent": $scope.MEMT.emi_subvent == 'Y' ? true : false,
                        "split_payout": $scope.MEMT.split_payout_allowed == 'Y' ? true : false,
                        "auto_reverse": $scope.MEMT.auto_reverse == 'Y' ? true : false,
                        "accts_pay_wallet": $scope.MEMT.accts_payable_wallet == 'Y' ? true : false,
                        "apply_conv_fee": true,
                        "bc_gender_options": "Mr.",
                        "dir_gender_options": "Mr.",
                        "b_entity_type": $scope.INMT.type,
                        "dir_country": $scope.INMT.dir_1_res_country,
                        "le_country": $scope.INMT.regd_country,
                        "settlement_freq": $scope.MEMT.payout_freq_type,
                        "documentaion_status": $scope.MEMT.documentation_status,
                        "settlement_days": $scope.MEMT.payout_freq_day,
                        "settlement_term": $scope.MEMT.chrg_appl_mthd,
                        "settlement_type": $scope.MPT.payout_transfer_type,
                        "abn_pmt_inst_flag": (function() {
                            if (isEmpty($scope.MEMT.abn_pmt_inst)) {
                                return 'M';
                            } else {
                                return $scope.MEMT.abn_pmt_inst;
                            }
                        })(),
                        "seamless_allwd_flag": (function() {
                            if (isEmpty($scope.PG_IIT_SYN.seamless_allwd)) {
                                return false;
                            } else {
                                if ($scope.PG_IIT_SYN.seamless_allwd == 'Y') {
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        })(),
                        "channel_id": (function() {
                            var emp = $scope.MEMT.emp_id;
                            var dsa = $scope.MEMT.direct_sales_agent;
                            if ((emp == undefined || emp == "" || emp == null) && (dsa == undefined || dsa == "" || dsa == null)) {
                                return "EMPLOYEE";
                            } else if ((emp == undefined || emp == "" || emp == null)) {
                                return "DSA(DIRECT SALES AGENT)";
                            } else if ((dsa == undefined || dsa == "" || dsa == null)) {
                                return "EMPLOYEE";
                            } else {
                                return "EMPLOYEE";
                            }
                        })(),
                        "store_details": (function() {
                            var temp = [];
                            for (var i in $scope.MEST) {
                                console.log("::" + JSON.stringify($scope.MEST[i].store_pin));
                                temp.push({
                                    "store_id": $scope.MEST[i].store_id == 'null' ? "" : $scope.MEST[i].store_id,
                                    "store_name": $scope.MEST[i].store_name == 'null' ? "" : $scope.MEST[i].store_name,
                                    "store_address": $scope.MEST[i].store_addr_line1 == 'null' ? "" : $scope.MEST[i].store_addr_line1,
                                    "store_locator": $scope.MEST[i].store_addr_line2 == 'null' ? "" : $scope.MEST[i].store_addr_line2,
                                    "store_telephone": $scope.MEST[i].store_phone == 'null' ? "" : $scope.MEST[i].store_phone,
                                    "store_mobile": $scope.MEST[i].store_mobile == 'null' ? "" : $scope.MEST[i].store_mobile,
                                    "store_mobile2": "",
                                    "store_email": $scope.MEST[i].store_email == 'null' ? "" : $scope.MEST[i].store_email,
                                    "store_email2": "",
                                    "ec_merchant_email": "",
                                    "store_contact_name": $scope.MEST[i].store_contact_name == 'null' ? "" : $scope.MEST[i].store_contact_name,
                                    "store_country": $scope.MEST[i].store_country == 'null' ? "" : $scope.MEST[i].store_country,
                                    "store_state": $scope.MEST[i].store_state == 'null' ? "" : $scope.MEST[i].store_state,
                                    "store_city": $scope.MEST[i].store_city == 'null' ? "" : $scope.MEST[i].store_city,
                                    "store_pin": $scope.MEST[i].store_pin == 'null' ? "" : $scope.MEST[i].store_pin,
                                    "delight_program": ""
                                });
                            }
                            return temp;
                        })(),
                        "virtualAccount_details": (function() {
                            var temp = [];
                            for (var i in $scope.IEMP) {
                                //  console.log("iemp::"+JSON.stringify($scope.MEST[i].store_pin));
                                temp.push({
                                    "bank_id": $scope.IEMP[i].bank_id == null ? "" : $scope.IEMP[i].bank_id + '-' + $scope.IEMP[i].bank_acct_number,
                                    "event_id": $scope.IEMP[i].event_id == null ? "" : $scope.IEMP[i].event_id,
                                    "virtual_id": $scope.IEMP[i].virtual_id == null ? "" : $scope.IEMP[i].virtual_id,
                                    "virtual_string": $scope.IEMP[i].virtual_str == null ? "" : $scope.IEMP[i].virtual_str.substring($scope.IEMP[i].virtual_id.length, $scope.IEMP[i].virtual_str.length),
                                    "upd_flag": true
                                });
                            }
                            return temp;
                        })(),
                        "bank_names": {
                            "Name": (function() {
                                var tmp = $scope.MEMT.bank_branch_name;
                                if (tmp == undefined || tmp == "" || tmp == null) {} else
                                    return $scope.MEMT.bank_branch_name;
                            })()
                        },
                        "instn_id": $scope.MEMT.merchant_id,
                        "app_number": $scope.INMT.appl_num,
                        "older_le_id": $scope.MEMT.legal_entity + ", " + $scope.LEMT.name,
                        
                        "legal_entity_name": $scope.LEMT.name,
                        "trading_name": $scope.MEMT.name,
                        "merchant_class": $scope.MEMT.merchant_category_code,
                        "agg_merch_id": $scope.MEMT.merchant_aggregator,
                        "le__addr_line1": $scope.LEMT.regd_address1,
                        "le_addr_line2": $scope.LEMT.regd_address2,
                        "le_state_val": $scope.LEMT.regd_state,
                        "le_city_val": $scope.LEMT.regd_city,
                        "le_pin": $scope.LEMT.regd_pincode,
                        "le_website": $scope.LEMT.website,
                        "bc_first_name": $scope.INMT.business_contact_first_name,
                        "dir_first_name": $scope.INMT.dir_1_first_name,
                        "bc_last_name": $scope.INMT.business_contact_last_name,
                        "dir_last_name": $scope.INMT.dir_1_last_name,
                        "bc_mobile_number": $scope.INMT.business_contact_mobile,
                        "bc_mobile_number2": $scope.MEMT.business_contact_mobile2,
                        "dir_mobile_number": $scope.INMT.dir_1_mobile,
                        "dir_email": $scope.INMT.dir_1_email,
                        "dir_pan": $scope.INMT.dir_1_id_proof_no,
                        "bc_landline_number": $scope.INMT.business_contact_landline,
                        "bc_email": $scope.INMT.business_contact_email,
                        "bc_email2": $scope.MEMT.business_contact_email2,
                        "ec_email": $scope.MEMT.email_communication,
                        "dir_addr_1": $scope.INMT.dir_1_res_address1,
                        "dir_addr_2": $scope.INMT.dir_1_res_address2,
                        "dir_state_val": $scope.INMT.dir_1_res_state,
                        "dir_city_val": $scope.INMT.dir_1_res_city,
                        "dir_pin_code": $scope.INMT.dir_1_res_pincode,
                        "kyc_crn": $scope.INMT.creg_no,
                        "gst_no": $scope.INMT.gst_no,
                        "kyc_stn": $scope.INMT.st_no,
                        "kyc_tin": $scope.INMT.tin_bus_no,
                        "kyc_pan": $scope.INMT.pan_no,
                        "bd_ian": $scope.MEMT.account_no,
                        "bd_ifsc": $scope.MEMT.bank_ifsc_code,
                        "bd_ban": $scope.MEMT.account_name,
                        "offset": $scope.MEMT.payout_freq_offset.toString(),
                        "empl_id": $scope.MEMT.emp_id,
                        "report_email": $scope.MEMT.email_grp1,
                        //    "event_id": $scope.IEMP.event_id == null ? "" : $scope.IEMP.event_id,
                        //    "virtual_id": $scope.IEMP.virtual_id == null ? "" : $scope.IEMP.virtual_id,
                        //    "bank_id": $scope.IEMP.bank_id == null ? "" : $scope.IEMP.bank_id + '-' + $scope.IEMP.bank_acct_number,
                        //    "virtual_string": $scope.IEMP.virtual_str == null ? "" : $scope.IEMP.virtual_str.substring(5, $scope.IEMP.virtual_str.length),
                        "developer_detail1": $scope.add_info1[0],
                        "developer_detail2": $scope.add_info1[1],
                        "direct_sales_agent": $scope.MEMT.direct_sales_agent,
                        "relationship_manager": $scope.MEMT.relationship_manager,
                        "ownership": $scope.LEMT.ownership,
                        "monthly": $scope.MEMT.payout_freq_day == null ? "" : $scope.MEMT.payout_freq_day,
                        "fort_days": $scope.MEMT.payout_freq_day == null ? "" : $scope.MEMT.payout_freq_day
                    };
                    $timeout(function() {
                        $scope.main_object = x;
                        if (main_object.existing_legal_entity == 'Y') {
                            $scope.main_object.use_older_le = true;
                            $scope.le_id_fetched = $scope.main_object.older_le_id;
                        } else {
                            $scope.main_object.use_older_le = false;
                        }
                        $scope.main_object.action = "update";
                        console.log(JSON.stringify($scope.main_object));
                    });
                } catch (e) {
                    console.log(e.message);
                }
                if (angular.isDefined($scope.Timer)) {
                    $interval.cancel($scope.Timer);
                }
                if ($rootScope.onboard_context != "mer_view") {
                    $scope.Timer = $interval(function() {
                        //Display the current time.
                        $scope.Message = "Timer Ticked. ";
                        $scope.saved_flag = false;
                        $scope.verify_flag = false;
                        console.log("timer ticked 5");
                        $scope.saveThisForm();
                    }, 60000);
                }
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
            }, function myError(response) {
                $timeout(function() {
                    $scope.hideLoaderInfo = true;
                }, 500);
                console.log(JSON.stringify(response.data));
            });
        };
        $scope.getStoreArr = function(store_field) {
            var x = [];
            $scope.MEST.forEach(function(store) {
                console.log(store_field + "  " + store[store_field]);
                x.push(store[store_field] == undefined || store[store_field] == null || store[store_field] == "null" ? "" : store[store_field]);
            });
            return x.length > 0 ? x : null;
        };
        $scope.merchant_category_code = $rootScope.get_merchant_category_code($('#mcc_code_value'));
        $rootScope.get_empIdNameData();
        $scope.merchant_class = [{
                id: '02',
                value: '02 Merchant'
            },
            {
                id: '03',
                value: '03 School'
            },
            {
                id: '04',
                value: '04 Aggregator'
            },
            {
                id: '05',
                value: '05 Acc. Payable Mer.'
            },
            {
                id: '07',
                value: '07 Tender'
            },
			{
			    id: '13',
			    value: '13 Seller'
			},
			{
			    id: '15',
			    value: '15 Buyer'
			}
        ];
        $scope.pg_merchant_class = [{
                id: '02',
                value: '02 Ecom'
            },
            {
                id: '03',
                value: '03 Education'
            },
            {
                id: '07',
                value: '07 Government'
            },
            {
                id: '10',
                value: '10 Crypto Asset'
            }
        ];
        $("#merchant_class").autocomplete({
            'source': $scope.merchant_class,
        });
    }]).directive('myEnter', function() {
        return function(scope, element, attrs) {
            element.bind("keydown keypress", function(event) {
                if (event.which === 13) {
                    scope.$apply(function() {
                        scope.$eval(attrs.myEnter);
                    });

                    event.preventDefault();
                }
            });
        };
    }).directive('setClassWhenAtTop', function($window) {
        var $win = angular.element($window); // wrap window object as jQuery object

        return {
            restrict: 'A',
            link: function(scope, element, attrs) {
                var topClass = attrs.setClassWhenAtTop, // get CSS class from directive's attribute value
                    offsetTop = element.offset().top; // get element's offset top relative to document

                $win.on('scroll', function(e) {
                    if ($win.scrollTop() >= offsetTop) {
                        element.addClass(topClass);
                    } else {
                        element.removeClass(topClass);
                    }
                });
            }
        };
    }).directive('uppercased', function() {
        return {
            require: 'ngModel',
            link: function(scope, element, attrs, modelCtrl) {
                modelCtrl.$parsers.push(function(input) {
                    return input ? input.toUpperCase() : "";
                });
                element.css("text-transform", "uppercase");
            }
        };
    });