angular.module('theme.demos.menuPermission', ['dndLists'])
	.controller('menuPermissionController', ['$scope', '$theme', '$http', '$cookies', '$rootScope', '$timeout', '$route', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $theme, $http, $cookies, $rootScope, $timeout, $route, DTOptionsBuilder, DTColumnDefBuilder) {

	$scope.panelName = ["Left panel", "Dashboard", "Shortcuts"];
	$scope.models = [{
			listName: "Available",
			avail: [],
			dragging: false
		},
		{
			listName: "Enabled",
			enable: [],
			dragging: false
		}
	];
	/**
	 * dnd-dragging determines what data gets serialized and send to the receiver
	 * of the drop. While we usually just send a single object, we send the array
	 * of all selected items here.
	 */
	$scope.getSelectedItemsIncluding = function(list, item) {
		item.selected = true;
		if (list.avail) {
			return list.avail.filter(function(item) {
				return item.selected;
			});
		} else {
			return list.enable.filter(function(item) {
				return item.selected;
			});
		}
	};
	/**
	 * We set the list into dragging state, meaning the items that are being
	 * dragged are hidden. We also use the HTML5 API directly to set a custom
	 * image, since otherwise only the one item that the user actually dragged
	 * would be shown as drag image.
	 */
	$scope.onDragstart = function(list, event) {
		list.dragging = true;
		if (event.dataTransfer.setDragImage) {
			var img = new Image();
			img.src = 'framework/vendor/ic_content_copy_black_24dp_2x.png';
			event.dataTransfer.setDragImage(img, 0, 0);
		}
	};
	/**
	 * In the dnd-drop callback, we now have to handle the data array that we
	 * sent above. We handle the insertion into the list ourselves. By returning
	 * true, the dnd-list directive won't do the insertion itself.
	 */
	$scope.onDrop = function(list, items, index) {
		angular.forEach(items, function(item) {
			item.selected = false;
		});
		if (list.avail) {
			list.avail = list.avail.slice(0, index)
				.concat(items)
				.concat(list.avail.slice(index));
		} else {
			list.enable = list.enable.slice(0, index)
				.concat(items)
				.concat(list.enable.slice(index));
		}
		return true;
	}
	/**
	 * Last but not least, we have to remove the previously dragged items in the
	 * dnd-moved callback.
	 */
	$scope.onMoved = function(list) {
		if (list.avail) {
			list.avail = list.avail.filter(function(item) {
				return !item.selected;
			});
		} else {
			list.enable = list.enable.filter(function(item) {
				return !item.selected;
			});
			  }
	};
	$scope.$watch('models', function(model) {
		$scope.modelAsJson = angular.toJson(model, true);
		console.log("modelAsJson  is ::" + $scope.modelAsJson);
		$scope.ourJson = JSON.parse($scope.modelAsJson);
		console.log("current user is::" + $scope.user);
		//  console.log("ourJson  is ::"+JSON.stringify($scope.ourJson));
		//  console.log("menu Enabled  in watch \n ::"+JSON.stringify($scope.menusEnabled));
		//  console.log("menu available in watch \n::"+JSON.stringify($scope.menusAvailable));
		$scope.finalJ = [];
		$scope.obj = new Object();

		function visitedEnable() {
			for (var i = 0; i < $scope.ourJson[1].enable.length; i++) {
				$scope.obj[$scope.ourJson[1].enable[i].menuId] = true;
			}
		}
		visitedEnable();
		console.log("visited json \n" + JSON.stringify($scope.obj));
		$scope.combined = new Object();

		function combineAvailEnable() {
			var i, j, k;
			for (i = 0; i < $scope.menusEnabled.length; i++) {
				$scope.combined[$scope.menusEnabled[i].menuId] = $scope.menusEnabled[i];
			}
			for (j = 0; j < $scope.menusAvailable.length; j++) {
				$scope.combined[$scope.menusAvailable[j].menuId] = $scope.menusAvailable[j];
			}
		}
		combineAvailEnable();
		console.log("combined enabled and available\n" + JSON.stringify($scope.combined));

		function recursiveMenu(en) {
			if (en == null || en.length == 0) {
				return;
				}
			console.log("length of en::" + en.length);
			$scope.temp = [];
			console.log("en is ::" + JSON.stringify(en));
			for (var i = 0; i < en.length; i++) {
				if (en[i] && en[i].pid != null) {
					if ($scope.obj[en[i].pid] != true) {
						$scope.obj[en[i].pid] = true;
						console.log("data \n" + $scope.combined[en[i].pid] + "\npid is ::" + en[i].pid);
						$scope.temp.push($scope.combined[en[i].pid]);
						$scope.finalJ.push($scope.combined[en[i].pid]);
					}
				} else {
					console.error("Some issue with processing of en obj");
				}
			}

			recursiveMenu($scope.temp);

		}
		//console.log("test::\n"+JSON.stringify(ourJson[1]));
		recursiveMenu($scope.ourJson[1].enable);
		for (var i = 0; i < $scope.finalJ.length; i++) {
			$scope.ourJson[1].enable.push($scope.finalJ[i]);
		}
		console.log("parents are::" + JSON.stringify($scope.finalJ));
		console.log("enabled with parents::" + JSON.stringify($scope.ourJson[1].enable));
		
		$scope.finalObj = new Object();
		$scope.finalObj.user_id = $scope.userPassed;
		$scope.finalObj.menus = []; //initialize this array
		for (var i = 0; i < $scope.ourJson[1].enable.length; i++) {
			if ($scope.ourJson[1] && $scope.ourJson[1].enable[i]) {
				$scope.obj1 = new Object();
				$scope.obj1.menuId = $scope.ourJson[1].enable[i].menuId;
				$scope.obj1.seqId = $scope.ourJson[1].enable[i].seqId;
				$scope.obj1.panelId = $scope.ourJson[1].enable[i].panelId;
				//$scope.finalObj.menus[i] = $scope.obj1;
				$scope.finalObj.menus.push($scope.obj1);
			} else {
				console.error("Some issue with processing of menu obj");
			}
		}
		console.log("last final json::" + JSON.stringify($scope.finalObj));
	}, true);
	$scope.models.enable = [];
	$scope.menusEnabled = [];
	$scope.menusAvailable = [];
	$scope.getAllowedAvailable = function(user_id, panel_id) {
		var reqData = new Object();
		reqData.userToBeSearched = user_id;
		$http({
			method: "POST",
			url: "/portal/available/enabled/menus",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function mySuccess(response) {
			if (response.data.respCode == "0000") {
				console.log("response from enabled available user list " + JSON.stringify(response.data));
				$scope.menusEnabled = response.data.enabled;
				$scope.menusAvailable = response.data.available;
				console.log("menu Enabled::" + JSON.stringify($scope.menusEnabled));
				console.log("menu available::" + JSON.stringify($scope.menusAvailable));
				var count = $scope.menusEnabled.length;
				var count1 = $scope.menusAvailable.length;
				if (panel_id == "1") {
					for (var i = 0; i < count; ++i) {
						if ($scope.menusEnabled[i].menuUrl != null && $scope.menusEnabled[i].panelId == "1") //add only those menu which have url
							$scope.models[1].enable.push($scope.menusEnabled[i]);
					}
					for (var i = 0; i < count1; ++i) {
						if ($scope.menusAvailable[i].menuUrl != null && $scope.menusAvailable[i].panelId == "1") //add only those menu which have url
							$scope.models[0].avail.push($scope.menusAvailable[i]);
					}
				}
				if (panel_id == "2") {
					for (var i = 0; i < count; ++i) {
						if ($scope.menusEnabled[i].panelId == "2") //add only those menu which have url
							$scope.models[1].enable.push($scope.menusEnabled[i]);
					}
					for (var i = 0; i < count1; ++i) {
						if ($scope.menusAvailable[i].panelId == "2") //add only those menu which have url
							$scope.models[0].avail.push($scope.menusAvailable[i]);
					}
				}
				if (panel_id == "3") {
					for (var i = 0; i < count; ++i) {
						if ($scope.menusEnabled[i].panelId == "3") //add only those menu which have url
							$scope.models[1].enable.push($scope.menusEnabled[i]);
					}


					for (var i = 0; i < count1; ++i) {
						if ($scope.menusAvailable[i].panelId == "3") //add only those menu which have url
							$scope.models[0].avail.push($scope.menusAvailable[i]);
					}

				}
				console.log("model json after response inside timeout::" + JSON.stringify($scope.models));
			}
		}, function myError(response) {
			$("#errorBox").html("Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
		});
	};

	$scope.setUser = function(userPassed) {
		console.log("user passed is ::" + userPassed);
		$scope.userPassed = userPassed;
		$("#showPanel").show();
		$("#showPanel1").hide();
		$("#showMenus").hide();
	};

	$scope.showMenu = function(user, pan) {
		$scope.models = [{
				listName: "Available",
				avail: [],
				dragging: false
			},
			{
				listName: "Enabled",
				enable: [],
				dragging: false
			}
		];
		var panId = ''; //initialize with starting value of json when new user is selected in UI
		console.log("user is ::" + user);
		console.log("panel is ::" + pan);
		//$scope.user=user;
		if (pan == "Left panel") {
			panId = 1;
		} else if (pan == "Shortcuts") {
			panId = 2;
		} else {
			panId = 3;
		}
		$scope.panelSelected = pan;
		$scope.getAllowedAvailable(user, panId);
		$("#showMenus").show();
		$("#showPanel1").show();
	};

	$scope.getUserList = function() {
		var reqData = new Object();
		$http({
			method: "POST",
			url: "/portal/user/info",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function mySuccess(response) {
			if (response.data.respCode == "0000") {
				console.log("response from fetch user list " + JSON.stringify(response.data));
				$scope.items = response.data.users;
			} else {
				$scope.alertBoxError = "Your changes could not be updated due to some error";
				$("#alertBox").modal("show");
			}
		}, function myError(response) {
			$("#errorBox").html("Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
		});
	};

	$scope.getUserList();

	$scope.updateMenuDb = function() {
		var reqData = new Object();
		console.log("final json before updating db1::" + JSON.stringify($scope.finalObj));
		reqData.user_id_to_be_updated = $scope.finalObj.user_id;
		reqData.menus = $scope.finalObj.menus;
		console.log("final json before updating db2::" + JSON.stringify(reqData));
		$http({
			method: "POST",
			url: "/portal/updateMenuPermission",
			data: JSON.stringify(reqData),
			dataType: 'json'
		}).then(function mySuccess(response) {
			if (response.data.respCode == "0000") {
				console.log("response from updateMenuPermission :: " + JSON.stringify(response.data));
				$scope.alertBoxError = "Your changes has been updated";
				$("#alertBox").modal("show");
				$("#showMenus").hide();
				$("#showPanel").hide();
				$("#showPanel1").hide();
			} else {
				$scope.alertBoxError = "Your changes could not be updated due to some error";
				$("#alertBox").modal("show");
			}
		}, function myError(response) {
			$("#errorBox").html("Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
		});
	};
}]);

$('.dropdown-menu').find('input').click(function(e) {
e.stopPropagation();
});