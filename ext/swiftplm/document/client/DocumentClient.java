package ext.swiftplm.document.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import wt.method.RemoteMethodServer;

public class DocumentClient {

	private static final String USERNAME = "wcadmin";
	private static final String PASSWORD = "wcadmin";
	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentClient.class);

	public static void main(String[] args) throws RemoteException {

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();

		remoteMethodServer.setUserName(USERNAME);
		remoteMethodServer.setPassword(PASSWORD);

		String productName = "Gearbox Assembly";
		String folderPath = "/Default/document_101";
		String documentName = "balaji_docs_004";

		Class[] paramTypes = { String.class, String.class, String.class };
		Object[] params = { productName, folderPath, documentName };

		String response = null;
		try {
			response = (String) remoteMethodServer.invoke("createDocument",
					"ext.swiftplm.document.service.DocumentService", null, paramTypes, params);
		} catch (RemoteException e) {
			throw new RemoteException("Remote connection failed while creating document for product: " + productName,
					e);
		} catch (InvocationTargetException e) {
			Throwable cause = e.getCause();
			throw new RuntimeException("Document creation failed for product: " + productName + " | Reason: "
					+ (cause != null ? cause.getMessage() : "Unknown error"), cause);
		}

		// LOGGER.info("response: {}", response);
		System.out.println("response: " + response);

	}

}