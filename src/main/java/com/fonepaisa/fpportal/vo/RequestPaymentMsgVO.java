package com.fonepaisa.fpportal.vo;

import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dto.PaymentDetail;

public class RequestPaymentMsgVO {
	private ProcessPaymentVO paymentVo;
	private String id;
	private String merchantId;
	private String merchantDisplay;
	private String callBackUrl;
	private String callBackFailureUrl;
	private String pgUrl;
	private String msgHash;
	private String mobileNo;
	private String consumerRef;
	private String eMail;
	private String paymentTypes;
	private String invoiceDetail;
	private String paymentType;
	private String consumerInstnId;
	private String addnl_info;
	
	private PaymentDetail paymentDetail;
	
	private String sign;

	public PaymentDetail getPaymentDetail() {
	    return paymentDetail;
	}
	public void setPaymentDetail(PaymentDetail paymentDetail) {
	    this.paymentDetail = paymentDetail;
	}
	
	public ProcessPaymentVO getPaymentVo() {
		return paymentVo;
	}
    public void setPaymentVo(ProcessPaymentVO paymentVo) {
        this.paymentVo = paymentVo;
    }

	public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

	public String getMerchantDisplay() {
		return merchantDisplay;
	}

	public void setMerchantDisplay(String merchantDisplay) {
		this.merchantDisplay = merchantDisplay;
	}

	public String getCallBackUrl() {
		return callBackUrl;
	}

	public void setCallBackUrl(String callBackUrl) {
		this.callBackUrl = callBackUrl;
	}

	public String getCallBackFailureUrl() {
		return callBackFailureUrl;
	}

	public void setCallBackFailureUrl(String callBackFailureUrl) {
		this.callBackFailureUrl = callBackFailureUrl;
	}

	public String getMsgHash() {
		return msgHash;
	}

	public void setMsgHash(String msgHash) {
		this.msgHash = msgHash;
	}

	
	public String getPgUrl() {
		return pgUrl;
	}

	public void setPgUrl(String pgUrl) {
		this.pgUrl = pgUrl;
	}

	public String getMerchantId() {
		return merchantId;
	}

	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	
	public String getPaymentTypes() {
		return paymentTypes;
	}

	public void setPaymentTypes(String paymentTypes) {
		this.paymentTypes = paymentTypes;
	}

	public String geteMail() {
		return eMail;
	}

	public void seteMail(String eMail) {
		this.eMail = eMail;
	}

	public String getInvoiceDetail() {
		return invoiceDetail;
	}

	public void setInvoiceDetail(String invoiceDetail) {
		this.invoiceDetail = invoiceDetail;
	}

	public String getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}

    public String getConsumerRef() {
        return consumerRef;
    }

    public void setConsumerRef(String consumerRef) {
        this.consumerRef = consumerRef;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }
    public String getAddnl_info() {
        return addnl_info;
    }
    public void setAddnl_info(String addnl_info) {
        this.addnl_info = addnl_info;
    }
	public String getConsumerInstnId() {
		return consumerInstnId;
	}
	public void setConsumerInstnId(String consumerInstnId) {
		this.consumerInstnId = consumerInstnId;
	}

}
