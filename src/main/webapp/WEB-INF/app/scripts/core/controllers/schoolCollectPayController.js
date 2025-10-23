angular.module('theme.demos.school_collect_pay', ['datatables'])
    .controller('SchoolCollectPayController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
        $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', false).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2)
        ];
        var authData = new Object();
        $("#errorBox").html(" ").removeClass("success-found").removeClass("error-found");
        $scope.loading = false;
        $scope.payable = false;
        $scope.submitDisabled = false;
        $scope.paymentRequested = false;
        $scope.submitted = false;
        $scope.skipThis = false;
        $scope.navigateToPG = false;
        $scope.isSaving = false;
        $scope.fetched_stduent_data = "";
        console.log($scope.skipThis);
        var date = new Date();
        var subStatusMap = {
            "I": "Pending",
            "C": "Completed",
            "P": "Partial Pay",
            "X": "Cancelled",
            "R": "Reversed",
            "E": "Reversal",
            "F": "Failed",
            "N": "Pending Confirmation",
            "J": "Rejected",
            "D": "Expired"
        };
        $scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };
        $scope.reloadCtrlr = function() {
            //$("#errorBox").html(" ");
            $route.reload();
        };
        $scope.init = function() {
            $scope.temp_fees = [];
            $scope.pay_req = {
                reference: "",
                invoice_amt: "",
                mobNum: "",
                agMobNum: "",
                feeList: "",
                store_name: "",
                store_addr: "",
                emailId: ""
            };
            $scope.late_Fee_Appl  =false;
            fetchstdandsecs();
            $timeout(function() {
                date.setDate(date.getDate() + 1);
                var DueDateStr = $rootScope.formatDate(date, "dd/MM/yyyy");
                console.log("due_date11 " + DueDateStr);
                $('#due_date').val(DueDateStr);
                console.log("due_date1111 " + $('#due_date').val());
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
    	                    if (checkValueNull(over_due_date)){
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
            }, 100);
        };
        Date.prototype.julianDate = function() {
            var j = parseInt((this.getTime() - new Date('Dec 30,' + (this.getFullYear() - 1) + ' 23:00:00').getTime()) / 86400000).toString(),
                i = 3 - j.length;
            while (i-- > 0) j = 0 + j;
            return j;
        };


        function fetchstdandsecs() {
            var authData = new Object();
            authData.merchantId = $cookies['xmerch_id'];
            authData.instn_id = $cookies['xinstn_id'];
            authData.fmt_user_id = $cookies['xfmt_user_id'];
            authData.user_id = $cookies['xuser_id'];
            authData.device_type = "7";
            authData.token = $cookies['xtoken'];
            authData.columns_needed = "Fee_types|Fee_temps";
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
                        var fee_types_json = Object.create(null);
                        fee_types_json = JSON.parse(json_returned.Fee_types);
                        var Fee_temps_json = Object.create(null);
                        Fee_temps_json = JSON.parse(json_returned.Fee_temps);
                        console.log(fee_types_json);
                        $scope.all_Fee_types = [];
                        for (var i in fee_types_json) {
                            var fee_types_obj = new Object();
                            fee_types_obj.fee = fee_types_json[i].value;
                            fee_types_obj.fee_desc = fee_types_json[i].desc;
                            if (fee_types_json[i].hasOwnProperty("fee_amt")) {
                                fee_types_obj.fee_amt = fee_types_json[i].fee_amt;
                            } else {
                                fee_types_obj.fee_amt = "";
                            }
                            if (fee_types_json[i].hasOwnProperty("fee_temp")) {
                                fee_types_obj.fee_temp = fee_types_json[i].fee_temp;
                            } else {
                                fee_types_obj.fee_temp = "N";
                            }
                            if (fee_types_json[i].hasOwnProperty("disc")) {
                                if (fee_types_json[i].disc == "Y") {
                                    fee_types_obj.disc_flag = true;
                                } else {
                                    fee_types_obj.disc_flag = false;
                                }
                            } else {
                                fee_types_obj.disc_flag = false;

                            }
                            $scope.all_Fee_types.push(angular.copy(fee_types_obj));
                        }
                        for (var j in Fee_temps_json) {
                            var fee_types_obj = new Object();
                            fee_types_obj.fee = Fee_temps_json[j].value;
                            fee_types_obj.fee_desc = Fee_temps_json[j].desc;
                            fee_types_obj.fee_temps = Fee_temps_json[j].fee_temps;
                            fee_types_obj.fee_temp = Fee_temps_json[j].fee_temp;
                            fee_types_obj.fee_amt = Fee_temps_json[j].fee_amt;
                            if(Fee_temps_json[j].hasOwnProperty("late_Fee_appl_flag")){
                            	if(Fee_temps_json[j].late_Fee_appl_flag == 'Y'){
                            		fee_types_obj.late_Fee_appl = true;
                            	}else{
                            		fee_types_obj.late_Fee_appl = false;
                            	}
                            }else {
                            	fee_types_obj.late_Fee_appl = false;
                            }
                            if(fee_types_obj.late_Fee_appl){
                            	fee_types_obj.late_Fee_Outer_Limit = Fee_temps_json[j].late_Fee_Outer_Limit;
                            }
                            $scope.all_Fee_types.push(angular.copy(fee_types_obj));
                        };
                    });
                    $timeout(function() {
                        $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                    });
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
        }

        $scope.continueRequest = function() {
            console.log("asdfsd");
            $scope.skipThis = true;
            if ($scope.navigateToPG) {
                $scope.submit('paynow');
            } else {
                $scope.submit('');
            }
        };
        $scope.submit = function(flag) {
            $("#errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            if ($scope.payForm.$invalid) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Please check entered values!").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            var feeList = $scope.temp_fees;
            var amount = 0;
            var note = "|";
            for (e in feeList) {
                if (checkValueNull(feeList[e].fee)) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Please select a valid fee type for " + e + "</span>").removeClass("success-found  hidden").addClass("error-found ");
                    return;
                }
                if (checkValueNull(feeList[e].fee_amt)) {
                    feeList[e].fee_amt = 0;
                }
                if (RegExCompare('[^0-9.]', feeList[e].fee_amt) && !feeList[e].disc_flag) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + "<span style='font-weight:500;font-size:1.4em'>" + feeList[e].fee_desc).removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                } else if (RegExCompare('[^\-0-9.]', feeList[e].fee_amt) && feeList[e].disc_flag) {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + "Invalid Amount for " + feeList[e].fee_desc).removeClass("success-found  hidden").addClass("error-found ");
                    return false;
                }
                amount += feeList[e].fee_amt;
                note += feeList[e].fee + "|";
            }
            console.log(feeList[e].fee_amt);
            if (amount <= 0.0) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Total sum cannot be 0 or less than 0 </span>").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            var payee_details = new Object();
            payee_details.addressType = "M";
            payee_details.address = $cookies['xinstn_id'];
            payee_details.amt = amount;
            payee_details.addnlInfo = "";

            var payer_details = new Object();
            payer_details.mobileNo = $("#g_mobNum").val();
            payer_details.amt = amount;
            payer_details.instnId = "FP";
            payer_details.email = $("#g_emailId").val();
            payer_details.consumerId = $scope.fetched_stduent_data.admission_No;
            authData.msgType = "O";
            authData.origDeviceType = "7";
            authData.acquiringDevice = "7";
            authData.date = $rootScope.formatDate(date, "MMdd");
            authData.time = $rootScope.formatDate(date, "HHmmss");
            authData.stan = "" + (Math.floor(Math.random() * 900000) + 100000);
            authData.fmtUserId = $cookies['xfmt_user_id'];
            authData.instnId = $cookies['xinstn_id'];
            authData.token = $cookies['xtoken'];
            authData.userId = $cookies['xuser_id'];
            authData.total = amount;
            authData.invoiceAmt = amount;
            authData.reference = $scope.pay_req.reference;
            authData.note = note;
            authData.feeList = feeList;
            authData.payeeList = [payee_details];
            authData.payerList = [payer_details];

            var upto_date = new Date($('#due_date').data('daterangepicker').startDate.format('YYYY-MM-DD'));
            upto_date.setHours(23, 59, 59);
            authData.invoiceUptoDate = $rootScope.formatDate(upto_date, "yyyy-MM-dd HH:mm:ss");
            authData.storeId = $("#myStore").val();
            authData.lateFeeAppl	= "N";
            if ($("#myStore").val() == "default" || $("#myStore").val() == null) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " <span style='font-weight:500;font-size:1.4em'>Please select valid school from top-right corner drop-down</span>").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            if($scope.late_Fee_Appl){
            	var overDueDate = $("#over_due_date").val();
	            if (checkValueNull(overDueDate) || overDueDate.length != 10 ) {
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
	            authData.lateFeeAppl		= "Y";
	            over_due_date.setHours(23, 59, 59);
	            authData.overDueDate  = $rootScope.formatDate(over_due_date, "yyyy-MM-dd HH:mm:ss");
            }
            if ($scope.fetched_stduent_data == "") {
                var addnl_info = Object.create(null);
                addnl_info.store_name = $('#myStore :selected').text();
                addnl_info.store_id = $("#myStore").val();
                addnl_info.std = "N/A";
                addnl_info.G_name = "N/A";
                addnl_info.sect = "N/A";
                addnl_info.YOA = "N/A";
                if ($("#std_name").val() != "" && $("#std_name").val() != null && $("#std_name").val() != undefined) {
                    addnl_info.name = $("#std_name").val();
                } else {
                    addnl_info.name = "N/A";
                }
                if ($("#Adm_no").val() != "" && $("#Adm_no").val() != null && $("#Adm_no").val() != undefined) {
                    addnl_info.Adm_no = $("#Adm_no").val();
                } else {
                    addnl_info.Adm_no = "N/A";
                }
                addnl_info.search = addnl_info.Adm_no + "-" + addnl_info.std + "-" + addnl_info.sect + "-" + authData.note;
                authData.addnlInfo = JSON.stringify(addnl_info);
            } else {
                var addnl_info = Object.create(null);
                addnl_info.store_name = $('#myStore :selected').text();
                addnl_info.store_id = $("#myStore").val();
                addnl_info.std = $scope.fetched_stduent_data.standard;
                addnl_info.G_name = $scope.fetched_stduent_data.guardian1_name;
                addnl_info.sect = $scope.fetched_stduent_data.section;
                addnl_info.name = $("#std_name").val(); //$scope.fetched_stduent_data.name;
                addnl_info.Adm_no = $scope.fetched_stduent_data.admission_No;
                addnl_info.YOA = $scope.fetched_stduent_data.year_of_admission;
                addnl_info.search = addnl_info.Adm_no + "-" + addnl_info.std + "-" + addnl_info.sect + "-" + authData.note;
                authData.addnlInfo = JSON.stringify(addnl_info);
            }
            console.log(JSON.stringify(authData));
            if (authData.total == "") {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Invoice amount can not be empty!").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log($scope.skipThis);
            if (($scope.skipThis == false) && ((payer_details.mobileNo == "" && payer_details.email == "") || (payer_details.email == null && payer_details.mobileNo == null))) {
                /*$("#errorBox").html(" Please enter either a mobile no or email address.").removeClass("success-found  hidden").addClass("error-found ");*/
                $("#modalBtn").click();
                return;
            }
            $scope.submitted = true;
            $scope.amount = amount;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading = true;
            $http({
                method: "POST",
                url: path + "/school/collect/payment",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySucces(response) {
                console.log(JSON.stringify(response));
                if (response.data.responseCode == "9000") {
                    $rootScope.paymentReference = response.data.paymentReference;
                    $rootScope.invoiceAmount = $scope.pay_req.invoice_amt;
                    $rootScope.invoiceId = $scope.pay_req.reference;
                    $rootScope.mobileNo = $scope.pay_req.mobNum;
                    $("#errorBox").html("<i class='fa fa-rocket'></i>" + " Payment request successful<br>Ref no: " +
                        " <span style='font-weight:500;font-size:1.4em'>" +
                        response.data.paymentReference +
                        "</span><br>Short code:  <span style='font-weight:500;font-size:1.4em'>" +
                        response.data.shortPaymentReference).removeClass("error-found  hidden").addClass("success-found ");
                    $timeout(function() {
                        $scope.paymentRequested = true;
                    });
                    if (flag == "paynow") {
                        //$("#openIframe").click();
                        $scope.tempFunction();
                        $scope.loading = false;
                        $scope.payable = true;
                        $scope.submitDisabled = true;
                        return;
                    }
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.responseMsg).removeClass("success-found  hidden").addClass("error-found ");;
                    $timeout(function() {
                        $scope.submitDisabled = false;
                    });
                }
                $timeout(function() {
                    $scope.loading = false;
                    $scope.payable = false;
                });
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");;
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                    $scope.payable = true;
                    $scope.submitDisabled = false;
                });
            });
        };
        $scope.savePaymentContext = function() {

        };

        $scope.fetchStudentData = function() {
            if ($("#Adm_no").val() != "" && $("#Adm_no").val().replace(/\s+/g, '') != "") {
                var authData = new Object();
                authData.instn_id = $cookies['xinstn_id'];
                authData.user_id = $cookies['xuser_id'];
                authData.fmt_user_id = $cookies['xfmt_user_id'];
                authData.device_id = "7";
                authData.device_type = "7";
                authData.token = $cookies['xtoken'];
                authData.admission_no = $("#Adm_no").val();
                console.log(JSON.stringify(authData));
                $("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.loading = true;
                $http({
                    method: "POST",
                    url: path + "/fetch/schoolData",
                    data: JSON.stringify(authData),
                    dataType: 'json'
                }).then(function mySucces(response) {
                    console.log(JSON.stringify(response));
                    if (response.data.respCode == "7000") {
                        $scope.fetched_stduent_data = response.data.student_data[0];
                        $("#g_mobNum").val($scope.fetched_stduent_data.guardian1_Phone_No);
                        $("#g_emailId").val($scope.fetched_stduent_data.guardian1_Email);
                        var g_email = "";
                        if($scope.fetched_stduent_data.guardian1_Email !=null && $scope.fetched_stduent_data.guardian1_Email != ""){
              							g_email =  $scope.fetched_stduent_data.guardian1_Email;                 
                        }
                        if($scope.fetched_stduent_data.guardian2_Email !=null && $scope.fetched_stduent_data.guardian2_Email != ""){
                        	if(g_email==""){
                        		g_email =  $scope.fetched_stduent_data.guardian2_Email;
                        	}else{
                        		g_email += ","+ $scope.fetched_stduent_data.guardian2_Email;
                        	}
                        }
                        if(g_email.length < 128){
                        	$("#g_emailId").val(g_email);
                        }
                        $("#std_name").val($scope.fetched_stduent_data.name);
                    } else {
                        $scope.fetched_stduent_data = "";
                        $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
                        $("#g_mobNum").val("");
                        $("#g_emailId").val("");
                        $("#std_name").val("");
                    }

                    $timeout(function() {
                        $scope.loading = false;
                    });
                }, function myError(response) {
                    $scope.fetched_stduent_data = "";
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                    console.log(JSON.stringify(response));
                    $timeout(function() {
                        $scope.loading = false;
                    });
                });
            }
        }

        $scope.enquiryPayment = function() {
            $scope.enquireStatus = "";
            var enqData = Object.create(null);
            enqData.userId = $cookies['xuser_id'];
            enqData.instnId = $cookies['xinstn_id'];
            enqData.token = $cookies['xtoken'];
            enqData.paymentReference = $rootScope.paymentReference;
            enqData.invoiceAmt = $scope.amount;
            enqData.invoiceId = $rootScope.invoiceId;
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.loading1 = true;
            $http({
                method: "POST",
                url: path + "/payment/inquiry",
                data: JSON.stringify(enqData),
                dataType: 'json'
            }).then(function mySucces(response) {
                $(".form-group input").prop('disabled', true);
                $("#invoiceEnable").prop('disabled', false);
                $("#checkStatus").prop('disabled', false);
                //$scope.submitDisabled = false;
                $scope.paymentRequested = true;
                $scope.payable = true;
                console.log(JSON.stringify(response));
                if (response.data.respCode == "0000") {
                    $timeout(function() {
                        $scope.enquireStatus = get_formatted_data(response.data.status, DESCRIPTION, FUNC_GET_STATUS_MAP);
                    });
                } else {
                    $timeout(function() {
                        $scope.enquireStatus = response.data.respMsg;
                    });
                }
                $timeout(function() {
                    $scope.loading1 = false;
                });
            }, function myError(response) {
                $scope.enquireStatus = "Internal Server Error!";
                console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading1 = false;
                });
            });
        };
        $scope.payNow = function() {
            /*if($scope.paymentRequested) {
            	
            }*/
            $scope.skipThis = false;
            $scope.navigateToPG = true;
            $scope.submit("paynow");
        };
        $scope.windowclosed = function() {
            $timeout(function() {
                $scope.isSaving = false;
                $scope.enquiryPayment();
            });
        };
        $scope.tempFunction = function() {
            $scope.navigateToPG = false;
            $scope.isSaving = true;
            $timeout(function() {
                $scope.payable = true;
            });
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            var src = path + "/pay/" + $rootScope.paymentReference + "?payment_types=|CC|DC|";
            console.log("arr0= " + arr[0] + "   arr1= " + arr[1] + "  arr2= " + arr[2]);
            var my_window = window.open(arr[0] + "/" + arr[1] + "/pay/" + $rootScope.paymentReference + "?payment_types=", 'Payment Window', "width=1366,height=768");
            console.log(1);
            var pollTimer = window.setInterval(function() {
                console.log(2);
                if (my_window.closed !== false) { // !== is required for compatibility with Opera
                    window.clearInterval(pollTimer);
                    console.log(3);
                    $scope.windowclosed();
                }
            }, 1000);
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
                            for (p in $scope.all_Fee_types[e].fee_temps) {
                                var sub_fee = $scope.all_Fee_types[e].fee_temps[p];
                                if (sub_fee.hasOwnProperty("disc")) {
                                    if (sub_fee.disc == "Y") {
                                        $scope.all_Fee_types[e].fee_temps[p].disc_flag = true;
                                    } else {
                                        $scope.all_Fee_types[e].fee_temps[p].disc_flag = false;
                                    }
                                } else {
                                    $scope.all_Fee_types[e].fee_temps[p].disc_flag = false;
                                }
                                $scope.temp_fees.push($scope.all_Fee_types[e].fee_temps[p]);
                                if($scope.all_Fee_types[e].hasOwnProperty("late_Fee_appl")){
    	                            if($scope.all_Fee_types[e].late_Fee_appl){
    	                            	$scope.late_Fee_Appl = true;
    	                            	$scope.overDueRange = $scope.all_Fee_types[e].late_Fee_Outer_Limit;
    									console.log(parseInt($scope.overDueRange));
    									var due_date = document.getElementById("due_date").value;
    									console.log(due_date);
    	                            	if (!checkValueNull(due_date)){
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
                            }
                        } else {
                            $scope.temp_fees = [];
                            var temp_fee = new Object();
                            temp_fee.fee = $scope.all_Fee_types[e].fee;
                            temp_fee.fee_desc = $scope.all_Fee_types[e].fee_desc;
                            temp_fee.fee_amt = $scope.all_Fee_types[e].fee_amt;
                            temp_fee.disc = $scope.all_Fee_types[e].disc;
                            $scope.temp_fees.push(angular.copy(temp_fee));
                        }
                    }
                }
            }
        }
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
        function checkValueNull(val) {
            if (val == null || val == undefined||val == "") {
                return true;
            }
            return false;
        }

        function RegExCompare(reg, text) {
            var regex = new RegExp(reg);
            return regex.test(text);
        }

    }]);