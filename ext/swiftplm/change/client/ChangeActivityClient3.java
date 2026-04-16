package ext.swiftplm.change.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import ext.swiftplm.change.service.ChangeActivityService;
import wt.method.RemoteMethodServer;

public class ChangeActivityClient3 {

	public static void main(String[] args) {

		String problemReportNumber = "10005";

		Class[] paramType = { String.class };
		Object[] params = { problemReportNumber };

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();
		remoteMethodServer.setUserName("wcadmin");
		remoteMethodServer.setPassword("wcadmin");

		try {
			remoteMethodServer.invoke("getChangeActivityByChangeNotice", ChangeActivityService.class.getName(), null,
					paramType, params);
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