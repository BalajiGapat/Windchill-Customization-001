package ext.swiftplm.document.client;

import ext.swiftplm.document.service.DocumentService4;
import wt.doc.WTDocument;
import wt.method.RemoteMethodServer;

public class DocumentClient4 {

	public static void main(String[] args) {

		System.out.println("===>> " + DocumentService4.class.getName());

		RemoteMethodServer rms = RemoteMethodServer.getDefault();

		rms.setUserName("wcadmin");
		rms.setPassword("wcadmin");

		String docNumber = "DOCS_0000220069";
		String lifecycleState="INWORK";

		Class[] paramTypes = { String.class, String.class };
		Object[] params = { docNumber, lifecycleState };

		try {
			WTDocument result = (WTDocument) rms.invoke("getDocumentByNumber", DocumentService4.class.getName(), null,
					paramTypes, params);

			System.out.println(result);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
