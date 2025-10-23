<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
    <%@ page import="java.util.Enumeration"%>
        <%@ page import="java.util.Collections"%>
            <%@ page isELIgnored="false"%>
                <!doctype html>
                <html>

                <head>
                    <link href="https://maxcdn.bootstrapcdn.com/bootstrap/3.3.7/css/bootstrap.min.css" rel='stylesheet' type='text/css'>
                    <link rel="stylesheet" href="https://www.w3schools.com/w3css/4/w3.css">
                    <!-- <script src="https://www.google.com/recaptcha/api.js?onload=onloadCallback&render=explicit" async defer></script> -->
                    <script src="https://www.google.com/recaptcha/api.js" async defer></script>
                    <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.2.1/jquery.min.js"></script>
                    <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />
                    <meta charset="UTF-8">
                    <meta http-equiv="X-UA-Compatible" content="IE=edge">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <link href="/portal/app/assets/img/favicon.ico" rel="shortcut icon" type="image/vnd.microsoft.icon">

                    <link rel="stylesheet" href="//code.jquery.com/ui/1.12.1/themes/base/jquery-ui.css">
                    <!-- <link rel="stylesheet" href="/resources/demos/style.css"> -->
                    <script src="https://code.jquery.com/jquery-1.12.4.js"></script>
                    <script src="https://code.jquery.com/ui/1.12.1/jquery-ui.js"></script>

                    <title>E-Tender</title>
                </head>
                <style type="text/css">
                    .logo {
                         background-repeat: no-repeat;
                        background-size: contain;
                        zoom: 2.9;
                        margin-top: 0px;
                                                margin-left: 75px;

                    }

                    .margin_top {
                        margin-top: 11px;
                    }

                    .loader {
                        max-width: 100%;
                        position: fixed;
                        z-index: 10;
                        display: none
                    }

                    .center_loader {
                        margin: 0 auto;
                        width: 50%
                    }

                    .error_msg {
                        text-align: center;
                        display: inherit;
                        padding-top: 2em
                    }
										.popup {
	 position: relative;
	 display: inline-block;
	 cursor: pointer;
	 -webkit-user-select: none;
	 -moz-user-select: none;
	 -ms-user-select: none;
	 user-select: none;
}
/* The actual popup */
.popup .popuptext {
	 visibility: hidden;
	 width: 500px;
	 background-color: #555;
	 color: #fff;
	 text-align: center;
	 border-radius: 6px;
	 padding: 8px 0;
	 position: absolute;
	 z-index: 1;
	 bottom: 125%;
	 left: 50%;
	 margin-left: -80px;
  padding: 10px;
}
/* Popup arrow */
.popup .popuptext::after {
	 content: "";
	 position: absolute;
	 top: 100%;
	 left: 50%;
	 margin-left: -5px;
	 border-width: 5px;
	 border-style: solid;
	 border-color: #555 transparent transparent transparent;
}
/* Toggle this class - hide and show the popup */
.popup .show {
	 visibility: visible;
	 -webkit-animation: fadeIn 1s;
	 animation: fadeIn 1s;
}
/* Add animation (fade in the popup) */
@-webkit-keyframes fadeIn {
	 from {opacity: 0;}
	 to {opacity: 1;}
}
@keyframes fadeIn {
	 from {opacity: 0;}
	 to {opacity:1 ;}
}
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
                    $.get('' + imgLoc + merImg + '.png', function(data) {
                        $('.logo').css('background-image', 'url(' + imgLoc + merImg + '.png)');
                    }).fail(function() {
                    	console.log("Logo for this merchant is not available in cloudanry.");
                        $('.logo').css('background-image', 'url(/portal/images/logo-english.jpg)');
                    })
                </script>

                <body  class="w3-light-grey ">
                    <div class="row" style="background-color: white;padding-bottom: 5px;">
                        <div class="logo col-xs-offset-0 col-sm-offset-2">
                            <span style="color: transparent;">d</span>
                        </div>
                    </div>
                    <div class="row" style="margin-top:5px;">
                        <div class="row w3-container w3-light-grey ">
                            <div class="col-xs-offset-2 col-xs-8">
                                <div class="row">
                                    <div class="w3-panel col-xs-4" style="padding: 0 20px 0 0;">
                                        <div class="panel-body" style="background-color: white;" id="form1_panel">1.Tender Details</div>
                                    </div>
                                    <div class="w3-panel col-xs-4" style="padding: 0 20px 0 0;">
                                        <div class="panel-body" style="background-color: white;" id="form2_panel">2.Bidder Details</div>
                                    </div>
                                    <div class="w3-panel col-xs-4" style="padding: 0 0 0 0;">
                                        <div class="panel-body" style="background-color: white;" id="form3_panel">3.Confirm And Pay</div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="w3-container row">
                            <div class="w3-container col-xs-offset-2 col-xs-8 hidden" style="background-color: white; border:1px solid black;" id="form_1">
                                <form role="form" class="form-horizontal" method="POST" action="javascript:void(0);" novalidate>
                                    </br>
                                    <div class="form-group">
                                        <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label">Please Select Tender</label>
                                        <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                            <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8" style="width: 100%;">
                                                <select class="row center form-control" id="tender_id" onchange="tender_changed()" style="height: 35px; margin-left: -14px;width: 100%;">
													<option value="" disabled>Please Select Tender</option>
													<option value="nl" >Not Listed Here </option>
												</select>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="form-group">
                                        <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label">Tender ID</label>
                                        <!--  <span class=" col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label" style="text-align:left" id="id"></span>-->
										<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
											<input type="text" class="form-control" id="id" style="text-align:left"> </input>
										</div>
                                    </div>
                                    <div class="form-group">
                                        <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label">Tender Name</label>
                                        <!--    <span class=" col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label" style="text-align:left" id="tender_name"></span>-->
										<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
											<input type="text" class="form-control" id="tender_name" style="text-align:left"> </input>
										</div>
                                    </div>
                                    <div class="form-group">
                                        <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label">Tender Start Date</label>
                                        <!--    <span class=" col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label" style="text-align:left" id="tender_start_date"></span>-->
                                        <!--<input type="text"  class="col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label"  id="tender_start_date" style="text-align:left"> </input>-->
										<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
											<input type="text" class="datepicker form-control" style="text-align:left" id="tender_start_date">
										</div>
                                    </div>
                                    <div class="form-group">
                                        <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label">Tender End Date</label>
                                        <!--  <span class=" col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label" style="text-align:left" id="tender_end_date"></span>-->
                                        <!--<input type="text" class="col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label" id="tender_end_date" style="text-align:left"> </input>-->
										<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
											<input type="text" class="datepicker1 form-control" style="text-align:left" id="tender_end_date">
										</div>
                                    </div>
                                    <div class="form-group">
                                        <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label">Tender Description</label>
                                        <!--  <span class=" col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label" style="text-align:left" id="tender_description"></span>-->
										<div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
											<input type="text" class="form-control" id="tender_description" style="text-align:left"> </input>
										</div>
                                    </div>
                                    <div class="form-group row">
                                        <div class="errorBox text-center col-xs-offset-1">
                                        </div>
                                    </div>
                                    <div class="form-group row">
                                        <div class="col-xs-offset-8">
                                            <div class="input-group">
                                                <button class="btn btn-primary" onclick="check_fee_selected()">Next</button></p>
                                            </div>
                                        </div>
                                    </div>
                                </form>
                            </div>
                        </div>
                        <div class="w3-container col-xs-offset-2 col-xs-8 hidden" style="background-color: white; border:1px solid black;" id="form_2">
                            <form role="form" class="form-horizontal" method="POST" action="javascript:void(0);" novalidate>
                                </br>
                                <div class="form-group second_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-4 control-label">Application No.*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-4 col-lg-4">
                                        <div class="input-group">
                                            <input type="text" name="application_number" id="application_number" class="form-control" placeholder="Enter Application Number" />
                                        </div>
                                    </div>
                                </div>
                                <div class="form-group second_time_user row">
                                    <p class="col-xs-offset-4">Previous application number for this tender</p>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Bidder ID*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_name" id="bidder_name" class="form-control" placeholder="Enter Bidder ID" />
                                    </div>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Company Name*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_company" id="bidder_company" class="form-control" placeholder="Enter Company Name" />
                                    </div>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Email ID*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_email" id="bidder_email" class="form-control" placeholder="Enter Email ID" />
                                    </div>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Mobile No.*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_mobile" id="bidder_mobile" class="form-control" placeholder="Enter Mobile Number" />
                                    </div>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Address.*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_address" id="bidder_address" class="form-control" placeholder="Enter Address" />
                                    </div>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">City.*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_city" id="bidder_city" class="form-control" placeholder="Enter City" />
                                    </div>
                                </div>
                                <div class="form-group first_time_user row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Pin Code.*</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bidder_postal_code" class="form-control" placeholder="Enter Pin Code" />
                                    </div>
                                </div>
                                <div class="row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Upload File(s)</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <!-- $('#upload-file-info').html($(this).val().replace(/C:\\fakepath\\/i, '')); -->
                                        <label class="btn btn-primary" for="my-file-selector">
												<input id="my-file-selector" type="file" style="display: none;"
													onchange="setFiles(this)"/>
												Add File
											</label>
                                        <div class='label' style="color:black" id="upload-file-error"></div>
                                    </div>
                                </div>
                                </br>
                                <div class="form-group row hidden" id="file_list" style="overflow-x:auto;overflow-y:auto;">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Uploaded Files</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8">
                                        <table cellpadding="0" cellspacing="0" border="0" class="table table-striped table-bordered datatables dt-responsive" id="uploaded_files">
                                            <!-- -->
                                            <thead class="thead">
                                                <tr>
                                                    <th>S/N</th>
                                                    <th>File Name</th>
                                                    <th></th>
                                                </tr>
                                            </thead>
                                            <tbody class="tbody">
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                                <div class="form-group row">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Select Fee</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <table cellpadding="0" cellspacing="0" border="0" class="table table-striped table-bordered datatables dt-responsive" id="tender_fees">
                                            <thead class="thead">
                                                <tr>
                                                    <th width="25%">Purpose</th>
                                                    <th  width="25%"> Amount(&#8377)</th>
                                                    <th class="unknown_tender_fee" width="25%">Refundable</th>
                                                    <th  class="unknown_tender_fee" width="25%">Select</th>
                                                </tr>
                                            </thead>
                                            <tbody class="tbody">
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                                <div class="form-group row">
                                    <div class="errorBox text-center">
                                    </div>
                                </div>
                                <div class="form-group row">
                                    <div class="col-xs-offset-1 col-sm-offset-4 col-xs-6 col-xs-6 text-left">
                                        <button class="btn btn-primary center" onclick="process_previous('2')">Previous</button>
                                    </div>
                                    <div class="col-xs-1 text-right">
                                        <button class="btn btn-primary center" onclick="check_bidder_info()">Next</button>
                                        <button class="btn btn-primary center g-recaptcha hidden" id="recaptcha_button" data-sitekey="6Ld7vjMUAAAAAOFqGr3R25M0Q3bvQPu6ibE8Wx3D" data-callback='onSubmit'>Submit</button>
                                    </div>
                                </div>
                            </form>
                        </div>
                        <div class="w3-container col-xs-offset-2 col-xs-8 hidden" style="background-color: white; border:1px solid black;" id="form_3" height="100%">
                            <form role="form" class="form-horizontal" method="POST" action="javascript:void(0);" novalidate>
                                </br>
								<!--
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Application Number </label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="app_num" class="form-control" disabled/>
                                    </div>
                                </div>
								-->

                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Tender ID </label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="tender_id_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Tender Name </label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="tender_name_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Tender End Date </label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="tender_end_date_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Tender Description</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="tender_description_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row second_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Previous Application Number</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="app_number_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Name</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="name_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Company Name</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bid_company_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Email Id</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bidder_email_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Mobile No.</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bidder_mobile_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Address</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bidder_address_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">City</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bidder_city_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Pin Code</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="bidder_postal_code_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">File(s) Uploaded</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="file_uploaded" class="form-control" disabled/>
                                    </div>
                                </div>
                                <div class="form-group row first_time_user">
                                    <label class="col-xs-offset-1 col-xs-12 col-sm-12 col-md-4 col-lg-3 control-label" style="text-align:left">Total Amount</label>
                                    <div class="col-xs-12 col-sm-12 col-md-8 col-lg-8">
                                        <input type="text" name="bidder_postal_code" id="total_amount_c" class="form-control" disabled/>
                                    </div>
                                </div>
                                </br>
                                <div class="form-group row">
                                    <div class="errorBox text-center">
                                    </div>
                                </div>
                                <div class="form-group row">
                                    <div class="col-xs-offset-1 col-sm-offset-4  col-xs-6 col-xs-6 text-left">
                                        <button class="btn btn-primary center" onclick="location.reload()">Cancel</button>
                                    </div>
                                    <div class="col-xs-1 text-right">
                                        <button class="btn btn-primary center" onclick="call_pg()">Pay</button></p>
                                    </div>
                                </div>
                            </form>
                        </div>
                    </div>
                    <div class="col-xs-offset-2 col-xs-9 hidden" id="application_confirmation">
                        <div class="panel panel-default" data-widget='{"draggable": "false"}'>
                            <div class="panel-body">
                                <div role="form">
                                    <div class="form-group row">
                                        <label class="col-xs-offset-3 col-xs-12 col-sm-12 col-md-12 col-lg-12 control-label">Your Application for this tender has been generated successfully</label>
                                    </div>
                                    <div class="form-group row">
                                        <label class="col-xs-offset-3 col-xs-12 col-sm-12 col-md-3 col-lg-3 control-label">Application Number</label>
                                        <div class="col-xs-12 col-sm-12 col-md-3 col-lg-3">
                                            <div class="input-group" style="margin-top: 7px;">
                                                <span id="app_num"></span>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="form-group row">
                                        <div class="col-xs-offset-5 col-xs-12 col-sm-12 col-md-4 col-lg-4">
                                            <div class="input-group">
                                                <div class="has-error" id="errorBox3"></div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="form-group row">
                                        <div class="col-xs-offset-5 col-xs-12 col-sm-12 col-md-4 col-lg-4">
                                            <div class="input-group">
                                                <input type="button" value="Pay" class="btn pull-right" onclick="call_pg()" />
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
				</div>
    <br>
		<div  style="margin-left:212px" class="popup" onmouseover="myFunction()">Disclaimer*
      <p class="popuptext" id="myPopup">
</p>
   </div>
				<br><br>
			</body>
<script type="text/javascript">
var discliamerDataText="";
function getMerchantDisclaimer(){
	console.log("path is"+document.location.href);
	var path=document.location.href;
	var x=path.split("/");
	var len=x.length;
	var merchant_id=x[len-1];
	json.merch_id= merchant_id;
	makeServletRequest(document.location.href + "/get/MerchantDisclaimer", json, successFunction,failureFunction);
}
function myFunction() {
	var json= new Object();
	if(discliamerDataText == null || discliamerDataText == ""){
	discliamerDataText="The information contained in this website is for general information purposes only. The information is provided by us and while we endeavour to keep the information up to date and correct, we make no representations or warranties of any kind, express or implied, about the completeness, accuracy, reliability, suitability or availability with respect to the website or the information, products, services, or related graphics contained on the website for any purpose. Any reliance you place on such information is therefore strictly at your own risk.";
	$("#myPopup").text(discliamerDataText);
}else {
	$("#myPopup").text(discliamerDataText);
}
    var popup = document.getElementById("myPopup");
    popup.classList.toggle("show");
}
function successFunction(response){
	console.log(JSON.stringify(response.diclaimer_data));
	discliamerDataText=response.diclaimer_data;
}
function failureFunction(){
	console.log("Failure");
}
	var applicable_file_type = [
		"text/csv",
		"application/msword",
		"image/jpeg",
		"application/vnd.oasis.opendocument.presentation",
		"application/vnd.oasis.opendocument.spreadsheet",
		"application/vnd.oasis.opendocument.text",
		"image/png",
		"application/pdf",
		"application/vnd.ms-powerpoint",
		"application/vnd.visio",
		"application/vnd.ms-excel",
		"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
	];
	var files = [];
	var token = "";
	var file_reference = [];
	var file_name_id_reference = [];
	var verify_captcha_for = "";
	var fd;
	setFiles = function(element) {
		$("#my-file-selector").prop('disabled', true);
		$("#upload-file-error").html("");
		console.log("FILE Content" + JSON.stringify(element));
		console.log('files:', element.files);
		files = [];
		//Turn the FileList object into an Array
		for (var i = 0; i < element.files.length; i++) {
			files.push(element.files[i]);
		}
		console.log("FILE Content" + files);
		//$("#my-file-selector")[0].files[0].type
		var i;
		for (i = 0; i < applicable_file_type.length; i++) {
			if (files[0].type == applicable_file_type[i]) {
				break;
			}
		}
		if (i == applicable_file_type.length) {
			//Please specify proper file format
			console.log("Please specify proper file format+" + files[0].type);
			$("#upload-file-error").html("Uploaded file format not supported");
			$("#my-file-selector").prop('disabled', false);
			return;
		}
		if (files[0].size > 2048 * 1024) {
			console.log("size of the file cannot be more than 2MB");
			$("#upload-file-error").html("Size of the file cannot be more than 2MB");
			$("#my-file-selector").prop('disabled', false);
			return;
		}
		if (file_reference != null) {
			if (file_reference.length == 5) {
				console.log("Maximum five file can be uploaded");
				$("#upload-file-error").html("Maximum five file can be uploaded");
				$("#my-file-selector").prop('disabled', false);
				return;
			}
		}
		//upload-file-info
		fd = new FormData();
		fd.append("file", files[0]);
		fd.append("fileName", files[0].name);
		verify_captcha_for = "FILE";
		$("#recaptcha_button").click();
	};
	var onSubmit = function(token1){
		console.log("Success" + token1);
		if(verify_captcha_for == "FILE"){
			fd.append("captch_response", token1);
			xhr = new XMLHttpRequest();
			xhr.addEventListener("load", uploadComplete, false);
			xhr.addEventListener("error", uploadFailed, false);
			xhr.addEventListener("abort", uploadCanceled, false);
			var arr = window.location.pathname.split('/');
			var path = '/' + arr[1];
			xhr.open("POST", path + "/file/upload");
			xhr.send(fd);
		}else if(verify_captcha_for == "INVOICE"){
		console.log("Success" + token1);
		json["captcha_response"] = token1;
		makeServletRequest(document.location.href + "/create/invoice", json, onSuccess, onFailure);
		}
	};
	function uploadComplete(evt) {
		grecaptcha.reset();
		$("#my-file-selector").prop('disabled', false);
		console.log(evt.target.responseText);
		var r = JSON.parse(evt.target.responseText);
		var x = {};
		if (typeof evt.target.responseText == "string") {
			x = JSON.parse(evt.target.responseText);
		} else {
			x = evt.target.responseText;
		}
		if (x.resp_code == "7000") {
			$("#file_list").removeClass("hidden");
			console.log("Uploaded successfully" + x.file_reference);
			file_reference.push(x.file_reference);
			file_name_id_reference[x.file_reference] = files[0].name;
			insert_into_file_table();
		} else {
			// failed error
			$("#upload-file-error").html(x.resp_msg);
			return;
		}
	};

	function uploadFailed(evt) {
		grecaptcha.reset();
		console.log("There was an error attempting to upload the file.");
	}

	function uploadCanceled(evt){
		grecaptcha.reset();
		console.log("The upload has been canceled by the user or the browser dropped the connection.");
	}
	var insert_into_file_table = function() {
		var table = document.getElementById("uploaded_files");
		remove_table_row("uploaded_files");
		if (file_reference.length == 0) {
			$("#file_list").addClass("hidden");
			return;
		}
		var file_names = "";
		for (var i = 0;
			((i <= file_reference.length) && (file_reference[i] != undefined)); i++) {
			var row = table.insertRow(i + 1);
			var cell1 = row.insertCell(0);
			var cell2 = row.insertCell(1);
			var cell3 = row.insertCell(2);
			cell1.innerHTML = i + 1;
			cell2.innerHTML = file_name_id_reference[file_reference[i]];
			file_names += " " + file_name_id_reference[file_reference[i]];
			cell3.innerHTML = '<input type="button" value="X" class="btn btn-danger" onClick ="delete_file(\'' + file_reference[i] + '\')" />';
		}
		document.getElementById("file_uploaded").value = file_names;
	}
	var delete_file = function(reference) {
		console.log("File references that need to be deleted" + reference);
		var index = file_reference.indexOf(reference);
		if (index > -1) {
			file_reference.splice(index, 1);
		}
		file_name_id_reference.splice(reference, 1);
		insert_into_file_table();
	}
	var available_tender_list = [];
	var payment_request = "";
	var json = new Object();
	$(".first_time_user").hide();
	var tender_fee_length = 0;
	var fees = "";
	//first form validation
	var check_fee_selected = function() {
		$(".errorBox").html("");
		var x = document.getElementById("tender_id");
		var startDate=document.getElementById("tender_start_date").value;
		var endDate= document.getElementById("tender_end_date").value;
		var startDateTimeSplit=startDate.split(" ");
		var endDateTimeSplit=endDate.split(" ");

		var startDateCheck = new Date(startDateTimeSplit[0]);
		var endDateCheck= new Date(endDateTimeSplit[0]);

		if(startDateCheck > endDateCheck){
		$(".errorBox").html("Tender Start Date can not be greater than end date");
		return;
	  }

		if (x.value == "") {
			$(".errorBox").html("Please select a tender to proceed.");
			return;
		} else if (x.value == "nl") {
			if ($("#id").val() == "") {
				$(".errorBox").html("Please enter tender id to proceed.");
				return;
			} else {
				//validation for tender id entered by bidder if needed
			}
		}

		$(".first_time_user").show();
		$(".second_time_user").hide();
		process_next(1);
		return;
	}
var paymentFlag=false;
function checkPaymentPermission(){
	var json =new Object();
	var tenderId = document.getElementById("id").value;
	console.log(tenderId);
  json.tender_id=tenderId;
	makeServletRequest(document.location.href + "/check/tenderExpiry", json, successFunctionExpiry,failureFunctionExpiry);
}
function successFunctionExpiry(response){
	console.log(response);
		 if(response.resp_code == "0000"){
        if(response.allowPaymentToTenderFlag){
					paymentFlag=true;
					 console.log("Allowed for payment");
				 }else {
					 paymentFlag=false;
        }
		 }
}
function failureFunctionExpiry(response){
	console.log("ERROR");
}
	var check_bidder_info = function() {
		//checkPaymentPermission();
		console.log("paymentFlag in check function:"+paymentFlag);
		if(!paymentFlag){
	  $(".errorBox").html("This tender has been Expired.Please enter valid tender id.");
		return;
	  }
		console.log("File References" + file_reference);
		json = new Object();
		json["app_number"] = document.getElementById("application_number").value;
		json["name"] = document.getElementById("bidder_name").value;
		json["mobile"] = document.getElementById("bidder_mobile").value;
		json["email"] = document.getElementById("bidder_email").value;
		json["city"] = document.getElementById("bidder_city").value;
		json["address"] = document.getElementById("bidder_address").value;
		json["bid_company"] = document.getElementById("bidder_company").value;
		json["postal_code"] = document.getElementById("bidder_postal_code").value;
		console.log("File References" + file_reference);
		json["file_references"] = file_reference;
		var fees_to_send = [];
		json["total_amount"] = 0;
		var app_number_needed = true;
		if($("#tender_id").val() != "nl"){
			var fee_selected = false;
			for (var i = 0; i < fees.length; i++) {
				if (document.getElementsByName("CheckboxName" + i)[0].checked == true) {
					fee_selected = true;
					if (document.getElementsByName("fee_amount")[i].value == "") {
						$(".errorBox").html("Please enter valid amount to proceed further.");
						return;
					}
					json.total_amount += parseFloat(document.getElementsByName("fee_amount")[i].value);
					fees[i].amount = parseFloat(document.getElementsByName("fee_amount")[i].value) + "";
					fees_to_send.push(fees[i]);
					if (fees[i].type == "A") {
						app_number_needed = false;
					}
				}
			}
			if (fee_selected == false){
				$(".errorBox").html("Please Select at Least One Fee Type.");
				return;
			}
			json["fees"] = JSON.stringify(fees_to_send);
			json["tender_id"] = document.getElementById("tender_id").value;
			json["tender_type"] = "KNOWN";
		}else{
			var fee_array 		= [];
			var fee_description = {"A":"Application Fee","E":"EMD Fee","S":"Security Deposit Fee","O":"Other Fee"};
			var row_length = $('#tender_fees tr').length;
			for(var i=1;i<row_length;i++){
				var fee_json_object = new Object();
				fee_json_object['code'] 	= $("#tender_fee_id"+i).val();
				fee_json_object['type'] 	= $("#tender_fee_id"+i).val();
				var amt						= parseFloat(document.getElementsByName("fee_amount")[i-1].value);
				if(amt==undefined || amt == null || amt < 0){
					$(".errorBox").html("Please Enter Valid Amount.");
					return;
				}
				fee_json_object['amount'] 	= parseFloat(document.getElementsByName("fee_amount")[i-1].value) + "";
				fee_json_object['name'] 	= fee_description[$("#tender_fee_id"+i).val()];
				json.total_amount			+= parseFloat(document.getElementsByName("fee_amount")[i-1].value);
				fee_array.push(fee_json_object);
			}
			$("#total_amount_c").html(changeCurrencyFormat(json.total_amount));
			json["fees"] = JSON.stringify(fee_array);
			json["tender_id"] = document.getElementById("id").value;
			json["tender_type"] = "UNKNOWN";
		}
		console.log("Fees" + fees);
		console.log("Total amount" + json.total_amount);
		if (json.name == null || json.name == "") {
			$(".errorBox").html("Please Enter Name.");
			return;
		} else if (json.mobile == null || json.mobile == "") {
			$(".errorBox").html("Please Enter Mobile Number.");
			return;
		} else if (json.mobile.length != 10) {
			$(".errorBox").html("Please Enter a valid Mobile Number.");
			return;
		} else if (json.email == null || json.email == "") {
			$(".errorBox").html("Please Enter Email ID.");
			return;
		} else if (json.city == null || json.city == "") {
			$(".errorBox").html("Please Enter City.");
			return;
		} else if (json.address == null || json.address == "") {
			$(".errorBox").html("Please Enter Address.");
			return;
		} else if (json.bid_company == null || json.bid_company == "") {
			$(".errorBox").html("Please Enter Company Name.");
			return;
		} else if (json.postal_code == null || json.postal_code == "") {
			$(".errorBox").html("Please Enter Pin Code.");
			return;
		}
		if(($("#tender_id").val() != "nl")){
			var hide_all_field = true;
			var amount = 0;
			for (var i = 0; i < fees.length; i++) {
				if (document.getElementsByName("CheckboxName" + i)[0].checked == true) {
					amount += parseInt(fees[i].amount);
					fees[i].amount = fees[i].amount + "";
				}
			}
			//$("#total").html(changeCurrencyFormat(amount));
			for (var i = 0; i < fees.length; i++) {
				if (document.getElementsByName("CheckboxName" + i)[0].checked == true) {
					hide_all_field = false;
				}
			}
			if (hide_all_field) {
				$(".errorBox").html("Please select at least one fee to proceed further.");
				return;
			} else {}
		}
		console.log(JSON.stringify(json));
		console.log(json["tender_id"])
		console.log(document.getElementById("tender_id_c").value);
		document.getElementById("tender_id_c").value = $("#id").val();
		document.getElementById("tender_name_c").value = $("#tender_name").val();
		document.getElementById("tender_end_date_c").value = $("#tender_end_date").val();
		document.getElementById("tender_description_c").value = $("#tender_description").val();
		document.getElementById("app_number_c").value = json.app_number;
		document.getElementById("name_c").value = json.name;
		document.getElementById("bid_company_c").value = json.bid_company;
		document.getElementById("bidder_email_c").value = json.email;
		document.getElementById("bidder_mobile_c").value = json.mobile;
		document.getElementById("bidder_address_c").value = json.address;
		document.getElementById("bidder_city_c").value = json.city;
		document.getElementById("bidder_postal_code_c").value = json.postal_code;
		document.getElementById("total_amount_c").value = json.total_amount;
		console.log(JSON.stringify(json));
		verify_captcha_for = "INVOICE";
		$("#recaptcha_button").click();
	};

	function create_invoice() {
		makeServletRequest(document.location.href + "/create/invoice", json, onSuccess, onFailure);
	}

	function makeServletRequest(url, data, successCallback, failureCallback) {
		console.log(JSON.stringify(data));
		$(".errorBox").html("");
		xhr = new XMLHttpRequest();
		xhr.open('POST', url);
		xhr.setRequestHeader('Content-Type', 'application/json');
		xhr.onload = function() {
			if (xhr.status === 200) {
				//document.getElementById("Fp-loader").style.display='none';
				successCallback(JSON.parse(xhr.responseText));
			} else {
				//document.getElementById("Fp-loader").style.display='none';
				failureCallback(JSON.parse(xhr.responseText));
			}
		};
		xhr.send(JSON.stringify(data));
	}

	function onSuccess(data) {
		grecaptcha.reset();
		console.log(JSON.stringify(data));
		if (data.resp_code == "7000") {
			payment_request = data;
			$(".errorBox").html(data.resp_msg);
			document.getElementById("app_num").value = data.app_number;
			process_next(2);
		} else {
			$(".errorBox").html("Failed to process your request. please try again.");
		}
	}
	function onFailure(data) {
		grecaptcha.reset();
		$(".errorBox").html("Failed to process your request. please try again.");
	}
	var process_next = function(i) {
		$("#form_" + i).addClass("hidden");
		$("#form_" + (i + 1)).removeClass("hidden");
		$("#form" + (i + 1) + "_panel").css({
			backgroundColor: "#b9c2b6"
		});
		$("#form" + i + "_panel").css({
			backgroundColor: "white"
		});
		$(".errorBox").html("");
		checkPaymentPermission();
	}
	var process_previous = function(i) {
		$("#form_" + i).addClass("hidden");
		$("#form_" + (i - 1)).removeClass("hidden");
		$("#form" + (i - 1) + "_panel").css({
			backgroundColor: "#b9c2b6"
		});
		$("#form" + i + "_panel").css({
			backgroundColor: "white"
		});
		$(".errorBox").html("");
	}



	$(function() {
		$(".datepicker").datepicker();
	});

	$(function() {
		$(".datepicker1").datepicker();
	});

	function formatDateandTime(date1) {
		console.log("format" + date1);
		var x = date1.trim();
		var splitDate = x.split("/");
		var finalDate = splitDate[2] + "-" + splitDate[0] + "-" + splitDate[1];
		console.log("DT:" + finalDate);
		return finalDate;
	}

	$("#tender_start_date").datepicker({
		onSelect: function(dateText, inst) {
			var date = $(this).val();
			var time = $('#time').val();
			console.log("qwe" + date);
			date = formatDateandTime(date);
			var y = date + " 00:00:00"
			$("#tender_start_date").val(y);
		}
	});

	$("#tender_end_date").datepicker({
		onSelect: function(dateText, inst) {
			var date = $(this).val();
			var time = $('#time').val();
			console.log("qwe1" + date);
			date = formatDateandTime(date);
			var y = date + " 23:59:59"
			$("#tender_end_date").val(y);
		}
	});

	var tender_changed = function() {
		/*	var table = document.getElementById("tender_fees");
			console.log("tender fee is:"+table); */
		$(".first_time_user").hide();
		$(".second_time_user").hide();
		var cur_tender = document.getElementById("tender_id").value;
		console.log("aaaaa" + cur_tender);
		if (cur_tender == null) {
			return;
		}
		console.log("Selected tender : " + cur_tender);
		var tender_obj = null;
		for (i in available_tender_list) {
			if (cur_tender == available_tender_list[i].tender_id) {
				tender_obj = available_tender_list[i];
			}
		}
		//console.log("tender obj"+JSON.stringify(tender_obj));
		if (cur_tender == 'nl') {
			$("#tender_name").prop('disabled', false);
			$("#tender_description").prop('disabled', false);
			$("#tender_start_date").prop('disabled', false);
			$("#tender_end_date").prop('disabled', false);
			$("#id").prop('disabled', false);

			$("#tender_name").val("");
			$("#tender_description").val("");
			$("#tender_start_date").val("");
			$("#tender_end_date").val("");
			$("#id").val("");
					remove_table_row("tender_fees");
			insert_table_not_listed_tendor();
			return;
		}

		console.log("available data for this tender" + JSON.stringify(tender_obj));
		if (tender_obj != null) {
			/*  $("#tender_name").html(tender_obj.name);
			  $("#tender_description").html(tender_obj.description.replace(/\\\\n/g, "\n").replace(/\\\\r/g, "\r").replace(/\\\\t/g, "\t"));
			  $("#tender_start_date").html(tender_obj.start_date.substr(0, 19));
			  $("#tender_end_date").html(tender_obj.end_date.substr(0, 19));
			  $("#id").html(tender_obj.tender_id);
			  $("#tender_name").html(c); */

			$("#tender_name").prop('disabled', true);
			$("#tender_description").prop('disabled', true);
			$("#tender_start_date").prop('disabled', true);
			$("#tender_end_date").prop('disabled', true);
			$("#id").prop('disabled', true);
			console.log(tender_obj.start_date);
			console.log(tender_obj.end_date);
			$("#tender_name").val(tender_obj.name);
			$("#tender_description").val(tender_obj.description.replace(/\\\\n/g, "\n").replace(/\\\\r/g, "\r").replace(/\\\\t/g, "\t"));
			$("#tender_start_date").val(tender_obj.start_date.substr(0, 19));
			$("#tender_end_date").val(tender_obj.end_date.substr(0, 19));
			$("#id").val(tender_obj.tender_id);


		}

		var table = document.getElementById("tender_fees");
		remove_table_row("tender_fees");
		// Create an empty <tr> element and add it to the 1st position of the table:
		fees = tender_obj.fees;
		insert_table(tender_obj.fees);
	}
	function insert_table_not_listed_tendor() {
		console.log("here");
		//$(".unknown_tender_fee").css({'display':'none'});
		$(".unknown_tender_fee").addClass("hidden");
		var table = document.getElementById("tender_fees");
		var row_id = $('#tender_fees tr').length;
		var row = table.insertRow(row_id);
		var cell1 = row.insertCell(0);
		var cell2 = row.insertCell(1);
		cell1.innerHTML = 	'<select id='+"tender_fee_id"+row_id+' style="height: 27px;width: 100%;">'
								+'<option value="" disabled>Please Select Tender</option>'
								+'<option value="A" >Application Fee </option>'
								+'<option value="E" >EMD Fee </option>'
								+'<option value="S" >Security Deposit Fee </option>'
								+'<option value="O" >Other Fee </option>'
							+'</select>';
		cell2.innerHTML = '<input type="number" value="" style="height: 27px;width: 100%;" name="fee_amount"'+ row_id +' onchange ="checkbox_checked()" />';
	}
	var insert_table = function(tender_fees){
		console.log("insert table" + tender_fees);
		//$(".unknown_tender_fee").css({'display':'block'});
		$(".unknown_tender_fee").removeClass("hidden");
		fees = tender_fees;
		var table = document.getElementById("tender_fees");
		var row_length = tender_fees.length - 1;
		tender_fee_length = row_length;
		var i = 0;
		for (; i <= row_length; i++) {
			var row = table.insertRow(i + 1);
			var cell1 = row.insertCell(0);
			var cell2 = row.insertCell(1);
			var cell3 = row.insertCell(2);
			var cell4 = row.insertCell(3);
			cell1.innerHTML = tender_fees[i].name;
			//cell2.innerHTML = '<span class="pull-right">' + changeCurrencyFormat(tender_fees[i].amount) + '</span>';
			if (parseInt(tender_fees[i].amount) == 0) {
				console.log("Amount enterable");
				cell2.innerHTML = '<input type="number" value="" name="fee_amount"' + i + ' style="width: 100%;" onchange ="checkbox_checked()" />';
			} else {
				cell2.innerHTML = '<input type="text" name="fee_amount"' + i + ' value=' + tender_fees[i].amount + ' style="width: 100%;" disabled />';
				console.log("Amount not enterable");
			}

			if (tender_fees[i].refundable == undefined || tender_fees[i].refundable == null || tender_fees[i].refundable == false) {
				cell3.innerHTML = "NO";
			} else {
				cell3.innerHTML = "YES";
			}
			cell4.innerHTML = '<input type="checkbox" align=center name="CheckboxName' + (i) + '" onclick = "checkbox_checked(\'' + tender_fees[i].type + '\',\'' + row_length + '\')" class="checkbox" />';
		}
		var row = table.insertRow(i + 1);
		var cell1 = row.insertCell(0);
		var cell2 = row.insertCell(1);
		cell2 = row.insertCell(1);
		cell2 = row.insertCell(1);
		cell1.innerHTML = "Total";
		cell2.innerHTML = '<span id="total" class="pull-right"></span>';
	};
	changeCurrencyFormat = function(num) {
		var n1, n2;
		num = num + '' || '';
		n1 = num.split('.');
		if (n1[1] != null) {
			if (n1[1] <= 9) {
				n2 = n1[1] + '';
			} else {
				n2 = n1[1];
			}
		} else {
			n2 = '00';
		}
		n1 = n1[0].replace(/(\d)(?=(\d\d)+\d$)/g, "$1,");
		return n1 + '.' + n2;
	};

	function formatDate(date) {
		date = new Date(date);
		var hours = date.getHours();
		var minutes = date.getMinutes();
		hours = hours < 10 ? '0' + hours : hours;
		minutes = minutes < 10 ? '0' + minutes : minutes;
		return hours + ":" + minutes + ":00";
	}
	var checkbox_checked = function() {
		var amount = 0;
		for (var i = 0; i <= fees.length; i++) {
			if (document.getElementsByName("CheckboxName" + i)[0].checked == true) {
				console.log(document.getElementsByName("fee_amount")[i].value);
				if (document.getElementsByName("fee_amount")[i].value == "") {
					continue;
				}
				amount += parseInt(document.getElementsByName("fee_amount")[i].value);
			}
		}
		$("#total").html(changeCurrencyFormat(amount));
	};
	var checkbox_checked = function(type, row_length) {
		console.log("TYPE:" + type)
		console.log("TYPE:" + row_length)
		var hide_all_field = true;
		var amount = 0;
		for (var i = 0; i <= row_length; i++) {
			if (document.getElementsByName("CheckboxName" + i)[0].checked == true) {
				if (document.getElementsByName("fee_amount")[i].value == "") {
					$(".errorBox").html("Please enter amount.");
					document.getElementsByName("CheckboxName" + i)[0].checked = false;
					return;
				}
				amount += parseInt(document.getElementsByName("fee_amount")[i].value);
			}
		}
		total_amount = amount;
		$("#total").html(changeCurrencyFormat(amount));
		for (var i = 0; i <= row_length; i++) {
			if (document.getElementsByName("CheckboxName" + i)[0].checked == true && fees[i].type == "A") {
				$(".first_time_user").show();
				$(".second_time_user").hide();
				return;
			}
			if (document.getElementsByName("CheckboxName" + i)[0].checked == true) {
				hide_all_field = false;
			}
		}
		return;
	}
	var remove_table_row = function(str) {
		var elmtTable = document.getElementById(str);
		var tableRows = elmtTable.getElementsByTagName('tr');
		var rowCount = tableRows.length;
		for (var i = 0; i < rowCount - 1; i++) {
			elmtTable.deleteRow(rowCount - i - 1);
		}
	}
	window.onload = function() {
		getMerchantDisclaimer();
		$("#form_1").removeClass("hidden");
		$("#form1_panel").css({
			backgroundColor: "#b9c2b6"
		});
		$("#application_confirmation").hide();
		$("#bidder_entry_page").show();
		var tender_list = '<%=request.getAttribute("tender_list") %>';
		$(".second_time_user").hide();
		console.log(tender_list);

		function jsonEscape(str) {
			return str.replace(/\n/g, "\\\\n").replace(/\r/g, "\\\\r").replace(/\t/g, "\\\\t");
		}
		var tender_arr = JSON.parse(jsonEscape(tender_list));
		var x = document.getElementById("tender_id");
		for (i in tender_arr) {
			available_tender_list.push(tender_arr[i]);
			var option = document.createElement("option");
			option.text = tender_arr[i].tender_id + " " + tender_arr[i].name;
			option.value = tender_arr[i].tender_id;
			x.add(option);
		}
		x.value = "";
	};

	function call_pg() {
		window.location.href = payment_request.payment_short_url;
	}

	function checkforcharacters(pin) {
		var regex = /^[0-9]/;
		return regex.test(pin);
	}
	</script>
</html>
