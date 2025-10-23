angular.module('theme.demos.viewStudentData', ['datatables', 'datatables.buttons'])
   .controller('viewStudentDataController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout,DTOptionsBuilder, DTColumnDefBuilder) {
	   'use strict';
	$scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([
            'csv',
            'print',
			'excel']).withPaginationType('full_numbers').withOption('order', []).withOption('responsive', true);
	$scope.dtColumnDefs = [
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
		DTColumnDefBuilder.newColumnDef(10).notSortable
    ];
	$scope.loading = false;
	$scope.eventId = "VSD";
	$scope.init = function(){
		   fetchstdandsecs();
	};
	$scope.clear = function(name) {
		$scope.stduentDataToBeModified[name] = "";
	};

		function fetchstdandsecs(){
			var authData = new Object();
			authData.merchantId                  = $cookies['xmerch_id'];
			authData.instn_id                    = $cookies['xinstn_id'];
			authData.fmt_user_id                   = $cookies['xfmt_user_id'];
			authData.user_id                     = $cookies['xuser_id'];
			authData.device_type                  = "7";
			authData.token                       = $cookies['xtoken'];
			authData.columns_needed              = "Standard|Section";		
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
	   	        		var std_json  = Object.create(null);
	   	        		std_json =  JSON.parse(json_returned.Standard);
						var sec_json  = Object.create(null);
						sec_json =  JSON.parse(json_returned.Section);
						$scope.all_standards=[];
						$scope.all_sections = [];
						for(var i in std_json ){
							var std_json_obj 	  = new Object();
							std_json_obj.std      = std_json[i].value;
							if(std_json[i].value==std_json[i].desc){
								std_json_obj.std_desc = std_json[i].desc;
							}else{
								std_json_obj.std_desc = std_json[i].value+" - "+std_json[i].desc;
							}

							$scope.all_standards.push(angular.copy(std_json_obj));
						}
						for(var i in sec_json ){
								var sec_json_obj 	  = new Object();
								sec_json_obj.sect      = sec_json[i].value;
								if(sec_json[i].value==sec_json[i].desc){
									sec_json_obj.sect_desc = sec_json[i].desc;
								}else{
									sec_json_obj.sect_desc = sec_json[i].value+" - "+sec_json[i].desc;
								}
		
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
	     }
		
		$scope.FetchSchoolData = function(){
			$scope.upld_data = [];
			var authData = new Object();
			authData.instn_id                     = $cookies['xinstn_id'];
			authData.user_id                      = $cookies['xuser_id'];
			authData.fmt_user_id                  = $cookies['xfmt_user_id'];
			authData.device_id                    = "7";
			authData.device_type                  = "7";
			authData.token                        = $cookies['xtoken'];
			authData.school_Standard              = $scope.School_Standard;
			authData.school_Section               = $scope.School_Section;
			authData.admission_no                 = $scope.admission_no;
			authData.store_id		              = $scope.myStore;
			authData.amount              		  = $scope.fees_amt;
			authData.merchID           		  	  = $scope.merchId;
			authData.eventID					  = $scope.eventId;
			console.log(JSON.stringify(authData));
			if(authData.school_Standard == null && authData.admission_no ==null) {
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" <span style='font-weight:500;font-size:1.4em'>Please select valid standard or enter a admission number</span>").removeClass("success-found  hidden").addClass("error-found ");
				return;
			}
			var post_url = "";
			post_url = "/fetch/schoolData";
			/*if(authData.school_Section == null) {
				$("#errorBox").html(" <span style='font-weight:500;font-size:1.4em'>Please select valid section</span>").removeClass("success-found  hidden").addClass("error-found ");
				return;
			}*/
			$("#errorBox").html("").removeClass("error-found ").addClass("success-found  hidden");
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
		    $scope.loading = true;
			$http({
	   	        method : "POST",
	   	        url : path+post_url,
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response));
	   	        if(response.data.respCode == "7000") {
	   	        	console.log(JSON.stringify(response.data));	
					$timeout(function(){
						var student_data = response.data.student_data;
						 for(var i=0;i<student_data.length;i++){
							   var str_date = student_data[i].student_Date_of_birth.split("-");
							   student_data[i].date_of_birth = str_date[2]+"/"+str_date[1]+"/"+str_date[0];
							   if(student_data[i].status_flg =="D"){
								   student_data[i].deleted_student =  true;  
							   }else{
								   student_data[i].deleted_student =  false;
							   }
						 }
						$scope.upld_data = student_data;
						$("#errorBox").html("").removeClass("error-found ").addClass("hidden");
					});
				}else{
					$scope.u_data = null;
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
		
		$scope.showGuardianDtls = function (adm_no) {
				for(var i=0;i<$scope.upld_data.length;i++){
					if($scope.upld_data[i].admission_No ==adm_no){
						$scope.student_data = $scope.upld_data[i].name;
						$scope.Guardian_details = [];
						$scope.Guardian_details[0]=Object.create(null);
						$scope.Guardian_details[0].guardian1_name = $scope.upld_data[i].guardian1_name;
						$scope.Guardian_details[0].guardian2_name = $scope.upld_data[i].guardian2_name;
						$scope.Guardian_details[0].guardian1_Phone_No = $scope.upld_data[i].guardian1_Phone_No;
						$scope.Guardian_details[0].guardian2_Phone_No = $scope.upld_data[i].guardian2_Phone_No;
						$scope.Guardian_details[0].guardian1_Email = $scope.upld_data[i].guardian1_Email;
						$scope.Guardian_details[0].guardian2_Email = $scope.upld_data[i].guardian2_Email;
						$("#Student_modal_btn").click();
						break;
					}
				}
		   
		};
		
		$scope.upld_data = [];
	    $scope.modifyForm_data = modifyForm_data;
		$scope.modifyForm_Data_modal = modifyForm_Data_modal;
		

	    function modifyForm_data(index) {
	    	$("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
			$scope.modifyForm_data_index = index;
			$scope.stduentDataToBeModified = Object.create(null);
			$scope.stduentDataToBeModified = angular.copy($scope.upld_data[index]);
			$("#due_date").daterangepicker({
				singleDatePicker: true,
				showDropdowns: true,
				format: 'DD/MM/YYYY',
				maxDate: new Date()
			},
			function(start, end, label) {
			});
	    }
	    function modifyForm_Data_modal() {
			$("#M_errorBox").html("");
			if(checkStudentData($scope.stduentDataToBeModified)){
		        $scope.update_data = Object.create(null);
		        $scope.update_data.student_data = [];
				$scope.update_data.student_data.push($scope.stduentDataToBeModified);
				$scope.update_data.new_flag  = "N";
		        var arr=window.location.pathname.split('/');
			   	   var path='/'+arr[1];
			   	   $scope.M_loading = true;
			   	   $http({
			   	        method : "POST",
			   	        url : path+"/update/studentData",
			   	        data : JSON.stringify($scope.update_data),
			   	        dataType: 'json'
			   	    }).then(function mySucces(response) {
						if(response.data.respCode == "7000") {
							$scope.upld_data.splice($scope.modifyForm_data_index, 1);
					        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
					        $scope.upld_data.splice($scope.modifyForm_data_index, 0,angular.copy($scope.stduentDataToBeModified));
							$('#data_model_close').click();
						}else{
							$("#M_errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
						}
				            $scope.M_loading = false;
			   	    }, function myError(response) {
						$("#M_errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
			   	    	console.log(JSON.stringify(response));
				        $scope.M_loading = false;
			   	    });
			}
	   }
	    function modifyForm_Data_modal() {
			$("#M_errorBox").html("");
			if(checkStudentData($scope.stduentDataToBeModified)){
		        $scope.update_data = Object.create(null);
		        $scope.update_data.student_data = [];
				$scope.update_data.student_data.push($scope.stduentDataToBeModified);
				$scope.update_data.new_flag  = "N";
		        var arr=window.location.pathname.split('/');
			   	   var path='/'+arr[1];
			   	   $scope.M_loading = true;
			   	   $http({
			   	        method : "POST",
			   	        url : path+"/update/studentData",
			   	        data : JSON.stringify($scope.update_data),
			   	        dataType: 'json'
			   	    }).then(function mySucces(response) {
						if(response.data.respCode == "7000") {
							$scope.upld_data.splice($scope.modifyForm_data_index, 1);
					        $("#M_errorBox").html("").removeClass("error-found ").addClass("hidden");
					        $scope.upld_data.splice($scope.modifyForm_data_index, 0,angular.copy($scope.stduentDataToBeModified));
							$('#data_model_close').click();
						}else{
							$("#M_errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
						}
				            $scope.M_loading = false;
			   	    }, function myError(response) {
						$("#M_errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
			   	    	console.log(JSON.stringify(response));
				        $scope.M_loading = false;
			   	    });
			}
	   }
	    
	    
		$scope.updateStudentStatus = function(index,status) {
			var stduentDataToBeModified 			 = Object.create(null);
			stduentDataToBeModified.admission_no     = $scope.upld_data[index].admission_No;
			stduentDataToBeModified.status     		 = status;
			 var arr=window.location.pathname.split('/');
		   	   var path='/'+arr[1];
		   	   $scope.loading = true;
		   	   $http({
		   	        method : "POST",
		   	        url : path+"/update/studentStatus",
		   	        data : JSON.stringify(stduentDataToBeModified),
		   	        dataType: 'json'
		   	    }).then(function mySucces(response) {
		            $scope.loading = false;
					if(response.data.respCode == "7000") {
						if($scope.upld_data[index].admission_No == response.data.admission_no){
							console.log("directly deleted");
							if(response.data.status == "D"){
								$scope.upld_data.splice(index, 1);
							}else{
								$scope.admission_no = response.data.admission_no;
								$scope.FetchSchoolData();
							}
						}else{
							console.log("search and delete");
							var index_fnd = null;
							for(var i=0;i<$scope.upld_data.length;i++){
								if($scope.upld_data[i].admission_No == response.data.admission_no){
									index_fnd = i;
									break;
								}
							}
							if(index!=null){
								if(response.data.status == "D"){
									$scope.upld_data.splice(index_fnd, 1);
								}else{
									$scope.admission_no = response.data.admission_no;
									$scope.FetchSchoolData();
								}
							}else{
								console.log("could not find to delete");
							}
						}
					}else{
						$("#errorBox").html("<i class='fa fa-warning'></i>"+response.data.respMsg).removeClass("success-found  hidden").addClass("error-found ");
					}
		   	    }, function myError(response) {
					$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
		   	    	console.log(JSON.stringify(response));
			        $scope.loading = false;
		   	    });
	    }

	 function checkStudentData(std_data){
		if(std_data.name == "" || std_data.name == null || std_data.name.trim() == ""||std_data.name.length>64){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Student name cannot be blank or greater than 64 chracters").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(RegExCompare('[^A-z. ]',std_data.name)){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Student name invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(std_data.date_of_birth == "" || std_data.date_of_birth == null || std_data.date_of_birth.trim() == "" ){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Date of birth cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(std_data.year_of_admission == "" || std_data.year_of_admission == null || std_data.year_of_admission.trim() == ""){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Year of admission cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(RegExCompare('[^0-9]',std_data.year_of_admission)||std_data.year_of_admission.length!=4){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Year of admission invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(std_data.standard == "" || std_data.standard == null || std_data.standard.trim() == ""){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Standard cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(std_data.section == "" || std_data.section == null || std_data.section.trim() == ""){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Section cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(std_data.guardian1_name == "" || std_data.guardian1_name == null || std_data.guardian1_name.trim() == ""){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 1 name cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(RegExCompare('[^A-z. ]',std_data.guardian1_name)||std_data.guardian1_name.length>64){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 1 name invalid").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(std_data.guardian1_Phone_No == "" || std_data.guardian1_Phone_No == null || std_data.guardian1_Phone_No.trim() == ""){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 1 Phone number cannot be blank or empty").removeClass("success-found  hidden").addClass("error-found ");
			return false;
		}else if(RegExCompare('[^0-9]',std_data.guardian1_Phone_No)||std_data.guardian1_Phone_No.length!=10){
			$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 1 Phone number invalid").removeClass("success-found  hidden").addClass("error-found");
			return false;
		}
		if(std_data.blood_group!=null  && std_data.blood_group != ""){
			console.log(std_data.blood_group.length);
			if(RegExCompare('[^A-z+]',std_data.blood_group)||std_data.blood_group.length>5){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"blood group invalid").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		if(std_data.roll_No != null  && std_data.roll_No != ""){
			if(RegExCompare('[^A-z0-9]',std_data.roll_No)||std_data.roll_No.length>10){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"roll number invalid").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}

		if(std_data.guardian1_Email != null && std_data.guardian1_Email != ""){
			if(!(RegExCompare('[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$',std_data.guardian1_Email))||std_data.guardian1_Email.length>64){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 1 email invalid").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		if( std_data.guardian2_name != null  && std_data.guardian2_name != ""){
			if(RegExCompare('[^A-z. ]',std_data.guardian2_name)||std_data.guardian2_name.length>64){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 2 name invalid").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		if(std_data.guardian2_Phone_No != null && std_data.guardian2_Phone_No != ""){
			if(RegExCompare('[^0-9]',std_data.guardian2_Phone_No)||std_data.guardian2_Phone_No.length!=10){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 2 Phone number invalid").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		
		if(std_data.guardian2_Email != null && std_data.guardian2_Email != ""){
			if(!(RegExCompare('[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$',std_data.guardian2_Email))||std_data.guardian2_Email.length>64){
				$("#M_errorBox").html("<i class='fa fa-warning'></i>"+"Guardian 2 email invalid").removeClass("success-found  hidden").addClass("error-found ");
				return false;
			}
		}
		return true;
   }
	function RegExCompare(reg,text){
		var regex = new RegExp(reg);
		return regex.test(text);
	}
}]);