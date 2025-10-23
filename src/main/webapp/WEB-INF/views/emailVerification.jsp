<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="java.util.Collections"%>
<%@ page isELIgnored="false"%>
<!doctype html>
<html>
<head>

<meta name="viewport"
    content="width=device-width, initial-scale=1, maximum-scale=1" />

<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Successful Payment Confirmation</title>

<style type="text/css">
p {
    margin: 10px 0;
    padding: 0;
}

table {
    border-collapse: collapse;
}

h1, h2, h3, h4, h5, h6 {
    display: block;
    margin: 0;
    padding: 0;
}

img, a img {
    border: 0;
    height: auto;
    outline: none;
    text-decoration: none;
}

body, #bodyTable, #bodyCell {
    height: 100%;
    margin: 0;
    padding: 0;
    width: 100%;
}

#outlook a {
    padding: 0;
}

img {
    -ms-interpolation-mode: bicubic;
}

table {
    mso-table-lspace: 0pt;
    mso-table-rspace: 0pt;
}

.ReadMsgBody {
    width: 100%;
}

.ExternalClass {
    width: 100%;
}

p, a, li, td, blockquote {
    mso-line-height-rule: exactly;
}

a[href^=tel], a[href^=sms] {
    color: inherit;
    cursor: default;
    text-decoration: none;
}

p, a, li, td, body, table, blockquote {
    -ms-text-size-adjust: 100%;
    -webkit-text-size-adjust: 100%;
}

.ExternalClass, .ExternalClass p, .ExternalClass td, .ExternalClass div,
    .ExternalClass span, .ExternalClass font {
    line-height: 100%;
}

a[x-apple-data-detectors] {
    color: inherit !important;
    text-decoration: none !important;
    font-size: inherit !important;
    font-family: inherit !important;
    font-weight: inherit !important;
    line-height: inherit !important;
}

a.mcnButton {
    display: block;
}

.mcnImage {
    vertical-align: bottom;
}

.mcnTextContent {
    word-break: break-word;
}

.mcnTextContent img {
    height: auto !important;
}

.mcnDividerBlock {
    table-layout: fixed !important;
}

body, #bodyTable {
    background-color: white;
}

#bodyCell {
    border-top: 0;
}

#templateContainer {
    border: 0;
}

h1 {
    color: #FE6F00 !important;
    font-family: Helvetica;
    font-size: 40px;
    font-style: normal;
    font-weight: bold;
    line-height: 125%;
    letter-spacing: -1px;
    text-align: left;
}

h2 {
    color: #202020 !important;
    font-family: Helvetica;
    font-size: 26px;
    font-style: normal;
    font-weight: bold;
    line-height: 125%;
    letter-spacing: normal;
    text-align: left;
}

h3 {
    color: #404040 !important;
    font-family: Helvetica;
    font-size: 18px;
    font-style: normal;
    font-weight: bold;
    line-height: 125%;
    letter-spacing: normal;
    text-align: left;
}

h4 {
    color: #64931F !important;
    font-family: Helvetica;
    font-size: 16px;
    font-style: normal;
    font-weight: normal;
    line-height: 125%;
    letter-spacing: normal;
    text-align: left;
}

#templatePreheader {
    background-color: white;
    border-top: 0;
    border-bottom: 0;
}

.preheaderContainer .mcnTextContent, .preheaderContainer .mcnTextContent p
    {
    color: #202020;
    font-family: Helvetica;
    font-size: 11px;
    line-height: 125%;
    text-align: left;
}

.preheaderContainer .mcnTextContent a {
    color: #202020;
    font-weight: normal;
    text-decoration: underline;
}

#templateHeader {
    background-color: #F4F1EC;
    border-top: 0;
    border-bottom: 0;
}

.headerContainer .mcnTextContent, .headerContainer .mcnTextContent p {
    color: #404040;
    font-family: Helvetica;
    font-size: 16px;
    line-height: 150%;
    text-align: left;
}

