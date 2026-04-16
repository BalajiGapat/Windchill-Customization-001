package ext.splm.datautility;

import java.util.Iterator;
import java.util.List;

import org.apache.logging.log4j.Logger;

import com.ptc.core.components.descriptor.ColumnDescriptor;
import com.ptc.core.components.descriptor.ColumnDescriptorFactory;
import com.ptc.core.components.descriptor.ComponentDescriptor;
import com.ptc.core.components.descriptor.DataUtility;
import com.ptc.core.components.descriptor.JCAContext;
import com.ptc.core.components.descriptor.JCAObject;
import com.ptc.core.components.descriptor.ModelContext;
import com.ptc.core.components.util.AttributeHelper;
import com.ptc.core.components.util.BeanFactoryBuilder;
import com.ptc.core.components.util.BeanHelper;
import com.ptc.core.components.util.DefinitionDescriptorBean;
import com.ptc.core.meta.common.AttributeTypeIdentifier;
import com.ptc.core.meta.container.common.AttributeTypeSummary;
import com.ptc.core.meta.descriptor.common.DefinitionDescriptor;
import com.ptc.core.ui.resources.ComponentType;
import com.ptc.core.ui.resources.ComponentTypeResourceLocalizer;

import wt.log4j.LogR;
import wt.session.SessionHelper;
import wt.util.WTException;

public abstract class AbstractDataUtility implements DataUtility {

	private static Logger labelLog = LogR.getLoggerInternal("com.ptc.core.components.labels");

	private static Logger log = LogR.getLoggerInternal(AbstractDataUtility.class.getName());

	private static DefinitionDescriptorBean DEFINITION_DESCRIPTOR_BEAN = (DefinitionDescriptorBean) BeanFactoryBuilder
			.getDefault().getBean(DefinitionDescriptorBean.class);

	public void setModelData(String paramString, List<?> paramList, ModelContext paramModelContext) throws WTException {
	}

	public String getLabel(String paramString, ModelContext paramModelContext) throws WTException {
		return getLabel(paramModelContext.getDescriptor(), null, paramModelContext);
	}

	protected String getLabel(ComponentDescriptor paramComponentDescriptor, JCAObject paramJCAObject,
			JCAContext paramJCAContext) throws WTException {

		String str = paramComponentDescriptor.getLabel();
		if (str == null) {

			str = (String) paramComponentDescriptor.getProperty("tableViewLabel");
			if (str != null && labelLog.isTraceEnabled()) {
				labelLog.trace("[ABSTRACT DATA UTILITY] Found label in table view for id: "
						+ paramComponentDescriptor.getId() + " Label=\"" + str + "\"");
			}

			if (str == null) {

				if (!paramComponentDescriptor.getProperty("isIBA", false)) {
					str = getComponentBasedLabel(paramComponentDescriptor, paramJCAContext);
				}

				if (str == null) {
					if (labelLog.isTraceEnabled()) {
						labelLog.trace("[ABSTRACT DATA UTILITY] No component based label was found.");
					}

					str = getIntrospectionBasedLabel(paramComponentDescriptor, paramJCAObject, paramJCAContext);
					if (str == null && labelLog.isTraceEnabled()) {
						labelLog.trace("[ABSTRACT DATA UTILITY] No introspected label found for component id: "
								+ paramComponentDescriptor.getId());
					}
				}
			}

		} else if (labelLog.isTraceEnabled()) {
			labelLog.trace("[ABSTRACT DATA UTILITY] Found label in descriptor for id: "
					+ paramComponentDescriptor.getId() + " Label=\"" + str + "\"");
		}

		return str;
	}

	protected String getComponentBasedLabel(ComponentDescriptor paramComponentDescriptor, JCAContext paramJCAContext)
			throws WTException {

		String str = null;
		ComponentType componentType = paramJCAContext.getComponentType(paramComponentDescriptor);

		if (componentType != null) {
			String str1 = getLabelKey(paramComponentDescriptor.getId());
			str = ComponentTypeResourceLocalizer.getLocalizedMessage(componentType, str1, null,
					SessionHelper.getLocale());

			if (str != null && labelLog.isDebugEnabled()) {
				labelLog.debug("[ABSTRACT DATA UTILITY] Found label in component type for id: "
						+ paramComponentDescriptor.getId() + " Label=\"" + str + "\" Type=\""
						+ String.valueOf(componentType) + "\"");
			}
		}

		return str;
	}

