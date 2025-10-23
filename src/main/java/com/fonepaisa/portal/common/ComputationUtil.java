package com.fonepaisa.portal.common;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Query;

import com.fonepaisa.portal.db.core.CCD;
import com.fonepaisa.portal.db.core.IEC;
import com.fonepaisa.portal.exception.PortalException;
import com.fonepaisa.portal.vo.ComputationSetupVO;
import com.fonepaisa.portal.vo.ComputationVO;



public class ComputationUtil  {
	static Logger log = Logger.getLogger(ComputationUtil.class.getName());
	private static final String DEFAULT_SOURCE_OF_FUND = "AA";
	private static final String FIXED = "F";
	private static final String PERCENTAGE = "P";
	private static final String ROUND_OFF_HIGH = "H";
	private static final String ROUND_OFF_LOW = "L";
	private static final String ROUND_OFF_NEAREST = "N";
	private static final Integer DEFAULT_ROUND_OFF = 2;
	private static final String BOTH = "B";
	
	public static IEC fetchComputeCodeForEvent(PortalSession portalSession,String eventId,String instnId){
		IEC iec = new IEC();
		iec.setEvent_id(eventId);
		iec.setInstn_id(instnId);
		IEC rec=(IEC)portalSession.getCoreSession().get(IEC.class,iec);
		return rec;
	
	}
	public static BigDecimal roundOff(BigDecimal amount,Integer roundOff,String roundOffInd){
		if (roundOff == null ){
			roundOff = 2;
		}
		if (roundOffInd == null ){
			roundOffInd = ROUND_OFF_NEAREST;
		}
		if (roundOffInd.equalsIgnoreCase(ROUND_OFF_HIGH)){
			return CommonUtil.roundUp(amount,roundOff);
		}
		else if (roundOffInd.equalsIgnoreCase(ROUND_OFF_LOW)){
			return CommonUtil.roundDown(amount,roundOff);
		}
		else {
			return CommonUtil.roundNearest(amount,roundOff);
		}
	}
	public static List<CCD> fetchComputationSlabs(PortalSession portalSession,String chargeCode, Date date){
		if (date == null){
			date=new Date();
		}
		log.debug("charge code:"+chargeCode);
		log.debug("date:"+chargeCode);
		Query query = portalSession.getCoreSession().createQuery("from CCD where code = :charge_code and start_date <= :date and end_date > :date order by calc_src desc,start_date,range_start_value");
        query.setParameter("charge_code", chargeCode);
        query.setParameter("date", date);
        @SuppressWarnings("unchecked")
        List<CCD> resultList = query.list();
        log.debug("charge list"+CommonUtil.createJsonStrFromObj(resultList));
        return resultList;
	}
	
	public static ComputationSetupVO fetchComputationDetail(PortalSession portalSession,String eventId, String instnId,Date date, boolean isTaxApplicable) throws PortalException{
		ComputationSetupVO computationDetail= new ComputationSetupVO();
		IEC iec=ComputationUtil.fetchComputeCodeForEvent(portalSession, eventId, instnId);
		if (iec == null){
			return null;
		}
		log.debug("chargecode"+CommonUtil.createJsonStrFromObj(iec));
		
		if (CommonUtil.isSet(iec.getChrg_code())==false){
			return null;
		}
		computationDetail.setChargeCode(iec.getChrg_code());
		computationDetail.setEventId(eventId);
		computationDetail.setInstnId(instnId);
		computationDetail.setRoundOffInd(iec.getRound_off_ind());
		computationDetail.setRoundOff(iec.getRound_off());
		computationDetail.setChargeList(fetchComputationSlabs(portalSession,iec.getChrg_code(),date));
		if (isTaxApplicable) {
			String value=PropertyUtil.fetchTaxSetupCode(portalSession, eventId);
			if (CommonUtil.isSet(value)==false){
				throw new PortalException(PortalException.NOT_SETUP);
			}
			try {
				String chargeSetup=value.split("\\|")[0];
				String chargeCode=chargeSetup.split("\\!")[0];
				String taxRoundOffInd=chargeSetup.split("\\!")[1];
				computationDetail.setTaxSlabList(fetchComputationSlabs(portalSession,chargeCode,date));
				computationDetail.setTaxCode(chargeCode);
				computationDetail.setTaxRoundOffInd(taxRoundOffInd);
				computationDetail.setTaxRoundOff(DEFAULT_ROUND_OFF);
			}
			catch (Exception e){
				throw new PortalException(PortalException.NOT_SETUP);
			}
			
		}
		else {
			computationDetail.setTaxCode("");
		}
		return computationDetail;
	}
	

