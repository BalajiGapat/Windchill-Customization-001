package ext.swiftplm.document.service;

import java.io.File;
import java.util.Locale;

import com.ptc.core.lwc.server.PersistableAdapter;
import com.ptc.core.meta.common.CreateOperationIdentifier;

import wt.content.ApplicationData;
import wt.content.ContentRoleType;
import wt.content.ContentServerHelper;
import wt.doc.DepartmentList;
import wt.doc.WTDocument;
import wt.fc.PersistenceHelper;
import wt.fc.collections.WTValuedHashMap;
import wt.fc.collections.WTValuedMap;
import wt.folder.Folder;
import wt.folder.FolderHelper;
import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.lifecycle.LifeCycleHelper;
import wt.lifecycle.LifeCycleManaged;
import wt.lifecycle.LifeCycleTemplate;
import wt.lifecycle.LifeCycleTemplateReference;
import wt.lifecycle.State;
import wt.method.RemoteAccess;
import wt.pom.Transaction;
import wt.session.SessionHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;
import wt.vc.VersionControlHelper;
import wt.vc.wip.CheckoutLink;
import wt.vc.wip.WorkInProgressHelper;

public class DocumentService3 implements RemoteAccess {

	public static String createDocument(String containerName, String folderPath, String documentName,
			String softTypeName, String lifecycleName, String lifecycleState, String targetRevision,
			String targetIteration, String primaryPath, String attachment1Path) throws WTException {

		Transaction trx = new Transaction();

		try {

			// Start transaction to ensure atomic operation
			trx.start();

			// Establish Windchill session
			String currentUser = SessionHelper.manager.getPrincipal().getName();
			System.out.println("Executing as user: " + currentUser);

			// Create document using Soft Type (custom type)
			WTDocument doc = createDocumentObject(softTypeName, documentName);

			// Get container (Product context)
			WTContainerRef containerRef = getContainer(containerName);

			// Assign document to container (mandatory in Windchill)
			assignContainer(doc, containerRef);

			// Get or create folder dynamically
			Folder folder = getOrCreateFolder(folderPath, containerRef);

			// Assign folder location to document
			assignFolder(doc, folder);

			// First save is required before lifecycle & version operations
			doc = (WTDocument) PersistenceHelper.manager.save(doc);

			// Apply lifecycle template + initial state
			doc = applyLifecycle(doc, containerRef, lifecycleName, lifecycleState);

			// Attach primary and secondary content
			attachContents(doc, primaryPath, attachment1Path);

			// Change the revision
			doc = reviseDocument(doc, targetRevision, containerRef, lifecycleName, lifecycleState);

			// Change the Iteration
			doc = iterateDocument(doc, targetIteration);

			// Commit transaction only after all steps succeed
			trx.commit();
			trx = null;

			return buildSuccessMessage(doc, containerName, folderPath, lifecycleName, lifecycleState, primaryPath,
					attachment1Path);

		} catch (wt.util.WTPropertyVetoException e) {
			throw new WTException(e, "Validation failed during document creation.");
		} catch (wt.content.ContentException e) {
			System.out.println("Failed to attach files to the document.");
			throw e;
		} catch (Exception e) {
			throw new WTException(e, "An unexpected error occurred in DocumentService3.");
		} finally {
			if (trx != null) {
				// Rollback ensures no partial data is saved
				trx.rollback();
			}
		}
	}

	// ========= SMALL RESPONSIBILITY METHODS =========

	private static WTDocument createDocumentObject(String softTypeName, String documentName) throws Exception {

		Locale locale = SessionHelper.getLocale();

		// 1. Create adapter
		PersistableAdapter adapter = new PersistableAdapter(softTypeName, locale, new CreateOperationIdentifier());

		// 2. Set SOFT attributes
		setSoftTypeAttributes(adapter);

		// 3. Apply to get the transient object bean (in-memory) WTDocument
		WTDocument doc = (WTDocument) adapter.apply();

		// 4. SET SYSTEM (Hard) ATTRIBUTES DIRECTLY
		setHardAttributes(doc, documentName);

		return doc;
	}

