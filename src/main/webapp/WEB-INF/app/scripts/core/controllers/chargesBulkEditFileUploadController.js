angular.module('theme.demos.ChargesBulkUpload', ['datatables'])
    .controller('chargesBulkEditFileUploadController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

        var inst = $cookies['xinstn_id'];

        $scope.submitDisabled = true;
        $scope.init = function() {

          $scope.merch_id1 = [];
          $scope.merchants=[];
        $scope.tran_list	=  [];
        var url = window.location.href;
            console.log(url);
        $scope.entity_id 		= getParameterByName("entity_id", url);
        $scope.act_user 		= getParameterByName("act_user", url);
        $scope.inact_user 		= getParameterByName("inact_user", url);
        $scope.inact_scr		= false;
        $scope.act_scr 			= false;
        if(!isEmpty($scope.act_user)){
          if($scope.act_user=="Y"){
            $scope.act_scr = true;
          }
        }
        if(!isEmpty($scope.inact_user)){
          if($scope.inact_user=="Y"){
            $scope.inact_scr = true;
          }
        }
        var arr = window.location.pathname.split('/');
        var path = '/' + arr[1];
        $scope.projectName = path;



        	$scope.selectedMenuName  = "";
        	$scope.redirect_url 	 = "#/BRLlisitngAndVerProc?OCR=Y&evt_id=CBE&merch_id=CHARGES_EDIT&menuName=Charges_Edit_Charges";
        };

        $scope.setFiles = function(element) {
            $scope.$apply(function($scope) {
                console.log('files:', element.files);
                // Turn the FileList object into an Array
                $scope.files = [];
                for (var i = 0; i < element.files.length; i++) {
                    $scope.files.push(element.files[i]);
                }
                $scope.progressVisible = false;
                $scope.submitDisabled = false;
            });
        };
        	$scope.reloadCtrlr = function(){
				$("#errorBox").html(" ");
				$route.reload();
			};

        $scope.reset = reset_bulk;

        function reset_bulk() {
            angular.forEach(
                angular.element("input[type='file']"),
                function(inputElem) {
                    angular.element(inputElem).val(null);
                });
            document.getElementById("upload-file-info").innerHTML = "";
            $scope.submitDisabled = true;
        }

     //start

     $scope.SearchMerchant1 = function() {
         $rootScope.SearchMerchant($('#viewMerchantId').val(), sucess_data1, failed_data);
     };
     var sucess_data1 = function(data) {
         $scope.merch_id1 = data;
         $('#viewMerchantId').autocomplete({
             'source': $scope.merch_id1
         });
         console.log("called first function");
     }
     var failed_data = function(data) {
         console.log("called failed function");
     }

      $scope.AddMerchants = function(){
        if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
            $scope.alertBoxError = "Please select from searchable dropdown only.";
            $("#alertBox1").modal("show");
            return;
        }
        $scope.mid= $("#viewMerchantId").val().split(" ")[0];
        $scope.merchants.push($scope.mid);

      }

      $scope.RemoveMerchants = function(index){
        console.log("index:"+index);
        var removed = $scope.merchants.splice(index, 1);
        console.log("removed:"+removed);
      }

    $scope.fetchStatment =function(){
      /* if ($('#viewMerchantId').val().trim().split(/\s+/).length <= 1) {
           $scope.alertBoxError = "Please select from searchable dropdown only.";
           $("#alertBox1").modal("show");
           return;
       } */
       $('#viewMerchantId').val("");
       $scope.merch_id = $("#viewMerchantId").val().split(" ")[0];
       if($scope.v_d_rd == "downloadAll")
       $scope.allMerDownloadFlg="Y";
       else
       $scope.allMerDownloadFlg="N";
       console.log("merchant id :"+JSON.stringify($scope.merchants) );

           $timeout(function() {
               $("#tranDownload").submit()
           }, 5);

           $timeout(function() {
              $scope.merchants=[];
           }, 30);
      return;

     }
           $(function() {

             function cb(start, end) {
                   $scope.date_range = start.format('YYYY-MM-DD') + ' to ' + end.format('YYYY-MM-DD');
          $('#reportrange span').html(start.format('DD-MM-YYYY') + ' to ' + end.format('DD-MM-YYYY'));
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



     //end




        $scope.uploadFile = function() {
            var fd = new FormData();
            fd.append("file", $scope.files[0]);
            fd.append("fileName", $scope.files[0].name);
            xhr = new XMLHttpRequest();
            xhr.addEventListener("load", $scope.uploadComplete, false);
            xhr.addEventListener("error", uploadFailed, false);
            xhr.addEventListener("abort", uploadCanceled, false);
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            xhr.open("POST", path + "/merchant/bulk/charges/edit/CHARGES_EDIT");
            $scope.submitDisabled = true;
            $scope.B_loading = true;
            $("#B_errorBox").html("").removeClass("error-found  success-found ").addClass("hidden");
            xhr.send(fd);
        };

        $scope.uploadComplete = function(evt) {

            if (xhr.status !== 200) {
                $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Error occured, Possible Reasons: Uploaded file format,<br>Duplicate  record(s)  or internet connection").removeClass("success-found  hidden").addClass("error-found ");
                return;
            }
            console.log(evt.target.responseText);
            var r = JSON.parse(evt.target.responseText);
            if (r.resp_code == "7006" | r.resp_code == "7009" | r.resp_code == "2007") {
                $rootScope.session_expired();
            }
            var response_data = {};
            if (typeof evt.target.responseText == "string") {
                response_data = JSON.parse(evt.target.responseText);
            } else {
                response_data = evt.target.responseText;
            }
            reset_bulk();
            $scope.submitDisabled = true;
            if (response_data.resp_code == "0000") {
            	$("#B_errorBox").html("<i class='fa fa-check'></i>" + response_data.resp_msg+". Use batch no :"+
            	 response_data.request_id+" for any queries. <a href='"+$scope.redirect_url+"'> Click  here </a>"
                   +" to check status").removeClass("error-found  hidden").addClass("success-found ");
            }else if (response_data.resp_code == "7000") {
            	$("#B_errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully for "
            	 + response_data.record_count + " record(s). Use batch no :"+
            	 response_data.request_id+" for any queries. <a href='"+$scope.redirect_url+"'> Click  here </a>"
                   +" to check status").removeClass("error-found  hidden").addClass("success-found ");
            }else if(response_data.resp_code == "7436") {
 	            $("#B_errorBox").html("<i class='fa fa-check'></i>" + "File uploaded successfully with "
					+ response_data.success_count + " success record(s) and "+
					 response_data.error_count
					 +"record(s) have failed. Use batch no :"+
					 response_data.request_id+" for any queries. <a href='"+$scope.redirect_url+"'>Click here </a>"
                   +" to check status").removeClass("error-found  hidden").addClass("success-found ");
			} else if(response_data.resp_code == "7406" && response_data.requests.length==1){
				$("#B_errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the "
					+"following error :" + response_data.requests[0].resp_msg+ ". Use batch no :"+response_data.request_id
					+" for any queries. <a href='"+$scope.redirect_url+"'> Click  here </a>"
		            +" to download file").removeClass("success-found  hidden").addClass("error-found ");
			}else{
				if(response_data.requests.length>1){
					var err_msg = response_data.requests[0].resp_msg;
					var same_error = true;
					/*if(response_data.requests.length<200)*/
						for(var i=0;i<response_data.requests.length;i++){
							if(err_msg != response_data.requests[i].resp_msg){
								same_error = false;
								break;
							}
						}
						if(same_error){
							$("#B_errorBox").html("<i class='fa fa-warning'></i> File uploaded has failed with the following error :"
							+ err_msg + ". Use batch no :"+response_data.request_id
							+" for any queries. <a href='"+$scope.redirect_url+"'> Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found ");
						}else{
		               		 $("#B_errorBox").html("<i class='fa fa-warning'></i> Upload failed with multiple"
		               		 + " reasons. Use batch no :"+response_data.request_id
							+" . <a href='"+$scope.redirect_url+"'> Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found");
		                }
	    			/*}else{
	    				$("#B_errorBox").html("<i class='fa fa-warning'></i> All records validation failed. With the following reference "+response_data.request_id
							+" . <a href='"+$scope.redirect_url+"'>Click here </a>"
		                    +" to download file").removeClass("success-found  hidden").addClass("error-found ");
	    			}*/
	            }else{
                	$("#B_errorBox").html("<i class='fa fa-warning'></i>" + response_data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                }
                $scope.submitDisabled = false;
            }
			$timeout(function() {
                $scope.B_loading = false;
            });

        };

        function uploadFailed(evt) {
            $("#B_errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
            console.log("There was an error attempting to upload the file.");
            $scope.submitDisabled = false;
        }

        function uploadCanceled(evt) {
            $timeout(function() {
                $scope.B_loading = false;
                $scope.submitDisabled = false;
            });
            console.log("The upload has been canceled by the user or the browser dropped the connection.");
        }


    }]);
