package ext.splm.wtchangeissue.service;

import java.sql.Timestamp;
import java.util.Calendar;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;

import com.ptc.core.richtext.HTMLText;

import ext.swiftplm.exception.InvalidInputException;
import ext.swiftplm.exception.UserNotFoundException;
import wt.admin.AdminDomainRef;
import wt.change2.Category;
import wt.change2.ChangeHelper2;
import wt.change2.IssuePriority;
import wt.change2.WTChangeIssue;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.log4j.LogR;
import wt.method.RemoteAccess;
import wt.org.OrganizationServicesHelper;
import wt.org.WTPrincipalReference;
import wt.org.WTUser;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class WTChangeIssueService implements RemoteAccess {

	private static final Logger log = LogR.getLogger(WTChangeIssueService.class.getName());

	public static WTChangeIssue createWTChangeIssue(String wtChangeIssueName, String wtChangeIssueDescription,
			String containerPath, String folderPath) throws WTException, InvalidInputException, UserNotFoundException {

		try {

			System.out.println("Compiling through ant command.....!!!!!!!!!!!!!");

			validateChangeIssueName(wtChangeIssueName);

			establishSession();

			WTContainerRef containerReference = getContainerReference(containerPath);

			WTChangeIssue wtChangeIssue = WTChangeIssue.newWTChangeIssue(wtChangeIssueName);
			wtChangeIssue.setContainerReference(containerReference);

			setSystemAttributes(wtChangeIssue, wtChangeIssueDescription);

			Folder folder = getOrCreateFolder(folderPath, containerReference);
			assignFolder(wtChangeIssue, folder);

			System.out.println("Problem Report created successfully.");

			return (WTChangeIssue) ChangeHelper2.service.saveChangeIssue(wtChangeIssue);

		} catch (InvalidInputException | UserNotFoundException e) {
			throw e;

		} catch (WTPropertyVetoException e) {
			// ✅ Wrap with context + preserve cause
			throw new WTException(e, "Validation failed while creating Problem Report.");

		} catch (WTException e) {
			// ✅ Already meaningful → just propagate
			throw e;
		}
	}

	private static void validateChangeIssueName(String ChangeIssueName) throws InvalidInputException {

		if (StringUtils.isEmpty(ChangeIssueName))
			throw new InvalidInputException("Please provide a valid ChangeIssueName: ");

	}

	private static void establishSession() throws WTException {
		// Save current session
		String currentUser = SessionHelper.manager.getPrincipal().getName();
		System.out.println("Executing as user: " + currentUser);
	}

	private static WTContainerRef getContainerReference(String containerPath) throws WTException {

		WTContainerRef ref = WTContainerHelper.service.getByPath(containerPath);

		if (ref == null)
			throw new WTException("Invalid container path: " + containerPath);

		return ref;
	}

	private static Folder getOrCreateFolder(String folderPath, WTContainerRef containerReference) throws WTException {

		try {
			return FolderHelper.service.getFolder(folderPath, containerReference);

		} catch (WTException e) {

			System.out.println("Folder not found. Creating path: " + folderPath);

			AdminDomainRef domainRef = containerReference.getReferencedContainer().getDomainRef();

			Folder folder = FolderHelper.service.createSubFolder(folderPath, domainRef, containerReference);

			System.out.println("Successfully created folder: " + folder.getName());

			return folder;
		}
	}

	private static void assignFolder(WTChangeIssue wtChangeIssue, Folder folder) throws WTException {

		WTValuedMap map = new WTValuedHashMap();
		map.put(wtChangeIssue, folder);
		FolderHelper.assignLocations(map);
	}

	private static void setSystemAttributes(WTChangeIssue wtChangeIssue, String wtChangeIssueDescription)
			throws WTException, UserNotFoundException, InvalidInputException, WTPropertyVetoException {

		if (StringUtils.isEmpty(wtChangeIssueDescription))
			throw new InvalidInputException("wtChangeIssueDescription cannot be empty.");

		// ✅ No unnecessary try-catch
		wtChangeIssue.setLongDescription(HTMLText.newHTMLText(wtChangeIssueDescription));

		// Dates
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 7);
		Timestamp timestamp = new Timestamp(cal.getTimeInMillis());

		wtChangeIssue.setResolutionDate(timestamp);
		wtChangeIssue.setNeedDate(timestamp);

		// Attributes
		wtChangeIssue.setIssuePriority(IssuePriority.HIGH);
		wtChangeIssue.setCategory(Category.COST_REDUCTION);

		// User
		String username = "Rohit";
		System.out.println("================> username: " + username);
		WTUser user = OrganizationServicesHelper.manager.getUser(username);

		if (user == null)
			throw new UserNotFoundException("User not found  username: " + username);

		WTPrincipalReference userRef = WTPrincipalReference.newWTPrincipalReference(user);

		wtChangeIssue.setRequester(userRef.getFullName());
	}

}