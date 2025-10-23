<%@ page language="java" contentType="text/html; charset=UTF-8"
        pageEncoding="UTF-8"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="java.util.Collections"%>
<%@ page isELIgnored="false"%>
<!doctype html>
<html>
<head>
<link href="https://maxcdn.bootstrapcdn.com/bootstrap/3.3.7/css/bootstrap.min.css" rel='stylesheet' type='text/css'>

<script src="https://www.google.com/recaptcha/api.js" async defer></script>
<script src="https://code.jquery.com/jquery-1.12.4.js"></script>
<link rel="stylesheet" href="//code.jquery.com/ui/1.12.1/themes/base/jquery-ui.css">
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon" />
<title>E-Tender</title>
<style type="text/css">
.logo{
                        background-repeat: no-repeat;
                        background-size: contain;
                        zoom: 3.3;
                        margin-top: 0px;
                        margin-left: 66px;
      }
.indus_logo{
                        background-repeat: no-repeat;
                        background-size: contain;
                        zoom: 3.3;
                        margin-top: 0px;
                        margin-left: 66px;
      }
.loader{max-width:100%;position: fixed;z-index:10;display:none}
.center_loader{margin:0 auto;width:50%}
.error_msg{text-align: center;display:inherit;padding-top:2em}
.font_color_size { color: white;font-size: 24px;}
.font_color_size1 { color: white;font-size: 20px;margin-top:24px}
.box_modal{background-color:#063d5b;height: 12em;border: 15px solid #dcdcdc;}
</style>
<script>
        String.prototype.hashCode = function() {
                var hash = 0;
                if (this.length == 0) {
                        return hash;
                }
                for (i = 0; i < this.length; i++) {
                        char = this.charCodeAt(i);
                        hash = ((hash << 5) - hash) + char;
                        hash = hash & hash; // Convert to 32bit integer
                }
                return hash;
        }
        var merImg = (document.location.href.split("/")[document.location.href.split("/").length - 1]).hashCode();
        var imgLoc = "https://res.cloudinary.com/dffr0nets/image/upload/";
		
		var indus_url = document.location.origin + "/portal/images/indus.jpg";
		console.log(indus_url);
//		$("#logo2").css('background-image', 'url(' + indus_url +')');
		$.get(indus_url, function(data) {
                $("#logo2").css('background-image', 'url(' + indus_url +')');
                console.log("Logo for this merchant is not available in cloudanry.");
        }).fail(function() {
                console.log("Logo for this merchant is not available in cloudanry.");
                $("#logo1").css('background-image', 'url(/portal/images/logo-english.jpg)');
        })
        $.get('' + imgLoc + merImg + '.png', function(data) {
                $("#logo1").css('background-image', 'url(' + imgLoc + merImg + '.png)');
                console.log("Logo for this merchant is not available in cloudanry.");
        }).fail(function() {
                console.log("Logo for this merchant is not available in cloudanry.");
                $("#logo1").css('background-image', 'url(/portal/images/logo-english.jpg)');
        })
</script>
</head>
<body style="background-color:#dcdcdc;">
<div class="row" style="background-color: white;padding-bottom: 5px;">
        <div class="logo col-md-4 col-lg-4" id="logo1">
                <span style="color: transparent;">d</span>
        </div>
		<div class="logo col-md-4 col-lg-4" id="logo2">
                <span style="color: transparent;">d</span>
        </div>
</div>
<div class="row col-xs-offset-1 col-xs-9 center" style="background-color:#dcdcdc; height: 5em;margin-left: 148px;">
        <div class="col-xs-12 center">
                <h3 align=center style="border: 3px solid;">Welcome to the Payments and Collections Hub</h3>
        </div>
</div>
<div class="row col-xs-offset-1 col-xs-9 center" style="background-color:#dcdcdc;margin-left: 148px;">
        <div class="col-xs-12 col-sm-12 col-md-4 col-lg-4 row-eq-height box_modal" >
                <a  id="tender_url" href="https://test.fonepaisa.com/portal/fpsecure/4821120" target="_blank" data-toggle="tab">
                        <div class="amazo-tile tile-success  xyzt" style="visibility: visible" ng-click="itemClicked(header.title)">
                                <div class="tile-heading">
                                        <div class="title dash-title ng-binding font_color_size">Tender Payments</div>
                                </div>
                                <div class="tile-body">
                                        <div class="content dash_head ng-binding font_color_size1">Pay for all Tenders</div>
                                </div>
                        </div>
                </a>
        </div>
        <div class="col-xs-12 col-sm-12 col-md-4 col-lg-4 row-eq-height box_modal">
                <a href="https://uat.fonepaisa.com/portal/fpsecure/071092" target="_blank" data-toggle="tab">
                        <div class="amazo-tile tile-success  xyzt" style="visibility: visible">
                                <div class="tile-heading">
                                        <div class="title dash-title ng-binding font_color_size">Career </div>
                                </div>
                                <div class="tile-body">
                                        <div class="content dash_head ng-binding font_color_size1">Pay for all Job Application</div>
                                </div>
                        </div>
                </a>
        </div>
                <div class="col-xs-12 col-sm-12 col-md-4 col-lg-4 row-eq-height box_modal">
                <a href="https://uat.fonepaisa.com/portal/fpsecure/0210104 " target="_blank" data-toggle="tab">
                        <div class="amazo-tile tile-success  xyzt" style="visibility: visible" ng-click="itemClicked(header.title)">
                                <div class="tile-heading">
                                        <div class="title dash-title ng-binding font_color_size">Payments for Scrap</div>
                                </div>
                                <div class="tile-body">
                                        <div class="content dash_head ng-binding font_color_size1">All Payments for Scrap</div>
                                </div>
                        </div>
                </a>
        </div>
                <div class="col-xs-offset-0 col-sm-offset-2 col-xs-12 col-sm-12 col-md-4 col-lg-4 row-eq-height box_modal">
                <a href="https://uat.fonepaisa.com/portal/fpsecure/4110110" target="_blank" data-toggle="tab">
                        <div class="amazo-tile tile-success  xyzt" style="visibility: visible" ng-click="itemClicked(header.title)">
                                <div class="tile-heading">
                                        <div class="title dash-title ng-binding font_color_size">Security</div>
                                </div>
                                <div class="tile-body">
                                        <div class="content dash_head ng-binding font_color_size1">Payments for all Security Passes</div>
                                </div>
                        </div>
                </a>
        </div>
        <div class="col-xs-12 col-sm-12 col-md-4 col-lg-4 row-eq-height box_modal">
                <a  data-toggle="tab">
                        <div class="amazo-tile tile-success  xyzt" style="visibility: visible" ng-click="itemClicked(header.title)">
                                <div class="tile-heading">
                                        <div class="title dash-title ng-binding font_color_size">Canteen</div>
                                </div>
                                <div class="tile-body">
                                        <div class="content dash_head ng-binding font_color_size1">All Canteen related Payments</div>
                                </div>
                        </div>
                </a>
        </div>
</div>
</body>
<script type="text/javascript">
        /*
        var cur_url             = document.URL;
        var last_index          = cur_url.lastIndexOf("/");
        var base_url            = cur_url.substr(0,last_index)+"/e-tender"+cur_url.substr(last_index,cur_url.length-1);
        console.log("BASE URL"+base_url);
        document.getElementById("tender_url").href=base_url;
        */
</html>
