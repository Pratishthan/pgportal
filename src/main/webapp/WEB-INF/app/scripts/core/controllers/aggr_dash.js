angular.module('theme.demos.dashboard', [
    'angular-skycons',
    'angular-chartist',
    'theme.chart.canvas',
    'nvd3'
  ])
  .controller('aggr_dash_ctrl', ['$rootScope','$scope', '$theme', '$timeout', '$window','$http', '$cookies', function($rootScope,$scope, $theme, $timeout, $window, $http, $cookies) {
    'use strict';
$scope.selectedIndex = 1; // Whatever the default selected index is, use -1 for no selection
$scope.oneSelected = 'initial';
$scope.headers=[{},{},{}];
$scope.loader = false;
$("#tab2").hide();
    $scope.drp_start = moment().subtract(1, 'days').format('MMMM D, YYYY');
    $scope.drp_end = moment().add(31, 'days').format('MMMM D, YYYY');
    $scope.drp_options = {
      ranges: {
        'Today': [moment(), moment()],
        'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
        'Last 7 Days': [moment().subtract(6, 'days'), moment()],
        'Last 30 Days': [moment().subtract(29, 'days'), moment()],
        'This Month': [moment().startOf('month'), moment().endOf('month')],
        'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
      },
      opens: 'left',
      startDate: moment().subtract(29, 'days'),
      endDate: moment()
    };

    $scope.visitorsChart = {};
    $scope.revenueChart ={};

    $scope.updateRevenueChart = function () {
      $timeout(function () {
        $scope.revenueChart.update();
      }, 10);
    };

    $scope.updateVisitorsChart = function () {
      $timeout(function () {
        $scope.visitorsChart.update();
      }, 10);
    };

    $scope.chartDefs = {};
    $scope.addChartDefinition = function (chartType, chartKey, chartData, chartOptions, chartEvents) {
      $scope.chartDefs[chartKey] = {
        chartType: chartType,
        chartData: chartData,
        chartOptions: chartOptions,
        chartEvents: chartEvents,
      };
    };

    $scope.addChartDefinition('Line', 'ct-chart-visitors', {
      labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
      series: [
        [4,5,7,6,4,7,6,7,4,7,6,3],
        [3,4,4,5,3,5,3,6,3,4,5,2],
        [1,2,1,3,1,2,1,3,1,2,3,1]
      ]
    }, {
          height: 300,
          fullWidth: true,
          low: 0,
          high: 7,
          showArea: true,
          lineSmooth: Chartist.Interpolation.cardinal({
            tension: 0
          }),
          axisY: {
            onlyInteger: true,
            offset: 20,
            labelInterpolationFnc: function(value) {
            return '$' + value + 'K'
          },
      },
      plugins: [
        Chartist.plugins.tooltip({prefix: "$", suffix: "K"})
      ]
    }, {
      created: function (obj) {
        var chart = $(obj.svg._node).closest('[chartist]').data().$chartistController.chart;
        $scope.visitorsChart = chart;
      },
      draw: function(data) {
        if(data.type === 'point') {
          data.element.animate({
            y1: {
              begin: 100 * data.index,
              dur: 100,
              from: data.y + 100,
              to: data.y,
              easing: Chartist.Svg.Easing.easeOutQuint
            },
            y2: {
              begin: 100 * data.index,
              dur: 100,
              from: data.y + 100,
              to: data.y,
              easing: Chartist.Svg.Easing.easeOutQuint
            }
          });
        }

        if(data.type === 'line' || data.type === 'area') {
          data.element.animate({
            d: {
              begin: 100 * data.index,
              dur: 100,
              from: data.path.clone().scale(1, 0).translate(0, data.chartRect.height()).stringify(),
              to: data.path.clone().stringify(),
              easing: Chartist.Svg.Easing.easeOutQuint
            }
          });
        }
      }
    });

    $scope.addChartDefinition('Bar', 'ct-chart-revenue', {
      labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
        series: [
        [2,4,3,5,4,5,6,7,4,5,3,4],
        [3,6,2,6,2,7,4,5,2,6,5,6],
        [1,3,1,2,1,3,2,3,1,2,3,2]
        ]
    }, {
      height: 300,
      seriesBarDistance: 10,
      axisX: {
        offset: 20
      },
      axisY: {
        offset: 20,
        labelInterpolationFnc: function(value) {
          return '$' + value + 'K'
        },
        scaleMinSpace: 0
      },
      plugins: [
        Chartist.plugins.tooltip({prefix: "$", suffix: "K"})
      ]
    }, {
      created: function (obj) {
        var chart = $(obj.svg._node).closest('[chartist]').data().$chartistController.chart;
        $scope.revenueChart = chart;
      }
    });
    

    $(function () {
		  $scope.obj = Object.create(null);
	   	   $scope.obj.instnId    	= $cookies['xinstn_id'];
	   	   $scope.obj.userId      	= $cookies['xuser_id'];
	   	   $scope.obj.token        	= $cookies['xtoken'];
	   	   $scope.obj.instn_class 	= "A";
	   	   console.log(JSON.stringify($scope.obj));
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/dashboard/overview",
	   	        data : JSON.stringify($scope.obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response));
	   	        $timeout(function(){
	   	        	if(response.data.overviewHead.length > 0) {
		   	        	$scope.headers	= 	[];
	   	        	}
	   	        	for(var i=0; i< response.data.overviewHead.length  ;i++) {
	   	        		$scope.headers.push(response.data.overviewHead[i]);
	   	        	}
					console.log("final output \n" + JSON.stringify($scope.headers));
					for(var i=0; i<$scope.headers.length;i++){
						console.log("SS"+$scope.headers[i].amount+"SS");
						console.log($scope.headers[i])
						//console.log($scope.headers[i].number.contains("merchant_count"));
						if($scope.headers[i].id.includes("done")){
							$scope.headers[i].payout_count_view = false;
						}
						else{
							$scope.headers[i].payout_count_view = true;
						}
						if($scope.headers[i].number == null || $scope.headers[i].number == undefined){
							$scope.headers[i].show_count	= false;
						}
						else{
							$scope.headers[i].show_count	= true;
						}
						if($scope.headers[i].amount == null){
							$scope.headers[i].show_amount = false;
							console.log($scope.headers[i].amount)
							$scope.headers[i].amount = " ";
						}//'<span class="fa fa-inr"><br></span>'+
						else if($scope.headers[i].amount !== undefined && $scope.headers[i].amount != ""){
							$scope.headers[i].show_amount 	= true;
							$scope.headers[i].amount 		= $rootScope.changeCurrencyFormat($scope.headers[i].amount);
						}
						else{
							$scope.headers[i].show_amount 	= true;
							$scope.headers[i].amount 		= $rootScope.changeCurrencyFormat(0.00);
						}
					}
	   	        });
	   	    }, function myError(response) {
	   	    	console.log(JSON.stringify(response));
	   	    });
    });
    
    /*$(function () {
		  $scope.obj = Object.create(null);
	   	   $scope.obj.instnId    	= $cookies['xinstn_id'];
	   	   $scope.obj.userId      	= $cookies['xuser_id'];
	   	   $scope.obj.token        	= $cookies['xtoken'];
	   	   $scope.obj.class_type	= "A";	
	   	   console.log(JSON.stringify($scope.obj));
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/dashboard/transactions",
	   	        data : JSON.stringify($scope.obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	    	console.log(JSON.stringify(response));
		   	    var  pending = response.data.trans[0],success = response.data.trans[1], failed = response.data.trans[2];
		   	    $scope.pendingJson = {"key":"Pending","values":[]},$scope.succJson = {"key":"Success","values":[]}, $scope.failJson = {"key":"Failed","values":[]};
		   	    $scope.pendingJsonAmt = {"key":"Pending","values":[]},$scope.succJsonAmt = {"key":"Success","values":[]}, $scope.failJsonAmt = {"key":"Failed","values":[]};
		   	   $timeout(function(){
		   		 $scope.txns_data_amt = [];
		   		$scope.txns_data_count = [];
			   	    var i=0,j=0;
			   	 for(i=0,j=0 ; i<24 ; i+=1) {
			   	    	if(j>=pending.length) {
			   	    		$scope.pendingJson.values.push({"x":i,"y":0});
			   	    		$scope.pendingJsonAmt.values.push({"x":i,"y":0});
			   	    	}
			   	    	else if(i != pending[j].timeFilter) {
			   	    		$scope.pendingJson.values.push({"x":i,"y":0});
			   	    		$scope.pendingJsonAmt.values.push({"x":i,"y":0});
			   	    	} else {
			   	    		$scope.pendingJson.values.push({"x": i, "y" : pending[j].count});
			   	    		$scope.pendingJsonAmt.values.push({"x": i, "y" : pending[j].sum});
			   	    		j +=1;
			   	    	}
			   	    }
			   	 $scope.txns_data_count.push($scope.pendingJson);
			   //	$scope.txns_data_amt.push($scope.pendingJsonAmt);
			   	    for(i=0,j=0 ; i<24 ; i+=1) {
			   	    	if(j>=success.length) {
			   	    		$scope.succJson.values.push({"x":i,"y":0});
			   	    		$scope.succJsonAmt.values.push({"x":i,"y":0});
			   	    	}
			   	    	else if(i != success[j].timeFilter) {
			   	    		$scope.succJson.values.push({"x":i,"y":0});
			   	    		$scope.succJsonAmt.values.push({"x":i,"y":0});
			   	    	} else {
			   	    		$scope.succJson.values.push({"x": i, "y" : success[j].count});
			   	    		$scope.succJsonAmt.values.push({"x": i, "y" : success[j].sum});
			   	    		j +=1;
			   	    	}
			   	    }
			   	 $scope.txns_data_count.push($scope.succJson);
			   	//$scope.txns_data_amt.push($scope.succJsonAmt);
			   	for(i=0,j=0; i<24 ; i+=1) {
			   		if(j>=failed.length) {
			   			$scope.failJson.values.push({"x":i,"y":0});
			   			$scope.failJsonAmt.values.push({"x":i,"y":0});
		   	    	}
			   		else if(i != failed[j].timeFilter) {
		   	    		$scope.failJson.values.push({"x":i,"y":0});
		   	    		$scope.failJsonAmt.values.push({"x":i,"y":0});
		   	    	} else {
		   	    		$scope.failJson.values.push({"x": i, "y" : failed[j].count});
		   	    		$scope.failJsonAmt.values.push({"x": i, "y" : failed[j].sum});
		   	    		j +=1;
		   	    	}
		   	    }
		   	 $scope.txns_data_count.push($scope.failJson);
		   	//$scope.txns_data_amt.push($scope.failJsonAmt);
			  $timeout(function(){  
			  $("g.nvd3.nv-wrap.nv-multiBarWithLegend").css("transform","translate(80px,30px)");
			  },100);
		   	   });
	   	    }, function myError(response) {
	   	    	console.log(JSON.stringify(response));
	   	    });
  });*/
    $scope.options_count = {
            chart: {
                type: 'multiBarChart',
                height: 450,
                margin : {
                    top: 20,
                    right: 20,
                    bottom: 45,
                    left: 45
                },
                clipEdge: true,
                duration: 1000,
                stacked: true,
                xAxis: {
                    axisLabel: 'Time(HH24)',
                    showMaxMin: false,
                    tickFormat: function(d){
                        return d3.format(',f')(d);
                    }
                },
                yAxis: {
                    axisLabel: 'Count',
                    axisLabelDistance: -20,
                    tickFormat: function(d){
                        return d3.format(',f')(d);
                    }
                }
            }
        };
    $scope.options_amt = {
            chart: {
                type: 'multiBarChart',
                height: 450,
                margin : {
                    top: 20,
                    right: 20,
                    bottom: 45,
                    left: 45
                },
                clipEdge: true,
                duration: 1000,
                stacked: true,
                xAxis: {
                    axisLabel: 'Time(HH24)',
                    showMaxMin: false,
                    tickFormat: function(d){
                        return d3.format(',f')(d);
                    }
                },
                yAxis: {
                    axisLabel: 'Amount',
                    axisLabelDistance: -20,
                    tickFormat: function(d){
                        return d3.format(',.2f')(d);
                    }
                }
            }
        };
    $scope.updateTxnCntView = function() {
    	$timeout(function(){
    		$scope.txns_data_count = [];
    		$scope.txns_data_count.push($scope.failJson);
		   	 $scope.txns_data_count.push($scope.succJson);
		   	 $scope.txns_data_count.push($scope.pendingJson);
    	});
		$("g.nvd3.nv-wrap.nv-multiBarWithLegend").css("transform","translate(80px,30px)");
    };
    $scope.updateTxnAmtView = function(){
    	$timeout(function(){
    		$scope.txns_data_amt = [];
		   	$scope.txns_data_amt.push($scope.pendingJsonAmt);
		   	$scope.txns_data_amt.push($scope.succJsonAmt);
		   	$scope.txns_data_amt.push($scope.failJsonAmt);
    	});
		$("g.nvd3.nv-wrap.nv-multiBarWithLegend").css("transform","translate(80px,30px)");
    };
   $scope.fetchThisRecordWrapper = function(){
	   $("#txnIds").blur();
	   $("#txnIds").addClass("loading-txn");
    	switch($scope.searchType) {
    	case "inv_id" :
    		$scope.fetchThisRecord();
    		break;
    	case "pay_ref" :
    		$scope.fetchThisRecord();
    		break;
    	case "pay_id" :
    		$scope.fetchPayout();
    		break;
    	default:
    		break;
    	};
    };
    	$scope.fetchThisRecord = function(){
		$scope.enquireStatus       = "";
		var enqData                = Object.create(null);
		enqData.userId             = $cookies['xuser_id'];
		enqData.instnId            = $cookies['xinstn_id'];
		enqData.token              = $cookies['xtoken'];
		console.log($scope.searchType);
		if($scope.searchType == "inv_id") {
			enqData.invoiceId = $scope.searchValue;
		} else if($scope.searchType == "pay_ref") {
			enqData.paymentReference   = $scope.searchValue;
		}
		var arr=window.location.pathname.split('/');
	    var path='/'+arr[1];
		$http({
   	        method : "POST",
   	        url : path+"/payment/inquiry",
   	        data : JSON.stringify(enqData),
   	        dataType: 'json'
   	    }).then(function mySucces(response) {
	   		   $("#txnIds").removeClass("loading-txn");
   	        console.log(JSON.stringify(response));
   	        if(response.data.respCode == "0000") {
   	   	        $timeout(function(){
   	   	        	console.log(JSON.stringify(response.data));
   	   	        	$("#txns_modal_btn").click();
   	   	        	$scope.c_data = [];
   	   	        	$scope.c_data.push(response.data);
   	   	        	$scope.c_data[0].status = $rootScope.subStatusMap[response.data.status];
   		        });
   	        }
			else if(response.data.respCode == "9011"){
				$("#txns_modal_btn").click();
				$(".table").hide();
				$(".modal-body").html(response.data.respMsg);
			}
			else {
   	         $timeout(function(){
   	        	 	$("#txns_modal_btn").click();
	   	        	$scope.c_data = [];
   	   	        	$scope.c_data.push(response.data);
   	   	        	$scope.c_data[0].status = $rootScope.subStatusMap[response.data.status];
		        });
   	        }
   	    }, function myError(response) {
	   		   $("#txnIds").removeClass("loading-txn");
   	    	$scope.enquireStatus = "Internal Server Error!";
   	    	console.log(JSON.stringify(response));
   	    	$timeout(function(){
	            $scope.loading1 = false;
	        });
   	    });
	};
	$scope.fetchPayout = function () {
		  
		  $scope.payoutInq = Object.create(null);
	   	   $scope.payoutInq.name         = "merchant_inquire_payout";
	   	   $scope.payoutInq.ver          = 1;
	   	   $scope.payoutInq.msg_ver      = "1.0";
	   	   $scope.payoutInq.instn_id     = $cookies['xinstn_id'];
	   	   $scope.payoutInq.device_id    = $cookies['xdevice_id'];
	   	   $scope.payoutInq.user_id      = $cookies['xuser_id'];
	   	   $scope.payoutInq.fmt_user_id  = $cookies['xfmt_user_id'];
	   	   $scope.payoutInq.token        = $cookies['xtoken'];
	   	   $scope.payoutInq.merchant_id  = $("#merch_id").val();
	   	   $scope.payoutInq.urn          = $scope.searchValue;

	   	   $scope.payoutInq.device_type  = "7";
	   	   console.log(JSON.stringify($scope.payoutInq));
	   	   var arr = window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/Payout/inquireHistory",
	   	        data : JSON.stringify($scope.payoutInq),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	        console.log(JSON.stringify(response));
		   		   $("#txnIds").removeClass("loading-txn");
	   	        if(response.data.response_code == "0000") {
	   	        	console.log(JSON.stringify(response.data));	
					$timeout(function(){
						$("#payout_modal_btn").click();
			   	        $scope.c_data1 = [];
		   	   	        $scope.c_data1.push(response.data.tran_list[0]);
					});
				}else{
				}
	   	    }, function myError(response) {
	   		   $("#txnIds").removeClass("loading-txn");
				$("#errorBox").html(" Internal Server Error!").removeClass("success-found fa-check hidden").addClass("error-found fa-warning");
	   	    	console.log(JSON.stringify(response));
	   	    	$timeout(function(){
		            $scope.loading = false;
		        });
	   	    });
};	
$scope.sucessDataUpdateCount = function(){
    	$scope.testdata1 = [];
//	var  x = { y:"0",key:" "};
	for(var i=0;i<$scope.sucessData.length;i++){
		var x ={ y:"0", key:" "};
		console.log(x.y = Math.trunc($scope.sucessData[i].count));
		console.log(x.key = $scope.sucessData[i].status);
                $scope.testdata1.push(x);
    }
console.log($scope.testdata1);
}
$scope.sucessDataUpdateAmmount = function(){
         $scope.testdata2 = [];
      	// var  x = {y:"0",key:" "};
		for(var i=0;i<$scope.sucessData.length;i++){
			var x = {y:"0",key:" "};
			if($scope.sucessData[i].sum !== "")
				x.y = $scope.sucessData[i].sum;
			else
				x.y = 0.00;
	      		x.key = $scope.sucessData[i].status;
			$scope.testdata2.push(x);
		}
		console.log($scope.testdata2);
    } 
    $scope.sucessData = null;
    $scope.sucess = function(){
    	$scope.loader = true;
    	$scope.obj = Object.create(null);
	   	   $scope.obj.instnId    	= $cookies['xinstn_id'];
	   	   $scope.obj.userId      	= $cookies['xuser_id'];
	   	   $scope.obj.token        	= $cookies['xtoken'];
	   	   $scope.obj.class_type   	= "A";
	   	   console.log(JSON.stringify($scope.obj));
	   	   var arr=window.location.pathname.split('/');
	   	   var path='/'+arr[1];
	   	   $scope.loading = true;
	   	   $http({
	   	        method : "POST",
	   	        url : path+"/sucess/transactions",
	   	        data : JSON.stringify($scope.obj),
	   	        dataType: 'json'
	   	    }).then(function mySucces(response) {
	   	    	console.log(JSON.stringify(response));
	   	    	$scope.loader = false;
	   	    	if(response.data.respCode == "0000"){
	   	    		
				if(response.data.trans[0].length > 0)
					$scope.sucessData = response.data.trans[0];
				else{
								$("#tab1").hide();
			                    $("#tab2").show();
					$("#tab2").html("<div class=danger><h3 align = center>Looks like you have not transacted today!</h3></div>");
					return;
				}
				var address_typeMap =  {"A":"DEBIT CARD","B":"BANK ACCOUNT","C":"CREDIT CARD","D":"DEBIT CARD","E":"FPEASY WALLET",
						"H":"CREDIT CARD","I":"IMPS","W":"FONEPAISA WALLET","V":"FONEPAISA CREDIT","N":"NETBANKING","T":"OTHER WALLET","U":"UPI"};
			for(var i=0;i<$scope.sucessData.length;i++){
					$scope.sucessData[i].status = address_typeMap[$scope.sucessData[i].status];
			}
                          console.log($scope.sucessData);
	   	    	$scope.sucessDataUpdateCount();
               		$scope.sucessDataUpdateAmmount();
			$("#tab1").hide();
			$("#tab2").show();
			$scope.addDonut();
	   	    	}
	   	    }).then(
	   	 function myError(response) {
	   	    	console.log(JSON.stringify(response));
	   	    });
    };
    /*	(function () {
    $scope.sucess();	
	// I will invoke myself
})();
*/
 
