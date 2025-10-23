angular
.module('theme.demos.messageCtrl', [])
.controller('messageCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout','$window','$location','$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout,$window,$locaton,$compile) {
	$scope.init = function(){
	$scope.form_types = [
							{"FormId":"14","FormTitle":"Contact Form"},
							{"FormId":"1","FormTitle":"RSForm! Pro example"},
							{"FormId":"2","FormTitle":"RSForm! Pro Multipage example"},
							{"FormId":"15","FormTitle":"Partners-Talk to us form"},
							{"FormId":"16","FormTitle":"Partners-Get started with fonepaisa form"},
							{"FormId":"17","FormTitle":"Career appy form"},
							{"FormId":"18","FormTitle":"B2C - Getting Started"},
							{"FormId":"19","FormTitle":"B2C Landing- form"},
							{"FormId":"20","FormTitle":"Resources form"}
						];
	$scope.loading = false;
	$rootScope.bindDataTable($("#tabletoolsAll"));
	$rootScope.tabletoolsAll.order( [ 0, 'desc' ] ).draw();
	};
	$scope.fetch_forms = function(){
		$scope.obj_to_send = Object.create(null);
		$scope.obj_to_send.merchant_id			= $cookies['xinstn_id'];
		$scope.obj_to_send.user_id				= $cookies['user_id'];
		$scope.obj_to_send.fmt_user_id			= $cookies['xfmt_user_id'];
		$scope.obj_to_send.file_path			= "/ext/formType.php";
		var arr = window.location.pathname.split('/');
	    var path ='/'+arr[1];
	    $scope.loading = true;
		$http({
				method : "POST",
				url : path+"/feedback/messages",
				data : JSON.stringify($scope.obj_to_send),
				dataType: 'json'
			}).then(function mySucces(response){
				$scope.fetch_messages();
				console.log("Success"+response.data);
				$scope.loading = false;
				var forms = JSON.parse(response.data.response_data);
				$scope.form_types = [];
				for(var i = 0;i<forms.length;i++){
					if(forms[i].FormId != "1" && forms[i].FormId != "2"){
						$scope.form_types.push(forms[i]);
						}
					}
				},function myError(response){
				$scope.loading = false;
				$("#errorBox").html("<i class='fa fa-error'><i>"+"<span style='color:red;'>Internal Server Error !!!").removeClass("hidden").addClass("success-found");
				console.log("Failure"+response.data);
			});
	};
	$scope.fetch_forms();
	 $scope.fetch_messages = function(){
		 $("#errorBox").html("").removeClass("success-found").addClass("hidden");
		$scope.table_show = false;
		$rootScope.tabletoolsAll.rows().remove().draw();
		$scope.obj_to_send = Object.create(null);
		$scope.obj_to_send.merchant_id			= $cookies['xinstn_id'];
		$scope.obj_to_send.user_id				= $cookies['user_id'];
		$scope.obj_to_send.fmt_user_id			= $cookies['xfmt_user_id'];
		$scope.obj_to_send.parameter			= "?form_id="+$("#form_type").prop('value');
		$scope.obj_to_send.from_date			=$("#date_range").html().split("to")[0].trim()+" 00:00:00";
		$scope.obj_to_send.to_date				=$("#date_range").html().split("to")[1].trim()+" 23:59:59";
		$scope.obj_to_send.file_path			= "/ext/fetchData.php";
		console.log($scope.obj_to_send);
		$scope.loading = true;
		var arr = window.location.pathname.split('/');
	    var path ='/'+arr[1];
		 $http({
		 method : "POST",
		 url : path+"/feedback/messages",
		 data : JSON.stringify($scope.obj_to_send),
	   	 dataType: 'json'
		 }).then(function mySucces(response){
			$scope.loading = false;
			console.log("Success"+response.data);
			$scope.all_messages = JSON.parse(response.data.response_data);
			$scope.messages = $scope.all_messages[$("#form_type").prop('value')];
			if($scope.messages == null){
				$("#errorBox").html("<i class='fa fa-check'><i>"+"<span style='color:green;'>No messages found for applied criteria !!!").removeClass("hidden").addClass("success-found");
				console.log("Hello");
			}else{
				$scope.update_messages();
			}
		 },function myError(response){
			 $("#errorBox").html("<i class='fa fa-error'><i>"+"<span style='color:red;'>Internal Server Error !!!").removeClass("hidden").addClass("success-found");
			 console.log("Failure"+response.data);
		 });
	 };
	 $scope.update_headers = function(){
		 for(var i = 0;i<13;i++){
			 $rootScope.tabletoolsAll.column(1).visible(true);
			 $("#head"+i).addClass("noExport");
		 }
	 };
	 $scope.fetch_headers = function(){
		for(var i =0;i<$scope.messages.length;i++){
			var obj = $scope.messages[i];
			for(var j in obj){
				 $headers.push(j);
				 console.log(j);
			}
			if($headers.length > 1){
				var j=0;
				for(j=0;j<$headers.length;j++){
					$("#head"+j).html($headers[j]).removeClass("noExport");
				}
				//j--;
				for(;j<13;j++){
					$headers.push("");
					$rootScope.tabletoolsAll.column(j).visible(false);
				}
				break;
			}
	}
};
	 $scope.update_messages = function(){
		 $headers = [];
		 $scope.fetch_headers();
		 for(var i =0;i<$scope.messages.length;i++){
			 var obj = $scope.messages[i];
			 $rootScope.tabletoolsAll.row.add([get_formatted_data(obj[$headers[0]]),
                            get_formatted_data(obj[$headers[1]],DATE),
							get_formatted_data(obj[$headers[2]]),
							get_formatted_data(obj[$headers[3]],NOWRAP),
							get_formatted_data(obj[$headers[4]],NOWRAP),
                            get_formatted_data(obj[$headers[5]]),
							get_formatted_data(obj[$headers[6]]),
							get_formatted_data(obj[$headers[7]]),
							get_formatted_data(obj[$headers[8]]),
                            get_formatted_data(obj[$headers[9]]),
							get_formatted_data(obj[$headers[10]]),
							get_formatted_data(obj[$headers[11]]),
							get_formatted_data(obj[$headers[11]]),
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
			$scope.table_show = true;
			};
			  $(function() {

    function cb(start, end) {
        $('#reportrange span').html(start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD'));
    }
    cb(moment().subtract(0, 'days'), moment());

    $('#reportrange').daterangepicker({
        ranges: {
           'Today': [moment(), moment()],
           'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
           'Last 7 Days': [moment().subtract(6, 'days'), moment()],
           'Last 30 Days': [moment().subtract(29, 'days'), moment()],
           'This Month': [moment().startOf('month'), moment().endOf('month')],
           'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
        }
    }, cb);
});
}]); 