angular.module('theme.demos.schoolbulkFeeGenerate', ['datatables'])
    .controller('schoolbulkFeeReqController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
        'use strict';
        $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2)
        ];
        var xhr;
        $scope.submitDisabled = true;
        $scope.processDisabled = true;
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.projectName = path;
        $scope.loading = false;
        $scope.merchId = $cookies['xmerch_id'];
        $scope.instnId = $cookies['xinstn_id'];
        $scope.userid_form = $cookies['xuser_id'];
        $scope.deviceid_form = $cookies['xdevice_id'];
        $scope.fmtuserid_form = $cookies['xfmt_user_id'];
        $scope.devicetype_form = "7";
        $scope.token_form = $cookies['xtoken'];
        $scope.feeRaised  = false;
        $scope.setFiles = function(element) {
            $scope.$apply(function($scope) {
                console.log('files:', element.files);
                // Turn the FileList object into an Array
                $scope.files = [];
                for (var i = 0; i < element.files.length; i++) {
                    $scope.files.push(element.files[i]);
                }
                $scope.progressVisible = false;
                $scope.submitDisabled = false;
            });
        };

        $scope.init = function() {
        	$scope.late_Fee_Appl = false;
            $scope.temp_fees = [];
            fetchstdandsecs();

        };
        $scope.reloadCtrlr = function() {
            //$("#errorBox").html(" ");
            $route.reload();
        };

        function fetchstdandsecs() {
            var authData = new Object();
            authData.merchantId = $cookies['xmerch_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.user_id = $cookies['xuser_id'];
            authData.device_type = "7";
            authData.token = $cookies['xtoken'];
            authData.columns_needed = "Standard|Section|Fee_types|Fee_temps";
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
                        var std_json = Object.create(null);
                        std_json = JSON.parse(json_returned.Standard);
                        var sec_json = Object.create(null);
                        sec_json = JSON.parse(json_returned.Section);
                        var fee_types = Object.create(null);
                        fee_types = JSON.parse(json_returned.Fee_types);
                        var Fee_temps_json = Object.create(null);
                        Fee_temps_json = JSON.parse(json_returned.Fee_temps);
                        $scope.all_standards = [];
                        $scope.all_sections = [];
                        $scope.all_Fee_types = [];
                        for (var i in std_json) {
                            var std_json_obj = new Object();
                            std_json_obj.std = std_json[i].value;
                            if (std_json[i].value == std_json[i].desc) {
                                std_json_obj.std_desc = std_json[i].desc;
                            } else {
                                std_json_obj.std_desc = std_json[i].value + " - " + std_json[i].desc;
                            }
                            $scope.all_standards.push(angular.copy(std_json_obj));
                        }
                        for (var i in sec_json) {
                            var sec_json_obj = new Object();
                            sec_json_obj.sect = sec_json[i].value;
                            sec_json_obj.sect_desc = sec_json[i].desc;
                            $scope.all_sections.push(angular.copy(sec_json_obj));
                        }
                        for (var i in fee_types) {
                            var fee_obj = new Object();
                            fee_obj.fee = fee_types[i].value;
                            fee_obj.fee_desc = fee_types[i].desc;
                            if (fee_types[i].hasOwnProperty("fee_amt")) {
                                fee_obj.fee_amt = fee_types[i].fee_amt;
                            } else {
                                fee_obj.fee_amt = "";
                            }
                            if (fee_types[i].hasOwnProperty("fee_temp")) {
                                fee_obj.fee_temp = fee_types[i].fee_temp;
                            } else {
                                fee_obj.fee_temp = "N";
                            }
							if(fee_types[i].hasOwnProperty("disc")){
								if(fee_types[i].disc =="Y"){
									fee_obj.disc_flag = true;
								}else{
									fee_obj.disc_flag = false;
								}
							}else{
								fee_obj.disc_flag = false;
								
							}
                            $scope.all_Fee_types.push(angular.copy(fee_obj));
                        }
                        for (var j in Fee_temps_json) {
                            var fee_obj = new Object();
                            fee_obj.fee = Fee_temps_json[j].value;
                            fee_obj.fee_desc = Fee_temps_json[j].desc;
                            fee_obj.fee_temps = Fee_temps_json[j].fee_temps;
                            fee_obj.fee_temp = Fee_temps_json[j].fee_temp;
                            fee_obj.fee_amt = Fee_temps_json[j].fee_amt;
                            if(Fee_temps_json[j].hasOwnProperty("late_Fee_appl_flag")){
                            	if(Fee_temps_json[j].late_Fee_appl_flag == 'Y'){
                            		fee_obj.late_Fee_appl = true;
                            	}else{
                            		fee_obj.late_Fee_appl = false;
                            	}
                            }else {
                            	fee_obj.late_Fee_appl = false;
                            }
                            if(fee_obj.late_Fee_appl){
                            	fee_obj.late_Fee_Outer_Limit = Fee_temps_json[j].late_Fee_Outer_Limit;
                            }
                            $scope.all_Fee_types.push(angular.copy(fee_obj));
                        };
                    });
                    //console.log("result"+response.data.response_code);
                    $timeout(function() {
                        $("#errorBox").html("").removeClass("error-found").addClass("hidden");
                    });
                } else {
                    $("#errorBox").html("<i class='fa error'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-error'></i>"+"Internal Server Error!").removeClass("success-found  hidden").addClass("error-found");
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        }


        $scope.GenerateFeeRecords = function() {
        	$("#errorBox").html("").removeClass("error-found").addClass("hidden");
            var authData 			= new Object();
            authData.instn_id 		= $cookies['xinstn_id'];
            authData.user_id 		= $cookies['xuser_id'];
            authData.fmt_user_id 	= $cookies['xfmt_user_id'];
            authData.device_id 		= "7";
            authData.device_type 	= "7";
            authData.token 			= $cookies['xtoken'];
            authData.school_Standard = $scope.School_Standard;
            authData.school_Section = $scope.School_Section;
            authData.store_id 		= $scope.myStore;
            authData.due_date 		= document.getElementById("due_date").value;
            if($scope.late_Fee_Appl){
            	authData.late_Fee_Appl =  'Y';
            	authData.over_due_date  =	$("#over_due_date").val();
				console.log($("#over_due_date").val());
            }else{
            	authData.late_Fee_Appl =  'N';
            }
			
            authData.merchID 		= $scope.merchId;
            authData.eventID 		= $scope.eventId;
            authData.feeList 		= $scope.fee_req;
            if (authData.school_Standard == null) {
                $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select valid standard</span>").removeClass("success-found hidden").addClass("error-found");
                return;
            }
            if (authData.feeList == null || authData.feeList == "") {
                $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please enter Fee type</span>").removeClass("success-found hidden").addClass("error-found");
                return;
            }
            if (checkForBlank(authData.due_date) || authData.due_date.length < 10 || authData.due_date.length > 10) {
                $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select a proper due date</span>").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            if($scope.late_Fee_Appl){
	            if (checkForBlank(authData.over_due_date) || authData.over_due_date.length != 10 ) {
	                $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select a proper over due date</span>").removeClass("success-found  hidden").addClass("error-found ");
	                return;
	            }
	            var due_date 		= new Date($('#due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
	            var over_due_date   = new Date($('#over_due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
				console.log(due_date.getTime());
				console.log(over_due_date.getTime());
	            if(due_date.getTime() > over_due_date.getTime()){
	            	   $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Over due date cannot be less than due date  </span>").removeClass("success-found  hidden").addClass("error-found ");
		                return;
	            }
            }
            var feeList = $scope.temp_fees;
			var amount = 0;
            for (var e in feeList) {
                if (checkForBlank(feeList[e].fee)) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please enter a valid fee type for " + e + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
				if (checkForBlank(feeList[e].fee_amt)) {
					feeList[e].fee_amt = 0 ;
                }
				if (RegExCompare('[^0-9.]', feeList[e].fee_amt) && !feeList[e].disc_flag) {
					$("#errorBox").html("<i class='fa fa-warning'></i><span style='font-weight:500;font-size:1.4em'>Invalid amount for " + feeList[e].fee_desc).removeClass("success-found  hidden").addClass("error-found ");
					return ;
				}else if(RegExCompare('[^\-0-9.]', feeList[e].fee_amt) && feeList[e].disc_flag) {
					$("#errorBox").html("<i class='fa fa-warning'></i>"+"Invalid Amount for " + feeList[e].fee_desc).removeClass("success-found  hidden").addClass("error-found ");
					return;
				}
				amount += feeList[e].fee_amt;
			}
			if(amount <= 0.0 ){
				   $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Total sum cannot be 0 or less than 0 </span>").removeClass("success-found  hidden").addClass("error-found ");
				   return ;
			}
			authData.fee_list = feeList;
            $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
			$scope.feeRaised		= true;
            $http({
                method: "POST",
                url: path + "/create/school_fees_list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                if (response.data.respCode == "7000") {
                    if (response.data.total_records > 0) {
						$scope.feeRaised		= false;
                        $("#errorBox").html("<i class='fa fa-check'></i>"+response.data.total_records + " fee requests has been created goto process multiple fee requests to raise them").removeClass("error-found  hidden").addClass("success-found ");
                    } else {
						//$scope.feeRaised		= false;
                        $("#errorBox").html("<i class='fa fa-check'></i>"+response.data.respMsg).removeClass("error-found  hidden").addClass("success-found ");
                    }
                } else {
					$scope.feeRaised		= false;
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
				$scope.feeRaised		= false;
                $("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        };
        $scope.genAndDownload = function() {
            if (checkForBlank($scope.fee_req)) {
                $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please enter Fee type</span>").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log("1");
            var feeList = $scope.temp_fees;
            for (var e in feeList) {
                if (checkForBlank(feeList[e].fee)) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please a valid fee type for " + e + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                if (checkForBlank(feeList[e].fee_amt)) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please a valid amount for " + feeList[e].fee_desc + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                if (feeList[e].fee_amt <= 0) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please a valid amount for " + feeList[e].fee_desc + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
            }
            $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
            $scope.fee_json = JSON.stringify(feeList);
            $timeout(function() {
                $("#dwnld").click()
            }, 10);
        };
        $scope.feeTypeChanged = function() {
        	$scope.late_Fee_Appl = false;
            var fee_type = $scope.fee_req;
            if (fee_type == null || fee_type == undefined || fee_type == "") {
                $scope.temp_fees = [];
                return;
            } else {
                for (var e in $scope.all_Fee_types) {
                    if (fee_type == $scope.all_Fee_types[e].fee) {
                        if ($scope.all_Fee_types[e].fee_temp == "Y") {
                            $scope.temp_fees = []; 
							for(var p in $scope.all_Fee_types[e].fee_temps){
								var sub_fee = $scope.all_Fee_types[e].fee_temps[p];
								if(sub_fee.hasOwnProperty("disc")){
									if(sub_fee.disc =="Y"){
										$scope.all_Fee_types[e].fee_temps[p].disc_flag = true;
									}else{
										$scope.all_Fee_types[e].fee_temps[p].disc_flag = false;
									}
								}else{
									$scope.all_Fee_types[e].fee_temps[p].disc_flag = false;
								}
								$scope.temp_fees.push($scope.all_Fee_types[e].fee_temps[p]);
							}
                            if($scope.all_Fee_types[e].hasOwnProperty("late_Fee_appl")){
	                            if($scope.all_Fee_types[e].late_Fee_appl){
	                            	$scope.late_Fee_Appl = true;
	                            	$scope.overDueRange = $scope.all_Fee_types[e].late_Fee_Outer_Limit;
									console.log(parseInt($scope.overDueRange));
									var due_date = document.getElementById("due_date").value;
									console.log(due_date);
	                            	if (!checkForBlank(due_date)){
	                            		var date = new Date($('#due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
										var overDueDate =  new Date();
										overDueDate.setDate(date.getDate()+parseInt($scope.overDueRange));
										var overDueDateStr = $rootScope.formatDate(overDueDate, "dd/MM/yyyy");
										$('#over_due_date').val(overDueDateStr);
										var minOverDueDate = new Date();
										minOverDueDate.setDate(date.getDate()+1)
										$('#over_due_date').daterangepicker({
											singleDatePicker: true,
											showDropdowns: true,
											format: 'DD/MM/YYYY',
											minDate : minOverDueDate
										});
	                            	}
	                            }
                        	}
                        } else {
                            $scope.temp_fees = [];
                            var temp_fee = new Object();
                            temp_fee.fee = $scope.all_Fee_types[e].fee;
                            temp_fee.fee_desc = $scope.all_Fee_types[e].fee_desc;
                            temp_fee.fee_amt = $scope.all_Fee_types[e].fee_amt;
							temp_fee.disc 			= $scope.all_Fee_types[e].disc;
                            $scope.temp_fees.push(angular.copy(temp_fee));
                        }
                    }
                }
            }
        };
        $(function() {
            $('#over_due_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    minDate: new Date()
                },
                function(start, end, label) {
                	
                });
        });
        $(function() {
            $('#due_date').daterangepicker({
                    singleDatePicker: true,
                    showDropdowns: true,
                    format: 'DD/MM/YYYY',
                    minDate: new Date()
                },
                function(start, end, label) {
                	if($scope.late_Fee_Appl){
						var over_due_date = document.getElementById("over_due_date").value;
						var date = new Date(start.format('YYYY-MM-DD'));
	                    if (checkForBlank(over_due_date)){
							var overDueDate =  new Date();
							overDueDate.setDate(date.getDate()+parseInt($scope.overDueRange));
							var overDueDateStr = $rootScope.formatDate(overDueDate, "dd/MM/yyyy");
							$('#over_due_date').val(overDueDateStr);
                		}else{
                			var overDueDate = new Date($('#over_due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
    		                if(overDueDate < date){
    							var minOverDueDate = date;
    							minOverDueDate.setDate(minOverDueDate.getDate()+1);
    							var overDueDateStr = $rootScope.formatDate(overDueDate, "dd/MM/yyyy");
    							console.log("over_due_date11 "+overDueDateStr);	
    							$('#over_due_date').val(overDueDateStr);
                    		}
                		}
						var minOverDueDate = new Date();
						minOverDueDate.setDate(date.getDate()+1)
						$('#over_due_date').daterangepicker({
								singleDatePicker: true,
								showDropdowns: true,
								format: 'DD/MM/YYYY',
								minDate : minOverDueDate
							})
                	}
                });
        });
        function checkForBlank(val) {
            if (val == null || val == undefined ||val == "") {
                return true;
            }
            return false;
        }
		function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }
    }]);
	