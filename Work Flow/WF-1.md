# Bullion Automation E2E Workflow

## Workflow (Lite) - 1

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
