package com.fonepaisa.portal.common;



import org.apache.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Component;


@Component
public class PortalSession {
	static Logger log = Logger.getLogger(PortalSession.class);
	private JSONObject attributes;
	public static final String LOG_SESSION = "__log_session_id__";
	public static final String HTTP_SESSION = "http";
	public static final String MESSAGE_NAME = "msg";
    public static final String DATA = "data";
	public static final String ACTION = "action";
	public static final String EVENT_ID = "event_id";
	public static final String ADDITIONAL_INFO = "__addnl_info";
	public static final String FORMAT = "__format__";
	public static final String MAKER_MSG = "__maker_msg__";
	public static final String VERIFY = "__verify__";
	public static final String VERIFIER_MSG = "__verifier_msg__";
	public static final String VERIFY_SESSION = "__verify_session__";
	public static final String META_DATA = "__meta_data__";
	public static final String FILE_MANAGER = "__file_manager__";
	public static final String DOWNLOAD_FILE_PATH = "__download_file_path__";
	public static final String RPT_HEADER = "__report_header__";
	public static final String RPT_KEYS = "__report_keys__";
	public static final String SUBJECT = "__subject__";
	public static final String RPT_EXPIRY = "__rpt_expiry__";
	public static final String POST_VERIFICATION_STEP = "__post_verification__";
	public static final String MAKER_REQUIRED = "__maker_reqd__";
	public static final String APP_META_DATA = "app_meta";
	public JSONObject getAttributes() {
		return attributes;
	}
	public void setAttributes(JSONObject attributes) {
		this.attributes = attributes;
	}
	private Session getCurrentSession(String key) {
		SessionFactory sessionFactory =  (SessionFactory) attributes.get(key);
		Session session=sessionFactory.getCurrentSession();
		log.info("HIBERNATE SESSION"+ session.toString());
		return session;
	}
	public Session getCoreSession() {
		return getCurrentSession(FrameWorkConstants.CORE_SESSION_FACTORY);
	}
	public Session getLeadsSession() {
		return getCurrentSession(FrameWorkConstants.LEADS_SESSION_FACTORY);
	}
	public Session getWarehouseSession() {
		return getCurrentSession(FrameWorkConstants.DWH_SESSION_FACTORY);
	}
	public SessionFactory getCoreSessionFactory() {
		return (SessionFactory) attributes.get(FrameWorkConstants.CORE_SESSION_FACTORY);
	}
	public SessionFactory getLeadsSessionFactory() {
		return (SessionFactory) attributes.get(FrameWorkConstants.LEADS_SESSION_FACTORY);
	}
	public SessionFactory getWarehouseSessionFactory() {
		return (SessionFactory) attributes.get(FrameWorkConstants.DWH_SESSION_FACTORY);
	}
	public Session getSession(String schema_name) {
		if(schema_name.equals(FrameWorkConstants.CORE_SESSION_FACTORY)){
			return getCoreSession();
		}else if(schema_name.equals(FrameWorkConstants.LEADS_SESSION_FACTORY)){
			return getLeadsSession();
		}else if(schema_name.equals(FrameWorkConstants.DWH_SESSION_FACTORY)){
			return getWarehouseSession();
		}else{
			return null;
		}
	}
	
	public Object getMesgData(){
		
		 return getAttributes().get(PortalSession.DATA);
	}
	public void setData(Object ioMsg){
		this.getAttributes().put(PortalSession.DATA,ioMsg);
		
	}
	public void setRemarks(String ioMsg){
		this.getAttributes().put(PortalSession.ADDITIONAL_INFO,ioMsg.substring(0,Math.min(ioMsg.length(),TypeConstants.REMARKS_LENGTH)));
		
	}
	public String getRemarks(){
		return (String) this.getAttributes().get(PortalSession.ADDITIONAL_INFO);
		
	}
	public String getAction(){
		String action=(String) this.getAttributes().get(PortalSession.ACTION);
		if (action == null){
			action="";
		}
		return action;
	}
	public void storeObject(String key,Object value){
		this.getAttributes().put(key, value);
	}
	public Object getObject(String key){
		return this.getAttributes().get(key);
	}
	public boolean hasObject(String key){
		return this.getAttributes().containsKey(key);
	}
	public void reset(String msgName, String action) {
		if (msgName != null){
			this.getAttributes().put(PortalSession.MESSAGE_NAME,msgName);	
		}
		if(action != null){
			this.getAttributes().put(PortalSession.ACTION,action);	
		}
		
	}
	public void setMetaData(JSONObject metaData){
		this.getAttributes().put(PortalSession.META_DATA,metaData);
	}
	public JSONObject getMetaData(){
		return (JSONObject) this.getAttributes().get(PortalSession.META_DATA);
	}
	public JSONObject getAppMetaData(){
		if(this.getAttributes().containsKey(PortalSession.META_DATA)) {
			if(((JSONObject) this.getAttributes().get(PortalSession.META_DATA)).containsKey(APP_META_DATA)) {
				return (JSONObject) ((JSONObject) this.getAttributes().get(PortalSession.META_DATA)).get(APP_META_DATA);
			}
		}
		return null;
	}
}
