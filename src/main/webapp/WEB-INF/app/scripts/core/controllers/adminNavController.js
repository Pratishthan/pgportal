angular
  .module('theme.core.navigation_controller', ['theme.core.services'])
  .controller('NavigationController', ['$scope', '$location', '$timeout', function($scope, $location, $timeout) {
    'use strict';
    $scope.menu = [{
        label: 'Home',
        iconClasses: 'fa fa-home',
        url: '#/homeAdmin'
    },{
        label: 'Integration Kit',
        iconClasses: 'fa fa-cubes',
        url: '#/integration_kit'
    },{
        label: 'Merchant Info',
        iconClasses: 'fa fa-user',
        url: '#/merchantInfo'
    },{
        label: 'Keys Management',
        iconClasses: 'fa fa-key',
        url: '#/key_pair',
    },{
    	label: 'Customisation Options',
        iconClasses: 'fa fa-dashboard',
        children: [{		
                        label: 'Merchant Image Upload',
               			url: '#/merchant_image_upload'
                    }]
    },{
        label: 'User Management',
        iconClasses: 'fa fa-users',
        children: [{		
                        label: 'Users List',
               			url: '#/UsersListing',
                    },{
                        label: 'Create User',
                        url: '#/UserCreationView',
                    },
                     {
                        label: 'Failed',
                        url: '#/FailedBulkCreateUsers',
                    }
                ]
        },{
        label: 'EasyPay Services',
        iconClasses: 'easyPayIcon',
      	url: '#/EasyPayView'
      },{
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
      ]}
      ];
      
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

    
      setParent($scope.menu, null);
    
      var dLinkLabels = ['T&C','Terms of Sales Policy','Grievance Policy','Security Policy','Merchant License'];
    
      $scope.openItems = []; $scope.selectedItems = []; $scope.selectedFromNavMenu = false;
    
      var directLinks = function(item){
        if(dLinkLabels.includes(item.label)){
            return true;
        }else{
            return false;
        }
    }
    
    $scope.select = function(item) {
    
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

    $scope.$on('$routeChangeSuccess', function() {
        console.log("Route Change Success");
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
