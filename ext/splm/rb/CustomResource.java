package ext.splm.rb;

import wt.util.resource.RBComment;
import wt.util.resource.RBEntry;
import wt.util.resource.RBUUID;
import wt.util.resource.WTListResourceBundle;

/**
 * Resource bundle for custom WTPart actions.
 */
@RBUUID("ext.splm.rb.CustomResource")
public class CustomResource extends WTListResourceBundle {

	// Keys for MyAction003
    @RBEntry("MyAction003..!!") // The Label
    @RBComment("The display label for the custom action button")
    public static final String MY_ACTION_DESCRIPTION = "part.MyAction003.description";

    @RBEntry("MyAction003")
    @RBComment("The tooltip displayed when hovering over the button")
    public static final String MY_ACTION_TOOLTIP = "part.MyAction003.tooltip";
    
    @RBEntry("MyAction003")
    @RBComment("Title for the popup window if applicable")
    public static final String MY_ACTION_TITLE = "part.MyAction003.title";

    @RBEntry("open_learning_connector.png")
    @RBComment("The Info page tab for WTPartMaster")
    public static final String MY_ACTION_ICON = "part.MyAction003.icon";
    
    // ========================================================
    
    @RBEntry("MyAction004..!!")
    @RBComment("The display label for the custom action button")
    public static final String MY_ACTION_DESCRIPTION01 = "part.MyAction004.description";

    @RBEntry("MyAction004")
    @RBComment("The tooltip displayed when hovering over the button")
    public static final String MY_ACTION_TOOLTIP02 = "part.MyAction004.tooltip";
    
    @RBEntry("MyAction004")
    @RBComment("Title for the popup window if applicable")
    public static final String MY_ACTION_TITLE03 = "part.MyAction004.title";

    @RBEntry("navigator_recentContexts.png")
    @RBComment("The Info page tab for WTPartMaster")
    public static final String MY_ACTION_ICON04 = "part.MyAction004.icon";
    
// ========================================================
    
    @RBEntry("promotePart..!!")
    @RBComment("The display label for the custom action button")
    public static final String MY_ACTION_DESCRIPTION05 = "part.promotePart.description";

    @RBEntry("promotePart")
    @RBComment("The tooltip displayed when hovering over the button")
    public static final String MY_ACTION_TOOLTIP06 = "part.promotePart.tooltip";
    
    @RBEntry("promotePart")
    @RBComment("Title for the popup window if applicable")
    public static final String MY_ACTION_TITLE07 = "part.promotePart.title";

    @RBEntry("navigator_recentContexts.png")
    @RBComment("The Info page tab for WTPartMaster")
    public static final String MY_ACTION_ICON08 = "part.promotePart.icon";
    
}
