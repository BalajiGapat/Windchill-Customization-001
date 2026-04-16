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
import wt.change2.AffectedActivityData;
import wt.change2.ChangeHelper2;
import wt.change2.ChangeNoticeComplexity;
import wt.change2.ChangeOrder2;
import wt.change2.ChangeProcessLink;
import wt.change2.ChangeRecord2;
import wt.change2.Changeable2;
import wt.change2.WTChangeActivity2;
import wt.change2.WTChangeOrder2;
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
import wt.part.WTPart;
import wt.query.QueryException;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class ChangeNoticeService implements RemoteAccess {

	public static WTChangeRequest2 createChangeNotice(String changeRequestNumber, String changeNoticeName,
			String changeNoticeDescription, String containerPath, String folderPath)
			throws WTException, InvalidInputException, UserNotFoundException, RemoteException {

		try {

			WTChangeRequest2 changeRequest = getChangeRequestByNumber(changeRequestNumber);
			System.out.println("changeRequest: ============>> " + changeRequest);
			System.out.println("changeRequest getName: ============>> " + changeRequest.getName());
			System.out.println("changeRequest getIdentity: ============>> " + changeRequest.getIdentity());
			System.out.println("changeRequest getDisplayIdentity: ========>> " + changeRequest.getDisplayIdentity());

			validateChangeNoticeName(changeNoticeName);

			// Establish Windchill session
			establisSession();

			// Get Container Reference
			WTContainerRef containerReference = getContainerReference(containerPath);

			// Initialize the object
			WTChangeOrder2 changeNotice = WTChangeOrder2.newWTChangeOrder2(changeNoticeName);

			// Set Container -> Must be done before Folder
			changeNotice.setContainerReference(containerReference);

			// Set System Attribute
			setSystemAttributes(changeNotice, changeNoticeDescription);

			// Set Folder Location
			Folder folder = getOrCreateFolder(folderPath, containerReference);
			assignFolder(changeNotice, folder);

			// Save Problem Report
			System.out.println("change notice created successfuly.");
			// Save the Change Request first
			changeNotice = (WTChangeOrder2) PersistenceHelper.manager.save(changeNotice);

			// If you passed the ChangeRequest object into this method as a parameter:
			linkProblemReporttoChangeRequest(changeRequest, changeNotice);

			return changeRequest;
		} catch (WTException e) {
			throw new WTException(e, "Failed to create change notice. Reason: " + e.getLocalizedMessage());
		} catch (WTPropertyVetoException e) {
			throw new WTException(e, "Validation failed during object creation.");
		}

	}

	private static void validateChangeNoticeName(String changeNoticeName) throws InvalidInputException {
		if (StringUtils.isEmpty(changeNoticeName))
			throw new InvalidInputException("Please provide a valid change notice name.", null);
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

	private static void assignFolder(WTChangeOrder2 changeNotice, Folder folder) throws WTException {
		WTValuedMap map = new WTValuedHashMap();
		map.put(changeNotice, folder);
		FolderHelper.assignLocations(map);
	}

	private static void setSystemAttributes(WTChangeOrder2 changeNotice, String changeNoticeDescription)
			throws WTPropertyVetoException {

		if (StringUtils.isNotEmpty(changeNoticeDescription)) {
			// changeIssue.setDescription(problemReportDescription);
			changeNotice.setLongDescription(HTMLText.newHTMLText(changeNoticeDescription));
		}

		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 7);
		Timestamp timestamp = new Timestamp(cal.getTimeInMillis());
		changeNotice.setResolutionDate(timestamp);
		changeNotice.setNeedDate(timestamp);

//		ChangeComplexity complexity = ChangeComplexity.toChangeComplexity("Basic");
		wt.change2.ChangeNoticeComplexity complexity = ChangeNoticeComplexity.BASIC;
		changeNotice.setChangeNoticeComplexity(complexity);

	}

	public static void linkProblemReporttoChangeRequest(WTChangeRequest2 changeRequest, ChangeOrder2 changeNotice)
			throws WTException {

		// 1. Create a Vector (required by ChangeService2)
		Vector<WTChangeRequest2> prVector = new Vector<>();
		prVector.add(changeRequest);

		/*
		 * 2. Use ChangeProcessLink with the correct parameters: (Link Class, Parent
		 * Item, Vector of Child Items)
		 */
		Vector v = ChangeHelper2.service.storeAssociations(ChangeProcessLink.class, changeNotice, prVector);

		System.out.println(
				"==============Link successfully created between ChangeNotice and ChangeRequest.================== v: "
						+ v.capacity());
	}

	public static WTChangeRequest2 getChangeRequestByNumber(String number) throws WTException {

		if (number == null || number.trim().isEmpty()) {
			return null;
		}

		try {

			QuerySpec qs = new QuerySpec(WTChangeRequest2.class);

			qs.appendWhere(new SearchCondition(WTChangeRequest2.class, WTChangeRequest2.NUMBER, SearchCondition.EQUAL,
					number.toUpperCase()), new int[] { 0 });

			QueryResult results = PersistenceHelper.manager.find((wt.pds.StatementSpec) qs);

			if (results != null && results.hasMoreElements()) {
				return (WTChangeRequest2) results.nextElement();
			}

			// 🔴 Throw exception if not found
			throw new WTException("No WTChangeRequest2 found for number: " + number);

		} catch (QueryException e) {
			System.out.println("Error executing QuerySpec for number: " + number);
			throw new WTException(e);

		} catch (WTException e) {
			System.out.println("Windchill error while fetching WTChangeRequest2: " + number);
			throw e;
		}
	}
	
	
	
	
	
	 /**
     * Attaches objects to a Change Task within a Change Notice.
     * @param changeTask The Change Task (Activity) to which objects will be attached.
     * @param affectedPart The part to be added as an Affected Object.
     * @param resultingPart The part to be added as a Resulting Object.
     */
    public static void attachObjectsToChangeTask(WTChangeActivity2 changeTask, WTPart affectedPart, WTPart resultingPart) throws WTException {
        
        // 1. Attach Affected Objects
        // Affected objects use the 'AffectedActivityData' link class
        Vector<Changeable2> affectedList = new Vector<>();
        affectedList.addElement(affectedPart);
        
        // storeAssociations creates the link between the task and the changeable
        ChangeHelper2.service.storeAssociations(AffectedActivityData.class, changeTask, affectedList);
        
        // 2. Attach Resulting Objects
        // Resulting objects use the 'ChangeRecord2' link class
        Vector<Changeable2> resultingList = new Vector<>();
        resultingList.addElement(resultingPart);
        
        // Use storeAssociations for Resulting Objects
        ChangeHelper2.service.storeAssociations(ChangeRecord2.class, changeTask, resultingList);
        
        System.out.println("Successfully attached objects to Change Task: " + changeTask.getNumber());
    }

}
