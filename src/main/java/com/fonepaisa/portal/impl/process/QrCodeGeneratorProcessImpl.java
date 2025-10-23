package com.fonepaisa.portal.impl.process;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.MerchantUtil;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.common.ProcessRequestConstants;
import com.fonepaisa.portal.common.PropertyImpl;
import com.fonepaisa.portal.common.QRCodeGeneratorUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.ProcessDTO;
import com.fonepaisa.portal.dto.inquiry.QrCodeGeneratorDTO;
import com.fonepaisa.portal.dto.process.AdviceDebitWalletDTO;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.impl.ProcessImpl;
import com.fonepaisa.portal.interfaces.ProcessRequestInterface;
import com.fonepaisa.portal.vo.ProcessMetaVO;

@Service
public class QrCodeGeneratorProcessImpl extends ProcessImpl implements ProcessRequestInterface{
	static Logger log = Logger.getLogger(QrCodeGeneratorProcessImpl.class.getName());
	@Override
	public String getType() {
		return ProcessRequestConstants.UPI_QR_CODE_GENERATOR;
	}
	@Override
	public void authorize(PortalSession portalSession, ProcessDTO processDTO) throws PortalException {
		QrCodeGeneratorDTO request = (QrCodeGeneratorDTO)processDTO;
		if(request.getQr_type() == Constants.ATTEMPT_REF_BASED_QR && 
				request.getDevice_id().equals(AATMAConstants.PG_DEVICE_TYPE)){
			log.info("coming from pg so no signing required");
			return;
		}else{
			super.authorize(portalSession,(CommonRequestDTO)processDTO);
			return;
		} 
	}
	
	@Override
	public void validate(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		QrCodeGeneratorDTO request = (QrCodeGeneratorDTO)ioMsg;
			if(request.getQr_type() == Constants.STORE_BASED_QR){
				if(!CommonUtil.isSet(request.getStore_id())){
					throw new PortalException(PortalException.STORE_ID_MANDATORY);
				}else if(CommonUtil.regexValidation(request.getStore_id(), Constants.INVALID_ALPHA_NUMERIC)
						||request.getStore_id().length() > TypeConstants.STORE_ID_LENGTH){
					throw new PortalException(PortalException.STORE_ID_INVALID);
				}
			}else if(request.getQr_type() == Constants.CONSUMER_BASED_QR){
				if(!CommonUtil.isSet(request.getConsumer_ref())){
					throw new PortalException(PortalException.CONSUMER_ID_MANDATORY);
				}else if(CommonUtil.regexValidation(request.getConsumer_ref(), Constants.INVALID_ALPHA_NUMERIC)
						||request.getConsumer_ref().length() > TypeConstants.CONSUMER_ID_LENGTH){
					throw new PortalException(PortalException.CONSUMER_ID_INVALID); 
				}
			}else if(request.getQr_type() == Constants.ATTEMPT_REF_BASED_QR){
				if(!CommonUtil.isSet(request.getAttempt_ref())){
					throw new PortalException(PortalException.ATTEMPT_REF_MANDATORY);
				}else if(CommonUtil.regexValidation(request.getAttempt_ref(), Constants.INVALID_ALPHA_NUMERIC)
						||request.getAttempt_ref().length() > TypeConstants.ATTEMPT_REF_MAX_LENGTH){
					throw new PortalException(PortalException.ATTEMPT_REF_INVALID);
				}
				if(CommonUtil.isInvalidPositiveAmount(request.getAmount())){
					throw new PortalException(PortalException.INVALID_AMOUNT);
				}
			}else{
				throw new PortalException(PortalException.QR_TYPE_INVALID);
			}
			
			
			request.setMerchant_id(MerchantUtil.populateMerchantId(portalSession, ioMsg,
					request.getMerchant_id()));
			log.info("merchant id after set "+request.getMerchant_id());
	}

