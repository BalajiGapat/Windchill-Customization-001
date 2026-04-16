package ext.swiftplm.change.service;

import java.rmi.RemoteException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Vector;

import org.apache.commons.lang3.StringUtils;

import com.ptc.core.richtext.HTMLText;

import ext.swiftplm.exception.InvalidInputException;
import ext.swiftplm.exception.UserNotFoundException;
import wt.admin.AdminDomainRef;
import wt.change2.Category;
import wt.change2.ChangeHelper2;
import wt.change2.ChangeProcessLink;
import wt.change2.ChangeRequest2;
import wt.change2.WTChangeIssue;
import wt.change2.WTChangeRequest2;
import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.method.RemoteAccess;
import wt.query.QueryException;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class ChangeRequestService implements RemoteAccess {

	public static WTChangeRequest2 createChangeRequest(String problemReportNumber, String changeRequestName,
			String changeRequestDescription, String containerPath, String folderPath)
			throws WTException, InvalidInputException, UserNotFoundException, RemoteException {

		try {

			WTChangeIssue problemReport = getPRByNumber(problemReportNumber);
			System.out.println("problemReport: ============>> " + problemReport);
			System.out.println("problemReport getName: ============>> " + problemReport.getName());
			System.out.println("problemReport getIdentity: ============>> " + problemReport.getIdentity());
			System.out
					.println("problemReport getDisplayIdentity: ============>> " + problemReport.getDisplayIdentity());

			validateChangeRequestName(changeRequestName);

			// Establish Windchill session
			establisSession();

			// Get Container Reference
			WTContainerRef containerReference = getContainerReference(containerPath);

			// Initialize the object
			WTChangeRequest2 changeRequest = WTChangeRequest2.newWTChangeRequest2(changeRequestName);

			// Set Container -> Must be done before Folder
			changeRequest.setContainerReference(containerReference);

			// Set System Attribute
			setSystemAttributes(changeRequest, changeRequestDescription);

			// Set Folder Location
			Folder folder = getOrCreateFolder(folderPath, containerReference);
			assignFolder(changeRequest, folder);

			// Save Problem Report
			System.out.println("change request created successfuly.");
			// Save the Change Request first
			changeRequest = (WTChangeRequest2) PersistenceHelper.manager.save(changeRequest);

			// If you passed the PR object into this method as a parameter:
			if (problemReport != null) {
				linkProblemReporttoChangeRequest(changeRequest, problemReport);
			}

			return changeRequest;
		} catch (WTException e) {
			throw new WTException(e, "Failed to create Problem Report. Reason: " + e.getLocalizedMessage());
		} catch (WTPropertyVetoException e) {
			throw new WTException(e, "Validation failed during document creation.");
		}

	}

	private static void validateChangeRequestName(String changeRequestName) throws InvalidInputException {
		if (StringUtils.isEmpty(changeRequestName))
			throw new InvalidInputException("Please provide a valid change request name.", null);
	}

	private static void establisSession() throws WTException {
		String currentUser = SessionHelper.manager.getPrincipal().getName();
		System.out.println("Executing as user: " + currentUser);
	}

	private static WTContainerRef getContainerReference(String containerPath) throws WTException {
		return WTContainerHelper.service.getByPath(containerPath);
	}

	private static Folder getOrCreateFolder(String folderPath, WTContainerRef containerReference) throws WTException {

		Folder folder;

		try {
			// Try to get existing folder
			folder = FolderHelper.service.getFolder(folderPath, containerReference);
		} catch (Exception e) {

			System.out.println("Folder not found. Creating path: " + folderPath);

			// Unsupported API -> do not use it
			// folder = FolderHelper.service.saveFolderPath(folderPath, containerRef);

			// Get the domain from the container (Required for the supported method)
			AdminDomainRef domainRef = containerReference.getReferencedContainer().getDomainRef();

			folder = FolderHelper.service.createSubFolder(folderPath, domainRef, containerReference);

			System.out.println("Successfully created folder: " + folder.getName());
		}

		return folder;
	}

	private static void assignFolder(ChangeRequest2 changeRequest, Folder folder) throws WTException {
		WTValuedMap map = new WTValuedHashMap();
		map.put(changeRequest, folder);
		FolderHelper.assignLocations(map);
	}

	private static void setSystemAttributes(ChangeRequest2 changeRequest, String changeRequestDescription)
			throws WTPropertyVetoException {

		if (StringUtils.isNotEmpty(changeRequestDescription)) {
			// changeIssue.setDescription(problemReportDescription);
			changeRequest.setLongDescription(HTMLText.newHTMLText(changeRequestDescription));
		}

		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 7);
		Timestamp timestamp = new Timestamp(cal.getTimeInMillis());
		changeRequest.setResolutionDate(timestamp);
		changeRequest.setCategory(Category.COST_REDUCTION);
		changeRequest.setNeedDate(timestamp);

	}

	public static void linkProblemReporttoChangeRequest(WTChangeRequest2 changeRequest, WTChangeIssue problemReport)
			throws WTException {

		// 1. Create a Vector (required by ChangeService2)
		Vector<WTChangeIssue> prVector = new Vector<>();
		prVector.add(problemReport);

		/*
		 * 2. Use ChangeProcessLink with the correct parameters: (Link Class, Parent
		 * Item, Vector of Child Items)
		 */
		try {
			ChangeHelper2.service.storeAssociations(ChangeProcessLink.class, changeRequest, prVector);
			System.out.println("==============Link successfully created between CR and PR.==================");
		} catch (WTException e) {
			System.out.println("*******************Link Not created between CR and PR.****************");
			e.printStackTrace();
			throw e;
		}

	}

	public static WTChangeIssue getPRByNumber(String number) throws WTException {

		if (number == null || number.trim().isEmpty()) {
			return null;
		}

		try {

			QuerySpec qs = new QuerySpec(WTChangeIssue.class);

			qs.appendWhere(new SearchCondition(WTChangeIssue.class, WTChangeIssue.NUMBER, SearchCondition.EQUAL,
					number.toUpperCase()), new int[] { 0 });

			QueryResult results = PersistenceHelper.manager.find((wt.pds.StatementSpec) qs);

			if (results != null && results.hasMoreElements()) {
				return (WTChangeIssue) results.nextElement();
			}

			// 🔴 Throw exception if not found
			throw new WTException("No WTChangeIssue found for number: " + number);

		} catch (QueryException e) {
			System.out.println("Error executing QuerySpec for number: " + number);
			throw new WTException(e);

		} catch (WTException e) {
			System.out.println("Windchill error while fetching PR: " + number);
			throw e;
		}
	}

}