	public static ComputationVO computeAmount(PortalSession portalSession,ComputationSetupVO computationSetupVo,ComputationVO computationVo) throws PortalException{
		if (computationVo == null){
			throw new PortalException(PortalException.CHARGES_NOT_AVAILABLE);
		}
		if (computationVo.getAmount().compareTo(new BigDecimal(0.0))==0){
			computationVo.setCompAmt(new BigDecimal(0.0));
			computationVo.setTaxAmt(new BigDecimal(0.0));
			computationVo.setTotalAmt(computationVo.getCompAmt().add(computationVo.getTaxAmt()));
			return computationVo;
		}
		if (computationSetupVo.getChargeList()== null){
			computationVo.setCompAmt(new BigDecimal(0.0));
			computationVo.setTaxAmt(new BigDecimal(0.0));
			computationVo.setTotalAmt(computationVo.getCompAmt().add(computationVo.getTaxAmt()));
			return computationVo;
		}
		/*fetch slab*/
		
		CCD computeSlab=ComputationUtil.fetchSlabFromList(portalSession,computationSetupVo.getChargeList(),computationVo,computationVo.getAmount());
		computationVo.setCompAmt(ComputationUtil.compute(portalSession,computeSlab,computationSetupVo.getRoundOffInd(),computationSetupVo.getRoundOff(),computationVo.getAmount()));
		if(CommonUtil.isSet(computationSetupVo.getTaxCode())){
			computationVo.setTaxAmt(ComputationUtil.computeTax(portalSession,computationSetupVo,computationVo,computationVo.getAmount()));	
		}
		else {
			computationVo.setTaxAmt(new BigDecimal(0.0));
		}
		computationVo.setTotalAmt(computationVo.getCompAmt().add(computationVo.getTaxAmt()));
		return computationVo;
	}
	
	private static BigDecimal computeTax(PortalSession portalSession,
			ComputationSetupVO computationSetupVo, ComputationVO computationVo, BigDecimal amount) throws PortalException {
		if (computationSetupVo.getTaxSlabList() == null){
			return new BigDecimal(0.0);
		}
		CCD computeSlab=ComputationUtil.fetchSlabFromList(portalSession,computationSetupVo.getTaxSlabList(),computationVo,amount);
		return ComputationUtil.computeTax(portalSession,computeSlab,computationSetupVo.getTaxRoundOffInd(),computationSetupVo.getTaxRoundOff(),computationVo.getCompAmt());
	}
	
