package ext.swiftplm.change.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import ext.swiftplm.change.service.ChangeActivityService;
import wt.method.RemoteMethodServer;

public class ChangeActivityClient {

	public static void main(String[] args) {

		String containerName = "Gearbox Assembly";
		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM/wt.pdmlink.PDMLinkProduct=" + containerName;
		String folderPath = "/Default";

		String changeNoticeNumber = "10005";
		// String problemReportType = "wt.change2.WTChangeRequest2";
		String changeActivityName = "sachin_change_activity_002";
		String changeActivityDescription = "This is description for change activity";

		Class[] paramType = { String.class, String.class, String.class, String.class, String.class };
		Object[] params = { changeNoticeNumber, changeActivityName, changeActivityDescription, containerPath,
				folderPath };

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();
		remoteMethodServer.setUserName("wcadmin");
		remoteMethodServer.setPassword("wcadmin");

		try {

			remoteMethodServer.invoke("createChangeActivity", ChangeActivityService.class.getName(), null, paramType,
					params);

			System.out.println("Change Activity created successfully.");

		} catch (InvocationTargetException e) {

			// Actual exception thrown from server side
			Throwable rootCause = e.getTargetException();

			System.out.println("Server-side error occurred: " + rootCause.getMessage());
			System.out.println("========================");
			rootCause.printStackTrace(); // keep for now, replace with logger later

		} catch (RemoteException e) {

			System.out.println("Remote communication failed. Check server connectivity.");
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();

		} catch (RuntimeException e) {
			System.out.println("Unexpected runtime error: " + e.getMessage());
			e.printStackTrace();
		}
	}

}