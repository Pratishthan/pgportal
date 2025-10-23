var ref_index = 0;
var logged_in_type = "";
var cur_table = null;
var cur_index = null;
var cur_obj = ""
var split_instr_enabled = "";

var NEW_LINE = '<br/>';
var FONE_PAISA_NUMBER = '9731256789';
var SINGLE_BLOCK = '<span style="white-space: nowrap">';
var COMPLETE_SPAN = '</span>';
var RIGHT_JUSTIFIED = '<span class="pull-right">';
var DEBIT_AMOUNT_WITH_RED_SPAN = '<span class="pull-right error-found"> - ';
var CREDIT_AMOUNT_WITH_RED_SPAN = '<span class="pull-right success-found">';

//Type of data that can appear in portal
var ACTION_REVERSE_CHECKBOX = 'P';
var ACTION_CLAIM_CHECKBOX = 'Q';
var TIME = 'R';
var DESCRIPTION = 'S';
var DATE_TIME = 'T';
var REFERENCE_DETAIL = 'U';
var DATE = 'V';
var AMOUNT = 'W';
var ACTION = 'X';
var CUSTOMER_REF = 'Y';
var META_DATA = 'Z';
var RECON_AMT = 'A';
var RECON_DATE_WO_TIME = 'B';
var RECON_DATE_W_TIME = 'C';
var LINK = 'D';
var NOWRAP = 'E';
var SOF_DETAIL_IN_INVOICE = 'F';
var SOF_DETAIL_IN_AMT = 'G';
var AMOUNT_TO_WORDS = 'H';
var DATE_TIME_REV = 'I';
var MESSAGE = 'J'
var ACTION_REVERSE_RADIOBOX = 'K';

//Type Of Message that can appear in portal
var SUCCESS = 'SUCCESS';
var FAILURE = 'FAILURE';
var WARNING = 'WARNING';

var FUNC_GET_STATUS_MAP = 'get_status_map';
var FUNC_GET_STATUS_MAP_NO_SPAN = 'get_status_map_no_span';
var FUNC_GET_PAYMENT_STATUS = 'get_payment_status';
var FUNC_GET_STATUS_DATE = 'get_status_date';
var FUNC_GET_INVOICE_DATE = 'get_invoice_date';
var FUNC_GET_AMT_WITH = 'get_amt';
var FUNC_GET_AMT_FOR_DR_CR = 'get_amt_for_dr_cr';
var FUNC_GET_INVOICE_DETAIL = 'get_invoice_detail';
var FUNC_GET_PAYMENT_DETAIL = 'get_payment_detail';
var FUNC_RESEND = "resend_sms_email";
var FUNC_FEE_RESEND = "resend_fee_sms_email";
var FUNC_FECTH_FEE_DATA = "fetch_fee_data";
var FUNC_GET_ATTEMPT_DETAIL = "get_attempt_detail";
var FUNC_GET_FAILED_DESCRIPTION = "get_failed_description";
var FUNC_GET_REVD_AMT_DETAIL = "get_revd_amt_detail";
var FUNC_GET_PAYOUT_DETAIL_ON_UTR = "get_payout_detail_on_utr";
var FUNC_GET_PAYOUT_DETAIL_ON_AMT = "get_payout_detail_on_amt";
var FUNC_GET_ACCOUNT_TYPE_MAP = "get_account_type_map";
var FUNC_GET_AMT = "get_amount_without";
var FUNC_PAY_FEE_CASH_CHQ = "func_pay_fee_cash_chq";
var FUNC_FEE_CLAIM = "func_fee_claim";
var FUNC_GET_SPLIT_PAYOUT_DETAIL_ON_AMT = "get_split_payout_detail_on_amt";
var FUNC_GET_SOF_MAP = "get_sof_map";
var FUNC_GET_ADDNL_DETAIL = "get_addnl_detail";
var FUNC_GET_ADDITIONAL_DATA = "get_additional_data";
var FUNC_GET_INSTRUMENT_ADDRESS = "get_instrument_address";
var FUNC_GET_INSTRUMENT_ID = "get_instrument_id";
var FUNC_GET_INSTRUMENT_TYPE = "get_instrument_type";
var FUNC_GET_PAYMENT_ADDRESS = "get_payment_address";


function description_fuction_handler(function_type) {
    switch (function_type) {
        case FUNC_GET_STATUS_MAP:
            return new get_status_map();
        case FUNC_GET_PAYMENT_STATUS:
            return new get_payment_status();
        case FUNC_GET_FAILED_DESCRIPTION:
            return new get_failed_description();
        case FUNC_GET_STATUS_MAP_NO_SPAN:
            return new get_status_map_no_span();
        case FUNC_GET_ACCOUNT_TYPE_MAP:
            return new get_account_type_map();
        case FUNC_GET_SOF_MAP:
            return new get_payout_sof_map();
        case FUNC_GET_INSTRUMENT_ADDRESS:
            return new get_instrument_address();
        case FUNC_GET_INSTRUMENT_ID:
            return new get_instrument_id();
        case FUNC_GET_INSTRUMENT_TYPE:
            return new get_instrument_type();
        case FUNC_GET_PAYMENT_ADDRESS:
            return new get_payment_address();

    }
};

function reference_fuction_handler(function_type) {
    switch (function_type) {
        case FUNC_GET_INVOICE_DETAIL:
            return new get_invoice_detail();
        case FUNC_GET_PAYMENT_DETAIL:
            return new get_payment_detail();
        case FUNC_GET_ADDNL_DETAIL:
            return new get_addnl_detail();
        case FUNC_GET_ADDITIONAL_DATA:
            return new get_additional_data();
        default:
            console("Handler not found !!!");
    }
};

function action_fuction_handler(function_type) {
    switch (function_type) {
        case FUNC_RESEND:
            return new resend_sms_email();
        case FUNC_FEE_RESEND:
            return new resend_fee_req();
        case FUNC_FECTH_FEE_DATA:
            return new fetchFeeData();
        case FUNC_PAY_FEE_CASH_CHQ:
            return new payFeeWithCashOrCheque();
        case FUNC_FEE_CLAIM:
            return new feeClaimPorcess();

    }
};

function meta_fuction_handler(function_type) {
    switch (function_type) {
        case FUNC_GET_ATTEMPT_DETAIL:
            return new get_attempt_detail();
    }
};

function amount_function_handler(function_type) {
    switch (function_type) {
        case FUNC_GET_REVD_AMT_DETAIL:
            return new get_revd_amt_detail();
        case FUNC_GET_AMT:
            return new get_amt_without();
        case FUNC_GET_AMT_WITH:
            return new get_amt_with();
        case FUNC_GET_AMT_FOR_DR_CR:
            return new get_amt_for_dr_cr();
    }
    return new get_amt_with();
};

function amount_to_words_function_handler(function_type) {
    return new getAmtInWords();
};

