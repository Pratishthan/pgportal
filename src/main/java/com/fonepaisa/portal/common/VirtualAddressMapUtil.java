package com.fonepaisa.portal.common;

import com.fonepaisa.portal.db.core.VirtualAddressMapTable;
import com.fonepaisa.portal.dto.common.VirtualAddressMapVO;
import com.fonepaisa.portal.exception.PortalException;

public class VirtualAddressMapUtil {

	public static void validate(PortalSession portalSession, VirtualAddressMapVO virtualAddrMapVO)
			throws PortalException {
		CommonUtil.validateMandatoryInput(virtualAddrMapVO.getInstn_id(), TypeConstants.VAM_INSTN_ID_MAX_LENGTH,
				PortalException.INVALID_VAM_INSTN_ID);
		CommonUtil.validateMandatoryInput(virtualAddrMapVO.getVirtual_address(),
				TypeConstants.VAM_VIRTUAL_ADDR_MAX_LENGTH, PortalException.INVALID_VAM_VIRTUAL_ADDR);
		CommonUtil.validateMandatoryInput(virtualAddrMapVO.getUser_id(), TypeConstants.VAM_USER_ID_MAX_LENGTH,
				PortalException.INVALID_VAM_USER_ID);
		CommonUtil.validateMandatoryInput(virtualAddrMapVO.getType(), TypeConstants.VAM_TYPE_MAX_LENGTH,
				PortalException.INVALID_VAM_TYPE);
	}

	public static void insert(PortalSession portalSession, VirtualAddressMapVO virtualAddrMapVO)
			throws PortalException {
		validate(portalSession, virtualAddrMapVO);
		
		VirtualAddressMapTable virtualAddrMapTbl = new VirtualAddressMapTable();
		virtualAddrMapTbl.setInstn_id(virtualAddrMapVO.getInstn_id());
		virtualAddrMapTbl.setVirtual_address(virtualAddrMapVO.getVirtual_address());
		virtualAddrMapTbl.setUser_id(virtualAddrMapVO.getUser_id());
		virtualAddrMapTbl.setType(virtualAddrMapVO.getType());
		virtualAddrMapTbl.setMod_count(0);
		virtualAddrMapTbl.setCreated_by(virtualAddrMapVO.getCreated_by());
		virtualAddrMapTbl.setCreated_at(virtualAddrMapVO.getCreated_at());
		virtualAddrMapTbl.setLast_edited_by(virtualAddrMapVO.getLast_edited_by());
		virtualAddrMapTbl.setLast_edited_at(virtualAddrMapVO.getLast_edited_at());

		DBUtil.insertOrUpdateRecord(portalSession, FrameWorkConstants.CORE_SESSION_FACTORY, virtualAddrMapTbl,
				Constants.INSERT);
	}
}
