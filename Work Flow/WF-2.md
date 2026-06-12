# Bullion Automation E2E Workflow

## Workflow (Trade) - 2

1. **Admin Login**: Open the Admin URL using the admin credentials from the Login sheet.
2. **R-Panel Commodity Type**: Create an R-Panel Commodity Type using the data from the RPanel Commodity sheet.
   - If created successfully → Pass, otherwise → Fail.
3. **R-Panel Verification (Commodity Display)**: Open the R-Panel and verify that the created commodity type is displayed.
   - If displayed → Pass, otherwise → Fail.
4. **R-Panel Settings**: Navigate to Settings → R-Panel Settings and enter the data from the RPanelSet sheet.
5. **R-Panel Verification (Logic & Rounding)**: Open the R-Panel and verify:
   - **Quantity Logic**:
     - If qty = 1 → Sell rate should be 5 digits (no decimal)
     - If qty = 10 → Sell rate should be 6 digits (no decimal)
   - **Rounding Logic**:
     - If round value = X (e.g., 25), then the last two digits of the sell rate should be multiples of X
   - If all conditions are met → Pass, otherwise → Fail.
6. **Commodity Master**: Create a Commodity in the Commodity Master using data from the CommodityMaster sheet.
7. **Commodity Group**: Enable Buy/Sell checkboxes in the Commodity Group as per the CommodityGrp sheet and save.
8. **Premium Group**: Open Premium Group (if available in Admin Master Settings) and enable Buy/Sell for the commodity as per the Premium sheet.
9. **User Portal (Live Rate Verification)**: Open the User URL and verify that the enabled commodity is visible on the Live Rate page.
   - Verify the following in the Live Rate:
     - If decimal = 2 → Rate should display 2 decimal places
     - If weight = 2 → Rate should be calculated as (Buy/Sell Rate × 2)
     - The R-Panel Commodity Type selected in Commodity Master should fetch the correct rate in the Live Rate page
   - If all validations pass → Pass, otherwise → Fail
10. **Trader Creation**: Create a Trader in the Trader module using data from the Trader sheet.
11. **Account Activation**: Activate the trader account using data from the Account Activation sheet.
12. **Trader Login Verification**: Verify that the activated trader can successfully log in to the User Site using the created credentials.
    - If login is successful → Pass, otherwise → Fail
13. **Customer Group Configuration**: Navigate to Customer Group in the Admin Site.
    - Enable the checkbox for the created commodities.
    - Click Save to apply the changes.
14. **Trade Placement**: After the user logs in, use the data from the Trade sheet to select the rate of the respective commodity from the rate table. The trade should be placed using both Market and Limit order types:
    - **Market Order**: Fill the Qty (Quantity) field in the trade terminal with the required value.
    - **Limit Order**: Fill the Order Price field based on the following logic:
      - **For a Buy Order**:
        - Increase the current displayed price by 500, if the value has more than 5 digits.
        - Increase the current displayed price by 100, if the value has 5 or fewer digits.
      - **For a Sell Order**:
        - Decrease the current displayed price by 500, if the value has more than 5 digits.
        - Decrease the current displayed price by 100, if the value has 5 or fewer digits.
    - Ensure that the order is placed successfully based on the selected order type.
15. **Admin Confirmation (Booking Request & Limit Order)**: After placing the orders, reopen the Admin Site. *(Note: All following sections are located under **Transaction → Booking**).*
    - **Booking Request (Market Order)**: Navigate to `Transaction → Booking → Booking Request`.
      - Verify that the Market Order record is displayed.
      - Confirm the order using its corresponding Book Number.
    - **Limit Order**: Navigate to `Transaction → Booking → Limit Order`.
      - Verify that the Limit Order record is displayed.
      - Confirm the order using its corresponding Book Number.
16. **Pending Delivery Verification**:
    - Navigate to `Transaction → Booking → Pending Delivery`.
    - Verify that the confirmed orders are displayed in the Pending Delivery section using the same Book Numbers.
17. **Delivery Report Verification**:
    - Navigate to the Delivery Report section.
    - Check the Order Status using the corresponding Booking Number.
    - Record (print) the Delivery Status in the sheet.
