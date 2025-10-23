package com.fonepaisa.portal.common;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.hibernate.ScrollMode;
import org.hibernate.ScrollableResults;
import org.hibernate.StatelessSession;
import org.hibernate.jdbc.Work;
import org.json.simple.JSONObject;

import com.fonepaisa.portal.db.core.PSN;
import com.fonepaisa.portal.dto.InquireResultRecDTO;

public class ReportUtil {

	public static void fetchHibernate(PortalSession portalSession){

		portalSession.getCoreSession().doWork(new Work(){

			@Override
			public void execute(Connection connection) throws SQLException {
				StatelessSession statelessSession = portalSession.getCoreSessionFactory().openStatelessSession(connection);
				try {

					ScrollableResults scrollableResults = statelessSession.createQuery("from PSN").scroll(ScrollMode.FORWARD_ONLY);
					int count = 0;
					while (scrollableResults.next()) {
						if (++count > 0 && count % 1000 == 0) {
							System.out.println("Fetched " + count + " entities");
						}
						PSN psn = (PSN) scrollableResults.get()[0];
						//System.out.println("Fetch"+psn.getSessionId());
					}
				} finally {
					statelessSession.close();
				}

			}

		});
		return;
	}
	public static void fetch(PortalSession portalSession){

		portalSession.getCoreSession().doWork(new Work(){

			@Override
			public void execute(Connection connection) throws SQLException {
				Statement statement = connection.createStatement(ResultSet.TYPE_FORWARD_ONLY,  ResultSet.CONCUR_READ_ONLY); 
				statement.setFetchSize(5000);
				ResultSet rs=statement.executeQuery("select * from PSN");
				int count = 0;
				while(rs.next()){
					if (++count > 0 && count % 1000 == 0) {
						System.out.println("Fetched " + count + " entities");
					}
				}

			}

		});
		return;
	}
	
}
