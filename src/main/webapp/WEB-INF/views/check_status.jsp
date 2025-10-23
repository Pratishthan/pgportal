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
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon" />
<title>E-Tender</title>
<style type="text/css">
.logo
{
	background-image: url("/portal/images/fonepaisa.png");
	background-repeat: no-repeat;
	background-size:contain;
	margin-left: 31%;
	zoom:3;
	margin-top:10px;
}
.loader{max-width:100%;position: fixed;z-index:10;display:none}
.center_loader{margin:0 auto;width:50%}
.error_msg{text-align: center;display:inherit;padding-top:2em}
</style>
</head>
<body style="overflow-x:hidden;">
<div class="row logo">
	<span style="color: transparent;">d</span>
</div>
<div class="row" style="margin-top:60px;">
	<div class="col-xs-8 center">
		<form class="form-horizontal">
			<div class="form-group">
				<label class="col-xs-12 col-sm-4 col-md-4 col-lg-4 control-label">Reference</label>
				<div class="col-xs-12 col-sm-8 col-md-6 col-lg-6">
				   <div class="input-group">
						<input type="text" ng-maxlength="32" ng-pattern="/^[a-zA-Z0-9]+$/" name="reference" class="form-control" placeholder="Enter Reference"/>
				   </div>
				</div>
			</div>
			<div class="form-group">
				<label class="col-xs-12 col-sm-4 col-md-4 col-lg-4 control-label" style="color: transparent;"> w</label>
				<div class="col-xs-12 col-sm-8 col-md-6 col-lg-6">
					<div class="input-group">
						<button class="g-recaptcha" data-sitekey="6Ld7vjMUAAAAAOFqGr3R25M0Q3bvQPu6ibE8Wx3D" data-callback='onSubmit'>Submit</button>
					</div>
				</div>
			</div>
		</form>
	</div>
</div>
</body>
<script type="text/javascript">
/*
    	var onloadCallback = function() {
    		widgetId1 = grecaptcha.render('captcha-field', {
    		'sitekey' : '6Ld7vjMUAAAAAOFqGr3R25M0Q3bvQPu6ibE8Wx3D',
    		'theme' : 'light',
    		'data-size' :'invisible'
    	})};
*/
		onSubmit = function(token){
			console.log("Token"+token);
		}
		var check_status = function(){
			console.log("TESTING");
			console.log(grecaptcha.getResponse(widgetId1));
		}
</script>
</html>
