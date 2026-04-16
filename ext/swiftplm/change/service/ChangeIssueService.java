
package ext.swiftplm.change.service;

import java.rmi.RemoteException;
import java.sql.Timestamp;
import java.util.Calendar;

import org.apache.commons.lang3.StringUtils;

import com.ptc.core.richtext.HTMLText;

import ext.swiftplm.exception.InvalidInputException;
import ext.swiftplm.exception.UserNotFoundException;
import wt.admin.AdminDomainRef;
import wt.change2.Category;
import wt.change2.ChangeHelper2;
import wt.change2.ChangeIssue;
import wt.change2.IssuePriority;
import wt.change2.WTChangeIssue;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.method.RemoteAccess;
import wt.org.OrganizationServicesHelper;
import wt.org.WTPrincipalReference;
import wt.org.WTUser;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class ChangeIssueService implements RemoteAccess {

	public static ChangeIssue createProblemReport(String problemReportType, String problemReportName,
			String problemReportDescription, String containerPath, String folderPath)
			throws WTException, RemoteException, InvalidInputException, UserNotFoundException {

		try {

//			validateProblemReportType(problemReportType);
			validateProblemReportName(problemReportName);

			establisSession();

			WTContainerRef containerReference = getContainerReference(containerPath);

			WTChangeIssue changeIssue = WTChangeIssue.newWTChangeIssue();
			changeIssue.setContainerReference(containerReference);

//			TypeDefinitionReference typeDefinitionReference = TypedUtilityServiceHelper.service
//					.getTypeDefinitionReference(problemReportType);
//
//			if (typeDefinitionReference == null) {
//				throw new WTException("Invalid problem report type: " + problemReportType);
//			}

//			changeIssue.setTypeDefinitionReference(typeDefinitionReference);
			changeIssue.setName(problemReportName);

			setSystemAttributes(changeIssue, problemReportDescription);

			Folder folder = getOrCreateFolder(folderPath, containerReference);
			assignFolder(changeIssue, folder);

			System.out.println("Problem Report created successfully.");

			return (ChangeIssue) ChangeHelper2.service.saveChangeIssue(changeIssue);

		} catch (InvalidInputException | UserNotFoundException e) {
			// Business exceptions → pass as-is
			throw e;

		} catch (WTPropertyVetoException e) {
			System.out.println("Validation error: " + e.getMessage());
			throw new WTException(e, "Validation failed while creating Problem Report.");

		} catch (WTException e) {
			System.out.println("Windchill error: " + e.getMessage());
			throw e; // no re-wrapping same exception unnecessarily

		}
//		catch (RemoteException e) {
//			System.out.println("Remote error: " + e.getMessage());
//			throw e; // let client handle connectivity issues
//		}
	}

	// ================= VALIDATION =================

//	private static void validateProblemReportType(String problemReportType) throws InvalidInputException {
//
//		if (StringUtils.isEmpty(problemReportType)) {
//			throw new InvalidInputException("Please provide a valid problem report type.", null);
//		}
//	}

	private static void validateProblemReportName(String problemReportName) throws InvalidInputException {

		if (StringUtils.isEmpty(problemReportName)) {
			throw new InvalidInputException("Please provide a valid problem report name.", null);
		}
	}

	// ================= SESSION =================

	private static void establisSession() throws WTException {
		String currentUser = SessionHelper.manager.getPrincipal().getName();
		System.out.println("Executing as user: " + currentUser);
	}

	// ================= CONTAINER =================

	private static WTContainerRef getContainerReference(String containerPath) throws WTException {

		WTContainerRef ref = WTContainerHelper.service.getByPath(containerPath);

		if (ref == null) {
			throw new WTException("Invalid container path: " + containerPath);
		}

		return ref;
	}

	// ================= FOLDER =================

	private static Folder getOrCreateFolder(String folderPath, WTContainerRef containerReference) throws WTException {

		try {
			return FolderHelper.service.getFolder(folderPath, containerReference);

		} catch (Exception e) {

			System.out.println("Folder not found. Creating path: " + folderPath);

			AdminDomainRef domainRef = containerReference.getReferencedContainer().getDomainRef();

			Folder folder = FolderHelper.service.createSubFolder(folderPath, domainRef, containerReference);

			System.out.println("Successfully created folder: " + folder.getName());

			return folder;
		}
	}

	private static void assignFolder(ChangeIssue changeIssue, Folder folder) throws WTException {

		WTValuedMap map = new WTValuedHashMap();
		map.put(changeIssue, folder);
		FolderHelper.assignLocations(map);
	}

	// ================= ATTRIBUTES =================

	private static void setSystemAttributes(ChangeIssue changeIssue, String problemReportDescription)
			throws WTException, WTPropertyVetoException, UserNotFoundException {

		if (StringUtils.isNotEmpty(problemReportDescription)) {
			changeIssue.setLongDescription(HTMLText.newHTMLText(problemReportDescription));
		}

		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 7);
		Timestamp timestamp = new Timestamp(cal.getTimeInMillis());

		changeIssue.setResolutionDate(timestamp);
		changeIssue.setIssuePriority(IssuePriority.HIGH);
		changeIssue.setCategory(Category.COST_REDUCTION);
		changeIssue.setNeedDate(timestamp);

		WTUser user = OrganizationServicesHelper.manager.getUser("rohit");

		if (user == null) {
			throw new UserNotFoundException("User 'rohit' not found in Windchill.", null);
		}

		WTPrincipalReference userRef = WTPrincipalReference.newWTPrincipalReference(user);

		changeIssue.setRequester(userRef.getFullName());
	}
}