package io.jenkins.plugins.logintheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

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
    void testConfigure(JenkinsRule jenkinsRule) throws Exception {
        LoginTheme plugin = new LoginTheme();

        StaplerRequest2 staplerRequest = mock(StaplerRequest2.class);

        JSONObject jsonObject = new JSONObject();

        boolean result = plugin.configure(staplerRequest, jsonObject);
        verify(staplerRequest).bindJSON(eq(plugin), eq(jsonObject));
        assertTrue(result);
    }
}