$scope.addDonut = function(){
    var height = 400;
    var width = 350;

    var chart1;
	
    nv.addGraph(function() {
        var chart1 = nv.models.pieChart()
            .x(function(d) { return d.key })
            .y(function(d) {return d.y })
            .valueFormat(d3.format("f"))
            .donut(true)
			.showLabels(false)
            .width(width)
            .height(height)
            .padAngle(.00)
            .cornerRadius(0)
            .id('donut1'); // allow custom CSS for this one svg
        chart1.pie.donutLabelsOutside(true).donut(true);
        d3.select("#test1")
            .datum($scope.testdata1)
            .transition().duration(1200)
            .call(chart1);
        return chart1;

    });

    var chart2;
    nv.addGraph(function() {
        var chart2 = nv.models.pieChart()
            .x(function(d) {return d.key })
            .y(function(d) {return d.y })
            .labelThreshold(.08)
            .showLabels(false)
            .color(d3.scale.category20().range().slice(10))
            .width(width)
            .height(height)
            .donut(true)
            .id('donut2')
            .titleOffset(-30);
             d3.select("#test2")
            //.datum(historicalBarChart)
            .datum($scope.testdata2)
            .transition().duration(1200)
            .call(chart2);
        return chart2;
    });
$timeout(function(){
			$("g.nvd3.nv-legend").css("transform","translate(0px,400px)");
                        $("g.nvd3.nv-legend").css("-ms-transform","translate(0px,400px)");
                        $("g.nvd3.nv-legend").css("-webkit-transform","translate(0px,400px)");
                        $("svg#test1.mypiechart.nvd3-svg").css("transform","translate(-5px,-60px)");
                        $("svg#test2.mypiechart.nvd3-svg").css("transform","translate(-5px,-60px)");
                        $("g.nv-legendWrap.nvd3-svg").css("transform","translate(0,-56)");
		},100);
};
$scope.itemClicked = function (x) {
$scope.oneSelected = '';
  console.log(x);
  $scope.selectedIndex = x;
 if(x=='paid'){
	  $scope.sucess();
  }
  else if(x == 'failed'){
	    document.location.replace("#/transactions4");
	  
  }
  else if(x == 'done'){
	  document.location.replace("#/payout_tran_hisA");
  }
  else{
	  $("#tab2").hide();
	  $("#tab1").show();
	  $("g.nvd3.nv-legend").css("transform","translate(0px,0px)");
	  $("g.nvd3.nv-legend").css("-ms-transform","translate(0px,0px)");
	  $("g.nvd3.nv-legend").css("-webkit-transform","translate(0px,0px)");
	  $("g.nv-legendWrap.nvd3-svg").css("transform","translate(0,-20)");
	  $("g.nv-legendWrap.nvd3-svg").css("-ms-transform","translate(0,-20)");
	  $("g.nv-legendWrap.nvd3-svg").css("-webkit-transform","translate(0,-20)");
  }
  };
  $("#tab2").show();
  $scope.sucess();
  }]);