function link_function_handler(function_type) {
    switch (function_type) {
        case FUNC_GET_PAYOUT_DETAIL_ON_UTR:
            return new get_payout_detail_on_utr();
        case FUNC_GET_PAYOUT_DETAIL_ON_AMT:
            return new get_payout_detail_on_amt();
        case FUNC_GET_SPLIT_PAYOUT_DETAIL_ON_AMT:
            return new get_split_payout_detail_on_amt();
            console("Handler not found !!!");
    }
}
get_formatted_data = function(data, case_val, arg1, arg2) {
    switch (case_val) {
        case DESCRIPTION:
            var function_handle = description_fuction_handler(arg1);
            return function_handle.get_data(data);
        case DATE_TIME:
            var function_handle = new get_date_time();
            return function_handle.get_data(data);
        case DATE:
            var function_handle = new get_date();
            return function_handle.get_data(data, arg2);
        case TIME:
            var function_handle = new get_time();
            return function_handle.get_data(data);
        case REFERENCE_DETAIL:
            var function_handle = reference_fuction_handler(arg1);
            return function_handle.get_data(data, arg2);
        case ACTION:
            var function_handle = action_fuction_handler(arg1);
            return function_handle.get_data(data, arg2);
        case CUSTOMER_REF:
            var function_handle = new get_customer_ref();
            return function_handle.get_data(data);
        case AMOUNT:
            var function_handle = amount_function_handler(arg1);
            return function_handle.get_data(data, arg2);
        case AMOUNT_TO_WORDS:
            var function_handle = amount_to_words_function_handler(arg1);
            return function_handle.get_data(data, arg2);
        case META_DATA:
            var function_handle = meta_fuction_handler(arg1);
            return function_handle.get_data(data);
        case ACTION_REVERSE_RADIOBOX:
            var function_handle = new get_reverse_radiobox();
            return function_handle.get_data(data, arg2);
        case ACTION_REVERSE_CHECKBOX:
            var function_handle = new get_reverse_checkbox();
            return function_handle.get_data(data, arg2);
        case ACTION_CLAIM_CHECKBOX:
            var function_handle = new get_claim_checkbox();
            return function_handle.get_data(data, arg2);
        case RECON_AMT:
            var function_handle = new get_recon_amt();
            return function_handle.get_data(data);
        case RECON_DATE_WO_TIME:
            var function_handle = new get_recon_date_wo_time();
            return function_handle.get_data(data);
        case RECON_DATE_W_TIME:
            var function_handle = new get_recon_date_w_time();
            return function_handle.get_data(data);
        case LINK:
            var function_handle = link_function_handler(arg1)
            return function_handle.get_data(data);
        case NOWRAP:
            var function_handle = new get_no_wrap();
            return function_handle.get_data(data);
        case SOF_DETAIL_IN_INVOICE:
            var function_handle = new sof_detail_in_invoice();
            return function_handle.get_data(data);
        case SOF_DETAIL_IN_AMT:
            var function_handle = new sof_detail_in_amount();
            return function_handle.get_data(data);
        case DATE_TIME_REV:
            var function_handle = new date_time_rev();
            return function_handle.get_data(data);
        case MESSAGE:
            var function_handle = new get_message();
            return function_handle.get_data(data, arg2);
    }
    if (data == undefined || data == null || data == "") {
        return "N/A";
    } else {
        return data;
    }
};
get_payout_sof_map = function() {
    this.get_data = function(obj, msg_type) {
        console.log(obj);
        if (obj.address_TYPE == "CREDIT_CARD" || obj.address_TYPE == "DEBIT_CARD" || obj.address_TYPE == "EMI") {
            return get_formatted_data(obj.calc_SRC, NOWRAP);
        } else {
            return get_formatted_data(obj.address_TYPE, NOWRAP);
        }
    }
}
var get_message = function() {
    this.get_data = function(message, msg_type) {
        if (message == undefined || message == null) {
            message = '';
        }
        switch (msg_type) {

            case SUCCESS:
                return "<i class='fa fa-check success-found'></i> <span class='success-found'>" + message + "</span>";
            case FAILURE:
                return "<i class='fa fa fa-exclamation-triangle error-found'></i> <span class='error-found'>" + message;
            case WARNING:
                return "<i class='fa fa-exclamation-circle error-found'></i> <span class='error-found'>" + message + "</span>";
        }
    };
};
sof_detail_in_invoice = function() {
    this.get_data = function(obj) {
        return SINGLE_BLOCK + '<a  class="relcomplieNeeded" ng-click="showFullDetails(\'' + obj.pg_PAYMENT_REFERENCE + '\')" data-toggle="modal" data-target="#detail_modal">' + obj.invoice_ID + '</a>' + COMPLETE_SPAN;
    };
};
get_addnl_detail = function() {
    this.get_data = function(obj, index) {
        return SINGLE_BLOCK + '<a  class="relcomplieNeeded" onClick="showAddnlDetails(\'' + index + '\')" data-toggle="modal" data-target="#addnl_detail_modal">View</a>' + COMPLETE_SPAN;
    };
};
sof_detail_in_amount = function() {
    this.get_data = function(obj) {
        return SINGLE_BLOCK + '<a  class="relcomplieNeeded" ng-click="showFullDetails(\'' + obj.pg_PAYMENT_REFERENCE + '\')" data-toggle="modal" data-target="#detail_modal">' + get_formatted_data(obj.invoice_AMT, AMOUNT) + '</a>' + COMPLETE_SPAN;
    }
}
get_additional_data = function() {
    this.get_data = function(obj, index) {
        try {
            if (obj.addnl_info != null && obj.addnl_info != "") {
                var json = JSON.parse(obj.addnl_info);
                if (!json.hasOwnProperty("store_name") && !json.hasOwnProperty("store_id")) {
                    return SINGLE_BLOCK + '<a  class="relcomplieNeeded" ng-click="showEasyPayData(\'' + index + '\')" data-toggle="modal" data-target="#additional_data_modal">View</a>' + COMPLETE_SPAN;
                } else {
                    console.log("deafult addnl data ");
                }
            } else {
                console.log("no addnl data");
            }
        } catch (err) {
            console.log("addnl data parse error " + err);
        }
        return " ";
    };
};
get_no_wrap = function() {
    this.get_data = function(data) {
        if (data != undefined && data != null && data != "") {
            return SINGLE_BLOCK + data + COMPLETE_SPAN;
        } else {
            return " ";
        }
    }
}
get_account_type_map = function() {
    var act_type_map = {
        "N": "Nodal",
        "Y": "Escrow"
    };
    this.get_data = function(act_type) {
        return act_type_map[act_type];
    }
}
get_payout_detail_on_utr = function() {
    this.get_data = function(obj) {
        //'<a ng-click="fetch_detail('+$scope.u_data[i].urn+')" class="relcomplieNeeded">'+$scope.u_data[i].urn+'</a>',
        return '<a ng-click="fetch_detail(' + obj.urn + ')" class="relcomplieNeeded1">' + obj.urn + '</a>';
    }
}
get_amt_without = function() {
    this.get_data = function(data) {
        return changeCurrencyFormat(data);
    }
}
get_payout_detail_on_amt = function() {
    this.get_data = function(obj) {

        //'<a ng-click="fetch_detail('+$scope.u_data[i].urn+')" class="relcomplieNeeded">'+$scope.u_data[i].urn+'</a>',
        return '<a ng-click="fetch_detail(' + obj.urn + ')" class="relcomplieNeeded1">' + get_formatted_data(obj.tran_amt, AMOUNT) + '</a>';
    }
}
get_split_payout_detail_on_amt = function() {
    this.get_data = function(obj) {

        //'<a ng-click="fetch_detail('+$scope.u_data[i].urn+')" class="relcomplieNeeded">'+$scope.u_data[i].urn+'</a>',
        return '<a ng-click="fetch_detail(' + obj.urn + ')" class="relcomplieNeeded1">' + get_formatted_data(obj.payment_amt, AMOUNT) + '</a>';
    }
}
get_instrument_address = function() {
    this.get_data = function(obj) {
        var payment_list = obj.payment_list;
        var card_holder_name = "";
        for (var i = 0; i < payment_list.length; i++) {
            if (payment_list[i].address_type == "C" || payment_list[i].address_type == "D") {
                card_holder_name += payment_list[i].card_holder_name;
            } else if (payment_list[i].address_type == "U") {
                card_holder_name += payment_list[i].address;
            }
        }
        if (card_holder_name == "null") {
            return "";
        }
        return card_holder_name;
    }
}
get_payment_address = function() {
    this.get_data = function(obj) {
        var payment_list = obj.payment_list;
        var instrument_address = "";
        for (var i = 0; i < payment_list.length; i++) {
            if (isEmpty(payment_list[i].card_number)) {
                instrument_address += payment_list[i].address;
            } else {
                instrument_address += payment_list[i].card_number;
            }
        }
        if (instrument_address == null) {
            return "";
        }
        return instrument_address;
    }
}
get_instrument_id = function() {
    this.get_data = function(obj) {
        var payment_list = obj.payment_list;
        var instrument_id = "";
        for (var i = 0; i < payment_list.length; i++) {
            if (payment_list[i].address_type == "C" || payment_list[i].address_type == "D") {
                instrument_id += payment_list[i].card_number;
            }
        }
        if (instrument_id == "null") {
            return "";
        }
        return instrument_id;
    }
}
get_instrument_type = function() {
    this.get_data = function(obj) {
        var payment_list = obj.payment_list;
        var instrument_type = "";
        for (var i = 0; i < payment_list.length; i++) {
            if (payment_list[i].address_type == "C" || payment_list[i].address_type == "D") {
                var card_info = payment_list[i].card_info; //
                instrument_type += card_info.split("-")[card_info.split("-").length - 1];
            }
        }
        if (instrument_type == "null") {
            return "";
        }
        return instrument_type;
    }
}
get_recon_date_wo_time = function() {
    this.get_data = function(data) {
        if (data) {
            var date = [];
            date = data.split(' ');
            date = date[0].split('-');
            data = date[2] + '-' + date[1] + '-' + date[0];
            return data;
        } else {
            return data;
        }
    }
}
get_recon_date_w_time = function() {
    this.get_data = function(data) {
        if (data) {
            var date = [];
            date = data.split(' ');
            var time = date[1];
            date = date[0].split('-');
            data = date[2] + '-' + date[1] + '-' + date[0];
            return data + ' ' + time;
        } else {
            return data;
        }
    }
}

