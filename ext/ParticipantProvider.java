package ext;

import wt.fc.PersistenceHelper;
import wt.fc.QueryResult;
import wt.org.WTGroup;
import wt.query.QueryException;
import wt.query.QuerySpec;
import wt.query.SearchCondition;
import wt.util.WTException;

public class ParticipantProvider {
   public static WTGroup getWTGroup(String groupName) {
      WTGroup group = null;

      try {
         QuerySpec qs = new QuerySpec(WTGroup.class);
         SearchCondition sc = new SearchCondition(WTGroup.class, "name", "=", groupName, false);
         qs.appendWhere(sc, new int[]{0});

         for(QueryResult qr = PersistenceHelper.manager.find(qs); qr.hasMoreElements(); group = (WTGroup)qr.nextElement()) {
         }
      } catch (QueryException var5) {
         var5.printStackTrace();
      } catch (WTException var6) {
         var6.printStackTrace();
      }

      return group;
   }
}
