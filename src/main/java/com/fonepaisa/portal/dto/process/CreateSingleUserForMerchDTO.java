package com.fonepaisa.portal.dto.process;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.interfaces.HeaderFilterInterface;
import com.fonepaisa.portal.exception.PortalException;

@Service("CreateSingleUserForMerchDTO")
public class CreateSingleUserForMerchDTO implements HeaderFilterInterface {

	private String instn_id;
	private String user_id;
	private String fmt_user_id;
	private String device_id;
	private String device_type;
	private String token;
	private String merchantId_TBC;
	private String user_id_TBC;
	private String role_TBC;
	private String name_TBC;
	private String email_TBC;
	private String password_TBC;
	private String mobileNo_TBC;
	private String addWallet_TBC;
    private String respCode;
	private String respMsg;
	private String id;
	private String act_usr;
	private String msg_hash;
	private String user_login_type;
	private String cashout_account_no = "";
	private String cashout_ifsc_code = "";
	private String generate_otp_TBC;
	private String req_type  = "";
	private String consumer_id_TBC;
	private String user_category = "";
	private String user_category_desc = "";
	private String wallet_cshout_allowed_flg = "";
	private String aadhaar_no = "";
	private String block_name_TBC = "";
	private String district_name_TBC = "";
	private String user_address1_TBC = "";
	private String user_address2_TBC = "";
	private String user_city_TBC = "";
	private String user_state_TBC = "";
	private String user_country_TBC = "";
	private String cashout_account_no_TBC = "";
	private String cashout_bank_ifsc_code_TBC = "";
	private String cashout_acct_name_TBC = "";
	private Double init_wallet_amt = 0.0;
	private String batch_id = "";
	private String udf_role_TBC;
	private String wallet_fmt_id_TBC;

