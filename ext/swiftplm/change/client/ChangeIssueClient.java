package ext.swiftplm.change.client;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import ext.swiftplm.change.service.ChangeIssueService;
import wt.method.RemoteMethodServer;

public class ChangeIssueClient {

	public static void main(String[] args) {

		String containerName = "Gearbox Assembly";
		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM/wt.pdmlink.PDMLinkProduct=" + containerName;
		String folderPath = "/Default/ProblemReports_101";

		String problemReportType = "wt.change2.WTChangeIssue";
		String problemReportName = "balajie_problem_report_001";
		String problemReportDescription = "This is description for problem report";

		Class[] paramType = { String.class, String.class, String.class, String.class, String.class };
		Object[] params = { problemReportType, problemReportName, problemReportDescription, containerPath, folderPath };

		RemoteMethodServer remoteMethodServer = RemoteMethodServer.getDefault();
		remoteMethodServer.setUserName("wcadmin");
		remoteMethodServer.setPassword("wcadmin");

		try {

			remoteMethodServer.invoke("createProblemReport", ChangeIssueService.class.getName(), null, paramType,
					params);

			System.out.println("Problem Report created successfully.");

		} catch (InvocationTargetException e) {

			// Actual exception thrown from server side
			Throwable rootCause = e.getTargetException();

			System.out.println("Server-side error occurred: " + rootCause.getMessage());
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