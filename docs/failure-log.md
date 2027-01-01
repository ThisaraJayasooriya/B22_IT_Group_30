# Failure log

Use one row per failure. Reproduce the problem and compare it to SRS v2.2 before opening a defect.
Remove credentials, tokens and personal information from evidence.

| Date | Owner | Test ID | Expected | Observed | Cause (app/test/data/environment/unknown) | Bug ID | Status or PR |
|---|---|---|---|---|---|---|---|
| 2027-01-01 | Anjalee | M03-API-016 | Leap days accepted in soldFrom and soldTo with HTTP 200 | HTTP 500 "Unexpected server error" for all 5 leap-day ranges | app | BUG-M3-001 | Open |
| 2027-01-01 | Anjalee | M03-UI-016 | Filtering by 2024-02-29 shows "No sales found" | Red alert "Unexpected server error" | app | BUG-M3-001 | Open |
| 2027-01-01 | Anjalee | M03-UI-017 | Purchase date in Sri Lanka time | Purchase date shown 5 hours 30 minutes early | app | BUG-M3-002 | Open |
| 2027-01-01 | Anjalee | M03-API-013 | Client receives only own purchases | Another client's purchase is included | app | BUG-M5-002 | Open |
| 2027-01-01 | Anjalee | M03-UI-012 | Client sees only own purchases | Another client's purchase is displayed | app | BUG-M5-002 | Open |
| 2027-01-01 | Anjalee | M03-UI-013 | New client sees the empty purchase message | Another client's purchase is displayed | app | BUG-M5-002 | Open |
| 2027-01-01 | Anjalee | M03-API-015 | Stock returns to 15 after the sale is deleted | Stock is 18 because the purchase never reduced it | app | BUG-M6-001 | Open |
| 2027-01-01 | Anjalee | M03-UI-015 | Stock returns to 3 after the sale is deleted | Stock is 4 because the purchase never reduced it | app | BUG-M6-001 | Open |
