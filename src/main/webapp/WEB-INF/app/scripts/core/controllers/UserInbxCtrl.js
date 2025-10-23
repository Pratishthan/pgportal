angular.module('theme.demos.user_inbox', ['datatables', 'datatables.buttons'])
    .controller('userInbxCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

            $scope.User_list = [];
            $scope.dtOptions = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', true).withOption('paging', true).withOption('responsive', true);
            $scope.dtColumnDefs = [
                DTColumnDefBuilder.newColumnDef(0),
                DTColumnDefBuilder.newColumnDef(1),
                DTColumnDefBuilder.newColumnDef(2),
                DTColumnDefBuilder.newColumnDef(3)
            ];
            $scope.init = function() {
            	$scope.tran_list = [];
                var arr = window.location.pathname.split('/');
                var path = '/' + arr[1];
                $scope.projectName = path;
                $scope.more_exists =false;
                $scope.refreshMsgs();
                  
            };

            $scope.refreshMsgs = function(x) {
            	$scope.more_exists =false;
                if(!isEmpty(x)){
                	$scope.more_exists_loading = true;
                }else{
                	$scope.tran_list = [];
                	$scope.userInbx = Object.create(null);
                	$scope.userInbx.user_type = 'I';
                	$scope.userInbx.from_date    = $scope.date_range_start;
     		   	    $scope.userInbx.to_date      = $scope.date_range_end;
     		   	   
                }
                $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                $scope.loading = true;
                $http({
                        method: "POST",
                        url: $scope.projectName + "/user/inbox/list",
                        data: JSON.stringify($scope.userInbx),
                        dataType: 'json'
                    }).then(function mySucces(response) {
                            console.log(JSON.stringify(response.data));
                        if (response.data.resp_code == "7000") {
                            var tran_list = response.data.requests;
                            for (var i in tran_list) {
                            	tran_list[i].download =false;
                            	tran_list[i].refresh =false;
                            	tran_list[i].loading = false;
                            	if(tran_list[i].req_status_flg == 'S'){
                            		tran_list[i].download =true;
                            	}if(tran_list[i].req_status_flg == 'I'){
                            		tran_list[i].refresh =true;
                            	}
                            	if(tran_list[i].req_type == 'R'){
                            		tran_list[i].req_type_for ="Reports";
                            	}else if(tran_list[i].req_type == 'I'){
                            		tran_list[i].req_type_for ="Information";
                            	}
                            	
                            	tran_list[i].msg_date_for = get_formatted_data(tran_list[i].msg_date,DATE_TIME);
                            }
                            if($scope.tran_list.length ==0){
                            	$scope.tran_list = tran_list;
                            }else{
                            	$scope.tran_list = $scope.tran_list.concat(tran_list);
                            }
                            if(response.data.more_exists =="Y"){
                            	$scope.userInbx.last_index = response.data.last_index;
                            	$scope.more_exists =true;
                            }
                            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
                        } else {
                            $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                        }
                        $scope.loading = false;
                        $scope.more_exists_loading = false;
                    },
                    function myError(response) {
                        $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                        console.log(JSON.stringify(response));
                        $scope.loading = false;
                        $scope.more_exists_loading = false;
                    });
        };
        $scope.download = function(index) {
            $scope.user_ibx_seq = $scope.tran_list[index].seq_no;
            $timeout(function() {
                $("#dataDownload").submit()
            }, 2);
        }
        $scope.fetchMsgStatus = function(index) {
        	var userInbxDataFetch  = Object.create(null);
        	userInbxDataFetch.ibx_seq_no = $scope.tran_list[index].seq_no;
        	userInbxDataFetch.user_type = "I";
        	$scope.tran_list[index].loading = true;
        	$scope.tran_list[index].refresh = false;
        	$http({
                method: "POST",
                url: $scope.projectName + "/user/inbox/fetch",
                data: JSON.stringify(userInbxDataFetch),
                dataType: 'json'
            }).then(function mySucces(response) {
                    console.log(JSON.stringify(response.data));
                if (response.data.resp_code == "7000") {
                	 if(response.data.inbox_data.req_status_flg == 'S'){
                		$scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].download = true;
                		$scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].resp_msg = response.data.inbox_data.resp_msg;
                	}else{
                		$scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].refresh = true;
                		$scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].resp_msg = response.data.inbox_data.resp_msg;
                	}
                } else {
                	$scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].resp_msg = response.data.resp_msg;
                	$scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].refresh = true;
                }
                $scope.tran_list[fetchIndex(index,response.data.ibx_seq_no)].loading = false;
            },
            function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
            });
        }

        function fetchIndex(index,seq_no){
        	 if($scope.tran_list[index].seq_no == seq_no){
             	 return index;
             }else{
             	for (i in $scope.tran_list){
             		if($scope.tran_list[i].seq_no == seq_no){
             			return i;
             		}
             	}
             }
        }
        $(function() {
    	    function cb(start, end) {
    	    	 $scope.date_range_start = start.format('YYYY-MM-DD HH:mm:ss'); 
    	    	 $scope.date_range_end   = end.format('YYYY-MM-DD HH:mm:ss');
    	         $('#reportrange span').html(start.format('DD-MM-YYYY HH:mm:ss') + ' to ' + end.format('DD-MM-YYYY  HH:mm:ss'));
    	    }
    	    cb(setDateStartForMoment(moment()).subtract(0, 'days'), setDateEndForMoment(moment()));
    	
    	    $('#reportrange').daterangepicker({
    	    	"timePicker": true,
    	    	"timePicker12Hour": false,
    	        "timePickerSeconds": true,
    	    	"timePickerIncrement":1,
    	        "startDate": setDateStartForMoment(moment()),
    	        "endDate": setDateEndForMoment(moment()),
    	        "ranges": {
    	           'Today': [setDateStartForMoment(moment()), setDateEndForMoment(moment())],
    	           'Yesterday': [setDateStartForMoment(moment()).subtract(1, 'days'), setDateEndForMoment(moment()).subtract(1, 'days')],
    	           'Last 7 Days': [setDateStartForMoment(moment()).subtract(6, 'days'), setDateEndForMoment(moment())],
    	           'Last 30 Days': [setDateStartForMoment(moment()).subtract(29, 'days'), setDateEndForMoment(moment())],
    	           'This Month': [setDateStartForMoment(moment()).startOf('month'), setDateEndForMoment(moment()).endOf('month')],
    	           'Last Month': [setDateStartForMoment(moment()).subtract(1, 'month').startOf('month'), setDateEndForMoment(moment()).subtract(1, 'month').endOf('month')]
    	        }
    	        
    	    }, cb);
    	  });
    }]);