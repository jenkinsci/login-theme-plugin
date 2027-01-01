package io.jenkins.plugins.logintheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import hudson.security.HudsonPrivateSecurityRealm;
import java.util.Locale;
import net.sf.json.JSONObject;
import org.htmlunit.html.HtmlPage;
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
    void customCSSRenderedInStyleElement(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
        String css = "body { background-color: rgb(1, 2, 3); }";
        plugin.setCustomCSS(css);
        String content =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(content.contains("<style>" + css + "</style>"), content);
        assertFalse(content.contains("style=\"" + css + "\""), content);
    }

    @Test
    void customCSSCannotBreakOutOfStyleElement(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
        plugin.setCustomCSS("div > p { color: red; }");
        assertEquals("div > p { color: red; }", plugin.getCustomCSS());
        assertEquals("div > p { color: red; }", plugin.getCustomCSSForStyleTag());

        String payload = "body{color:red} </style><script>window.LT_XSS=1</script>"
                + " </STYLE ><script>window.LT_XSS=2</script>"
                + " </st</styleyle><script>window.LT_XSS=3</script>"
                + " </style/><script>window.LT_XSS=4</script>"
                + " </style\t><script>window.LT_XSS=5</script>";
        plugin.setCustomCSS(payload);
        assertFalse(
                plugin.getCustomCSSForStyleTag().toLowerCase().contains("</style"), plugin.getCustomCSSForStyleTag());
        HtmlPage page = jenkinsRule.createWebClient().goTo("login");
        String content = page.getWebResponse().getContentAsString();
        assertFalse(content.contains("</style><script>window.LT_XSS=1"), content);
        assertFalse(content.toLowerCase().contains("</style ><script>window.lt_xss=2"), content);
        assertFalse(content.contains("</st</styleyle><script>window.LT_XSS=3"), content);
        assertFalse(content.contains("</style/><script>window.LT_XSS=4"), content);
        assertFalse(content.contains("</style\t><script>window.LT_XSS=5"), content);
        page.getElementsByTagName("script")
                .forEach(script -> assertFalse(script.getTextContent().contains("LT_XSS"), script.getTextContent()));
    }

    @Test
    void customCSSPreservesQuotedStyleCloseSequence(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
        String css = "a::after { content: \"</style>\"; }";
        plugin.setCustomCSS(css);
        assertEquals(css, plugin.getCustomCSS());
        assertEquals("a::after { content: \"\\3c /style>\"; }", plugin.getCustomCSSForStyleTag());

        String content =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(content.contains("<style>a::after { content: \"\\3c /style>\"; }</style>"), content);

        plugin.setCustomCSS("a::after { content: \"</STYLE>\"; }");
        assertEquals("a::after { content: \"\\3c /STYLE>\"; }", plugin.getCustomCSSForStyleTag());
    }

    @Test
    void loginPageRendersWithDefaultThemeAndNullFields(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
        plugin.setUseDefaultTheme(true);
        plugin.setHead(null);
        plugin.setHeader(null);
        plugin.setFooter(null);
        plugin.setCustomCSS(null);

        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains("j_username"));
        assertTrue(page.contains("j_password"));
        assertFalse(page.contains("<style></style>"), page);
    }

    @Test
    void loginPageRendersCustomTheme(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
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
    void signupPageRendersCustomTheme(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(new HudsonPrivateSecurityRealm(true));
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
        plugin.setUseDefaultTheme(false);
        plugin.setCustomCSS("body { color: red; }");

        String page =
                jenkinsRule.createWebClient().goTo("signup").getWebResponse().getContentAsString();
        assertTrue(page.contains("<style>body { color: red; }</style>"), page);
        assertTrue(page.contains("id=\"username\""), page);
    }

    @Test
    void customCssKeepsAmpersandsInUrls(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);
        plugin.setCustomCSS("body { background: url(\"/logo.svg?dark=1&v=2\"); }");

        String page =
                jenkinsRule.createWebClient().goTo("login").getWebResponse().getContentAsString();
        assertTrue(page.contains("url(\"/logo.svg?dark=1&v=2\")"), page);
        assertFalse(page.contains("&amp;v=2"), page);
    }

    @Test
    void customCssCannotBreakOutOfStyleElementWithNestedPayloads(JenkinsRule jenkinsRule) throws Exception {
        jenkinsRule.jenkins.setSecurityRealm(jenkinsRule.createDummySecurityRealm());
        LoginTheme plugin =
                jenkinsRule.jenkins.getExtensionList(LoginTheme.class).get(0);

        String nestedPayload = "body{color:red}</sty</stylele><script>window.LT_XSS=3</script><style>"
                + " </st</st</styleyleyle><scr<script>ipt>window.LT_XSS=4</scr</script>ipt>";
        plugin.setCustomCSS(nestedPayload);

        String sanitized = plugin.getCustomCSSForStyleTag();
        assertFalse(sanitized.toLowerCase(Locale.ROOT).contains("</style"), sanitized);

        HtmlPage page = jenkinsRule.createWebClient().goTo("login");
        page.getElementsByTagName("script")
                .forEach(script -> assertFalse(script.getTextContent().contains("LT_XSS"), script.getTextContent()));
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
