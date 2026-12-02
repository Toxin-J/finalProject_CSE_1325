# finalProject_CSE_1325
Our final project for CSE-1325, Object Oriented Programming. 

This is a java application meant to document and keep track of vehicles within a car dealership. Cars and customer data can be updated and added, cars are leased/sold/rented, and  visuals are presented to show the status of all available vehicles.

Our testing checklist involves:
- adding vehicles
- adding customers
- editing customer details
    - adding invalid inputs for phone number and emails
- adding customers with duplicate details
- leasing, renting and selling vehicles
- filtering vehicles by mileage
- renting/leading/selling a car that is already sold
- adding prices while leasing vehicles

Testing Results:
- adding vehicles works
- adding customers works
- if name is blank, error
- if number is short or blank, error
- email is saved correctly
- adding customers with duplicate details is fine, no case for it but it doesn't create an issue.
- leasing, renting, and selling vehicles works
- filtering works
- renting, leasing, or selling a car that is already taken triggers an error
- changing prices works on vehicles

Contributions:
- Jaiden R: Brainstorming/QA
- Nathan A: QA/Bug Fixes
- Jeffrey: Backend, frontend capabilities.