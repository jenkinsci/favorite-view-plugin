package hudson.plugins.favoriteview;

import hudson.model.User;
import hudson.views.ViewsTabBarDescriptor;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.kohsuke.stapler.StaplerRequest2;
import org.kohsuke.stapler.StaplerResponse2;
import org.kohsuke.stapler.verb.POST;

public abstract class AbstractFavoriteViewsTabBarDescriptor extends ViewsTabBarDescriptor {

    @POST
    public void doSortViews(StaplerRequest2 req, StaplerResponse2 resp) throws ServletException, IOException {
        User user = User.current();
        if (user != null) {
            JSONObject src = req.getSubmittedForm();
            if (src == null || !src.has("itemGroup") || !src.has("viewName")) {
                redirectBack(req, resp);
                return;
            }
            // buildFormTree() serializes a single repeated input as a plain
            // string, so handle both a scalar value and an array of names.
            List<String> viewNames = new ArrayList<>();
            Object submittedNames = src.get("viewName");
            if (submittedNames instanceof JSONArray array) {
                array.forEach(name -> viewNames.add(name.toString()));
            } else {
                viewNames.add(submittedNames.toString());
            }
            FavoriteViewsUserProperty property = user.getProperty(FavoriteViewsUserProperty.class);
            if (property == null) {
                property = new FavoriteViewsUserProperty();
                user.addProperty(property);
            }
            property.setViewsForItemGroup(src.getString("itemGroup"), viewNames);
            user.save();
        }
        redirectBack(req, resp);
    }

    /**
     * Browsers may omit the Referer header (privacy settings, strict referrer policy).
     * Redirecting with a null URL fails with an NPE, which would break saving the order.
     */
    private static void redirectBack(StaplerRequest2 req, StaplerResponse2 resp) throws IOException {
        String referer = req.getReferer();
        resp.sendRedirect2(referer != null ? referer : req.getContextPath() + "/");
    }
}
