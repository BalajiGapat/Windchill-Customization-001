package ext.splm.command;

import com.ptc.core.components.forms.DynamicRefreshInfo;
import com.ptc.core.components.forms.FormProcessingStatus;
import com.ptc.core.components.forms.FormResult;
import com.ptc.netmarkets.util.beans.NmCommandBean;

import wt.fc.Persistable;
import wt.util.WTException;

public class PromoteAction {

	public static FormResult execute(NmCommandBean cb) throws WTException {
		System.out.println("========== [PromoteAction] START ==========");

		Persistable object = cb.getPrimaryOid().getWtRef().getObject();
		System.out.println("object ===========> "+object);
		FormResult result = new FormResult(FormProcessingStatus.SUCCESS);

		if (object != null) {

			// Your logic here...

			// Set dynamic refresh to update the UI
			DynamicRefreshInfo dri = new DynamicRefreshInfo(
					cb.getPrimaryOid(),
					cb.getPrimaryOid(),
					NmCommandBean.DYNAMIC_UPD
			);

			result.addDynamicRefreshInfo(dri);
		} else {
		}

		return result;
	}
}