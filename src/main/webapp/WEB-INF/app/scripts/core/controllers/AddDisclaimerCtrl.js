angular.module('theme.demos.AddDisclaimerCtrl', ['datatables'])
    .controller('AddDisclaimerCtrl', ['$scope', '$compile', '$theme', '$http', '$route','$cookies', '$rootScope', '$timeout', 'DTOptionsBuilder', 'DTColumnDefBuilder', function($scope, $compile, $theme, $http, $route,$cookies, $rootScope, $timeout, DTOptionsBuilder, DTColumnDefBuilder) {

      $scope.init = function(){
        $scope.errorFlag=false;
      console.log("init function");
      };

      $scope.add_Disclaimer = function(){

            if($scope.disclaimer == '' || $scope.disclaimer == null || $scope.disclaimer == undefined){
             $scope.errorFlag=true;
              return;
            }
        $scope.errorFlag=false;
        var authData             = new Object();
        authData.merch_id = $cookies['xinstn_id'];
        authData.data     = $scope.disclaimer;
        authData.action   = "insertOrUpdate";
        console.log("data before call"+JSON.stringify(authData));
        var arr                = window.location.pathname.split('/');
        var path               = '/'+arr[1];
        $http({
            method : "POST",
            url : path+"/add/discliamer",
            data : JSON.stringify(authData),
            dataType: 'json'
        }).then(function mySucces(response){
            if(response.data.respCode == "0000"){
              console.log("response data is:"+JSON.stringify(response.data));
              $scope.alertBoxError = "Disclaimer added for merchant successfully";
              $("#alertBox1").modal("show");
            } else {
              $scope.alertBoxError = "Something Went Wrong";
              $("#alertBox1").modal("show");
            }
        }, function myError(response) {
         console.log("ERROR");
       });


     };

}]);
