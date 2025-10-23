package com.fonepaisa.fpportal.service;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.sql.rowset.serial.SerialException;

import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.io.FileUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.methods.RequestBuilder;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.log4j.Logger;
import org.hibernate.Criteria;
import org.hibernate.criterion.Projections;
import org.jasypt.commons.CommonUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.simple.JSONArray;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fonepaisa.fpportal.controller.UIController;
import com.fonepaisa.fpportal.dao.DBHelperDAO;
import com.fonepaisa.fpportal.dao.UautDAO;
import com.fonepaisa.fpportal.dto.BinDetailDTO;
import com.fonepaisa.fpportal.dto.BulkCollectPayDTO;
import com.fonepaisa.fpportal.dto.BulkPromoInDTO;
import com.fonepaisa.fpportal.dto.BulkUploadDTO;
import com.fonepaisa.fpportal.dto.CancelPaymentsDTO;
import com.fonepaisa.fpportal.dto.Charge;
import com.fonepaisa.fpportal.dto.ChargesAATMADTO;
import com.fonepaisa.fpportal.dto.ChkStatusForBPIRecsDTO;
import com.fonepaisa.fpportal.dto.ClaimPaymentsDTO;
import com.fonepaisa.fpportal.dto.ConsReportData;
import com.fonepaisa.fpportal.dto.CustomerReportDTO;
import com.fonepaisa.fpportal.dto.EasyPayAddDTO;
import com.fonepaisa.fpportal.dto.EasyPayFormListData;
import com.fonepaisa.fpportal.dto.FeeComponentListDTO;
import com.fonepaisa.fpportal.dto.FeeTypesList;
import com.fonepaisa.fpportal.dto.FetchSchoolDataDTO;
import com.fonepaisa.fpportal.dto.FileUploadDTO;
import com.fonepaisa.fpportal.dto.GSTInvReportDTO;
import com.fonepaisa.fpportal.dto.GSTInvReportViewList;
import com.fonepaisa.fpportal.dto.GenerateHostfileDTO;
import com.fonepaisa.fpportal.dto.GroupedPCETList;
import com.fonepaisa.fpportal.dto.KeyPairDTO;
import com.fonepaisa.fpportal.dto.LateFeeUpdateDTO;
import com.fonepaisa.fpportal.dto.MerchantInquirePayments;
import com.fonepaisa.fpportal.dto.MerchantPayoutNotifDTO;
import com.fonepaisa.fpportal.dto.MerchantLoggerDTO;
import com.fonepaisa.fpportal.dto.NotifyNewMerchantDTO;
import com.fonepaisa.fpportal.dto.PaymentInquiryDTO;
import com.fonepaisa.fpportal.dto.PayoutReqDTO;
import com.fonepaisa.fpportal.dto.PayoutTranList;
import com.fonepaisa.fpportal.dto.Payout_indiv_detail;
import com.fonepaisa.fpportal.dto.Payout_indvidualdetail_list;
import com.fonepaisa.fpportal.dto.Referral_credits;
import com.fonepaisa.fpportal.dto.ResendMessageDTO;
import com.fonepaisa.fpportal.dto.ReversePaymentsDTO;
import com.fonepaisa.fpportal.dto.SchoolBulkCollectPayDTO;
import com.fonepaisa.fpportal.dto.Student_Data_uploadDTO;
import com.fonepaisa.fpportal.dto.TenderInvoiceDTO;
import com.fonepaisa.fpportal.dto.Transaction_detail_list;
import com.fonepaisa.fpportal.dto.UploadMerImgDTO;
import com.fonepaisa.fpportal.dto.deviceDumpDetailsDTO;
import com.fonepaisa.fpportal.dto.downloadAppDTO;
import com.fonepaisa.fpportal.dto.LeadsMerchantDTO;
import com.fonepaisa.fpportal.dto.NotifierCoordinateDTO;
import com.fonepaisa.portal.dto.NotifierDTO;
import com.fonepaisa.fpportal.dto.ReferralEarningsDTO;
import com.fonepaisa.fpportal.dto.ReferralMerchantAppDTO;
import com.fonepaisa.fpportal.dto.payout_detail_inq_upload;
import com.fonepaisa.fpportal.dto.school_bulkCSV;
import com.fonepaisa.fpportal.dto.SchoolBulkRaiseDTO;
import com.fonepaisa.fpportal.entity1.MerchantImageTable;
import com.fonepaisa.fpportal.entity1.Portal_MQP;
import com.fonepaisa.fpportal.entity.BidderMasterTable;
import com.fonepaisa.fpportal.entity.DocumentReferenceTable;
import com.fonepaisa.fpportal.entity.DataCacheTable;
import com.fonepaisa.fpportal.entity.Intimation_Event_Mapper;
import com.fonepaisa.fpportal.entity.Payment_Merchant_Table;
import com.fonepaisa.fpportal.entity.Payment_detail_inq;
import com.fonepaisa.fpportal.entity.SchoolMasterData;
import com.fonepaisa.fpportal.handler.BulkProcessCSVFactory;
import com.fonepaisa.fpportal.handler.ReferMerchantAuth;
import com.fonepaisa.fpportal.handler.ReferralEarningsAuth;
import com.fonepaisa.fpportal.handler.ServiceRequestHandler;
import com.fonepaisa.fpportal.interfaces.BulkProcessCSVInterface;
import com.fonepaisa.fpportal.message.MessageDrawer;
import com.fonepaisa.fpportal.persistence.PropertyHandler;
import com.fonepaisa.portal.security.HashGenerator;
import com.fonepaisa.portal.security.KeyPairStore;
import com.fonepaisa.portal.common.CommonUtil;
import com.fonepaisa.fpportal.util.Luhn;
import com.fonepaisa.fpportal.util.PDFGenerator;
import com.fonepaisa.fpportal.vo.ApiMessageVO;
import com.fonepaisa.fpportal.vo.ConfirmPaymentVO;
import com.fonepaisa.fpportal.vo.LoginMessageVO;
import com.fonepaisa.fpportal.vo.MerchantMapVO;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fonepaisa.fpportal.aatma.handler.AATMARequestsUtil;
import com.fonepaisa.fpportal.aatma.handler.MessageSignatory;
import com.fonepaisa.fpportal.aatma.vo.PayeeDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.PayerDetailsVO;
import com.fonepaisa.fpportal.aatma.vo.ProcessPaymentVO;
import com.fonepaisa.fpportal.adaptor.impl.LoginAdaptorImpl;
import com.fonepaisa.portal.aatma.AATMAConstants;
import com.fonepaisa.portal.aatma.vo.AuthorizeMessageVO;
import com.fonepaisa.portal.common.Constants;
import com.fonepaisa.portal.common.ExcelToCSV;
import com.fonepaisa.portal.common.HttpRequestHandler;
import com.fonepaisa.portal.common.MessageConstants;
import com.fonepaisa.portal.common.PropertyUtil;
import com.fonepaisa.portal.common.TypeConstants;
import com.fonepaisa.portal.db.core.BAM;
import com.fonepaisa.portal.db.core.BPI;
import com.fonepaisa.portal.db.core.EXT_PAYMENT_INFO_FILE;
import com.fonepaisa.portal.db.core.IIT;
import com.fonepaisa.portal.db.core.MerchantBeneTable;
import com.fonepaisa.portal.db.core.MerchantTender;
import com.fonepaisa.portal.db.core.Merchant_Master_Table;
import com.fonepaisa.portal.db.core.Merchant_Store_Table;
import com.fonepaisa.portal.db.core.PRT;
import com.fonepaisa.portal.db.core.Reference_Data_Table;
import com.fonepaisa.portal.db.core.SecureStore;
import com.fonepaisa.portal.db.core.Uaut_Table;
import com.fonepaisa.portal.db.merchleads.BranchCreditsDetails;
import com.fonepaisa.portal.db.merchleads.EventsDefinition;
import com.fonepaisa.portal.db.merchleads.EvtToTmplt;
import com.fonepaisa.portal.db.merchleads.ExcelArchiveTable;
import com.fonepaisa.portal.db.merchleads.FMTJoinFCT;
import com.fonepaisa.portal.db.merchleads.FeeMasterTable;
import com.fonepaisa.portal.db.merchleads.FeesComponentTable;
import com.fonepaisa.portal.db.merchleads.School_bulk_Collect;
import com.fonepaisa.portal.db.merchleads.TemplateMasterTable;
import com.fonepaisa.portal.dto.common.InquirePayList;
import com.fonepaisa.portal.dto.inquiry.GenEPGTranInqDTO;
import com.fonepaisa.portal.dto.process.CashoutRequest;
import com.fonepaisa.portal.exception.PortalException;
import com.google.gson.JsonObject;
import com.opencsv.CSVReader;

@Service("uiService")
@Transactional
public class UIService {
	@Autowired
	private UautDAO uautDAO;
	@Autowired
	DBHelperDAO dbHelperDao;
	@Autowired
	private BulkProcessCSVFactory bulkProcessCSV;
	@Autowired
    ServiceRequestHandler serviceRequestHandler;
	@Autowired
    AsyncCallerService asyncCaller;
	@Autowired
	AATMARequestsUtil aatmaRequestsUtil;
	@Autowired
	TenderInvoiceHandler tenderInvoiceHandler;

	static Logger logger = Logger.getLogger(UIService.class);
	MessageDrawer messageLogin = new MessageDrawer();
	MessageDrawer messageUnclaimedTxn = new MessageDrawer();
	MessageDrawer messageCollectPay = new MessageDrawer();
	LoginAdaptorImpl loginAdaptorImpl = new LoginAdaptorImpl();

	public JSONArray sendLoginRequest(String instnId, String userName, String password)	throws ParseException, PortalException {
		LoginMessageVO loginMessageVO = messageLogin.getLoginJSONMessage(instnId, userName, password);
		JSONArray jsonArray = loginAdaptorImpl.sendLoginRequest(loginMessageVO);
		return jsonArray;
	}

	public JSONArray sendLogoutRequest(String token, String fmtUserName, String instnId) throws ParseException, PortalException {
		LoginMessageVO loginMessageVO = messageLogin.getLogoutJSONMessage(token, fmtUserName, instnId);
		JSONArray jsonArray = loginAdaptorImpl.sendLogoutRequest(loginMessageVO);
		return jsonArray;
	}

	public String getInstList(String userName) {
		List<Uaut_Table> sList = uautDAO.getUserDetails(userName);
		Uaut_Table uaut_Table  = (Uaut_Table) sList.get(0);
		return uaut_Table.getUser_instn_Id();
	}

	public JSONArray sendApiKeyRequest() throws ParseException, PortalException {
		ApiMessageVO apiMessageVO = messageLogin.getAPIJSONMessage("key");
		JSONArray jsonArray = loginAdaptorImpl.sendAPIMessage(apiMessageVO);
		return jsonArray;
	}

	public String fetchSignKey() throws PortalException {
		SecureStore secureStore = uautDAO.fetch(Constants.FONEPAISAWEB);
		return secureStore.getSignKey();

	}
	public String getFileLocation() throws PortalException{
		PropertyUtil propertyUtil = new PropertyUtil();
		String propertyFile = propertyUtil.getProperyValue(Constants.UPLOAD_LOCATION);
		return propertyFile;
	}

	public void processFile(String fileLocation , MultipartFile multipartFile) throws IOException{
		CommonUtil commonUtil = new CommonUtil();
		commonUtil.processFile(fileLocation, multipartFile);
	}
	public String getDownloadFileLoc() throws PortalException{
		PropertyUtil propertyUtil = new PropertyUtil();
		return propertyUtil.getProperyValue(Constants.DOWNLOAD_LOCATION);
	}


	public void fetchMQP(MerchantMapVO merch, String number) throws PortalException, JSONException{
		uautDAO.fetchMQPByFormId(merch, number);
	}
	public Merchant_Master_Table fetchMerchantDetails( String merchantId) {
		return uautDAO.fetchMerchantDetail(merchantId);
	}