get_recon_amt = function() {
    this.get_data = function(data) {
        return changeCurrencyFormat(data);
    }
}
payFeeWithCashOrCheque = function() {
    this.get_data = function(obj) {
        return '<a ng-click="setFeeDataToPayByOtherOption( \'' + obj.payment_reference + '\',' + obj.invoice_amt + ')"' +
            'class="relcomplieNeeded" data-toggle="modal" data-target="#payWithOtherMethod">Pay</a>' +
            ' /  <a ng-click="getFeeDetial_pend( \'' + obj.payment_reference + '\')"' +
            ' class="relcomplieNeeded" data-toggle="modal" data-target="#pendFeeModify">Modify</a>';
    };
};
feeClaimPorcess = function() {
    this.get_data = function(obj) {
        return '<a ng-click="fetchPendFeesForAdm( \'' + obj.payment_reference + '\',\'' + obj.consumer_id + '\',' + obj.invoice_amt + ')"' +
            'class="relcomplieNeeded" data-toggle="modal" data-target="#pendFeeForAdm">Claim</a>';
    };
};
fetchFeeData = function() {
    this.get_data = function(obj) {
        return '<a ng-click="getFeeDetial_main( \'' + obj.payment_reference + '\',\'' + get_formatted_data(obj.sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP_NO_SPAN) + '\',\'' + get_formatted_data(obj.payment_date, DATE) + '\',\'' + get_formatted_data(obj.address_type, DESCRIPTION, FUNC_GET_PAYMENT_STATUS) + '\')" class="relcomplieNeeded" data-toggle="modal" data-target="#feeDetail">Details </a>';
    };
};
resend_fee_req = function() {
    this.get_data = function(obj, index) {
        //console.log(obj)
        //console.log(index)
        if (obj.sub_status == "I") {
            if (obj.mobile_no == undefined || obj.mobile_no == null || obj.mobile_no == "") {
                return obj.address = "N/A";
            }
            return obj.mobile_no + '</br><a ng-click="resendFeeReq( \'' + obj.payment_reference + '\')" class="relcomplieNeeded">Resend</a>';
        } else {
            return obj.address = "N/A";
        }
    }
};
get_reverse_checkbox = function() {
    this.get_data = function(obj, index) {
        //'<input type="checkbox" name="CheckboxName'+ (index) +'" onclick = "Funclicked('+ (index) +' ,'+ i +')" class="checkbox" />'
        if (obj.sub_status == "C" || obj.sub_status == "V") {
            return '<input type="checkbox" name="CheckboxName' + (index) + '" onclick = "checkbox_clicked(' + index + ')" class="checkbox" />';
        }
        return " ";
    };
};
get_reverse_radiobox = function() {
    this.get_data = function(obj, index) {
        //'<input type="checkbox" name="CheckboxName'+ (index) +'" onclick = "Funclicked('+ (index) +' ,'+ i +')" class="checkbox" />'
        if (obj.sub_status == "C" || obj.sub_status == "V") {
            return '<input type="radio" name="RadioboxName" value="' + (index) + '" class="checkbox" />';
        }
        return " ";
    };
};
get_claim_checkbox = function() {
    this.get_data = function(obj, index) {
        return '<input type="checkbox" name="CheckboxName' + (index) + '" onclick = "checkbox_clicked(' + index + ')" class="checkbox" />';
    };
};
get_time = function() {
    this.get_data = function(data) {
        return data.split(" ")[1];
    }

}
get_revd_amt_detail = function() {
    this.get_data = function(obj, index) {
        if (obj.sub_status == "V" || obj.sub_status == "R") {
            return '<a onclick="showPartialDetail ( ' + index + ' )" class="pull-right"  data-toggle="modal" data-target="#detail">' + get_formatted_data(obj.revd_amt, AMOUNT) + '</a>';
        } else {
            return get_formatted_data(obj.revd_amt, AMOUNT);
        }
    }
}
get_failed_description = function() {
    this.get_data = function(obj) {
        if (obj.error_desc != undefined) {
            return obj.error_desc;
        }
        var description = "N/A";
        if (obj.attempt_details.length > 0) {
            var latest_obj = obj.attempt_details[obj.attempt_details.length - 1];
            if (latest_obj.additional_data != null)
                description = latest_obj.additional_data;
        }
        if (description === undefined || obj.description == "N/A") {
            if (obj.sub_status.includes("F"))
                description = "Payment attempt failed.";
            else if (obj.sub_status.includes("X"))
                description = "Aborted.";
            else
                description = "N/A";

        }
        return description;
    };
};
get_attempt_detail = function() {
    this.get_data = function(obj) {
        if (obj.sub_status == "C" || obj.sub_status == "V" || obj.sub_status == "N") {
            return (new Object({
                "date": obj.payment_date,
                "name": null,
                "value": obj.payment_reference,
                "status": obj.sub_status,
                "invoice_id": obj.invoice_id,
                "mobile_or_email": obj.address,
                "payment_reference": obj.payment_reference,
                "invoice_amt": obj.invoice_amt,
                "total_amt": obj.total_amt,
                "clicked": false,
                "data": obj
            }));
        } else {
            return (new Object({
                "date": obj.payment_date,
                "name": null,
                "value": obj.payment_reference,
                "status": obj.sub_status,
                "invoice_id": obj.invoice_id,
                "mobile_or_email": obj.address,
                "payment_reference": obj.payment_reference,
                "invoice_amt": obj.invoice_amt,
                "total_amt": obj.total_amt,
                "data": obj
            }));
        }
    };
};
get_customer_ref = function() {
    this.get_data = function(obj) {
        if (obj.fmt_consumer_id != "" && obj.fmt_consumer_id != FONE_PAISA_NUMBER) {
            return obj.fmt_consumer_id;
        } else if (obj.fmt_consumer_id == "" && obj.consumer_id != FONE_PAISA_NUMBER && obj.consumer_id != "") {
            return obj.consumer_id;
        } else if ((obj.fmt_consumer_id == null || obj.fmt_consumer_id == "") && (obj.consumer_id == null || obj.consumer_id == "") && obj.address != "" && obj.address_type == "U") {
            return obj.address;
        } else {
            return " ";
        }
    };
};
var get_amt_with = function() {
    this.get_data = function(amt) {
        if (amt != null) {
            amt = parseFloat(amt);
        } else {
            amt = 0.0;
        }
        return RIGHT_JUSTIFIED + changeCurrencyFormat(amt) + COMPLETE_SPAN;
    };
};
var get_amt_for_dr_cr = function() {
    this.get_data = function(amt, cr_dr_ind) {
        if (amt != null) {
            amt = parseFloat(amt);
        } else {
            amt = 0.0;
        }
        if (cr_dr_ind == 'C') {
            return CREDIT_AMOUNT_WITH_RED_SPAN + changeCurrencyFormat(amt) + COMPLETE_SPAN;
        } else {
            return DEBIT_AMOUNT_WITH_RED_SPAN + changeCurrencyFormat(amt) + COMPLETE_SPAN;
        }

    };
};
resend_sms_email = function() {
    this.get_data = function(obj, index) {
        //console.log(obj)
        //console.log(index)
        if (obj.sub_status == "I") {
            if (obj.mobile_no == undefined || obj.mobile_no == null || obj.mobile_no == "") {
                obj.address = "N/A";
            }
            return obj.mobile_no + '</br><a class="relcomplieNeeded" data-target="#RESEND" onclick="resend_sms_mobile(\'' + index + '\'\,\'' + obj.mobile_no + '\')" data-toggle="modal" align="left" >Send</a>';
        }
    };
};
get_payment_detail = function() {
    this.get_data = function(obj, index) {
        //obj = get_failure_reason(obj,index)
        //console.log(obj)
        return SINGLE_BLOCK + get_failure_link(index, obj.payment_reference) + COMPLETE_SPAN;
    };
};
get_invoice_detail = function() {
    this.get_data = function(obj, index) {
        if (obj.sub_status == "I" && $("#TranType").html() == "Pending " && window.location.href.includes("merchant.html")) {
            //return SINGLE_BLOCK +'<a ng-click="cancel_invoice_module( \''+ obj.payment_reference+'\',\''+get_formatted_data(obj.sub_status, DESCRIPTION, FUNC_GET_STATUS_MAP)+'\')" onclick="show_invoice_detail('+index+')" align="left" data-toggle="modal" data-target="#detail_modal" class="relcomplieNeeded">'+obj.invoice_id+'</a>'+ COMPLETE_SPAN;
            return SINGLE_BLOCK + '<a onclick="cancel_invoice_module(' + index + ')" align="left" data-toggle="modal" data-target="#detail_modal">' + obj.invoice_id + '</a>' + COMPLETE_SPAN;
        } else {
            return SINGLE_BLOCK + obj.invoice_id + COMPLETE_SPAN;
        }
        /*if(obj.failed_data  != null && obj.failed_data != ''){
        	return SINGLE_BLOCK + get_failure_link(index,obj.invoice_id) + COMPLETE_SPAN;
        }
        else{
        	return SINGLE_BLOCK + obj.invoice_id + COMPLETE_SPAN;
        }*/
    };
};
get_amt = function() {
    this.get_data = function(amt) {
        return RIGHT_JUSTIFIED + changeCurrencyFormat(amt) + COMPLETE_SPAN;
    };
};
get_date = function() {
    this.get_data = function(date) {
        if (date == undefined || date == null || date == "") {
            return " ";
        }
        return (getFormattedDates(date)).toString();
    };
};
get_date_time = function() {
    this.get_data = function(data) {
        if (isEmpty(data)) {
            return "N/A";
        } else {
            console.log(data);
            return SINGLE_BLOCK + (getFormattedDates(data.split(" ")[0])).toString() + " " + COMPLETE_SPAN + NEW_LINE + data.split(" ")[1];
        }
    };
};
date_time_rev = function() {
    this.get_data = function(payment_date) {
        var x = payment_date;
        payment_time = payment_date.split(" ")[1];
        return x.split(" ")[0] + NEW_LINE + payment_time;

    };
};
get_payment_status = function() {
    this.get_data = function(obj) {
        if (obj == undefined) {
            return "";
        }
        var payment_list = obj.payment_list;
        //var x = address_typeMap[payment_status];
        var fund_sources = "";
        for (var i = 0; i < payment_list.length; i++) {
            var fund_source = address_typeMap[payment_list[i].address_type];
            if (fund_source != null && fund_source != undefined) {
                fund_sources += (fund_source + " ");
            }
        }
        return fund_sources;
    };
};
get_status_map = function() {
    this.get_data = function(x) {
        return SINGLE_BLOCK + subStatusMap[x] + COMPLETE_SPAN;
    };
};
get_status_map_no_span = function() {
    this.get_data = function(x) {
        return subStatusMap[x];
    };
};
address_typeMap = {
    "A": "Debit Card",
    "B": "Virtual Account",
    /*"B":"Bank Account",*/
    "C": "Credit Card",
    "D": "Debit Card",
    "E": "fPEasy Wallet",
    "H": "EMI",
    "I": "IMPS",
    "W": "fonePaisa Wallet",
    "V": "fonePaisa Credit",
    "N": "Netbanking",
    "T": "Other Wallet",
    "U": "UPI",
    "M": "fonepaisa Merchant",
    "S": "Cash",
    "R": "Demand Draft",
    "Q": "Cheque",
    "P": "Prepaid Wallet"
}; //,"O":"Mobile Number","L":"Email"
subStatusMap = {
    "I": "Initiated",
    "C": "Completed",
    "P": "Partial Pay",
    "X": "Cancelled",
    "R": "Reversed",
    "E": "Reversal",
    "F": "Failed",
    "N": "Pending Confirmation",
    "J": "Rejected",
    "D": "Expired",
    "V": "Partial Reversed",
    "G": "Completed"
};
status1Map = {
    "X": "Attempted",
    "W": "Attempt timed out",
    "I": "Payment in progress",
    "C": "Attempted",
    "S": "Successful",
    "F": "Failed",
    "R": "R",
    "P": "P",
    "V": "V"
};
getFormattedDates = function(inputFormat) {
    if (inputFormat == undefined || inputFormat == null) {
        return "";
    }

    function pad(s) {
        return (s < 10) ? '0' + s : s;
    }
    //console.log(inputFormat)
    var d = new Date(inputFormat.substr(0, 10));
    //console.log(d.getDate())
    //console.log(d.getMonth()+1)
    //console.log(d.getFullYear())
    return [pad(d.getDate()) + '/' + pad(d.getMonth() + 1) + '/' + d.getFullYear()];
};
getAmountFromFormattedAmount = function(formatted_amt){
	  formatted_amt = formatted_amt.replace(/,/g,'');
	  console.log("formatted_amt "+formatted_amt);
	  return (parseFloat(formatted_amt)).toFixed(2);
}
changeCurrencyFormat = function(num) {
    if (num != undefined || num != null || num != "N/A" || num != "NA") {
        num = (parseFloat(num)).toFixed(2);
    }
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
var generate_resend_message = function(resend_index) {
    return '<a onclick="clicked(' + resend_index + ')" align="left" ">Resend</a>';
}
var get_failure_link = function(failed_index, data) {
    return '<a onclick="showFailDetail(' + failed_index + ')" align="left"  data-toggle="modal" data-target="#detail_modal">' + data + '</a>';
}
clear_screen = function() {
    $("#f_final_status").html("")
    $("#f_attempts").html("")
    $("#f_pg_id").html("")
    $("#f_user_id").html("")
    $("#pg_order_id").html("")
    $("#f_status").html("")
    $("#f_mercnant_name").html("")
    $("#f_mercnant_id").html("")
    $("#f_payment_date").html("")
    $("#f_amount").html("")
    $("#f_payment_reference").html("");
    $("#f_payment_time").html("");
    $("#instr_type").html("");
    $("#instr_details").html("");
    $("#card_holder_name").html("");
    $("#ip_address").html("");
    $("#reversed_amount").html("");
}
//Payment source  Flag defination for external pg reference
var sourceTypeMap = {
    "CC": "CREDIT CARD",
    "DC": "DEBIT CARD",
    "NB": "NET BANKING",
    "UP": "UPI",
    "TA": "TRADE ACCOUNT",
    "OW": "OTHERS WALLET",
    "AM": "DEBIT CARD WITH ATM",
    "IP": "IP",
    "EM": "EMI",
    "MW": "MERCHANT WALLET",
    "UP": "UPI"
};
showFailureReason = function(index) {
    clear_screen();
    var additional_data = null;
    if (logged_in_type == "S") {
        additional_data = $("#tabletoolsAll").DataTable().row(cur_index).data()[16]
    } else if (logged_in_type == "T") {
        additional_data = $("#tabletoolsAll").DataTable().row(cur_index).data()[10]
    } else {
        additional_data = $("#tabletoolsAll").DataTable().row(cur_index).data()[13]
    }
    console.log()
    var attept_details = JSON.parse(additional_data.name);
    console.log(attept_details)
    console.log(attept_details.attempts_data)
    var attempts_data = attept_details.attempts_data;
    console.log(index);
    console.log(attempts_data[index - 1]);
    var number_of_attempt = attempts_data.length;
    console.log(number_of_attempt);
    var attempts_data = attempts_data[index - 1]
    console.log(attempts_data);
    $("#f_attempts").html(String(number_of_attempt));
    $("#f_pg_id").html(attempts_data.pg_id)
    $("#f_user_id").html(attept_details.ruser_id)
    $("#pg_order_id").html(attempts_data.session_id)
    if (attempts_data.state == "R" || attempts_data.state == "P") {
        $(".reversed_amount").show();
        $("#reversed_amount").html(get_formatted_data(attempts_data.revd_amt, AMOUNT));
    } else {
        $(".reversed_amount").hide();
    }
    var pg_state = status2Map[attempts_data.state];
    $("#f_final_status").html(orgStatusMap[attept_details.txns_status])
    if (pg_state == "R" || pg_state == "P" || pg_state == "V") {
        if (attept_details.txns_status == "R" || attept_details.txns_status == "V") {
            if (document.URL.includes("fpopr")) {
                staus_indiv = {
                    "R": "Reversal requested",
                    "P": "Partial reversal requested",
                    "V": "Reversal request failed"
                };
            } else {
                staus_indiv = {
                    "R": "Reversal requested",
                    "P": "Partial reversal requested",
                    "V": "Reversal requested"
                };
            }
        } else {
            if (document.URL.includes("fpopr")) {
                staus_indiv = {
                    "R": "Auto reversal requested.",
                    "P": "Auto reversal requested.",
                    "V": "Auto reversal failed"
                };
            } else {
                staus_indiv = {
                    "R": "Auto reversal requested.",
                    "P": "Auto reversal requested.",
                    "V": "Auto reversal requested"
                };
            }
        }
        console.log(pg_state);
        console.log("#########################");
        pg_state = staus_indiv[pg_state];
        console.log("#########################");
    }
    $("#f_status").html(pg_state);
    $("#f_mercnant_name").html(attept_details.merchant_name)
    $("#f_mercnant_id").html(attept_details.merchant_id)
    $("#f_payment_date").html(get_formatted_data(attempts_data.attempt_date, DATE))
    $("#f_amount").html(get_formatted_data(attempts_data.total, AMOUNT));
    $("#f_payment_reference").html(attept_details.reference);
    $("#f_payment_time").html(get_formatted_data(attempts_data.attempt_date, TIME));
    $("#bank_name").html(get_formatted_data(attempts_data.bank));
    $("#card_holder_name").html(get_formatted_data(attempts_data.card_holder_name));
    $("#ip_address").html(get_formatted_data(attempts_data.ip_address));
    if (attempts_data.instrument_type == null || attempts_data.payment_type == "EM") {
        $("#instr_type").html(sourceTypeMap[attempts_data.payment_type]);
    } else {
        $("#instr_type").html(get_formatted_data(attempts_data.instrument_type));
    }
    if (attempts_data.bank == null) {
        attempts_data.bank = " ";
    }
    if (attempts_data.card_type == null) {
        attempts_data.card_type = " ";
    } else {
        attempts_data.card_type = attempts_data.card_type;
    }
    if (attempts_data.instrument_detail != "null") {
        if (attempts_data.payment_type == "CC" || attempts_data.payment_type == "DC" || attempts_data.payment_type == "AM" || attempts_data.payment_type == "EM") {
            $("#instr_details").html(get_formatted_data(attempts_data.instrument_detail) + " - " +
                get_formatted_data(attempts_data.card_type) + " " + get_formatted_data(attempts_data.bank));
        } else {
            $("#instr_details").html(get_formatted_data(attempts_data.instrument_detail));
        }
    } else {
        $("#instr_details").html("N/A");
    }
    $("#failed_table").show().removeClass("hidden");
};

var orgStatusMap = {
    "I": "Initiated",
    "C": "Completed",
    "P": "Partial Pay",
    "X": "Cancelled",
    "R": "Reversed",
    "E": "Reversal",
    "F": "Failed",
    "N": "Pending Confirmation",
    "J": "Rejected",
    "V": "Partial Reversed",
    "D": "Expired",
    "G": "Others",
    "N/A": "N/A"
};
var roleMap = {
    "001": "001",
    "002": "Supervisor",
    "003": "Operator",
    "004": "Admin",
    "014": "Consumer",
    "S": "Supervisor",
    "O": "Operator",
    "A": "Admin",
    "C": "Consumer",
    "D": "Delivery agent",
    "F": "Finance",
    "G": "Agent"
};
var status2Map = {
    "W": "Attempt timed out.",
    "R": "R",
    "I": "Payment in progress.",
    "C": "Attempted.",
    "A": "Consumer reversal request failed.",
    "E": "Reversal requested.",
    "S": "Successful",
    "F": "Received failure from the issuer.",
    "T": "Partial Reversal Requested.",
    "P": "P",
    "V": "V",
    "X": "Attempted"
};
var failed_list = [];
var pg_session_list = [];
var getCookies = function() {
    var pairs = document.cookie.split(";");
    var cookies = {};
    for (var i = 0; i < pairs.length; i++) {
        var pair = pairs[i].split("=");
        cookies[pair[0]] = unescape(pair[1]);
    }
    return cookies;
};
var resend_sms_mobile = function(index, channel) {
    $("#RESEND div div div div div div div input").val("");
    if (channel == "N/A") {
        $("#existing_channel").hide();
    } else {
        $("#existing_channel").show();
    }
    cur_index = index;
    $("#resend").html("");
    $("#errorBox").html("");
}

function getParameterByName(name, url) {
    if (!url) url = window.location.href;
    name = name.replace(/[\[\]]/g, "\\$&"); // This is just to avoid case sensitiveness for query parameter name
    var regex = new RegExp("[?&]" + name + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}
var showPartialDetail = function(index) {
    var additional_data = "";
    if (logged_in_type == "S") {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[16]
    } else {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13]
    }
    $("#partial_detail > tbody").empty();
    $("#loading_partial_detail").show();
    $("#originalReference").html("Payment reference: " + additional_data.payment_reference + "  ");
    $("#originalInvoiceAmt").html("Invoice amount : " + additional_data.invoice_amt + "  ");
    var conv_fee = parseFloat(additional_data.total_amt) - parseFloat(additional_data.invoice_amt);
    $("#originalConvFee").html("Convenience fee: " + parseFloat(conv_fee).toFixed(2));
    var merchant_id = getCookies().xinstn_id;
    if ($('#auto').val() != undefined || $('#auto').val() != null) {
        var merch_id = $('#auto').val();
        merchant_id = merch_id.includes(' ') ? merch_id.split(" ")[0] : merch_id;
    }
    $.ajax({
        type: "POST",
        url: '/' + window.location.pathname.split('/')[1] + "/inquire/reversal",
        data: JSON.stringify({
            "status": 'R',
            "merchant_id": merchant_id,
            "orig_pay_ref": additional_data.payment_reference,
            "ver": "1.0"
        }),
        contentType: "application/json; charset=utf-8",
        dataType: 'application/json'
    }).always(function(response) {
        $("#loading_partial_detail").hide();
        var rev_data = JSON.parse(response.responseText);
        if (rev_data.resp_code == "0000") {
            var rev_list = rev_data.rev_list;
            if (rev_list.length == 0) {
                $('#partial_detail tbody').append('</br><th colspan="5" align=left class="child pull-left"><td>Unable to fetch reversed data!!!</td></th>');
            } else {
                for (var i = 0; i < rev_list.length; i++) {
                    rev_list[i].event_id = (rev_list[i].event_id == "RMER") ? "Merchant initiated" : "EMI interest component";
                    rev_list[i].date = getFormattedDate2(rev_list[i].created_at).split(" ")[0];
                    rev_list[i].time = getFormattedDate2(rev_list[i].created_at).split(" ")[1];
                    $('#partial_detail tbody').append('<tr class="child"><td>' + rev_list[i].rev_pay_ref + '</td><td>' + rev_list[i].date + '</td><td>' + rev_list[i].time + '</td><td align=right>' + parseFloat(rev_list[i].reverse_amt).toFixed(2) + '</td><td>' + rev_list[i].event_id + '</td></tr>');
                };
            }
        }
    });
    //$("#detailMessage").html((x=="RMER")?"Merchant has initiated partial reversed":"Zero cost EMI component");
};
var getFormattedDate2 = function(x) {
    x = new Date(x);
    var date = (x.getDate() > 9) ? x.getDate() + "/" : "0" + x.getDate().toString() + "/";
    var month = (x.getMonth() > 8) ? (x.getMonth() + 1) + "/" : "0" + (x.getMonth() + 1).toString() + "/" + x.getFullYear();
    var hour = (x.getHours() > 9) ? x.getHours() : "0" + x.getHours();
    var Minutes = (x.getMinutes() > 9) ? x.getMinutes() : "0" + x.getMinutes();
    var Seconds = (x.getSeconds() > 9) ? x.getSeconds() : "0" + x.getSeconds();
    return (date + month + " " + hour + ":" + Minutes + ":" + Seconds);
};
var checkbox_clicked = function(index) {
    str = "CheckboxName" + index;
    if (logged_in_type == "S") {
        ($("#tabletoolsAll").DataTable().row(index).data()[16]).clicked = document.getElementsByName(str)[0].checked;
    } else {
        ($("#tabletoolsAll").DataTable().row(index).data()[13]).clicked = document.getElementsByName(str)[0].checked;
    }
}
var setSelectInfo = function(index) {
    $("#tabletoolsReversal").DataTable().row(index).data()[9] = document.getElementsByName("Checkbox" + index)[0].checked;
}
//to get amount in words . Input amount in strings
getAmtInWords = function() {
    this.get_data = function(str) {
        var num = (Math.round(parseFloat(str) * 100) / 100).toString();
        var units = ["", "one ", "two ", "three ", "four ", "five ", "six ", "seven ", "eight ", "nine ", "ten ", "eleven ", "twelve ", "thirteen ", "fourteen ", "fifteen ", "sixteen ", "seventeen ", "eighteen ", "nineteen"];
        var tens = ["", "ten ", "twenty ", "thirty ", "forty ", "fifty ", "sixty ", "seventy ", "eighty ", "ninety "];
        var position = ["hundred ", "thousand ", "lakh ", "crore ", "paisa ", "rupee(s) "];
        var numArr = num.split(".");
        var intData = numArr[0].split("");
        var decNum;
        var decData;
        if (numArr.length == 1) {
            decNum = 0;
            decData = "0";
        } else {
            decNum = parseInt(numArr[1]);
            decData = numArr[1].split("");
        }
        var amtIn = "";
        for (var i = intData.length - 1, j = 0; i >= 0; i--, j++) {
            if (i == 0) {
                amtIn += units[parseInt(intData[j])];
            } else if (i == 1) {
                if (intData[j] == "1") {
                    var amt = parseInt(intData[j] + intData[j + 1]);
                    amtIn += units[amt];
                    break;
                } else {
                    amtIn += tens[parseInt(intData[j])];
                }
            } else if (i == 2) {
                if (intData[j] != "0") {
                    amtIn += units[parseInt(intData[j])] + position[0];
                }
            } else if (i == 3) {

                amtIn += units[parseInt(intData[j])] + position[1];
            } else if (i == 4) {
                if (intData[j] == "1") {
                    var amt = parseInt(intData[j] + intData[j + 1]);
                    amtIn += units[amt] + position[1];
                    i--;
                    j++;
                } else if (intData[j] + intData[j + 1] == "00") {
                    i--;
                    j++;
                } else {
                    amtIn += tens[parseInt(intData[j])];
                }
            } else if (i == 5) {
                amtIn += units[parseInt(intData[j])] + position[2];
            } else if (i == 6) {
                if (intData[j] == "1") {
                    var amt = parseInt(intData[j] + intData[j + 1]);
                    amtIn += units[amt] + position[2];
                    i--;
                    j++;
                } else if (intData[j] + intData[j + 1] == "00") {
                    i--;
                    j++;
                } else {
                    amtIn += tens[parseInt(intData[j])];
                }
            } else if (i == 7) {
                amtIn += units[parseInt(intData[j])] + position[3];
            } else if (i == 8) {
                if (intData[j] == "1") {
                    var amt = parseInt(intData[j] + intData[j + 1]);
                    amtIn += units[amt] + position[1];
                    i--;
                    j++;
                } else if (intData[j] + intData[j + 1] == "00") {
                    i--;
                    j++;
                } else {
                    amtIn += tens[parseInt(intData[j])];
                }
            }
        }
        amtIn += position[5];
        if (decNum == 0) {
            amtIn += "";
        } else if (decData.length == 1) {
            amtIn += tens[parseInt(decData[0])] + position[4];
        } else {
            if (decData[0] == "1") {
                var amt = parseInt(decData[0] + decData[1]);
                amtIn += units[amt] + position[4];
            } else {
                amtIn += tens[parseInt(decData[0])];
                amtIn += units[parseInt(decData[1])] + position[4];
            }
        }
        console.log("tot " + amtIn);
        return amtIn.charAt(0).toUpperCase() + amtIn.slice(1);;
    };
};
fetch_split_instr = function() {
    $("#failed_table").hide();
    $("#split_table").show().removeClass("hidden");
    $('#split_table tbody').html(" ");
    var request_Object = Object.create(null);
    request_Object.payment_reference = ($("#paymentReference").html().split(":")[1]).trim();
    request_Object.fmt_user_id = getCookies()[" xfmt_user_id"];
    request_Object.instn_id = getCookies()['xinstn_id'];
    var arr = window.location.pathname.split('/');
    var path = '/' + arr[1];
    $.ajax({
        type: "POST",
        url: '/' + window.location.pathname.split('/')[1] + "/fetch/bene/instr",
        data: JSON.stringify(request_Object),
        contentType: "application/json; charset=utf-8",
        dataType: 'application/json'
    }).always(function(response) {
        console.log("finished" + JSON.stringify(response.responseText));
        var resp_data = JSON.parse(response.responseText);
        var bene_list = resp_data.bene_details;
        console.log("TEST" + JSON.stringify(response.responseText.bene_details));
        if (bene_list != null) {
            for (var i = 0; i < bene_list.length; i++) {
                $('#split_table tbody').append('<tr class="child"><td>' + (i + 1) + '</td><td>' +
                    get_formatted_data(bene_list[i].beneficiary_id) + '</td><td>' + get_formatted_data(bene_list[i].beneficiary_name) + '</td><td align=right>' + get_formatted_data(parseFloat(bene_list[i].amount).toFixed(2), AMOUNT) + '</td></tr>');
            }
        } else {
            $('#split_table tbody').append('<tr class="child"><td align=center colspan=4>No split settlement instruction exist !!!</td></tr>');
        }
    });
};
fetch_attempt_detail = function(meta_object, index) {
    var request_Object = Object.create(null);
    request_Object.reference = meta_object.value;
    request_Object.fmt_user_id = getCookies()[" token"];
    request_Object.fmt_user_id = getCookies()[" xfmt_user_id"];
    request_Object.user_id = getCookies()[" user_id"];
    request_Object.instn_id = getCookies()['xinstn_id'];
    var arr = window.location.pathname.split('/');
    var path = '/' + arr[1];
    $("#failed_loader").show();
    $.ajax({
        type: "POST",
        url: '/' + window.location.pathname.split('/')[1] + "/attempt/detail/inquire",
        data: JSON.stringify(request_Object),
        contentType: "application/json; charset=utf-8",
        dataType: 'application/json'
    }).always(function(response) {
        $("#failed_loader").hide();
        console.log("finished" + response.responseText);
        meta_object.name = response.responseText;
        var additional_data = null;
        showFailDetails(index);
    });
}
showFailDetail = function(index) {
    $('#table1 tbody').html("");
    cur_index = index;
    $("#cancel_invoice").hide();
    $("#table1").hide().addClass("hidden");
    $("#split_table").show().addClass("hidden");
    $("#failed_table").show().addClass("hidden");
    $("#response_msg").html("");
    this.compile_done = true;
    var additional_data = "";
    if (logged_in_type == "S") {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[16];
    } else if (logged_in_type == "T") {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[10];
    } else {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13];
    }
    if (additional_data.status == "C" && split_instr_enabled != null && split_instr_enabled == "Y") {
        $("#split_table").show();
        $("#split_link").show();
    } else {
        $("#split_table").hide();
        $("#split_link").hide();
    }
    if (additional_data.name == undefined || additional_data.name == null) {
        fetch_attempt_detail(additional_data, index);
    } else {
        showFailDetails(index);
    }
};
showFailDetails = function(index) {
    $("#table1").show().removeClass("hidden");
    var additional_data = "";
    if (logged_in_type == "S") {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[16];
    } else if (logged_in_type == "T") {
        console.log("logged_in_type" + logged_in_type);
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[10];
    } else {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13];
    }
    var x = JSON.parse(additional_data.name);
    state = subStatusMap[additional_data.status];
    $("#paymentReference").html("Payment Reference : " + x.reference);
    var attempt_details = [];
    attempt_details = x.attempts_data;
    $("#myModalLabel1").html("Payment Attempt Detail");
    $("#failed_table").hide();
    $("#failed_loader").hide();
    if (attempt_details == undefined || attempt_details == null || attempt_details.length == 0) {
        $("#response_msg").html("No attempt has been made against this transaction");
        return;
    }
    $('#table1 tbody').html("");
    var failed_list = [];
    var x = 1;
    for (var i = 0; i < attempt_details.length; i++) {
        var obj = Object.create(null);
        obj.status = status1Map[attempt_details[i].state];
        if (attempt_details[i].state == 'X' || attempt_details[i].state == 'x') {
            obj.status = "Cancelled";
        }
        console.log("#########################");
        console.log(state);
        console.log("#########################");
        console.log(obj.status);
        console.log("#########################");
        var staus_indiv = "";
        if (obj.status == "R" || obj.status == "P" || obj.status == "V") {
            if (state == "Reversed" || state == "Partial Reversed") {
                if (document.URL.includes("fpopr")) {
                    staus_indiv = {
                        "R": "Reversal requested",
                        "P": "Partial reversal requested",
                        "V": "Reversal request failed"
                    };
                } else {
                    staus_indiv = {
                        "R": "Reversal requested",
                        "P": "Partial reversal requested",
                        "V": "Reversal requested"
                    };
                }
            } else {
                if (document.URL.includes("fpopr")) {
                    staus_indiv = {
                        "R": "Auto reversal requested",
                        "P": "Auto reversal requested",
                        "V": "Auto reversal failed"
                    };
                } else {
                    staus_indiv = {
                        "R": "Auto reversal requested",
                        "P": "Auto reversal requested",
                        "V": "Auto reversal requested"
                    };
                }
            }
            console.log(obj.status);
            console.log("#########################");
            obj.status = staus_indiv[obj.status];
            console.log("#########################");
        }
        console.log(obj.status);
        console.log("#########################");
        if (obj.status == undefined) {
            obj.status = "N/A";
        }

        if (isEmpty(attempt_details[i].additional_data)) {
          
            obj.bank_reason = "N/A";
        } else {
            obj.bank_reason = attempt_details[i].additional_data;
        }
        if (isEmpty(attempt_details[i].fp_err_msg_fp_err_code)) {

            obj.reason = "N/A";
        } else {
            obj.reason = attempt_details[i].fp_err_msg_fp_err_code;
        }
        pg_session_list[x] = attempt_details[i].session_id;
        var y = attempt_details[i].attempt_date;
        if (y != undefined) {
            obj.date = y.split(" ")[0];
            obj.time = y.split(" ")[1];
        }
                console.log("obj.reason" + obj.reason + "obj.bank_reason" + obj.bank_reason);
        if (document.URL.includes('fpopr')) {
           
            $('#table1 tbody').append('<tr class="child"><td >' + x + '</td><td>' + get_formatted_data(obj.date, DATE) + '</td>' +
                '<td>' + obj.time + '</td><td><a onClick="showFailureReason(' + x++ + ')">' + obj.status + '</a></td><td id="Reason">' + obj.reason + '</td><td id ="BankReason">' + obj.bank_reason + '</td></tr>');

        } else {
         
            $('#table1 tbody').append('<tr class="child"><td >' + x + '</td><td>' + get_formatted_data(obj.date, DATE) + '</td>' +
                '<td>' + obj.time + '</td><td><a onClick="showFailureReason(' + x++ + ')">' + obj.status + '</a></td><td id="Reason">' + obj.reason + '</tr>');
        }
    }
    $("#split_table").hide();
    return failed_list;
};
cancel_invoice_module = function(index) {
    $("#myModalLabel1").html("Invoice Detail");
    $("#split_table").hide();
    $('#table1 tbody').html(" ");
    $("#cancel_invoice").show();
    $("#split_link").hide();
    $("#Reason").hide();
    $("#failed_loader").hide();
    $("#response_msg").html("");
    var obj;
    if (logged_in_type == "S") {
        cur_obj = $("#tabletoolsAll").DataTable().row(index).data()[16];
        obj = $("#tabletoolsAll").DataTable().row(index).data()[16];
    } else {
        cur_obj = $("#tabletoolsAll").DataTable().row(index).data()[13];
        obj = $("#tabletoolsAll").DataTable().row(index).data()[13];
    }
    $("#paymentReference").html("Invoice ID : " + obj.invoice_id);
    var date = getFormattedDate2(obj.date).split(" ")[0];
    var time = getFormattedDate2(obj.date).split(" ")[1];
    $('#table1 tbody').append('<tr class="child"><td>' + 1 + '</td><td>' + date + '</td><td>' + time + '</td><td>' + subStatusMap[obj.status] + '</td></tr>');
};
cancel_invoice = function() {
    console.log("Payment reference that need to be cancelled :" + $("#paymentReference").html().split(":")[1]);
    console.log(cur_obj.toString());
    var auth_obj = Object.create(null);
    auth_obj.token = getCookies()['token'];
    auth_obj.instnId = getCookies()['xinstn_id'];
    auth_obj.userId = getCookies()['xuser_id'];
    auth_obj.payerList = [];
    var payer_list = Object.create(null);
    payer_list.payment_reference = cur_obj.payment_reference;
    payer_list.invoice_amt = cur_obj.invoice_amt;
    auth_obj.payerList.push(payer_list);
    console.log(JSON.stringify(auth_obj));
    $("#failed_loader").show();
    $.ajax({
        type: "POST",
        url: '/' + window.location.pathname.split('/')[1] +
            "/merchant/cancel/payments",
        data: JSON.stringify(auth_obj),
        contentType: "application/json; charset=utf-8",
        dataType: 'application/json'
    }).always(
        function(response) {
            $("#failed_loader").hide();
            var obj = JSON.parse(response.responseText);
            if (obj.respCode != undefined && obj.respCode == "0000") {
                if (obj.successArr[0][1] != undefined && obj.successArr[0][1] == "0000") {
                    $("#response_msg").html("Your invoice has been " + obj.successArr[0][2]);
                } else {
                    $("#response_msg").html(obj.successArr[0][2]);
                }
            } else {
                $("#response_msg").html(obj.respMsg);
            }
            setTimeout(function() {
                $("#response_msg").html(" ");
            }, 5000);
        });
};
clicked_resend_message = function(index) {
    $("#resend").html(" ");
    var myCookies = getCookies();
    var enqData = Object.create(null);
    enqData.userId = myCookies[' xuser_id'];;
    enqData.instnId = myCookies[' xinstn_id'];
    enqData.token = myCookies['xtoken'];
    enqData.device_id = myCookies[' xdevice_id'];
    enqData.fmt_user_id = myCookies[' xfmt_user_id'];
    var additional_data = "";
    if (logged_in_type == "S") {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[16];
    } else {
        additional_data = $("#tabletoolsAll").DataTable().row(index).data()[13];
    }

    enqData.invoiceId = additional_data.invoice_id;
    console.log(JSON.stringify(enqData));
    var arr = window.location.pathname.split('/');
    var path = '/' + arr[1];
    var data;
    $.ajax({
        type: "POST",
        url: path + "/resend/message",
        data: JSON.stringify(enqData),
        contentType: "application/json; charset=utf-8",
        dataType: 'application/json'
    }).done(function(response) {
        var responseData = JSON.parse(response.responseText);
        if (responseData.respCode == "0000") {
            $("#resend").html("<p>SMS/Email has been sent successfully.</p>");
        } else {
            $("#resend").html("<p>SMS/Email has not been sent.Please try again.</p>");

        }
    }).fail(function(response) {
        var responseData = JSON.parse(response.responseText);
        if (responseData.respCode == "0000") {
            $("#resend").html(get_formatted_data("SMS/Email has been sent successfully", MESSAGE, '', SUCCESS));
        } else {
            $("#resend").html(get_formatted_data("SMS/Email has not been sent.Please try again.", MESSAGE, '', FAILURE));
        }
    });
    setTimeout(function() {
        $("#resend").html(" ");
    }, 8000);
};
var showAddnlDetails = function(index) {
    $("#addnl_data").html("");
    var additional_data = $("#tabletoolsAll").DataTable().row(index).data()[10];
    var addnl_data = JSON.parse(additional_data.data.addnl_info);
    var displayDiv = "";
    for (var i in addnl_data) {
        displayDiv += "<tr><td>" + i + "</td>";
        displayDiv += "<td>" + addnl_data[i] + "</td></tr>";
    }
    $("#addnl_data").html(displayDiv);
};

