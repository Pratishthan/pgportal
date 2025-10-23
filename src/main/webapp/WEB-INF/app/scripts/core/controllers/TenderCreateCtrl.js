angular.module('theme.demos.TenderCreateCtrl', ['datatables'])
    .controller('TenderCreateCtrl', ['$scope', '$compile', '$theme', '$http', '$route','$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $compile, $theme, $http, $route,$cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {
		$.getJSON("assets/json/tender_source.json", function(source_of_funds){
			$timeout(function(){
				$scope.source_of_funds = source_of_funds;
				console.log(JSON.stringify($scope.source_of_funds));
			});
		});
		$scope.clear = function(name) {
			$('input[name='+name+']').val('');
			if(name == 'C'){
				$scope.fee_amount = 0;
			}
		};
		$scope.reloadCtrlr = function(){
			$("#errorBox").html(" ");
			$route.reload();
		};
		$scope.init = function(){
			$scope.new_tender = true;
			$scope.start_date_hour = 0;
			$scope.start_date_minute = 0;
			$scope.end_date_hour = 0;
			$scope.end_date_minute = 0;
			//$('#start_date').val($.datepicker.formatDate("yy-mm-dd", new Date()));
			
			$("#start_date").datepicker({dateFormat:'yy-mm-dd', minDate: 0}).datepicker("setDate", new Date());
			$( "#end_date" ).datepicker({dateFormat:'yy-mm-dd', minDate: 0}).datepicker("setDate", new Date());
			//$('#end_date').val($.datepicker.formatDate("yy-mm-dd", new Date()));
			$scope.show_fee_table = false;
			$("#errorBox1").hide();
			$scope.fee_list = [];
		};
		var fee_code_inc = "";
		$scope.add_new_fee = function(){
			$scope.fee_amount = 0.00;
			$scope.fee_name = "";
			$("#errorBox2").html("");
		}
		$scope.crete_this_fee = function(){
			$("#errorBox2").html("");
			if($scope.fee_type == undefined || $scope.fee_type == null){
				$("#errorBox2").html(get_formatted_data("Please select fee type from dropdown.",MESSAGE,'',FAILURE));
				return;
			}
			if($scope.fee_name == undefined || $scope.fee_name == null ||$scope.fee_name == ""){
				$("#errorBox2").html(get_formatted_data("Please enter fee name",MESSAGE,'',FAILURE));
				return;
			}
			var obj = Object.create(null);
			console.log($scope.fee_type)
			obj.type = $scope.fee_type.type;
			obj.name = $scope.fee_name;
			obj.amount = $scope.fee_amount.toString();
			$scope.fee_list.push(obj);
			$("#FEE").click();
			$scope.show_fee_table = true;
			console.log(JSON.stringify($scope.fee_list));
		}
		$scope.getDescription = function(fee_type){
			for(var i=0;i<$scope.source_of_funds.length;i++){
				if(fee_type == $scope.source_of_funds[i].type){
					return $scope.source_of_funds[i].name;
				}
			}
		}
		$('#timepicker1').timepicker({
			minuteStep: 1,
	        showInputs: false,
	        disableFocus: true,
			defaultTime:"00:00 AM"
		});
		$('#timepicker2').timepicker({
			minuteStep: 1,
	        showInputs: false,
	        disableFocus: true,
			defaultTime:"23:55 AM"
		});
		$("#time_clicked1").on('click', function () {
			$(".bootstrap-timepicker-widget table a").css("background-color", "rgb(193,193,193)");
		});
		$("#time_clicked2").on('click', function () {
			$(".bootstrap-timepicker-widget table a").css("background-color", "rgb(193,193,193)");
		})
		function formatDate(date) {
		  var hours = date.getHours();
		  var minutes = date.getMinutes();
		  hours = hours < 10 ? '0'+hours : hours;
		  minutes = minutes < 10 ? '0'+minutes : minutes;
		  return hours+":"+minutes+":00";
		}
		$scope.create_template = function(){
			$("#errorBox1").show().html("");
			var obj_to_sent 	= Object.create(null);
			$scope.submitted 	= true;
			if($scope.fee_list.length == undefined || $scope.fee_list.length == null || $scope.fee_list.length == 0){
				$("#errorBox1").html(get_formatted_data("Please create at least one fee.",MESSAGE,'',FAILURE));
				return;
			}
			if($scope.tender.tender_id.$viewValue == undefined||$scope.tender.tender_id.$viewValue==null||$scope.tender.tender_id.$viewValue==""){
				$("#errorBox1").html(get_formatted_data("Please enter tender id .",MESSAGE,'',FAILURE));
				return;
			}
			if($scope.tender.tender_name.$viewValue == undefined||$scope.tender.tender_name.$viewValue==null||$scope.tender.tender_name.$viewValue==""){
				$("#errorBox1").html(get_formatted_data("Please enter tender name .",MESSAGE,'',FAILURE));
				return;
			}
			if($scope.tender.tender_description.$viewValue == undefined||$scope.tender.tender_description.$viewValue==null||$scope.tender.tender_description.$viewValue==""){
				$("#errorBox1").html(get_formatted_data("Please enter tender description .",MESSAGE,'',FAILURE));
				return;
			}
			if($("#start_date").val() == ""){
				$scope.tender.start_date_invalid = true;
				return;
			}else{
				$scope.tender.start_date_invalid = false;
			}
			if($("#end_date").val() == ""){
				$scope.tender.end_date_invalid = true;
				return;
			}else{
				$scope.tender.end_date_invalid = false;
			}
			var start_date  = new Date($("#start_date").val()+" "+$("#timepicker1").val());
			var end_date  	= new Date($("#end_date").val()+" "+$("#timepicker2").val());
			console.log("Start Date"+start_date);
			console.log("End Date"+end_date);
			console.log("Start Date"+start_date.getTime());
			console.log("End Date"+end_date.getTime());
			if(end_date.getTime() - start_date.getTime() < 0){
				$("#errorBox1").html(get_formatted_data("End date cannot be after start date.",MESSAGE,'',FAILURE));
				return;
			}
			obj_to_sent.tender_id 		= $scope.tender.tender_id.$viewValue;
			obj_to_sent.name 			= $scope.tender.tender_name.$viewValue;
			obj_to_sent.description 	= $scope.tender.tender_description.$viewValue;
			obj_to_sent.start_date 		= $.datepicker.formatDate('yy-mm-dd', new Date(start_date))+" "+formatDate(start_date);
			obj_to_sent.end_date 		= $.datepicker.formatDate('yy-mm-dd', new Date(end_date))+" "+formatDate(end_date);
			console.log("Fee Details"+JSON.stringify($scope.fee_list));
			obj_to_sent.fee 			= JSON.stringify($scope.fee_list);
			obj_to_sent.token 			= $cookies['token'];
			obj_to_sent.user_id 		= $cookies['xuser_id'];
			obj_to_sent.instn_id 		= $cookies['xinstn_id'];
			obj_to_sent.fmt_user_id		= $cookies['xfmt_user_id'];
			console.log(obj_to_sent);
			$scope.loading 				= true;
			console.log(JSON.stringify(obj_to_sent));
			   $scope.loading = true;
			   $http({
					method : "POST",
					url : '/'+window.location.pathname.split('/')[1]+"/create/tender",
					data : JSON.stringify(obj_to_sent),
					dataType: 'json'
				}).then(function mySucces(response) {
					$scope.loading = false;
					console.log(JSON.stringify(response));
					if(response.data.resp_code == "7000"){
							$scope.new_tender = false;
							$( "#errorBox1").html("<i class='fa fa-check'></i>"+" Tender Creation successful").removeClass("hidden error-found").addClass("success-found");
					}
					else{
						$( "#errorBox1").html("<i class='fa fa-exclamation-circle'></i>"+ " "+response.data.resp_msg).removeClass("hidden success-found").addClass("error-found");
					}
				},function mySucces(response){
					$scope.loading = false;
					console.log(JSON.stringify(response));
					$( "#errorBox1").html("<span><i class='fa fa-exclamation-circle'></i>Internal Server Error !!!</span>").removeClass("hidden success-found").addClass("error-found");
				});
		};
}]);