.headerContainer .mcnTextContent a {
    color: #FE6F00;
    font-weight: normal;
    text-decoration: underline;
}

#templateUpperBody {
    background-color: #FFFFFF;
    border-top: 0;
    border-bottom: 0;
}

.upperBodyContainer .mcnTextContent, .upperBodyContainer .mcnTextContent p
    {
    color: #404040;
    font-family: Helvetica;
    font-size: 16px;
    line-height: 150%;
    text-align: left;
}

.upperBodyContainer .mcnTextContent a {
    color: #FE6F00;
    font-weight: normal;
    text-decoration: underline;
}

#templateColumns {
    background-color: #FFFFFF;
    border-top: 0;
    border-bottom: 0;
}

.leftColumnContainer .mcnTextContent, .leftColumnContainer .mcnTextContent p
    {
    color: #404040;
    font-family: Helvetica;
    font-size: 12px;
    line-height: 150%;
    text-align: left;
}

.leftColumnContainer .mcnTextContent a {
    color: #FE6F00;
    font-weight: normal;
    text-decoration: underline;
}

.rightColumnContainer .mcnTextContent, .rightColumnContainer .mcnTextContent p
    {
    color: #404040;
    font-family: Helvetica;
    font-size: 14px;
    line-height: 150%;
    text-align: left;
}

.rightColumnContainer .mcnTextContent a {
    color: #FE6F00;
    font-weight: normal;
    text-decoration: underline;
}

#templateLowerBody {
    background-color: #FFFFFF;
    border-top: 0;
    border-bottom: 0;
}

.lowerBodyContainer .mcnTextContent, .lowerBodyContainer .mcnTextContent p
    {
    color: #404040;
    font-family: Helvetica;
    font-size: 12px;
    line-height: 150%;
    text-align: center;
}

.lowerBodyContainer .mcnTextContent a {
    color: #FE6F00;
    font-weight: normal;
    text-decoration: underline;
}

#templateFooter {
    background-color: white;
    border-top: 0;
    border-bottom: 0;
}

.footerContainer .mcnTextContent, .footerContainer .mcnTextContent p {
    color: #202020;
    font-family: Helvetica;
    font-size: 11px;
    line-height: 125%;
    text-align: left;
}

.footerContainer .mcnTextContent a {
    color: #202020;
    font-weight: normal;
    text-decoration: underline;
}

@media only screen and (max-width: 480px) {
    body, table, td, p, a, li, blockquote {
        -webkit-text-size-adjust: none !important;
    }
}

@media only screen and (max-width: 480px) {
    body {
        width: 100% !important;
        min-width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    #bodyCell {
        padding-top: 10px !important;
    }
}

