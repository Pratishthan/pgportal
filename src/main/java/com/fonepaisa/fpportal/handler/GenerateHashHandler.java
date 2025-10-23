package com.fonepaisa.fpportal.handler;

import java.util.ArrayList;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.GenerateHashDTO;
import com.fonepaisa.fpportal.dto.WalletPromoInDTO;
import com.fonepaisa.fpportal.persistence.SecureStoreHandler;
import com.fonepaisa.portal.security.MessageSignatory;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.exception.PortalException;

@Service("genHash")
public class GenerateHashHandler implements ServiceRequestHandlerInterface {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	private ServiceRequestHandler serviceRequestHandler;
	@Autowired
	private AATMARequestsUtil aatmaRequestsUtil;

	static Logger log = Logger.getLogger(GenerateHashHandler.class.getName());
	@Override
	public AuthorizeMessageVO getAuthorizeObject(Object ioMessage) throws PortalException {
		return null;

	}

	@Override
	public void validate(Object ioMessage) throws PortalException {
		log.info("genHash : start validation");

		GenerateHashDTO genHash= (GenerateHashDTO)ioMessage;
		if (CommonUtil.isInvalidPositiveAmount(Double.parseDouble(genHash.getAmount()))){
			throw new PortalException(PortalException.INVALID_AMOUNT);
		}
		if (CommonUtil.isInvalidPositiveAmount(Double.parseDouble(genHash.getInvoice_amt()))){
			throw new PortalException(PortalException.INVALID_INVOICE_AMT);
		}
		if (genHash.getId() == null || genHash.getId().equals("") || genHash.getId().length() > TypeConstants.ORIGINATOR_ENTIRY){
			throw new PortalException(PortalException.INVALID_ORIG_ENTITY);
		}
		if (genHash.getMerchant_id() == null || genHash.getMerchant_id().equals("") || genHash.getMerchant_id().length() > TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if(CommonUtil.isSet(genHash.getInvoice())){
			if( genHash.getInvoice().length() > TypeConstants.INVOICE_ID_LEN) {
				throw new PortalException(PortalException.INVALID_INVOICE);
			}
		}else if(CommonUtil.isSet(genHash.getReference())){
		    genHash.setInvoice(genHash.getReference()+CommonUtil.generateId(16));
		    if( genHash.getInvoice().length() > TypeConstants.INVOICE_ID_LEN) {
		    	genHash.setInvoice(CommonUtil.generateId(20));
		    	if( genHash.getInvoice().length() > TypeConstants.INVOICE_ID_LEN) {
		    		throw new PortalException(PortalException.INVALID_INVOICE);
		    	}
			}
		}else{
			genHash.setInvoice(CommonUtil.generateId(20));
		    if( genHash.getInvoice().length() > TypeConstants.INVOICE_ID_LEN) {
				throw new PortalException(PortalException.INVALID_INVOICE);
			}
		}
		log.info("genHash : completed validation");

	}

	@Override
	public Object process(Object ioMessage) throws PortalException {
		log.info("genHash : start process");
		GenerateHashDTO req= (GenerateHashDTO)ioMessage;
		MessageSignatory messageSignatory= new MessageSignatory();
		String inputStr = "";
		SecureStoreHandler secureStoreHandler = new SecureStoreHandler();
		String privKey = secureStoreHandler.fetchPGSignKey(uautDAO);
		try {
			String msgHash=messageSignatory.generateSha2HashForMessage(inputStr,privKey);
			req.setRespMsg("");
			req.setRespCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
			req.setMsgHash(msgHash);
			return req;
		}
		catch (Exception e){
			e.printStackTrace();
			throw new PortalException(PortalException.NOT_SETUP);
		}
	}

}
