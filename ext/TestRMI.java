package ext;

import wt.method.RemoteMethodServer;

public class TestRMI {

	public static void main(String[] args) throws Exception {

		String oid = null;
//		String oid = "OR:wt.change2.WTChangeOrder2:39218907  45";
		String filePath = "E:\\PTC\\ECo1.htm";

		RemoteMethodServer rms = RemoteMethodServer.getDefault();

		rms.setUserName("wcadmin");
		rms.setPassword("wcadmin");

		rms.invoke("sendEmail", "ext.ECNSummaryEmail", null, new Class[] { String.class, String.class },
				new Object[] { oid, filePath });

		System.out.println("RMI call executed successfully.");
	}
}