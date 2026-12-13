package io.jenkins.plugins.logintheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import hudson.security.HudsonPrivateSecurityRealm;
import java.util.Locale;
import jenkins.model.Jenkins;
import net.sf.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.kohsuke.stapler.StaplerRequest2;

@WithJenkins
class LoginThemeTest {

    @Test
    void getHeadAndSetHead(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setHead("Head");
        assertEquals("Head", plugin.getHead());
    }

    @Test
    void getHeaderAndSetHeader(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setHeader("Header");
        assertEquals("Header", plugin.getHeader());
    }

    @Test
    void getFooterAndSetFooter(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setFooter("Footer");
        assertEquals("Footer", plugin.getFooter());
    }

    @Test
    void getBrandingAndSetBranding(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setBranding("Branding");
        assertEquals("Branding", plugin.getBranding());
    }

    @Test
    void getCustomCSSAndSetCustomCSS(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setCustomCSS("Custom CSS");
        assertEquals("Custom CSS", plugin.getCustomCSS());
    }

    @Test
    void loginPageRendersWithDefaultTheme(JenkinsRule jenkinsRule) throws Exception {
        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains("j_username"));
        assertTrue(page.contains("j_password"));
    }

    @Test
    void loginPageRendersCustomTheme(JenkinsRule jenkinsRule) throws Exception {
        LoginTheme plugin = Jenkins.get().getExtensionList(LoginTheme.class).get(0);
        plugin.setUseDefaultTheme(false);
        plugin.setHead("<style>.custom-head { color: red; }</style>");
        plugin.setHeader("<h3>Custom header</h3>");
        plugin.setFooter("<p>Custom footer</p>");
        plugin.setBranding("/static/logo.png");

        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains(".custom-head"));
        assertTrue(page.contains("Custom header"));
        assertTrue(page.contains("Custom footer"));
        assertTrue(page.contains("j_username"));
        assertTrue(page.contains("j_password"));
    }

    @Test
    void customCssCannotBreakOutOfStyleElement(JenkinsRule jenkinsRule) throws Exception {
        LoginTheme plugin = Jenkins.get().getExtensionList(LoginTheme.class).get(0);
        plugin.setCustomCSS("body > h1 { color: red; } </style><script>alert(1)</script>");

        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains("<style>body > h1 { color: red; }"));
        assertFalse(page.contains("</style><script>"));
    }

    @Test
    void customCssCannotBreakOutOfStyleElementWithNestedPayload(JenkinsRule jenkinsRule) throws Exception {
        LoginTheme plugin = Jenkins.get().getExtensionList(LoginTheme.class).get(0);
        plugin.setCustomCSS("body{color:red}</sty</stylele><scr<script>ipt>window.LT_XSS=3</scr</script>ipt>");

        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains("<style>body{color:red}"));
        assertFalse(page.contains("</style><script>"));
        assertFalse(page.contains("<script>window.LT_XSS=3</script>"));
    }

    @Test
    void customCssSanitizationCannotBeBypassedByNestedTags(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setCustomCSS("body{color:red}</sty</stylele><scr<script>ipt>window.LT_XSS=3</scr</script>ipt><style>");

        String sanitized = plugin.getCustomCSSForStyleTag().toLowerCase(Locale.ROOT);
        assertFalse(sanitized.contains("</style"));
        assertFalse(sanitized.contains("<script"));
        assertFalse(sanitized.contains("</script"));
    }

    @Test
    void customCssSanitizationIsRepeatedUntilStable(JenkinsRule jenkinsRule) {
        LoginTheme plugin = new LoginTheme();
        plugin.setCustomCSS("</st</st</styleyleyle><scr<scr<script>iptipt>alert(1)");

        String sanitized = plugin.getCustomCSSForStyleTag().toLowerCase(Locale.ROOT);
        assertFalse(sanitized.contains("</style"));
        assertFalse(sanitized.contains("<script"));
    }

    @Test
    void signupPageRendersCustomTheme(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(new HudsonPrivateSecurityRealm(true));
        LoginTheme plugin = Jenkins.get().getExtensionList(LoginTheme.class).get(0);
        plugin.setUseDefaultTheme(false);
        plugin.setCustomCSS("body { color: red; }");

        String page =
                jenkinsRule.createWebClient().goTo("signup").getWebResponse().getContentAsString();
        assertTrue(page.contains("<style>body { color: red; }</style>"));
        assertTrue(page.contains("id=\"username\""));
    }

    @Test
    void customCssKeepsAmpersandsInUrls(JenkinsRule jenkinsRule) throws Exception {
        LoginTheme plugin = Jenkins.get().getExtensionList(LoginTheme.class).get(0);
        plugin.setCustomCSS("body { background: url(\"/logo.svg?dark=1&v=2\"); }");

        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains("url(\"/logo.svg?dark=1&v=2\")"));
        assertFalse(page.contains("&amp;v=2"));
    }

    @Test
    void testConfigure(JenkinsRule jenkinsRule) throws Exception {
        LoginTheme plugin = new LoginTheme();

        StaplerRequest2 staplerRequest = mock(StaplerRequest2.class);

        JSONObject jsonObject = new JSONObject();

        boolean result = plugin.configure(staplerRequest, jsonObject);
        verify(staplerRequest).bindJSON(eq(plugin), eq(jsonObject));
        assertTrue(result);
    }
}
