angular.module('theme.demos.calCtrl', [])
    .controller('calCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$window', '$location', '$compile', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $window, $locaton, $compile) {
		var HOLIDAY 		= "rgb(235, 110, 0)";
		var WORKING_DAY 	= "rgb(255, 255, 255)";
        $scope.init = function(){
			$scope.month_map = {0:'Jan', 1:'Feb', 2:'Mar',3: 'Apr', 4:'May', 5:'Jun', 6:'Jul', 7:'Aug',8: 'Sep', 9:'Oct', 10:'Nov', 11:'Dec'};
			$.getJSON("assets/json/holiday_calendar_type.json", function(holiday_calenday_type) {
                $timeout(function() {
                    $scope.cal_type_list = holiday_calenday_type;
					$scope.cal_type = $scope.cal_type_list[0].name;
                });
            });
			$.getJSON("assets/json/holiday_entity.json", function(holiday_entity) {
                $timeout(function() {
                    $scope.entity_list = holiday_entity;
					$scope.entity_id = $scope.entity_list[0].name;
					var year = (new Date()).getFullYear();
					$scope.year = year;
					$scope.year_list = [];
					for(var i =0;i<=5;i++){
						$scope.year_list.push(year+i);
					}
					$scope.calander_selected("fonePaisa","Payout Calander",year,"F");
                });
            });
        };
		$scope.get_entity = function(entity_name){
			if($scope.entity_list == undefined || $scope.entity_list == null){
				return "FP";
			}
			var len = $scope.entity_list.length;
			for(var i=0;i<len;i++){
				if($scope.entity_list[i].name == entity_name){
					return $scope.entity_list[i].id;
				}
			}
			return "FP";
		};
		$scope.get_entity_type = function(cal_type_name){
			if($scope.cal_type_list == undefined || $scope.cal_type_list == null){
				return "PO";
			}
			var len = $scope.cal_type_list.length;
			for(var i=0;i<len;i++){
				if($scope.cal_type_list[i].name == cal_type_name){
					return $scope.cal_type_list[i].id;
				}
			}
			return "PO";
		};
		$scope.get_holiday_str = function(year){
			var holiday_str = "";
			var days_count = 0;
			for(var i=0;i<12;i++){
				var number_of_days = $scope.find_number_of_days_in_month(i,year);
				//console.log("number_of_days"+number_of_days);
				for(var j=0;j<number_of_days;j++){
					var day_id = days_count+j;
					if($("#day_id"+day_id).css("background-color") == HOLIDAY){
						holiday_str += 'H';
					}else{
						holiday_str += 'W';
					}
				}
				days_count += number_of_days;
				var pad_day = 31 - number_of_days;
				for(var j=0;j<pad_day;j++){
					holiday_str += 'H';
				}
			}
			return holiday_str;
		};
		$scope.toggle_button = function(){
			$scope.loading = !$scope.loading;
			$("#year").prop("disabled",!$("#year").prop("disabled"));
			$("#save").prop("disabled",!$("#save").prop("disabled"));
		};
		$scope.calander_selected = function(entity_id,cal_type,year,oper_type){
           var calander 			= Object.create(null);
           calander.instn_id 		= $cookies['xinstn_id'];
		   calander.entity_id 		= $scope.get_entity(entity_id);
		   calander.entity_type 	= $scope.get_entity_type(cal_type);
		   calander.year 			= year;
		   if(oper_type == "I"){
				calander.holiday_str = $scope.get_holiday_str(year);
				calander.remarks	 = $scope.remarks;
		   }else{
			   calander.remarks 	= "";
		   }
		   calander.operation_type 	= oper_type;
  	   	   var arr=window.location.pathname.split('/');
  	   	   var path='/'+arr[1];
		   $scope.toggle_button();
  	   	   $http({
  	   	        method : "POST",
  	   	        url : path+"/holiday/maintainance",
  	   	        data : JSON.stringify(calander),
  	   	        dataType: 'json'
  	   	    }).then(function onSucces(response){
				if(response.data.resp_code == "7144"){
					$scope.year_selected(year);
				}
  	   	        else if(response.data.resp_code == "7000"){
						if(response.data.operation_type == "I"){
							$("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', SUCCESS)).removeClass("hidden");
						}else if(response.data.operation_type == "F"){
							$scope.remarks = response.data.remarks;
							$scope.year_already_selected(response.data.year,response.data.holiday_str);
						}
						//console.log(JSON.stringify(response.data));
  				}else{
  					$("#errorBox").html(get_formatted_data(response.data.resp_msg, MESSAGE, '', FAILURE)).removeClass("hidden");
  				}
				$scope.toggle_button();
				$timeout(function(){
					$("#errorBox").html("");
				},3000);
  	   	    }, function onError(response) {
				$scope.toggle_button();
  				$("#errorBox").html("<i class='fa fa-warning'></i>"+" Something went wrong!").removeClass("success-found  hidden").addClass("error-found ");
  	   	    	//console.log(JSON.stringify(response));
				$timeout(function(){
					$("#errorBox").html("");
				},3000);
  	   	    });
        };
		
		$scope.find_offset = function(i,year){
			var date = new Date();
			date.setDate(1);
			date.setMonth(i);
			date.setFullYear(year);
			return date.getDay();
		};
		$scope.year_already_selected = function(year,year_str){
			$("#tabletoolsAll > tbody").empty();
			var day_id = 0;
			for(var i=0;i<12;i++){
				var number_of_days = $scope.find_number_of_days_in_month(i,year);
				//console.log("Number of days"+number_of_days);
				var month_str = '<tr class="child"><td>' + $scope.month_map[parseInt(i)] + '</td>';
				var offset = $scope.find_offset(i,year);
				for(var j=0;j<offset;j++){
					month_str += '<td style="background-color: '+WORKING_DAY+'"></td>';
				}
				for(var j=1;j<=number_of_days;j++){
					//console.log(day_id);
					//console.log( (31*i)+j-1 );
					//console.log("year str char id"+ year_str[31*i+j-1]);
					if(year_str[31*i+j-1]=='W'){
						month_str += '<td align=center class="test" style="background-color: '+WORKING_DAY+';" ng-click=toggle_cell('+day_id+') id='+ "day_id"+ day_id +'>'+ parseInt(j) +'</td>';
					}else{
						month_str += '<td align=center class="test" style="background-color: '+HOLIDAY+';" ng-click=toggle_cell('+day_id+') id='+ "day_id"+ day_id +'>'+ parseInt(j) +'</td>';
					}
					day_id++;
				}
				for(var j=0;j<37-(number_of_days+offset);j++){
					month_str += '<td style="background-color: '+WORKING_DAY+';"></td>';
				}
				$('#tabletoolsAll tbody').append(month_str);
			}
			$compile($('.test'))($scope);
		};
		$scope.year_selected = function(year){
			$("#tabletoolsAll > tbody").empty();
			//console.log("Selected year"+year);
			var day_id = 0;
			for(var i=0;i<12;i++){
				var number_of_days = $scope.find_number_of_days_in_month(i,year);
				//console.log("Number of days"+number_of_days);
				var month_str = '<tr class="child"><td>' + $scope.month_map[parseInt(i)] + '</td>';
				var offset = $scope.find_offset(i,year);
				for(var j=0;j<offset;j++){
					month_str += '<td style="background-color: '+WORKING_DAY+';"></td>';
				}
				for(var j=1;j<=number_of_days;j++){
					month_str += '<td class="test" align=center style="background-color: '+WORKING_DAY+';" ng-click=toggle_cell('+day_id+') id='+ "day_id"+ day_id++ +'>'+ parseInt(j) +'</td>';
				}
				for(var j=0;j<37-(number_of_days+offset);j++){
					month_str += '<td style="background-color: '+WORKING_DAY+';"></td>';
				}
				month_str += '</tr>';
				$('#tabletoolsAll tbody').append(month_str);
			}
			$compile($('.test'))($scope);
			//Mark all Sunday as holiday in the table
			$scope.toggle_column(1);
			$scope.toggle_column(8);
			$scope.toggle_column(15);
			$scope.toggle_column(22);
			$scope.toggle_column(29);
			$scope.toggle_column(36);
			
			//Mark 2nd and 4rth Saturday as holiday in the table
			$scope.toggle_column(14);
			$scope.toggle_column(28);
		};
		$scope.toggle_ = function(cell_id){
			if($(cell_id).css("background-color") == HOLIDAY){
				$(cell_id).css("background-color", WORKING_DAY);
			}else{
				$(cell_id).css("background-color", HOLIDAY);
			}
		};
		$scope.toggle_cell = function(id){
			//console.log("This cell got clicked"+id);
			$scope.toggle_("#day_id"+id);
		};
		$scope.toggle_column = function(columnindex){
			for(var i=0;i<12;i++){
				var cell = $("#tabletoolsAll td")[38*i+columnindex];
				if(! isNaN(parseInt(cell.innerHTML))){
					$scope.toggle_("#"+cell.getAttribute('id'));
				}
			}
		};
		$scope.find_number_of_days_in_month = function(month,year){
			$scope.month_days_map = {0:31, 2:31,3:30 , 4:31, 5:30, 6:31, 7:31,8: 30, 9:31, 10:30, 11:31};
			if(month != 1){
				return $scope.month_days_map[month];
			}else{
				if(year%4==0){
					return 29;
				}else{
					return 28;
				}
			}
		};
   }]);