package ext.swiftplm.document.service;

import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.List;

import wt.content.ApplicationData;
import wt.content.ContentHelper;
import wt.content.ContentHolder;
import wt.content.ContentItem;
import wt.content.ContentRoleType;
import wt.content.URLData;
import wt.doc.WTDocument;
import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.util.WTException;
import wt.vc.Iterated;
import wt.vc.config.LatestConfigSpec;

public class AttachmentService {

	/**
	 * wrapper class to hold attachment details
	 */
	public static class AttachmentInfo {
		public String fileName;
		public String fileSize; // in bytes
		public String fileType; // e.g., "ApplicationData" or "URLData"
		public String urlLocation; // for URL attachments

		@Override
		public String toString() {
			return "File: " + fileName + " (" + fileType + ")";
		}
	}

	/**
	 * Retrieves all secondary attachments for a given document number.
	 * 
	 * @param docNumber The document number (e.g., "DOC-001")
	 * @return List of AttachmentInfo objects containing metadata
	 * @throws WTException
	 * @throws PropertyVetoException
	 */
	public static List<AttachmentInfo> getAttachmentsByDocNumber(String docNumber)
			throws WTException, PropertyVetoException {
		List<AttachmentInfo> attachments = new ArrayList<>();

		// 1. Get the latest WTDocument
		WTDocument doc = getLatestDocument(docNumber);
		if (doc == null) {
			throw new WTException("Document not found: " + docNumber);
		}

		// 2. Refresh object to ensure it is a valid ContentHolder
		// ContentHelper.service.getContents loads the content associations into memory
		ContentHolder holder = ContentHelper.service.getContents((ContentHolder) doc);

		// 3. Get all Secondary Content (Attachments)
		// Use ContentRoleType.SECONDARY to avoid fetching the Primary file
		QueryResult qr = ContentHelper.service.getContentsByRole(holder, ContentRoleType.SECONDARY);

		while (qr.hasMoreElements()) {
			ContentItem item = (ContentItem) qr.nextElement();
			AttachmentInfo info = new AttachmentInfo();

			// 4. Handle Physical Files (ApplicationData)
			if (item instanceof ApplicationData) {
				ApplicationData appData = (ApplicationData) item;
				info.fileName = appData.getFileName();
				info.fileSize = String.valueOf(appData.getFileSize());
				info.fileType = "File";
				info.urlLocation = ""; // Actual download requires a different stream call
				attachments.add(info);
			}
			// 5. Handle URL Links (URLData)
			else if (item instanceof URLData) {
				URLData urlData = (URLData) item;
				info.fileName = urlData.getDisplayName(); // Name displayed in UI
				info.fileType = "URL";
				info.urlLocation = urlData.getUrlLocation();
				attachments.add(info);
			}
		}

		return attachments;
	}

	/**
	 * Helper: Optimized query to get latest revision of a document
	 */
	private static WTDocument getLatestDocument(String docNumber) throws WTException {
		QuerySpec qs = new QuerySpec(WTDocument.class);
		qs.appendWhere(new SearchCondition(WTDocument.class, WTDocument.NUMBER, SearchCondition.EQUAL, docNumber),
				new int[] { 0 });
		qs.appendAnd();
		qs.appendWhere(new SearchCondition(WTDocument.class, Iterated.LATEST_ITERATION, SearchCondition.IS_TRUE),
				new int[] { 0 });

		QueryResult qr = PersistenceHelper.manager.find(qs);
		QueryResult processedQr = new LatestConfigSpec().process(qr);

		if (processedQr.hasMoreElements()) {
			return (WTDocument) processedQr.nextElement();
		}
		return null;
	}
}