	public static BigDecimal compute(PortalSession portalSession,CCD computeSlab,  String roundOffInd,Integer roundOff,BigDecimal amount) throws PortalException {
		
		if (computeSlab.getCalc_type().equalsIgnoreCase(FIXED)){
			return new BigDecimal(computeSlab.getFix_val());
		}
		else if (computeSlab.getCalc_type().equalsIgnoreCase(PERCENTAGE)){
			BigDecimal compAmt=amount.multiply(new BigDecimal(computeSlab.getPct_val())).multiply(new BigDecimal("0.01"));
			
			if (computeSlab.getMax_amt().compareTo(0.0) > 0 && compAmt.doubleValue() > computeSlab.getMax_amt()){
				compAmt=new BigDecimal(computeSlab.getMax_amt());
			}
			
			if (computeSlab.getMin_amt().compareTo(0.0) > 0  && compAmt.doubleValue() < computeSlab.getMin_amt()){
				compAmt=new BigDecimal(computeSlab.getMin_amt());
			}
			return ComputationUtil.roundOff(compAmt, roundOff, roundOffInd);
			
		}
		else if (computeSlab.getCalc_type().equalsIgnoreCase(BOTH)){
			BigDecimal compAmt=amount.multiply(new BigDecimal(computeSlab.getPct_val())).multiply(new BigDecimal("0.01"));
			
			if (computeSlab.getMax_amt().compareTo(0.0) > 0 && compAmt.doubleValue() > computeSlab.getMax_amt()){
				compAmt=new BigDecimal(computeSlab.getMax_amt());
			}
			
			if (computeSlab.getMin_amt().compareTo(0.0) > 0  && compAmt.doubleValue() < computeSlab.getMin_amt()){
				compAmt=new BigDecimal(computeSlab.getMin_amt());
			}
			compAmt=compAmt.add(new BigDecimal(computeSlab.getFix_val()));
			return ComputationUtil.roundOff(compAmt, roundOff, roundOffInd);
		}
		else {
			throw new PortalException(PortalException.NOT_SETUP);
		}
		
	}
	public static BigDecimal computeTax(PortalSession portalSession,CCD computeSlab,  String roundOffInd,Integer roundOff,BigDecimal amount) throws PortalException {
		if (computeSlab.getCalc_type().equalsIgnoreCase(FIXED)){
			BigDecimal compAmt=amount.multiply(new BigDecimal(computeSlab.getFix_val())).multiply(new BigDecimal("0.01"));
			
			if (computeSlab.getMax_amt() != null && computeSlab.getMax_amt().compareTo(0.0) > 0 && compAmt.doubleValue() > computeSlab.getMax_amt()){
				compAmt=new BigDecimal(computeSlab.getMax_amt());
			}
			
			if (computeSlab.getMin_amt() !=null && computeSlab.getMin_amt().compareTo(0.0) > 0  && compAmt.doubleValue() < computeSlab.getMin_amt()){
				compAmt=new BigDecimal(computeSlab.getMin_amt());
			}
			return ComputationUtil.roundOff(compAmt, roundOff, roundOffInd);	}
		else {
			throw new PortalException(PortalException.NOT_SETUP);
		}
		
	}
	
	private static CCD fetchSlabFromList(PortalSession portalSession,List <CCD> computeList,ComputationVO computationVo, BigDecimal amount) {
		String chkSofDmn1=null;
		String chkSofDmn2=null;
		String chkSofDmn3=null;
		if (CommonUtil.isSet(computationVo.getSofDmn1())){
			chkSofDmn1=computationVo.getSofDmn1();
			log.debug("chkSofDmn1"+chkSofDmn1);
		}
		if (CommonUtil.isSet(computationVo.getSofDmn2())){
			chkSofDmn2=computationVo.getSofDmn1()+"-"+computationVo.getSofDmn2();
			log.debug("chkSofDmn2"+chkSofDmn2);
		}
		if (CommonUtil.isSet(computationVo.getSofDmn3())){
			chkSofDmn3=computationVo.getSofDmn1()+"-"+computationVo.getSofDmn2()+"-"+computationVo.getSofDmn3();
			log.debug("chkSofDmn3"+chkSofDmn3);
		}
		
		for (CCD chargeSlab : computeList){
			boolean checkAmtRange=false;
			if (CommonUtil.isSet(chkSofDmn3) && chargeSlab.getCalc_src().equalsIgnoreCase(chkSofDmn3)){
				log.debug("sofdmn1"+chkSofDmn1);
				checkAmtRange=true;
			}
			else if (CommonUtil.isSet(chkSofDmn2) && chargeSlab.getCalc_src().equalsIgnoreCase(chkSofDmn2)){
				checkAmtRange=true;
			}
			else if (CommonUtil.isSet(chkSofDmn1) && chargeSlab.getCalc_src().equalsIgnoreCase(chkSofDmn1)){
				checkAmtRange=true;
			}
			else if (chargeSlab.getCalc_src().equalsIgnoreCase(ComputationUtil.DEFAULT_SOURCE_OF_FUND)){
				log.debug("default source of fund");
				checkAmtRange=true;
			}
			if (checkAmtRange){
				if ((amount.compareTo(new BigDecimal(chargeSlab.getRange_start_value())) >=0)  && (amount.compareTo(new BigDecimal(chargeSlab.getRange_end_value()))<0)){
					log.debug("charge slab"+CommonUtil.createJsonStrFromObj(chargeSlab));
					return chargeSlab;
				}
			}
		}
		return null;
	}
	
	
}
