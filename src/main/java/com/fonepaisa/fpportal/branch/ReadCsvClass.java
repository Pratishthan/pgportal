/*this class is not used for now*/
package com.fonepaisa.fpportal.branch;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

import com.opencsv.CSVReader;
public class ReadCsvClass 
{
/*		0			  |		   1		  |	       2	  	 |   3	  |	  	  4		    |	  	  5			   |           6		   |	 7	  |	  8	   |			9			  |	   10	  |			  11	
credit_transaction_id | transaction_date  |	branch_event_id  |	event |  event_metadata | 	branch_identity_id |	developer_identity |	type  |	amount |	branch_reward_rule_id |	frequency |	reward_rule_destination
*/

public static JSONObject getCreditsJson(String fileName) throws JSONException, IOException
{
	CSVReader csvReader = new CSVReader(new FileReader(fileName));
	List<?> lst = csvReader.readAll();
	
	String user_id="-";
	String user_cre="-";
	String referring_user_id="-";
	String referred_user_id="-";
	String referring_user_cre="-";
	String referred_user_cre="-";
	String referrer_type="-";
	String branch_event_id = "-";
	String evtTimestamp = "-";
	String event_type="-";
	String event_metadata="-";
	
	JSONObject jo=new JSONObject();
	JSONObject jo1=null;
	JSONObject jo2=null;
	
	String[] row = null;
	Object ob;
	for(int i=1;i<lst.size();i++)
	{
		ob=lst.get(i);
		row=(String[]) ob;
		branch_event_id=row[2].toString();
		jo1= new JSONObject();
		jo2= new JSONObject();
		if(row[3].toString().equals("Evt_Start"))
		{
			if(row[11].toString().equals("REFERRED_USER"))
			{
				referred_user_id=row[6].toString();
				referred_user_cre=row[8].toString();
				referrer_type=new JSONObject(row[4].toString()).get("referrer_type").toString();
				evtTimestamp=row[1].toString();
				event_metadata=row[4].toString();
				event_type=row[3].toString();
				user_id="-";
				user_cre="-";
				jo1.put("event_type", event_type);
				jo1.put("user_id", user_id);
				jo1.put("user_cre", user_cre);
				jo1.put("transaction_date", evtTimestamp);
				jo1.put("event_metadata", event_metadata);
				jo1.put("transaction_date", evtTimestamp);
				jo1.put("referred_user_id", referred_user_id);
				jo1.put("referred_user_cre", referred_user_cre);		
				jo1.put("referrer_type", referrer_type);		
				
				jo2=getReferring_USER(lst,branch_event_id);
				
				referring_user_id=jo2.get("referring_user_id").toString();
				referring_user_cre=jo2.get("referring_user_cre").toString();
				jo1.put("referring_user_id", referring_user_id);
				jo1.put("referring_user_cred", referring_user_cre);
				
			}
			else if(row[11].toString().equals("REFERRING_USER"))
			{
				referring_user_id=row[6].toString();
				referring_user_cre=row[8].toString();
				referrer_type=new JSONObject(row[4].toString()).get("referrer_type").toString();
				evtTimestamp=row[1].toString();
				event_metadata=row[4].toString();
				event_type=row[3].toString();
				user_id="-";
				user_cre="-";
				
				jo1.put("event_type", event_type);
				jo1.put("user_id", user_id);
				jo1.put("user_cre", user_cre);
				jo1.put("transaction_date", evtTimestamp);
				jo1.put("event_metadata", event_metadata);
				jo1.put("referring_user_id", referring_user_id);
				jo1.put("referring_user_cre", referring_user_cre);
				jo1.put("referrer_type", referrer_type);
				jo2=getReferred_USER(lst,branch_event_id);				
				referred_user_id=jo2.get("referred_user_id").toString();
				referred_user_cre=jo2.get("referred_user_cre").toString();

				jo1.put("referred_user_id", referred_user_id);
				jo1.put("referred_user_cre", referred_user_cre);
			}
		}
		
		else if(row[8] != null && !row[8].isEmpty())
		{
			if( Integer.parseInt(row[8]) > 0)
			{	
			referred_user_id="-";
			referred_user_cre="-";
			referring_user_id="-";
			referring_user_cre="-";
			referrer_type="-";
			user_id=row[6].toString();
			user_cre=row[8].toString();
			event_type=row[3].toString();
			evtTimestamp=row[1].toString();
			event_metadata=row[4].toString();

			jo1.put("event_type", event_type);
			jo1.put("referred_user_id", referred_user_id);
			jo1.put("referred_user_cre", referred_user_cre);		
			jo1.put("referring_user_id", referring_user_id);
			jo1.put("referring_user_cre", referring_user_cre);		
			jo1.put("referrer_type", referrer_type);		
			jo1.put("user_id", user_id);
			jo1.put("user_cre", user_cre);
			jo1.put("event_metadata", event_metadata);
			jo1.put("transaction_date", evtTimestamp);
			}
		}
		if(jo1.length()!=0)
		{	
		jo.put(branch_event_id, jo1);
		}
	}
	csvReader.close();
return jo;
}
public static JSONObject getReferring_USER(List<?> lst,String b_evt_id) throws JSONException
{
	JSONObject jo=null;
	String[] row = null;
	Object ob;
	for(int i=0;i<lst.size();i++)
	{
		ob=lst.get(i);
		row=(String[]) ob;
		if(row[11].toString().equals("REFERRING_USER") && row[2].toString().equals(b_evt_id))
		{
				String referring_user_id = row[6].toString();
				String referring_user_cre = row[8].toString();
				jo=new JSONObject();
				jo.put("referring_user_id", referring_user_id);
				jo.put("referring_user_cre", referring_user_cre);
		}
	}
if(jo.equals(null))
{
	return null;
	}
else return jo;
}

public static JSONObject getReferred_USER(List<?> lst,String b_evt_id) throws JSONException
{
	JSONObject jo=null;
	String[] row = null;
	Object ob;
	for(int i=0;i<lst.size();i++)
	{
		ob=lst.get(i);
		row=(String[]) ob;
		if(row[11].toString().equals("REFERRED_USER") && row[2].toString().equals(b_evt_id))
		{
				String referred_user_id = row[6].toString();
				String referred_user_cre = row[8].toString();
				jo=new JSONObject();
				jo.put("referred_user_id", referred_user_id);
				jo.put("referred_user_cre", referred_user_cre);
		}
	}
if(jo.equals(null))
{
	return null;
	}
else return jo;
}
}