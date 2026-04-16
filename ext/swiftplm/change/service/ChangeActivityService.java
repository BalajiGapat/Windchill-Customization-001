package ext.swiftplm.change.service;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Vector;

import org.apache.commons.lang3.StringUtils;

import com.ptc.core.richtext.HTMLText;

import ext.swiftplm.exception.InvalidInputException;
import wt.admin.AdminDomainRef;
import wt.change2.AffectedActivityData;
import wt.change2.ChangeHelper2;
import wt.change2.ChangeProcessLink;
import wt.change2.ChangeRecord2;
import wt.change2.Changeable2;
import wt.change2.WTChangeActivity2;
import wt.change2.WTChangeOrder2;
import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.fc.collections.WTArrayList;
import wt.fc.collections.WTList;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Cabinet;
import wt.folder.CabinetBased;
import wt.folder.CabinetReference;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.method.RemoteAccess;
import wt.part.WTPart;
import wt.pom.Transaction;
import wt.query.QueryException;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class ChangeActivityService implements RemoteAccess {

	public static WTChangeActivity2 createChangeActivity(String changeNoticeNumber, String changeActivityName,
			String changeActivityDescription, String containerPath, String folderPath)
			throws WTException, InvalidInputException {

		Transaction tr = new Transaction();

		try {
			tr.start();

			// 1. Get Change Notice
			WTChangeOrder2 changeNotice = getChangeNoticeByNumber(changeNoticeNumber);
			System.out.println("changeNotice: ============>> " + changeNotice);
			System.out.println("changeNotice getName: ============>> " + changeNotice.getName());

			// 2. Validate input
			validateChangeActivityName(changeActivityName);

			// 3. Session info
			establisSession();

			// 4. Container reference
			WTContainerRef containerReference = getContainerReference(containerPath);

			// 5. Create Change Activity
			WTChangeActivity2 changeActivity = WTChangeActivity2.newWTChangeActivity2(changeActivityName);
			changeActivity.setContainerReference(containerReference);

			// 6. Set attributes
			setSystemAttributes(changeActivity, changeActivityDescription);

			// 7. Assign folder
//			Folder folder = getOrCreateFolder(folderPath, containerReference);
//			assignFolder(changeActivity, folder);

			// ASSIGN CABINET (correct way)
			assignFolder(changeActivity, containerReference);

			// ✅ 8. SAVE + LINK (IMPORTANT)
			changeActivity = (WTChangeActivity2) ChangeHelper2.service.saveChangeActivity(changeNotice, changeActivity,
					true);
			System.out.println("Change Activity created successfully");
			System.out.println("Number: " + changeActivity.getNumber());
			System.out.println("Name: " + changeActivity.getName());

			// 3. Persist again
			changeActivity = (WTChangeActivity2) PersistenceHelper.manager.save(changeActivity);

			// ✅ 9. Commit transaction
			tr.commit();
			tr = null;

			return changeActivity;

		} catch (WTException e) {
			throw new WTException(e, "Failed to create Change Activity. Reason: " + e.getLocalizedMessage());
		} catch (WTPropertyVetoException e) {
			throw new WTException(e, "Validation failed during object creation.");
		} finally {
			if (tr != null) {
				tr.rollback();
			}
		}
	}

	private static void assignFolder(WTChangeActivity2 changeActivity, WTContainerRef containerReference)
			throws WTException {

		WTList containers = new WTArrayList();
		containers.add(containerReference.getObject());

		List<String> cabinetNames = Arrays.asList("Default");

		WTList cabinets = FolderHelper.service.getCabinetsByName(containers, cabinetNames);

		if (cabinets == null || cabinets.isEmpty()) {
			throw new WTException("No Cabinet found for container");
		}

//		Cabinet cabinet = (Cabinet) cabinets.get(0);
		// Get the reference and then fetch the actual object
		wt.folder.CabinetReference cabRef = (wt.folder.CabinetReference) cabinets.get(0);
		Cabinet cabinet = (Cabinet) cabRef.getObject();

		System.out.println("Assigning Change Activity to Cabinet: " + cabinet.getName());

		WTValuedMap map = new WTValuedHashMap();
		map.put(changeActivity, cabinet);

		FolderHelper.assignLocations(map);
	}

	private static void validateChangeActivityName(String changeActivityName) throws InvalidInputException {
		if (StringUtils.isEmpty(changeActivityName))
			throw new InvalidInputException("Please provide a valid change activity name.", null);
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

			AdminDomainRef domainRef = containerReference.getReferencedContainer().getDomainRef();

			folder = FolderHelper.service.createSubFolder(folderPath, domainRef, containerReference);

			System.out.println("Successfully created folder: " + folder.getName());
		}

		return folder;
	}

	private static void assignFolder(WTChangeActivity2 changeActivity, Folder folder) throws WTException {
//		WTValuedMap map = new WTValuedHashMap();
//		map.put(changeActivity, folder);
//		FolderHelper.assignLocations(map);

		// WTChangeActivity2 MUST be in a Cabinet.
//		// If the provided folder is a SubFolder, find its parent Cabinet.
//		if (folder instanceof wt.folder.SubFolder) {
//			// Correct API call to get the Cabinet Reference
//			CabinetReference cabRef = FolderHelper.getCabinetReference((CabinetBased) folder);
//			folder = (Cabinet) cabRef.getObject();
//		}

		// Convert ANY folder → Cabinet
		CabinetReference cabRef = FolderHelper.getCabinetReference((CabinetBased) folder);
		Cabinet cabinet = (Cabinet) cabRef.getObject();

		System.out.println("in assigneFOlder method: ============>>> " + folder.getName());
		WTValuedMap map = new WTValuedHashMap();
		map.put(changeActivity, cabinet);
		FolderHelper.assignLocations(map);

	}

	private static void setSystemAttributes(WTChangeActivity2 changeActivity, String changeActivityDescription)
			throws WTPropertyVetoException {

		if (StringUtils.isNotEmpty(changeActivityDescription)) {
			changeActivity.setLongDescription(HTMLText.newHTMLText(changeActivityDescription));
		}

		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 7);
		Timestamp timestamp = new Timestamp(cal.getTimeInMillis());
		changeActivity.setResolutionDate(timestamp);
		changeActivity.setNeedDate(timestamp);

	}

	public static void linkProblemReporttoChangeRequest(WTChangeOrder2 changeNotice, WTChangeActivity2 changeActivity)
			throws WTException {

		// 1. Create a Vector (required by ChangeService2)
		Vector<WTChangeOrder2> prVector = new Vector<>();
		prVector.add(changeNotice);

		Vector v = ChangeHelper2.service.storeAssociations(ChangeProcessLink.class, changeActivity, prVector);

		System.out.println(
				"==============Link successfully created between ChangeActivity and ChangeNotice.================== v: "
						+ v.capacity());
	}

	public static WTChangeOrder2 getChangeNoticeByNumber(String number) throws WTException {

		if (number == null || number.trim().isEmpty()) {
			return null;
		}

		try {

			QuerySpec qs = new QuerySpec(WTChangeOrder2.class);

			qs.appendWhere(new SearchCondition(WTChangeOrder2.class, WTChangeOrder2.NUMBER, SearchCondition.EQUAL,
					number.toUpperCase()), new int[] { 0 });

			QueryResult results = PersistenceHelper.manager.find((wt.pds.StatementSpec) qs);

			if (results != null && results.hasMoreElements()) {
				return (WTChangeOrder2) results.nextElement();
			}

			// 🔴 Throw exception if not found
			throw new WTException("No WTChangeOrder2 found for number: " + number);

		} catch (QueryException e) {
			System.out.println("Error executing QuerySpec for number: " + number);
			throw new WTException(e);

		} catch (WTException e) {
			System.out.println("Windchill error while fetching WTChangeOrder2: " + number);
			throw e;
		}
	}

	public static void attachObjectsToChangeTask(WTChangeActivity2 changeTask, WTPart affectedPart,
			WTPart resultingPart) throws WTException {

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

	public static void getChangeActivityByChangeNotice(String cnNumber) throws WTException {

		WTChangeOrder2 changeNotice = getChangeNoticeByNumber(cnNumber);
		System.out.println("changeNotice =====>  " + changeNotice);
		System.out.println("\n\n\n==================================");

		QueryResult qr = wt.change2.ChangeHelper2.service.getChangeActivities(changeNotice);
		// wt.change2.ChangeHelper2.service.getChangeActivities(changeNotice, true);

		while (qr.hasMoreElements()) {
			WTChangeActivity2 changeActivity = (WTChangeActivity2) qr.nextElement();
			System.out.println("changeActivity.getName() ===>> " + changeActivity.getName());
			System.out.println("changeActivity.getDisplayIdentity() ===>> " + changeActivity.getDisplayIdentity());
			System.out.println("changeActivity.getNumber() ===>> " + changeActivity.getNumber());
			System.out.println("\n\n==================================");
		}

	}

}
