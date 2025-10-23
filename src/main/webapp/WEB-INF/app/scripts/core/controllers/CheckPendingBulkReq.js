angular.module('theme.demos.CheckPendingBulkReq', ['datatables'])
    .controller('CheckPendingBulkReqController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
    	
        $scope.Pend_list = [];
        $scope.removeForm_data = removeForm_data;
        $scope.modifyForm_Data_modal = modifyForm_Data_modal;
        $scope.modifyForm_data = modifyForm_data;
        $scope.feeDataToBeModified = new Object();
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.projectName = path;
        $scope.fetched_std = "";
        $scope.fetched_sect = "";
        $scope.init = function() {
            fetchstdandsecs();
            
        };
        
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([/*{
                extend: 'csv',
                text: 'To Update',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5, 7, 6]
                },
				extension: '.csv'
            },*/{
                text: 'To Update',
                action: function (e, dt, node, config) {
                	if($scope.fetched_list){
                		$("#submitForm").click();
                	}
                }
            },
            {
                extend: 'csv'
            }
        ]).withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1).notVisible(),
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


        
        
        function modifyForm_Data_modal() {
        		$("#M_errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
        		if(!RegExCompare('[0-9]\w*(.?[0-9]\w*)?',$scope.feeDataToBeModified.fees)){
    				$("#M_errorBox").html("Invalid Fees").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
    				return false;
    			}else if($scope.feeDataToBeModified.fees<=0.0){
    				$("#M_errorBox").html("Fees cannot be less zero").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
    				return false;
    			}
		        $scope.update_data 			  			= Object.create(null);
		        $scope.update_data.ser_no     			= $scope.feeDataToBeModified.ser_no;
		        $scope.update_data.fees       			= $scope.feeDataToBeModified.fees;
				$scope.update_data.exp_date 			= document.getElementById("due_date").value;
	            if (checkForBlank($scope.update_data.exp_date) || $scope.update_data.exp_date.length < 10 || $scope.update_data.exp_date.length > 10) {
	                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select a proper due date</span>").removeClass("success-found  hidden").addClass("error-found ");
	                return;
	            }
	            if($scope.late_fee_appl){
					$scope.update_data.over_due_date 	= document.getElementById("over_due_date").value;
					$scope.update_data.late_Fee_Appl 	=  'Y';
		            if (checkForBlank($scope.update_data.over_due_date) || $scope.update_data.over_due_date.length < 10 || $scope.update_data.over_due_date.length > 10) {
		                $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select a proper over due date</span>").removeClass("success-found  hidden").addClass("error-found ");
		                return;
		            }
		            var due_date 		= new Date($('#due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
					var over_due_date   = new Date($('#over_due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
					console.log(due_date.getTime());
					console.log(over_due_date.getTime());
					if(due_date.getTime() > over_due_date.getTime()){
						   $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Over due date cannot be less than due date  </span>").removeClass("success-found  hidden").addClass("error-found ");
							return;
					}
	            }
	            if (checkForBlank($scope.update_data.fees)) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please a valid amount for " + remarks[e].fee + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                if ($scope.update_data.fees <= 0) {
                    $("#M_errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please a valid amount for " + remarks[e].fee + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
		        var arr=window.location.pathname.split('/');
			   	   var path='/'+arr[1];
			   	   $scope.M_loading = true;
			   	   $http({
			   	        method : "POST",
			   	        url : path+"/pendFeeData/update",
			   	        data : JSON.stringify($scope.update_data),
			   	        dataType: 'json'
			   	    }).then(function mySucces(response) {
						if(response.data.respCode == "7000") {
							$scope.Pend_list.splice($scope.modifyForm_data_index, 1);
								$scope.feeDataToBeModified.exp_date_str      = document.getElementById("due_date").value;
							if($scope.late_fee_appl){
								$scope.feeDataToBeModified.over_due_date_str = document.getElementById("over_due_date").value;
							}
					        $("#M_errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
					        $scope.Pend_list.splice($scope.modifyForm_data_index, 0,angular.copy($scope.feeDataToBeModified));
							$('#data_model_close').click();
						}else{
							$("#M_errorBox").html(response.data.respMsg).removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
						}
				            $scope.M_loading = false;
			   	    }, function myError(response) {
						$("#M_errorBox").html(" Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
			   	    	console.log(JSON.stringify(response));
				        $scope.M_loading = false;
			   	    });
        }

        function modifyForm_data(index) {
			console.log("cdvsv");
            $("#M_errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
            $scope.modifyForm_data_flag 					= true;
			$scope.late_fee_appl 							= false;
            $scope.modifyForm_data_index 					= index;
            $scope.feeDataToBeModified 						= angular.copy($scope.Pend_list[index]);
            $("#due_date").val($scope.feeDataToBeModified.exp_date_str);
			$("#over_due_date").val($scope.feeDataToBeModified.over_due_date_str);
			$(function() {
				$("#due_date").daterangepicker({
					singleDatePicker: true,
					showDropdowns: true,
					format: 'DD/MM/YYYY',
					minDate: new Date(),
				},
				function(start, end, label) {
					if($scope.late_Fee_Appl){
						var date = new Date(start.format('YYYY-MM-DD'));
						var over_due_date = new Date($('#over_due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
		                if(over_due_date < date){
								var minOverDueDate = date;
								minOverDueDate.setDate(minOverDueDate.getDate()+1);
								var overDueDateStr = $rootScope.formatDate(minOverDueDate, "dd/MM/yyyy");
								console.log("over_due_date11 "+overDueDateStr);	
								$('#over_due_date').val(overDueDateStr);
                		}
						var minOverDueDate = new Date();
						minOverDueDate.setDate(date.getDate()+1);
						$('#over_due_date').daterangepicker({
								singleDatePicker: true,
								showDropdowns: true,
								format: 'DD/MM/YYYY',
								minDate : minOverDueDate
							})
                	}
                	});
	          });
			 
			console.log($scope.feeDataToBeModified);
			if($scope.feeDataToBeModified.late_fee_appl_flag =="Y"){
				console.log($scope.feeDataToBeModified);
					$scope.late_fee_appl =true;
					$(function() {
						$('#over_due_date').daterangepicker({
								singleDatePicker: true,
								showDropdowns: true,
								format: 'DD/MM/YYYY',
								minDate: new Date($scope.feeDataToBeModified.exp_date)
							},
							function(start, end, label) {
							});
					});
			}
        }
        
        function removeForm_data(index) {
            $scope.removePendList = Object.create(null);
            if (index == "ALL") {
				$scope.removePendList.serNo = "";
                for (i in $scope.Pend_list) {
					if($scope.Pend_list[i].ser_no !=undefined){
						$scope.removePendList.serNo += $scope.Pend_list[i].ser_no + ",";
					}
                }
            } else {
                var ToBeremoved_list = angular.copy($scope.Pend_list[index]);
                $scope.removePendList.serNo = ToBeremoved_list.ser_no;
                $scope.removePendList.admNo = ToBeremoved_list.admission_no;
            }
			
			if($scope.removePendList.serNo == ""){
				return;
			}
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/remove/SchoolPBReq",
                data: JSON.stringify($scope.removePendList),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    if (index == "ALL") {
                        //$scope.fetchPendingReq();
                    	$scope.Pend_list = [];
                    } else {
                        $scope.Pend_list.splice(index, 1);
                    }
                    $("#errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                } else {
                    $("#errorBox").html(response.data.respMsg).removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        }

        $scope.fetchPendingReq = function() {
            $("#errorBox").html(" ");
            $scope.fetched_std = "";
            $scope.fetched_sect = "";
            $scope.fetched_list = false;
            $scope.Pend_list = [];
            $scope.PendingReqFetchSchool = Object.create(null);
            $scope.PendingReqFetchSchool.status = "N";
            $scope.PendingReqFetchSchool.standard = $scope.School_Standard;
            $scope.PendingReqFetchSchool.section = $scope.School_Section;;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/fetch/SBulkRequests",
                data: JSON.stringify($scope.PendingReqFetchSchool),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response.data));
                if (response.data.respCode == "7000") {
                    //$scope.Pend_list= response.data.pend_list;
                    var student_data = response.data.pend_list;
                    for (var i = 0; i < student_data.length; i++) {
                        var str_date = student_data[i].exp_date.split("-");
                        student_data[i].exp_date_str = str_date[2] + "/" + str_date[1] + "/" + str_date[0];
                        if(student_data[i].hasOwnProperty("late_fee_appl_flag")){
	                        if( student_data[i].late_fee_appl_flag == 'Y'){
								student_data[i].late_Fee_appl 		= "True";
		                        var over_due_date 					= student_data[i].over_due_date.split("-");
		                        student_data[i].over_due_date_str 	= over_due_date[2] + "/" + over_due_date[1] + "/" + over_due_date[0];
	                        }else{
								student_data[i].late_Fee_appl 		= "False";
	                        	student_data[i].over_due_date_str 	= "N/A";
	                        }
                        }else{
							student_data[i].late_Fee_appl 			= "False";
                        	student_data[i].over_due_date_str 		= "N/A";
                        }
						for (var e in $scope.all_Fee_types) {
							if (student_data[i].fee_type == $scope.all_Fee_types[e].fee) {
								student_data[i].fee_type_str 		= $scope.all_Fee_types[e].fee_desc;
								break;
							}
						}
                      }
                    $scope.fetched_std = $scope.School_Standard;
                    $scope.fetched_sect = $scope.School_Section;
                    $scope.fetched_list = true;
                    $scope.Pend_list = student_data;
                    $("#errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                } else {
                    $("#errorBox").html(response.data.respMsg).removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
                }
                $scope.loading = false;
            }, function myError(response) {
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
                console.log(JSON.stringify(response));
                $scope.loading = false;
            });
        };

        function fetchstdandsecs() {
            var authData = new Object();
            authData.merchantId = $cookies['xmerch_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.user_id = $cookies['xuser_id'];
            authData.device_type = "7";
            authData.token = $cookies['xtoken'];
            authData.columns_needed = "Standard|Section|Fee_types";
            console.log(JSON.stringify(authData));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/fetchFrom/SchoolParams",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.respCode == "7000") {
                    console.log(JSON.stringify(response.data));
                    var json_returned = Object.create(null);
                    $timeout(function() {
                        console.log("values " + response.data.valuesInString);
                        json_returned = JSON.parse(response.data.valuesInString);
                        var std_json = Object.create(null);
                        std_json = JSON.parse(json_returned.Standard);
                        var sec_json = Object.create(null);
                        sec_json = JSON.parse(json_returned.Section);
						 var Fee_types_json = Object.create(null);
                        Fee_types_json = JSON.parse(json_returned.Fee_types);
                        console.log(Fee_types_json);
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
                            if (sec_json[i].value == sec_json[i].desc) {
                                sec_json_obj.sect_desc = sec_json[i].desc;
                            } else {
                                sec_json_obj.sect_desc = sec_json[i].value + " - " + sec_json[i].desc;
                            }

                            $scope.all_sections.push(angular.copy(sec_json_obj));
                        }
						for (var i in Fee_types_json) {
                            var Fee_types_json_obj = new Object();
                            Fee_types_json_obj.fee = Fee_types_json[i].value;
                            Fee_types_json_obj.fee_desc = Fee_types_json[i].desc;
                            $scope.all_Fee_types.push(angular.copy(Fee_types_json_obj));
                        };
						$scope.fetchPendingReq();
                    });
                    //console.log("result"+response.data.response_code);
                    //$("#errorBox").html("").removeClass("error-found fa-warning").addClass("hidden");
                } else {
                    $("#errorBox").html(response.data.respMsg).removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
                }
            }, function myError(response) {
                $("#errorBox").html(" Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
                console.log(JSON.stringify(response));
            });
        }
        function checkForBlank(val) {
            if (val == "" || val == null || val == undefined) {
                return true;
            }
            return false;
        }
        function RegExCompare(reg,text){
			var regex = new RegExp(reg);
			return regex.test(text);
        }
    }]);