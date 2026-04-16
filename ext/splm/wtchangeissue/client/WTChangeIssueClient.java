package ext.splm.wtchangeissue.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import ext.splm.wtchangeissue.service.WTChangeIssueService;
import wt.method.RemoteMethodServer;

public class WTChangeIssueClient {

	public static void main(String[] args) {

		String containerName = "Gearbox Assembly";
		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM/wt.pdmlink.PDMLinkProduct=" + containerName;
		String folderPath = "/Default/ChangeIssue_101";

		String wtChangeIssueName = "balaji_change_issue_002";
		String wtChangeIssueDescription = "This is description for change issue";

		String wtChangeIssueNumber = "124456";

		Class[] paramType = { String.class, String.class, String.class, String.class, String.class };
		Object[] params = {wtChangeIssueNumber, wtChangeIssueName, wtChangeIssueDescription, containerPath, folderPath };

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();
		remoteMethodServer.setUserName("wcadmin");
		remoteMethodServer.setPassword("wcadmin");

		try {

			remoteMethodServer.invoke("createWTChangeIssue", WTChangeIssueService.class.getName(), null, paramType,
					params);

		} catch (InvocationTargetException e) {

			// Actual exception thrown from server side
			Throwable rootCause = e.getTargetException();

			System.out.println("Error: " + rootCause.getMessage());
			rootCause.printStackTrace();

		} catch (RemoteException e) {
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();

		}

		System.out.println("change issue created successfully.");
	}
}