function isEmpty(val) {
    if (val == null || val == undefined || val == "" || val.toString().trim() == "") {
        return true;
    }
    return false;
}

function RegExValidation(text, reg) {
    var regex = new RegExp(reg);
    return regex.test(text);
}

function setDateStartForMoment(moment) {
    moment.hour(0);
    moment.minute(0);
    moment.second(0);
    return moment;
}

function setDateEndForMoment(moment) {
    moment.hour(23);
    moment.minute(59);
    moment.second(59);
    return moment;
}

var overlayCount = 0;

function displayOverlay() {
    if (overlayCount == 0) {
        document.getElementById("overlay").style.display = "block";
    }
    overlayCount++;
}

function hideOverlay() {
    overlayCount--;
	    if (overlayCount == 0) {
	        document.getElementById("overlay").style.display = "none";
	    }
}
	showError = function(errorBoxId, errMsg) {
		$("#" + errorBoxId).html("").addClass("hidden");
		$("#" + errorBoxId).html(get_formatted_data(errMsg,MESSAGE,'',FAILURE)).removeClass("success-found hidden").addClass("error-found ");
	}
	clearError = function(errorBoxId) {
		$("#" + errorBoxId).html("").addClass("hidden");
	}
	showSuccess = function(errorBoxId, errMsg) {
		$("#" + errorBoxId).html("").addClass("hidden");
		$("#" + errorBoxId).html(get_formatted_data(errMsg,MESSAGE,'',SUCCESS)).removeClass("error-found hidden").addClass("success-found ");
	}
	function allowNumeric(evt) {
        evt = (evt) ? evt : window.event;
        var charCode = (evt.which) ? evt.which : evt.keyCode;
        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
            return false;
        }
        return true;
    }
	function numberMobile(e){
	    e.target.value = e.target.value.replace(/[^\d]/g,'');
	    return false;
	}