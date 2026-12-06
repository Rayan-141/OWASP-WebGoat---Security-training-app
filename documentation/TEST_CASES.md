# Selenium test cases

The Selenium suite currently targets unauthenticated pages so it can run repeatedly without creating accounts or accepting WebGoat's registration terms. Test data uses a clearly invalid username and password, never a real account.

| ID | Scenario | Steps | Expected result |
|---|---|---|---|
| TC01 | App entry redirects to login | Open `/WebGoat/` | Login form appears and URL is the login route |
| TC02 | Login controls display | Open login page | Username, password and Sign in controls are visible; title identifies login |
| TC03 | Blank login is rejected | Submit the empty login form | Browser remains unauthenticated on the login route |
| TC04 | Invalid login is rejected | Submit a synthetic invalid username/password | Login form remains available; training area is not entered |
| TC05 | Registration page displays form and terms | Follow the registration link | Username, password and confirmation fields and terms are visible; consent stays unchecked |
| TC06 | Anonymous access is restricted | Navigate directly to `/WebGoat/start.mvc` | User is redirected to login |

## Cypress case

| ID | Scenario | Expected result |
|---|---|---|
| CY01 | Login interface | Login title, both fields, Sign in button and registration link are visible |

## JMeter cases

| ID | Scenario | Load shape |
|---|---|---|
| JT01 | Baseline load | 5 threads, 5-second ramp-up, 20 requests each |
| JT02 | Moderate load | 20 threads, 20-second ramp-up, 10 requests each |
| JT03 | Higher local load | 50 threads, 30-second ramp-up, 10 requests each |
