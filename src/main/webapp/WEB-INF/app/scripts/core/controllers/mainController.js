angular.module('theme.core.main_controller', ['theme.core.services'])
.factory('myInterceptor', ['$q','$rootScope','$timeout', function($q,$rootScope,$timeout) {
      var responseInterceptor = {
		  request: function(config) {
			  //console.log("Request"+config.toString());
			displayOverlay();
			config.timeout = 75000;
            return config;
        },
          response: function(response) {
        	  hideOverlay();
			  if(response.config.method=="GET") {
				  return response;
			  }
			  if(response.status == 200 || response.data !== undefined){
				  if(response.data.respCode !== undefined){
					   check = response.data.respCode;
				  }
				  else if(response.data.response_code !== undefined){
					  check = response.data.response_code;
				  }
				  else if(response.data.resp_code !== undefined){
					  check = response.data.resp_code;
				  }
				  else if(response.data.responseCode !== undefined){
					  check = response.data.responseCode;
				  }
				  if(check == "2007" || check == "7009" || check == "7006") {
						$rootScope.session_expired();
					} else {
						return response;
					}				  
			  } else {
				   //$rootScope.session_expired();
				   return response;
			  }
			  
          },
        responseError: function(rejection) {
        	hideOverlay();
        	console.log(rejection);
        	return $q.reject(rejection);
          }
      };
      return responseInterceptor;
  }])
