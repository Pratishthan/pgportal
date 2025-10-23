package com.fonepaisa.portal.impl;


import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.PortalSession;
import com.fonepaisa.portal.dto.CommonRequestDTO;
import com.fonepaisa.portal.dto.InquiryRequestDTO;
import com.fonepaisa.portal.exception.PortalException;

public class InquiryImpl extends CommonImpl{

	
	public void init(PortalSession portalSession, InquiryRequestDTO inquiryDto) {
		return;
	}

	public void authorize(PortalSession portalSession, InquiryRequestDTO inquiryDto) throws PortalException {
		authorize(portalSession,(CommonRequestDTO)inquiryDto);
		return; 
	}
	
	public String getHash(PortalSession portalSession,
			InquiryRequestDTO inquireDto) throws PortalException {
		return inquireDto.getId()+Constants.HASH_DELIMITER+inquireDto.getInstn_id()+Constants.HASH_DELIMITER+inquireDto.getTime()+Constants.HASH_DELIMITER;
	}
	
	public void setResponseMsg(PortalSession portalSession,
			InquiryRequestDTO ioMsg, PortalException e) {
		ioMsg.setResp_code(PortalException.getCode(e.getMessage()));
		ioMsg.setResp_msg(PortalException.getDescription(e.getMessage()));	
		return;
	}
	public String[] fetchResultSetKeysAndHeaders(PortalSession portalSession, InquiryRequestDTO ioMsg){
		/*TODO
		 * IF required return 2 element array where first element is key
		 * set and second is headers for the same both should have data seperated by comma(,) 
		 *
		 * */
		return null;
	}
	public void setDownloadParams(PortalSession portalSession, InquiryRequestDTO inquiryDto) {
		/*TODO
		 *  can be overrided to add extra params and message for download 
		 */
		return;
	}
	public void massageResultSetForDownload(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		/*TODO
		 *  can be overrided to massage the result set for download 
		 */
		return;
	}
	
	public void clearResultSet(PortalSession portalSession, InquiryRequestDTO ioMsg) {
		/*TODO
		 *  can be overrided clear result set 
		 */
		return;
	}
	
}