	private static void setSoftTypeAttributes(PersistableAdapter adapter) throws WTException {
		// 1. Load Soft Attributes (Custom)
		adapter.load("UserName", "State", "Cost");

		// 2. Set CUSTOM attributes
		adapter.set("UserName", "Akash Jadhav");
		adapter.set("State", "Maharashtra");
		adapter.set("Cost", 500L);
	}

	private static void setHardAttributes(WTDocument doc, String documentName) throws WTPropertyVetoException {

		doc.setName(documentName);

		doc.setDepartment(DepartmentList.toDepartmentList("DESIGN"));

		doc.setDescription("This is description from Akash.");
	}

	private static WTContainerRef getContainer(String productName) throws WTException {

		String containerPath = "/wt.inf.container.OrgContainer=SwiftPLM" + "/wt.pdmlink.PDMLinkProduct=" + productName;

		return WTContainerHelper.service.getByPath(containerPath);
	}

	private static void assignContainer(WTDocument doc, WTContainerRef containerRef) throws WTPropertyVetoException {
		doc.setContainerReference(containerRef);
	}

	private static Folder getOrCreateFolder(String folderPath, WTContainerRef containerRef) throws WTException {

		Folder folder;

		try {
			// Try to get existing folder
			folder = FolderHelper.service.getFolder(folderPath, containerRef);
		} catch (Exception e) {

			System.out.println("Folder not found. Creating path: " + folderPath);

			// Unsupported API do not use it
			// folder = FolderHelper.service.saveFolderPath(folderPath, containerRef);

			// Get the administrative domain from the container (Required for the supported
			// method)
			wt.admin.AdminDomainRef domainRef = containerRef.getReferencedContainer().getDomainRef();

			// createSubFolder(String path, AdminDomainRef domain_ref, WTContainerRef
			// container_ref)
			folder = FolderHelper.service.createSubFolder(folderPath, domainRef, containerRef);

			System.out.println("Successfully created folder: " + folder.getName());
		}

		return folder;
	}

	private static void assignFolder(WTDocument doc, Folder folder) throws WTException {

		WTValuedMap map = new WTValuedHashMap();
		map.put(doc, folder);
		FolderHelper.assignLocations(map);
	}

	private static WTDocument applyLifecycle(WTDocument doc, WTContainerRef containerRef, String lifecycleName,
			String lifecycleState) throws WTException, WTPropertyVetoException {

		LifeCycleTemplate lcTemplate = LifeCycleHelper.service.getLifeCycleTemplate(lifecycleName, containerRef);

		if (lcTemplate != null) {

			LifeCycleTemplateReference lcTemplateRef = LifeCycleTemplateReference
					.newLifeCycleTemplateReference(lcTemplate);

			doc = (WTDocument) LifeCycleHelper.service.reassign(doc, lcTemplateRef);
			// doc = (WTDocument)LifeCycleHelper.setLifeCycle(doc, lcTemplate);

			doc = (WTDocument) LifeCycleHelper.service.setLifeCycleState(doc, State.toState(lifecycleState));

			doc = (WTDocument) PersistenceHelper.manager.refresh(doc);

		}

		return doc;
	}

	private static void attachContents(WTDocument doc, String primaryPath, String attachmentPath) throws Exception {

		if (primaryPath != null && !primaryPath.isEmpty()) {
			attachContent(doc, primaryPath, ContentRoleType.PRIMARY);
		}

		if (attachmentPath != null && !attachmentPath.trim().isEmpty()) {
			attachContent(doc, attachmentPath, ContentRoleType.SECONDARY);
		}
	}

