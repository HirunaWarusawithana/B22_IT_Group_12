package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import com.qa_training_app.utils.Buttons;
import com.qa_training_app.utils.Colours;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The Plant Catalog page. */
public class PlantCatalogPage {

    private static final String PATH = "/client/plants";
    private static final Pattern PRICE = Pattern.compile("(?m)^\\s*([\\d,]+\\.\\d{2})\\s*$"); // like 28.50

    private final Page page;

    public PlantCatalogPage(Page page) {
        this.page = page;
    }

    /** Opens the page and waits until the plants are shown. */
    public void open() {
        page.navigate(PATH);
        allCards().first().waitFor();
    }

    /** Uses the search box, so it doesn't matter which page the plant is on. */
    public void search(String plantName) {
        page.getByPlaceholder("Plant name").fill(plantName);
        doAndWaitForResults(() -> page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Search")).click());
    }

    /** The SRS says the filter applies immediately, so Search is not clicked. */
    public void filterByCategory(String category) {
        doAndWaitForResults(() -> categoryFilter().selectOption(new SelectOption().setLabel(category)));
    }

    /** The SRS says the sorting applies immediately, so Search is not clicked. */
    public void sortBy(String option) {
        doAndWaitForResults(() -> sortList().selectOption(new SelectOption().setLabel(option)));
    }

    /** True if the filter lists the main category, followed by its sub-category. */
    public boolean categoryFilterLists(String mainCategory, String subCategory) {
        String names = (String) categoryFilter().evaluate(
                "e => [...e.querySelectorAll('optgroup, option')].map(o => o.label).join('|')");
        return names.contains(mainCategory) && names.indexOf(subCategory) > names.indexOf(mainCategory);
    }

    public boolean showsMessage(String text) {
        try {
            page.getByText(text).first().waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    /** The names on the current page. The name is the first line of each card. */
    public List<String> getPlantNames() {
        List<String> names = new ArrayList<>();
        for (String cardText : allCards().allInnerTexts()) {
            names.add(cardText.strip().lines().findFirst().orElse("").strip());
        }
        return names;
    }

    /** The prices on every page, in the order they are shown. */
    public List<BigDecimal> getAllPrices() {
        List<BigDecimal> prices = new ArrayList<>(getPricesOnThisPage());
        int number = 2;
        while (pageLink(number).count() > 0) {
            int firstPlant = prices.size() + 1; // page 2 should start at plant 13
            pageLink(number).first().click();
            page.getByText(Pattern.compile("Showing\\s+" + firstPlant + "\\D")).first().waitFor();
            prices.addAll(getPricesOnThisPage());
            number++;
        }
        return prices;
    }

    /** Waits for the plant. Returns false if it is not on the page. */
    public boolean showsPlant(String plantName) {
        try {
            card(plantName).waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    /** True if the plant has a badge with exactly this text. */
    public boolean showsBadge(String plantName, String badgeText) {
        return badge(plantName, badgeText).count() == 1;
    }

    public String getBadgeColour(String plantName, String badgeText) {
        return Colours.nameOf(badge(plantName, badgeText));
    }

    /** Returns "enabled" or "disabled". */
    public String getBuyButtonState(String plantName) {
        return Buttons.stateOf(buyButton(plantName));
    }

    /** Clicks the plant's name, which opens its details page. */
    public void openDetails(String plantName) {
        card(plantName).getByText(plantName, new Locator.GetByTextOptions().setExact(true)).click();
    }

    private List<BigDecimal> getPricesOnThisPage() {
        List<BigDecimal> prices = new ArrayList<>();
        for (String cardText : allCards().allInnerTexts()) {
            Matcher matcher = PRICE.matcher(cardText);
            if (matcher.find()) {
                prices.add(new BigDecimal(matcher.group(1).replace(",", "")));
            }
        }
        return prices;
    }

    /** Does something that changes the list, then waits until the new plants are shown. */
    private void doAndWaitForResults(Runnable action) {
        List<String> before = allCards().allInnerTexts();
        action.run();
        page.waitForCondition(() -> {
            List<String> now = allCards().allInnerTexts();
            boolean finished = !now.isEmpty() || page.getByText("No plants found").isVisible();
            return finished && !now.equals(before);
        });
    }

    private Locator categoryFilter() {
        return page.locator("select").filter(new Locator.FilterOptions().setHasText("All categories"));
    }

    private Locator sortList() {
        return page.locator("select").filter(new Locator.FilterOptions().setHasText("Name (A to Z)"));
    }

    private Locator pageLink(int number) {
        return page.locator("a, button").filter(new Locator.FilterOptions()
                .setHasText(Pattern.compile("^\\s*" + number + "\\s*$")));
    }

    /** Every plant card on the current page. */
    private Locator allCards() {
        return page.locator(".card").filter(new Locator.FilterOptions().setHas(
                page.locator("button, a").filter(new Locator.FilterOptions().setHasText(Buttons.BUY))));
    }

    /** The smallest box on the page that holds both the plant's name and a Buy button. */
    private Locator card(String plantName) {
        Locator anyBuyButton = page.locator("button, a")
                .filter(new Locator.FilterOptions().setHasText(Buttons.BUY));
        return page.locator("div, article, li, tr")
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .filter(new Locator.FilterOptions().setHas(anyBuyButton))
                .last();
    }

    private Locator badge(String plantName, String badgeText) {
        return card(plantName).getByText(badgeText, new Locator.GetByTextOptions().setExact(true));
    }

    private Locator buyButton(String plantName) {
        return card(plantName).locator("button, a")
                .filter(new Locator.FilterOptions().setHasText(Buttons.BUY));
    }
}
