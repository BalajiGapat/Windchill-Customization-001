package ext;

import java.lang.reflect.InvocationTargetException;
import java.rmi.RemoteException;

import wt.fc.ObjectIdentifier;
import wt.fc.ObjectNoLongerExistsException;
import wt.fc.PersistenceHelper;
import wt.method.RemoteAccess;
import wt.util.WTException;
import wt.workflow.engine.ProcessData;
import wt.workflow.engine.WfProcess;

public class SetWorkflowLevelVariableInWFNode implements RemoteAccess {

	public static void main(String[] args) throws WTException, RemoteException, InvocationTargetException {

		Long processId = 73244620L;
		String variableName = "CityName";
		String variableValue = "Pune";

		wt.method.RemoteMethodServer rms = wt.method.RemoteMethodServer.getDefault();
		rms.setUserName("wcadmin");
		rms.setPassword("wcadmin");

		Class[] argTypes = { Long.class, String.class, String.class };
		Object[] argValues = { processId, variableName, variableValue };

		rms.invoke("wrapperMethod1", "ext.SetWorkflowLevelVariableInWFNode", null, argTypes, argValues);

	}

	public static void setWorkflowLevelVariable22(WfProcess process, String variableName, String variableValue)
			throws WTException {

		System.out.println(
				"==============> in setWorkflowLevelVariable22 ==>> Setting process variable value to default value");

		ProcessData data = process.getContext();

		String oldValue = (String) data.getValue(variableName);
		System.out.println("===========> old Value: " + oldValue);

		if (variableValue == null)
			variableValue = "Banglore";

		data.setValue(variableName, variableValue);

		PersistenceHelper.manager.save(process);

		String updatedValue = (String) data.getValue(variableName);
		System.out.println("===========> updated Value: " + updatedValue);
		System.out.println("===========> updated Value.toUpperCase: " + updatedValue.toUpperCase());

	}

	public static void wrapperMethod1(Long processId, String variableName, String variableValue) throws WTException {
		// 1. Fetch the object on the SERVER
		String oidStr = "wt.workflow.engine.WfProcess:" + processId;
		ObjectIdentifier objectIdentifier = ObjectIdentifier.newObjectIdentifier(oidStr);
		WfProcess process = (WfProcess) PersistenceHelper.manager.refresh(objectIdentifier);

		// 2. Call your specific logic method
		setWorkflowLevelVariable22(process, variableName, variableValue);
	}

	// ========== Through NullPointerException ============

	public static void main2(String[] args) throws RemoteException, InvocationTargetException {

		wt.method.RemoteMethodServer rms = wt.method.RemoteMethodServer.getDefault();
		rms.setUserName("wcadmin");
		rms.setPassword("wcadmin");

		Long processId = 73244620L;
		String variableName = "cityName";

		Class[] argTypes = { Long.class, String.class };
		Object[] argValues = { processId, variableName };

		rms.invoke("wrapperMethod2", "ext.SetWorkflowLevelVariableInWFNode", null, argTypes, argValues);

	}

	public static void createNullPointerException(WfProcess process, String variableName) {
		System.out.println("==============> Attempting to trigger NPE for: " + variableName);

		// 1. Get the workflow context data
		wt.workflow.engine.ProcessData data = process.getContext();

		// 2. Fetch the actual VALUE of the variable from the process.
		// Since 'CityName' is null in your workflow, 'val' will be null.
		Object val = data.getValue(variableName);

		System.out.println("==============> Variable value is: " + val);

		// 3. This will now throw a NullPointerException because 'val' is null.
		val.toString();
	}

	public static void wrapperMethod2(Long processId, String variableName) throws WTException {
		// 1. Fetch the object on the SERVER
		String oidStr = "wt.workflow.engine.WfProcess:" + processId;
		ObjectIdentifier objectIdentifier = ObjectIdentifier.newObjectIdentifier(oidStr);
		WfProcess process = (WfProcess) PersistenceHelper.manager.refresh(objectIdentifier);

		// 2. Call your specific logic method
		createNullPointerException(process, variableName);
	}

}
