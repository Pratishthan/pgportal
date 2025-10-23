package com.fonepaisa.fpportal.branch;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

import com.opencsv.CSVReader;

public class TranConvertClass {

	public static JSONObject startRead(String fileName) throws IOException, JSONException {
		CSVReader csvReader = new CSVReader(new FileReader(fileName));
		List<?> content = csvReader.readAll();
		csvReader.close();
		JSONObject jo=getTranJson(content);
		return jo;
	}
	public static JSONObject getTranJson(List<?> list) throws JSONException
	{
		String branch_event_id = "";
		String branch_event="";
		String branch_transaction_date = "";
		String branch_event_metadata="";
		String branch_user_id = "";
		String branch_refer_type="";
		String branch_credits="";
		JSONObject jo1=null;
		JSONObject jo2=null;
		JSONObject jo3=null;

		String[] row = null;
		Object ob;
		jo3=new JSONObject();
		for(int i=1;i<list.size();i++)
		{
			ob=list.get(i);
			row=(String[]) ob;
			branch_event_id=row[2].toString();
			branch_event=row[3].toString();
			branch_transaction_date=row[1].toString();
			branch_event_metadata=row[4].toString();
			branch_refer_type=row[11].toString();
			branch_user_id=row[6].toString();
			branch_credits=	row[8].toString();	
			jo1= new JSONObject();
			jo2=new JSONObject();
			if(branch_event.equals("Evt_Start"))
			{
				if(branch_refer_type.equals("REFERRED_USER"))
				{
					jo1.put("branch_event", branch_event);
					jo1.put("branch_transaction_date", branch_transaction_date);
					jo1.put("branch_event_metadata", branch_event_metadata);
					jo1.put("branch_refer_type", branch_refer_type);
					jo1.put("branch_user_id",branch_user_id);
					jo1.put("branch_event_id", branch_event_id);
					jo1.put("branch_credits",branch_credits);
					jo2=getReferring_USER(list, branch_event_id);
					jo1.put("extra_info", jo2);		
					jo3.put(branch_event_id+"_"+branch_user_id, jo1);
				}
				else if(branch_refer_type.equals("REFERRING_USER"))
				{
					jo1.put("branch_event", branch_event);
					jo1.put("branch_transaction_date", branch_transaction_date);
					jo1.put("branch_event_metadata", branch_event_metadata);
					jo1.put("branch_refer_type", branch_refer_type);
					jo1.put("branch_user_id",branch_user_id);
					jo1.put("branch_event_id", branch_event_id);
					jo1.put("branch_credits",branch_credits);
					jo2=getReferred_USER(list, branch_event_id);
					jo1.put("extra_info", jo2);
					jo3.put(branch_event_id+"_"+branch_user_id, jo1);
				}
				else
				{
					
				}
			}
			else
			{
				jo1.put("branch_event", branch_event);
				jo1.put("branch_transaction_date", branch_transaction_date);
				jo1.put("branch_event_metadata", branch_event_metadata);
				jo1.put("branch_refer_type", branch_refer_type);
				jo1.put("branch_user_id",branch_user_id);
				jo1.put("branch_event_id", branch_event_id);
				jo1.put("branch_credits",branch_credits);
				jo2=new JSONObject();
				jo1.put("extra_info", jo2);
				jo3.put(branch_event_id+"_"+branch_user_id, jo1);
			}
		}
		return jo3;	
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

/*		0			  |		   1		  |	       2	  	 |   3	  |	  	  4		    |	  	  5			   |           6		   |	 7	  |	  8	   |			9			  |	   10	  |			  11	
credit_transaction_id | transaction_date  |	branch_event_id  |	event |  event_metadata | 	branch_identity_id |	developer_identity |	type  |	amount |	branch_reward_rule_id |	frequency |	reward_rule_destination
*/