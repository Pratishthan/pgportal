angular.module('theme.demos.TenderAwardCtrl', ['datatables'])
    .controller('TenderAwardCtrl', ['$scope', '$compile', '$theme', '$http', '$route','$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $compile, $theme, $http, $route,$cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {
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
			$scope.fetchAwardedTenders();
		};
		 $scope.fetchAwardedTenders = function(){
           var fetchClosedTenders 			= Object.create(null);
           fetchClosedTenders.instn_id 		= $cookies['xinstn_id'];
		   fetchClosedTenders.purpose  		= 'Z';
           $scope.tenders					= [];
  	   	   var arr=window.location.pathname.split('/');
  	   	   var path='/'+arr[1];
  	   	   $scope.loading = true;
  	   	   $http({
  	   	        method : "POST",
  	   	        url : path+"/enquire/tender",
  	   	        data : JSON.stringify(fetchClosedTenders),
  	   	        dataType: 'json'
  	   	    }).then(function mySucces(response) {
  	   	        if(response.data.resp_code == "7000") {
					$scope.tenders_list = response.data.tender_list;
  					if(response.data.tender_list.length >0){
  						for(var i=0;i<response.data.tender_list.length;i++){
  							$scope.tenders.push(response.data.tender_list[i].tender_id);	
  						}
						$("#tender_id").autocomplete({
							source: $scope.tenders
						});
  					}else{
						$("#errorBox").html(get_formatted_data("No closed Tenders", MESSAGE, '', FAILURE)).removeClass("hidden");
					}
  				}else{
  					$("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
  				}
  		        $scope.loading = false;
  	   	    }, function myError(response) {
  				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
  	   	    	console.log(JSON.stringify(response));
  	   	    });
        }
		$scope.tender_selected  = function(){
			$rootScope.tabletoolsAll.rows().remove().draw();
			$("#errorBox").addClass("hidden");
			var tender_id = $("#tender_id").val()
			console.log("Tender ID = "+tender_id);
			if(tender_id == undefined || tender_id == null){
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Please Enter Tender ID!").removeClass("success-found  hidden").addClass("error-found ");
				return;
			}
			var i;
			for(i=0;i<$scope.tenders_list.length;i++){
				if($scope.tenders_list[i].tender_id == tender_id){
					break;
				}
			}
			if(i == $scope.tenders_list.length){
				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Please Enter Valid Awarded Tender ID!").removeClass("success-found  hidden").addClass("error-found ");
				return;
			}else{
					console.log("Selected Tender"+JSON.stringify($scope.tenders_list[i]));
					var adnl_info = JSON.parse($scope.tenders_list[i].adnl_info);
					var bidder_id_list = adnl_info.bidder_id_list;
					console.log(bidder_id_list);
					for(var i=0;i<bidder_id_list.length;i++){
						$rootScope.tabletoolsAll.row.add(['',
							get_formatted_data($scope.tenders_list[i].tender_id),
							get_formatted_data($scope.tenders_list[i].name),
							get_formatted_data($.datepicker.formatDate('dd/mm/yy', new Date($scope.tenders_list[i].award_date))+" "+formatDate($scope.tenders_list[i].award_date)),
							get_formatted_data(bidder_id_list[i].name),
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
			}
		};
	function formatDate(date) {
		  date =  new Date(date);
		  var hours = date.getHours();
		  var minutes = date.getMinutes();
		  hours = hours < 10 ? '0'+hours : hours;
		  minutes = minutes < 10 ? '0'+minutes : minutes;
		  return hours+":"+minutes+":00";
	}
}]);
