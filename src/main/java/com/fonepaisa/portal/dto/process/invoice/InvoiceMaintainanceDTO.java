package com.fonepaisa.portal.dto.process.invoice;

import java.io.Serializable;

import org.springframework.stereotype.Component;
import com.fonepaisa.portal.dto.FileMaintenanceDTO;
import com.fonepaisa.portal.dto.process.invoice.InvoiceVO;

@Component
public class InvoiceMaintainanceDTO extends FileMaintenanceDTO implements Serializable{
	private static final long serialVersionUID = 2093840332222017848L;
	
	private InvoiceVO inv_data;	
	public InvoiceMaintainanceDTO() {
		super();
		inv_data = new InvoiceVO();
	}
	public InvoiceVO getInv_data() {
		return inv_data;
	}
	public void setInv_data(InvoiceVO inv_data) {
		this.inv_data = inv_data;
	}
	
}
