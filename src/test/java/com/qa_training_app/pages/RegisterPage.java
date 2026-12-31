package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;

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
        registerButton.waitFor();
    }

    public boolean showsAllFields() {
        return fullName.isVisible() && email.isVisible() && username.isVisible()
                && password.isVisible() && confirmPassword.isVisible();
    }

    public boolean masksBothPasswords() {
        return "password".equals(password.getAttribute("type"))
                && "password".equals(confirmPassword.getAttribute("type"));
    }

    public void fillForm(String name, String mail, String user, String pass, String confirm) {
        fullName.fill(name);
        email.fill(mail);
        username.fill(user);
        password.fill(pass);
        confirmPassword.fill(confirm);
    }

    /** Replaces the value of one field, such as "Email". */
    public void fillField(String fieldName, String value) {
        field(fieldName).fill(value);
    }

    public void submit() {
        registerButton.click();
    }

    /** Waits for an error message. Returns false if it never appears. */
    public boolean showsError(String text) {
        try {
            error(text).waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    /** True if the error is directly under the given field (within 100 pixels). */
    public boolean errorIsBelow(String text, String fieldName) {
        BoundingBox fieldBox = field(fieldName).boundingBox();
        BoundingBox errorBox = error(text).boundingBox();
        double gap = errorBox.y - (fieldBox.y + fieldBox.height);
        return gap > -1 && gap < 100;
    }

    /** True if the error text is mostly red. */
    public boolean errorIsRed(String text) {
        String color = (String) error(text).evaluate("e => getComputedStyle(e).color"); // like rgb(220, 53, 69)
        String[] rgb = color.replaceAll("[^0-9,]", "").split(",");
        int red = Integer.parseInt(rgb[0]);
        int green = Integer.parseInt(rgb[1]);
        int blue = Integer.parseInt(rgb[2]);
        return red > 150 && red > 2 * green && red > 2 * blue;
    }

    private Locator error(String text) {
        return page.getByText(text).first();
    }

    /** Turns a field name from the feature file into the box on the page. */
    private Locator field(String name) {
        return switch (name) {
            case "Full Name" -> fullName;
            case "Email" -> email;
            case "Username" -> username;
            case "Password" -> password;
            case "Confirm Password" -> confirmPassword;
            default -> throw new IllegalArgumentException("Unknown field: " + name);
        };
    }
}
