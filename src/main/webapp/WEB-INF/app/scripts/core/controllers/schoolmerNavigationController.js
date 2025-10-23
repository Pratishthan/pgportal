angular
    .module('theme.core.navigation_controller', ['theme.core.services'])
    .controller('NavigationController', ['$scope', '$location', '$timeout', function($scope, $location, $timeout) {
        'use strict';
        $scope.menu = [{
                label: 'Dashboard',
                iconClasses: 'fa fa-home',
                url: '#/School_index',
            }, {
                label: 'Transaction Reports',
                iconClasses: 'fa fa-columns',
                children: [{
                    label: 'All ',
                    url: '#/STran?status=A',
                }, {
                    label: 'Successful',
                    url: '#/STran?status=C',
                }, {
                    label: 'Failed',
                    url: '#/STran?status=F',
                }, {
                    label: 'Pending',
                    url: '#/STran?status=I',
                }, {
                    label: 'Reversed',
                    url: '#/STran?status=R',
                }, {
                    label: 'Expired',
                    url: '#/STran?status=E',
                }, {
                    label: 'Others',
                    url: '#/STran?status=G',
                }, {
                    label: 'Unclaimed',
                    url: '#/STran?status=U',
                }]
            },
            {
                label: 'Request Payment',
                iconClasses: 'fa fa-send',
                url: '#/School_pay_request',
            }, {
                label: 'Multiple Payments',
                iconClasses: 'fa fa-send',
                children: [{
                    label: 'Create Multiple Fees Req.',
                    url: '#/schoolbulkFeeGenerate'
                },  {
                    label: 'Pending Bulk Fee Request',
                    url: '#/CheckPendingBulkRequest'
                },{
                    label: 'Upload Bulk Fee Request',
                    url: '#/schoolbulk_upload'
                }, {
                    label: 'Process Multiple Fee Req',
                    url: '#/school_PB_pay',
                }, {
                    label: 'Failed Multiple Fee Req',
                    url: '#/FailedBulkRequest',
                }]
            }, {
                label: 'Payout',
                iconClasses: 'fa fa-history',
                children: [{
                    label: 'Payout-History',
                    url: '#/merPayoutTranHistory',
                }, {
                    label: 'Payout Transaction',
                    url: '#/payout_tran_merch',
                }]
            }, {
                label: 'View Student Data',
                iconClasses: 'fa fa-users',
                url: '#/ViewStudentData',
            }, {
                label: 'Student Creation',
                iconClasses: 'fa fa-upload',
                url: '#/student_data_upload',
            }, {
                label: 'Reversal Management',
                iconClasses: 'fa fa-undo',
                url: '#/merReversal'
            }, {
                label: 'School Data Setup',
                iconClasses: 'fa fa-database',
                children: [{
                    label: 'Standards List',
                    url: '#/UpdateStds',
                }, {
                    label: 'Sections List',
                    url: '#/UpdateSects',
                }, {
                    label: 'Fee Types List',
                    url: '#/UpdateFeeTypes',
                }, {
                    label: 'Fee Templates',
                    url: '#/UpdateFeeTemps',
                },{
                	label: 'School Logo Upld',
                    url: '#/merchant_image_upload',
                }]
            }/*, {
                label: 'Keys Management',
                iconClasses: 'fa fa-key',
                url: '#/key_pair',
            }*/
        ];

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