	private static String buildSuccessMessage(WTDocument doc, String productName, String folderPath,
			String lifecycleName, String lifecycleState, String primaryPath, String attachmentPath) {

		return "Document Created Successfully!\n\n" + "Name            : " + doc.getName() + "\n" + "Product         : "
				+ productName + "\n" + "Folder          : " + folderPath + "\n" + "LifecycleName   : " + lifecycleName
				+ "\n" + "LifecycleState  : " + lifecycleState + "\n" + "Version         : "
				+ doc.getVersionIdentifier().getValue() + "\n" + "Iteration       : "
				+ doc.getIterationIdentifier().getValue() + "\n" + "Primary File    : "
				+ (primaryPath != null ? "Attached" : "Not Provided") + "\n" + "Attachment      : "
				+ (attachmentPath != null && !attachmentPath.isEmpty() ? "Attached" : "Not Provided") + "\n"
				+ "\nThe document is now available in the specified folder under the selected product.";
	}

	private static void attachContent(WTDocument doc, String filePath, ContentRoleType role) throws Exception {

		File file = new File(filePath);

		if (!file.exists()) {
			throw new WTException("File not found at: " + filePath);
		}

		ApplicationData appData = ApplicationData.newApplicationData(doc);

		appData.setFileName(file.getName());
		appData.setRole(role);

		appData = ContentServerHelper.service.updateContent(doc, appData, filePath);

		PersistenceHelper.manager.refresh(doc);
	}

	private static WTDocument reviseDocument(WTDocument document, String targetRevision, WTContainerRef containerRef,
			String lifecycleName, String lifecycleState) throws WTPropertyVetoException, WTException {

		String currentRevision = document.getVersionIdentifier().getValue();
		while (!currentRevision.equals(targetRevision)) {
			document = (WTDocument) VersionControlHelper.service.newVersion(document);
			document = (WTDocument) PersistenceHelper.manager.save(document);

			// 🔥 IMPORTANT: Reapply lifecycle after revision
			document = applyLifecycle(document, containerRef, lifecycleName, lifecycleState);

			currentRevision = document.getVersionIdentifier().getValue();
		}

		return document;
	}

	private static WTDocument iterateDocument(WTDocument document, String targetIteration)
			throws WTException, WTPropertyVetoException {

		String currentIteration = document.getIterationIdentifier().getValue();

		while (!currentIteration.equals(targetIteration)) {
			Folder folder = WorkInProgressHelper.service.getCheckoutFolder();
			CheckoutLink link = WorkInProgressHelper.service.checkout(document, folder, "Auto Iteration");
			WTDocument workingCopy = (WTDocument) link.getWorkingCopy();
			document = (WTDocument) WorkInProgressHelper.service.checkin(workingCopy, "Iteration update");

			currentIteration = document.getIterationIdentifier().getValue();

		}

		return document;
	}

	/**
	 * Changes the lifecycle state of a given object.
	 * 
	 * @param obj       The object (WTDocument, WTPart, etc.) to update.
	 * @param stateName The internal name of the state (e.g., "RELEASED", "INWORK").
	 * @return The updated object.
	 */
	public static LifeCycleManaged setState(LifeCycleManaged obj, String stateName) throws WTException {

	    try {
	        // Convert String to State object
	        State state = State.toState(stateName);

	        // Apply the state change
	        obj = LifeCycleHelper.service.setLifeCycleState(obj, state);

			// Refresh from database
	        return (LifeCycleManaged) PersistenceHelper.manager.refresh(obj);

	    } catch (WTException e) {
	        // Already meaningful → just propagate
	        throw e;

	    } catch (IllegalArgumentException e) {
	        // State conversion issue
	        throw new WTException(e, "Invalid state provided: " + stateName);

	    } catch (Exception e) {
	        // Unexpected system failure
	        System.out.println("Unexpected error while setting lifecycle state: " + e.getMessage());
	        throw new WTException(e, "Failed to change state to: " + stateName);
	    }
	}

}