	protected String getIntrospectionBasedLabel(ComponentDescriptor paramComponentDescriptor, JCAObject paramJCAObject,
			JCAContext paramJCAContext) throws WTException {

		String str1 = null;
		String str2 = getMainClassName(paramComponentDescriptor, paramJCAContext);
		String str3 = paramComponentDescriptor.getId();

		if (str2 != null) {

			str1 = getSoftLabel(paramComponentDescriptor, paramJCAObject, paramJCAContext, true);

			if (str1 == null || str1.equals(paramComponentDescriptor.getModelAttribute())) {

				if (labelLog.isTraceEnabled()) {
					labelLog.trace("[ABSTRACT DATA UTILITY] No TypeDefinition-based label for property: \"" + str2 + "."
							+ str3 + "\"");
				}

				str1 = getPropertyDisplayName(str3, str2);

				if (str1 == null) {

					if (labelLog.isTraceEnabled()) {
						labelLog.trace("[ABSTRACT DATA UTILITY] No introspection-based label for property: \"" + str2
								+ "." + str3 + "\"");
					}

					boolean bool = false;
					List list = paramComponentDescriptor.getModelAttributes();

					if (list != null) {
						Iterator iterator = list.iterator();

						while (!bool && iterator.hasNext()) {
							String str = String.valueOf(iterator.next());
							str1 = getPropertyDisplayName(str, str2);

							if (str1 != null) {
								bool = true;

								if (labelLog.isDebugEnabled()) {
									labelLog.debug("[ABSTRACT DATA UTILITY] Found label by introspection for id: "
											+ str3 + " Label=\"" + str1 + "\" Property=\"" + str2 + "." + str + "\"");
								}

								continue;
							}

							if (labelLog.isTraceEnabled()) {
								labelLog.trace("[ABSTRACT DATA UTILITY] No introspection-based label for property: \""
										+ str2 + "." + str + "\"");
							}
						}
					}

				} else if (labelLog.isDebugEnabled()) {
					labelLog.debug("[ABSTRACT DATA UTILITY] Found label by introspection for id: " + str3 + " Label=\""
							+ str1 + "\" Property=\"" + str2 + "." + str3 + "\"");
				}

			} else if (labelLog.isTraceEnabled()) {
				labelLog.debug("[ABSTRACT DATA UTILITY] Found label from TypeDefinition for id: " + str3 + " Label=\""
						+ str1 + "\" Attribute=\"" + str2 + "." + str3 + "\"");
			}

		} else if (labelLog.isTraceEnabled()) {
			labelLog.trace(
					"[ABSTRACT DATA UTILITY] Could not get label from introspection because the component hasno main type. Component: "
							+ str3);
		}

		if (str1 == null) {
			str1 = getSoftLabel(paramComponentDescriptor, paramJCAObject, paramJCAContext, false);
		}

		return str1;
	}

	protected String getPropertyDisplayName(String paramString1, String paramString2) throws WTException {
		return BeanHelper.getPropertyDisplayName(paramString1, paramString2);
	}

	protected String getMainClassName(ComponentDescriptor paramComponentDescriptor, JCAContext paramJCAContext)
			throws WTException {

		String str = paramComponentDescriptor.getMainClassName();

		if (str == null && paramJCAContext != null) {
			ComponentDescriptor componentDescriptor = paramJCAContext.getParentDescriptor();
			if (componentDescriptor != null) {
				str = componentDescriptor.getMainClassName();
			}
		}

		return str;
	}

