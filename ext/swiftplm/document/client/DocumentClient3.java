package ext.swiftplm.document.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import wt.method.RemoteMethodServer;

public class DocumentClient3 {

	public static void main(String[] args) throws Exception {

		String result = null;
		try {

			RemoteMethodServer rms = RemoteMethodServer.getDefault();

			// ✅ VERY IMPORTANT
			rms.setUserName("wcadmin");
			rms.setPassword("wcadmin");

			String containerName = "Gearbox Assembly";
			String folderPath = "/Default/document_105";
			String documentName = "balaji_docs_012";

			String softTypeName = "WCTYPE|wt.doc.WTDocument|com.swiftplm.balaji_document001";
			//String softTypeName = "com.swiftplm.balaji_document001";

			String lifecycleName = "my_lc_setup_participant_001";
			String lifecycleState = "INWORK"; // UNDERREVIEW
			
			String targetRevision="3";
			String targetIteration="2";

			String primaryPath = "C:/cstm_windchill_load_primary/MSSQL_101.sql";
			String attachment1Path = "C:/cstm_windchill_load_secondary/file101.txt";

			Class[] paramTypes = { String.class, String.class, String.class, String.class, String.class, String.class, String.class, String.class,
					String.class, String.class };

			Object[] params = { containerName, folderPath, documentName, softTypeName, lifecycleName, lifecycleState, targetRevision, targetIteration,
					primaryPath, attachment1Path };

			result = (String) rms.invoke("createDocument", "ext.swiftplm.document.service.DocumentService3", null,
					paramTypes, params);

		} catch (InvocationTargetException e) {
			// Essential: Unwrap the Windchill Server error
			Throwable serverError = e.getTargetException();
			System.err.println("ERROR: Server-side logic failed.");
			serverError.printStackTrace();
		} catch (RemoteException e) {
			System.err.println("ERROR: Unable to invoke remote method.");
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("ERROR: An unexpected client error occurred.");
			e.printStackTrace();
		}

		System.out.println(result);

	}
}
