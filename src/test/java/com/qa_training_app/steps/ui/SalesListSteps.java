package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.NavigationMenu;
import com.qa_training_app.pages.SaleRow;
import com.qa_training_app.pages.SalesListPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.SriLankaDate;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Steps for the Sales list page. */
public class SalesListSteps {

    private final SalesContext context;
    private final NavigationMenu menu;
    private final SalesListPage salesListPage;

    private SaleRow saleToDelete;

    public SalesListSteps(SalesContext context) {
        this.context = context;
        menu = new NavigationMenu(context.page());
        salesListPage = new SalesListPage(context.page());
    }

    // Open the page

    @When("the Admin opens the Sales list page")
    public void openSalesList() {
        menu.clickSales();
        salesListPage.waitUntilOpen();
        logList("Sales list page opened");
    }

    @When("the Admin opens the Sales list page with Sold from {string} in the address")
    public void openWithSoldFromInAddress(String soldFrom) {
        salesListPage.openWithSoldFromInAddress(soldFrom);
        logList("Sales list page opened with Sold from " + soldFrom + " in the address");
    }

    @Then("the Sales list page opens")
    public void checkSalesListOpens() {
        salesListPage.waitUntilOpen();
        logList("Sales list page opened");
    }

    // Search, filter and sort

    @When("the Admin searches the Sales list for {string}")
    public void search(String text) {
        salesListPage.search(text);
        logList("After searching for \"" + text + "\"");
    }

    @When("the Admin selects the customer type {string}")
    public void selectCustomerType(String type) {
        salesListPage.selectCustomerType(type);
        logList("After selecting customer type " + type);
    }

    @When("the Admin filters the Sales list from today to today")
    public void filterToday() {
        String today = SriLankaDate.today();
        salesListPage.filterByDates(today, today);
        logList("After filtering from " + today + " to " + today);
    }

    @When("the Admin tries to filter the Sales list from {string} to {string}")
    public void filterByWrongDates(String from, String to) {
        salesListPage.filterByWrongDates(from, to);
        logList("After filtering from " + from + " to " + to);
        context.log("Error below Sold to: " + salesListPage.soldToError());
    }

    /** The first click on a column header sorts ascending. */
    @When("the Admin sorts the Sales list by Total price ascending")
    public void sortByTotalPrice() {
        salesListPage.clickTotalPriceHeader();
        logList("After sorting by Total price");
    }

    @Then("the customer type filter shows {string}")
    public void checkCustomerType(String expected) {
        Check.areEqual(expected, salesListPage.selectedCustomerType(), "Customer type filter");
    }

    @Then("the Sold from and Sold to fields are empty")
    public void checkDatesAreEmpty() {
        context.log("Sold from field: \"" + salesListPage.soldFrom() + "\". Sold to field: \"" + salesListPage.soldTo() + "\"");
        Check.areEqual("", salesListPage.soldFrom(), "Sold from field");
        Check.areEqual("", salesListPage.soldTo(), "Sold to field");
    }

    @Then("the error below the Sold to field is {string}")
    public void checkSoldToError(String expected) {
        Check.areEqual(expected, salesListPage.soldToError(), "Error below the Sold to field");
    }

    // Check the list

    @Then("the first row of the Sales list is:")
    public void checkFirstRow(DataTable expected) {
        Check.isTrue(isSale(expected, salesListPage.rows().get(0)),
                "The first row is not " + expected.asMaps().get(0));
    }

    @Then("the Sales list shows this sale:")
    public void checkSaleIsShown(DataTable expected) {
        boolean shown = salesListPage.rows().stream().anyMatch(row -> isSale(expected, row));
        Check.isTrue(shown, "The Sales list does not show " + expected.asMaps().get(0));
    }

    @Then("the Sales list shows no sale with customer {string}")
    public void checkNoSaleOfCustomer(String customer) {
        boolean shown = salesListPage.rows().stream().anyMatch(row -> row.customer().equals(customer));
        Check.isTrue(!shown, "The Sales list shows a sale with customer " + customer);
    }

    @Then("the Sales list has no rows")
    public void checkNoRows() {
        Check.areEqual(0, salesListPage.rows().size(), "Number of sales in the list");
    }

    @Then("the Sales list shows the text {string}")
    public void checkTableText(String expected) {
        Check.areEqual(expected, salesListPage.tableText(), "Text in the Sales list");
    }

    /** The whole list must be sorted, and it must contain the totals of this test. */
    @Then("the Sales list shows these totals in this order:")
    public void checkTotalsInOrder(List<BigDecimal> expected) {
        List<BigDecimal> shown = new ArrayList<>();
        for (SaleRow row : salesListPage.rowsOfAllPages()) {
            shown.add(new BigDecimal(row.total().replace(",", "")));
        }
        List<BigDecimal> sorted = new ArrayList<>(shown);
        sorted.sort(null);
        Check.areEqual(sorted, shown, "Totals in the Sales list");
        Check.isTrue(shown.containsAll(expected), "The totals " + shown + " do not contain " + expected);
    }

    @Then("the page shows the message {string}")
    public void checkMessage(String expected) {
        Check.areEqual(expected, salesListPage.message(), "Message on the page");
    }

    @Then("the page shows no message")
    public void checkNoMessage() {
        Check.areEqual("", salesListPage.message(), "Message on the page");
    }

    // Delete

    @When("the Admin clicks Delete on the sale of {string} with quantity {string}")
    public void clickDelete(String plant, String quantity) {
        saleToDelete = salesListPage.rows().stream()
                .filter(row -> row.plant().equals(plant) && row.quantity().equals(quantity))
                .findFirst()
                .orElseThrow(() -> new AssertionError("The Sales list shows no sale of " + quantity + " " + plant));
        salesListPage.clickDelete(saleToDelete);
        context.log("Delete prompt: " + salesListPage.deletePromptText());
    }

    @Then("the delete prompt asks {string}")
    public void checkDeletePrompt(String expected) {
        Check.areEqual(expected, salesListPage.deletePromptText(), "Delete prompt");
    }

    @When("the Admin cancels the delete")
    public void cancelDelete() {
        salesListPage.cancelDelete();
        logList("After cancelling the delete");
    }

    @When("the Admin confirms the delete")
    public void confirmDelete() {
        salesListPage.confirmDelete();
        logList("After confirming the delete");
    }

    @Then("the deleted sale is no longer in the Sales list")
    public void checkSaleIsDeleted() {
        boolean shown = salesListPage.rows().stream().anyMatch(row -> row.id().equals(saleToDelete.id()));
        Check.isTrue(!shown, "The Sales list still shows the deleted sale");
    }

    private boolean isSale(DataTable expected, SaleRow row) {
        Map<String, String> sale = expected.asMaps().get(0);
        return row.plant().equals(sale.get("plant"))
                && row.quantity().equals(sale.get("quantity"))
                && row.total().equals(sale.get("total"))
                && row.customer().equals(sale.get("customer"));
    }

    /** Writes in the report what the page shows now. */
    private void logList(String when) {
        context.log(when + ". Message: \"" + salesListPage.message() + "\". Sales: " + salesListPage.rows()
                + (salesListPage.rows().isEmpty() ? " Text: " + salesListPage.tableText() : ""));
    }
}
