package ext.splm.filter;

import com.ptc.core.ui.validation.DefaultSimpleValidationFilter;
import com.ptc.core.ui.validation.UIValidationCriteria;
import com.ptc.core.ui.validation.UIValidationKey;
import com.ptc.core.ui.validation.UIValidationStatus;

import wt.inf.container.WTContainerHelper;
import wt.inf.container.WTContainerRef;
import wt.org.WTPrincipal;
import wt.session.SessionHelper;

public class SiteAdminRoleFilter extends DefaultSimpleValidationFilter {

	@Override
	public UIValidationStatus preValidateAction(UIValidationKey key, UIValidationCriteria criteria) {

		System.out.println("========== [SiteAdminRoleFilter] START ==========");

		try {
			WTPrincipal currentUser = SessionHelper.manager.getPrincipal();

			WTContainerRef siteRef = WTContainerHelper.service.getExchangeRef();

			boolean isAdmin = WTContainerHelper.service.isAdministrator(siteRef, currentUser);

			if (isAdmin) {
				return UIValidationStatus.ENABLED;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return UIValidationStatus.HIDDEN;
	}
}