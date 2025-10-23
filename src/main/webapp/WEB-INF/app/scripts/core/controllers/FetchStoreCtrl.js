angular.module('theme.demos.FetchStoreCtrl', [])
    .controller('FetchStoreCtrl', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {
        $scope.stores = null;
        $scope.storesFetched = false;
        $scope.notAvailable = "";
        $scope.column_0 = true;
        $scope.column_1 = true;
        $scope.column_2 = true;
        $scope.column_3 = true;
        $scope.column_4 = true;
        $scope.column_5 = true;
        $scope.column_6 = true;
        $scope.column_7 = true;
        $scope.column_8 = true;
        $scope.dtColumnDefs = [
            DTColumnDefBuilder.newColumnDef(0),
            DTColumnDefBuilder.newColumnDef(1),
            DTColumnDefBuilder.newColumnDef(2),
            DTColumnDefBuilder.newColumnDef(3),
            DTColumnDefBuilder.newColumnDef(4),
            DTColumnDefBuilder.newColumnDef(5)
        ];
		$scope.init = function(){
			if($rootScope.merchant_id_for_info == null ){
				$scope.merchant_id = $cookies['xinstn_id'];
			}else{
				$scope.merchant_id = $rootScope.merchant_id_for_info;
			}
			console.log("DSAFADF"+$scope.merchant_id);
			var obj = Object.create(null)
			obj.refercence_code = "000";
			obj.fetch_for = "COUNTRY_CODE";
			$scope.storesFetched = false;
			$rootScope.CommonServerCall(obj,'/autosuggest/detail/fetch',$scope.bind_country, $scope.failed);
			obj.fetch_for = "IND_STATE_CODE";
			$rootScope.CommonServerCall(obj,'/autosuggest/detail/fetch', $scope.bind_state, $scope.failed);
			obj.fetch_for = "IND_CITY";
			$rootScope.CommonServerCall(obj,'/autosuggest/detail/fetch', $scope.bind_city, $scope.failed);
			obj.merchId = $scope.merchant_id;
			$rootScope.CommonServerCall(obj,'/get/store/info', $scope.SearchStore, $scope.failed);
			$scope.loading = true;
		}
		$scope.clear = function(name) {
            $('input[name=' + name + ']').val('');
        };
		$scope.perform_operation = function(){
			console.log("REACHED"+ JSON.stringify($scope.store));
			$("#infoBoxC").html("");
			if(!isSet($scope.store.store_id)) {
				console.log($scope.store.store_id);
				$("#infoBoxC").html(get_formatted_data("Please Enter Store ID.",MESSAGE,'',FAILURE)); 
				return;
			}
			if(!isSet($scope.store.store_name)) {
				console.log($scope.store.store_name);
				$("#infoBoxC").html(get_formatted_data("Please Enter Store Name.",MESSAGE,'',FAILURE)); 
				return;
			}
			if(!isSet($scope.store.store_addr_line1) ) {
				console.log($scope.store.store_addr_line1);
				$("#infoBoxC").html(get_formatted_data("Please Enter Store Address.",MESSAGE,'',FAILURE)); 
				return;
			}
			if(isSet($scope.store.store_addr_line1) && $scope.store.store_addr_line1.length > 200){
				$("#infoBoxC").html(get_formatted_data("Please Enter Valid Store Address.",MESSAGE,'',FAILURE)); 
				return;
			}
			if(!isSet($scope.store.store_addr_line2) ) {
				console.log($scope.store.store_addr_line2);
				$("#infoBoxC").html(get_formatted_data("Please Enter Store Area.",MESSAGE,'',FAILURE)); 
				return;
			}
			if($scope.store.store_addr_line2.length > 200){
				$("#infoBoxC").html(get_formatted_data("Please Enter Store Area.",MESSAGE,'',FAILURE)); 
				return;
			}
			if($scope.store.store_phone == undefined || $scope.store.store_phone == null){
				$("#infoBoxC").html(get_formatted_data("Please Enter Valid Phone number.",MESSAGE,'',FAILURE)); 
				return
			}
			if($scope.store.store_mobile == undefined || $scope.store.store_mobile == null){
				$("#infoBoxC").html(get_formatted_data("Please Enter Valid mobile number.",MESSAGE,'',FAILURE)); 
				return
			}
			if(!isSet($scope.store.store_city)) {
				console.log($scope.store.store_city);
				$("#infoBoxC").html(get_formatted_data("Please Enter Store City .",MESSAGE,'',FAILURE)); 
				return;
			}
			if(!isSet($scope.store.state_code)) {
				console.log($scope.store.state_code);
				$("#infoBoxC").html(get_formatted_data("Please Select State Name.",MESSAGE,'',FAILURE)); 
				return;
			}
			if(!isSet($scope.store.country_code)) {
				console.log($scope.store.country_code);
				$("#infoBoxC").html(get_formatted_data("Please Enter Country Name",MESSAGE,'',FAILURE)); 
				return;
			}
			$scope.loadingC = true;
			if($scope.add == false){
				$rootScope.CommonServerCall($scope.store,'/merchant/store/modify',$scope.success, $scope.failed);
			}else{
				$rootScope.CommonServerCall($scope.store,'/merchant/store/add',$scope.success, $scope.failed);
			}
		}
		$scope.success = function(response){
			$scope.loadingC = false;
			if(response.resp_code == "7000"){
				if($scope.add == false){
					$("#infoBoxC").html(get_formatted_data("Store modify was successful",MESSAGE,'',SUCCESS)); 
				}else{
					$("#infoBoxC").html(get_formatted_data("Store add was successful",MESSAGE,'',SUCCESS)); 
				}
				$scope.req_proc = true;
				console.log(JSON.stringify(response))
				var flag = false;
				for(var i =0;i<$scope.stores.length;i++){
					if(response.store_id == $scope.stores[i].storeId){
						console.log($scope.stores[i]);
						flag = true;
						$scope.stores[i].storeId = response.store_id;
						$scope.stores[i].storeName = response.store_name;
						$scope.stores[i].storeLocation = response.store_addr_line1;
						$scope.stores[i].storeAddress = response.store_addr_line2;
						$scope.stores[i].storeCity = response.store_city;
						$scope.stores[i].storePhone = response.store_phone;
					}
				}
				if(!flag){
						var obj = Object.create(null);
						obj.storeId = response.store_id;
						obj.storeName = response.store_name;
						obj.storeLocation = response.store_addr_line1;
						obj.storeAddress = response.store_addr_line2;
						obj.storeCity = response.store_city;
						obj.storePhone = response.store_phone;
						obj.short_code = response.short_code;
						$scope.stores.push(obj);
				}
			}else{
				$("#infoBoxC").html(get_formatted_data(response.resp_msg,MESSAGE,'',FAILURE)); 
			}
		}
		$scope.fetch_store = function(store_id){
			$("#infoBoxC").html("");
			$( ".ui-autocomplete" ).css('z-index','2147483647');
			$scope.store = Object.create(null);
			$scope.req_proc = false;
			if(store_id == null){
				$scope.add = true;
				$("#store_id").attr('disabled',false);
				$scope.store.state_code = "";
				$scope.store.store_city = "";
				$scope.store.country_code = $scope.country_list[0].code;
				$scope.store.merchant_id  = $scope.merchant_id;
				$("#store_heading").html("Add")
 				return;
			}else{
				$("#store_id").attr('disabled',true);
				$("#store_heading").html("Modify")
				$scope.add = false;
			}
			var obj 		= Object.create(null);
			obj.store_id 	= store_id;
			obj.merchant_id = $scope.merchant_id;
			$scope.loadingC = true;
			$rootScope.CommonServerCall(obj,'/merchant/store/fetch',$scope.populate_store_info, $scope.failed);
		}
		
		$scope.populate_store_info = function(response){
			$scope.store = JSON.parse(JSON.stringify(response));
			console.log($scope.store.state_code);
			console.log($scope.store.country_code);
			console.log($scope.store.store_pin);
			$scope.store.store_pin = parseInt($scope.store.store_pin);
			$scope.loadingC = false;
			$scope.add = false;
		}
		$scope.failed = function(response){
			console.log(JSON.stringify(response));
		}
		$scope.bind_country = function(response){
			console.log("Country List fetched success"+JSON.stringify(response));
			$scope.country_list = JSON.parse(response.refercence_value);
			console.log("Country List fetched success"+$scope.country_list);
		}
		$scope.bind_state = function(response){
			console.log("State List fetched success"+JSON.stringify(response));
			$scope.state_list = JSON.parse(response.refercence_value);
			console.log("Country List fetched success"+$scope.state_list);
		}
		$scope.bind_city = function(response){
			console.log("State List fetched success"+JSON.stringify(response));
			$scope.city_list = JSON.parse(response.refercence_value);
			console.log("City List fetched success"+$scope.city_list);
			$('#auto').autocomplete({'source':
				$scope.city_list,
				"minLength": 2
			});
		}
		$scope.SearchStore = function(response){
			$scope.loading = false;
            if (response.respCode == "7000") {
					$scope.stores = response.stores;
					console.log(response.stores);
					
                }
        }
		$scope.init();
        $scope.dtOptions = DTOptionsBuilder.newOptions().withButtons([])
            .withPaginationType('full_numbers')
            .withOption('order', []);
        $scope.printQr = function(storeId) {
            $("#errorBox").html("").addClass("hidden").removeClass("error-found success-found");
            var json = new Object();
            json.merchant_id = $scope.merchant_id;
            json.store_id = storeId;
            $scope.loading = true;
            console.log(JSON.stringify(json));
            var arr = window.location.pathname.split('/');
            var path = '/' + arr[1];
            $http({
                method: "POST",
                url: path + "/strqrobj/get",
                data: JSON.stringify(json),
                dataType: 'json'
            }).then(function(response) {
                $scope.loading = false;
                if (response.data.resp_code == "7000") {
                    var json_str = response.data.qrObj;
                    var json = JSON.parse(json_str);
                    var displayDiv = "<HTML>";
                    displayDiv += "";
                    displayDiv += "<head>";
                    displayDiv += "    <meta http-equiv='Content-Type' content='text/html; charset=UTF-8'>";
                    displayDiv += "    <META HTTP-EQUIV='Pragma' CONTENT='no-cache'>";
                    displayDiv += "    <META HTTP-EQUIV='Expires' CONTENT='-1'>";
                    displayDiv += "    <link href='https://fonts.googleapis.com/css?family=Roboto+Condensed:400,300,700' rel='stylesheet' type='text/css'>";
                    displayDiv += "    <script src='https://ajax.googleapis.com/ajax/libs/jquery/2.1.4/jquery.min.js'></script>";
                    displayDiv += "    <!-- Taken from https://github.com/davidshimjs/qrcodejs licensed under MIT license -->";
                    displayDiv += "    <script src='https://cdnjs.cloudflare.com/ajax/libs/jquery.qrcode/1.0/jquery.qrcode.min.js'></script>";
                    displayDiv += "    <style>";
                    displayDiv += "        img,";
                    displayDiv += "        canvas {";
                    displayDiv += "            max-width: 100%;";
                    displayDiv += "        }";
                    displayDiv += "        body {";
                    displayDiv += "            font-family: 'Roboto Condensed', sans-serif;";
                    displayDiv += "            font-size: 16px";
                    displayDiv += "        }";
                    displayDiv += "    </style>";
                    displayDiv += "</head>";
                    displayDiv += "<body>";
                    displayDiv += "    <div style='margin:5em'>";
                    displayDiv += "        <div style='width:15em;position:absolute;z-index:0;'><img src='http://res.cloudinary.com/dffr0nets/image/upload/v1502256366/qr_yrrh9v.png' /></div>";
                    displayDiv += "        <div id='offlineqrCodeImg' style='width:10.67em;padding-left:2.7em;display:inline-block;border:1px solid black; padding: 0.4em 1em 0em 1em;position:absolute;z-index:100;margin-top:10.5em;margin-left:1em'></div>";
                    displayDiv += "    </div>";
                    displayDiv += "    <script>";
                    displayDiv += "        window.onload = function() {";
                    displayDiv += "            console.log(1);";
                    displayDiv += "            $('#offlineqrCodeImg').qrcode({";
                    displayDiv += "                text: '" + response.data.qrObj + "'";
                    displayDiv += "            });";
                    displayDiv += "            var newElement = document.createElement('div');";
                    displayDiv += "            newElement.innerHTML = '<div id=\"qrCodeVal\" style=\"text-align:center;margin-top:0.2em;font-size:1.7em\"></div>';";
                    displayDiv += "            document.getElementById('offlineqrCodeImg').appendChild(newElement);";
                    displayDiv += "            document.getElementById('qrCodeVal').innerHTML = '<span style=\"color:#0092C8\">Code: </span><span style=\"color:#fe6600\">" + json.fpS_code + "</span>';";
                    displayDiv += "            ";
                    displayDiv += "            setTimeout(function() {"
					displayDiv += "				window.print();"
					displayDiv += "                setTimeout(function() {"
					displayDiv += "                window.close();    "
					displayDiv += "                }, 500); "
					displayDiv += "            }, 500);";
                    displayDiv += "  }  </script>";
                    displayDiv += "</body>";
                    displayDiv += "</HTML>";
                    var popupWinindow = window.open('', '_blank', 'width=1000,height=700,scrollbars=no,menubar=no,toolbar=no,location=no,status=no,titlebar=no');
                    popupWinindow.document.open();
                    console.log(displayDiv);
                    popupWinindow.document.write(displayDiv);
                    popupWinindow.document.close();
                } else {
                    $("#errorBox").html("<i class='fa fa-warning'></i>" + response.data.resp_msg).removeClass("success-found  hidden").addClass("error-found ");
                    console.log(JSON.stringify(response.data));
                }
            }, function(error) {
                $("#errorBox").html("<i class='fa fa-warning'></i>" + " Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
                console.log(JSON.stringify(response));
                $timeout(function() {});
            });
        }
			var isSet = function(inputVal){
			if(inputVal == undefined || inputVal == null || inputVal == "")
			{
				return false;
			};
			return true;
		};
    }]);