	public byte[] getSpecificFileByte(String fileLoc) {
		File file = new File(fileLoc);

        byte[] fileBytes = new byte[(int) file.length()];
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            fileInputStream.read(fileBytes);
            fileInputStream.close();
        }catch (FileNotFoundException e) {
        	logger.error("File Not Found.");
            e.printStackTrace();
        }catch (IOException e1) {
        	logger.error("Error Reading The File.");
            e1.printStackTrace();
        }
        return fileBytes;
	}

	public List<String> csvFiles(String directory) {
		  List<String> csvFiles = new ArrayList<String>();
		  File dir = new File(directory);
		  for (File file : dir.listFiles()) {
		    if (file.getName().endsWith((".csv"))) {
		      csvFiles.add(file.getName());
		    }
		  }
		  return csvFiles;
		}

	public File convert(MultipartFile file) throws IOException
	{
	    File convFile = new File(file.getOriginalFilename());
	    try {
			convFile.createNewFile();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    FileOutputStream fos = new FileOutputStream(convFile);
	    fos.write(file.getBytes());
	    fos.close();
	    return convFile;
	}
	public void archiveMerImg(UploadMerImgDTO merImg, MultipartFile file, String status) {
	    try {
            MerchantImageTable miTable = new MerchantImageTable();
            miTable.setInstnId(merImg.getMerchantId()+"#img");
            miTable.setUploadTime(Calendar.getInstance().getTime());
            miTable.setFileName(merImg.getFileName());
            miTable.setFileSize(merImg.getFileSize());
            miTable.setMimeType(merImg.getMimeType());
            byte[] byte_array = file.getBytes();
            miTable.setFile(new javax.sql.rowset.serial.SerialBlob(byte_array));
            uautDAO.insertOrUpdateRecordS2(miTable,status);
	    } catch (Exception e) {
            e.printStackTrace();
        }

    }
	public void archiveExcel(BulkUploadDTO bulk) {
		try{
			java.sql.Date date = new java.sql.Date(System.currentTimeMillis());
			ExcelArchiveTable eaTable = new ExcelArchiveTable();
			eaTable.setMerchId(bulk.getMerchId());
			eaTable.setInstnId(bulk.getInstnId());
			eaTable.setUploadTime(bulk.getUploadTime());
			eaTable.setLastModified(bulk.getLastModified());
			eaTable.setRecordCount(bulk.getRecordCnt());
			eaTable.setSuccessCount(bulk.getSuccessCnt());
			eaTable.setFailureCount(bulk.getErrorCnt());
			eaTable.setStatus(Constants.EXCEL_ARCHIVE_STAT_CREATED);
			eaTable.setFileName(bulk.getFileName());
			eaTable.setDelFlag(bulk.getDelFlag());
			eaTable.setTmpltId(bulk.getTmpltId());
			eaTable.setEvtTId(bulk.getEventId());
			eaTable.setMod_count(0);
			eaTable.setCreated_at(date);
			eaTable.setCreated_by(bulk.getInstnId()+"__"+bulk.getUserId());
			eaTable.setOrigExcelFile(getSpecificFileByte(bulk.getFileLoc() + bulk.getFileName()));
			uautDAO.insertExcelToDB(eaTable, bulk);
		} catch(Exception e) {
			e.printStackTrace();
		}

	}

	public static List<?> startRead(String fileName) throws IOException, JSONException {
		CSVReader csvReader = new CSVReader(new FileReader(fileName));
		List<?> content = csvReader.readAll();
		csvReader.close();
		return content;
	}

	public void transferCSVFile(HttpServletRequest request, BulkUploadDTO bulk) throws Exception {
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		MultipartFile multipartFile = multipartRequest.getFile("file");
		
		//validate file extension
		if(multipartFile.getContentType() == null){
			logger.info("No file has been chosen");
			throw new PortalException(PortalException.FILE_NOT_FIND);
		}else if(CommonUtil.validate_mime_type_of_file(dbHelperDao.getReference_data(Constants.DOC_MIME_TYPE, Constants.DOC_REF_CODE),multipartFile.getContentType()) == false){
			throw new PortalException(PortalException.INVALID_MIME_TYPE);
		}
		
		Timestamp ts = new Timestamp(new java.util.Date().getTime());
		String csvFileUploadLocation=this.getCSVFileUploadLocation();
		logger.info("Prefix:"+csvFileUploadLocation+":");

		bulk.setUploadTime(ts);
		bulk.setFileName(multipartFile.getOriginalFilename());
		String specUploadLoc = csvFileUploadLocation + bulk.getEventId() + "/" + bulk.getMerchId() + "/";
		logger.info("__file upload location : " + specUploadLoc);
		new File(specUploadLoc).mkdirs();
		FileUtils.cleanDirectory(new File(specUploadLoc));
		bulk.setFileLoc(specUploadLoc);
		ExcelToCSV etocsv = new ExcelToCSV();
		
		//fetching template data for date format and setting in object for future use
	    List<EvtToTmplt> evtTmpltList = uautDAO.getTemplateId(bulk);
	    bulk.setEvtToTmpltLst(evtTmpltList.get(0));
	    List<TemplateMasterTable> tmpltMasterLst = uautDAO.getTemplateMasterData(evtTmpltList.get(0).getTmpltId());
	    bulk.setTmptMasterLst(tmpltMasterLst.get(0));
		
	    etocsv.convert(convert(multipartFile), specUploadLoc,tmpltMasterLst.get(0).getDateFormat());
		multipartFile.transferTo(new File(bulk.getFileLoc() +  multipartFile.getOriginalFilename()));
	}
	public void file_upload(HttpServletRequest request, FileUploadDTO fileUploadDTO) throws Exception,PortalException{
		DocumentReferenceTable document = new DocumentReferenceTable();
		try{
			MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest)request;
			MultipartFile multipartFile = multipartRequest.getFile("file");
			multipartFile.getOriginalFilename();
			ArrayList<Reference_Data_Table> ref_doc_list = dbHelperDao.getReference_data(Constants.DOC_MIME_TYPE, Constants.DOC_REF_CODE);
			if(multipartFile.getContentType() == null){
				logger.info("No file has been chosen");
				throw new PortalException(PortalException.FILE_NOT_FIND);
			}else{
				if(CommonUtil.validate_mime_type_of_file(dbHelperDao.getReference_data(Constants.DOC_MIME_TYPE, Constants.DOC_REF_CODE),multipartFile.getContentType())){
					document.setContent_type(multipartFile.getContentType());
				}else{
					throw new PortalException(PortalException.INVALID_MIME_TYPE);
				}
			}
			String file_size_str = uautDAO.fetch_1(null,Constants.FILE_MAX_SIZE).getValue();
			int file_size = Integer.parseInt(file_size_str);
			if(multipartFile.getSize() > file_size){
				throw new PortalException(PortalException.MAX_FILE_SIZE);
			}
			String file_name_length_str = uautDAO.fetch_1(null,Constants.FILE_NAME_LENGTH_SIZE).getValue();
			int file_name_length = Integer.parseInt(file_name_length_str);
			
			if(multipartFile.getOriginalFilename().length() > file_name_length){
				throw new PortalException(PortalException.MAX_FILE_LENGTH);
			}
			document.setContent_type(multipartFile.getContentType());
			document.setContent(multipartFile.getBytes());
			Date date = uautDAO.getDBDate(); 
			document.setCreated_at(date);
			document.setCreated_by(fileUploadDTO.getUser_id());
			document.setName(multipartFile.getOriginalFilename());
			document.setSrl_num((long)System.currentTimeMillis());
			uautDAO.insertOrUpdateRecord(document,"I");
			}catch(Exception e){
				e.printStackTrace();
				throw e;
			}
		fileUploadDTO.setFile_reference(new Long(document.getSrl_num()).toString());
	}
	public void insertBulkUploadDB(BulkUploadDTO bulk) throws IOException, PortalException, JSONException {
	    String tmpltId, dbTableOrder, incomingCsvOrder, csvFileLoc, msgName, dateFormat;
	    csvFileLoc = bulk.getFileLoc();

	    List<EventsDefinition> evtDef = uautDAO.getEventDefinition(bulk.getEventId());
	    dbTableOrder = evtDef.get(0).getEvtField();
		logger.info("Original DB entries order__ " + dbTableOrder);
		
		EvtToTmplt evtToTmplt   =  bulk.getEvtToTmpltLst();
	    tmpltId = evtToTmplt.getTmpltId();
	    bulk.setTmpltId(tmpltId);
	    msgName = evtToTmplt.getMsgName();
	    logger.info("__ " + tmpltId);

	    TemplateMasterTable tmpltMasterData = bulk.getTmptMasterLst();
	    dateFormat = tmpltMasterData.getDateFormat();
	    incomingCsvOrder = tmpltMasterData.getFieldOrder();
	    logger.info("Incoming request order__ " + incomingCsvOrder);

	    if(bulk.getReqType() == null || bulk.getReqType().trim().isEmpty()){
	    	bulk.setReqType(Constants.OLD_BULK_UPLOAD_DATA);
	    } 
	    List<String> fileNames = csvFiles(csvFileLoc);
	    for(String filename : fileNames) {
	    	List<?> csvData = startRead(csvFileLoc+filename);
		    uautDAO.processAndInsert(csvData, msgName, dateFormat, dbTableOrder, incomingCsvOrder, bulk);
	    }
	}
	public void updateBulkUpload(BulkUploadDTO bulk) throws IOException, PortalException, JSONException {
	    String tmpltId, dbTableOrder, incomingCsvOrder, csvFileLoc, msgName, dateFormat;
	    csvFileLoc = bulk.getFileLoc();

	    List<EventsDefinition> evtDef = uautDAO.getEventDefinition(bulk.getEventId());
	    dbTableOrder = evtDef.get(0).getEvtField();
		logger.info("Original DB entries order__ " + dbTableOrder);

		EvtToTmplt evtToTmplt   =  bulk.getEvtToTmpltLst();
	    tmpltId = evtToTmplt.getTmpltId();
	    bulk.setTmpltId(tmpltId);
	    msgName = evtToTmplt.getMsgName();
	    logger.info("__ " + tmpltId);

	    TemplateMasterTable tmpltMasterData = bulk.getTmptMasterLst();
	    dateFormat = tmpltMasterData.getDateFormat();
	    incomingCsvOrder = tmpltMasterData.getFieldOrder();
	    logger.info("Incoming request order__ " + incomingCsvOrder);

	    List<String> fileNames = csvFiles(csvFileLoc);
	    for(String filename : fileNames) {
	    	List<?> csvData = startRead(csvFileLoc+filename);
		    uautDAO.processAndUpdate(csvData, msgName, dateFormat, dbTableOrder, incomingCsvOrder, bulk);
	    }
	}

	public void sendBulkCollectRequest(BulkCollectPayDTO bulkCollect) throws PortalException, java.text.ParseException {
		logger.info(bulkCollect.toString());
		BulkProcessCSVInterface bulkPrInterface = bulkProcessCSV.getServiceHandler(Constants.BULK_COLLECT_PAY);
		boolean validated = bulkPrInterface.validate(bulkCollect);
		List<?> lst = bulkPrInterface.fetch(bulkCollect, uautDAO);
		if(lst.size()>0){
			bulkCollect.setTotalRecords(lst.size());
			bulkCollect.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
			asyncCaller.processBulkReqInAsync(bulkPrInterface,bulkCollect, lst, uautDAO);
		}else{
			bulkCollect.setTotalRecords(0);
			bulkCollect.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
		}
	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: raise bulk collect request for school requests by using the data stored in School_collect_pay table
     * and also update the status and payment reference*/
	public void sendSchoolBulkCollectRequest(SchoolBulkCollectPayDTO bulkCollect) throws PortalException, java.text.ParseException {
		logger.info(bulkCollect.toString());
		BulkProcessCSVInterface bulkPrInterface = bulkProcessCSV.getServiceHandler(Constants.SCHOOL_BULK_COLLECT_PAY);
		boolean validated = bulkPrInterface.validate(bulkCollect);
		logger.info("validated");

		List<?> lst = bulkPrInterface.fetch(bulkCollect, uautDAO);
		logger.info("fetched");
		if(lst.size()>0){
			bulkCollect.setTotalRecords(lst.size());
			bulkCollect.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
			asyncCaller.processBulkReqInAsync(bulkPrInterface,bulkCollect, lst, uautDAO);
		}else{
			bulkCollect.setTotalRecords(0);
			bulkCollect.setResponseCode(AATMAConstants.RESPONSE_CODE_SUCCESS);
		}

	}
	public void sendBulkPromoInRequest(BulkPromoInDTO bulkPromo) throws PortalException, java.text.ParseException {
		logger.info(bulkPromo.toString());
		BulkProcessCSVInterface bulkPrInterface = bulkProcessCSV.getServiceHandler(Constants.BULK_PROMO_IN);
		boolean validated = bulkPrInterface.validate(bulkPromo);
		List<?> lst = bulkPrInterface.fetch(bulkPromo, uautDAO);
		bulkPromo.setTotalRecords(lst.size());
		bulkPrInterface.process(bulkPromo, lst,uautDAO);
	}

	public ClaimPaymentsDTO sendClaimPayments(ClaimPaymentsDTO claimDTO) throws PortalException {

		ArrayList<ArrayList<String>> successArr = new ArrayList<ArrayList<String>>();
		claimDTO.setSuccessArr(successArr);
		for(InquirePayList inq : claimDTO.getPayerList()) {
			ProcessPaymentVO paymentVO = new ProcessPaymentVO();

			ArrayList<PayeeDetailsVO> payeeList= new ArrayList<PayeeDetailsVO>();
			paymentVO.setPayeeList(payeeList);
			PayeeDetailsVO payeeDetail= new PayeeDetailsVO();
			payeeDetail.setAddressType(inq.getAddress_type());
			payeeDetail.setAddress(inq.getAddress());
			paymentVO.getPayeeList().add(payeeDetail);

			paymentVO.setUserId(claimDTO.getUserId());
			paymentVO.setInstnId(claimDTO.getInstnId());
			paymentVO.setToken(claimDTO.getToken());
			paymentVO.setPaymentReference(inq.getPayment_reference());
			paymentVO.setStore_id(inq.getStore_id());
			paymentVO.setTxnType(AATMAConstants.CLAIM_PAYMENT);
			ProcessPaymentVO paymentVo = (ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.MERCHANT_CLAIM_PAYMENT,paymentVO);
			logger.info("__" + paymentVo.toString());
			ArrayList<String> arrL = new ArrayList<String>();
			arrL.add(inq.getIndex());
			arrL.add(paymentVo.getResponseCode());
			claimDTO.getSuccessArr().add(arrL);
		}
		claimDTO.setRespCode("0000");
		claimDTO.setRespMsg("Success");
		return claimDTO;
	}

	public CancelPaymentsDTO sendCancelPayments(CancelPaymentsDTO cancelDTO) throws PortalException {
		ArrayList<ArrayList<String>> successArr = new ArrayList<ArrayList<String>>();
		cancelDTO.setSuccessArr(successArr);
		for(InquirePayList inq : cancelDTO.getPayerList()) {
			ProcessPaymentVO paymentVO = new ProcessPaymentVO();
			PayeeDetailsVO payeeDet = new PayeeDetailsVO();
			paymentVO.setUserId(cancelDTO.getUserId());
			paymentVO.setInstnId(cancelDTO.getInstnId());
			paymentVO.setToken(cancelDTO.getToken());
			payeeDet.setAddressType("M");
			payeeDet.setAddress(cancelDTO.getInstnId());
			payeeDet.setAmt(Double.parseDouble(inq.getInvoice_amt()));
			paymentVO.setPaymentReference(inq.getPayment_reference());
			paymentVO.setTxnType(AATMAConstants.KOLLECT_PAYMENT);
			ProcessPaymentVO paymentVo = (ProcessPaymentVO)serviceRequestHandler.process(MessageConstants.MERCHANT_CANCEL_PAYMENT,paymentVO);
			logger.info("__" + paymentVo.toString());
			ArrayList<String> arrL = new ArrayList<String>();
			arrL.add(inq.getIndex());
			arrL.add(paymentVo.getResponseCode());
			if (paymentVo.getResponseCode().equals("0000")) {
				arrL.add("Cancelled");
				arrL.add("hide");
			} else if(paymentVo.getResponseCode().equals("9095")) {
				arrL.add("Already Collected");
				arrL.add("reverse");
			} else {
				arrL.add(paymentVo.getResponseMsg());
				arrL.add("reverse");
			}
			cancelDTO.getSuccessArr().add(arrL);
		}
		cancelDTO.setRespCode("0000");
		cancelDTO.setRespMsg("Success");
		return cancelDTO;
	}

	public KeyPairDTO genKeyPair(KeyPairDTO kp) throws Exception, PortalException {
		KeyPairStore keyPairObj = new KeyPairStore();
		kp.setPrivate_key(keyPairObj.generateKeyPair(2048, "RSA"));
		boolean b = keyPairObj.insertPubKey(kp, uautDAO);
		logger.info("__ " + b);
		kp.setResp_code("0000");
		logger.info("Completed__ gen keypair");
		return kp;
	}

	public String getFpDecrKey(KeyPairDTO kpdto) throws PortalException {
		String key;
		key = uautDAO.getFonepaisaDecrKey(kpdto);
		return key;
	}

	public String getCSVFileUploadLocation() throws PortalException
	{
		PropertyUtil propertyUtil = new PropertyUtil();
		String propertyFile = propertyUtil.getProperyValue(Constants.CSV_UPLOAD_LOCATION);
		return propertyFile;
	}

	public String insertBranchCredits(String key ,JSONObject jo) throws PortalException{
				uautDAO.insertBranchCredits(key, jo);
				return "Success";
	}

	public String insertRcecordsDb() throws PortalException{
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		String time = sdf.format(date);
		uautDAO.insertRcecordsDb(time,date.toString(),getCSVFileUploadLocation());
		return "Success";
	}
/* can be called while inserting new records to avoid duplicate  */
	public List<String> getBranchTableKeys()
	{
		List<String> list=uautDAO.getAllBranchTableKeys();
		return list;
	}
	public String processCredits()
	{

		List<BranchCreditsDetails> resultList=uautDAO.getBranchTableData();
		int count=0;
		 Iterator<BranchCreditsDetails> iterator_resultList=resultList.iterator();
		  while(iterator_resultList.hasNext()){
			  BranchCreditsDetails branch_credits=iterator_resultList.next();
			  if(branch_credits.getMobileNo()!=null){
	            	String user_id = branch_credits.getMobileNo();

	            	if(branch_credits.getbranchEventKey()!=null){
	            		Boolean status=uautDAO.updateBranchCred(branch_credits.getbranchEventKey());
	            		if(status==true){
	            			count++;
	            		}
	            	}
	            }

		}
		  logger.info(count+" Records procesed and updated");
		return count+" Records procesed and updated";
	}
	public LeadsMerchantDTO insertMerchantLeads (LeadsMerchantDTO leads) throws PortalException{
		 leads.setmsg_id(uautDAO.insertMerchantLeads(leads));
		 leads.setResp_code(Constants.SUCCESS_CODE);
		 leads.setResp_msg(Constants.SUCCESS_MSG);
		 return leads;
	}
	public ReferralEarningsDTO getReferralEarnings(ReferralEarningsDTO referralEarnings) throws PortalException{

		List<BranchCreditsDetails> resultList=uautDAO.getReferralDetails(referralEarnings);

		ArrayList<Referral_credits> resultSet= new ArrayList<Referral_credits>();
	    if( resultList!=null){
		  Iterator<BranchCreditsDetails> iterator_resultList=resultList.iterator();
		  while(iterator_resultList.hasNext()){
			  BranchCreditsDetails branch_credits_row=iterator_resultList.next();
	            Referral_credits branchDetails= new Referral_credits();
	            if(branch_credits_row.getbranchEventKey()!=null){
	            	branchDetails.setBranchEventKey(branch_credits_row.getbranchEventKey());
	            }
	            if(branch_credits_row.getbranchEventId()!=null){
	            	branchDetails.setBranchEventId(branch_credits_row.getbranchEventId());
	            }
	            if(branch_credits_row.gettransactionDate()!=null){
	            	branchDetails.setTransactionDate(branch_credits_row.gettransactionDate());
	            }
	            if(branch_credits_row.geteventType()!=null){
	            	branchDetails.setEventType(branch_credits_row.geteventType());
	            }
	            if(branch_credits_row.geteventMetadata()!=null){
	            	branchDetails.setEventMetadata(branch_credits_row.geteventMetadata());
	            }
	            if(branch_credits_row.getMobileNo()!=null){
	            	branchDetails.setUserId(branch_credits_row.getMobileNo());
	            }
	            if(branch_credits_row.getuserCredits()!=0){
	            	branchDetails.setUserCredits(String.valueOf(branch_credits_row.getuserCredits()));
	            }
	            if(branch_credits_row.getextraInfo()!=null){
	            	branchDetails.setExtraInfo(branch_credits_row.getextraInfo());
	            }
	            if(branch_credits_row.getreferType()!=null){
	            	branchDetails.setReferType(branch_credits_row.getreferType());
	            }
	            if(branch_credits_row.getprocessedStatus()!=null){
	            	branchDetails.setProcessedStatus(branch_credits_row.getprocessedStatus());
	            }
	            resultSet.add(branchDetails);
	    	}
	   }
	   referralEarnings.setReferralEarnings_list(resultSet);
	   referralEarnings.setResp_code(Constants.SUCCESS_CODE);
	   referralEarnings.setResp_msg(Constants.SUCCESS_MSG);
	   return referralEarnings;
	}

	public LeadsMerchantDTO getLeadsauthmsg(LeadsMerchantDTO leadsData) throws PortalException{
		AuthorizeMessageVO authMessageVO = ReferMerchantAuth.getAuthorizeObject(leadsData);
		AATMARequestsUtil aatmaRequestsUtil =  new AATMARequestsUtil();
		if ( 0 != aatmaRequestsUtil.authorizeMessage(authMessageVO, uautDAO)){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		return leadsData;
	}
	public ReferralEarningsDTO getReferralEarningsauthmsg(ReferralEarningsDTO referrEarnings) throws PortalException{
		AuthorizeMessageVO authMessageVO = ReferralEarningsAuth.getAuthorizeObject(referrEarnings);
		AATMARequestsUtil aatmaRequestsUtil =  new AATMARequestsUtil();
		if ( 0 != aatmaRequestsUtil.authorizeMessage(authMessageVO, uautDAO)){
			throw new PortalException(PortalException.UNAUTHORISED_MESSAGE);
		}
		return referrEarnings;
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: to get Payout detail record */
	public List<Payment_detail_inq> checkPayment_detail_inqRecords(PayoutReqDTO req) {
		return 	uautDAO.getPayment_detail_inq(req);
	}
	 /*
     * Author : Nischal
     * DATE:Novemver 2,2016
     * Description: to get a sequence number from session 2 */
	public int getSequenceNum2(String sequence_name) {
		return 	uautDAO.getSequenceNum2(sequence_name);
	}
/*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: update Payout detail record
	public Boolean updatePayment_detail_inqRecords(List<payout_detail_inq_upload> list,PayoutReqDTO req)
	{
		return uautDAO.updatePayment_detail_inqRecords(list,req);
	}*/
	/*
     * Author : Nischal
     * DATE:October 15,2016
     * Description:  get the students records on a particular class and section based on mid*/
	public List<SchoolMasterData> fetchschool_bulkDW(SchoolBulkRaiseDTO req) {
		return uautDAO.getschool_bulkDW(req.getSchool_Standard(),req.getSchool_Section(),req.getInstn_id());
	}
	/*
     * Author : Nischal
     * DATE:October 15,2016
     * Description:  get the students records on a particular criteria*/
	public List<SchoolMasterData> fetchstudent_data(String adm_no,String school_id) {
		return uautDAO.fetchStudentData(adm_no,school_id);
	}
	/*
     * Author : Nischal
     * DATE:October 15,2016
     * Description:  create the csv file using the student data of a partiular
     * clss and std and also add the due date remarks fees and other invoice data
     * given in the request */
	public List<school_bulkCSV> createBulkCsvList(SchoolBulkRaiseDTO req){
		List<SchoolMasterData> result_list = fetchschool_bulkDW(req);
		if (result_list == null || result_list.isEmpty()) {
		   return null;
		}
		logger.info("got list "+ result_list.get(0));
		List<school_bulkCSV> output_list = new ArrayList<school_bulkCSV>();
        Iterator<SchoolMasterData> resultListIterator = result_list.iterator();
        while(resultListIterator.hasNext()){
        	SchoolMasterData fetched_row = resultListIterator.next();
        	school_bulkCSV output_row = new school_bulkCSV();
        	if(fetched_row.getAdmission_No()!=null){
        		output_row.setAdmission_No(fetched_row.getAdmission_No());
        	}
        	if(fetched_row.getName()!=null){
        		output_row.setName(fetched_row.getName());
        	}
        	output_row.setFees_Amt(req.getAmount());
        	output_row.setStandard(fetched_row.getStandard());
        	output_row.setSection(fetched_row.getSection());
        	output_row.setRemarks(req.getRemarks());
        	output_row.setDue_Date(req.getDue_date());
        	output_row.setInvoice_ID("");
        	if(fetched_row.getPrimary_Contact()!=null){
        		if(fetched_row.getPrimary_Contact().equals("Guardian1")){
        		  if(fetched_row.getGuardian1_name()!=null){
        			  output_row.setGuardian_name(fetched_row.getGuardian1_name());
        		  }
        		  if(fetched_row.getGuardian1_Email()!=null){
        			  output_row.setGuardian_Email(fetched_row.getGuardian1_Email());
        		  }
        		  if(fetched_row.getGuardian1_Phone_No()!=null){
        			  output_row.setGuardian_Phone_No(fetched_row.getGuardian1_Phone_No());
        		  }
        		}
        		if(fetched_row.getPrimary_Contact().equals("Guardian2")){
	        		  if(fetched_row.getGuardian2_name()!=null){
	        			  output_row.setGuardian_name(fetched_row.getGuardian2_name());
	        		  }
	        		  if(fetched_row.getGuardian2_Email()!=null){
	        			  output_row.setGuardian_Email(fetched_row.getGuardian2_Email());
	        		  }
	        		  if(fetched_row.getGuardian2_Phone_No()!=null){
	        			  output_row.setGuardian_Phone_No(fetched_row.getGuardian2_Phone_No());
	        		  }
	        	}
        	}
        	if(fetched_row.getYear_of_admission()!=null){
        		output_row.setYear_of_admission(fetched_row.getYear_of_admission());
        	}
        	output_list.add(output_row);
        }
        logger.info("output list "+ output_list.get(0));
        return output_list;
	}

	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: insert or update any record in S1*/
	public Boolean insertOrUpdateRecord(Object obj,String status){
			return uautDAO.insertOrUpdateRecord(obj,status);
	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: insert or update any record in session 2 */
	public Boolean insertOrUpdateRecordInS2(Object obj,String status){
			return uautDAO.insertOrUpdateRecordS2(obj,status);
	}
	 /*
     * Author : Nischal
     * DATE:October 15,2016
     * Description: insert school bulk collect request into db ussing the stduent data fetched
     * from db based on school and class
     * and also add the payment data given before*/
	public void insertSchoolFessRecords(List<school_bulkCSV> result_list,SchoolBulkRaiseDTO req) throws PortalException, JSONException, IOException, java.text.ParseException{
      Iterator<school_bulkCSV> result_iterator= result_list.iterator();
      Boolean status =true;
      Date date = new Date();
      long t = date.getTime();
		java.sql.Date sqldate = new java.sql.Date(t);
      while (result_iterator.hasNext()){
    	  school_bulkCSV SBC_row = result_iterator.next();
    	  School_bulk_Collect to_beupdate_list = new School_bulk_Collect();
    	  to_beupdate_list.setADMISSION_NO(SBC_row.getAdmission_No());
    	  to_beupdate_list.setFEES(Long.parseLong(SBC_row.getFees_Amt()));
    	  to_beupdate_list.setGUARDIAN_EMAIL(SBC_row.getGuardian_Email());
    	  to_beupdate_list.setGUARDIAN_NAME(SBC_row.getGuardian_name());
    	  to_beupdate_list.setGUARDIAN_PHONE_NO(SBC_row.getGuardian_Phone_No());
    	  to_beupdate_list.setNAME(SBC_row.getName());
    	  to_beupdate_list.setREMARKS(SBC_row.getRemarks());
    	  to_beupdate_list.setSECTION(SBC_row.getSection());
    	  to_beupdate_list.setSTANDARD(SBC_row.getStandard());

    	  DateFormat df = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
    	  to_beupdate_list.setDUE_DATE(new java.sql.Date(df.parse(SBC_row.getDue_Date()).getTime()));
			Calendar cal = Calendar.getInstance();
			cal.setTime(to_beupdate_list.getDUE_DATE());
			cal.add(Calendar.DAY_OF_WEEK, 7);
			to_beupdate_list.setEXPIRY_DATE(new  java.sql.Date(cal.getTime().getTime()));
    	    to_beupdate_list.setSTATUS("N");
    	    to_beupdate_list.setCreated_by(req.getInstn_id()+"__"+req.getUser_id());
    	    to_beupdate_list.setCreated_at(sqldate);
    	  Object objec = to_beupdate_list;
    	  insertOrUpdateRecordInS2(objec,"I");
      }

	}

	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: update Payout detail record */
	public FetchSchoolDataDTO fetchSchoolDataFromParamTable(FetchSchoolDataDTO req) throws JSONException, PortalException, SQLException{
			String[] requested_Columns  = req.getColumns_needed().split(Pattern.quote("|"));
			logger.info(requested_Columns);
			JSONObject fetched_values = new JSONObject();
			for(int i=0;i<requested_Columns.length;i++){
				logger.info("fetching_column"+requested_Columns[i]);
				fetched_values.put(requested_Columns[i],uautDAO.fDFSchool_parms(req.getInstn_id(), requested_Columns[i]));
			}
			req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
			req.setValuesInString(fetched_values.toString());
			return req;
	}
	/*
     * Author : Nischal
     * DATE:November 10th,2016
     * Description:fetch List in db for MQP */
	public EasyPayAddDTO ListMQPForms(EasyPayAddDTO req) {
		if(req.getType()==Constants.LIST){
			List<Portal_MQP>result_list = uautDAO.fetchMQPFormsOnID(req.getInstn_id());
			if (result_list == null || result_list.isEmpty()) {
				req.setRespCode(PortalException.getCode(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
				req.setRespMsg(PortalException.getDescription(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
				return req;
			} else {
				 Iterator<Portal_MQP> iterator_resultList=result_list.iterator();
				 ArrayList<EasyPayFormListData> resultSet= new ArrayList<EasyPayFormListData>();
				  while(iterator_resultList.hasNext()){
					  Portal_MQP portal_MQP_row=iterator_resultList.next();
					  EasyPayFormListData EasyPayFormListData_row= new EasyPayFormListData();
					  if(portal_MQP_row.getDescription()!=null){
						  EasyPayFormListData_row.setDescription(portal_MQP_row.getDescription());
					  }
					  if(portal_MQP_row.getMerch_form_id()!=null){
						  EasyPayFormListData_row.setForm_id(portal_MQP_row.getMerch_form_id());
					  }
					  resultSet.add(EasyPayFormListData_row);
				  }
				  req.setForm_list(resultSet);
				  req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
			  	  req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
			}
		}
		return req;
	}
	 /*
     * Author : Nischal
     * DATE:November 8th,2016
     * Description:view create or update data in db for MQP */
	public EasyPayAddDTO insertOrUpdateOrViewMQP(EasyPayAddDTO req) throws SerialException, SQLException, UnsupportedEncodingException, PortalException{
		Boolean status=false;
		if(req.getType()==Constants.VIEW){
			List<Portal_MQP>result_list = uautDAO.fetchMQPDetailsOnID(req.getForm_id(),req.getInstn_id());
			if (result_list == null || result_list.isEmpty()) {
				req.setRespCode(PortalException.getCode(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
				req.setRespMsg(PortalException.getDescription(PortalException.NO_ENTRIES_IN_DB_FOR_ID));
				return req;
			} else {
				if(result_list.size()>1){
					req.setRespCode(PortalException.getCode(PortalException.MORE_ENTRIES_FOR_ID));
					req.setRespMsg(PortalException.getDescription(PortalException.MORE_ENTRIES_FOR_ID));
					return req;
				}else{
					Portal_MQP portal_MQP_row = result_list.get(0);
						  if(portal_MQP_row.getDescription()!=null){
							  req.setDescription(portal_MQP_row.getDescription());
						  }
						  if(portal_MQP_row.getCallback_success()!=null){
							  req.setCallback_success_url(portal_MQP_row.getCallback_success());
						  }
						  if(portal_MQP_row.getCallback_failure()!=null){
							  req.setCallback_failure_url(portal_MQP_row.getCallback_failure());
						  }
						  if(portal_MQP_row.getDisplay_name()!=null){
							  req.setMerch_disp_name(portal_MQP_row.getDisplay_name());
						  }
						  if(portal_MQP_row.getReferer()!=null){
							  req.setReferringDomain(portal_MQP_row.getReferer());
						  }
						  if(portal_MQP_row.getForm_elements()!=null){
							  byte[] bdata;
							  bdata = portal_MQP_row.getForm_elements().getBytes(1, (int) portal_MQP_row.getForm_elements().length());
							  req.setForm_elements(new String(bdata));
						  }
						  status=true;
					  }
				}
		}else{
			Portal_MQP merch_easy_pay= new Portal_MQP();
			merch_easy_pay.setMerchId(req.getInstn_id());
			merch_easy_pay.setOrig_entity(Constants.FONEPAISA);
			merch_easy_pay.setDescription(req.getDescription());
			merch_easy_pay.setCallback_success(req.getCallback_success_url());
			merch_easy_pay.setCallback_failure(req.getCallback_failure_url());
			merch_easy_pay.setReferer(req.getReferringDomain());
			merch_easy_pay.setDisplay_name(req.getMerch_disp_name());
			byte[] byteData = req.getForm_elements().getBytes("UTF-8");
			Blob blobData;
			blobData = new javax.sql.rowset.serial.SerialBlob(byteData);
			merch_easy_pay.setForm_elements(blobData);
			Date date=new Date();
			long t = date.getTime();
			java.sql.Date sqlTimestamp = new java.sql.Date(t);
			if(req.getType()==Constants.CREATE){
				int seq_no=getSequenceNum2(Constants.PORTAL_MQP);
				merch_easy_pay.setMerch_form_id(Luhn.generateLuhnValue(seq_no));
				merch_easy_pay.setCreated_at(sqlTimestamp);
				merch_easy_pay.setCreated_by(req.getInstn_id()+"__"+req.getUser_id());
				logger.info(merch_easy_pay.toString());
				Object merch_easy_pay_obj=merch_easy_pay;
				status = insertOrUpdateRecordInS2(merch_easy_pay_obj,"I");
				req.setForm_id(merch_easy_pay.getMerch_form_id());
			}else if(req.getType()==Constants.UPDATE){
				merch_easy_pay.setMerch_form_id(req.getForm_id());
				merch_easy_pay.setLast_edited_at(sqlTimestamp);
		    	merch_easy_pay.setCreated_by(req.getInstn_id()+"__"+req.getUser_id());
		    	logger.info(merch_easy_pay.toString());
		    	Object merch_easy_pay_obj=merch_easy_pay;
		    	status = insertOrUpdateRecordInS2(merch_easy_pay_obj,"U");
			}else{
				return req;
			}
			if(!status){
		  		req.setRespCode(PortalException.getCode(PortalException.DB_INSERTIION_ERROR));
				req.setRespMsg(PortalException.getDescription(PortalException.DB_INSERTIION_ERROR));
				return req;
		  	}
		}
		if(status){
			req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
	  		req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
	  		PropertyUtil propertyUtil = new PropertyUtil();
    		String portal_url = propertyUtil.getPortalProperty(Constants.PORTAL_URL);
    		req.setFinal_url(portal_url+"fpsecure/"+req.getForm_id());
		  	}
		return req;

	}
	 /*
     * Author : Nischal
     * DATE:November 7,2016
     * Description: Fetch callback URL'S */
	public JSONObject fetchEasyPayCBURLs(String luhn) throws JSONException{
		List<Portal_MQP> resultList = uautDAO.fetchMQPDetails(luhn);
		if (resultList == null || resultList.isEmpty()) {
			return null;
		} else {
			Portal_MQP zeroth = resultList.get(0);

			JSONObject addnl_info_json= new JSONObject();
			addnl_info_json.put("success_url", zeroth.getCallback_success());
			addnl_info_json.put("failure_url", zeroth.getCallback_failure());
			return addnl_info_json;
		}
	}
	 /*
     * Author : Nischal
     * DATE:September 16,2016
     * Description: Fetch detailed transactions in a particular payout */
	public Payout_indiv_detail fetchPayoutInd_details(Payout_indiv_detail req) throws PortalException
	{
		List<Payment_detail_inq> resultList= uautDAO.getindPayoutdetail(req);
		ArrayList<Payout_indvidualdetail_list> resultSet1 = new ArrayList<Payout_indvidualdetail_list>();
		ArrayList<Transaction_detail_list> resultSet2 = new ArrayList<Transaction_detail_list>();
	    if(resultList != null && !resultList.isEmpty()){
		  Iterator<Payment_detail_inq> iterator_resultList=resultList.iterator();
		  while(iterator_resultList.hasNext()){
			  	Transaction_detail_list traansaction_detail_row = new Transaction_detail_list();
			  	Payment_detail_inq Payment_detail_row = iterator_resultList.next();
			  	if((req.getType() != 'T') && (req.getSign() == null || req.getSign() == "" )){
			  		resultSet1.add(formPayoutIndData(Payment_detail_row));
			  	}
			  	else{
			  		if(Payment_detail_row.getCONSUMER_ID() != null){
			  			traansaction_detail_row.setConsumer_id(Payment_detail_row.getCONSUMER_ID());

					  }
			  		if(Payment_detail_row.getNAME() != null){
			  			traansaction_detail_row.setMerchant_name(Payment_detail_row.getNAME());

					  }
			  		if(Payment_detail_row.getSTORE_ID() != null){
			  			traansaction_detail_row.setStore_id(Payment_detail_row.getSTORE_ID());
					  }
			  		if(Payment_detail_row.getPAYMENT_REFERENCE() != null){
						 traansaction_detail_row.setFp_tran_id(Payment_detail_row.getPAYMENT_REFERENCE());
					  }
			  		if(Payment_detail_row.getMERCHANT_ID()!=null){
			  			traansaction_detail_row.setMerchant_id(Payment_detail_row.getMERCHANT_ID());
			  		}
			  		if(Payment_detail_row.getCustomer_ref()!=null){
			  			traansaction_detail_row.setCustomer_ref(Payment_detail_row.getCustomer_ref());
			  		}
			  		if(Payment_detail_row.getINVOICE_ID()!=null){
			  			traansaction_detail_row.setInvoice_id(Payment_detail_row.getINVOICE_ID());
			  		}
			  		if(Payment_detail_row.getNODAL_OR_VIRTUAL()!=null){
			  			traansaction_detail_row.setNodal_or_escrow_acct(Payment_detail_row.getNODAL_OR_VIRTUAL());
			  		}
			  		if(Payment_detail_row.getINVOICE_AMT()!=0){
			  			traansaction_detail_row.setInvoice_amt(Payment_detail_row.getINVOICE_AMT());
					  }
			  		if(Payment_detail_row.getTDR()!=0){
						 traansaction_detail_row.setTDR_amt(Payment_detail_row.getTDR());
					  }
			  		if(Payment_detail_row.getTAX_AMT()!=0){
						 traansaction_detail_row.setTDR_tax_amt(Payment_detail_row.getTAX_AMT());
					  }
			  		if(Payment_detail_row.getTOTAL_FEE_AMT()!=0){
						 traansaction_detail_row.setConvenience_fee(Payment_detail_row.getTOTAL_FEE_AMT());
					  }
			  		if(Payment_detail_row.getPAYMENT_DATE()!=null){
						 traansaction_detail_row.setPayout_date(Payment_detail_row.getPAYOUT_DATE());
					  }
					if(Payment_detail_row.getPAYOUT_DONE_DATE()!=null){
						 traansaction_detail_row.setSettlement_date(Payment_detail_row.getPAYOUT_DONE_DATE());
					  }
					if(Payment_detail_row.getPAYMENT_DATE()!=null){
						 traansaction_detail_row.setInvoice_date(Payment_detail_row.getPAYMENT_DATE());
					  }
					if(Payment_detail_row.getMERCHANT_PAYOUT_AMT() != 0){
						traansaction_detail_row.setPayout_amt(Payment_detail_row.getMERCHANT_PAYOUT_AMT());
					  }
					if(Payment_detail_row.getDR_CR_IND() != null){
						traansaction_detail_row.setDr_or_cr(Payment_detail_row.getDR_CR_IND());
					  }
					if(Payment_detail_row.getDisplay_number() != null){
						traansaction_detail_row.setDispaly_number(Payment_detail_row.getDisplay_number());
					}
					if(Payment_detail_row.getREMARKS() != null){
						traansaction_detail_row.setRemarks(Payment_detail_row.getREMARKS());
					}
					if(Payment_detail_row.getSOF_DTLS() != null){
						String str = Payment_detail_row.getSOF_DTLS();
						String str_arr[] = str.split("|");
						if(req.getToken() != null && req.getToken() != ""){
							traansaction_detail_row.setSource_of_fund(str_arr[0]);
						}
					  }
					resultSet2.add(traansaction_detail_row);
			  	}
			  	req.setTran_list(resultSet1);
			  	req.setTran_detail_list(resultSet2);
			    req.setResponse_code(Constants.SUCCESS_CODE);
			    req.setResponse_message(Constants.SUCCESS_STRING);
	    	}
	   }else{
		   throw new PortalException(PortalException.NO_ENTRIES_FOUND);
	   }
	    return req;
	}

    /*
     * Author : Nischal
     * DATE:January 6,2016
     * Description: TO create a object of Payout_indvidualdetail_list from entity class Payment_detail_inq*/
	public Payout_indvidualdetail_list formPayoutIndData(Payment_detail_inq Payment_detail_row){
		Payout_indvidualdetail_list payout_indvidualdetail_row= new Payout_indvidualdetail_list();
		if(Payment_detail_row.getPAYMENT_REFERENCE()!=null){
			 payout_indvidualdetail_row.setPAYMENT_REFERENCE(Payment_detail_row.getPAYMENT_REFERENCE());
		  }
		if(Payment_detail_row.getCustomer_ref() != null){
			payout_indvidualdetail_row.setCustomer_ref(Payment_detail_row.getCustomer_ref());
		  }
		if(Payment_detail_row.getMERCHANT_ID()!=null){
			 payout_indvidualdetail_row.setMERCHANT_ID(Payment_detail_row.getMERCHANT_ID());
		  }
		if(Payment_detail_row.getNAME()!=null){
			 payout_indvidualdetail_row.setNAME(Payment_detail_row.getNAME());
		  }
		if(Payment_detail_row.getINVOICE_ID()!=null){
			 payout_indvidualdetail_row.setINVOICE_ID(Payment_detail_row.getINVOICE_ID());
		  }
		if(Payment_detail_row.getORIGINAL_REFERENCE()!=null){
			 payout_indvidualdetail_row.setORIGINAL_REFERENCE(Payment_detail_row.getORIGINAL_REFERENCE());
		  }
		if(Payment_detail_row.getADDRESS_TYPE()!=null){
			 payout_indvidualdetail_row.setADDRESS_TYPE(Payment_detail_row.getADDRESS_TYPE());
		  }
		if(Payment_detail_row.getPG_TXN_ID()!=null){
			 payout_indvidualdetail_row.setPG_TXN_ID(Payment_detail_row.getPG_TXN_ID());
		  }
		if(Payment_detail_row.getPG_ID()!=null){
			 payout_indvidualdetail_row.setPG_ID(Payment_detail_row.getPG_ID());
		  }
		if(Payment_detail_row.getPG_PAYMENT_REFERENCE()!=null){
			 payout_indvidualdetail_row.setPG_PAYMENT_REFERENCE(Payment_detail_row.getPG_PAYMENT_REFERENCE());
		  }
		if(Payment_detail_row.getPAYOUT_DATE()!=null){
			 payout_indvidualdetail_row.setPAYOUT_DATE(Payment_detail_row.getPAYOUT_DATE());
		  }
		if(Payment_detail_row.getSOF_DTLS()!=null){
			 payout_indvidualdetail_row.setSOF_DTLS(Payment_detail_row.getSOF_DTLS());
		  }
		if(Payment_detail_row.getCONSUMER_ID()!=null){
			 payout_indvidualdetail_row.setCONSUMER_ID(Payment_detail_row.getCONSUMER_ID());
		  }
		if(Payment_detail_row.getREMARKS()!=null){
			 payout_indvidualdetail_row.setREMARKS(Payment_detail_row.getREMARKS());
		  }
		if(Payment_detail_row.getESCROW_BANK_ACCT()!=null){
			 payout_indvidualdetail_row.setESCROW_BANK_ACCT(Payment_detail_row.getESCROW_BANK_ACCT());
		  }
		if(Payment_detail_row.getPAYOUT_REFERENCE()!=null){
			 payout_indvidualdetail_row.setPAYOUT_REFERENCE(Payment_detail_row.getPAYOUT_REFERENCE());
		  }
		if(Payment_detail_row.getSTORE_ID()!=null){
			 payout_indvidualdetail_row.setSTORE_ID(Payment_detail_row.getSTORE_ID());
		  }
		if(Payment_detail_row.getCREATED_BY()!=null){
			 payout_indvidualdetail_row.setCREATED_BY(Payment_detail_row.getCREATED_BY());
		  }
		if(Payment_detail_row.getCREATED_AT()!=null){
			 payout_indvidualdetail_row.setCREATED_AT(Payment_detail_row.getCREATED_AT());
		  }
		if(Payment_detail_row.getLAST_EDITED_BY()!=null){
			 payout_indvidualdetail_row.setLAST_EDITED_BY(Payment_detail_row.getLAST_EDITED_BY());
		  }
		if(Payment_detail_row.getLAST_EDITED_AT()!=null){
			 payout_indvidualdetail_row.setLAST_EDITED_AT(Payment_detail_row.getLAST_EDITED_AT());
		  }
		if(Payment_detail_row.getDR_CR_IND()!=null){
			 payout_indvidualdetail_row.setDR_CR_IND(Payment_detail_row.getDR_CR_IND());
		  }
		if(Payment_detail_row.getTRANSACTION_STATUS()!=null){
			 payout_indvidualdetail_row.setTRANSACTION_STATUS(Payment_detail_row.getTRANSACTION_STATUS());
		  }
		if(Payment_detail_row.getNODAL_OR_VIRTUAL()!=null){
			 payout_indvidualdetail_row.setNODAL_OR_VIRTUAL(Payment_detail_row.getNODAL_OR_VIRTUAL());
		  }
		if(Payment_detail_row.getPAYOUT_FLG()!=null){
			 payout_indvidualdetail_row.setPAYOUT_FLG(Payment_detail_row.getPAYOUT_FLG());
		  }
		if(Payment_detail_row.getINVOICE_AMT()!=0){
			 payout_indvidualdetail_row.setINVOICE_AMT(Payment_detail_row.getINVOICE_AMT());
		  }
		if(Payment_detail_row.getTDR()!=0){
			 payout_indvidualdetail_row.setTDR(Payment_detail_row.getTDR());
		  }
		if(Payment_detail_row.getTAX_AMT()!=0){
			 payout_indvidualdetail_row.setTAX_AMT(Payment_detail_row.getTAX_AMT());
		  }
		if(Payment_detail_row.getTOTAL_FEE_AMT()!=0){
			 payout_indvidualdetail_row.setTOTAL_FEE_AMT(Payment_detail_row.getTOTAL_FEE_AMT());
		  }
		if(Payment_detail_row.getMERCHANT_PAYOUT_AMT()!=0){
			 payout_indvidualdetail_row.setMERCHANT_PAYOUT_AMT(Payment_detail_row.getMERCHANT_PAYOUT_AMT());
		  }
		if(Payment_detail_row.getSOF_COUNT()!=0){
			 payout_indvidualdetail_row.setSOF_COUNT(Payment_detail_row.getSOF_COUNT());
		  }
		if(Payment_detail_row.getPAYMENT_DATE()!=null){
			 payout_indvidualdetail_row.setPAYMENT_DATE(Payment_detail_row.getPAYMENT_DATE());
		  }
		if(Payment_detail_row.getPAYOUT_DONE_DATE()!=null){
			 payout_indvidualdetail_row.setPAYOUT_DONE_DATE(Payment_detail_row.getPAYOUT_DONE_DATE());
		  }
		if(Payment_detail_row.getCALC_SRC()!=null){
			 payout_indvidualdetail_row.setCALC_SRC(Payment_detail_row.getCALC_SRC());
		  }
		
		return payout_indvidualdetail_row;

	}
	@SuppressWarnings("unchecked")
    public void sendDeviceDetailsDump(deviceDumpDetailsDTO deviceDetailsDump) throws PortalException{
	    org.json.simple.JSONObject data = new org.json.simple.JSONObject();
	    data.put("body_font", deviceDetailsDump.getBody_font());
	    data.put("media_query",deviceDetailsDump.getMedia_query());
	    data.put("mydevic_io", deviceDetailsDump.getMydevice_io());
        org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
        dataArr.add(data);
        NotifierDTO notifier = new NotifierDTO();
        notifier.setId("DEVICE_DETAILS_DUMP");
        NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
        coordinate.setType("E");
        coordinate.setId_1("sumit@pratishthanventures.com");
        notifier.addCoordinate(coordinate.toObj());
        notifier.setData(dataArr.toJSONString());
        JSONArray notify = new JSONArray();
        notify.add("notify");
        notify.add(notifier.toObj());
        System.out.println(notify.toJSONString());
        JSONArray jsonarr_returned=SendToNotificationServer(notify.toJSONString());
        org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
        //String respCode = (String)json_data_ret.get("resp_code");
	}
	@SuppressWarnings("unchecked")
    public int fetchAndNotifyMerchantPayoutDetails(MerchantPayoutNotifDTO merchantPayoutNotif) throws PortalException, JSONException{

	    List<EXT_PAYMENT_INFO_FILE> epifDetails = uautDAO.fetchEPIFDetails(merchantPayoutNotif.getFrom_date(),merchantPayoutNotif.getTo_date());

	    int notificationCount = 0;
	    if (!(epifDetails == null || epifDetails.isEmpty())) {
            Iterator<EXT_PAYMENT_INFO_FILE> itr = epifDetails.iterator();
            logger.debug("got epif records.going to iterate and notify");
            while(itr.hasNext()){
                EXT_PAYMENT_INFO_FILE epifRecord = itr.next();
                String urn = epifRecord.getUrn();
                String instn_id = epifRecord.getInstn_id();
                String amount = Double.toString(epifRecord.getAmt());
                String adj_amount = Double.toString(epifRecord.getAdj_amt());
                String net_amount = "";
                if(epifRecord.getAdj_amt_dr_cr_ind()==Constants.CR_IND){
                	adj_amount = "+"+adj_amount;
                	net_amount = Double.toString(epifRecord.getAmt()+epifRecord.getAdj_amt());
                }else{
                	adj_amount = "-"+adj_amount;
                	net_amount = Double.toString(epifRecord.getAmt()-epifRecord.getAdj_amt());
                }
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/YYYY");
                String date = sdf.format(epifRecord.getPayout_for_date());

                logger.debug("going to fetch payout count for urn");
                String paymentCount = uautDAO.fetchPayoutCountFromPMET(urn);
                logger.debug("going to fetch merchant details for payout id");
                Merchant_Master_Table memtDet = uautDAO.fetchMerchantDetail(instn_id);

                String merchant_name = memtDet.getName();
                String merchant_email = memtDet.getBusiness_contact_email();
                /*
                 * send notification via email
                 */
                logger.debug("going to send payout notification");
                org.json.simple.JSONObject data = new org.json.simple.JSONObject();
                data.put("amount", amount);
                data.put("adj_amount", adj_amount);
                data.put("net_amount", net_amount);
                data.put("count", paymentCount);
                data.put("merchant_name", merchant_name);
                data.put("date", date);
                org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
                dataArr.add(data);
                NotifierDTO notifier = new NotifierDTO();
                notifier.setId("MERCH_PAYOUT");
                NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
                coordinate.setType("E");
                coordinate.setId_1(merchant_email);
                notifier.addCoordinate(coordinate.toObj());
                notifier.setData(dataArr.toJSONString());
                JSONArray notify = new JSONArray();
                notify.add("notify");
                notify.add(notifier.toObj());
                JSONArray jsonarr_returned=SendToNotificationServer(notify.toJSONString());
                org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
                String respCode = (String)json_data_ret.get("resp_code");
                if(respCode.equals("0000")){
                    notificationCount += 1;
                }else{
                    logger.info("notification failed for epif urn "+urn);
                }
                logger.debug("payout notification send for "+notificationCount);
            }
        }
	    return notificationCount;
	}
    @SuppressWarnings("unchecked")
    public String sendDownloadAppSMS(String mobileNo,String ref_url) throws PortalException, JSONException{
	       //TODO: Move the URL to  properties and  Secret key to database
	        String url = Constants.SMS_URL;
	        url = url+Constants.SMS_CONSTANT;
	        url = url+"&dest="+mobileNo;
            PropertyUtil propertyUtil = new PropertyUtil();
	        try {
                String SMS = propertyUtil.getDownloadSMS(ref_url);
                if(ref_url.equalsIgnoreCase("")){
    				url = url+"&msg="+URLEncoder.encode(SMS,"UTF-8");
                }
                else{
                    SMS = SMS+" "+ref_url;
                    url = url+"&msg="+URLEncoder.encode(SMS,"UTF-8");
                }
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        HttpClient client = HttpClientBuilder.create().build();
	        HttpGet request11 = new HttpGet(url);
	        HttpResponse response;
	        try {
	                response = client.execute(request11);
	                BufferedReader rd = new BufferedReader(
	                new InputStreamReader(response.getEntity().getContent()));
	                StringBuffer result = new StringBuffer();
	                String line = "";
	                while ((line = rd.readLine()) != null) {
	                    result.append(line);
	                }
	                logger.info("Response string  :"+result);
	                String resultString = result.toString();
	                if(!checkForCharacters(resultString)){
	                    /* send an email to the operations */
	                    String fpEmail = propertyUtil.getPortalProperty(Constants.MISSED_CALL_EMAIL);
	                    org.json.simple.JSONObject data = new org.json.simple.JSONObject();
	                    data.put("mobile", mobileNo);
	                    JSONArray dataArr = new JSONArray();
	                    dataArr.add(data);
	                    NotifierDTO notifier = new NotifierDTO();
	                    notifier.setId("SEND_OPERATIONS_MOBILE");
	                    NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
	                    coordinate.setType("E");
	                    coordinate.setId_1(fpEmail);
	                    notifier.addCoordinate(coordinate.toObj());
	                    notifier.setData(dataArr.toJSONString());

	                    JSONArray notify = new JSONArray();
	                    notify.add("notify");
	                    notify.add(notifier.toObj());
	                    JSONArray jsonarr_returned=SendToNotificationServer(notify.toJSONString());
	                    org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
	                    String respCode = (String)json_data_ret.get("resp_code");
	                    if(respCode.equals("0000")){
	                        return "success";
	                    }else{
	                        return "failed";
	                    }
	                }
	                else{
	                    return "failed";
	                }
	            }catch(IOException e1){
	                e1.printStackTrace();
	                throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
	        }
	   }

   public void verifyGoogleCaptcha(String Captcha_response) throws PortalException{
	   //TODO: Move the URL to  properties and  Secret key to database
		PropertyUtil propertyUtil = new PropertyUtil();
		JSONObject reCaptcha_props = propertyUtil.getGoogleCaptchProps();
	    String url;
		try {
			url = reCaptcha_props.getString("captcha_website")+"?secret="+reCaptcha_props.getString("captcha_srever_key")+"&response="+Captcha_response;
			HttpClient client = HttpClientBuilder.create().build();
			HttpGet request11 = new HttpGet(url);
	      	HttpResponse response;
				response = client.execute(request11);
				BufferedReader rd = new BufferedReader(
				new InputStreamReader(response.getEntity().getContent()));
				StringBuffer result = new StringBuffer();
				String line = "";
				while ((line = rd.readLine()) != null) {
					result.append(line);
				}
				logger.info("Response string  :"+result);
				JSONParser parser = new JSONParser();
				org.json.simple.JSONObject result_json=(org.json.simple.JSONObject) parser.parse(result.toString());

				if(result_json.get("success").toString()=="true"){
					logger.info("google captcha validation successful");
				}else{
					logger.debug("reason for captcha failure"+result_json.get("error-codes"));
					throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
				}
				/*org.json.simple.JSONObject result_json;
				result_json = (org.json.simple.JSONObject) parser.parse(result.toString());

				if(result_json.get("success").toString()=="true"){
					logger.info("google captcha validation successful");
				}else{
					logger.debug("reason for captcha failure"+result_json.get("error-codes"));
					throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
				} */
			}catch(IOException e1){
				e1.printStackTrace();
				throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
			} catch (ParseException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
			} catch (JSONException e) {
				e.printStackTrace();
				throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
			}
   }
   public static JSONArray SendToNotificationServer(String JSON_str) throws PortalException{
	   //TODO: Move the URL to  properties and  Secret key to database
		PropertyUtil propertyUtil = new PropertyUtil();
		String Notif_url = propertyUtil.getPortalProperty(Constants.NOTIFICATION_URL);
		final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
        final RequestBuilder reqBuilder = RequestBuilder.post();
        final RequestConfig.Builder rcBuilder = RequestConfig.custom();
        try {
        	URL url = new URL(Notif_url);
        	reqBuilder.setUri(url.toURI());
        	HttpClientContext hccContext = HttpClientContext.create();
        	HttpEntity entity = new StringEntity(JSON_str,ContentType.APPLICATION_JSON.withCharset(Charset.forName(Constants.UTF8)));
        	reqBuilder.setEntity(entity);
        	// Execute:
        	RequestConfig rc = rcBuilder.build();
        	reqBuilder.setConfig(rc);
        	HttpClient hc = hcBuilder.build();
        	HttpUriRequest req = reqBuilder.build();
        	HttpResponse response = hc.execute(req, hccContext);
        	if (response.getStatusLine().toString().contains("OK") != true) {
        		throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
        	}
        	HttpEntity body = response.getEntity();
        	InputStream is = body.getContent();
        	BufferedReader br = new BufferedReader(new InputStreamReader(is,Charset.forName(Constants.UTF8)));
        	String line;
        	StringBuilder sb = new StringBuilder();
        	while ((line = br.readLine()) != null) {
        			sb.append(line);
        	}
        	logger.debug("Response "+sb.toString() );
        	JSONArray responseArray=null;
        	try {
        		responseArray = CommonUtil.readJsonArrayString(sb.toString());
        	}
        	catch (ParseException p){
        		p.printStackTrace();
        		throw new PortalException(PortalException.INVALID_RESPONSE);
        	}
        	return responseArray;
        }
        catch( URISyntaxException e){
        	e.printStackTrace();
        	throw new PortalException(PortalException.INVALID_URL_CONFIGURATION);
        }
        catch(ClientProtocolException e){
        	e.printStackTrace();
        	throw new PortalException(PortalException.INVALID_URL_CONFIGURATION);
        }
        catch (IOException e) {
        	e.printStackTrace();
        	throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
        }
	}

   public ReferralMerchantAppDTO validateRefMerchantAppMobile(ReferralMerchantAppDTO refMerchant) throws PortalException{
       if(refMerchant.getMobile_no().length()>TypeConstants.MOBILE_NO_LENGTH){
           if (refMerchant.getMobile_no().contains("+91")){
               refMerchant.setMobile_no(refMerchant.getMobile_no().substring(2));
           }else{
               throw new PortalException(PortalException.MOBILENUMBER_INVALID);
           }
           if(refMerchant.getMobile_no().length()>TypeConstants.MOBILE_NO_LENGTH){
               throw new PortalException(PortalException.MOBILENUMBER_INVALID);
           }
        }
        if(checkForCharacters(refMerchant.getMobile_no())){
            throw new PortalException(PortalException.MOBILENUMBER_INVALID);
        }
       return refMerchant;
   }

   public downloadAppDTO validateDownloadApp(downloadAppDTO downloadApp) throws PortalException{

       if(downloadApp.getMobileNo().length()>TypeConstants.MOBILE_NO_LENGTH){
           if (downloadApp.getMobileNo().contains("+91")){
               downloadApp.setMobileNo(downloadApp.getMobileNo().substring(2));
           }else{
               throw new PortalException(PortalException.MOBILENUMBER_INVALID);
           }
           if(downloadApp.getMobileNo().length()>TypeConstants.MOBILE_NO_LENGTH){
               throw new PortalException(PortalException.MOBILENUMBER_INVALID);
           }
        }
        if(checkForCharacters(downloadApp.getMobileNo())){
            throw new PortalException(PortalException.MOBILENUMBER_INVALID);
        }
        if(downloadApp.getgCaptcha()==null||downloadApp.getgCaptcha().trim().isEmpty()){
            throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
       }
        return downloadApp;
   }

   public LeadsMerchantDTO validateLeadsMerchmsg(LeadsMerchantDTO leadsData,String service) throws PortalException{

	   if(service.equals("addMerchantLeads")){
		   if((leadsData.getcontact_person_name()==null)||(leadsData.getsrc_type()==null)||(leadsData.getmobile_number()==null)||(leadsData.getlocation()==null)||(leadsData.getname_of_business()==null)){
			   throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		   }
		   if((leadsData.getcontact_person_name().trim().isEmpty())||(leadsData.getsrc_type().trim().isEmpty())||(leadsData.getmobile_number().trim().isEmpty())||(leadsData.getlocation().trim().isEmpty())||(leadsData.getname_of_business().trim().isEmpty())){
			   throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		   }
		   if(leadsData.getcontact_person_name().length()>TypeConstants.CONTACT_PERSONNAME_LENGTH){
			   throw new PortalException(PortalException.CONTACT_PERSONNAME_INVALID);
		   }
		   if(checkForIllegalChar(leadsData.getcontact_person_name().toString())){
			   throw new PortalException(PortalException.CONTACT_PERSONNAME_INVALID);
		   }
		   if(leadsData.getsrc_type().length()>TypeConstants.SRCTYPE_LENGTH){
			   throw new PortalException(PortalException.SRCTYPE_INVALID);
		   }
		   if(leadsData.getmobile_number().length()>TypeConstants.MOBILE_NO_LENGTH){
			  if (leadsData.getmobile_number().contains("+91")){
				  leadsData.setmobile_number(leadsData.getmobile_number().substring(3));
			  }else{
				  throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			  }
			  if(leadsData.getmobile_number().length()>TypeConstants.MOBILE_NO_LENGTH){
				  throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			  }
		   }
		   if(checkForCharacters(leadsData.getmobile_number())){
			   throw new PortalException(PortalException.MOBILENUMBER_INVALID);
		   }
		   if(leadsData.getlocation().length()>TypeConstants.LOCATION_LENGTH){
			   throw new PortalException(PortalException.LOCATION_INVALID);
		   }
		   if(checkForIllegalChar(leadsData.getlocation())){
			   throw new PortalException(PortalException.LOCATION_INVALID);
		   }

		   if(leadsData.getname_of_business().length()>TypeConstants.NAME_OF_BUSINESS_LENGTH){
			   throw new PortalException(PortalException.NAME_OF_BUSINESS_INVALID);
		   }
		   if(checkForIllegalChar(leadsData.getname_of_business())){
			   throw new PortalException(PortalException.NAME_OF_BUSINESS_INVALID);
		   }
		   if(leadsData.getgoogle_captcha_response()==null||leadsData.getgoogle_captcha_response().trim().isEmpty()){
				throw new PortalException(PortalException.CAPTCHA_NOT_VERIFIED);
		   }
		   leadsData.setdeviceId("");
		   leadsData.setdeviceType("");
		   leadsData.setuser_referred("");
		   leadsData.setuserId("");
		   leadsData.settoken("");
		   leadsData.setmsgHash("");
		   leadsData.setinstnId("");
	   }else if(service.equals("referMerchant")){
		   if((leadsData.getcontact_person_name()==null)||(leadsData.getsrc_type()==null)||(leadsData.getmobile_number()==null)||(leadsData.getlocation()==null)||(leadsData.getname_of_business()==null)){
			   throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		   }
		   if((leadsData.getcontact_person_name().trim().isEmpty())||(leadsData.getsrc_type().trim().isEmpty())||(leadsData.getmobile_number().trim().isEmpty())||(leadsData.getlocation().trim().isEmpty())||(leadsData.getname_of_business().trim().isEmpty())){
			   throw new PortalException(PortalException.MANDATORY_FIELDS_NOT_ENTERED);
		   }
		   if(leadsData.getcontact_person_name().length()>TypeConstants.CONTACT_PERSONNAME_LENGTH){
			   throw new PortalException(PortalException.CONTACT_PERSONNAME_INVALID);
		   }
		   if(checkForIllegalChar(leadsData.getcontact_person_name().toString())){
			   throw new PortalException(PortalException.CONTACT_PERSONNAME_INVALID);
		   }
		   if(leadsData.getsrc_type().length()>TypeConstants.SRCTYPE_LENGTH){
			   throw new PortalException(PortalException.SRCTYPE_INVALID);
		   }
		   if(leadsData.getmobile_number().length()>TypeConstants.MOBILE_NO_LENGTH){
			  if (leadsData.getmobile_number().contains("+91")){
				  leadsData.setmobile_number(leadsData.getmobile_number().substring(2));
			  }else{
				  throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			  }
			  if(leadsData.getmobile_number().length()>TypeConstants.MOBILE_NO_LENGTH){
				  throw new PortalException(PortalException.MOBILENUMBER_INVALID);
			  }
		   }
		   if(checkForCharacters(leadsData.getmobile_number())){
			   throw new PortalException(PortalException.MOBILENUMBER_INVALID);
		   }
		   if(leadsData.getlocation().length()>TypeConstants.LOCATION_LENGTH){
			   logger.error("raisaing error in length");
			   throw new PortalException(PortalException.LOCATION_INVALID);
		   }
		   if(checkForIllegalChar(leadsData.getlocation())){
			   logger.error("raisaing error in characters");
			   throw new PortalException(PortalException.LOCATION_INVALID);
		   }
		   if(leadsData.getname_of_business().length()>TypeConstants.NAME_OF_BUSINESS_LENGTH){
			   throw new PortalException(PortalException.NAME_OF_BUSINESS_INVALID);
		   }
		   if(checkForIllegalChar(leadsData.getname_of_business())){
			   throw new PortalException(PortalException.NAME_OF_BUSINESS_INVALID);
		   }
		   if (leadsData.gettoken() == null){
				leadsData.settoken("");
			}
			if (leadsData.gettoken().length() > TypeConstants.TOKEN_LENGTH){
				throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
			}
			if (leadsData.getmsgHash() == null || leadsData.getmsgHash().trim().isEmpty()){
				throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
			}
			if (leadsData.getmsgHash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
				throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
			}
			if (leadsData.getinstnId() == null || leadsData.getinstnId().trim().isEmpty()){
				throw new PortalException(PortalException.INSTN_ID_MANDATORY);
			}
			if (leadsData.getinstnId().length()>TypeConstants.INSTITUTION_LENGTH){
				throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
			}
			if (leadsData.getuserId() == null ){
				leadsData.setuserId("");
			}
			if (leadsData.getuserId().length()>TypeConstants.USER_ID_LENGTH){
				throw new PortalException(PortalException.USER_ID_INVALID);
			}
			if (leadsData.getdeviceType() == null ){
				leadsData.setdeviceType("");
			}
			if (leadsData.getdeviceType().length()>TypeConstants.DEVICE_TYPE_LENGTH){
				throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
			}
			if (leadsData.getdeviceId() == null ){
				leadsData.setdeviceId("");
			}
			if (leadsData.getdeviceId().length()>TypeConstants.DEVICE_ID_LENGTH){
				throw new PortalException(PortalException.DEVICE_ID_INVALID);
			}
	   }
	return leadsData;
	 }
  public ReferralEarningsDTO validateReferralEarninsgmsg(ReferralEarningsDTO referralEarning) throws PortalException{
	  if (referralEarning.getToken() == null){
			referralEarning.setToken("");
		}
		if (referralEarning.getToken().length() > TypeConstants.TOKEN_LENGTH){
			throw new PortalException(PortalException.TOKEN_LENGTH_INVALID);
		}
		if (referralEarning.getMsgHash() == null || referralEarning.getMsgHash().trim().isEmpty()){
			throw new PortalException(PortalException.MESSAGE_HASH_MANDATORY);
		}
		if (referralEarning.getMsgHash().length()>TypeConstants.MESSAGE_HASH_LENGTH){
			throw new PortalException(PortalException.MESSAGE_HASH_INVALID);
		}
		if (referralEarning.getInstnId() == null || referralEarning.getInstnId().trim().isEmpty()){
			throw new PortalException(PortalException.INSTN_ID_MANDATORY);
		}
		if (referralEarning.getInstnId().length()>TypeConstants.INSTITUTION_LENGTH){
			throw new PortalException(PortalException.INSTITUTION_ID_INVALID);
		}
		if (referralEarning.getUserId() == null ){
			referralEarning.setUserId("");
		}
		if (referralEarning.getUserId().length()>TypeConstants.USER_ID_LENGTH){
			throw new PortalException(PortalException.USER_ID_INVALID);
		}
		if (referralEarning.getDeviceType() == null ){
			referralEarning.setDeviceType("");
		}
		if (referralEarning.getDeviceType().length()>TypeConstants.DEVICE_TYPE_LENGTH){
			throw new PortalException(PortalException.DEVICE_TYPE_INVALID);
		}
		if (referralEarning.getDeviceId() == null ){
			referralEarning.setDeviceId("");
		}
		if (referralEarning.getDeviceId().length()>TypeConstants.DEVICE_ID_LENGTH){
			throw new PortalException(PortalException.DEVICE_ID_INVALID);
		}
	  return referralEarning;
  }

  public boolean checkForIllegalChar(String str){
	  Pattern p = Pattern.compile("[^a-z ]", Pattern.CASE_INSENSITIVE);
	  Matcher m = p.matcher(str.trim());
	  return m.find();

    }
    public boolean checkForCharacters(String str){
        Pattern p = Pattern.compile("[^0-9]", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(str);
        return m.find();
    }
    @SuppressWarnings("unchecked")
    public void sendHelpNotification(String type, org.json.simple.JSONObject userData, org.json.simple.JSONArray tranData){
        org.json.simple.JSONArray notifArr = new org.json.simple.JSONArray();
        org.json.simple.JSONObject notifObj = new org.json.simple.JSONObject();
        org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
        org.json.simple.JSONObject dataObj  = new org.json.simple.JSONObject();
        org.json.simple.JSONArray coordinateArr = new org.json.simple.JSONArray();
        org.json.simple.JSONObject coordinateObj  = new org.json.simple.JSONObject();

        try {
            PropertyUtil propertyUtil = new PropertyUtil();
            String opr_email = propertyUtil.getProperyValue(Constants.MISSED_CALL_EMAIL);
            CommonUtil.addValueToJsonObject(coordinateObj, "type", "E");
            CommonUtil.addValueToJsonObject(coordinateObj, "id_1", opr_email);
            coordinateArr.add(coordinateObj);

            if(type.equalsIgnoreCase(Constants.HELP_TYPE_CONSUMER)){
                CommonUtil.addValueToJsonObject(dataObj, "consumerMobNo", CommonUtil.getValueFromJSONObject(userData, Constants.MOBILE_NO));
                CommonUtil.addValueToJsonObject(notifObj, "id", Constants.HELP_TYPE_CONSUMER_TEMPLATE);
            }
            else{
                CommonUtil.addValueToJsonObject(dataObj, "storeMobNo", CommonUtil.getValueFromJSONObject(userData, Constants.MOBILE_NO));
                CommonUtil.addValueToJsonObject(dataObj, "storeName", CommonUtil.getValueFromJSONObject(userData, Constants.STORE_NAME));
                CommonUtil.addValueToJsonObject(dataObj, "storeId", CommonUtil.getValueFromJSONObject(userData, Constants.STORE_ID));
                CommonUtil.addValueToJsonObject(dataObj, "merchantId", CommonUtil.getValueFromJSONObject(userData, Constants.MERCHANT_ID));
                CommonUtil.addValueToJsonObject(notifObj, "id", Constants.HELP_TYPE_MERCHANT_TEMPLATE);
            }
            if(tranData == null){
                for(int i=0; i<5;i++){
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount","");
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount_indicator","");
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_date_time","");
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_store_name","");
                }
            }
            else{
                for(int i=0; i<tranData.size();i++){
                    Payment_Merchant_Table storeTran = (Payment_Merchant_Table) tranData.get(i);
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount", storeTran.getAmount());
                    if(type.equalsIgnoreCase(Constants.HELP_TYPE_CONSUMER)){
                        if((storeTran.getAmount_ind()).equalsIgnoreCase("C")){
                            CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount_indicator", "Success");
                        }else if((storeTran.getAmount_ind()).equalsIgnoreCase("D")){
                            CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount_indicator", "Reversed");
                        }
                    }else{
                        if((storeTran.getAmount_ind()).equalsIgnoreCase("C")){
                            CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount_indicator", "Success");
                        }else if((storeTran.getAmount_ind()).equalsIgnoreCase("D")){
                            CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_amount_indicator", "Reversed");
                        }
                    }
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_payment_ref", storeTran.getPayment_ref());
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_created_date", storeTran.getCreated_at());
                    CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_invoice_no", storeTran.getInvoice_id());

                    if(storeTran.getStore_id() == null){
                        CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_store_name", storeTran.getInstn_id());
                    }else{
                        Merchant_Store_Table tempDet = uautDAO.fetchStoreDetail(Constants.STORE_ID,storeTran.getStore_id());
                        CommonUtil.addValueToJsonObject(dataObj, "tran"+i+"_store_name", tempDet.getStore_name());
                    }
                }
            }
            dataArr.add(dataObj);

            CommonUtil.addValueToJsonObject(notifObj, "channels", "");
            CommonUtil.addValueToJsonObject(notifObj, "data", dataArr.toJSONString());
            notifObj.put("coordinates", coordinateArr);
        } catch (ParseException e) {
            e.printStackTrace();
        } catch (PortalException e) {
            e.printStackTrace();
        }
        notifArr.add("notify");
        notifArr.add(notifObj);

        PropertyUtil propertyUtil = new PropertyUtil();
        String url = null;
        try {
            url = propertyUtil.getProperyValue(Constants.NOTIFICATION_URL);
            logger.info("notif array:"+notifArr.toJSONString());
            sendHttpRequest(notifArr.toJSONString(),url);
        } catch (PortalException e) {
            e.printStackTrace();
        }
    }

    private JSONArray sendHttpRequest(String messageString, String sendUrl) throws PortalException {

        final HttpClientBuilder hcBuilder = HttpClientBuilder.create();
        final RequestBuilder reqBuilder = RequestBuilder.post();
        final RequestConfig.Builder rcBuilder = RequestConfig.custom();
        String configUrl = sendUrl;
        try {
            URL url = new URL(configUrl);
            reqBuilder.setUri(url.toURI());
            HttpClientContext hccContext = HttpClientContext.create();
            HttpEntity entity = new StringEntity(messageString,ContentType.APPLICATION_JSON.withCharset(Charset.forName(Constants.UTF8)));
            reqBuilder.setEntity(entity);
            // Execute:
            RequestConfig rc = rcBuilder.build();
            reqBuilder.setConfig(rc);
            HttpClient hc = hcBuilder.build();
            HttpUriRequest req = reqBuilder.build();
            HttpResponse response = hc.execute(req, hccContext);
            if (response.getStatusLine().toString().contains("OK") != true) {
                throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
            }

            HttpEntity body = response.getEntity();
            InputStream is = body.getContent();
            BufferedReader br = new BufferedReader(new InputStreamReader(is,Charset.forName(Constants.UTF8)));
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = br.readLine()) != null) {
                    sb.append(line);
            }
            logger.info("Response "+sb.toString() );
            JSONArray responseArray=null;
            try {
                responseArray = CommonUtil.readJsonArrayString(sb.toString());
            }
            catch (ParseException p){
                p.printStackTrace();
                throw new PortalException(PortalException.INVALID_RESPONSE);
            }
            return responseArray;
        }
        catch( URISyntaxException e){
            e.printStackTrace();
            throw new PortalException(PortalException.INVALID_URL_CONFIGURATION);
        }
        catch(ClientProtocolException e){
            e.printStackTrace();
            throw new PortalException(PortalException.INVALID_URL_CONFIGURATION);
        }
        catch (IOException e) {
            e.printStackTrace();
            throw new PortalException(PortalException.UNABLE_TO_REQUEST_AATMA_SERVER);
        }
    }

	public PaymentInquiryDTO resendMessage(PaymentInquiryDTO responseMsg) {
		// TODO Auto-generated method stub
		try{
			JSONParser parser = new JSONParser();
			JSONArray data_json = (JSONArray) parser.parse(responseMsg.getResendMessageData());
			responseMsg.setResendMessageData("");
			org.json.simple.JSONObject dataJSON = (org.json.simple.JSONObject) data_json.get(1);
			NotifierDTO notifier = new NotifierDTO();
			notifier.setData(data_json.toJSONString());
			notifier.setId("REQUEST_AUTH_PAYER");
			NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
			NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
		    coordinate1.setType("E");
            coordinate2.setType("M");
            if(responseMsg.getEmailId()!=null)
			{
				coordinate1.setId_1(responseMsg.getEmailId());
			}
            else if(responseMsg.getMobileNo()!=null){
				coordinate2.setId_1(responseMsg.getMobileNo());
        	}
            else if(dataJSON.containsKey("payer_list")){
	            JSONArray payerjson= (JSONArray) dataJSON.get("payer_list");
				org.json.simple.JSONObject firstpayer = (org.json.simple.JSONObject) payerjson.get(0);
				if(((String) firstpayer.get("email")) != null || ((String) firstpayer.get("mobile_no")) != null ){
					//Both field cannot be empty
						logger.info("Notification coordinate fetched from backend");
						coordinate1.setId_1((String) firstpayer.get("email"));
		            	coordinate2.setId_1((String) firstpayer.get("mobile_no"));
				}
			}else{
				throw new PortalException(PortalException.CHANNEL_NOT_FOUND);
			}
	            notifier.addCoordinate(coordinate1.toObj());
	            notifier.addCoordinate(coordinate2.toObj());
	            JSONArray notify = new JSONArray();
	            notify.add("notify");
	            notify.add(notifier.toObj());
	            try{
		            org.json.simple.JSONArray jsonarr_returned=(org.json.simple.JSONArray)SendToNotificationServer(notify.toJSONString());
		            org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
		            responseMsg.setRespCode((String)json_data_ret.get("resp_code"));
		            responseMsg.setRespMsg("Message Sent Successfully.");
	            }catch(Exception e){
	            	responseMsg.setRespCode("9999");
	            	throw new PortalException("Message Has Not Been Sent Successfully.");
	            }
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
public void storeInFileSystem(HttpServletRequest request , MerchantLoggerDTO bulk) throws PortalException, IOException, JSONException  {
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		MultipartFile multipartFile = multipartRequest.getFile("file");
		Timestamp ts = new Timestamp(new java.util.Date().getTime());
		String errFileUploadLocation=this.getErrLoggerFileLoc();
		logger.info("Prefix:"+errFileUploadLocation+":");
		bulk.setUploadTime(ts);
		bulk.setFileName(multipartFile.getOriginalFilename());
		String specUploadLoc = errFileUploadLocation + bulk.getMerchId() + "/";
		logger.info("__file upload location : " + specUploadLoc);
		File file = new File(specUploadLoc);
		if(!file.exists()){
			logger.info("Directory does not exists");
			file.mkdirs();
			}
		bulk.setFileLoc(specUploadLoc);
		MultiPartToFileStore(multipartFile , specUploadLoc +  bulk.getDate());

	}


	public String getErrLoggerFileLoc() throws PortalException{
		PropertyUtil propertyUtil = new PropertyUtil();
		String propertyFile;
		propertyFile = propertyUtil.getProperyValue(Constants.Error_Logger);
		return propertyFile;
	}

	public Boolean isAuthEnabled() throws PortalException{
		PropertyUtil propertyUtil = new PropertyUtil();
		String propertyFile;
		propertyFile = propertyUtil.getAuthTest();
		if(propertyFile.equals("Y"))
			return true;
		else
			return false;
	}

	public void MultiPartToFileStore(MultipartFile file , String loc) throws PortalException, IOException
	{
		//Change this method to append if already Present else create
	    File convFile = new File(loc);
	    if(convFile.exists()){
	    	logger.info("log exist , appending");
	    	FileOutputStream fos = new FileOutputStream(convFile,true);
		    fos.write(file.getBytes());
		    fos.close();
	    }else{
	    	logger.info("log does not exist , creating");
	    	convFile.createNewFile();
	    	FileOutputStream fos = new FileOutputStream(convFile);
	    	fos.write(file.getBytes());
	    	fos.close();
	    }
	}
	public ChkStatusForBPIRecsDTO  ftechBPIPendRecs(ChkStatusForBPIRecsDTO req){
		try{
				if(req.getBank_ids() == null || req.getBank_ids().trim().isEmpty()){
					throw new PortalException(PortalException.BANK_ID_MANDATORY);
				}else{
					logger.info("Started processing");
					List<BAM> bamRecs      = uautDAO.fetchBAMRecHierarchy(req.getBank_ids());
					if(bamRecs == null ||bamRecs.isEmpty()){
						logger.info("NO Bam data so returning");
						throw new PortalException(PortalException.NO_RECS_FOR_BANK_ID);
					}else{
						logger.info("found Bam data so processing ");
						SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
						java.sql.Date fromDate = new java.sql.Date(System.currentTimeMillis());
						java.sql.Date endDate = null;
						if(req.getFrom_date() != null && !req.getFrom_date().trim().isEmpty()){
							if(req.getFrom_date().length()!=10){
								throw new PortalException(PortalException.FROM_DATE_INVALID);
							}
							try {
								fromDate = new java.sql.Date(sdf.parse(req.getFrom_date()).getTime());
							} catch (java.text.ParseException e) {
								e.printStackTrace();
								throw new PortalException(PortalException.FROM_DATE_INVALID);
							}
							logger.info("from date set to "+fromDate);
						}else{
							Calendar cal = Calendar.getInstance();
							cal.setTime(fromDate);
							cal.add(Calendar.DATE, Constants.MAX_NO_OF_DAYS_IN_CASHOUT_BATCH_JOBS);
							fromDate = new java.sql.Date(cal.getTime().getTime());
							logger.info("date  not set so generating as "+fromDate);
						}
						fromDate = new java.sql.Date(CommonUtil.setDateStart(new Date(fromDate.getTime())).getTime());
						if(req.getTo_date() != null && !req.getTo_date().trim().isEmpty()){
							if(req.getTo_date().length()!=10){
								throw new PortalException(PortalException.END_DATE_FORMAT_IS_INVALID);
							}
							try {
								endDate = new java.sql.Date(sdf.parse(req.getTo_date()).getTime());
							} catch (java.text.ParseException e) {
								e.printStackTrace();
								throw new PortalException(PortalException.END_DATE_FORMAT_IS_INVALID);
							}
							endDate =  new java.sql.Date(CommonUtil.setDateEnd(new Date(endDate.getTime())).getTime());
						}
						String [] status_pend_flags 	 = Constants.BPI_PENDING_STATUSES.split(Pattern.quote(","));
						Character[] status_pend_flags_chars = new Character[status_pend_flags.length];
						for(int i=0;i<status_pend_flags.length;i++){
							logger.info("status is "+status_pend_flags[i].charAt(0));
							status_pend_flags_chars[i] = status_pend_flags[i].charAt(0);
						}
						logger.info("statuses "+status_pend_flags.toString()+" size "+status_pend_flags.length);
						Iterator<BAM> itr 				 = bamRecs.iterator();
						ArrayList<BPI> totalBpiRecs 	 = new ArrayList<>();
						HashMap<String, BAM> bamsData    = new HashMap<String, BAM>();
						HashMap<String, BAM> tempBams    = new HashMap<String, BAM>();
						while(itr.hasNext()) {
							BAM bamRec = itr.next();
							tempBams.put(bamRec.getBank_acct_id(), bamRec);
							
						}
						logger.info("temp bam data "+tempBams.toString());
						itr 							= bamRecs.iterator();
						while (itr.hasNext()) {
							BAM bamRec = itr.next();
							if(bamRec.getParent_bank_acct_id()!=null && !bamRec.getParent_bank_acct_id().trim().isEmpty()){
								logger.info("Bank parent id for acct "+bamRec.getBank_acct_id()+" is "+bamRec.getParent_bank_acct_id());
								if(!tempBams.containsKey(bamRec.getParent_bank_acct_id())){
									logger.info("Bank parent id is not in the main list so considering "
											+ "this is not a part of bank id "+bamRec.getParent_bank_acct_id());
									continue;
								}else if(!req.getBank_ids().contains(tempBams.get(bamRec.getParent_bank_acct_id()).getBank_id())){ //worst case scenario
									logger.info("bank ids requested "+req.getBank_ids());
									logger.info("parent bank id is "+tempBams.get(bamRec.getParent_bank_acct_id()).getBank_id());
									logger.info("parent bank id doesnt exist in req bank ids so ignoring ");
									continue;
								}
								logger.info("parent bank id is in bank ids list so continuing the process  for bank id "+tempBams.get(bamRec.getParent_bank_acct_id()).getBank_id());
							}
							List<BPI> bpiRecs = uautDAO.fetchBPIrecs(bamRec.getBank_acct_id(), status_pend_flags_chars,
									fromDate, endDate);
							if(bpiRecs == null || bpiRecs.isEmpty()){
								logger.info("No pending records for bam "+bamRec.getBank_acct_id()+" of id"+bamRec.getBank_id());
							}else{
								logger.info("found BPi records so appending to existing list and add to hashmap");
								totalBpiRecs.addAll(bpiRecs);
								logger.info("hash map data "+tempBams.toString());
								logger.info("BPI records are "+totalBpiRecs.toString());
							}
						}
						if(totalBpiRecs.isEmpty()){
							throw new PortalException(PortalException.NO_RECORDS_FOUND_FOR_THIS_CRITERIA);
						}else{
							asyncCaller.checkBPIPendStatus(tempBams, totalBpiRecs);
							req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
							req.setResp_code("Started checking status in BG for "+totalBpiRecs.size());
							return req;
						}
					}
				}
			}catch(PortalException e){
				e.printStackTrace();
				req.setResp_code(PortalException.getCode(e.getMessage()));
				req.setResp_code(PortalException.getDescription(e.getMessage()));
				return req;
			}
		}

	public void checkBPIPendStatus(HashMap<String, BAM> bamRecs,
			ArrayList<BPI> bpiRecs) {
		Iterator<BPI> itr = bpiRecs.iterator();
		String genEPGUrl;
		try {
			genEPGUrl = uautDAO.fetch_1(uautDAO, Constants.GEN_EPG_URL_PMP_TAG)
					.getValue();
		} catch (PortalException e) {
			e.printStackTrace();
			return;
		}
		while (itr.hasNext()) {
			Date date = new Date();
			java.sql.Date lastEditedAt = new java.sql.Date(date.getTime());
			BPI bpiRec = itr.next();
			GenEPGTranInqDTO requestData = new GenEPGTranInqDTO();
			requestData.setPg_txn_id(bpiRec.getBank_urn());
			String bank_id     = "";
			if(bamRecs.get(bpiRec.getBank_acct_id()).getParent_bank_acct_id()==null 
					|| bamRecs.get(bpiRec.getBank_acct_id()).getParent_bank_acct_id().trim().isEmpty()){
				logger.info("parent bank is blank so considering the customer id in here ");
				requestData.setCust_id(bamRecs.get(bpiRec.getBank_acct_id()).getBank_consumer_id());
				bank_id = bamRecs.get(bpiRec.getBank_acct_id()).getBank_id();
			}else{
				logger.info("parent bank id exists so pick data of parent ");
				requestData.setCust_id(bamRecs.get(bamRecs.get(bpiRec.getBank_acct_id()).getParent_bank_acct_id()
						).getBank_consumer_id());
				bank_id = bamRecs.get(bamRecs.get(bpiRec.getBank_acct_id()).getParent_bank_acct_id()).getBank_id();
			}
			logger.info("picked customer id is "+requestData.getCust_id());
			if(requestData.getCust_id() == null || requestData.getCust_id().trim().isEmpty()){
				logger.info("customer id is blank so rejecting "+requestData.getPg_txn_id());
				continue;
			}
			try {
				logger.info("requesting data " + requestData.toString());
				String requestMsg = com.fonepaisa.portal.common.CommonUtil
						.createJsonStrFromObj(requestData);
				logger.info("requesting string " + requestMsg);
				String response = HttpRequestHandler.sendHttpPOSTRequest(
						requestMsg, genEPGUrl+"/"+bank_id+Constants.GEN_EPG_FT_CHK_STATUS_SUB_URL, null);
				logger.info("response string " + response);
				GenEPGTranInqDTO responseData = new GenEPGTranInqDTO();
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				//TODO
				responseData = objectMapper.readValue(response,
						GenEPGTranInqDTO.class);
				logger.info("mapped json " + responseData.toString());
				if(CommonUtil.isSet(responseData.getAsync_response())){
					logger.debug("async is set "+responseData.getAsync_response());
					if(!responseData.getAsync_response().equals(Constants.ASYNC_RESPOSE_YES)){
						logger.debug("async is not set as Y "+responseData.getAsync_response()); 
						if (responseData.getStatus() != null
								&& !responseData.getStatus().trim().isEmpty()) {
							if (!responseData.getStatus().equals(
									bpiRec.getStatus_flg().toString())) {
								bpiRec.setStatus_flg(responseData.getStatus().charAt(0));
								bpiRec.setMod_count(bpiRec.getMod_count() + 1);
								bpiRec.setLast_edited_at(lastEditedAt);
								bpiRec.setLast_edited_by("System");
								bpiRec.setBank_resp_code(responseData.getErr_code());
								bpiRec.setBank_resp_msg(responseData.getErr_msg());
								logger.info("updating BPI record " + bpiRec.toString());
								uautDAO.insertOrUpdateRecord(bpiRec, "U");
							}
						}
					}else{
						logger.debug("response given before");
					}
				}else{
					logger.debug("response given before");
				}
			} catch (PortalException e) {
				e.printStackTrace();
				logger.info("failed to check status for " + bpiRec.getUrn());
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	public LateFeeUpdateDTO  checkForExpFee(LateFeeUpdateDTO req){
		try {
			List<FeeMasterTable> resulList = uautDAO.fetchExpFees(req.getExp_date(), req.getMer_incl_list(), req.getMer_excl_list(), req.getPay_ref());
			if(resulList == null || resulList.isEmpty()){
				req.setResp_code(PortalException.getCode(PortalException.NO_RECORDS));
				req.setResp_msg("No records ");
				return req;
			}else{
				logger.info("found records which are expired but not yet paid ");
				asyncCaller.applyLateFeeOrUpdateInBG(resulList);
				req.setResp_code(PortalException.getCode(PortalException.SUCCESSFUL));
				req.setResp_msg("Process started in backround for "+resulList.size());
				return req;
			}
		} catch (java.text.ParseException e) {
			e.printStackTrace();
			req.setResp_code("7999");
			req.setResp_msg("SYSTEM ERROR !!");
			return req;
		}
	}

	public GSTInvReportDTO fetchGSTInvReport(GSTInvReportDTO req){
	    try{
	        logger.info("request "+req.toString());
            String invGenDate = req.getInvoiceGeneratedDate();
            String merchant_id = req.getMerchantId();
            String invoiceGeneratedDate = "";
            
            if((invGenDate == null || invGenDate.isEmpty()) && (merchant_id == null || merchant_id.isEmpty() == true)){
                /*
                 * Run as a batch process
                 */
                Calendar c = Calendar.getInstance();
                c.setTime(new Date());
                c.add(Calendar.MONTH, -1);
                
                int mn = c.get(Calendar.MONTH) + 1;
                DecimalFormat mnthFormat= new DecimalFormat("00");
                String month = mnthFormat.format(Double.valueOf(mn));
                String year = Integer.toString(c.get(Calendar.YEAR));
                invoiceGeneratedDate = year+month;
            }
            else if(invGenDate!=null && invGenDate.isEmpty()==false /*&& (merchant_id == null || merchant_id.isEmpty() == true)*/){
                SimpleDateFormat sdf = new SimpleDateFormat(Constants.GST_INV_DATE_FM);
                Date date = sdf.parse(invGenDate);
                Calendar c = Calendar.getInstance();
                c.setTime(date);
                
                int mn = c.get(Calendar.MONTH) + 1;
                DecimalFormat mnthFormat= new DecimalFormat("00");
                String month = mnthFormat.format(Double.valueOf(mn));
                String year = Integer.toString(c.get(Calendar.YEAR));
                invoiceGeneratedDate = year+month;
            }
            else if(req.getRegenerate() == "Y"){
                /*
                 * TODO
                 * change the date format date to string date of format yyyymm
                 * take merchant id if given
                 * else regenerate for all
                 */
            }
            /*else{
                /*
                 * TODO
                 * request came from front end
                 * do not generate anything
                 * convert the date from date format to string yyyymm
                 */
                /*req.setTotalRecords(0);
                req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
                req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
                asyncCaller.sendGSTInvReportNotif(null,merchant_id,invoiceGeneratedDate);
                return req;
            }*/
            ArrayList<GSTInvReportViewList> grpdList = uautDAO.fetchGSTInvoiceReportList(invoiceGeneratedDate, merchant_id);
            if(grpdList==null || grpdList.isEmpty()){
                req.setTotalRecords(0);
                req.setRespCode(PortalException.getCode(PortalException.NO_ENTRIES_FOR_DATE_RANGE));
                req.setRespMsg(PortalException.getDescription(PortalException.NO_ENTRIES_FOR_DATE_RANGE));
                return req;
            }else{
                req.setTotalRecords(grpdList.size());
                req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
                req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
                asyncCaller.generateGSTInvReportNotif(grpdList,merchant_id,invoiceGeneratedDate);
                return req;
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setTotalRecords(0);
            req.setRespCode("7999");
            req.setRespMsg("SYSTEM ERROR!!!");
        }
        return req;
	}

    public void generateGSTInvPdf(ArrayList<GSTInvReportViewList> grpdList, String merchant_id, String invoiceDate1){
        try {
            PropertyUtil prop        = new PropertyUtil();
            String gstInvRepLocDir         = prop.getPortalProperty(Constants.GST_INVOICE_LOCATION);
            String invoiceGeneratedDate = "";
            if(invoiceDate1 != null && invoiceDate1.isEmpty()==false){
                invoiceGeneratedDate = invoiceDate1;
            }else{
                Calendar c = Calendar.getInstance();
                c.setTime(new Date());
                c.add(Calendar.MONTH, -1);
                
                int mn = c.get(Calendar.MONTH) + 1;
                DecimalFormat mnthFormat= new DecimalFormat("00");
                String month = mnthFormat.format(Double.valueOf(mn));
                String year = Integer.toString(c.get(Calendar.YEAR));
                invoiceGeneratedDate = year+month;
            }
            
            boolean result = prop.createDir(gstInvRepLocDir, "/"+invoiceGeneratedDate);
            if(!result){
                return;
            }

            String gstPrefix = uautDAO.getGSTPrefix(Constants.GST_PREFIX);
            String ngstPrefix = uautDAO.getGSTPrefix(Constants.NON_GST_PREFIX);
            String igstPrefix = uautDAO.getGSTPrefix(Constants.INTEGRATED_GST_PREFIX);
            Iterator<GSTInvReportViewList> itr = grpdList.iterator();
            while(itr.hasNext()){

                GSTInvReportViewList gstData = itr.next();
                logger.info("fetching data for "+gstData.toString());

                String gstInvRepLoc = gstInvRepLocDir+"/"+invoiceGeneratedDate;
                prop.createDir(gstInvRepLoc, "/"+gstData.getInstitution_id());
                gstInvRepLoc += "/"+gstData.getInstitution_id();

                SimpleDateFormat invoiceDate = new SimpleDateFormat(Constants.GST_INVOICE_DATE_FORMAT);
                Calendar c1 = Calendar.getInstance();
                
                if(invoiceDate1 != null && invoiceDate1.isEmpty()==false){
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
                    Date date = sdf.parse(invoiceDate1);
                    c1.setTime(date);
                    c1.add(Calendar.MONTH, 0);
                }else{
                    c1.setTime(new Date());
                    c1.add(Calendar.MONTH, -1);
                }
                
                c1.set(Calendar.DATE, 1);
                c1.set(Calendar.DATE,c1.getActualMaximum(Calendar.DAY_OF_MONTH));
                Date lastDateOfPreviousMonth = c1.getTime();
                
                Boolean status = false;
                String type = "";
                String nextGSTInvVal = "";
                if(gstData.getGst_flag()=='G'){
                    gstInvRepLoc += "/"+gstData.getBene_id()+"_GST.pdf";
                    String prefix = gstPrefix;
                    String gstin = gstData.getGstin();
                    if(gstin == null || gstin.isEmpty()==true){
                        prefix = igstPrefix;
                        type = Constants.NEXT_IGST_INV_VAL;
                        //check for state
                        /*if(gstData.getState()!=null && gstData.getState().isEmpty()==false && CommonUtil.getStateCodes(gstData.getState()).equalsIgnoreCase("KA")){
                            type = Constants.NEXT_GST_INV_VAL;
                        }else{
                            type = Constants.NEXT_IGST_INV_VAL;
                        }*/
                    }else{
                        type = Constants.NEXT_GST_INV_VAL;
                    }
                    nextGSTInvVal = uautDAO.getNextGSTInvoiceNum(type);
                    nextGSTInvVal = Integer.toString((Integer.parseInt(nextGSTInvVal)+1));
                    gstData.setInvoice_num(prefix+nextGSTInvVal);
                    status = PDFGenerator.generateGSTInvoice(gstInvRepLoc, gstData,invoiceDate.format(lastDateOfPreviousMonth),invoiceDate.format(lastDateOfPreviousMonth));
                    /*type = Constants.NEXT_GST_INV_VAL;
                    nextGSTInvVal = uautDAO.getNextGSTInvoiceNum(type);
                    nextGSTInvVal = Integer.toString((Integer.parseInt(nextGSTInvVal)+1));
                    gstData.setInvoice_num(gstPrefix+nextGSTInvVal);
                    status = PDFGenerator.generateGSTInvoice(gstInvRepLoc, gstData,invoiceDate.format(lastDateOfPreviousMonth),invoiceDate.format(lastDateOfPreviousMonth));*/    
                    //int val = uautDAO.updateGSTInvoiceSequence(nextGSTInvVal, Constants.NEXT_GST_INV_VAL);
                    //int val1 = uautDAO.updateGSTInvoice(gstData.getGst_flag(),gstData.getInstitution_id(),gstData.getBene_id(),gstData.getPeriod_id(),gstData.getInvoice_num());
                }else{
                    gstInvRepLoc += "/"+gstData.getBene_id()+"_NGST.pdf";
                    type = Constants.NEXT_NGST_INV_VAL;
                    nextGSTInvVal = uautDAO.getNextGSTInvoiceNum(type);
                    nextGSTInvVal = Integer.toString((Integer.parseInt(nextGSTInvVal)+1));
                    gstData.setInvoice_num(ngstPrefix+nextGSTInvVal);
                    status = PDFGenerator.generateNonGSTInvoice(gstInvRepLoc, gstData,invoiceDate.format(new Date()),invoiceDate.format(lastDateOfPreviousMonth));
                    //int val = uautDAO.updateGSTInvoiceSequence(nextGSTInvVal, Constants.NEXT_NGST_INV_VAL);
                    //int val1 = uautDAO.updateGSTInvoice(gstData.getGst_flag(),gstData.getInstitution_id(),gstData.getBene_id(),gstData.getPeriod_id(),gstData.getInvoice_num());
                }
                if(status){
                    logger.info("file generated");
                    /*
                     * update the invoice number
                     */
                    int val = uautDAO.updateGSTInvoiceSequence(nextGSTInvVal, type);
                    int val1 = uautDAO.updateGSTInvoice(gstData.getGst_flag(),gstData.getInstitution_id(),gstData.getBene_id(),gstData.getPeriod_id(),gstData.getInvoice_num());
                    /*
                     * send the notification
                     *
                     * sendGSTInvReportNotif(gstData,gstInvRepLoc);
                     */
                }
            }
        } catch (PortalException e) {
            e.printStackTrace();
        } catch (java.text.ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }
    public void sendGSTInvReportWrapper(ArrayList<GSTInvReportViewList> grpdList, String merchant_id, String period_id){
        try {
            PropertyUtil prop        = new PropertyUtil();
            String gstInvRepLocDir   = prop.getPortalProperty(Constants.GST_INVOICE_LOCATION);
            Iterator<GSTInvReportViewList> itr = grpdList.iterator();
            while(itr.hasNext()){
                GSTInvReportViewList gstData = itr.next();
                logger.debug("fetching data for "+gstData.toString());
                String gstInvRepLoc = gstInvRepLocDir+"/"+period_id;
                gstInvRepLoc += "/"+gstData.getInstitution_id();
                if(gstData.getGst_flag()=='G'){
                    gstInvRepLoc += "/"+gstData.getBene_id()+"_GST.pdf";
                }else{
                    gstInvRepLoc += "/"+gstData.getBene_id()+"_NGST.pdf";
                }
                sendGSTInvReportNotif(gstData,gstInvRepLoc);
            }
        } catch (PortalException e) {
            e.printStackTrace();
        }
    }
    @SuppressWarnings("unchecked")
    public void sendGSTInvReportNotif(GSTInvReportViewList gstData, String filePath){

        org.json.simple.JSONObject json = new org.json.simple.JSONObject();
        org.json.simple.JSONArray attachementArr = new org.json.simple.JSONArray();
        attachementArr.add(filePath);
        json.put(Constants.NOTIFICATION_ATTACHEMENT_STR, attachementArr);
        org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
        dataArr.add(json);
        logger.info("json created "+dataArr.toJSONString());
        NotifierDTO notifier = new NotifierDTO();
        notifier.setData(dataArr.toJSONString());
        notifier.setId(Constants.GST_REPORT_NOTIF_ID);
        notifier.setContext_id("");
        json.put(Constants.FILE_LOCATION,filePath);
        NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
        coordinate1.setType("E");
        if(gstData.getEmail()!=null && !gstData.getEmail().trim().isEmpty()){
            coordinate1.setId_1(gstData.getEmail());
            notifier.addCoordinate(coordinate1.toObj());
        }else{
            PropertyUtil prop        = new PropertyUtil();
            String opsEmail = "";
            try {
                opsEmail = prop.getPortalProperty(Constants.GST_OPS_EMAIL);
            } catch (PortalException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            coordinate1.setId_1(opsEmail);
            notifier.addCoordinate(coordinate1.toObj());
        }
        JSONArray notify = new JSONArray();
        notify.add("notify");
        notify.add(notifier.toObj());
        try{
            JSONArray jsonarr_returned=(JSONArray)SendToNotificationServer(notify.toJSONString());
            org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
            String respCode = (String)json_data_ret.get("resp_code");
            if(respCode.equals("0000")){
                logger.info("gst report for merchant "+gstData.getInstitution_id()+" bene "+gstData.getBene_id()+" is sent and pdf in loc "+filePath);
            }else{
                logger.info("gst report for merchant "+gstData.getInstitution_id()+" bene "+gstData.getBene_id()+" is failed and pdf in loc "+filePath);
            }
        }catch(Exception e){
            logger.info("failed to send gst report for merchant "+gstData.getInstitution_id()+" bene "+gstData.getBene_id()+" and pdf in loc "+filePath);
        }
    }

	public CustomerReportDTO fetchConsList(CustomerReportDTO req){
		try {
			String mobileExclList 	= uautDAO.fetch_1(uautDAO, Constants.CONSUMER_REPORT_MOBILE_EXCL_LIST).getValue();
			String emailExclList 	= uautDAO.fetch_1(uautDAO, Constants.CONSUMER_REPORT_EMAIL_EXCL_LIST).getValue();
			String merExclList 		= uautDAO.fetch_1(uautDAO, Constants.CONSUMER_REPORT_MER_EXCL_LIST).getValue();
			String whereClause 		= " where ";
			String[] mobExclArr     = null;
			String[] emExclArr      = null;
			String[] merExclArr     = null;
			String[] mobInclArr     = null;
			String[] emInclArr      = null;
			String[] merInclArr     = null;
			Date payDateStart 		= null;
			Date payDateEnd 		= null;
			SimpleDateFormat sdf    = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			if(mobileExclList!=null && !mobileExclList.trim().isEmpty()){
				whereClause         += " nvl(mobile_no,' ') not in :mobExclArr and ";
				mobExclArr           = mobileExclList.split(Pattern.quote(","));
			}
			if(emailExclList!=null && !emailExclList.trim().isEmpty()){
				whereClause         += " nvl(email,' ') not in :emExclArr and ";
				emExclArr           = emailExclList.split(Pattern.quote(","));
			}
			if(merExclList!=null && !merExclList.trim().isEmpty()){
				whereClause         += " nvl(instn_id,' ') not in :merExclArr and ";
				merExclArr           = merExclList.split(Pattern.quote(","));
			}
			if(req.getMbInclList()!=null && !req.getMbInclList().trim().isEmpty()){
				whereClause         += " mobile_no  in :mobInclArr and ";
				mobInclArr           = req.getMbInclList().split(Pattern.quote(","));
			}
			if(req.getEmInclList()!=null && !req.getEmInclList().trim().isEmpty()){
				whereClause         += " email  in :emInclArr and ";
				emInclArr           = req.getEmInclList().split(Pattern.quote(","));
			}
			if(req.getMerInclList()!=null && !req.getMerInclList().trim().isEmpty()){
				whereClause         += " instn_id  in :merInclArr and ";
				merInclArr           = req.getMerInclList().split(Pattern.quote(","));
			}
			if((req.getFromDate()!=null && !req.getFromDate().trim().isEmpty())||(req.getEndDate()!=null && !req.getEndDate().trim().isEmpty())){
					if(req.getFromDate()!=null && !req.getFromDate().trim().isEmpty()){
						try{
							whereClause         += " payment_date >= :payDateStart ";
							if(req.getFromDate().length()==10){
								payDateStart		 = CommonUtil.setDateStart(sdf.parse(req.getFromDate()));
							}else{
								throw new Exception();
							}
						}catch(Exception e ){
							e.printStackTrace();
							req.setTotalRecords(0);
							req.setRespCode("7999");
							req.setRespMsg("From Date Invalid format. Please enter it in "+Constants.SCHOOL_BULK_UPLOAD_DF.toUpperCase());
							return req;
						}
					}
					if(req.getEndDate()!=null && !req.getEndDate().trim().isEmpty()){
						if(req.getFromDate()!=null && !req.getFromDate().trim().isEmpty()){
							whereClause         += " and ";
						}
						try{
							whereClause         += " payment_date < :payDateEnd ";
							if(req.getFromDate().length()==10){
								payDateEnd		 = CommonUtil.setDateStart(sdf.parse(req.getEndDate()));
							}else{
								throw new Exception();
							}
						}catch(Exception e){
							e.printStackTrace();
							req.setTotalRecords(0);
							req.setRespCode("7999");
							req.setRespMsg("End Date is in Invalid format. Please enter it in "+Constants.SCHOOL_BULK_UPLOAD_DF.toUpperCase() );
							return req;
						}
					}
			}else{
				Date date				 = new Date();
				Calendar cal 			 = Calendar.getInstance();
				cal.setTime(date);
				cal.set(Calendar.MONTH, cal.get(Calendar.MONTH)-1);
				cal.set(Calendar.DAY_OF_MONTH,1);
				date 					 = cal.getTime();
				payDateStart			 = CommonUtil.setDateStart(date);
				String fromDate 		 =   sdf.format(date);
				req.setFromDate(fromDate);
				whereClause         	+= " payment_date >= :payDateStart and ";
				cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
				date 					 = cal.getTime();
				payDateEnd			 	 = CommonUtil.setDateEnd(date);
				String endDate 			 = sdf.format(date);
				req.setEndDate(endDate);
				whereClause         	+= " payment_date < :payDateEnd ";
			}
			ArrayList<GroupedPCETList> grpdList = uautDAO.fetchPCETgroupedList(whereClause, mobExclArr, emExclArr, merExclArr, mobInclArr, emInclArr, merInclArr, payDateStart, payDateEnd);
			if(grpdList==null || grpdList.isEmpty()){
				req.setTotalRecords(0);
				req.setRespCode(PortalException.getCode(PortalException.NO_ENTRIES_FOR_DATE_RANGE));
				req.setRespMsg(PortalException.getDescription(PortalException.NO_ENTRIES_FOR_DATE_RANGE));
				return req;
			}else{
				req.setTotalRecords(grpdList.size());
				req.setRespCode(PortalException.getCode(PortalException.SUCCESSFUL));
				req.setRespMsg(PortalException.getDescription(PortalException.SUCCESSFUL));
				asyncCaller.sendConsRepNotif(grpdList,payDateStart,payDateEnd,merExclArr,merInclArr);
				return req;
			}
		} catch (PortalException e) {
			e.printStackTrace();
			req.setTotalRecords(0);
			req.setRespCode(PortalException.getCode(e.getMessage()));
			req.setRespMsg(PortalException.getDescription(e.getMessage()));
		} catch (Exception e) {
			e.printStackTrace();
			req.setTotalRecords(0);
			req.setRespCode("7999");
			req.setRespMsg("SYSTEM ERROR!!!");
		}
		return req;
	}

	@SuppressWarnings("unchecked")
	public void sendConsRepNotif(ArrayList<GroupedPCETList> grpdList,Date fromDate,Date endDate,
			String[] merExclList,String[] merInclList){

		try{
			SimpleDateFormat sdf    = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			PropertyUtil prop        = new PropertyUtil();
			String consRepLocDir 		 = prop.getPortalProperty(Constants.CONSUMER_REPORT_LOCATION);
			Iterator<GroupedPCETList> itr = grpdList.iterator();
			while (itr.hasNext()){
				String consRepLoc		  = consRepLocDir;
				GroupedPCETList consData  = itr.next();
				logger.info("fetching data for "+consData.toString());
				String whereClause 		  = "";
				String mblNum      		  = null;
				String email      		  = null;
				String hashCode			  = "";
				if((consData.getMbl_num()!=null && !consData.getMbl_num().trim().isEmpty()) && (consData.getEmail() != null && !consData.getEmail().trim().isEmpty())){
					whereClause 		= " PCET.mobile_no = :mbl and PCET.email = :email";
					mblNum              = consData.getMbl_num();
					email               = consData.getEmail();
					hashCode			= String.valueOf(consData.getMbl_num().hashCode()+consData.getEmail().hashCode());
					consRepLoc         += "/"+hashCode+".pdf";
				}else if((consData.getMbl_num()!=null && !consData.getMbl_num().trim().isEmpty())){
					whereClause 		= " PCET.mobile_no = :mbl and PCET.email is null ";
					mblNum              = consData.getMbl_num();
					hashCode			= String.valueOf(consData.getMbl_num().hashCode());
					consRepLoc         += "/"+hashCode+".pdf";
				}else if((consData.getEmail()!=null && !consData.getEmail().trim().isEmpty())){
					whereClause  		= " PCET.mobile_no is null and PCET.email = :email ";
					email               = consData.getEmail();
					hashCode			= String.valueOf(consData.getEmail().hashCode());
					consRepLoc  		+= "/"+consData.getEmail().hashCode()+".pdf";
				}else{
					continue;
				}
				if(merExclList!=null ){
					whereClause         += " and PCET.instn_id not in :merExclArr ";
				}
				if(merInclList!=null ){
					whereClause         += " and PCET.instn_id in :merInclArr ";
				}

				ArrayList<ConsReportData> consRepData = uautDAO.fetchConsumerTxnsList(fromDate, endDate, whereClause,mblNum,email,merExclList,merInclList);
				if(consRepData == null ||consRepData.isEmpty()){
					logger.error("Exceptional case where data is not found "+consData.toString());
				}else{
					Boolean status = PDFGenerator.generateConsReportFile(consRepLoc, sdf.format(fromDate), sdf.format(endDate), consRepData, consData.getTotal_amount());
					if(status){
						logger.info("file generated");
						org.json.simple.JSONObject json = new org.json.simple.JSONObject();
						json.put(Constants.FROM_DATE_R		, sdf.format(fromDate));
						json.put(Constants.END_DATE			, sdf.format(endDate));
						json.put(Constants.TOTAL_AMOUNT		, CommonUtil.formatNumberToIndianSystem(consData.getTotal_amount()));
						json.put(Constants.TOTAL_RECORDS		, consRepData.size());
						json.put(Constants.HASH_CODE			, hashCode);
						logger.info("json base created "+json.toJSONString());
						org.json.simple.JSONArray attachementArr = new org.json.simple.JSONArray();
						attachementArr.add(consRepLoc);
						json.put(Constants.NOTIFICATION_ATTACHEMENT_STR, attachementArr);
			            org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
			            dataArr.add(json);
			            logger.info("json created "+dataArr.toJSONString());
						NotifierDTO notifier = new NotifierDTO();
						notifier.setData(dataArr.toJSONString());
						notifier.setId(Constants.CONSUMER_REPORT_NOTIF_ID);
						notifier.setContext_id("");
						json.put(Constants.FILE_LOCATION		, consRepLoc);
						if(consData.getEmail()!=null && !consData.getEmail().trim().isEmpty()){
							NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
						    coordinate1.setType("E");
						    coordinate1.setId_1(consData.getEmail());
							notifier.addCoordinate(coordinate1.toObj());
						}
						if(consData.getMbl_num() !=null && !consData.getMbl_num().trim().isEmpty()){
						    NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
				            coordinate2.setType("M");
						    coordinate2.setId_1(consData.getMbl_num());
					        notifier.addCoordinate(coordinate2.toObj());
					        Date createdAt 				 = new Date();
					        String createdBy 			 = "";
					        Calendar  cal                = Calendar.getInstance();
					        cal.setTime(createdAt);
					        cal.set(Calendar.HOUR_OF_DAY, 23);
					        cal.set(Calendar.MINUTE, 59);
					        cal.set(Calendar.SECOND, 59);
					        cal.set(Calendar.MONTH, cal.get(Calendar.MONTH) + 6);
					        Date exp_date = cal.getTime();
					        logger.info("Mobile number found so fetching DCT");
					        List<DataCacheTable> resList = uautDAO.fetchFromDCT(Constants.CONSUMER_REPORT_HASH_CODE,hashCode, null, null, null, null, null);
					        if(resList == null || resList.isEmpty()){
					        	logger.info("No DCT entry for this so creating a new one ");
					        	DataCacheTable dct = new DataCacheTable();
					        	dct.setType(Constants.CONSUMER_REPORT_HASH_CODE);
					        	dct.setKey1(hashCode);
					        	dct.setData(json.toJSONString());
					        	dct.setExpiry_date(new java.sql.Date(exp_date.getTime()));
					        	dct.setCreated_at(new java.sql.Date(createdAt.getTime()));
					        	dct.setCreated_by(createdBy);
					        	dct.setMod_count(0);
					        	logger.info("No DCT entry,So inserting this "+dct.toString());
					        	uautDAO.insertOrUpdateRecord(dct, "I");
					        }else{
					        	logger.info("DCT entry found so updating it ");
					        	DataCacheTable dct = resList.get(0);
					        	Boolean res = uautDAO.updateDCTRecord(dct.getType(), dct.getKey1(), null, null, 0, 0, exp_date, json.toJSONString()
					        			, dct.getMod_count(), createdBy, createdAt);
					        	if(res){
					        		logger.info("Successfully updated DCT ");
					        	}else{
					        		logger.error("Failed to update DCT ");
					        	}
					        }
						}
				        JSONArray notify = new JSONArray();
				        notify.add("notify");
				        notify.add(notifier.toObj());
					    try{
					    	JSONArray jsonarr_returned=(JSONArray)SendToNotificationServer(notify.toJSONString());
						    org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
						    String respCode = (String)json_data_ret.get("resp_code");
					        if(respCode.equals("0000")){
					        	logger.info("consumer report for mb "+consData.getMbl_num()+" email "+consData.getEmail()+" is sent and pdf in loc "+consRepLoc);
					        }else{
					        	logger.error("consumer report for mb "+consData.getMbl_num()+" email "+consData.getEmail()+" is failed and pdf in loc "+consRepLoc);
					        }
					    }catch(Exception e){
					    	logger.error("Failed to send to notifier for mb "+consData.getMbl_num()+" email "+consData.getEmail()+" is failed and pdf in loc "+consRepLoc);
					    }
					}
				}
			}
		}catch(PortalException e){
			e.printStackTrace();
			logger.error("Exceptional case where file is not found "+PortalException.getDescription(e.getMessage()));
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public List<DataCacheTable> fetchFromDCT(String type,String key1,String key2,String key3,Integer keyn1,Integer keyn2,String numericCriteria) throws PortalException{
		return uautDAO.fetchFromDCT(type, key1, key2, key3, keyn1, keyn2, numericCriteria);
	}
	public String fetchConsRepData(String hashcode){
        List<DataCacheTable> resList;
		try {
			resList = uautDAO.fetchFromDCT(Constants.CONSUMER_REPORT_HASH_CODE, hashcode, null, null, null, null, null);
			if(resList==null || resList.isEmpty()){
	        	return null;
	        }else{
	        	DataCacheTable dct = resList.get(0);
	        	return dct.getData();
	        }
		} catch (PortalException e) {
			e.printStackTrace();
			return null;
		}

	}

	@SuppressWarnings("unchecked")
	public void applyLateFee(List<FeeMasterTable> feeList){
		try {
			Iterator<FeeMasterTable> itr  = feeList.iterator();
			String merList 				  = "ALL";
			while(itr.hasNext()){
				FeeMasterTable feeData 	  = itr.next();
				merList					 += ","+feeData.getSchool_id();
			}
			JSONObject json = uautDAO.fetchLateFeeJSON(merList);
			itr  = feeList.iterator();
			while(itr.hasNext()){
				FeeMasterTable feeData 	  = itr.next();
				int freq				  = 0;
				double lateFeeAmt 		  = 0.0;
				if(json.has(feeData.getSchool_id()+Constants.SCHOOL_LATE_FEE_FREQ)){
					freq 				  = json.getInt(feeData.getSchool_id()+Constants.SCHOOL_LATE_FEE_FREQ);
					lateFeeAmt 			  = json.getDouble(feeData.getSchool_id()+Constants.SCHOOL_FEE_AMOUNT_FROM_PARAM);
				}else if (json.has("ALL"+Constants.SCHOOL_LATE_FEE_FREQ)){
					freq 				  = json.getInt("ALL" + Constants.SCHOOL_LATE_FEE_FREQ);
					lateFeeAmt 			  = json.getDouble("ALL" + Constants.SCHOOL_FEE_AMOUNT_FROM_PARAM);
				}else {
					logger.error("No Late Fee Frequency setup done so cant update the invoice and will remain expired");
					continue;
				}
				Date expDate 	 		  = feeData.getExpiry_date();
				Date overDueDate 		  = feeData.getOver_due_date();
				Calendar cal              = Calendar.getInstance();
				cal.setTime(expDate);
				cal.add(Calendar.DATE,freq);
			    cal.set(Calendar.HOUR_OF_DAY, 23);
		        cal.set(Calendar.MINUTE, 59);
		        cal.set(Calendar.SECOND, 59);
				Date newExpDate 		  = cal.getTime();
				if(newExpDate.compareTo(overDueDate)>0){
					logger.error("Expiry date cannot be more than over expiry date ");
					continue;
				}
				feeData.setExpiry_date( new java.sql.Date(newExpDate.getTime()) );
				BigDecimal presentFees 	  = new BigDecimal(feeData.getFees());
				BigDecimal lateFee 		  = new BigDecimal(lateFeeAmt);
				BigDecimal updatedFees	  = presentFees.add(lateFee);
				feeData.setFees(updatedFees.doubleValue());
				if(!feeData.getFee_list().contains(Constants.LATE_FEE_VAL)){
					feeData.setFee_list(feeData.getFee_list()+Constants.LATE_FEE_VAL+"|");
				}
				org.json.simple.JSONObject addnlInfo	  = new org.json.simple.JSONObject();
				addnlInfo.put("name",feeData.getName());
				addnlInfo.put("Adm_no",feeData.getAdmission_no());
				addnlInfo.put("std",feeData.getStandard());
				addnlInfo.put("sect",feeData.getSection());
				addnlInfo.put("G_name",feeData.getGuardian_name());
				addnlInfo.put("search",feeData.getAdmission_no()+"-"+feeData.getStandard()+"-"+feeData.getSection()+"-"+feeData.getFee_list());

				ProcessPaymentVO payVO =new ProcessPaymentVO();
				payVO.setMsgType(AATMAConstants.REPEAT_MESSAGE);
				payVO.setTxnType(AATMAConstants.RENEW_REQUEST);
				org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
				String date = (String) DateTime.get((String) Constants.DATE);
				String time = (String) DateTime.get((String) Constants.TIME);
				payVO.setDate(date);
				payVO.setTime(time);
				payVO.setStan(""+(long)(Math.floor(Math.random() * 900000) + 100000));
				payVO.setRRN(CommonUtil.getRRN(payVO.getDate(), payVO.getTime(), payVO.getStan()));
				payVO.setAcquiringDevice(AATMAConstants.PORTAL_DEVICE_TYPE);
				payVO.setOrigDeviceId(AATMAConstants.PORTAL_DEVICE_TYPE);
				payVO.setOrigDeviceType(AATMAConstants.PORTAL_DEVICE_TYPE);
				payVO.setNote(feeData.getFee_list());
				payVO.setInstnId(feeData.getSchool_id());
				payVO.setTotal(feeData.getFees());
				payVO.setInvoiceAmt(feeData.getFees());
				payVO.setPaymentReference(feeData.getPayment_reference());
				payVO.setInvoiceUptoDate(new SimpleDateFormat(Constants.DB_DATE_FORMAT).format(newExpDate));
				payVO.setAddnlInfo(addnlInfo.toJSONString());
				logger.info("updating fee req"+payVO);
				aatmaRequestsUtil.processPayment(payVO, uautDAO);
				logger.info("updated fee req"+payVO);
				if(payVO.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)){
					java.sql.Date updAt 		= new java.sql.Date(System.currentTimeMillis());
					String updBy 				=  "LATE_FEE_ADD_BATCH";
					feeData.setLast_edited_at(updAt);
					feeData.setLast_edited_by(updBy);
					feeData.setPayment_reference(payVO.getPaymentReference());
					uautDAO.insertOrUpdateRecordS2(feeData, "U");
					logger.info("updating FMT"+feeData);
					FeesComponentTable subFeeData = uautDAO.fetchLateFeeData(feeData.getSer_no(),Constants.LATE_FEE_VAL);
					if(subFeeData  == null ){
						subFeeData 				= new FeesComponentTable();
						subFeeData.setAdmission_no(feeData.getAdmission_no());
						subFeeData.setName(feeData.getName());
						subFeeData.setExp_date(feeData.getExpiry_date());
						subFeeData.setOver_due_date(feeData.getOver_due_date());
						subFeeData.setYear_of_admission(feeData.getYear_of_admission());
						subFeeData.setCreated_at(updAt);
						subFeeData.setCreated_by(updBy);
						subFeeData.setStatus(Constants.RAISED_FEE);
						subFeeData.setSchool_id(feeData.getSchool_id());
						subFeeData.setMser_no(feeData.getSer_no());
		        		subFeeData.setFee_type(Constants.LATE_FEE_VAL);
		        		subFeeData.setFees(lateFee.doubleValue());
		        		subFeeData.setLate_fee_appl_flag(Constants.LATE_FEE_APPLICABLE);
		        		subFeeData.setSer_no(uautDAO.getSequenceNum2(Constants.FCT_SEQ));
		        		logger.info("creating new FCT"+subFeeData);
		        		uautDAO.insertOrUpdateRecordS2(subFeeData, "I");
						ArrayList<FeesComponentTable> resultList = (ArrayList<FeesComponentTable>) uautDAO.fetchFeesData(feeData.getSer_no(), feeData.getSchool_id());
						Iterator<FeesComponentTable> subItr = resultList.iterator();
						Boolean lateFeeReqFound 			= false;
						while(subItr.hasNext()){
							FeesComponentTable subFeeDataFetched = subItr.next();
							if(subFeeDataFetched.getFee_type().equals(Constants.LATE_FEE_VAL) && subFeeData.getFees() == subFeeDataFetched.getFees()){
								lateFeeReqFound = true;
								break;
							}
						}
						if(!lateFeeReqFound){
							resultList.add(subFeeData);
						}
						sendFeeNotification(resultList, feeData, Constants.FEE_REQ_NOTIF_ID);
					}else{
						subFeeData.setExp_date(feeData.getExpiry_date());
						subFeeData.setLast_edited_at(updAt);
						subFeeData.setLast_edited_by(updBy);
						BigDecimal presentLateFee 	  = new BigDecimal(subFeeData.getFees());
						BigDecimal updatedLateFees	  = presentLateFee.add(lateFee);
						subFeeData.setFees(updatedLateFees.doubleValue());
						logger.info("updating FCT"+subFeeData);
						uautDAO.insertOrUpdateRecordS2(subFeeData, "U");
						List<FeesComponentTable> resultList = uautDAO.fetchFeesData(feeData.getSer_no(), feeData.getSchool_id());
						sendFeeNotification((ArrayList<FeesComponentTable>) resultList, feeData, Constants.FEE_REQ_NOTIF_ID);
					}
				}
			}
		} catch (JSONException | SQLException e) {
			e.printStackTrace();
		} catch (PortalException e) {
			e.printStackTrace();
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	public boolean updateFeeMasterTableOnPGResponse(String flag, String pRef,java.sql.Date date, String updId,String merchantId,String payMode) {
		boolean status =  uautDAO.updateFeeMasterTableOnPGResponse( flag,  pRef, date,  updId,merchantId,payMode);
		if(flag.equals(Constants.COMPLETED.toString()) || flag.equals(Constants.CAPTURED.toString())){
			asyncCaller.fetchFeeReqAndSendNotif(pRef,merchantId, Constants.FEE_RECIPT_NOTIF_ID);
		}
		return status;
	}
	public boolean updateFeeDetailOnPGResponse(String flag, String pRef,java.sql.Date date, String updId,String merchantId,String payMode) {
		boolean status =  uautDAO.updateFeeStatusOnPGResponse( flag,  pRef, date,  updId,merchantId,payMode);
		if(flag.equals("C")){
			asyncCaller.fetchFeeReqAndSendNotif(pRef,merchantId, Constants.FEE_RECIPT_NOTIF_ID);
		}
		return status;
	}

	public void fetchFeeDataAndSendNotif(String payRef,String merchantId,String notifId){
		List<FeeMasterTable> feeData = uautDAO.fetchFeeData(payRef, merchantId);
		ArrayList<FeesComponentTable> feeList = (ArrayList<FeesComponentTable>) uautDAO.fetchFeesData(feeData.get(0).getSer_no(), merchantId);
		sendFeeNotification(feeList, feeData.get(0),notifId);
	}
	public List<FeeMasterTable> fetchPendFeeData(String admNo,String merchantId,String name,String g_phone_no){
		return uautDAO.fetchPendFeeData(admNo, merchantId,name,g_phone_no);

	}

	public List<Intimation_Event_Mapper> fetchIEMPRec(String merchantId, String bankId){
		return uautDAO.fetchIEMPRec(merchantId,bankId);
	}
	@SuppressWarnings("unchecked")
	public Boolean sendFeeNotification(ArrayList<FeesComponentTable> feeList,FeeMasterTable feeData,String notifId){
		try{
			if(feeData.getGuardian_email() == null && feeData.getGuardian_phone_no() ==null){
				logger.info("no mobile number or email to send ");
				return false;
			}
			Merchant_Master_Table merch_data =uautDAO.fetchMerchantDetail((String)feeData.getSchool_id());
			String schoolName = merch_data.getName();
			String address 	  = merch_data.getAddress2()+" "+merch_data.getCity()+" "+merch_data.getPincode();
			String feeTypes   =uautDAO.fDFSchool_parms(feeData.getSchool_id(), Constants.FEE_TYPES);
			JSONParser parser = new JSONParser();
			org.json.JSONArray feeTypesArray = new org.json.JSONArray(feeTypes);
			ArrayList<FeeTypesList> feeTypesAL = new ArrayList<FeeTypesList>();
			for (int i = 0; i < feeTypesArray.length(); i++) {
	        	 FeeTypesList fee = new FeeTypesList();
	        	 org.json.JSONObject jsonobject = feeTypesArray.getJSONObject(i);
	        	 fee.setFee(jsonobject.getString("value"));
	        	 fee.setFee_desc(jsonobject.getString("desc"));
	        	 feeTypesAL.add(fee);
	         }
			String studentStd  = "N/A";
			String studentSect = "N/A";
			logger.info("std "+feeData.getStandard());
			if(!feeData.getStandard().equals("N/A")){
				String standards   = uautDAO.fDFSchool_parms(feeData.getSchool_id(), Constants.STANDARDS);
				org.json.JSONArray standardsTypesArray = new org.json.JSONArray(standards);
				for (int i = 0; i < standardsTypesArray.length(); i++) {
		        	 org.json.JSONObject jsonobject = standardsTypesArray.getJSONObject(i);
		        	 logger.info("std value "+jsonobject.getString("value"));
		        	 if(feeData.getStandard().equals(jsonobject.getString("value"))){
		        		 logger.info("std desc "+jsonobject.getString("desc"));
		        		 studentStd = jsonobject.getString("desc");
		        		 break;
		        	 };
		         }
			}
			logger.info("sect "+feeData.getSection());
			if(!feeData.getSection().equals("N/A")){
				String sects   = uautDAO.fDFSchool_parms(feeData.getSchool_id(), Constants.SECTIONS);
				org.json.JSONArray sectsTypesArray = new org.json.JSONArray(sects);
				for (int i = 0; i < sectsTypesArray.length(); i++) {
		        	 org.json.JSONObject jsonobject = sectsTypesArray.getJSONObject(i);
		        	 logger.info("sect value "+jsonobject.getString("value"));
		        	 if(feeData.getSection().equals(jsonobject.getString("value"))){
		        		 logger.info("sect desc "+jsonobject.getString("desc"));
		        		 studentSect = jsonobject.getString("desc");
		        		 break;
		        	 };
		         }
			}
            logger.debug("going to send payout notification");
			String img_url=  CommonUtil.fetchCloudinaryMerchImgURL(feeData.getSchool_id());
            org.json.simple.JSONObject json = new org.json.simple.JSONObject();
			json.put("school_id"		, feeData.getSchool_id());
			json.put("school_logo"		, img_url);
			json.put("school_name"		, schoolName);
			json.put("school_address"	, address);
			json.put("std_name"			, feeData.getName());
			json.put("std_std"			, studentStd);
			json.put("std_sect"			, studentSect);
			json.put("g_name"			, feeData.getGuardian_name());
			json.put("g_email"			, feeData.getGuardian_email());
			json.put("g_phone"			, feeData.getGuardian_phone_no());
			json.put("std_adm"			, feeData.getAdmission_no());
			json.put("fees"				, String.valueOf(feeData.getFees()));
			json.put("fees_words"		, CommonUtil.getAmtInWords(feeData.getFees()));
			json.put("pay_ref"			, feeData.getPayment_reference());
			json.put("short_url"		, feeData.getShort_url());
			json.put("year_of_adm"		, feeData.getYear_of_admission());
			if(feeData.getPay_mode() !=null && !feeData.getPay_mode().trim().isEmpty()){
				json.put("pay_mode"		, CommonUtil.fetchPaymentMode(feeData.getPay_mode()));
			}
			Date date 					= new Date();
			SimpleDateFormat sdf		= new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			json.put("date"				, sdf.format(date));
			json.put("exp_date"			, sdf.format(feeData.getExpiry_date()));
			JSONArray arr = new JSONArray();
			for(int i =0 ; i< feeList.size(); i++){
				FeesComponentTable feeComp = feeList.get(i);
				logger.info("fee comp "+feeComp.toString());
				org.json.simple.JSONObject feeObj = new org.json.simple.JSONObject();
				feeObj.put("slNo",String.valueOf(i+1));
				feeObj.put("fee_amt", String.valueOf(feeComp.getFees()));
				Iterator<FeeTypesList> feeTypeItr = feeTypesAL.iterator();
				Boolean notfound = true;
				    while (feeTypeItr.hasNext() && notfound){
				    	FeeTypesList feeTypeFnd = feeTypeItr.next();
				    	if(feeComp.getFee_type().equals(feeTypeFnd.getFee())){
				    		logger.info("fee type found "+feeTypeFnd.getFee_desc());
				    		feeObj.put("fee_type", feeTypeFnd.getFee_desc());
				    		notfound = true;
				    	}
				    }
				    logger.info("fee obje  "+feeComp.toString());
				arr.add(feeObj);
			}
			json.put("fee_array", arr);
			if(notifId.equals(Constants.FEE_RECIPT_NOTIF_ID)){
				json.put("date"				, sdf.format(feeData.getPayment_date()));
				PropertyUtil prop        = new PropertyUtil();
				String feeReciptFileLoc  = prop.getPortalProperty(Constants.FEE_RECEIPT_LOCATION);
				if(!feeData.getAdmission_no().equalsIgnoreCase("N/A")){
					feeReciptFileLoc         +="/"+feeData.getAdmission_no()+"_"+feeData.getPayment_reference()+".pdf";
				}else{
					feeReciptFileLoc         +="/"+feeData.getPayment_reference()+".pdf";
				}
				Boolean status = PDFGenerator.generateSchoolFeeReciptFile(feeReciptFileLoc, json);
				if(status){
					logger.info("file generated");
					org.json.simple.JSONArray attachementArr = new org.json.simple.JSONArray();
					attachementArr.add(feeReciptFileLoc);
					json.put("Attachment", attachementArr);
				}else{
					logger.info("file generation failed");
				}
			}
            org.json.simple.JSONArray dataArr = new org.json.simple.JSONArray();
            dataArr.add(json);
			NotifierDTO notifier = new NotifierDTO();
			notifier.setData(dataArr.toJSONString());
			notifier.setId(notifId);
			notifier.setContext_id(feeData.getSchool_id());
			if(!(feeData.getGuardian_email()==null || feeData.getGuardian_email().trim().isEmpty())){
				NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
			    coordinate1.setType("E");
			    coordinate1.setId_1(feeData.getGuardian_email());
				notifier.addCoordinate(coordinate1.toObj());
			}
			if(!(feeData.getGuardian_phone_no()==null || feeData.getGuardian_phone_no().trim().isEmpty())){
			    NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
	            coordinate2.setType("M");
			    coordinate2.setId_1(feeData.getGuardian_phone_no());
		        notifier.addCoordinate(coordinate2.toObj());
			}
	        JSONArray notify = new JSONArray();
	        notify.add("notify");
	        notify.add(notifier.toObj());
		    JSONArray jsonarr_returned=(JSONArray)SendToNotificationServer(notify.toJSONString());
		    org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
		    String respCode = (String)json_data_ret.get("resp_code");
	        if(respCode.equals("0000")){
	            return true;
	        }else{
	            return false;
	        }
		}catch(Exception e){
			e.printStackTrace();
			return false;
		}
	}

	public Boolean sendNotifToMerch (NotifyNewMerchantDTO notifyDTO, JSONArray jarr) {
		try {
			NotifierDTO notifier = new NotifierDTO();
			notifier.setData(jarr.toJSONString());
			notifier.setId("NOTIFY_NEW_MERCHANT");
			notifier.setContext_id(notifyDTO.getMerchantId());
			NotifierCoordinateDTO coordinate = new NotifierCoordinateDTO();
	        coordinate.setType("U");
	        coordinate.setId_1(notifyDTO.getMerchantId());
	        notifier.addCoordinate(coordinate.toObj());
	        JSONArray notify = new JSONArray();
	        notify.add("notify");
	        notify.add(notifier.toObj());
	        JSONArray jsonarr_returned = (JSONArray)SendToNotificationServer(notify.toJSONString());
		    org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
		    String respCode = (String)json_data_ret.get("resp_code");
	        if(respCode.equals("0000")){
	        	notifier.setId("SEND_USER_PASS");
		        JSONArray notify1 = new JSONArray();
		        notify1.add("notify");
		        notify1.add(notifier.toObj());
	        	JSONArray jsonarr_returned1 = (JSONArray)SendToNotificationServer(notify1.toJSONString());
			    org.json.simple.JSONObject json_data_ret1= (org.json.simple.JSONObject) jsonarr_returned1.get(1);
			    String respCode1 = (String)json_data_ret1.get("resp_code");
		        if(respCode1.equals("0000")){
		        	notifier.setId("SEND_USER_PASS");
		            return true;
		        }else{
		            return false;
		        }
	        }else{
	            return false;
	        }
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	public void sendBulkMessages(PaymentInquiryDTO request) throws PortalException {
		// TODO Auto-generated method stub
		String[] payment_reference_list = null;
		ArrayList<PaymentInquiryDTO> payment_inquiry_list = new ArrayList<PaymentInquiryDTO>();
		if(request.getBulk_payment_reference_csv() != null && request.getBulk_payment_reference_csv().trim() != ""){
			payment_reference_list =  request.getBulk_payment_reference_csv().split(",");
		}
		if(payment_reference_list != null){
			for(int i=0;i<(payment_reference_list.length);i++){
				if(payment_reference_list[i] != null && payment_reference_list[i].trim() != ""){
					PaymentInquiryDTO inquire_indivisual = new PaymentInquiryDTO();
					inquire_indivisual.setPaymentReference(payment_reference_list[i]);
					inquire_indivisual.setToken(null);
					inquire_indivisual.setBulk_payment_reference_csv(null);
					inquire_indivisual.setInstnId(request.getInstnId());
					inquire_indivisual.setUserId(request.getUserId());
					payment_inquiry_list.add(inquire_indivisual);
				}
			}
		}
		logger.info(payment_inquiry_list);
		try{
			for(PaymentInquiryDTO indiv_inquiry:payment_inquiry_list){
				ProcessPaymentVO processPaymentVO = new ProcessPaymentVO();
				processPaymentVO.setInstnId(indiv_inquiry.getInstnId());
				processPaymentVO.setAcquiringDevice("7");
				processPaymentVO.setOrigDeviceId("7");
				processPaymentVO.setPaymentReference(indiv_inquiry.getPaymentReference());
				processPaymentVO.setTxnType(AATMAConstants.INQUIRE_PAYMENT);
				processPaymentVO.setUserId(indiv_inquiry.getUserId());
				org.json.simple.JSONObject DateTime = new MessageDrawer().getDateTime();
				String date = (String) DateTime.get((String) Constants.DATE);
				String time = (String) DateTime.get((String) Constants.TIME);
				Long stan = (long)(Math.floor(Math.random() * 900000) + 100000);
				processPaymentVO.setDate(date);
				processPaymentVO.setTime(time);
				processPaymentVO.setStan(stan.toString());
				processPaymentVO.setRRN( CommonUtil.getRRN(date,time,stan.toString()));
				processPaymentVO.setMsgType("O");
				aatmaRequestsUtil.processPayment(processPaymentVO, uautDAO);
				indiv_inquiry.setResendMessageData(processPaymentVO.getResendMessageData());
				logger.info("Payment:Inquiry Request Successful"+indiv_inquiry);
				indiv_inquiry = this.resendMessage(indiv_inquiry);
	            logger.info("message resend Request Successful"+indiv_inquiry);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}


	@SuppressWarnings("unchecked")
	public void notifyOnMBTChange (MerchantBeneTable mbt , String notifId) {
		try {
			Merchant_Master_Table memt = uautDAO.fetchMerchantDetail(mbt.getMerchant_id());
			IIT iit					   = uautDAO.fetchIIT(mbt.getMerchant_id(), mbt.getMerchant_id()+Constants.BENE_APPROVAL_WEBHOOK);
			org.json.simple.JSONObject json = new org.json.simple.JSONObject();
			json.put("merch_id", mbt.getMerchant_id());
			json.put("bene_id", mbt.getBene_id());
			json.put("email", memt.getBusiness_contact_email());
            org.json.simple.JSONArray jarr = new org.json.simple.JSONArray();
            jarr.add(json);
			NotifierDTO notifier = new NotifierDTO();
			notifier.setData(jarr.toJSONString());
			notifier.setId(notifId);
			if(notifId.equals(Constants.BENE_CONFIRMATION)){
				notifier.setContext_id(mbt.getMerchant_id());
				NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
		        coordinate1.setType("U");
		        coordinate1.setId_1(mbt.getMerchant_id());
		        notifier.addCoordinate(coordinate1.toObj());
		        if(iit!=null){
			        NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
			        coordinate2.setType("A");
			        coordinate2.setId_1(mbt.getMerchant_id());
			        coordinate2.setId_2(iit.getInterface_prog_id());
			        notifier.addCoordinate(coordinate2.toObj());
		        }
			}else{
                /* send an email to the operations */
				PropertyUtil propertyUtil = new PropertyUtil();
                String fpEmail = propertyUtil.getPortalProperty(Constants.OPERATIONS_EMAIL);
                NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
		        coordinate1.setType("E");
		        coordinate1.setId_1(fpEmail);
		        notifier.addCoordinate(coordinate1.toObj());
			}
	        JSONArray notify = new JSONArray();
	        notify.add("notify");
	        notify.add(notifier.toObj());
	        logger.info("json sent to notifier"+notify.toString());
	        JSONArray jsonarr_returned = (JSONArray)SendToNotificationServer(notify.toJSONString());
		    org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
		    String respCode = (String)json_data_ret.get("resp_code");
		    logger.info("sent to notifier");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateMerchantInfoHM(){
		uautDAO.fetchAllMerchantsDtls();
	}
	public void processFundTransfer(ArrayList < PRT > fund_transfer) {
	    String incl_urn_list = "";
	    boolean comma_required = false;
	    java.sql.Date date = new java.sql.Date(uautDAO.getDBDate().getTime());
	    try {
	        for (PRT indiv_request: fund_transfer) {
	            try {
	                //Create charges object for the request 
	                ChargesAATMADTO chargesAATMADTO = CommonUtil.fetch_charge_object(indiv_request);
	                //Fetch charges for each request
	                chargesAATMADTO = aatmaRequestsUtil.fetchCharges(chargesAATMADTO, uautDAO);
	                //Calculate charges for the request			
	                indiv_request = CommonUtil.calculate_charges(chargesAATMADTO, indiv_request);
	                //Create process payment instance
	                ProcessPaymentVO processPaymentVo = CommonUtil.createProcessPaymentVO(indiv_request);
	                //Do process payment request for individual request
	                aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
	                indiv_request.setInstn_id(indiv_request.getPayer_address());
	                indiv_request.setResponse_msg(processPaymentVo.getResponseMsg());
	                indiv_request.setResponse_code(processPaymentVo.getResponseCode());
	                if (processPaymentVo.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
	                    indiv_request.setStatus(Constants.SUCCESS_STATE);
	                    indiv_request.setPayee_pg_reference(processPaymentVo.getPayeeList().get(0).getPgReference());
	                    indiv_request.setPayer_pg_reference(processPaymentVo.getPayerList().get(0).getPgReference());
	                    indiv_request.setPayment_reference(processPaymentVo.getPaymentReference());
	                } else {
	                    indiv_request.setStatus(Constants.FAILED_TO_PROCESS);
	                }
	                //update the request
	                indiv_request.setUtr_number(processPaymentVo.getPayeeList().get(0).getPgReference());
	            } catch (PortalException e) {
	                indiv_request.setStatus(Constants.FAILED_TO_PROCESS);
	                indiv_request.setResponse_code(PortalException.getCode(e.getMessage()));
	                indiv_request.setResponse_msg(PortalException.getDescription(e.getMessage()));
	                e.printStackTrace();
	            } catch (Exception e) {
	                indiv_request.setStatus(Constants.FAILED_TO_PROCESS);
	                indiv_request.setResponse_code(PortalException.getCode(e.getMessage()));
	                indiv_request.setResponse_msg(PortalException.getDescription(e.getMessage()));
	                e.printStackTrace();
	            }
	            indiv_request.setMod_count(indiv_request.getMod_count() + 1);
	            indiv_request.setLast_edited_at(date);
	            uautDAO.insertOrUpdateRecord(indiv_request, AATMAConstants.UPDATE);
	        }
	        //Generate host file for all the request
	        for (PRT indiv_request: fund_transfer) {
	            if (indiv_request.getResponse_code().equals(AATMAConstants.RESPONSE_CODE_SUCCESS)) {
	                if (incl_urn_list != null && incl_urn_list.length() + indiv_request.getPayee_pg_reference().length() > Constants.MAX_INCLUSION_LIST_LENGTH - 1) {
	                    generate_host_file(incl_urn_list);
	                    incl_urn_list = "";
	                    comma_required = false;
	                }
	                if (comma_required) {
	                    incl_urn_list += "," + indiv_request.getPayee_pg_reference();
	                } else {
	                    incl_urn_list += indiv_request.getPayee_pg_reference();
	                    comma_required = true;
	                }
	            }
	        }
	        if (incl_urn_list != null && incl_urn_list.length() > 0) {
	            generate_host_file(incl_urn_list);
	        }
	        date = new java.sql.Date(uautDAO.getDBDate().getTime());
	        for (PRT indiv_request: fund_transfer) {
	            indiv_request.setLast_edited_at(date);
	            indiv_request.setPayout_done_date(date);
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	public void generate_host_file(String incl_urn_list){
		try{
			String hashInput = Constants.DEFAULT_OPERATIONS_ID+Constants.HASH_DELIMITER;
			MessageSignatory signatory = new MessageSignatory();
			GenerateHostfileDTO genHost = new GenerateHostfileDTO();
			genHost.setMsg_hash(signatory.generateHashForMessage(hashInput,uautDAO));
			genHost.setInstn_id(Constants.DEFAULT_OPERATIONS_ID);
			genHost.setIncl_urn_list(incl_urn_list);
			genHost.setHash_input(hashInput);
			aatmaRequestsUtil.generateHostFile(genHost , uautDAO);
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@SuppressWarnings("unchecked")
	public void sendNotifForPRT (PRT prt,String notif_id) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(Constants.SCHOOL_BULK_UPLOAD_DF);
			Merchant_Master_Table memt =null;
			if(prt.getStatus().equals(Constants.FUNDS_ADD_REQ_NOTIF) && prt.getEvent_id().equals(AATMAConstants.CASH_IN)){
				logger.info("fpoper notif");
			}else{
				memt = uautDAO.fetchMerchantDetail(prt.getInstn_id());
			}
			org.json.simple.JSONObject json = new org.json.simple.JSONObject();
			json.put("reference", prt.getReference());
			json.put("merch_id", prt.getInstn_id());
			json.put("amount", prt.getTransfer_amount());
			try{
				json.put("inv_date", sdf.format(prt.getInvoice_date()));
			}catch(Exception e){
				e.printStackTrace();
			}
			json.put("amount", prt.getTransfer_amount());
            org.json.simple.JSONArray jarr = new org.json.simple.JSONArray();
            jarr.add(json);
			NotifierDTO notifier = new NotifierDTO();
			notifier.setData(jarr.toJSONString());
			notifier.setId(notif_id);
			NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
			NotifierCoordinateDTO coordinate2 = new NotifierCoordinateDTO();
			if(prt.getStatus().toString().equals(Constants.FUNDS_ADD_REQUEST) && prt.getEvent_id().equals(AATMAConstants.CASH_IN)){
                /* send an email to the operations */
				PropertyUtil propertyUtil = new PropertyUtil();
                String fpEmail = propertyUtil.getPortalProperty(Constants.OPERATIONS_EMAIL);
                String fpMb = propertyUtil.getPortalProperty(Constants.OPERATIONS_MOBILE);
		        coordinate1.setType("E");
		        coordinate1.setId_1(fpEmail);
		        notifier.addCoordinate(coordinate1.toObj());
		        coordinate2.setType("M");
		        coordinate2.setId_1(fpMb);
		        notifier.addCoordinate(coordinate2.toObj());
			}else{
		        coordinate1.setType("U");
		        coordinate1.setId_1(prt.getInstn_id());
		        notifier.addCoordinate(coordinate1.toObj());
		        IIT iit					   = uautDAO.fetchIIT(prt.getInstn_id(), prt.getInstn_id()+Constants.FUNDS_ADD_APPR_WEBHOOK);
		        if(iit!=null){
			        coordinate2.setType("A");
			        coordinate2.setId_1(prt.getInstn_id());
			        coordinate2.setId_2(iit.getInterface_prog_id());
			        notifier.addCoordinate(coordinate2.toObj());
		        }
			}
	        JSONArray notify = new JSONArray();
	        notify.add("notify");
	        notify.add(notifier.toObj());
	        logger.info("json sent to notifier"+notify.toString());
	        JSONArray jsonarr_returned = (JSONArray)SendToNotificationServer(notify.toJSONString());
		    org.json.simple.JSONObject json_data_ret= (org.json.simple.JSONObject) jsonarr_returned.get(1);
		    String respCode = (String)json_data_ret.get("resp_code");
		    logger.info("sent to notifier");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public List<MerchantTender> fetchTender(String merchant_id) {
		//inquireTender(String tender_id, String merchant_id,String reason,String user_id,is_awarded)
		return dbHelperDao.inquireTender(null,merchant_id,Constants.RUNNING,null,Constants.NO);
	}
	public boolean isMerchantExist(String merchant_id) {
		if(merchant_id == null || !CommonUtil.validateInput(merchant_id,TypeConstants.INSTITUTION_LENGTH)){
			return false;
		}
		if(uautDAO.isMerchantAvailable(merchant_id)){
			return true;
		}
		return false;
	}
	public void creatInvoice(TenderInvoiceDTO request) throws PortalException, ParseException, JSONException, JsonProcessingException{
		
		tenderInvoiceHandler.validate(request);
		java.sql.Date date = new java.sql.Date(uautDAO.getDBDate().getTime());
		BidderMasterTable merchant_bidder;
		
		//check application number is provided or not		
		boolean bidder_info_avail = false;
		if(request.getApp_number() == null || request.getApp_number().trim().isEmpty()){
			merchant_bidder =  tenderInvoiceHandler.insertBidderInfo(request,date);
			request.setApp_number(merchant_bidder.getApp_num());
		}else{
			merchant_bidder =  dbHelperDao.getBidderInfo(request.getApp_number());
			bidder_info_avail = true;
		}
		tenderInvoiceHandler.setFileReferences(merchant_bidder,request.getFile_references());
		FMTJoinFCT fee_structure = tenderInvoiceHandler.getFeeStructure(request,merchant_bidder,date);
		
		/*Prepare Process Payment Message and make AATMA Request*/
		ProcessPaymentVO processPaymentVo = tenderInvoiceHandler.createProcessPayment(request,merchant_bidder,fee_structure);
		logger.info("Before process payment"+processPaymentVo);
		aatmaRequestsUtil.processPayment(processPaymentVo, uautDAO);
		logger.info("After process payment"+processPaymentVo);
		request.setResp_code(processPaymentVo.getResponseCode());
		request.setResp_msg(processPaymentVo.getResponseMsg());
		logger.info(processPaymentVo.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_9000));
		ObjectMapper objectmapper = new ObjectMapper(); 
		if(processPaymentVo.getResponseCode().equals(AATMAConstants.RESPONSE_CODE_9000)){//Constants.BANKING_TYPE
			request.setPayment_short_url((new PropertyUtil()).getPortalProperty(Constants.PG_SHORT_URL)+processPaymentVo.getShortPaymentReference());
			request.setPayment_reference(processPaymentVo.getPaymentReference());
			fee_structure.setPayment_reference(processPaymentVo.getPaymentReference());
			fee_structure.setStatus(new Character(processPaymentVo.getStatus()).toString());
			fee_structure.setInvoice_id(processPaymentVo.getReference());
			fee_structure.setShort_url(processPaymentVo.getShortPaymentReference());
			fee_structure.setPayer_details(objectmapper.writeValueAsString(merchant_bidder));
			if(bidder_info_avail == false){
				uautDAO.insertOrUpdateRecord(merchant_bidder,"I");
			}
			uautDAO.insertOrUpdateRecordS2(fee_structure, "I");
		}
	}

	public FMTJoinFCT getFeeStructure(String instn_id, String reference) {
		return dbHelperDao.inquireTenderFee(instn_id,reference);	
	}
	public void sendEasyPayNotif(ConfirmPaymentVO confVo,String email,String notifId){
		
		JSONArray notifCoordinates = new JSONArray();
		NotifierCoordinateDTO coordinate1 = new NotifierCoordinateDTO();
        coordinate1.setType("E");
        coordinate1.setId_1(email);
        notifCoordinates.add(coordinate1.toObj());
		CommonUtil.sendToNotificationServer( com.fonepaisa.portal.common.CommonUtil.createJsonObjFromObj(confVo)
				,notifCoordinates,notifId, null);
	}

	public BPI fetchBpiRec(String urn) {
		return uautDAO.fetchBPIrec(urn);
	}

	public ArrayList<PRT> fethPaymentRequests(String urn) {
		ArrayList<PRT> prtData = uautDAO.fetchPrtRecsForURN(urn);
		for(PRT prt :prtData ) {
			prt.setAddnl_info(uautDAO.fetchAddnlInfo(prt));
		}
		return prtData;
	}
}
