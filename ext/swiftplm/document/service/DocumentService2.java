package ext.swiftplm.document.service;

import java.rmi.RemoteException;

import wt.doc.WTDocument;
import wt.fc.PersistenceHelper;
import wt.method.RemoteAccess;
import wt.type.TypeDefinitionReference;
import wt.type.TypedUtilityServiceHelper;
import wt.util.WTException;
import wt.util.WTPropertyVetoException;

public class DocumentService2 implements RemoteAccess {

	public static String createDocument(String documentName)
			throws WTException, RemoteException, WTPropertyVetoException {

		// 1. Create a standard WTDocument instance first
		WTDocument doc = WTDocument.newWTDocument();

		// 2. Define your subtype internal name
		String typeName = "com.swiftplm.balaji_document001"; 

		// 3. Get the TypeDefinitionReference (TDR) and assign it to the document
		// This replaces the old "newInstance" logic
		TypeDefinitionReference tdr = TypedUtilityServiceHelper.service.getTypeDefinitionReference(typeName);
		doc.setTypeDefinitionReference(tdr);

		doc.setName(documentName);

		// 4. Save the document
		doc = (WTDocument) PersistenceHelper.manager.save(doc);

		return "Successfully created subtype document: " + doc.getDisplayIdentity();
	}
}
