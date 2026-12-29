package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

/** The "Create an account" page. */
public class RegisterPage {

    private static final String PATH = "/client/register";

    private final Page page;
    private final Locator fullName;
    private final Locator email;
    private final Locator username;
    private final Locator password;
    private final Locator confirmPassword;
    private final Locator registerButton;

    public RegisterPage(Page page) {
        this.page = page;
        fullName = page.getByLabel("Full Name");
        email = page.getByLabel("Email");
        username = page.getByLabel("Username");
        password = page.getByLabel(Pattern.compile("^\\s*Password")); // not "Confirm Password"
        confirmPassword = page.getByLabel("Confirm Password");
        registerButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Register").setExact(true));
    }

    public void open() {
        page.navigate(PATH);
    }

    public boolean showsAllFields() {
        return fullName.isVisible() && email.isVisible() && username.isVisible()
                && password.isVisible() && confirmPassword.isVisible();
    }

    public boolean masksBothPasswords() {
        return "password".equals(password.getAttribute("type"))
                && "password".equals(confirmPassword.getAttribute("type"));
    }

    public void register(String name, String mail, String user, String pass, String confirm) {
        fullName.fill(name);
        email.fill(mail);
        username.fill(user);
        password.fill(pass);
        confirmPassword.fill(confirm);
        registerButton.click();
    }
}
