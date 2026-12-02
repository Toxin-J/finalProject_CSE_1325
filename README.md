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

Design Changes:
1) Dynamic Collections Instead of Fixed Arrays (CarInfoManager)
	- Originally Proposed: CarInfoManager stored cars: Car[], customers: Customer[], and transactions: PaymentInfo[] as fixed-size arrays, and filterCars(...) returned Car[].
	- Implemented Instead: Replaced fixed arrays with ArrayList<Car>, ArrayList<Customer>, and ArrayList<PaymentInfo>, added defensive-copy getters (getCars(), getCustomers(), getTransactions()), and updated 
        filterCar(...) to return ArrayList<Car>.
	- Why Necessary: Fixed-size arrays cannot grow or shrink dynamically as vehicles, customers, and transactions are added or removed at runtime.
	- Impact: Eliminated manual array resizing, prevented ArrayIndexOutOfBoundsException issues, and gave MainGUI safe read access to current lists.
	
2) Package Organization, Encapsulation, and Swing Table Model (ui, car, customer, payments)
    - Originally Proposed: Classes were shown without explicit packages, MainGUI exposed public cm: CarInfoManager, and no JFrame inheritance or table model class was included.
	- Implemented Instead: Organized the codebase into four packages (ui, car, customer, payments) under module finalcse (requires java.desktop). MainGUI extends JFrame, encapsulates private final
        CarInfoManager cm via MainGUI(CarInfoManager cm), and includes a private static nested class CarTableModel extending AbstractTableModel.
	- Why Necessary: Java Swing requires a JFrame window and an AbstractTableModel to populate and sort JTable rows cleanly, and proper OOP encapsulation requires keeping cm private.
	- Impact: Improved modularity, separation of concerns between GUI and domain logic, and clean table sorting/refreshing.
    
3) Corrected Make Enum, Expanded Type Enum, and Revised filterCar Parameters
    - Originally Proposed: The Part 1 Make enum accidentally listed body styles (SEDAN, SUV, TRUCK, COUPE, VAN) identical to Type, and filterCars included a model: Model parameter even though Car had no Model
    attribute.
	- Implemented Instead: Populated Make with 39 vehicle manufacturers (TOYOTA through BUGATTI), expanded Type to 12 body styles (SEDAN through SPORTS), and implemented two filterCar overloads in CarInfoManager using Make, Type, VehicleStatus, price, year, and an added aMaxMileage parameter (removing Model).
	- Why Necessary: Model was never part of Car, Make needed actual car brands, and the GUI's mileage slider required a maximum-mileage filter.
	- Impact: Aligned filtering with Car's actual attributes and enabled live multi-criteria filtering (including mileage) in the GUI.
    
4) Unified Transaction & Payment Design (PurchaseType, PaymentInfo, CarInfoManager)
    - Originally Proposed: PaymentType enum; PaymentInfo without customer or car fields; Customer.getAssignedCars(): Car[]; and separate CarInfoManager methods (assignCarToCustomer, updatePaymentInformation, calculateMonthlyPayment, printTranscript(customer)).
	- Implemented Instead: Renamed PaymentType to PurchaseType (SALE, RENTAL, LEASE). PaymentInfo now stores private final Customer customer and private final Car car along with validateTerms(...), estimateMonthlyAmount(...), updatePayment(...), and getTranscript(). CarInfoManager uses recordTransaction(aCar, aCustomer, aType, aAmount, aTermMonths, aDueDate) to create the PaymentInfo record and update the car's VehicleStatus, while delegating updatePayment, estimateMonthlyPayment, and generateTranscript(aPayment) to PaymentInfo. Customer.getAssignedCars() was removed.
	- Why Necessary: Selling, renting, or leasing a vehicle is a single transaction linking a Car, Customer, PurchaseType, and payment terms, and storing Car references inside PaymentInfo avoids duplicating ownership lists in Customer.
	- Impact: Keeps transaction history intact even if a vehicle is later removed from the fleet, and centralizes payment validation (MIN_DUE_DATE = 1, MAX_DUE_DATE = 28) and monthly payment calculation.
    
5) Car Validation and In-Place Updates
    - Originally Proposed: Car listed updateDetails(), isAvailable(), markSold(), markRented(), and markLeased().
    - Implemented Instead: Car implements a validating 6-parameter constructor, getters, and validating setters (setMake, setType, setYear with MIN_YEAR = 1900 and MAX_YEAR = 2100, setPrice, setMileage, setStatus), plus getDetails(). CarInfoManager.updateCar(oldCar, newCar) copies validated fields into oldCar, and recordTransaction updates status via setStatus(...).
    - Why Necessary: Validating setters enforce data integrity both when creating and editing a car, and updating oldCar in place keeps existing PaymentInfo references synchronized.
	- Impact: Prevented invalid inputs (negative price/mileage, out-of-range years) and eliminated stale vehicle data in transaction transcripts.
    
6) Customer Management Enhancements (Customer, CarInfoManager)
    - Originally Proposed: addCustomer(customer): void, updateCustomer(customer): boolean, and parameterless Customer.updateContactInfo(): void.
	- Implemented Instead: addCustomer(Customer): boolean (returns false on duplicate phone numbers), added removeCustomer(Customer): boolean (FR-11), omitted updateCustomer from CarInfoManager, and implemented Customer.updateContactInfo(String phoneNumber, String email) with 10-digit phone (PHONE_DIGITS = 10) and email format validation.
	- Why Necessary: Duplicate-phone prevention, strict contact validation, and customer removal were needed for reliable customer management in the UI.
	- Impact: Prevented duplicate customer entries and ensured valid contact information.
    
7) Consolidated GUI Forms and Dialogs (MainGUI)
    - Originally Proposed: Separate open/submit methods in MainGUI (showDashboard, openAddCarForm, submitNewCar, openEditCarForm, submitCarUpdate, selectCustomer, openPaymentForm, printCustomerTranscript).
	- Implemented Instead: Consolidated add/edit into a reusable showCarForm(String title, Car existing) helper and organized customer and transaction workflows into modal JDialog windows (openCustomerWindow(), showCustomerForm(...), recordTransaction(...), openTransactionsWindow(), editPaymentTerms(...), estimateMonthlyPayment(...)).
	- Why Necessary: Sharing one car form helper and using modal Swing dialogs avoided duplicated form code and matched Swing's event-driven model.
	- Impact: Reduced UI code duplication while supporting all 11 functional requirements (FR-1 through FR-11) cleanly from the main window.


Contributions:
- Jaiden R: Brainstorming/QA
- Nathan A: QA/Bug Fixes
- Jeffrey: Backend, frontend capabilities.
- Brandon M: UML Design
