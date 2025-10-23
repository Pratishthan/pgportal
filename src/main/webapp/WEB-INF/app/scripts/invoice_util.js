var invoice = {
	"cnst" : {
		"api_url" : {
			"INVOICE_PAYMENT_INQUIRE" : "/invoice/payment/inquire",
			"INVOICE_INSTRUCTION_CANCEL" : "/invoice/instruction/cancel",
		}
	},
	"util" : {}
};

function constructApiUrl(apiUrl) {
	var arr = window.location.pathname.split('/');
	var path = '/' + arr[1];
	return path + apiUrl;
}

invoice.util.invokeInvoiceInstructionCancelApi = function ($http, reqData, 
		successCallbackFn, failureCallbackFn, errorCallbackFn) {
	console.log("invokeInvoiceInstructionCancelAPI, reqData : " + JSON.stringify(reqData));
	$http({
		method: "POST",
		url: constructApiUrl(invoice.cnst.api_url.INVOICE_INSTRUCTION_CANCEL),
		data: JSON.stringify(reqData),
		dataType: 'json'
	}).then(function success(response) {
		console.log("invokeInvoiceInstructionCancelAPI, response : " + JSON.stringify(response));
		if(response.data.resp_code == "7000") {
			if(successCallbackFn) {
				javascript:successCallbackFn(response);
			}
		} else {
			if(failureCallbackFn) {
				javascript:failureCallbackFn(response);
			}
		}
	},
	function error(response) {
		console.log("invokeInvoiceInstructionCancelAPI, response : " + JSON.stringify(response));
		if(errorCallbackFn) {
			javascript:errorCallbackFn(response);
		}
	});
};