	protected String getSoftLabel(ComponentDescriptor paramComponentDescriptor, JCAObject paramJCAObject,
			JCAContext paramJCAContext, boolean paramBoolean) throws WTException {

		if (labelLog.isTraceEnabled()) {
			labelLog.trace(
					"[ABSTRACT DATA UTILITY] Looking for soft label for id: " + paramComponentDescriptor.getId());
		}

		String str = null;
		AttributeTypeSummary attributeTypeSummary = null;

		if (paramJCAObject != null) {
			attributeTypeSummary = paramJCAObject.getATS(paramComponentDescriptor.getModelAttributeString());
		} else if (paramJCAContext instanceof ModelContext
				&& paramComponentDescriptor == ((ModelContext) paramJCAContext).getDescriptor()) {

			ModelContext modelContext = (ModelContext) paramJCAContext;
			attributeTypeSummary = modelContext.getATS();

			if (attributeTypeSummary == null) {
				attributeTypeSummary = modelContext.getLabelATS();
			}

			if (attributeTypeSummary == null && paramComponentDescriptor != null) {

				AttributeTypeIdentifier attributeTypeIdentifier = null;

				if (paramBoolean) {
					attributeTypeIdentifier = AttributeHelper.getATI(paramComponentDescriptor.getId(),
							paramComponentDescriptor.getMainType(), false);
				} else {
					attributeTypeIdentifier = AttributeHelper.getATI(paramComponentDescriptor.getId(),
							wt.fc.Persistable.class, false);
				}

				if (attributeTypeIdentifier != null) {
					DefinitionDescriptor definitionDescriptor = DEFINITION_DESCRIPTOR_BEAN.get(attributeTypeIdentifier,
							SessionHelper.getLocale(), false);

					if (definitionDescriptor != null) {
						str = definitionDescriptor.getDisplay();
					} else if (labelLog.isTraceEnabled()) {
						labelLog.trace("[ABSTRACT DATA UTILITY] Unable to find DefinitionDescriptor for id: "
								+ paramComponentDescriptor.getId());
					}

				} else if (labelLog.isTraceEnabled()) {
					labelLog.trace("[ABSTRACT DATA UTILITY] Unable to find an ATI on Persitable class for id: "
							+ paramComponentDescriptor.getId());
				}
			}
		}

		if (attributeTypeSummary != null) {
			str = attributeTypeSummary.getLabel();
		}

		if (str != null && labelLog.isDebugEnabled()) {
			labelLog.debug("[ABSTRACT DATA UTILITY] Found label in AttributeTypeSummary for id: "
					+ paramComponentDescriptor.getId() + " Label=\"" + str + "\"");
		}

		return str;
	}

	protected String getLabelKey(String paramString) {
		return BeanHelper.getResourceKey(paramString);
	}

	public List<?> getModelAttributes(String paramString, ModelContext paramModelContext) throws WTException {
		return paramModelContext.getDescriptor().getModelAttributes();
	}

	public String getToolTip(String paramString, ModelContext paramModelContext) throws WTException {
		return null;
	}

	public void initializeDescriptor(ComponentDescriptor paramComponentDescriptor) throws WTException {
	}

	public static JCAObject resolveJCAObject(Object paramObject, ModelContext paramModelContext) {

		JCAObject jCAObject = paramModelContext.getJCAObject();

		if (jCAObject != null) {
			if (!eq(paramObject, jCAObject.getBackingObject())) {

				if (log.isTraceEnabled()) {
					log.trace("JCAObject had different backing object than datum, creating new JCAObject for datum: "
							+ String.valueOf(paramObject));
				}

				paramModelContext.setModelObject(paramObject);
				jCAObject = paramModelContext.getJCAObject();
			}

		} else if (paramObject != null) {

			if (log.isTraceEnabled()) {
				log.trace("JCAObject was null and datum wasn't, creating new JCAObject for: "
						+ String.valueOf(paramObject));
			}

			paramModelContext.setModelObject(paramObject);
			jCAObject = paramModelContext.getJCAObject();
		}

		return jCAObject;
	}

	private static boolean eq(Object paramObject1, Object paramObject2) {
		return (paramObject1 == null) ? (paramObject2 == null) : paramObject1.equals(paramObject2);
	}

	public ColumnDescriptor getColumnDescriptor(String paramString, ModelContext paramModelContext) {

		return ColumnDescriptorFactory.getInstance().newDefaultColumn(paramString, paramModelContext);
	}
}