package com.fonepaisa.fpportal.controller;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fonepaisa.fpportal.dto.OffersCrudDTO;
import com.fonepaisa.fpportal.handler.CRUDRequestHandler;
import com.fonepaisa.fpportal.service.CreateOffer;
import com.fonepaisa.fpportal.service.VerifyOffer;
import com.fonepaisa.portal.exception.PortalException;

@RequestMapping("/offers")
@Controller
public class OfferController {
	
	@Autowired
	VerifyOffer verifyOffer;
	@Autowired
	CRUDRequestHandler crudRequestHandler;
	
	protected static Logger _log = Logger.getLogger(OfferController.class);
	
	
	
	@RequestMapping(value="createOffer",
					method=RequestMethod.POST)
	public @ResponseBody OffersCrudDTO createOffers(@RequestBody OffersCrudDTO offerCrudDto){
		try
		{
			_log.debug("coming to the controllere create offer:::::"+offerCrudDto.getOffer_geo().get(0));
			offerCrudDto = (OffersCrudDTO)crudRequestHandler.process("create_offer",offerCrudDto);
			
			return offerCrudDto;
		}
		catch(PortalException e){
			offerCrudDto.setResp_code(PortalException.getCode(e.getMessage()));
			offerCrudDto.setResp_msg(PortalException.getDescription(e.getMessage()));
			_log.info("Wallet:Transfer Request Failed ["+offerCrudDto.getResp_code()+"]["+offerCrudDto.getResp_msg()+"]");
			return offerCrudDto;
		}
		
		
		
	}
	
	@RequestMapping(value="retrieveOffer",
					method=RequestMethod.POST)
	public @ResponseBody OffersCrudDTO retrieveOffer(@RequestBody OffersCrudDTO offerCrudDto)
	{
		try
		{
			crudRequestHandler.process("retrieve_offer",offerCrudDto);
			return offerCrudDto;
		}
		catch(PortalException e){
			offerCrudDto.setResp_code(PortalException.getCode(e.getMessage()));
			offerCrudDto.setResp_msg(PortalException.getDescription(e.getMessage()));
			_log.info("Wallet:Transfer Request Failed ["+offerCrudDto.getResp_code()+"]["+offerCrudDto.getResp_msg()+"]");
			return offerCrudDto;
		}
		
		
		
	}
	
	@RequestMapping(value="modifyOffer",
			method=RequestMethod.POST)
	public @ResponseBody OffersCrudDTO modifyOffer(@RequestBody OffersCrudDTO offerCrudDto)
	{
		try
		{
			offerCrudDto = (OffersCrudDTO)crudRequestHandler.process("modify_offer",offerCrudDto);
			return offerCrudDto;
		}
		catch(PortalException e){
			offerCrudDto.setResp_code(PortalException.getCode(e.getMessage()));
			offerCrudDto.setResp_msg(PortalException.getDescription(e.getMessage()));
			_log.info("Wallet:Transfer Request Failed ["+offerCrudDto.getResp_code()+"]["+offerCrudDto.getResp_msg()+"]");
			return offerCrudDto;
		}
			
	}

	@RequestMapping(value="verifyOffer",
			method=RequestMethod.POST)
	public @ResponseBody OffersCrudDTO verifyOffer(@RequestBody OffersCrudDTO offerCrudDto)
	{
		try
		{
			offerCrudDto.setOffer_status("verified");
			offerCrudDto = verifyOffer.processVerifyOffer(offerCrudDto);
		}
			catch(Exception ex)
			{
				offerCrudDto.setResp_code(PortalException.getCode(ex.getMessage()));
				offerCrudDto.setResp_msg(PortalException.getDescription(ex.getMessage()));
				_log.error("Exception occured during offer create request processing.["+offerCrudDto.getResp_code()+"]["+offerCrudDto.getResp_msg()+"]");
				ex.printStackTrace();
			}
			
		return offerCrudDto;
			
	}

	
	@RequestMapping(value="deleteOffer",
			method=RequestMethod.POST)
	public @ResponseBody OffersCrudDTO deleteOffer(@RequestBody OffersCrudDTO offerCrudDto)
	{
		try
		{
			offerCrudDto.setOffer_status("deleted");
			offerCrudDto = (OffersCrudDTO)crudRequestHandler.process("delete_offer",offerCrudDto);
			return offerCrudDto;
		}
		catch(PortalException e){
			offerCrudDto.setResp_code(PortalException.getCode(e.getMessage()));
			offerCrudDto.setResp_msg(PortalException.getDescription(e.getMessage()));
			_log.info("deleting offer failed ["+offerCrudDto.getResp_code()+"]["+offerCrudDto.getResp_msg()+"]");
			return offerCrudDto;
		}

	}

}
