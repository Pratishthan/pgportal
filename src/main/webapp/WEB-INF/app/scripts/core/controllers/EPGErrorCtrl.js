angular.module('theme.demos.EPG_Error_Mapp', ['datatables', 'datatables.buttons'])
    .controller('EPGErrorCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([{
                extend: 'csv',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5]
                }
            },
            {
                extend: 'print',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5]
                }
            },
            {
                extend: 'excel',
                exportOptions: {
                    columns: [1, 2, 3, 4, 5]
                }
            }
        ]).withPaginationType('full_numbers').withOption('info', true).withOption('bFilter', true).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5),
            DTColumnDefBuilder.newColumnDef(6).notSortable(),
            DTColumnDefBuilder.newColumnDef(7).notSortable()
        ];
        $scope.dtOptions1 = DTOptionsBuilder.newOptions().withPaginationType('full_numbers').withOption('info', false).withOption('bFilter', false).withOption('paging', true).withOption('responsive', true);
        $scope.dtColumnDefs1 = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3).notSortable()

        ];
        $scope.dtInstanceCallback = function(instance) {
            $scope.dtInstance = instance;
        };
        $scope.settings = {
            selectAll: false
        };

         $scope.statusMapDisplay = {
            "F": "Failed",
            "V": "Reversal Failed"
        };

        $scope.$watch('settings.selectAll', function(newVal, oldVal) {
            if (newVal == oldVal) return
            var api = $scope.dtInstance.DataTable;
            api.rows({
                search: 'applied'
            }).every(function() {
                $scope.err_list[this.index()].result = $scope.settings.selectAll;
                $scope.modifyForm_Data_modal($scope.err_list[this.index()].result, this.index());
            })
            $scope.dtInstance.DataTable.draw()
        });

        var errorList = [];
        var errorList1 = [];
        var edit_List = new Map();
        var multiple_update_modal_list = new Map();
        var fp_code = [];

        var i = 0;
        $scope.init = function() {
            $scope.status_list = [{"key":"F","value":"Failed"}, {"key":"V","value":"Reversal Failed"}];
            $scope.state_list = ["Mapped", "Unmapped", ];
            $scope.refresh_epg_id_list();
            $scope.fetchErrorCode();
            $scope.hide_flag = false;

        };


        $scope.modifyForm_data = function(index) {
            $(".ui-autocomplete").css('z-index', '2147483647');
            $(".M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.modifyForm_data_flag = true;
            $scope.modifyForm_data_index = index;
            $scope.error_code = "";
            $scope.Form_Datatobeadded = angular.copy($scope.err_list[index]);
            $scope.Form_Datatobeadded.index=index;
        };
        $scope.modifyForm_Update_Data_modal = function(result, index) {
            if (result == true) {
                $scope.disable_flag = false;
                $scope.Form_Datatobeadded_modal = angular.copy($scope.arr_listx[index]);
                multiple_update_modal_list.set(index, $scope.Form_Datatobeadded_modal);
                ////console.log(multiple_update_modal_list.values());
            } else {
                multiple_update_modal_list.delete(index);
                ////console.log(multiple_update_modal_list.values());
                if (multiple_update_modal_list.size == 0) {
                    $scope.disable_flag = true;
                } else {
                    $scope.disable_flag = false;
                }
            }
        };
        $scope.modifyForm_Data_modal = function(result, index) {
            if (result == true) {
                $scope.disable_update_flag = false;
                $scope.Form_Datatobeadded = angular.copy($scope.err_list[index]);
                $scope.Form_Datatobeadded.index=index;
                ////console.log( $scope.Form_Datatobeadded.index);
                edit_List.set(index, $scope.Form_Datatobeadded);
                ////console.log(edit_List.values());
            } else {
                edit_List.delete(index);
                ////console.log(edit_List.values());
                if (edit_List.size == 0) {
                    $scope.disable_update_flag = true;
                } else {
                    $scope.disable_update_flag = false;
                }
            }
        };
        $scope.refresh_epg_id_list = function() {
         	$scope.loading = true;
            $scope.epg_id_list = [];
            var url = window.location.href;
            // //console.log(url);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            ////console.log("path1:" + path);
            $scope.EPGIDReqData = Object.create(null);
            $http({
                method: "POST",
                url: path + "/epgid/list",
                data: JSON.stringify($scope.EPGIDReqData),
                dataType: 'json'
            }).then(function mySuccess(response) {
                ////console.log("charu" + JSON.stringify(response.data));
                if (response.data.resp_code == "7000") {
                    $scope.loading = false;
                    ////console.log("yipeee");
                    $scope.epg_id_list = response.data.epg_details;
                    
                    //$scope.epg_id_list.sort();
                    
                    //console.log($scope.epg_id);
                    $scope.epg_id_list.sort(function(x,y){ 
     					 var a = String(x.epg_id).toUpperCase(); 
     					 var b = String(y.epg_id).toUpperCase(); 
     						 if (a > b) 
        					 return 1 
      						 if (a < b) 
         					 return -1 
      						 return 0; 
   					 }); 
                    //console.log("epglist" + $scope.epg_id_list);
                }
            }, function myError(response) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Unable to fetch EPG Id ").removeClass("success-found  hidden").addClass("error-found ");
                ////console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });
            //  //console.log("hello" + $scope.epg_id);
        };
        $scope.fetchErrorCode = function() {
         $scope.loading = true;
            var authData = new Object();
            var arr = window.location.pathname.split('/');
            //console.log(authData.toString());
            var path = '/' + arr[1];
            
            $http({
                method: "POST",
                url: path + "/fp/reasoncode/list",
                data: JSON.stringify(authData),
                dataType: 'json'
            }).then(function mySuccess(response) {
                $scope.loading = false;

                // //console.log(JSON.stringify(response.data));
                if (response.data.resp_code == "7000") {
                    $scope.loading = false;
                    var error = Object.create(null);
                    error = response.data.error_code_and_message;
                    ////console.log(JSON.stringify(response.data.error_code_and_message));
                    $scope.error_code_map= new Map();
                    for (var i = 0; i < error.length; i++) {
                        var x = error[i].split(",")[0];
                        fp_code.push(x);
                       /* var temp_error_obj=Object.create(null);
                        temp_error_obj.fp_code= error[i].split(",")[0];
                        temp_error_obj.fp_message= error[i].split(",")[1];
                        $scope.error_code_map.push(temp_error_obj);*/
                        $scope.error_code_map.set(error[i].split(",")[0] , error[i].split(",")[1]);
                        
                         var message = error[i].split(",")[1];
                        
                        if (message.length > 20) {
                            message = message.substring(0, 21) + "...";
                        }
                        //console.log($scope.error_code_map);
                        var new_item = error[i].split(",")[0] + ' ' + message;
                        errorList.push(new_item);
                        // errorList1.push(new_item1);
                    }
                    errorList.sort();

                }
            }, function myError(response) {
                $("errorBox").html("<i class='fa fa-warning'></i>" + " Unable to fetch error code ").removeClass("success-found  hidden").addClass("error-found ");
                ////console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
                ////console.log(errorList);

            });
        };
        $('#error_code_input').autocomplete({
            source: errorList,
            minlength: 2
        });
        $('#error_code_input1').autocomplete({
            source: errorList,
            minlength: 2
        });
        $scope.fetchRecord = function() {
            $("#errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.settings.selectAll = false;
            $scope.hide_flag = false;
            edit_List.clear();
            $scope.err_list = [];
            var obj = Object.create(null);
            obj.epg_id = $scope.epg_id;

            if ($scope.isSet($scope.status)) {
                obj.status = $scope.status.charAt(0);
            }
            if ($scope.isSet($scope.state)) {
                obj.state = $scope.state.charAt(0);
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            ////console.log("path:" + path);
            $scope.loading = true;
            ////console.log("fa-fa-epg_id" + obj.epg_id + obj.state + obj.status);
            $http({
                method: "POST",
                url: path + "/epg/error/mapping/list",
                data: JSON.stringify(obj),
                dataType: 'json'
            }).then(function mySuccess(response) {
               
                ////console.log("fetch" + JSON.stringify(response.data)); //printing response data

                if (response.data.resp_code == "7000") {
                    $scope.disable_update_flag = true;
                    $scope.hide_flag = true;
                    var arr_list = Object.create(null);
                    arr_list = response.data.requests;
                    //console.log(arr_list);
                    for (var i in arr_list) {
                        arr_list[i].status_for = $scope.statusMapDisplay[arr_list[i].status];
                        arr_list[i].result = false;
                        ////console.log(x);
                    }
                    $scope.err_list = arr_list;
                } else {
                    $("#errorBox").html(response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.loading = false;

                });
            }, function myError(response) {
                $("#errorBox").html(" Internal server error!").removeClass("success-found  hidden").addClass("error-found ");
                ////console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.loading = false;
                });
            });

        };

        $scope.isSet = function(input) {
            if (input == undefined || input == null || input == "") {
                return false;
            }
            return true;
        };
        $scope.map_Error_modal = function() {
            $(".M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            var obj = Object.create(null);
            if (!$scope.isSet($scope.Form_Datatobeadded.fp_reason_code)) {
                $(".M_errorBox").html("<i class='fa fa-warning'></i>" + "Error code is mandatory to add").removeClass("success-found  hidden").addClass("error-found ");
            }
            obj.epg_id = $scope.Form_Datatobeadded.epg_id;
            obj.epg_error_msg = $scope.Form_Datatobeadded.epg_error_mssg;
            obj.status = $scope.Form_Datatobeadded.status;
            obj.mod_count=$scope.Form_Datatobeadded.mod_count;
            var obj1 = new Object();
            obj1.request = [];
            obj1.request.push(obj);
            obj1.fp_reason_code = $scope.Form_Datatobeadded.fp_reason_code.split(" ")[0].toUpperCase();
            $scope.update_service_type = 0;
            //console.log($scope.Form_Datatobeadded.index);
            $scope.updateCommonService(obj1,$scope.Form_Datatobeadded.index);
        };
        $scope.displaydialog = function() {
            $(".ui-autocomplete").css('z-index', '2147483647');
            $(".M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            $scope.update_data_flag = 0;
            multiple_update_modal_list.clear();
            var arr = [];
            $scope.fp_reason = "";
            $scope.arr_listx = [];
            var i = 0;
            for (var e of edit_List.values()) {
                var temp_list = new Object();
                temp_list.epg_id = e.epg_id;
                temp_list.epg_error_msg = e.epg_error_mssg;
                temp_list.status_for = e.status_for;
                temp_list.status = e.status;
                temp_list.mod_count = e.mod_count;
                temp_list.result = true;
                
                arr.push(temp_list);
                multiple_update_modal_list.set(i, temp_list);
                i++;
            }

            $scope.arr_listx = arr;


            //console.log($scope.arr_listx);

        };
        $scope.updateMultipleRecords = function() {


            $(".M_errorBox").html("").removeClass("error-found ").addClass("hidden");
            ////console.log(edit_List.values());


            var arr = [];

            for (var e of multiple_update_modal_list.values()) {
                var temp_list = new Object();
                temp_list.epg_id = e.epg_id;
                temp_list.status = e.status;
                temp_list.mod_count = e.mod_count;
                temp_list.epg_error_msg = e.epg_error_msg;

                arr.push(temp_list);
            }
            //console.log(arr);
            var obj1 = Object.create(null);
            obj1.request = [];
            obj1.request = arr;
            obj1.fp_reason_code = $scope.fp_reason.split(" ")[0].toUpperCase();
            $scope.update_service_type = 1;
            //console.log(obj1);
            $scope.updateCommonService(obj1);

        };
        $scope.updateCommonService = function(obj1,index) {

            var flag = 0;
            //console.log(fp_code);
            if (fp_code.indexOf(obj1.fp_reason_code) == -1) {
                $(".M_errorBox").html("<i class='fa fa-warning'></i>" + "Please select the error code/message from the list").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $scope.L_loading = true;

            //console.log("obj1" + JSON.stringify(obj1));
            $http({
                method: "POST",
                url: path + "/update/epg/errormssg",
                data: JSON.stringify(obj1),
                dataType: 'json'
            }).then(function mySuccess(response) {
                ////console.log("fetch" + JSON.stringify(response.data)); //printing response data
                if ($scope.update_service_type == 1) {
                    edit_List.clear();
                    //multiple_update_modal_list.clear();

                    $scope.update_data_flag = 1;
                    $scope.disable_flag = true;

                    $scope.settings.selectAll = false;
                }
                if (response.data.resp_code == "7000") {

                    $(".M_errorBox").html("<i class='fa fa-check'></i>" + "Succesfully updated").removeClass("error-found  hidden").addClass("success-found ");
                    $scope.L_loading = false;
                    if ($scope.update_service_type==0){
                     var updated_record = Object.create(null);
                     updated_record = response.data.request[0];
                     updated_record.status_for=$scope.statusMapDisplay[updated_record.status];
                     updated_record.result = false;
                     updated_record.epg_error_mssg= response.data.request[0].epg_error_msg;
                     updated_record.mod_count= response.data.request[0].mod_count;
                     updated_record.fp_reason_code=response.data.fp_reason_code;
                     updated_record.fp_error_mssg=$scope.error_code_map.get(response.data.fp_reason_code);
                     //console.log(updated_record);
                     //console.log($scope.Form_Datatobeadded.index);
                     $scope.err_list.splice($scope.Form_Datatobeadded.index, 1, updated_record);
                    
              }
                } else {
                    $(".M_errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $timeout(function() {
                    $scope.L_loading = false;
                });
            }, function myError(response) {
                $(".M_errorBox").html("<i class='fa fa-warning'></i>" + " Internal server error!").removeClass("success-found  hidden").addClass("error-found ");
                //console.log(JSON.stringify(response));
                $timeout(function() {
                    $scope.L_loading = false;
                });

            });



        };
        $scope.closeModal = function() {
            if ($scope.update_data_flag == 1) {
                $timeout(function() {
                    $route.reload();
                }, 500);

            }
        };

      


    }]);