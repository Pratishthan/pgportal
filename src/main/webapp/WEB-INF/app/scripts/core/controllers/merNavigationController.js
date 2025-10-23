angular
  .module('theme.core.navigation_controller', ['theme.core.services'])
  .controller('NavigationController', ['$rootScope','$scope', '$location', '$timeout','$cookies','$http','$theme', function($rootScope,$scope, $location, $timeout,$cookies,$http,$theme) {
    'use strict';
	$scope.getWalletBalance = function(){
		console.log("INSTITUTION CLASS" + $rootScope.p_instnClass);
		if($rootScope.p_instnClass == '14'){
			$rootScope.CommonServerCall(Object.create(null),'/funds/transfer/balance', $scope.SucessWalletBalance, $scope.failed);
		}
	}
	$scope.SucessWalletBalance = function(response){
		console.log("Wallet Balance"+JSON.stringify(response));
		$rootScope.p_instnBalance = $rootScope.changeCurrencyFormat(response.balance,AMOUNT);
	}
var TermsAndLicenseMenu={
        label: 'Terms and Licenses',
        iconClasses: 'fa fa-link',
        children: [
               			{
               				label: 'T&C'
               			},{
               				label: 'Terms of Sales Policy'
               			},
               			 {
               				label: 'Grievance Policy'
               			},
               			 {
               				label: 'Security Policy'
               			},{
               				label: 'Merchant License'
               			}
      ]};
      $scope.hello = function(){console.log("HEllo");}
           var Dlinks = [
                    			{
                    				label: 'T&C',
                    				url: 'https://www.fonepaisa.com/policies/terms-and-conditions'
                    			},{
                    				label: 'Terms of Sales Policy',
                    				url: 'https://www.fonepaisa.com/policies/terms-of-sales-policy'
                    			},{
                    				label: 'Grievance Policy',
                    				url: 'https://www.fonepaisa.com/policies/grievance-policy'
                    			},{
                    				label: 'Security Policy',
                    				url: 'https://www.fonepaisa.com/policies/security-policy'
                    			},{
                    				label: 'Merchant License',
                    				url: "https://www.fonepaisa.com/merchant/agreement.html"
                    			}
           ];
             $scope.menuTnC = [{
             label: 'Terms and Licenses',
             iconClasses: 'fa fa-link',
             children: [
                    			{
                    				label: 'T&C'
                    			},{
                    				label: 'Terms of Sales Policy'
                    			},
                    			 {
                    				label: 'Grievance Policy'
                    			},
                    			 {
                    				label: 'Security Policy'
                    			},{
                    				label: 'Merchant License'
                    			}]}];
    var setParent = function(children, parent) {
      angular.forEach(children, function(child) {
        child.parent = parent;
        if (child.children !== undefined) {
          setParent(child.children, child);
        }
      });
    };

    $scope.findItemByUrl = function(children, url) {
      for (var i = 0, length = children.length; i < length; i++) {
        if (children[i].url && children[i].url.replace('#', '') === url) {
          return children[i];
        }
        if (children[i].children !== undefined) {
          var item = $scope.findItemByUrl(children[i].children, url);
          if (item) {
            return item;
          }
        }
      }
    };

    //setParent($scope.menu, null);
var dLinkLabels = ['T&C','Terms of Sales Policy','Grievance Policy','Security Policy','Merchant License'];
var directLinks = function(item){
        if(dLinkLabels.includes(item.label)){
            return true;
        }else{
            return false;
        }
    }
    $scope.openItems = []; $scope.selectedItems = []; $scope.selectedFromNavMenu = false;

    $scope.select = function(item) {
	 if(!isEmpty(item.url)){
		$rootScope.selectedMenuName  = item.label;
	  }
      if(dLinkLabels.includes(item.label)){
         var s_item = search(item.label , Dlinks);
            window.open(s_item.url , '_blank');
         return;
     }
      // close open nodes
      if (item.open) {
        item.open = false;
        return;
      }
      for (var i = $scope.openItems.length - 1; i >= 0; i--) {
        $scope.openItems[i].open = false;
      }
      $scope.openItems = [];
      var parentRef = item;
      while (parentRef !== null) {
        parentRef.open = true;
        $scope.openItems.push(parentRef);
        parentRef = parentRef.parent;
      }

      // handle leaf nodes
      if (!item.children || (item.children && item.children.length < 1)) {
        $scope.selectedFromNavMenu = true;
        for (var j = $scope.selectedItems.length - 1; j >= 0; j--) {
          $scope.selectedItems[j].selected = false;
        }
        $scope.selectedItems = [];
        parentRef = item;
        while (parentRef !== null) {
          parentRef.selected = true;
          $scope.selectedItems.push(parentRef);
          parentRef = parentRef.parent;
        }
      }
	  //console.log($theme.get('leftbarCollapsed'));
	  console.log(item.url);
	  if(!$theme.get('leftbarCollapsed') && !isEmpty(item.url)){
		  $scope.toggleLeftBar();
	  }
    };
    function search(nameKey, myArray){
          for (var i=0; i < myArray.length; i++) {
          if (myArray[i].label === nameKey) {
             return myArray[i];
          }
       }
    }
          $scope.selectTnC = function(item) {
                var s_item = search(item.label , Dlinks);
                window.open(s_item.url , '_blank');
    };

    $scope.highlightedItems = [];
    var highlight = function(item) {
      var parentRef = item;
      while (parentRef !== null) {
        if (parentRef.selected) {
          parentRef = null;
          continue;
        }
        parentRef.selected = true;
        $scope.highlightedItems.push(parentRef);
        parentRef = parentRef.parent;
      }
    };

    var highlightItems = function(children, query) {
      angular.forEach(children, function(child) {
        if (child.label.toLowerCase().indexOf(query) > -1) {
          highlight(child);
        }
        if (child.children !== undefined) {
          highlightItems(child.children, query);
        }
      });
    };

    // $scope.searchQuery = '';
    $scope.$watch('searchQuery', function(newVal, oldVal) {
      var currentPath = '#' + $location.path();
      if (newVal === '') {
        for (var i = $scope.highlightedItems.length - 1; i >= 0; i--) {
          if ($scope.selectedItems.indexOf($scope.highlightedItems[i]) < 0) {
            if ($scope.highlightedItems[i] && $scope.highlightedItems[i] !== currentPath) {
              $scope.highlightedItems[i].selected = false;
            }
          }
        }
        $scope.highlightedItems = [];
      } else
      if (newVal !== oldVal) {
        for (var j = $scope.highlightedItems.length - 1; j >= 0; j--) {
          if ($scope.selectedItems.indexOf($scope.highlightedItems[j]) < 0) {
            $scope.highlightedItems[j].selected = false;
          }
        }
        $scope.highlightedItems = [];
        highlightItems($scope.menu, newVal.toLowerCase());
      }
    });

    $scope.child_json = function(response) {
      var child = new Object();
      	for (var i = 0; i < response.menus.length; i++) {
      		var pid = response.menus[i].pid == null? "NULL": response.menus[i].pid;
    	  		if (child[pid] == null || child[pid] == undefined) {
    	  			child[pid] = [];
    	  	}
    	  	child[pid].push(response.menus[i].menuId);
      	}
      	return child;
    };
     $scope.pre_menu_json = function(response) {
    	 var  pre_menu = new Object();
    	 	for(var i=0;i<response.menus.length;i++) {
    	 		var obj = {
    	 				label: response.menus[i].menuName,
                        iconClasses:response.menus[i].icon,
                        url: response.menus[i].menuUrl,
                        seqId:response.menus[i].seqId,
                        children:[]   
                        };
              	pre_menu[response.menus[i].menuId]=obj;
    	 	}
    	 		pre_menu.NULL = {children: []};
    	return  pre_menu;
};
    var visited = {};
    $scope.getMenuList = function(){
		var authData         = new Object();
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
	    console.log("path is :"+path);
		$http({
   	        method : "POST",
   	        url : path+"/get/menuList",
   	        data : JSON.stringify(authData),
   	        dataType: 'json'
   	    }).then(function mySucces(response){
				if(response.data.respCode == "0000"){
					console.log("response from fetch menu list "+JSON.stringify(response.data));
          $rootScope.p_role=response.data.role;
          $rootScope.udf_role=response.data.udf_role;
          $rootScope.p_instnClass =response.data.instnClass;
		      $scope.getWalletBalance();
          console.log("role is:::::"+$rootScope.p_role);
          console.log("instn class is:::::"+$rootScope.p_instnClass);
             var x=[];
         for(var i=0; i<response.data.menus.length; i++){
           if((response.data.menus[i]).panelId == '1'){
              x.push(response.data.menus[i]);
            }
         }
         response.data.menus=x;
        //console.log("response data in mernavcontroller::"+JSON.stringify(response.data));
					$rootScope.pre_menu=$scope.pre_menu_json(response.data);
					console.log("pre_menu \n: :"+JSON.stringify($rootScope.pre_menu));
					var child = $scope.child_json(response.data);
					console.log("child is \n : :"+JSON.stringify(child));
					for (var i =0; i < response.data.menus.length; i++){
							visited[response.data.menus[i].menuId]=false;
					}
					console.log("flags value are ::"+JSON.stringify(visited));
				$scope.doBFS = function(menu_id, visited) {
					var x =$rootScope.pre_menu[menu_id];
					var  authData = new Object();
					if(x.label!=null)
						authData.label=x.label;
					if(x.iconClasses!=null)
						authData.iconClasses=x.iconClasses;
					if(x.url!=null)
						authData.url=x.url;
					//        authData.seqId=x.seqId; 
					var node =authData;
					//       var node = pre_menu[menu_id];
					console.log(JSON.stringify(node));
					visited[menu_id] = true;
					if(child[menu_id] == null || child[menu_id] == undefined || child[menu_id].length == 0) {
						console.log("inside null");
          return node;
				}
					console.log("child array for " + menu_id + " : " + JSON.stringify(child[menu_id]));
					for(var i = 0; i < child[menu_id].length; i++) {
						if(visited[child[menu_id][i]] == false) {
							console.log("called bfs for " + child[menu_id][i]);
						if(node.children == null || node.children == undefined)
							node.children=[];
              node.children.push($scope.doBFS(child[menu_id][i], visited));
						}
					}
     return node;     
		}; 
			var menu_global = $scope.doBFS("NULL", visited);
			$scope.menu=menu_global.children;
      if($rootScope.p_role == '004'){
        $scope.menu.push(TermsAndLicenseMenu);
      }
      console.log("final json is::"+JSON.stringify($scope.menu));
			setParent($scope.menu, null);
			}
   	    }, function myError(response) {
   	    	$("#errorBox").html("Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
   	    });
};
	if($cookies['force_password_change'] == 'false'){
		console.log("fetching menu list");
		$scope.getMenuList();
	}
    $scope.$on('$routeChangeSuccess', function() {
      if ($scope.selectedFromNavMenu === false) {
        var item = $scope.findItemByUrl($scope.menu, $location.path());
        if (item) {
          $timeout(function() {
            $scope.select(item);
          });
        }
      }
      $scope.selectedFromNavMenu = false;
      $scope.searchQuery = '';
    });
  }]);