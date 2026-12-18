package hudson.plugins.favoriteview;

import static org.junit.jupiter.api.Assertions.*;

import hudson.model.User;
import java.net.URL;
import java.util.List;
import org.htmlunit.HttpMethod;
import org.htmlunit.WebRequest;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class SortableViewsTabBarTest {

    @Test
    void descriptorDisplayName(JenkinsRule j) {
        SortableViewsTabBar.DescriptorImpl descriptor =
                j.jenkins.getDescriptorByType(SortableViewsTabBar.DescriptorImpl.class);
        assertNotNull(descriptor);
        assertEquals("Sortable Views", descriptor.getDisplayName());
    }

    @Test
    void tabBarCanBeInstantiated() {
        SortableViewsTabBar tabBar = new SortableViewsTabBar();
        assertNotNull(tabBar);
    }

    @Test
    void sortViewsPersistsOrderFromSubmittedForm(JenkinsRule j) throws Exception {
        j.jenkins.setViewsTabBar(new SortableViewsTabBar());
        submitSortViews(j, "alice", "{\"itemGroup\":\"\",\"viewName\":[\"Z-View\",\"A-View\"]}");

        FavoriteViewsUserProperty property = User.getById("alice", false).getProperty(FavoriteViewsUserProperty.class);
        assertNotNull(property);
        assertEquals(List.of("Z-View", "A-View"), property.getViewsForItemGroup(""));
    }

    @Test
    void sortViewsAcceptsSingleViewName(JenkinsRule j) throws Exception {
        j.jenkins.setViewsTabBar(new SortableViewsTabBar());
        submitSortViews(j, "bob", "{\"itemGroup\":\"\",\"viewName\":\"OnlyView\"}");

        FavoriteViewsUserProperty property = User.getById("bob", false).getProperty(FavoriteViewsUserProperty.class);
        assertNotNull(property);
        assertEquals(List.of("OnlyView"), property.getViewsForItemGroup(""));
    }

    private static void submitSortViews(JenkinsRule j, String user, String json) throws Exception {
        j.jenkins.setSecurityRealm(j.createDummySecurityRealm());
        try (JenkinsRule.WebClient client = j.createWebClient()) {
            client.withBasicCredentials(user, user);
            WebRequest request = new WebRequest(
                    new URL(j.getURL(), "descriptorByName/hudson.plugins.favoriteview.SortableViewsTabBar/sortViews"),
                    HttpMethod.POST);
            request.setRequestParameters(List.of(new NameValuePair("json", json)));
            client.getPage(client.addCrumb(request));
        }
    }
}
