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

/** Page object for the Plant Catalog page ({@code /client/plants}). */
public class PlantCatalogPage {

    private static final String PATH = "/client/plants";
    private static final Pattern PRICE = Pattern.compile("(?m)^\\s*([\\d,]+\\.\\d{2})\\s*$");

    private final Page page;

    public PlantCatalogPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate(PATH);
        allCards().first().waitFor();
    }

    public void search(String plantName) {
        page.getByPlaceholder("Plant name").fill(plantName);
        doAndWaitForResults(() -> page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Search")).click());
    }

    /** Applies immediately, without the Search button (SRS 7.3). */
    public void filterByCategory(String category) {
        doAndWaitForResults(() -> categoryFilter().selectOption(new SelectOption().setLabel(category)));
    }

    /** Applies immediately, without the Search button (SRS 7.3). */
    public void sortBy(String option) {
        doAndWaitForResults(() -> sortList().selectOption(new SelectOption().setLabel(option)));
    }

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

    /** Reads the current page only. The name is the first line of each card. */
    public List<String> getPlantNames() {
        List<String> names = new ArrayList<>();
        for (String cardText : allCards().allInnerTexts()) {
            names.add(cardText.strip().lines().findFirst().orElse("").strip());
        }
        return names;
    }

    /** Reads the prices from every page, in display order. */
    public List<BigDecimal> getAllPrices() {
        List<BigDecimal> prices = new ArrayList<>(getPricesOnThisPage());
        int number = 2;
        while (pageLink(number).count() > 0) {
            int firstPlant = prices.size() + 1;
            pageLink(number).first().click();
            page.getByText(Pattern.compile("Showing\\s+" + firstPlant + "\\D")).first().waitFor();
            prices.addAll(getPricesOnThisPage());
            number++;
        }
        return prices;
    }

    public boolean showsPlant(String plantName) {
        try {
            card(plantName).waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    public boolean showsBadge(String plantName, String badgeText) {
        return badge(plantName, badgeText).count() == 1;
    }

    public String getBadgeColour(String plantName, String badgeText) {
        return Colours.nameOf(badge(plantName, badgeText));
    }

    public String getBuyButtonState(String plantName) {
        return Buttons.stateOf(buyButton(plantName));
    }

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

    /** Waits until the list differs from its previous content, because results load asynchronously. */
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

    private Locator allCards() {
        return page.locator(".card").filter(new Locator.FilterOptions().setHas(
                page.locator("button, a").filter(new Locator.FilterOptions().setHasText(Buttons.BUY))));
    }

    /** The innermost element that contains both the plant name and a Buy button. */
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
