angular
    .module('theme.core.navigation_controller', ['theme.core.services'])
    .controller('NavigationController', ['$rootScope','$scope', '$location', '$timeout', '$cookies', function($rootScope,$scope, $location, $timeout, $cookies) {
        'use strict';
        if ($cookies['force_password_change'] == 'false') {
            console.log("fetching menu list");
            $scope.menu = [{
                    label: 'Dashboard',
                    iconClasses: 'fa fa-home',
                    url: '#/aggr_dash',
                },
                {
                    label: 'Merchant Search',
                    iconClasses: 'fa fa-search',
                    url: '#/merchant_search?data=1'
                }, {
                    label: 'Transaction Reports',
                    iconClasses: 'fa fa-columns',
                    html: '<span class="badge badge-info"></span>',
                    children: [{
                        label: 'All ',
                        url: '#/aggrTran?status=A',
                    }, {
                        label: 'Expired',
                        url: '#/aggrTran?status=E',
                    }, {
                        label: 'Failed',
                        url: '#/aggrTran?status=F',
                    }, {
                        label: 'Pending',
                        url: '#/aggrTran?status=I',
                    }, {
                        label: 'Reversed',
                        url: '#/aggrTran?status=R',
                    }, {
                        label: 'Successful',
                        url: '#/aggrTran?status=C',
                    }, {
                        label: 'Split Instruction',
                        url: '#/split_tran_a',
                    }]
                }, {
                    label: 'Request Payment',
                    iconClasses: 'fa fa-rocket',
                    url: '#/pay_request_aggr'
                }, {
                    label: 'Payout',
                    iconClasses: 'fa fa-history',
                    children: [{
                        label: 'Payout-History',
                        url: '#/payout_tran_hisA',
                    }, {
                        label: 'Payout Transaction',
                        url: '#/payout_tranA',
                    }]
                }, {
                    label: 'Payout',
                    iconClasses: 'fa fa-plus-square',
                    children: [{
                        label: 'Bene Payout History',
                        url: '#/SplitPayoutHistory',
                    }, {
                        label: 'Bene Payout Transaction',
                        url: '#/bene_payout_transaction',
                    }]
                }, {
                    label: 'Bulk Collect',
                    iconClasses: 'fa fa-upload',
                    children: [{
                        label: 'Upload',
                        url: '#/BulkCollectPay',
                    }, {
                        label: 'Upload Status',
                        url: '#/BRLlisitngAndVerProc?evt_id=BCP',
                    }]
                }
            ];
        } else {
            $scope.menu = [];
        }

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

        $scope.openItems = [];
        $scope.selectedItems = [];
        $scope.selectedFromNavMenu = false;

        $scope.select = function(item) {
	       	 if(!isEmpty(item.url)){
	     		   $rootScope.selectedMenuName  = item.label;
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