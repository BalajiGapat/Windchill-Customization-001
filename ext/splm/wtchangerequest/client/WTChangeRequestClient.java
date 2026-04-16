package ext.splm.wtchangerequest.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import ext.splm.wtchangerequest.service.WTChangeRequestService;
import wt.method.RemoteMethodServer;

public class WTChangeRequestClient {

	public static void main(String[] args) {

		String containerName = "Gearbox Assembly";
		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM/wt.pdmlink.PDMLinkProduct=" + containerName;
		String folderPath = "/Default/ChangeRequest_101";

		String wtChangeRequestName = "balaji_change_request_002";
		String wtChangeRequestDescription = "This is description for WTChangeRequest";

		Class[] paramType = { String.class, String.class, String.class, String.class };
		Object[] params = { wtChangeRequestName, wtChangeRequestDescription, containerPath, folderPath };

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();
		remoteMethodServer.setUserName("wcadmin");
		remoteMethodServer.setPassword("wcadmin");

		try {

			remoteMethodServer.invoke("createWTChangeRequest", WTChangeRequestService.class.getName(), null, paramType,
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

		System.out.println("WTChangeRequest created successfully.");
	}
}