.config(['$httpProvider', function($httpProvider) {  
	    $httpProvider.interceptors.push('myInterceptor');
  }])
  .controller('MainController', ['$scope', '$theme', '$timeout', 'wijetsService', '$location', '$cookies', '$rootScope', '$http','myInterceptor',
    function($scope, $theme, $timeout, wijetsService, $location, $cookies, $rootScope, $http,myInterceptor) {
    'use strict';
    $scope.loading = false;
	$rootScope.navigated = true;
    $scope.layoutFixedHeader = $theme.get('fixedHeader');
    $scope.layoutPageTransitionStyle = $theme.get('pageTransitionStyle');
    $scope.layoutDropdownTransitionStyle = $theme.get('dropdownTransitionStyle');
    $scope.layoutPageTransitionStyleList = ['bounce',
      'flash',
      'pulse',
      'bounceIn',
      'bounceInDown',
      'bounceInLeft',
      'bounceInRight',
      'bounceInUp',
      'fadeIn',
      'fadeInDown',
      'fadeInDownBig',
      'fadeInLeft',
      'fadeInLeftBig',
      'fadeInRight',
      'fadeInRightBig',
      'fadeInUp',
      'fadeInUpBig',
      'flipInX',
      'flipInY',
      'lightSpeedIn',
      'rotateIn',
      'rotateInDownLeft',
      'rotateInDownRight',
      'rotateInUpLeft',
      'rotateInUpRight',
      'rollIn',
      'zoomIn',
      'zoomInDown',
      'zoomInLeft',
      'zoomInRight',
      'zoomInUp'
    ];
	$rootScope.currDate = new Date();
	$rootScope.dataX = [];
    $rootScope.merchants = [];
	$rootScope.merchant_store = [];
	console.log("instn class from cookies"+$cookies['instn_class']);
	$rootScope.p_instnClass = $cookies['instn_class'];
    $rootScope.getMerchants = function(){
    	if($rootScope.merchants.length == 0){
    		return 0;
    		var authData          = new Object();
	  		authData.xtoken        = $cookies['xtoken'];
	  		authData.txn_type     = "S";
	  		authData.user_id      = $cookies['xuser_id'];
	  		authData.instn_id     = $cookies['xinstn_id'];
			//console.log(JSON.stringify(authData));
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
			$http({
	   	        method : "POST",
	   	        url : path+"/GetMerchantList",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
					//console.log(JSON.stringify(response.data));
					if(response.data.responseCode == "0000"){
					var merch = response.data.merchants;
					for(var i=0 ; i<merch.length ; i++ ){
						$rootScope.merchants.push(merch[i]);
					}
				}
	   	    }, function myError(response) {
	   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+"Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
	   	    });
    	}
    };
	$scope.openTutorial = function() {
		$("#ytvideo").modal("show");
	};
	
	$("#bgvideo").on("hidden.bs.modal", function () {
        var frame_id="bgvideo";
            if (window.jQuery && frame_id instanceof jQuery) frame_id = frame_id.get(0).id;
           var iframe = document.getElementById(frame_id);
           if (iframe && iframe.tagName.toUpperCase() != 'IFRAME') {
             iframe = iframe.getElementsByTagName('iframe')[0];
            }

            if (iframe) {
            //alert(iframe);
            //alert(iframe.contentWindow);
                iframe.contentWindow.postMessage(JSON.stringify({
                    "event": "command",
                    "func": "pauseVideo" || [],
                    "id": "bgvideo"
                }), "*");
            }

        });
	var merch="";
	$rootScope.getMerchantInfo = function(x){
			var authData         = new Object();
  
	  		authData.token      	 =  $cookies['xtoken'];
	  		authData.userId     	 =  $cookies['xuser_id'];
	  		authData.instnId    	 =  $cookies['xinstn_id'];
			authData.fmtUserId  	 =  $cookies['xfmt_usr_id'];
			authData.searchType		 =	"N";			
			if(x === undefined)
				authData.merchantId  = $cookies['xinstn_id'];
			else
				authData.merchantId  = x;
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
			$http({
	   	        method : "POST",
	   	        url : path+"/merchant/info",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
					if(response.data.respCode == "0000"){
					merch = response.data.merchantName;
					console.log("Pass1"+merch);
					$scope.institutionName = merch;
					$rootScope.institutionName = $scope.institutionName;
					 merch;
				}
	   	    }, function myError(response) {
	   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+"Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
	   	    });
			console.log(merch);
	};
	$scope.institutionName = "";
    $timeout(function(){
    	if($cookies['xinstn_id'] == "FPOPER"){		
    		//$rootScope.getMerchants();
    	}
		else{
			if($cookies['xinstn_id'] !== undefined)
			$rootScope.getMerchantInfo($cookies['xinstn_id']);
		}
    	},2000);
	//when session get expired
	$rootScope.session_expired = function(){
	$("#GOLOGIN").click();
	$timeout(function(){
		document.location.replace("login.html");
	},10000);
	};
    $scope.layoutLoading = true;
    $rootScope.getFormattedDate = function(inputFormat){
    	if(inputFormat == undefined || inputFormat == null){
    		return "";
    	}
        function pad(s) {
                return (s < 10) ? '0' + s : s;
                }
var d = new Date(inputFormat.substr(0,10));
               return [pad(d.getDate()), pad(d.getMonth()+1), d.getFullYear()].join('/');
       };


    $scope.getLayoutOption = function(key) {
      return $theme.get(key);
    };
    $rootScope.changeCurrencyFormat = function(num){	
    	var n1, n2;
      num = num + '' || '';
      n1 = num.split('.');
      if (n1[1] != null){
        if (n1[1] <= 9) {
           n2 = n1[1]+'';
        } else {
           n2 = n1[1];
        }
      } else {
         n2 = '00';
      }
      n1 = n1[0].replace(/(\d)(?=(\d\d)+\d$)/g, "$1,");
      return  n1 + '.' + n2;
    };
	$rootScope.dash_txn_data = [];
    $rootScope.address_typeMap =  {"A":"Debit Card","B":"Bank Account","C":"Credit Card","D":"Debit Card","E":"fPEasy Wallet",
				"H":"EMI","I":"IMPS","W":"fonePaisa Wallet","V":"fonePaisa Credit","N":"Netbanking","T":"Other Wallet","U":"UPI",
				"M":"fonepaisa Merchant"};//,"O":"Mobile Number","L":"Email"		
    $rootScope.subStatusMap =  {"I":"Initiated","C":"Completed","P":"Partial Pay","X":"Cancelled","R":"Reversed","E":"Reversal","F":"Failed","N":"Pending Confirmation","J":"Rejected","D":"Expired","V":"Partial Reversed"};

    $scope.setNavbarClass = function(classname, $event) {
      $event.preventDefault();
      $event.stopPropagation();
      $theme.set('topNavThemeClass', classname);
    };

    $scope.setSidebarClass = function(classname, $event) {
      $event.preventDefault();
      $event.stopPropagation();
      $theme.set('sidebarThemeClass', classname);
    };

    $scope.layoutFixedHeader = $theme.get('fixedHeader');
    $scope.layoutLayoutHorizontal = $theme.get('layoutHorizontal');
    $scope.layoutLeftbarCollapsed = $theme.get('leftbarCollapsed');
    $scope.layoutAlternateStyle = $theme.get('alternateStyle');

    $scope.$watch('layoutFixedHeader', function(newVal, oldval) {
      if (newVal === undefined || newVal === oldval) {
        return;
      }
      $theme.set('fixedHeader', newVal);
    });
    $scope.$watch('layoutLayoutHorizontal', function(newVal, oldval) {
      if (newVal === undefined || newVal === oldval) {
        return;
      }
      $theme.set('layoutHorizontal', newVal);
    });
    $scope.$watch('layoutAlternateStyle', function(newVal, oldval) {
      if (newVal === undefined || newVal === oldval) {
        return;
      }
      $theme.set('alternateStyle', newVal);
    });
    $scope.$watch('layoutPageTransitionStyle', function(newVal) {
      $theme.set('pageTransitionStyle', newVal);
    });
    $scope.$watch('layoutDropdownTransitionStyle', function(newVal) {
      $theme.set('dropdownTransitionStyle', newVal);
    });
    $scope.$watch('layoutLeftbarCollapsed', function(newVal, oldVal) {
      if (newVal === undefined || newVal === oldVal) {
        return;
      }
      $theme.set('leftbarCollapsed', newVal);
    });
    $scope.toggleLeftBar = function() {
      $theme.set('leftbarCollapsed', !$theme.get('leftbarCollapsed'));
    };
	$timeout(function(){
		// by nischal, Not sure where all the left collpased is happening so after all setups this will be executed
		if($rootScope.p_instnClass == "12" && $( window ).width()>=1024){
			$scope.toggleLeftBar();
		}
	},500);
    /*
	(function () {
		$scope.toggleLeftBar();
		})();
		*/
    $scope.$on('themeEvent:maxWidth767', function(event, newVal) {
      $timeout(function() {
          $theme.set('leftbarCollapsed', newVal);
      });
    });
    $scope.$on('themeEvent:changed:fixedHeader', function(event, newVal) {
      $scope.layoutFixedHeader = newVal;
    });
    $scope.$on('themeEvent:changed:layoutHorizontal', function(event, newVal) {
      $scope.layoutLayoutHorizontal = newVal;
    });
    $scope.$on('themeEvent:changed:leftbarCollapsed', function(event, newVal) {
      $scope.layoutLeftbarCollapsed = newVal;
    });
    $scope.$on('themeEvent:changed:alternateStyle', function(event, newVal) {
      $scope.layoutAlternateStyle = newVal;
    });

    $scope.toggleSearchBar = function($event) {
      $event.stopPropagation();
      $event.preventDefault();
      $theme.set('showSmallSearchBar', !$theme.get('showSmallSearchBar'));
    };

    $scope.toggleExtraBar = function($event) {
      $event.stopPropagation();
      $event.preventDefault();
      $theme.set('extraBarShown', !$theme.get('extraBarShown'));
    };

    // there are better ways to do this, e.g. using a dedicated service
    // but for the purposes of this demo this will do
    $scope.isLoggedIn = true;
    $scope.logOut = function() {
      $scope.isLoggedIn = false;
    };
    $scope.logIn = function() {
      $scope.isLoggedIn = true;
    };

    $scope.$on('$routeChangeStart', function() {
      if ($location.path() === '') {
        return $location.path('/');
      }
    });
    $scope.$on('$routeChangeSuccess', function() {
      if ($scope.layoutLoading) {
        $scope.layoutLoading = false;
      }
      // wijetsService.make();
    });
    
    $scope.showDropDown = function(){
    	if($(".dropdown-menu").css("display") == "none") {
    		$(".dropdown-menu").css("display",'block');
    	}else {
    		$(".dropdown-menu").css("display",'none');
    	}
    };
    
    $scope.logoutUser = function() {
    	var obj = {"userId":$cookies['fmt_user_id'],"token":$cookies['xtoken']};
    	var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    $timeout(function(){
            $scope.loading = true;
        });

		$http({
   	        method : "POST",
   	        url : path+"/logout",
   	        data : JSON.stringify(obj),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
   	        //console.log(JSON.stringify(response));
   	        window.location.replace("login.html");
   	    }, function myError(response) {
   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found");
   	    	//console.log(JSON.stringify(response));
   	    	window.location.replace("login.html");
   	    });
    };
    $(document).ready(function() {
	  $.ajaxSetup({ cache: false });
	});
    $scope.merchant_name = $cookies['xfmt_user_id'];
    $scope.institution = $cookies['xinstn_id'];
	$rootScope.subvent = false;
	$rootScope.LZ = function(x) {return(x<0||x>9?"":"0")+x;};  
	  $rootScope.formatDate = function(date,format) {
		    var MONTH_NAMES=new Array('January','February','March','April','May','June','July','August','September','October','November','December','Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec');
		    var DAY_NAMES=new Array('Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sun','Mon','Tue','Wed','Thu','Fri','Sat');
			format=format+"";
			var result="";
			var i_format=0;
			var c="";
			var token="";
			var y=date.getYear()+"";
			var M=date.getMonth()+1;
			var d=date.getDate();
			var E=date.getDay();
			var H=date.getHours();
			var m=date.getMinutes();
			var s=date.getSeconds();
			var yyyy,yy,MMM,MM,dd,hh,h,mm,ss,ampm,HH,H,KK,K,kk,k;
			// Convert real date parts into formatted versions
			var value=new Object();
			if (y.length < 4) {y=""+(y-0+1900);}
			value["y"]=""+y.substring(3,4);
			value["yyyy"]=y;
			value["yy"]=y.substring(2,4);
			value["M"]=M;
			value["MM"]=$rootScope.LZ(M);
			value["MMM"]=MONTH_NAMES[M-1];
			value["NNN"]=MONTH_NAMES[M+11];
			value["d"]=d;
			value["dd"]=$rootScope.LZ(d);
			value["E"]=DAY_NAMES[E+7];
			value["EE"]=DAY_NAMES[E];
			value["H"]=H;
			value["HH"]=$rootScope.LZ(H);
			if (H==0){value["h"]=12;}
			else if (H>12){value["h"]=H-12;}
			else {value["h"]=H;}
			value["hh"]=$rootScope.LZ(value["h"]);
			if (H>11){value["K"]=H-12;} else {value["K"]=H;}
			value["k"]=H+1;
			value["KK"]=$rootScope.LZ(value["K"]);
			value["kk"]=$rootScope.LZ(value["k"]);
			if (H > 11) { value["a"]="PM"; }
			else { value["a"]="AM"; }
			value["m"]=m;
			value["mm"]=$rootScope.LZ(m);
			value["s"]=s;
			value["ss"]=$rootScope.LZ(s);
			while (i_format < format.length) {
				c=format.charAt(i_format);
				token="";
				while ((format.charAt(i_format)==c) && (i_format < format.length)) {
					token += format.charAt(i_format++);
					}
				if (value[token] != null) { result=result + value[token]; }
				else { result=result + token; }
				}
			return result;
			}
	  
	  $rootScope.bindDataTable = function(tableid,footer_reqd){
		  	if(tableid.hasClass('initialized')) {
		  		return;
		  	}
			else if(tableid.attr('id') == 'tabletoolsAll'){
				$rootScope.tabletoolsAll  = $rootScope.addFeature(tableid,footer_reqd);
			}
			else if(tableid.attr('id') == 'tabletoolsFailed'){
				$rootScope.tabletoolsFailed  = $rootScope.addFeature(tableid,footer_reqd);
			}
			else if(tableid.attr('id') == 'tabletoolsExpired'){
				$rootScope.tabletoolsExpired  = $rootScope.addFeature(tableid,footer_reqd);
			}
			else if(tableid.attr('id') == 'tabletoolsPending'){
				$rootScope.tabletoolsPending  = $rootScope.addFeature(tableid,footer_reqd);
			}
			else if(tableid.attr('id') == 'tabletoolsSucess'){
				$rootScope.tabletoolsSucess  = $rootScope.addFeature(tableid,footer_reqd);
			}else if(tableid.attr('id') == 'tabletoolsRejected'){
				$rootScope.tabletoolsRejected  = $rootScope.addFeature(tableid,footer_reqd);
			}
			else if(tableid.attr('id') == 'tabletoolsUnclaimed'){
				$rootScope.tabletoolsUnclaimed  = $rootScope.addFeature(tableid,footer_reqd);
			}else if(tableid.attr('id') == 'tabletoolsReversed'){
				$rootScope.tabletoolsReversed   = $rootScope.addFeature(tableid,footer_reqd);
			}else if(tableid.attr('id') == 'tabletoolsPayout'){
				$rootScope.tabletoolsPayout   = $rootScope.addFeature(tableid,footer_reqd);
			}
			else if(tableid.attr('id') == 'tabletoolsReversal'){
				$rootScope.tabletoolsReversal   = $rootScope.addFeature(tableid,footer_reqd);
			}else if(tableid.attr('id') == 'tabletoolsPayout'){
					$rootScope.tabletoolsPayout   = $rootScope.addFeature(tableid,footer_reqd);
			}
	  }
	  
	  $rootScope.recompile = function(){
		  
	  }
	
	  $rootScope.addFeature = function(table,footer_reqd){
		  if(footer_reqd==undefined || footer_reqd==null){
			  footer_reqd = false;
		  }
				table = table.not('.initialized').addClass('initialized').DataTable({
				"fnDrawCallback": function( oSettings ) {
				//    console.log("redraw ");
					$rootScope.recompile();
				}
			  },{
				  "fnInfoCallback": function( oSettings, iStart, iEnd, iMax, iTotal, sPre ) {
					//  console.log("info ");
					$rootScope.recompile();
			  }
			});
			table.on( 'responsive-display', function ( e, datatable, row, showHide, update ) {
				$rootScope.recompile();
			} );			
		       //DOM Manipulation to move datatable elements integrate to panel
		   	new $.fn.dataTable.Buttons( table, {
		           "buttons": [
			       {
	                    extend: 'excel',
	                    title: 'excel',
	                    footer: footer_reqd,
	                    exportOptions: {
	                    	columns: ['th:not(.noExport)']
	                    }
	                },{
	                    extend: 'csv',
	                    title: 'csv',
	                    footer: footer_reqd,
	                    exportOptions: {
	                    	columns: ['th:not(.noExport)']
	                    }
	                }, {
	                    extend: 'print',
	                    title: 'print',
	                    footer: footer_reqd,
	                    exportOptions: {
	                    	columns: ['th:not(.noExport)']
	                    }
	                }
		           ],
		           "aaSorting": []
		       });
		
		       $('#panel-tabletools .panel-ctrls').append($('.dataTables_filter').addClass("pull-right"));
		       $('#panel-tabletools .panel-ctrls .dataTables_filter').find("label").addClass("panel-ctrls-center");
		       $('#panel-tabletools .panel-ctrls').append("<i class='separator pull-right '></i>");
		   
		    	
		       $('#panel-tabletools .panel-ctrls').append($('.dataTables_length').addClass("pull-right"));
		       $('#panel-tabletools .panel-ctrls .dataTables_length label').addClass("mb0");
		       $('#panel-tabletools .panel-ctrls').append("<i class='separator pull-right '></i>");
		     
		       $( table.buttons().container()).appendTo('#panel-tabletools .panel-ctrls').addClass("pull-right mt10");
		   
		   	
		       $('#panel-tabletools .panel-footer').append($(".dataTable+.row"));
		       $('.dataTables_paginate>ul.pagination').addClass("pull-right");
			  
			   return table;
	  };
	  
	  $rootScope.multiplebindDatatable = function(tableid,pannelid,id){
		  	if($(tableid).hasClass('initialized')) {
		  		return;
		  	}
		   	$rootScope.table = $(tableid).not('.initialized').addClass('initialized').DataTable();		   
		       //DOM Manipulation to move datatable elements integrate to panel
		   	new $.fn.dataTable.Buttons( $rootScope.table, {
		            "buttons": [
		               "excel",
		               "csv",
			       "print",
		           ],
		           "aaSorting": []
		       });
		   	   
		   	   $(pannelid+' .panel-ctrls').append($('#tabletools'+id+'_filter').addClass("pull-right"));
		       $(pannelid+' .panel-ctrls #tabletools'+id+'_filter').find("label").addClass("panel-ctrls-center");
		       $(pannelid+' .panel-ctrls').append("<i class='separator pull-right '></i>");
		   
		   	
		       $(pannelid+' .panel-ctrls').append($('#tabletools'+id+'_length').addClass("pull-right"));
		       $(pannelid+' .panel-ctrls #tabletools'+id+'_length label').addClass("mb0");
		       $(pannelid+' .panel-ctrls').append("<i class='separator pull-right '></i>");
		   		   
		       $($rootScope.table.buttons().container()).appendTo(pannelid+' .panel-ctrls').addClass("pull-right mt10");
		   
		   	
		       $(pannelid+' .panel-footer').append($(".dataTable+.row"));
		       $('.dataTables_paginate>ul.pagination').addClass("pull-right");
	  };
		$scope.setStoreId = function(){
			console.log("Setting store id");
	  		var authData          = new Object();
	  		authData.token        = $cookies['xtoken'];
	  		authData.txn_type     = "S";
	  		authData.user_id      = $cookies['xuser_id'];
	  		authData.instn_id     = $cookies['xinstn_id'];
	  	    authData.store_id     = $("#myStore").val();
			//console.log(JSON.stringify(authData));
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
			$http({
	   	        method : "POST",
	   	        url : path+"/ProcessSetStoreId",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	       //console.log(JSON.stringify(response));
	   	    }, function myError(response) {
	   	    	//console.log("error");
	   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
	   	    });
	  };
	  $scope.getStoreId = function(){
	  		var authData          = new Object();
	  		authData.token        = $cookies['xtoken'];
	  		authData.txn_type     = "G";
	  		authData.user_id      = $cookies['xuser_id'];
	  		authData.instn_id     = $cookies['xinstn_id'];
			//console.log(JSON.stringify(authData));
			var arr=window.location.pathname.split('/');
		    var path='/'+arr[1];
			$http({
	   	        method : "POST",
	   	        url : path+"/ProcessGetStoreId",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	       //console.log(JSON.stringify(response));
			   $("#myStore").prop('value',response.data.store_id);
	   	    }, function myError(response) {
	   	    	//console.log("error");
	   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found  hidden").addClass("error-found ");
	   	    });
	  };
	  var mcc_code_ar = [];
	  $rootScope.get_merchant_category_code = function(id){
			if(mcc_code_ar.length != 0){
				id.autocomplete({
								'source':mcc_code_ar,
								});
				return ;
			}
			var obj               = Object.create(null);
			obj.fetch_for = "ALL";
			obj.refercence_code = "000";
			var arr=window.location.pathname.split('/');
			var path='/'+arr[1];
			$http({
				method : "POST",
				url : path+"/autosuggest/detail/fetch",
				data : JSON.stringify(obj),
				dataType: 'json'
			}).then(function mySucces(response) {
				console.log(JSON.stringify(response));
        var x= JSON.parse(response.data.refercence_value);
        $rootScope.mccCodes=x;
				var mcc_code = JSON.parse(response.data.refercence_value);
				for(var i=0;i<mcc_code.length;i++){
					//console.log(mcc_code[i]);
					mcc_code_ar.push({label:' '+mcc_code[i].key+' '+mcc_code[i].value+' ',value: mcc_code[i].key});
				}
				//console.log(mcc_code_ar);
				id.autocomplete({
								'source':mcc_code_ar,
								});
				//return mcc_code_ar;
			},function myError(response) {
				console.log(JSON.stringify(response));
			});
	  };
    $rootScope.get_empIdNameData = function(){
      var obj      = Object.create(null);
			var arr=window.location.pathname.split('/');
			var path='/'+arr[1];
			$http({
				method : "POST",
				url : path+"/get/empIdNameRecord",
				data : JSON.stringify(obj),
				dataType: 'json'
			}).then(function mySucces(response) {
				//console.log("emp data"+JSON.stringify(response));
        $rootScope.empData=response.data.empRecord;
			},function myError(response) {
				console.log(JSON.stringify(response));
			});
	  };
	  $(function(){
		        var date = new Date();
		  		var authData          = new Object();
		        $rootScope.all_stores = [];
				var obj               = Object.create(null);
				obj.msgOriginator     = "D";
				obj.msgType           = "R";
				obj.token             = $cookies['xtoken'];
				obj.txnType           = "L";
				obj.userId            = $cookies['xuser_id'];
				obj.instnId           = $cookies['xinstn_id'];
				authData.date         = $rootScope.formatDate(date,"MMdd");
				authData.time         = $rootScope.formatDate(date,"HHmmss"); 
				authData.stan         = ""+(Math.floor(Math.random() * 900000) + 100000);
				//console.log(JSON.stringify(obj));
				var arr=window.location.pathname.split('/');
			    var path='/'+arr[1];
				$http({
		   	        method : "POST",
		   	        url : path+"/merchant/details",
		   	        data : JSON.stringify(obj),
		   	        dataType: 'json'
		   	    }).then(function mySucces(response) {
		    		if(response.data != undefined){
		    			$rootScope.merchant_disabled = response.data.disabled;
		    			$rootScope.subvent = (response.data.subVent == "Y") ? true:false;
		    			$rootScope.confirm_id_required = (response.data.confirm_id_reqd == "Y") ? true:false;
					//console.log("TEST"+JSON.stringify(response));
					//console.log("TEST"+response.data.split_instr_enabled);
					split_instr_enabled = response.data.split_instr_enabled;
	   	        		$("#errorBox").html(" "+response.data.responseMsg);
				}
		   	        if(response.data.storeList != undefined && response.data.storeList.length > 0) {
		   	        	$timeout(function(){
		   	        		for(var i=0 ; i<response.data.storeList.length ; i++ ) {
			   	        		$rootScope.all_stores.push({"id":"","name":""});
			   	        		$rootScope.all_stores[i].id = response.data.storeList[i].store_id;
			   	        		$rootScope.all_stores[i].name = response.data.storeList[i].store_name;
							  
			   	        	}
		   	        		if(response.data.storeList.length == 1)
		   	        			$("#myStore").prop('value',$rootScope.all_stores[0].id);
		   	        		else
		   	        		    $scope.getStoreId();
		   	        		/*
		   	        		//console.log(localStorage.getItem("defaultOperator") + "  typeof = " + typeof parseInt(localStorage.getItem("defaultOperator")));
							  if(localStorage.getItem("defaultOperator") != null && localStorage.getItem("defaultOperator") != '') {
								  $("select").prop("selectedIndex", parseInt(localStorage.getItem("defaultOperator"))+1);
							  }else{
								  $("select").prop("selectedIndex", 1);
							  }
							  */
		   	        	});
		   	        }
		   	    }, function myError(response) {
		   	    	$("#errorBox").html("<i class='fa fa-warning'></i>"+" Internal Server Error!").removeClass("success-found hidden").addClass("error-found ");
		   	    	//console.log(JSON.stringify(response));
		   	    });
	  });
  /*	if(document.referrer == undefined || document.referrer == "" || document.referrer == null ||  document.referrer.indexOf('login.html') === -1 ) {
    	$scope.logoutUser();
		} */
		if(document.referrer == undefined || document.referrer == "" || document.referrer == null ) {
			$scope.logoutUser();
		}
		$scope.timeToSend = new Date().getTime();
		$scope.search_str = [];
	    $rootScope.SearchMerchant = function(x,fun_sucess,fun_failure){
			$rootScope.merchantList = [];
			x = x.toUpperCase();
			console.log("ENTRY"+x);
			for(var i=0;i<$scope.search_str.length;i++){
					if(x.includes($scope.search_str[i])){
						if(typeof fun_sucess == "function"){
							fun_sucess($rootScope.dataX);
						}
							return;
					}
			}
			if( x == null || x == "" || x.length < 2 || 2000 > (new Date().getTime() - $scope.timeToSend)){
				if(typeof fun_sucess == "function"){
							fun_sucess($rootScope.dataX);
				}
				return;
			}
			console.log($scope.search_str);
			$scope.timeToSend = new Date().getTime();
			$scope.search_str.push(x);
			var authData         = new Object();
	  		authData.token       = $cookies['xtoken'];
	  		authData.userId      = $cookies['xuser_id'];
	  		authData.instnId     = $cookies['xinstn_id'];
			authData.fmtUserId   =  $cookies['xfmt_usr_id'];
			authData.merchantName  = x;
			authData.searchType		 =	"I";			
			var arr=window.location.pathname.split('/');
			//console.log(authData.toString());
		    var path='/'+arr[1];
			$http({
	   	        method : "POST",
	   	        url : path+"/merchant/info",
	   	        data : JSON.stringify(authData),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response){
					$scope.loading = false;
					if(response.data.respCode == "0000"){
					var merch = response.data.id_and_name;
					console.log("Pass1"+merch);
					if(merch != null){
					for(var i=0;i<merch.length;i++){
						var obj 		= new Object();
						var new_item = merch[i].split(",")[0] + ' ' + merch[i].split(",")[1];
						$rootScope.dataX.indexOf(new_item) == -1 ? $rootScope.dataX.push(new_item):console.log("This item already exists");
						$rootScope.merchantList.push( merch[i].split(",")[1] + ' ' + merch[i].split(",")[0]);
					}
				}
				if(typeof fun_sucess == "function"){
					fun_sucess($rootScope.dataX);
				}
				console.log($rootScope.merchantList);
				return $scope.merchantList;
			}
			return [];
	   	    }, function myError(response) {
						if(typeof fun_failure == "function"){
							fun_sucess(response);
						}
						return [];
	   	    });
		};
		$rootScope.CommonServerCall = function(json_object,url,fun_sucess,fun_failure){
			displayOverlay();
			var arr=window.location.pathname.split('/');
			var path='/'+arr[1];
			$http({
				method : "POST",
				url : path+url,
				data : JSON.stringify(json_object),
				dataType: 'json'
			}).then(function onSucces(response){
					fun_sucess(response.data);
					hideOverlay();
				}, function onError(response){
					fun_failure(response.data);
					hideOverlay();
				});
		};
    //TODO revisit the whole function. The function cannot undergo changes for screen specific requirements.
		$rootScope.fetchSubPartyList = function(scope,fieldId,errorBox,fieldModel,loaderModel,defOffsetCb,disableFlag){
			if(isEmpty($rootScope.partiesFetched) || $rootScope.partiesFetched ==false){
				var fetchPartiesData 			 = Object.create(null);
		        var arr 						 = window.location.pathname.split('/');
		        var path 						 = '/' + arr[1];
		        $rootScope.parties 				 = [];
		        $rootScope.partyDueDateOffsetMap = Object.create(null);
		        $rootScope.partyName 			 = Object.create(null);
		        $rootScope.partiesFetching       = true; 
		        scope[loaderModel] =  true;
		        $http({
		            method: "POST",
		            url: path + "/sub/party/list",
		            data: JSON.stringify(fetchPartiesData),
		            dataType: 'json'
		        }).then(function onSucces(response) {
		        	//console.log(JSON.stringify(response));
					if(response.data.resp_code == "7000") {
						var partiesData = response.data.requests;
						$rootScope.subParties = partiesData;
						for(var i in partiesData){
							$rootScope.partyDueDateOffsetMap[partiesData[i].party_instn_id] = partiesData[i].due_date_offset;
							$rootScope.partyName[partiesData[i].party_instn_id] = partiesData[i].party_name;
							$rootScope.parties.push(partiesData[i].party_instn_id+"-"+partiesData[i].ext_id+"-"+partiesData[i].party_name);
						}
					}else if(response.data.resp_code == "7640") {
						if(isEmpty($rootScope.institutionName)){
							//This is just an exceptional conditional handle when page is refreshed  
							$timeout(function(){
								$rootScope.partyDueDateOffsetMap[$cookies['xinstn_id']] = "30";
								$rootScope.partyName[$cookies['xinstn_id']] = $rootScope.institutionName;
								$rootScope.parties.push($cookies['xinstn_id']+"-"+$rootScope.institutionName);
								$rootScope.partiesFetched 		 = true;
								$rootScope.partiesFetching       = false;
								$rootScope.SubPartyFetchPostProcess(scope,fieldId,errorBox,fieldModel,loaderModel,defOffsetCb,disableFlag);
							},2000);
							return;
						}else{
							$rootScope.partyDueDateOffsetMap[$cookies['xinstn_id']] = "30";
							$rootScope.partyName[$cookies['xinstn_id']] = $rootScope.institutionName;
							$rootScope.parties.push($cookies['xinstn_id']+"-"+$rootScope.institutionName);
						}
					}
					$rootScope.SubPartyFetchPostProcess(scope,fieldId,errorBox,fieldModel,loaderModel,defOffsetCb,disableFlag);
					$rootScope.partiesFetched 		 = true;
					$rootScope.partiesFetching       = false; 
					return;
		        }, function onError(response) {
		        	scope[loaderModel] =  false;
		        });
			}else if($rootScope.partiesFetching){
				$timeout(function(){
					console.log("got  up from sleep");
					scope[loaderModel] =  true;
					$rootScope.fetchSubPartyList(scope,fieldId,errorBox,fieldModel,loaderModel,defOffsetCb,disableFlag);
				},1000)
			}else{
				$rootScope.SubPartyFetchPostProcess(scope,fieldId,errorBox,fieldModel,loaderModel,defOffsetCb,disableFlag);
			}
		}
		
		
		$rootScope.SubPartyFetchPostProcess = function(scope,fieldId,errorBox,fieldModel,loaderModel,defOffsetCb,disableFlag){
			if($rootScope.parties.length==0){
				scope[loaderModel] =  false;
				$("#"+errorBox).html(get_formatted_data("No Sub parties assigned to you",MESSAGE, '',FAILURE)).removeClass("success-found  hidden").addClass("error-found ");
			}else if($rootScope.parties.length==1){
				scope[loaderModel] =  false;
				if(!isEmpty(fieldId)){
					if(!isEmpty(disableFlag)){
						scope[disableFlag] = true;	
					}
					$("#"+fieldId).prop('disabled', true);
					$("#"+fieldId).val($rootScope.parties[0]);
				}
				if(!isEmpty(fieldModel)){
					scope[fieldModel] =  $rootScope.parties[0];
				}
				if(!isEmpty(defOffsetCb)){
					defOffsetCb();
				}
			}else{
				$("#"+fieldId).autocomplete({
		            source: $rootScope.parties,
		            minlength: 2
		        });
				scope[loaderModel] =  false;
			}
			return;
		}
		
		$rootScope.returnSubPartyInstnIdFromStr = function (subPartyString){
			if(isEmpty(subPartyString)){
				return "";
			}
			return subPartyString.split("-")[0];
		}
		jQuery.extend( jQuery.fn.dataTableExt.oSort, {
	   		 "date-time-sort-pre": function ( a ) {
	   		    if (a == null || a == '') {
	   		      return 0;
	   		    }
	   		    var date = a.replace(/<\/?[^>]+(>|$)/g, "");
	  		    console.log(getDateFromFormat(date,'dd/MM/yyyy HH:mm:ss'));
	   		    return getDateFromFormat(date,'dd/MM/yyyy HH:mm:ss');
	   		  }
	    });
		
		jQuery.extend( jQuery.fn.dataTableExt.oSort, {
	   		 "date-sort-pre": function ( a ) {
	   		    if (a == null || a == '') {
	   		      return 0;
	   		    }
	   		    var date = a.replace(/<\/?[^>]+(>|$)/g, "");
	  		    console.log(getDateFromFormat(date,'dd/MM/yyyy'));
	   		    return getDateFromFormat(date,'dd/MM/yyyy');
	   		  }
	    });
		/*Created a JSON object to store data that is needed to be passed between screens.
			The controller storing the data has to ensure the uniqueness of the key.
		*/
		$rootScope._sharedDataObj;
		if (null === $rootScope._sharedDataObj || typeof($rootScope._sharedDataObj) === 'undefined') {
			$rootScope._sharedDataObj = {};
		}
		$rootScope.storeData = function(key, value) {
			$rootScope._sharedDataObj[key] = value;
		};
		
		$rootScope.retrieveData = function(key) {
			return $rootScope._sharedDataObj[key];
		};
		
		$rootScope.clearData = function(key) {
			delete $rootScope._sharedDataObj[key];
		};
		$rootScope.checkData = function(key) {
			if($rootScope._sharedDataObj[key] == null || $rootScope._sharedDataObj[key] == undefined){
				return false;
			}else{
				return true;
			} 
		};
		
		$rootScope.fetchAgentList = function(scope, fieldId, errorBox, fieldModel, loaderModel) {
			if(isEmpty($rootScope.agentsFetched) || $rootScope.agentsFetched == false){
				scope[loaderModel] = true;
				$scope.fetchAgentData = {};
				$scope.fetchAgentData.inclRoles = "003";
				$scope.fetchAgentData.merchantId = $cookies['xinstn_id'];
				$rootScope.agentsFetching = true; 
				var arr = window.location.pathname.split('/');
				var path = '/' + arr[1];
				$rootScope.agentList = [];
				$http({
						method : "POST",
						url : path + "/fetch/users",
						data : JSON.stringify($scope.fetchAgentData),
						dataType : 'json'
						}).then(function onSuccess(response) {
							if (response.data.respCode == "7000") {
								var agentData = response.data.users_list;
								for (var i in agentData) {
									$rootScope.agentList.push(agentData[i].fmt_user_id);
								}
							}	
							$rootScope.SubAgentFetchPostProcess(scope, fieldId, errorBox, fieldModel, loaderModel);
							$rootScope.agentsFetched 		 = true;
							$rootScope.agentsFetching       = false; 
							return;
						}, function onError(response) {
							scope[loaderModel] = false;
					});
			}else if($rootScope.agentsFetching){
				$timeout(function(){
					console.log("got up from sleep");
					scope[loaderModel] =  true;
					$rootScope.fetchAgentList(scope, fieldId, errorBox, fieldModel, loaderModel);
				},1000)
			}else{
				$rootScope.SubAgentFetchPostProcess(scope, fieldId, errorBox, fieldModel, loaderModel);
			}
		}
		
		$rootScope.SubAgentFetchPostProcess = function(scope, fieldId, errorBox, fieldModel, loaderModel){
			$("#" + fieldId).autocomplete({
				source : $rootScope.agentList,
				minlength : 2
			});
			scope[loaderModel] = false;
			return;
		}
		
		 $rootScope.isBuyerLoggedIn = function(scope, buyer_flag) {
			 if($cookies['instn_class'] == '14'){
				 scope[buyer_flag] = true;
			 } else {
				 scope[buyer_flag] = false;
			 }	 
		 }
						
  }]);