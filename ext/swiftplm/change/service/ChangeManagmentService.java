package ext.swiftplm.change.service;

import java.util.ArrayList;
import java.util.List;

import wt.change2.ChangeHelper2;
import wt.change2.WTChangeActivity2;
import wt.change2.WTChangeIssue;
import wt.change2.WTChangeOrder2;
import wt.change2.WTChangeRequest2;
import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.method.RemoteAccess;
import wt.query.QueryException;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.util.WTException;

public class ChangeManagmentService implements RemoteAccess {

	public static List<WTChangeIssue> getProblemReportByNumber(String number) throws WTException {

		if (number == null || number.trim().isEmpty()) {
			return null;
		}

		try {

			QuerySpec qs = new QuerySpec(WTChangeIssue.class);

			qs.appendWhere(new SearchCondition(WTChangeIssue.class, WTChangeIssue.NUMBER, SearchCondition.EQUAL,
					number.toUpperCase()), new int[] { 0 });

			QueryResult results = PersistenceHelper.manager.find((wt.pds.StatementSpec) qs);

			System.out.println("================ WTChangeIssue ===================");
			List<WTChangeIssue> list = new ArrayList<>();
			if (results != null && results.hasMoreElements()) {
				WTChangeIssue changeIssue = (WTChangeIssue) results.nextElement();
				list.add(changeIssue);
				System.out.println("========>>> changeIssue: " + changeIssue);
				System.out.println("========>>> changeIssue.getName:" + changeIssue.getName());

				WTChangeRequest2 changeRequestsFromProblemReport = getChangeRequestsFromProblemReport(changeIssue);
				System.out.println("changeRequestsFromProblemReport ========> " + changeRequestsFromProblemReport);
			}

			return list;

		} catch (QueryException e) {
			System.out.println("Error executing QuerySpec for number: " + number);
			throw new WTException(e);

		} catch (WTException e) {
			System.out.println("Windchill error while fetching PR: " + number);
			throw e;
		}
	}

	public static List<WTChangeRequest2> getChangeRequestByNumber(String number) throws WTException {

		if (number == null || number.trim().isEmpty()) {
			return null;
		}

		try {

			QuerySpec qs = new QuerySpec(WTChangeRequest2.class);

			qs.appendWhere(new SearchCondition(WTChangeRequest2.class, WTChangeRequest2.NUMBER, SearchCondition.EQUAL,
					number.toUpperCase()), new int[] { 0 });

			QueryResult results = PersistenceHelper.manager.find((wt.pds.StatementSpec) qs);

			System.out.println("================ WTChangeRequest2 ===================");
			List<WTChangeRequest2> list = new ArrayList<>();
			if (results != null && results.hasMoreElements()) {
				WTChangeRequest2 changeIssue = (WTChangeRequest2) results.nextElement();
				list.add(changeIssue);
				System.out.println("========>>> " + changeIssue + "\n");
			}

			return list;

		} catch (QueryException e) {
			System.out.println("Error executing QuerySpec for number: " + number);
			throw new WTException(e);

		} catch (WTException e) {
			System.out.println("Windchill error while fetching WTChangeRequest2: " + number);
			throw e;
		}
	}

	public static List<WTChangeOrder2> getChangeNoticeByNumber(String number) throws WTException {

		if (number == null || number.trim().isEmpty()) {
			return null;
		}

		try {

			QuerySpec qs = new QuerySpec(WTChangeOrder2.class);

			qs.appendWhere(new SearchCondition(WTChangeOrder2.class, WTChangeOrder2.NUMBER, SearchCondition.EQUAL,
					number.toUpperCase()), new int[] { 0 });

			QueryResult results = PersistenceHelper.manager.find((wt.pds.StatementSpec) qs);

			System.out.println("================ WTChangeOrder2 ===================");
			List<WTChangeOrder2> list = new ArrayList<>();
			if (results != null && results.hasMoreElements()) {
				WTChangeOrder2 changeIssue = (WTChangeOrder2) results.nextElement();
				list.add(changeIssue);
				System.out.println("========>>> " + changeIssue + "\n");
			}

			return list;

		} catch (QueryException e) {
			System.out.println("Error executing QuerySpec for number: " + number);
			throw new WTException(e);

		} catch (WTException e) {
			System.out.println("Windchill error while fetching WTChangeOrder2: " + number);
			throw e;
		}
	}

	public static List<WTChangeActivity2> getChangeActivityByChangeNotice(String cnNumber) throws WTException {

		List<WTChangeOrder2> changeNoticeList = getChangeNoticeByNumber(cnNumber);

		QueryResult qr = wt.change2.ChangeHelper2.service.getChangeActivities(changeNoticeList.get(0));

		List<WTChangeActivity2> list = new ArrayList<>();

		System.out.println("================ WTChangeActivity2 ===================");
		while (qr.hasMoreElements()) {
			WTChangeActivity2 changeActivity = (WTChangeActivity2) qr.nextElement();
			list.add(changeActivity);
			list.add(changeActivity);
			System.out.println("========>>> " + changeActivity + "\n");
		}

		return list;

	}

	public static WTChangeRequest2 getChangeRequestsFromProblemReport(WTChangeIssue problemReport)
			throws wt.util.WTException {

		QueryResult qr = ChangeHelper2.service.getChangeRequest(problemReport);

		System.out.println("============== qr: " + qr.hasMoreElements());
		WTChangeRequest2 changeRequest = null;
		while (qr.hasMoreElements()) {
			changeRequest = (WTChangeRequest2) qr.nextElement();
			System.out.println("Found Change Request =====> : " + changeRequest.getNumber());
		}

		return qr.hasMoreElements() ? (WTChangeRequest2) qr.nextElement() : null;

	}

	public static void getProblemReportFromCHangeRequeest(WTChangeRequest2 changeRequest) throws WTException {

		QueryResult qr = ChangeHelper2.service.getChangeIssues(changeRequest);

		while (qr.hasMoreElements()) {

			WTChangeIssue pr = (wt.change2.WTChangeIssue) qr.nextElement();
			System.out.println("PR Name : " + pr.getName());
			System.out.println("PR Number : " + pr.getNumber());
		}

	}

}
