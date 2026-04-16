package ext.splm.validator;

import java.util.Locale;

import com.ptc.core.ui.validation.DefaultUIComponentValidator;
import com.ptc.core.ui.validation.UIValidationCriteria;
import com.ptc.core.ui.validation.UIValidationKey;
import com.ptc.core.ui.validation.UIValidationResult;
import com.ptc.core.ui.validation.UIValidationResultSet;
import com.ptc.core.ui.validation.UIValidationStatus;

import wt.fc.Persistable;
import wt.lifecycle.LifeCycleManaged;
import wt.util.WTException;

public class InWorkStateValidator extends DefaultUIComponentValidator {

	@Override
	public UIValidationResultSet performFullPreValidation(UIValidationKey key, UIValidationCriteria criteria,
			Locale locale) throws WTException {

		System.out.println("========== [InWorkStateValidator] START ==========");

		UIValidationResultSet resultSet = UIValidationResultSet.newInstance();

		Persistable target = criteria.getContextObject().getObject();

		if (target instanceof LifeCycleManaged) {

			String state = ((LifeCycleManaged) target).getLifeCycleState().toString();

			// Gray out (DISABLE) if state is RELEASED
			if ("RELEASED".equalsIgnoreCase(state)) {
				resultSet.addResult(UIValidationResult.newInstance(key, UIValidationStatus.DISABLED));
			} else {
				resultSet.addResult(UIValidationResult.newInstance(key, UIValidationStatus.ENABLED));
			}
		} else {
		}

		return resultSet;
	}

	@Override
	public UIValidationResultSet performLimitedPreValidation(UIValidationKey key, UIValidationCriteria criteria,
			Locale locale) throws WTException {

		return performFullPreValidation(key, criteria, locale);
	}
}