	public String getWallet_fmt_id_TBC() {
		return wallet_fmt_id_TBC;
	}
	public void setWallet_fmt_id_TBC(String wallet_fmt_id_TBC) {
		this.wallet_fmt_id_TBC = wallet_fmt_id_TBC;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getMsg_hash() {
		return msg_hash;
	}
	public void setMsg_hash(String msg_hash) {
		this.msg_hash = msg_hash;
	}
	public String getInstn_id() {
		return instn_id;
	}
	public void setInstn_id(String instn_id) {
		this.instn_id = instn_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public String getFmt_user_id() {
		return fmt_user_id;
	}
	public void setFmt_user_id(String fmt_user_id) {
		this.fmt_user_id = fmt_user_id;
	}
	public String getDevice_id() {
		return device_id;
	}
	public void setDevice_id(String device_id) {
		this.device_id = device_id;
	}
	public String getDevice_type() {
		return device_type;
	}
	public void setDevice_type(String device_type) {
		this.device_type = device_type;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getMerchantId_TBC() {
		return merchantId_TBC;
	}
	public void setMerchantId_TBC(String merchantId_TBC) {
		this.merchantId_TBC = merchantId_TBC;
	}
	public String getUser_id_TBC() {
		return user_id_TBC;
	}
	public void setUser_id_TBC(String user_id_TBC) {
		this.user_id_TBC = user_id_TBC;
	}
	public String getRole_TBC() {
		return role_TBC;
	}
	public void setRole_TBC(String role_TBC) {
		this.role_TBC = role_TBC;
	}
	public String getName_TBC() {
		return name_TBC;
	}
	public void setName_TBC(String name_TBC) {
		this.name_TBC = name_TBC;
	}
	public String getEmail_TBC() {
		return email_TBC;
	}
	public void setEmail_TBC(String email_TBC) {
		this.email_TBC = email_TBC;
	}
	public String getPassword_TBC() {
		return password_TBC;
	}
	public void setPassword_TBC(String password_TBC) {
		this.password_TBC = password_TBC;
	}
	public String getMobileNo_TBC() {
		return mobileNo_TBC;
	}
	public void setMobileNo_TBC(String mobileNo_TBC) {
		this.mobileNo_TBC = mobileNo_TBC;
	}
	public String getAddWallet_TBC() {
		return addWallet_TBC;
	}
	public void setAddWallet_TBC(String addWallet_TBC) {
		this.addWallet_TBC = addWallet_TBC;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getRespMsg() {
		return respMsg;
	}
	public void setRespMsg(String respMsg) {
		this.respMsg = respMsg;
	}
	public String getAct_usr() {
		return act_usr;
	}
	public void setAct_usr(String act_usr) {
		this.act_usr = act_usr;
	}
	public String getCashout_account_no() {
		return cashout_account_no;
	}
	public void setCashout_account_no(String cashout_account_no) {
		this.cashout_account_no = cashout_account_no;
	}
	public String getCashout_ifsc_code() {
		return cashout_ifsc_code;
	}
	public void setCashout_ifsc_code(String cashout_ifsc_code) {
		this.cashout_ifsc_code = cashout_ifsc_code;
	}
	public String getGenerate_otp_TBC() {
		return generate_otp_TBC;
	}
	public void setGenerate_otp_TBC(String generate_otp_TBC) {
		this.generate_otp_TBC = generate_otp_TBC;
	}
	public String getReq_type() {
		return req_type;
	}
	public void setReq_type(String req_type) {
		this.req_type = req_type;
	}
	public String getConsumer_id_TBC() {
		return consumer_id_TBC;
	}
	public void setConsumer_id_TBC(String consumer_id_TBC) {
		this.consumer_id_TBC = consumer_id_TBC;
	}
	public String getUser_login_type() {
		return user_login_type;
	}
	public void setUser_login_type(String user_login_type) {
		this.user_login_type = user_login_type;
	}
	public String getUser_category() {
		return user_category;
	}
	public void setUser_category(String user_category) {
		this.user_category = user_category;
	}
	public String getUser_category_desc() {
		return user_category_desc;
	}
	public void setUser_category_desc(String user_category_desc) {
		this.user_category_desc = user_category_desc;
	}
	public String getWallet_cshout_allowed_flg() {
		return wallet_cshout_allowed_flg;
	}
	public void setWallet_cshout_allowed_flg(String wallet_cshout_allowed_flg) {
		this.wallet_cshout_allowed_flg = wallet_cshout_allowed_flg;
	}
	public String getAadhaar_no() {
		return aadhaar_no;
	}
	public void setAadhaar_no(String aadhaar_no) {
		this.aadhaar_no = aadhaar_no;
	}
	public String getBlock_name_TBC() {
		return block_name_TBC;
	}
	public void setBlock_name_TBC(String block_name_TBC) {
		this.block_name_TBC = block_name_TBC;
	}
	public String getDistrict_name_TBC() {
		return district_name_TBC;
	}
	public void setDistrict_name_TBC(String district_name_TBC) {
		this.district_name_TBC = district_name_TBC;
	}
	public String getUser_address1_TBC() {
		return user_address1_TBC;
	}
	public void setUser_address1_TBC(String user_address1_TBC) {
		this.user_address1_TBC = user_address1_TBC;
	}
	public String getUser_address2_TBC() {
		return user_address2_TBC;
	}
	public void setUser_address2_TBC(String user_address2_TBC) {
		this.user_address2_TBC = user_address2_TBC;
	}
	public String getUser_city_TBC() {
		return user_city_TBC;
	}
	public void setUser_city_TBC(String user_city_TBC) {
		this.user_city_TBC = user_city_TBC;
	}
	public String getUser_state_TBC() {
		return user_state_TBC;
	}
	public void setUser_state_TBC(String user_state_TBC) {
		this.user_state_TBC = user_state_TBC;
	}
	public String getUser_country_TBC() {
		return user_country_TBC;
	}
	public void setUser_country_TBC(String user_country_TBC) {
		this.user_country_TBC = user_country_TBC;
	}
	public String getCashout_account_no_TBC() {
		return cashout_account_no_TBC;
	}
	public void setCashout_account_no_TBC(String cashout_account_no_TBC) {
		this.cashout_account_no_TBC = cashout_account_no_TBC;
	}
	public String getCashout_bank_ifsc_code_TBC() {
		return cashout_bank_ifsc_code_TBC;
	}
	public void setCashout_bank_ifsc_code_TBC(String cashout_bank_ifsc_code_TBC) {
		this.cashout_bank_ifsc_code_TBC = cashout_bank_ifsc_code_TBC;
	}
	public String getCashout_acct_name_TBC() {
		return cashout_acct_name_TBC;
	}
	public void setCashout_acct_name_TBC(String cashout_acct_name_TBC) {
		this.cashout_acct_name_TBC = cashout_acct_name_TBC;
	}
	public Double getInit_wallet_amt() {
		return init_wallet_amt;
	}
	public void setInit_wallet_amt(Double init_wallet_amt) {
		this.init_wallet_amt = init_wallet_amt;
	}
	public String getBatch_id() {
		return batch_id;
	}
	public void setBatch_id(String batch_id) {
		this.batch_id = batch_id;
	}
	public String getUdf_role_TBC() {
		return udf_role_TBC;
	}
	public void setUdf_role_TBC(String udf_role_TBC) {
		this.udf_role_TBC = udf_role_TBC;
	}
		@Override
		public boolean validateHeader(HttpServletRequest request)
				throws PortalException {
			return false;
		}
		@Override
		public Object extractAuthInfo(HttpServletRequest request, Object dto)
				throws PortalException {
			CreateSingleUserForMerchDTO process = (CreateSingleUserForMerchDTO)dto;
			Cookie[] cookies = request.getCookies() == null?new Cookie[0]:request.getCookies();
			for(int i=0 ; i<cookies.length ; i++) {
				
				switch(cookies[i].getName()) {
				case "user_id" :
					process.user_id = cookies[i].getValue();
					break;
				case "instn_id" :
					process.instn_id = cookies[i].getValue();
					break;
				case "token" :
					process.token = cookies[i].getValue();
					break;
				case "fmt_user_id" :
					process.fmt_user_id = cookies[i].getValue();
					break;
				default:
					;
				}
			}
			return process;
		}

	
}
