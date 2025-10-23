angular.module('theme.demos.TenderVerifyCtrl', ['datatables'])
    .controller('TenderVerifyCtrl', ['$scope', '$compile', '$theme', '$http', '$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $compile, $theme, $http, $cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {
		$scope.init = function(){
			var obj_to_sent 	= Object.create(null);
			obj_to_sent.status			= "N";
			obj_to_sent.token 			= $cookies['token'];
			obj_to_sent.user_id 		= $cookies['xuser_id'];
			obj_to_sent.instn_id 		= $cookies['xinstn_id'];
			obj_to_sent.fmt_user_id		= $cookies['xfmt_user_id'];
			obj_to_sent.purpose			= "V";
			console.log(obj_to_sent);
			console.log(JSON.stringify(obj_to_sent));
			$scope.loading = true;
			$http({
				method : "POST",
				url : '/'+window.location.pathname.split('/')[1]+"/enquire/tender",
				data : JSON.stringify(obj_to_sent),
				dataType: 'json'
			}).then(function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				if(response.data.resp_code == "7000"){
					$scope.tender_list	= [];
					for(var i = 0;i<response.data.tender_list.length;i++){
						response.data.tender_list[i].start_date = $.datepicker.formatDate('dd-mm-yy', new Date(response.data.tender_list[i].start_date))+" "+formatDate(response.data.tender_list[i].start_date);
						response.data.tender_list[i].end_date 	= $.datepicker.formatDate('dd-mm-yy', new Date(response.data.tender_list[i].end_date))+" "+formatDate(response.data.tender_list[i].end_date);
						console.log("FEE"+response.data.tender_list[i].fees);
						response.data.tender_list[i].fees = JSON.parse(response.data.tender_list[i].fees);
						console.log("ROW"+i+" "+response.data.tender_list[i]);
						$scope.tender_list.push(response.data.tender_list[i]);
					}
				}
				else{
					$( "#errorBox1").html("<i class='fa fa-exclamation-circle'></i>"+ " "+response.data.resp_msg).removeClass("hidden success-found").addClass("error-found");
				}
			},function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				$( "#errorBox1").html("<span><i class='fa fa-exclamation-circle'></i>Internal Server Error !!!</span>").removeClass("hidden success-found").addClass("error-found");
			});
		};
		$scope.getDescription = function(fee_type){
			for(var i=0;i<$scope.source_of_funds.length;i++){
				if(fee_type == $scope.source_of_funds[i].type){
					return $scope.source_of_funds[i].name;
				}
			}
		}
		$.getJSON("assets/json/tender_source.json", function(source_of_funds){
			$timeout(function(){
				$scope.source_of_funds = source_of_funds;
				console.log(JSON.stringify($scope.source_of_funds));
			});
		});
		$scope.tender_list = [];
		$scope.SearchTender = function(tender_id){
			if(tender_id == undefined || tender_id==null){
				$scope.tender_selected = false;
				return;
			}
			for(var i=0;i<$scope.tender_list.length;i++){
				if($scope.tender_list[i].tender_id == tender_id){
					$scope.tender = $scope.tender_list[i];
					$scope.tender_selected = true;
					break;
				}
			}
		}
		function formatDate(date) {
		  date = new Date(date);
		  var hours = date.getHours();
		  var minutes = date.getMinutes();
		  hours = hours < 10 ? '0'+hours : hours;
		  minutes = minutes < 10 ? '0'+minutes : minutes;
		  return hours+":"+minutes+":00";
		}
		$scope.verify_template = function(tender){
			console.log(tender);
			var obj_to_sent 			= Object.create(null);
			obj_to_sent.tender_id 		= tender.tender_id;
			obj_to_sent.token 			= $cookies['token'];
			obj_to_sent.user_id 		= $cookies['xuser_id'];
			obj_to_sent.instn_id 		= $cookies['xinstn_id'];
			obj_to_sent.fmt_user_id		= $cookies['xfmt_user_id'];
			obj_to_sent.status 			= "V";
			console.log(obj_to_sent);
			$scope.loading 				= true;
			console.log(JSON.stringify(obj_to_sent));
			$scope.loading = true;
			$http({
				method : "POST",
				url : '/'+window.location.pathname.split('/')[1]+"/modify/tender",
				data : JSON.stringify(obj_to_sent),
				dataType: 'json'
			}).then(function mySucces(response){
				$scope.loading = false;
				console.log(JSON.stringify(response));
				if(response.data.resp_code == "7000"){
					$( "#errorBox1").html("<i class='fa fa-check'></i>"+" Tender Verification successful").removeClass("hidden error-found").addClass("success-found");
					$scope.temp_tender_list = $scope.tender_list;
					$scope.tender_list = [];
					for(var i=0;i<$scope.temp_tender_list.length;i++){
						if($scope.temp_tender_list[i].tender_id == tender.tender_id){
							console.log("This tender popped from tender list successfully");
						}else{
							$scope.tender_list.push($scope.temp_tender_list[i]);
						}
					}
					$scope.temp_tender_list = [];
					
				}
				else{
					$( "#errorBox1").html("<i class='fa fa-exclamation-circle'></i>"+ " "+response.data.resp_msg).removeClass("hidden success-found").addClass("error-found");
				}
			},function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				$( "#errorBox1").html("<span><i class='fa fa-exclamation-circle'></i>Internal Server Error !!!</span>").removeClass("hidden success-found").addClass("error-found");
			});
		};
    }]);
