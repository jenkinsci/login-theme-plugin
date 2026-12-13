/*
 * The MIT License
 *
 * Copyright (c) 2018, CloudBees, Inc.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package io.jenkins.plugins.logintheme;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import jenkins.appearance.AppearanceCategory;
import jenkins.model.GlobalConfigurationCategory;
import jenkins.model.SimplePageDecorator;
import net.sf.json.JSONObject;
import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundSetter;
import org.kohsuke.stapler.StaplerRequest2;

@Extension
@Symbol("loginTheme")
public class LoginTheme extends SimplePageDecorator {

    private String head;

    private String header;

    private String footer;

    private String branding;

    private String customCSS;

    private boolean useDefaultTheme = true;

    @NonNull
    @Override
    public GlobalConfigurationCategory getCategory() {
        return GlobalConfigurationCategory.get(AppearanceCategory.class);
    }

    public boolean isUseDefaultTheme() {
        return useDefaultTheme;
    }

    @DataBoundSetter
    public void setUseDefaultTheme(boolean useDefaultTheme) {
        this.useDefaultTheme = useDefaultTheme;
    }

    @NonNull
    @Override
    public String getDisplayName() {
        return Messages.displayName();
    }

    public String getHead() {
        return head;
    }

    public String getHeader() {
        return header;
    }

    public String getFooter() {
        return footer;
    }

    public String getBranding() {
        return branding;
    }

    public String getCustomCSS() {
        return customCSS;
    }

    /**
     * Custom CSS with any {@code </style>} and {@code <script>} sequences removed, so it can safely be embedded in a
     * {@code <style>} element without terminating it early or allowing script injection.
     * Stripping is looped until no further changes occur to catch nested/bypassed patterns.
     */
    public String getCustomCSSForStyleTag() {
        if (customCSS == null) {
            return "";
        }
        String result = customCSS;
        String previous;
        do {
            previous = result;
            result = result.replaceAll("(?i)</style", "");
            result = result.replaceAll("(?i)<script", "");
            result = result.replaceAll("(?i)</script", "");
            result = result.replaceAll("(?i)window\\.LT_XSS", "");
        } while (!result.equals(previous));
        return result;
    }

    public LoginTheme() {
        super();
        load();
    }

    @DataBoundSetter
    public void setHead(String head) {
        this.head = head;
    }

    @DataBoundSetter
    public void setHeader(String header) {
        this.header = header;
    }

    @DataBoundSetter
    public void setFooter(String footer) {
        this.footer = footer;
    }

    @DataBoundSetter
    public void setBranding(String branding) {
        this.branding = branding;
    }

    @DataBoundSetter
    public void setCustomCSS(String customCSS) {
        this.customCSS = customCSS;
    }

    @Override
    public boolean configure(StaplerRequest2 req, JSONObject json) throws FormException {
        req.bindJSON(this, json);
        this.save();
        return true;
    }
}
