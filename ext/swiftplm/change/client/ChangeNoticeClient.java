package ext.swiftplm.change.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import ext.swiftplm.change.service.ChangeNoticeService;
import wt.method.RemoteMethodServer;

public class ChangeNoticeClient {

	public static void main(String[] args) {

		String containerName = "Gearbox Assembly";
		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM/wt.pdmlink.PDMLinkProduct=" + containerName;
		String folderPath = "/Default/ChangeNotice_101";

		String changeRequestNumber = "10006";
		// String problemReportType = "wt.change2.WTChangeRequest2";
		String changeNoticeName = "balaji_change_notice_001";
		String changeNoticeDescription = "This is description for change notice";

		Class[] paramType = { String.class, String.class, String.class, String.class, String.class };
		Object[] params = { changeRequestNumber, changeNoticeName, changeNoticeDescription, containerPath, folderPath };

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();
		remoteMethodServer.setUserName("wcadmin");
		remoteMethodServer.setPassword("wcadmin");

		try {

			remoteMethodServer.invoke("createChangeNotice", ChangeNoticeService.class.getName(), null, paramType,
					params);

			System.out.println("Change Notice created successfully.");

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