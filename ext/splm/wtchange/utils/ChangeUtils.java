package ext.splm.wtchange.utils;

import com.ptc.netmarkets.util.misc.StandardNmActionService;

import wt.change2.AddressedBy2;
import wt.change2.ChangeException2;
import wt.change2.ChangeHelper2;
import wt.change2.FormalizedBy;
import wt.change2.IncludedIn2;
import wt.change2.WTChangeActivity2;
import wt.change2.WTChangeIssue;
import wt.change2.WTChangeOrder2;
import wt.change2.WTChangeRequest2;
import wt.fc.PersistenceHelper;
import wt.fc.PersistenceServerHelper;
import wt.fc.QueryResult;
import wt.pds.StatementSpec;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class ChangeUtils {

	public static void main(String[] args) throws WTException {
		
		
		String number = "00003";

		WTChangeIssue changeIssue = getChangeIssueByNumber(number);

		System.out.println(changeIssue.getName());

		WTChangeRequest2 changeRequest2 = getChangeRequestFromChangeIssue(changeIssue);
		System.out.println(changeRequest2.getName());

		WTChangeOrder2 changeOrder2 = getChangeOrderFromChangeRequest(changeRequest2);
		System.out.println(changeOrder2);

		WTChangeOrder2 changeOrder22 = getChangeOrderByNumber("00001");
		WTChangeActivity2 changeActivity2 = getChangeActivityFromChangeOrder(changeOrder22);
		System.out.println("activity: " + changeActivity2.getName());

	}

	public static WTChangeIssue getChangeIssueByNumber(String wtChangeIssueNumber) throws WTException {
		// Initialize QuerySpec for the WTChangeIssue2 class
		QuerySpec qs = new QuerySpec(WTChangeIssue.class);

		// Define the search condition: Number equals the provided parameter
		// WTChangeIssue2.NUMBER is the standard constant for this attribute
		SearchCondition sc = new SearchCondition(WTChangeIssue.class, WTChangeIssue.NUMBER, SearchCondition.EQUAL,
				wtChangeIssueNumber);

		qs.appendWhere(sc, new int[] { 0 });

		// Execute the query using PersistenceHelper
		QueryResult qr = PersistenceHelper.manager.find((StatementSpec) qs);

		// If a result is found, return the first element
		if (qr.hasMoreElements()) {
			return (WTChangeIssue) qr.nextElement();
		}

		return null;
	}

	/**
	 * Retrieves a Change Request (ECR) by its number.
	 */
	public static WTChangeRequest2 getChangeRequestByNumber(String wtChangeRequestNumber) throws WTException {
		QuerySpec qs = new QuerySpec(WTChangeRequest2.class);
		// NUMBER is the standard attribute for the Change Request identifier
		qs.appendWhere(new SearchCondition(WTChangeRequest2.class, WTChangeRequest2.NUMBER, SearchCondition.EQUAL,
				wtChangeRequestNumber), new int[] { 0 });

		QueryResult qr = PersistenceHelper.manager.find((StatementSpec) qs);
		if (qr.hasMoreElements()) {
			return (WTChangeRequest2) qr.nextElement();
		}
		return null;
	}

	/**
	 * Retrieves a Change Order (CN) by its number.
	 */
	public static WTChangeOrder2 getChangeOrderByNumber(String wtChangeOrderNumber) throws WTException {
		QuerySpec qs = new QuerySpec(WTChangeOrder2.class);
		// NUMBER is the standard attribute for the Change Order identifier
		qs.appendWhere(new SearchCondition(WTChangeOrder2.class, WTChangeOrder2.NUMBER, SearchCondition.EQUAL,
				wtChangeOrderNumber), new int[] { 0 });

		QueryResult qr = PersistenceHelper.manager.find((StatementSpec) qs);
		if (qr.hasMoreElements()) {
			return (WTChangeOrder2) qr.nextElement();
		}
		return null;
	}

	/**
	 * Retrieves a Change Activity (Task) by its number.
	 */
	public static WTChangeActivity2 getChangeActivityByNumber(String wtChangeActivityNumber) throws WTException {
		QuerySpec qs = new QuerySpec(WTChangeActivity2.class);
		// NUMBER is the standard attribute for the Change Activity identifier
		qs.appendWhere(new SearchCondition(WTChangeActivity2.class, WTChangeActivity2.NUMBER, SearchCondition.EQUAL,
				wtChangeActivityNumber), new int[] { 0 });

		QueryResult qr = PersistenceHelper.manager.find((StatementSpec) qs);
		if (qr.hasMoreElements()) {
			return (WTChangeActivity2) qr.nextElement();
		}
		return null;
	}

	// ===================================================================================================

	public static WTChangeRequest2 getChangeRequestFromChangeIssue(WTChangeIssue wtChangeIssue) throws WTException {
		// ChangeHelper2.service.getFormalizingChangeRequest is the OOTB supported API
		return (WTChangeRequest2) ChangeHelper2.service.getFormalizingChangeRequest(wtChangeIssue);
		
	}

	public static WTChangeOrder2 getChangeOrderFromChangeRequest(WTChangeRequest2 wtChangeRequest) throws WTException {

		QueryResult qr = PersistenceHelper.manager.navigate(wtChangeRequest, AddressedBy2.CHANGE_ORDER2_ROLE,
				AddressedBy2.class, true);

		if (qr.hasMoreElements()) {
			return (WTChangeOrder2) qr.nextElement();
		}
		return null;

	}

	public static WTChangeActivity2 getChangeActivityFromChangeOrder(WTChangeOrder2 wtChangeOrder)
			throws ChangeException2, WTException {

		// ChangeHelper2.service.getChangeActivities returns all activities/tasks for a
		// CN
		QueryResult qr = ChangeHelper2.service.getChangeActivities(wtChangeOrder);

		if (qr.hasMoreElements()) {
			return (WTChangeActivity2) qr.nextElement();
		}
		return null;

	}

	// ===================================================================================================

	/**
	 * Creates a 'FormalizedBy' link between a Problem Report (Issue) and a Change
	 * Request.
	 */
	public static WTChangeIssue createLinkBetweenChangeIssueAndChangeRequest(WTChangeIssue wtChangeIssue,
			WTChangeRequest2 wtChangeRequest) throws WTException {
		FormalizedBy link = new FormalizedBy();
		link.setChangeIssue(wtChangeIssue);
		link.setChangeRequest2(wtChangeRequest);

		// Persist the link using server-side API
		PersistenceServerHelper.manager.insert(link);
		return wtChangeIssue;
	}

	/**
	 * Creates an 'AddressedBy2' link between a Change Request and a Change Order
	 * (Notice).
	 * 
	 * @throws WTPropertyVetoException
	 */
	public static WTChangeRequest2 createLinkBetweenChangeRequestAndChangeOrder(WTChangeRequest2 wtChangeRequest,
			WTChangeOrder2 wtChangeOrder) throws WTException, WTPropertyVetoException {
		AddressedBy2 link = new AddressedBy2();
		link.setChangeRequest2(wtChangeRequest);
		link.setChangeOrder2(wtChangeOrder);

		PersistenceServerHelper.manager.insert(link);
		return wtChangeRequest;
	}

	/**
	 * Creates an 'IncludedIn2' link between a Change Order and its Change Activity
	 * (Task).
	 * 
	 * @throws WTPropertyVetoException
	 */
	public static WTChangeOrder2 createLinkBetweenChangeOrderAndChangeActivity(WTChangeOrder2 wtChangeOrder,
			WTChangeActivity2 wtChangeActivity) throws WTException, WTPropertyVetoException {
		IncludedIn2 link = new IncludedIn2();
		link.setChangeOrder2(wtChangeOrder);
		link.setChangeActivity2(wtChangeActivity);

		PersistenceServerHelper.manager.insert(link);
		return wtChangeOrder;
	}

	// ====================================================================================================

}
