angular.module('theme.demos.TenderCloseCtrl', ['datatables'])
    .controller('TenderCloseCtrl', ['$scope', '$compile', '$theme', '$http', '$route','$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $compile, $theme, $http, $route,$cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {
		$.getJSON("assets/json/tender_source.json", function(source_of_funds){
			$timeout(function(){
				$scope.source_of_funds = source_of_funds;
				console.log(JSON.stringify($scope.source_of_funds));
			});
		});
		$scope.init = function(){
			$scope.tender_list	= [];
			$("#errorBox1").hide();
			$rootScope.bindDataTable($("#tabletoolsAll"));
			var obj_to_sent 	= Object.create(null);
			obj_to_sent.status			= "R";
			obj_to_sent.token 			= $cookies['token'];
			obj_to_sent.user_id 		= $cookies['xuser_id'];
			obj_to_sent.instn_id 		= $cookies['xinstn_id'];
			obj_to_sent.fmt_user_id		= $cookies['xfmt_user_id'];
			obj_to_sent.purpose			= "C";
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
						$scope.tender_list.push(response.data.tender_list[i]);
						$rootScope.tabletoolsAll.row.add(['',
                            get_formatted_data($scope.tender_list[i].tender_id),
							get_formatted_data($scope.tender_list[i].name),
							get_formatted_data($.datepicker.formatDate('dd-mm-yy', new Date($scope.tender_list[i].start_date))+" "+formatDate($scope.tender_list[i].start_date)),
							get_formatted_data($.datepicker.formatDate('dd-mm-yy', new Date($scope.tender_list[i].end_date))+" "+formatDate($scope.tender_list[i].end_date)),
							'<input type="radio" name="CheckboxName" value="'+i+'" class="checkbox" />'
                        ]).draw();
					}
					$rootScope.tabletoolsAll.on('order.dt search.dt', function() {
						$rootScope.tabletoolsAll.column(0, {
							search: 'applied',
							order: 'applied'
						}).nodes().each(function(cell, i) {
						cell.innerHTML = i + 1;
						});
					}).draw();
					if(response.data.tender_list.length == 0){
						$( "#errorBox1").html("<i class='fa fa-check'></i>"+ "All Tenders are verified").removeClass("hidden error-found ").addClass("success-found");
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
	$scope.closeTender = function(){
			$( "#errorBox12").html("");
			$scope.loading= false;
			var obj_to_sent 			= Object.create(null);
			if($("input[name='CheckboxName']:checked").val() == undefined){
				$("#errorBox12").html("<i class='fa fa-exclamation-circle'></i>"+ "Please select teneder.").removeClass("hidden success-found").addClass("error-found");
				return;
			}
			obj_to_sent.tender_id 		= $scope.tender_list[$("input[name='CheckboxName']:checked").val()].tender_id;
			obj_to_sent.token 			= $cookies['token'];
			obj_to_sent.user_id 		= $cookies['xuser_id'];
			obj_to_sent.instn_id 		= $cookies['xinstn_id'];
			obj_to_sent.fmt_user_id		= $cookies['xfmt_user_id'];
			obj_to_sent.status 			= "C";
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
						$( "#errorBox12").html("<i class='fa fa-check'></i>"+" Tender has been closed").removeClass("hidden error-found").addClass("success-found");
				}
				else{
					$("#errorBox12").html("<i class='fa fa-exclamation-circle'></i>"+ " "+response.data.resp_msg).removeClass("hidden success-found").addClass("error-found");
				}
			},function mySucces(response) {
				$scope.loading = false;
				console.log(JSON.stringify(response));
				$( "#errorBox2").html("<span><i class='fa fa-exclamation-circle'></i>Internal Server Error !!!</span>").removeClass("hidden success-found").addClass("error-found");
			});
	}
	function formatDate(date) {
		  date =  new Date(date);
		  var hours = date.getHours();
		  var minutes = date.getMinutes();
		  hours = hours < 10 ? '0'+hours : hours;
		  minutes = minutes < 10 ? '0'+minutes : minutes;
		  return hours+":"+minutes+":00";
	}
}]);
