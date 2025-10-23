package com.fonepaisa.portal.dto.process;

import java.math.BigDecimal;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.interfaces.UploadRequestHandlerInterface;

public class CashoutRequest implements  UploadRequestHandlerInterface {
	
	Logger logger = Logger.getLogger(CashoutRequest.class);	
	private String request_id;
	private String payment_reference;
	private String acct_name;
	private String acct_number;
	private String ifsc_code;
	private String transfer_type;
	private Character status;
	private BigDecimal amount;
	private BigDecimal fee_amount;
	private BigDecimal total_amount;
	private String resp_code;
	private String resp_msg;
	private String request_date;
	private String utr_num;
	
	public String getRequest_id() {
		return request_id;
	}
	public void setRequest_id(String request_id) {
		this.request_id = request_id;
	}
	public String getPayment_reference() {
		return payment_reference;
	}
	public void setPayment_reference(String payment_reference) {
		this.payment_reference = payment_reference;
	}
	public String getAcct_name() {
		return acct_name;
	}
	public void setAcct_name(String acct_name) {
		this.acct_name = acct_name;
	}
	public String getAcct_number() {
		return acct_number;
	}
	public void setAcct_number(String acct_number) {
		this.acct_number = acct_number;
	}
	public String getIfsc_code() {
		return ifsc_code;
	}
	public void setIfsc_code(String ifsc_code) {
		this.ifsc_code = ifsc_code;
	}
	public String getTransfer_type() {
		return transfer_type;
	}
	public void setTransfer_type(String transfer_type) {
		this.transfer_type = transfer_type;
	}
	public Character getStatus() {
		return status;
	}
	public void setStatus(Character status) {
		this.status = status;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public BigDecimal getFee_amount() {
		return fee_amount;
	}
	public void setFee_amount(BigDecimal fee_amount) {
		this.fee_amount = fee_amount;
	}
	public BigDecimal getTotal_amount() {
		return total_amount;
	}
	public void setTotal_amount(BigDecimal total_amount) {
		this.total_amount = total_amount;
	}
	public String getResp_code() {
		return resp_code;
	}
	public void setResp_code(String resp_code) {
		this.resp_code = resp_code;
	}
	public String getResp_msg() {
		return resp_msg;
	}
	public void setResp_msg(String resp_msg) {
		this.resp_msg = resp_msg;
	}
	public String getRequest_date() {
		return request_date;
	}
	public void setRequest_date(String request_date) {
		this.request_date = request_date;
	}
	public String getUtr_num() {
		return utr_num;
	}
	public void setUtr_num(String utr_num) {
		this.utr_num = utr_num;
	}
	@Override
	public String toString() {
		return "CashoutRequest [request_id=" + request_id
				+ ", payment_reference=" + payment_reference + ", acct_name="
				+ acct_name + ", acct_number=" + acct_number + ", ifsc_code="
				+ ifsc_code + ", transfer_type=" + transfer_type + ", status="
				+ status + ", amount=" + amount + ", fee_amount=" + fee_amount
				+ ", total_amount=" + total_amount + ", resp_code=" + resp_code
				+ ", resp_msg=" + resp_msg + ", request_String=" + request_date
				+ "]";
	}
	@Override
	public boolean arrayToTable(String[] arr, String dateFormat,
			String user_id, String instn_id, Long ser_num,String evt_id)
			throws PortalException {
		try{
			for(int i=0 ;i < arr.length ;i++) {
				logger.info("index= " + i +"String= " + arr[i] +" ");
			}
			logger.info("\n\n" + dateFormat + "\n\n");
			if(arr[0]!=null){
				this.request_id  = arr[0];
			}
			if(arr[1]!=null){
				this.acct_number = arr[1];
			}
			if(arr[2]!=null){
				this.acct_name = arr[2];
			}
			if(arr[3]!=null){
				this.ifsc_code = arr[3];
			}
			if(arr[4]!=null){
				BigDecimal amt = new BigDecimal(arr[4]);
				amt = amt.setScale(2, BigDecimal.ROUND_DOWN);
				this.amount = amt;
			}
			if(arr[5]!=null){
				this.transfer_type = arr[5];
			}
			logger.info("obj validating "+this.toString());
			CommonUtil.CashOutRequestsValidations(this);
			logger.info("obj validated and formed "+this.toString());		
		}catch(Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
}
