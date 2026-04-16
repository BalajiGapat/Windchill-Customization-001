package ext.swiftplm.document.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import wt.doc.WTDocument;
import wt.fc.PersistenceHelper;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.method.RemoteAccess;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class DocumentService implements RemoteAccess {

	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentService.class);

	public static String createDocument(String productName, String folderPath, String documentName) throws WTException {

		validateInputs(productName, folderPath, documentName);

		WTContainerRef containerRef = getContainerRef(productName);

		Folder folder = getOrCreateFolder(containerRef, folderPath);

		if (folder == null) {
			throw new WTException("Folder creation failed.");
		}

		WTDocument document = WTDocument.newWTDocument();

		try {
			document.setName(documentName);
			document.setContainerReference(containerRef);
		} catch (WTPropertyVetoException e) {
			e.printStackTrace();
			throw new WTException(e);
		}

		assignFolder(document, folder);

		document = (WTDocument) PersistenceHelper.manager.save(document);

		LOGGER.info("Document created successfully: {}", document.getName());
		System.out.println("Document created successfully: " + document.getName());

		return "Document created successfully: " + document.getName();
	}

	private static void assignFolder(WTDocument document, Folder folder) throws WTException {

		WTValuedMap map = new WTValuedHashMap();
		map.put(document, folder);
		FolderHelper.assignLocations(map);

	}

	private static Folder getOrCreateFolder(WTContainerRef containerRef, String folderPath) throws WTException {

		try {
			return FolderHelper.service.getFolder(folderPath, containerRef);
		} catch (WTException e) {
			System.out.println("Folder not found. Creating folder: " + folderPath);
			return FolderHelper.service.saveFolderPath(folderPath, containerRef);
		}

	}

	private static WTContainerRef getContainerRef(String productName) throws WTException {

		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM" + "/wt.pdmlink.PDMLinkProduct="
				+ productName.trim();

		WTContainerRef containerRef = null;
		try {
			containerRef = WTContainerHelper.service.getByPath(containerPath);
		} catch (WTException e) {
			e.printStackTrace();
			throw new WTException("Failed to get container for product: " + productName);
		}

		return containerRef;
	}

	private static void validateInputs(String productName, String folderPath, String documentName) throws WTException {

		if (productName == null || productName.trim().isEmpty()) {
			throw new WTException("Product name cannot be empty");
		}

		if (folderPath == null || folderPath.trim().isEmpty()) {
			throw new WTException("Folder path cannot be empty");
		}

		if (documentName == null || documentName.trim().isEmpty()) {
			throw new WTException("Document name cannot be empty");
		}
	}

	// ===========================================================================

}