	@Override
	public void process(PortalSession portalSession, ProcessDTO ioMsg)
			throws PortalException {
		QrCodeGeneratorDTO request = (QrCodeGeneratorDTO)ioMsg;
		String result_str          = Constants.UPI_CODE_START_STRING;
		//upi://pay?pa=fonepaisa@indus&pn=fonepaisa&cu=INR&tr=2-M0001-123&tn=2-M0001-123
		Merchant_Master_Table memt = MerchantUtil.fetchMerchant(portalSession, request.getMerchant_id());
		log.info("merchant details fetched "+memt.toString());
		if(request.getQr_type() == Constants.STORE_BASED_QR){
			Merchant_Store_Table mest = MerchantUtil.validateAndFetchStoreId(portalSession, request.getMerchant_id(),
					request.getStore_id());
			if(CommonUtil.isSet(mest.getStore_vpa())){
				result_str += mest.getStore_vpa()+Constants.UPI_CODE_DELIMITER
						+Constants.UPI_CODE_PAYEE_NAME+mest.getStore_name();
			}else{
				setDefaultPayeeDetails(portalSession);
				result_str += portalSession.getAttributes().get(Constants.UPI_FONEPAISA_VPA).toString()
						+ Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_PAYEE_NAME + 
						portalSession.getAttributes().get(Constants.UPI_FONEPAISA_VPA_NAME).toString()
						+ Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_TRANSACTION_NOTE +
						Constants.STORE_BASED_QR+Constants.UPI_SPCLCODE_SEPERATOR+mest.getShort_code()
						+ Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_TRANSACTION_REF +
						Constants.STORE_BASED_QR+Constants.UPI_SPCLCODE_SEPERATOR+mest.getShort_code();
			}
		}else {
			if(CommonUtil.isSet(memt.getMerchant_vpa())){
				result_str += memt.getMerchant_vpa()+Constants.UPI_CODE_DELIMITER
						+Constants.UPI_CODE_PAYEE_NAME+memt.getName();
			}else{
				setDefaultPayeeDetails(portalSession);
				result_str += portalSession.getAttributes().get(Constants.UPI_FONEPAISA_VPA).toString()
						+ Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_PAYEE_NAME +
						portalSession.getAttributes().get(Constants.UPI_FONEPAISA_VPA_NAME).toString();
			}
			if(request.getQr_type() == Constants.CONSUMER_BASED_QR){
				result_str += Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_TRANSACTION_NOTE +
						Constants.CONSUMER_BASED_QR+Constants.UPI_SPCLCODE_SEPERATOR+memt.getMerchant_id()
						+Constants.UPI_SPCLCODE_SEPERATOR+request.getConsumer_ref()
						+ Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_TRANSACTION_REF +
						Constants.CONSUMER_BASED_QR+Constants.UPI_SPCLCODE_SEPERATOR+memt.getMerchant_id()
						+Constants.UPI_SPCLCODE_SEPERATOR+request.getConsumer_ref();
			}else if(request.getQr_type() == Constants.ATTEMPT_REF_BASED_QR){
				result_str +=  Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_TRANSACTION_NOTE +
						 Constants.ATTEMPT_REF_BASED_QR+Constants.UPI_SPCLCODE_SEPERATOR+request.getAttempt_ref()
						 + Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_TRANSACTION_REF +
						 Constants.ATTEMPT_REF_BASED_QR+Constants.UPI_SPCLCODE_SEPERATOR+request.getAttempt_ref();
			}else {
				log.info("invalid QR");
				throw new PortalException(PortalException.QR_TYPE_INVALID);
			}
		}
		if(request.getAmount()!=null && request.getAmount()>0){
			log.info("amount exists so adding amount");
			result_str+= Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_AMOUNT +CommonUtil.decimalString(request.getAmount())+
				 	Constants.UPI_CODE_DELIMITER + Constants.UPI_CODE_MINIMUM_AMOUNT +CommonUtil.decimalString(request.getAmount());
			log.info("after adding amount qr data is "+result_str);
		}
		result_str+= Constants.UPI_CODE_CURRENCY_DETAILS;
		request.setUri(result_str);
		request.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
		request.setResp_msg(PortalException.getDescription(PortalException.SUCCESSFUL));
	}
	
	@Override
	public void fetchFileDownload(PortalSession portalSession, ProcessDTO ioMsg,ByteArrayOutputStream out
			,String format) throws PortalException{
		QrCodeGeneratorDTO request = (QrCodeGeneratorDTO)ioMsg;
		int size = 250;

		String fgColor = Constants.UPI_QR_DEFUALT_FG;
		String bgColor = Constants.UPI_QR_DEFUALT_BG;
		if(CommonUtil.isSet(request.getBgColor())){
			if(request.getBgColor().split(Pattern.quote(",")).length==3){
				bgColor = request.getBgColor();
			}
		}
		if(CommonUtil.isSet(request.getFgColor())){
			if(request.getFgColor().split(Pattern.quote(",")).length==3){
				fgColor = request.getFgColor();
			}
		}
		QRCodeGeneratorUtil.generateQrCode(size, request.getUri(), format, out,
				fgColor,bgColor);
		request.setEncoded_str(Base64.getEncoder().encodeToString(out.toByteArray()));
		log.info("request data "+request.toString());
		log.info("eencoded str "+request.getEncoded_str());
	}


	@SuppressWarnings("unchecked")
	public void setDefaultPayeeDetails(PortalSession portalSession) throws PortalException{
		String fonepaisaVPA  	  = PropertyImpl.fetchProperty(portalSession, Constants.UPI_FONEPAISA_VPA);
		String fonepaisaVPAName  = PropertyImpl.fetchProperty(portalSession, Constants.UPI_FONEPAISA_VPA_NAME);
		log.info("payer name set is "+fonepaisaVPAName+" and payee address "+fonepaisaVPA);
		portalSession.getAttributes().put(Constants.UPI_FONEPAISA_VPA, fonepaisaVPA);
		portalSession.getAttributes().put(Constants.UPI_FONEPAISA_VPA_NAME, fonepaisaVPAName);
	}

	@Override
	public ProcessMetaVO getMetaInfo(PortalSession portalSession) throws PortalException {
		ProcessMetaVO processMetaVO = new ProcessMetaVO();
		processMetaVO.setToAudit(true);
		processMetaVO.setBusinessEntity("merchant_id");
		ArrayList<String> entityKeys= new ArrayList<String>();
		entityKeys.add("qr_type");
		entityKeys.add("store_id");
		entityKeys.add("consumer_ref");
		entityKeys.add("attempt_ref");
		processMetaVO.setEntityKeyFields(entityKeys);
		processMetaVO.setMessageClass(QrCodeGeneratorDTO.class);
		return processMetaVO;
	
	}
}
