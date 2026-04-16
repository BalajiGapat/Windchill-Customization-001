package ext.swiftplm.document.service;

import wt.doc.WTDocument;
import wt.doc.WTDocumentMaster;
import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.lifecycle.State;
import wt.method.RemoteAccess;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.util.WTException;
import wt.vc.Iterated;
import wt.vc.VersionControlHelper;
import wt.vc.config.LatestConfigSpec;

public class DocumentService4 implements RemoteAccess {

	public static WTDocument getDocumentByNumber(String documentNumber, String lifecycleState) throws WTException {

		if (documentNumber == null || documentNumber.isEmpty())
			return null;

		// 1. Query WTDocument directly
		QuerySpec qs = new QuerySpec(WTDocument.class);

		// 2. filter by number (Auto-mapped to master number in standard setups)
		qs.appendWhere(new SearchCondition(WTDocument.class, WTDocument.NUMBER, SearchCondition.EQUAL,
				documentNumber.toUpperCase()), new int[] { 0 });

		// 3 filter by latest iteration
		qs.appendAnd();
		qs.appendWhere(new SearchCondition(WTDocument.class, Iterated.LATEST_ITERATION, SearchCondition.IS_TRUE),
				new int[] { 0 });

		// 4 filter by State
		qs.appendAnd();
		qs.appendWhere(new SearchCondition(WTDocument.class, WTDocument.LIFE_CYCLE_STATE, SearchCondition.EQUAL,
				State.toState(lifecycleState)), new int[] { 0 });

		// 5. Execute Search
		QueryResult qr = PersistenceHelper.manager.find(qs);
		QueryResult processedQr = new LatestConfigSpec().process(qr);

		return (processedQr.hasMoreElements()) ? (WTDocument) processedQr.nextElement() : null;
	}

}