@media only screen and (max-width: 480px) {
    #templateContainer, #templatePreheader, #templateHeader,
        #templateColumns, #templateUpperBody, #templateLowerBody,
        #templateFooter {
        max-width: 600px !important;
        width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    .columnsContainer {
        display: block !important;
        max-width: 600px !important;
        width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImage {
        height: auto !important;
        width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnCaptionTopContent, .mcnCaptionBottomContent,
        .mcnTextContentContainer, .mcnBoxedTextContentContainer,
        .mcnImageGroupContentContainer, .mcnCaptionLeftTextContentContainer,
        .mcnCaptionRightTextContentContainer,
        .mcnCaptionLeftImageContentContainer,
        .mcnCaptionRightImageContentContainer,
        .mcnImageCardLeftTextContentContainer,
        .mcnImageCardRightTextContentContainer {
        max-width: 100% !important;
        width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnBoxedTextContentContainer {
        min-width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageGroupContent {
        padding: 9px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnCaptionLeftContentOuter .mcnTextContent,
        .mcnCaptionRightContentOuter .mcnTextContent {
        padding-top: 9px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageCardTopImageContent, .mcnCaptionBlockInner .mcnCaptionTopContent:last-child .mcnTextContent
        {
        padding-top: 18px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageCardBottomImageContent {
        padding-bottom: 9px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageCardBottomImageContent {
        padding-bottom: 9px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageGroupBlockInner {
        padding-top: 0 !important;
        padding-bottom: 0 !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageGroupBlockOuter {
        padding-top: 9px !important;
        padding-bottom: 9px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnTextContent, .mcnBoxedTextContentColumn {
        padding-right: 18px !important;
        padding-left: 18px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnImageCardLeftImageContent, .mcnImageCardRightImageContent {
        padding-right: 18px !important;
        padding-bottom: 0 !important;
        padding-left: 18px !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcpreview-image-uploader {
        display: none !important;
        width: 100% !important;
    }
}

@media only screen and (max-width: 480px) {
    h1 {
        font-size: 24px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    h2 {
        font-size: 20px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    h3 {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    h4 {
        font-size: 16px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    .mcnBoxedTextContentContainer .mcnTextContent,
        .mcnBoxedTextContentContainer .mcnTextContent p {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    #templatePreheader {
        display: block !important;
    }
}

@media only screen and (max-width: 480px) {
    .preheaderContainer .mcnTextContent, .preheaderContainer .mcnTextContent p
        {
        font-size: 14px !important;
        line-height: 115% !important;
    }
}

@media only screen and (max-width: 480px) {
    .headerContainer .mcnTextContent, .headerContainer .mcnTextContent p {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    .upperBodyContainer .mcnTextContent, .upperBodyContainer .mcnTextContent p
        {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    .lowerBodyContainer .mcnTextContent, .lowerBodyContainer .mcnTextContent p
        {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    .leftColumnContainer .mcnTextContent, .leftColumnContainer .mcnTextContent p
        {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    .rightColumnContainer .mcnTextContent, .rightColumnContainer .mcnTextContent p
        {
        font-size: 18px !important;
        line-height: 125% !important;
    }
}

@media only screen and (max-width: 480px) {
    .footerContainer .mcnTextContent, .footerContainer .mcnTextContent p {
        font-size: 14px !important;
        line-height: 115% !important;
    }
}
</style>
</head>
<body leftmargin="0" marginwidth="0" topmargin="0" marginheight="0"
    style="height: 100%; margin: 0; padding: 0; width: 100%; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; background-color: white;">
    <table align="center" border="0" cellpadding="0" cellspacing="0"
            height="100%" width="100%" id="bodyTable"
            style="border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; height: 100%; margin: 0; padding: 0; width: 100%; background-color: white;">
            <tr>
                <td align="center" valign="top" id="bodyCell"
                    style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; height: 100%; margin: 0; padding: 0; width: 100%; border-top: 0;">
                    <!-- BEGIN TEMPLATE // -->
                    <table border="0" cellpadding="0" cellspacing="0" width="600"
                        id="templateContainer"
                        style="border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; border: 0;">
                        <tr>
                            <td align="center" valign="top"
                                style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                <!-- BEGIN HEADER // -->
                                <table border="0" cellpadding="0" cellspacing="0" width="600"
                                    id="templateHeader"
                                    style="border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; background-color: #F4F1EC; border-top: 0; border-bottom: 0;">
                                    <tr>
                                        <td valign="top" class="headerContainer"
                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;"><table
                                                border="0" cellpadding="0" cellspacing="0" width="100%"
                                                class="mcnImageBlock"
                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                <tbody class="mcnImageBlockOuter">
                                                    <tr>
                                                        <td valign="top"
                                                            style="padding: 9px; mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;"
                                                            class="mcnImageBlockInner">
                                                            <table align="left" width="100%" border="0"
                                                                cellpadding="0" cellspacing="0"
                                                                class="mcnImageContentContainer"
                                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                                <tbody>
                                                                    <tr>
                                                                        <td class="mcnImageContent" valign="top"
                                                                            style="padding-right: 9px; padding-left: 9px; padding-top: 0; padding-bottom: 0; text-align: center; mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">


                                                                            <img align="center" alt="" src="../images/fonepaisa.png"
                                                                            width="564"
                                                                            style="max-width: 200px; padding-bottom: 0; display: inline !important; vertical-align: bottom; border: 0; height: auto; outline: none; text-decoration: none; -ms-interpolation-mode: bicubic;"
                                                                            class="mcnImage">


                                                                        </td>
                                                                    </tr>
                                                                </tbody>
                                                            </table>
                                                </td>
                                                </tr>
                                                </tbody>
                                            </table>
                                    </td>
                                    </tr>
                                </table>
                        <!-- // END HEADER -->
                        </td>
                        </tr>
                        <tr>
                            <td align="center" valign="top"
                                style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                <!-- BEGIN UPPER BODY // -->
                                <table border="0" cellpadding="0" cellspacing="0" width="600"
                                    id="templateUpperBody"
                                    style="border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; background-color: #FFFFFF; border-top: 0; border-bottom: 0;">
                                    <tr>
                                        <td valign="top" class="upperBodyContainer"
                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;"><table
                                                border="0" cellpadding="0" cellspacing="0" width="100%"
                                                class="mcnTextBlock"
                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                <tbody class="mcnTextBlockOuter">
                                                    <tr>
                                                        <td valign="top" class="mcnTextBlockInner"
                                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">

                                                            <table align="left" border="0" cellpadding="0"
                                                                cellspacing="0" width="100%"
                                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;"
                                                                class="mcnTextContentContainer">
                                                                <tbody>
                                                                    <tr>

                                                                        <td valign="top" class="mcnTextContent"
                                                                            style="padding-top: 0px; padding-right: 18px; padding-bottom: 9px; padding-left: 18px; mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; word-break: break-word; color: #404040; font-family: Helvetica; font-size: 16px; line-height: 25%; text-align: left;">

                                                                            <h1
                                                                                style="display: block; margin: 0; padding: 0; font-family: Helvetica; font-size: 25px; font-style: normal; font-weight: bold; line-height: 100%; letter-spacing: -1px; text-align: left; color: #FE6F00 !important;">
                                                                                <br> <%=request.getAttribute("email_resp_display") %>
                                                                            </h1> <br> &nbsp;
                                                                        </td>
                                                                    </tr>
                                                                </tbody>
                                                            </table>

                                                </td>
                                                </tr>
                                                </tbody>
                                            </table>
                                            <table border="0" cellpadding="0" cellspacing="0"
                                                width="100%" class="mcnBoxedTextBlock"
                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                <!--[if gte mso 9]>
        <table align="center" border="0" cellspacing="0" cellpadding="0" width="100%">
        <![endif]-->
                                                <tbody class="mcnBoxedTextBlockOuter">
                                                    <tr>
                                                        <td valign="top" class="mcnBoxedTextBlockInner"
                                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">

                                                            <!--[if gte mso 9]>
                                <td align="center" valign="top" ">
                                <![endif]--> <!--[if gte mso 9]>
                                </td>
                                <![endif]--> <!--[if gte mso 9]>
                </tr>
                </table>
                                <![endif]-->
                                                        </td>
                                                    </tr>
                                                </tbody>
                                            </table>
                                    </td>
                                    </tr>
                                </table>
                        <!-- // END UPPER BODY -->
                        </td>
                        </tr>

                        <tr>
                            <td align="center" valign="top"
                                style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                <!-- BEGIN LOWER BODY // -->
                                <table border="0" cellpadding="0" cellspacing="0" width="600"
                                    id="templateLowerBody"
                                    style="border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; background-color: #FFFFFF; border-top: 0; border-bottom: 0;">
                                    <tr>
                                        <td valign="top" class="lowerBodyContainer"
                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;"><table
                                                border="0" cellpadding="0" cellspacing="0" width="100%"
                                                class="mcnDividerBlock"
                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; table-layout: fixed !important;">
                                                <tbody class="mcnDividerBlockOuter">
                                                    <tr>
                                                        <td class="mcnDividerBlockInner"
                                                            style="min-width: 100%; padding: 18px; mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                            <table class="mcnDividerContent" border="0"
                                                                cellpadding="0" cellspacing="0" width="100%"
                                                                style="min-width: 100%; border-top-width: 1px; border-top-style: solid; border-top-color: #EEEEEE; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                                <tbody>
                                                                    <tr>
                                                                        <td
                                                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                                            <span></span>
                                                                        </td>
                                                                    </tr>
                                                                </tbody>
                                                            </table>
                                                <!--
                <td class="mcnDividerBlockInner" style="padding: 18px;">
                <hr class="mcnDividerContent" style="border-bottom-color:none; border-left-color:none; border-right-color:none; border-bottom-width:0; border-left-width:0; border-right-width:0; margin-top:0; margin-right:0; margin-bottom:0; margin-left:0;" />
-->
                                                </td>
                                                </tr>
                                                </tbody>
                                            </table>
                                            <table border="0" cellpadding="0" cellspacing="0"
                                                width="100%" class="mcnTextBlock"
                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                <tbody class="mcnTextBlockOuter">
                                                    <tr>
                                                        <td valign="top" class="mcnTextBlockInner"
                                                            style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">

                                                            <table align="left" border="0" cellpadding="0"
                                                                cellspacing="0" width="100%"
                                                                style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;"
                                                                class="mcnTextContentContainer">
                                                                <tbody>
                                                                    <tr>

                                                                        <td valign="top" class="mcnTextContent"
                                                                            style="padding-top: 9px; padding-right: 18px; padding-bottom: 9px; padding-left: 18px; mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; word-break: break-word; color: #404040; font-family: Helvetica; font-size: 12px; line-height: 150%; text-align: center;">

                                                                           	<a href=https://www.fonepaisa.com> Click here</a> for more details</td> 
                                                                    </tr>
                                                                </tbody>
                                                            </table>

                                                </td>
                                                </tr>
                                                </tbody>
                                            </table>
                                    <table border="0" cellpadding="0" cellspacing="0" width="100%"
                                        class="mcnDividerBlock"
                                        style="min-width: 100%; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%; table-layout: fixed !important;">
                                        <tbody class="mcnDividerBlockOuter">
                                            <tr>
                                                <td class="mcnDividerBlockInner"
                                                    style="min-width: 100%; padding: 18px; mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                    <table class="mcnDividerContent" border="0" cellpadding="0"
                                                        cellspacing="0" width="100%"
                                                        style="min-width: 100%; border-top-width: 1px; border-top-style: solid; border-top-color: #EEEEEE; border-collapse: collapse; mso-table-lspace: 0pt; mso-table-rspace: 0pt; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                        <tbody>
                                                            <tr>
                                                                <td
                                                                    style="mso-line-height-rule: exactly; -ms-text-size-adjust: 100%; -webkit-text-size-adjust: 100%;">
                                                                    <span></span>
                                                                </td>
                                                            </tr>
                                                        </tbody>
                                                    </table>
                                        <!--
                <td class="mcnDividerBlockInner" style="padding: 18px;">
                 <hr class="mcnDividerContent" style="border-bottom-color:none; border-left-color:none; border-right-color:none; border-bottom-width:0; border-left-width:0; border-right-width:0; margin-top:0; margin-right:0; margin-bottom:0; margin-left:0;" />
-->
                                        </td>
                                        </tr>
                                        </tbody>
                                    </table>
                                    </td>
                                    </tr>
                                </table>
                        <!-- // END LOWER BODY -->
                        </td>
                        </tr>
                    </table>
            <!-- // END TEMPLATE -->
            </td>
            </tr>
        </table>

</body>

</html>
