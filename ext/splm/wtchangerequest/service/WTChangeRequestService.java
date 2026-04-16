package ext.splm.wtchangerequest.service;

import java.sql.Timestamp;
import java.util.Calendar;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;

import com.ptc.core.richtext.HTMLText;

import ext.swiftplm.exception.InvalidInputException;
import wt.admin.AdminDomainRef;
import wt.change2.Category;
import wt.change2.ChangeHelper2;
import wt.change2.WTChangeRequest2;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.log4j.LogR;
import wt.method.RemoteAccess;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class WTChangeRequestService implements RemoteAccess {

	private static final Logger log = LogR.getLogger(WTChangeRequestService.class.getName());

	public static WTChangeRequest2 createWTChangeRequest(String wtChangeIssueNumber, String wtChangeRequestName, String wtChangeRequestDescription,
			String containerPath, String folderPath) throws WTException, InvalidInputException {

		try {

			validateChangeRequestName(wtChangeRequestName);

			establishSession();

			WTContainerRef containerReference = getContainerReference(containerPath);

			WTChangeRequest2 wtChangeRequest = WTChangeRequest2.newWTChangeRequest2(wtChangeRequestName);
			wtChangeRequest.setContainerReference(containerReference);

			setSystemAttributes(wtChangeRequest, wtChangeRequestDescription);

			Folder folder = getOrCreateFolder(folderPath, containerReference);
			assignFolder(wtChangeRequest, folder);

			System.out.println("Problem Report created successfully.");

			return (WTChangeRequest2) ChangeHelper2.service.saveChangeRequest(wtChangeRequest);

		} catch (InvalidInputException e) {
			throw e;

		} catch (WTPropertyVetoException e) {
			// ✅ Wrap with context + preserve cause
			throw new WTException(e, "Validation failed while creating Problem Report.");

		} catch (WTException e) {
			// ✅ Already meaningful → just propagate
			throw e;
		}
	}

	private static void validateChangeRequestName(String changeRequestName) throws InvalidInputException {

		if (StringUtils.isEmpty(changeRequestName))
			throw new InvalidInputException("Please provide a valid changeRequestName: ");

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

	private static void assignFolder(WTChangeRequest2 wtChangeRequest, Folder folder) throws WTException {

		WTValuedMap map = new WTValuedHashMap();
		map.put(wtChangeRequest, folder);
		FolderHelper.assignLocations(map);
	}

	private static void setSystemAttributes(WTChangeRequest2 wtChangeRequest, String wtChangeRequestDescription)
			throws InvalidInputException, WTPropertyVetoException {

		if (StringUtils.isEmpty(wtChangeRequestDescription))
			throw new InvalidInputException("wtChangeRequestDescription cannot be empty.");

		// ✅ No unnecessary try-catch
		wtChangeRequest.setLongDescription(HTMLText.newHTMLText(wtChangeRequestDescription));

		// Dates
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 7);
		Timestamp timestamp = new Timestamp(cal.getTimeInMillis());

		wtChangeRequest.setResolutionDate(timestamp);
		wtChangeRequest.setNeedDate(timestamp);

		// Attributes
		wtChangeRequest.setCategory(Category.COST_REDUCTION);

	}

}