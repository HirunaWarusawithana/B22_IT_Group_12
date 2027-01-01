package com.qa_training_app.pages;

/** One row of the Sales list. The ID is not visible on the page, but it tells two equal sales apart. */
public record SaleRow(String id, String plant, String quantity, String total, String customer) {

    @Override
    public String toString() {
        return plant + " x " + quantity + ", total " + total + ", customer " + customer;
    }
}
