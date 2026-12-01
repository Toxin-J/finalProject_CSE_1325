package car;

import java.util.ArrayList;

import customer.Customer;
import customer.PurchaseType;
import payments.PaymentInfo;

public class CarInfoManager {
	// GUI fix: the lists were never created, so addCar/addCustomer threw a NullPointerException
	private final ArrayList<Car> cars = new ArrayList<>();
	private final ArrayList<Customer> customers = new ArrayList<>();
	private final ArrayList<PaymentInfo> transactions = new ArrayList<>();
	
	// cars section
	public void addCar(Car aCar) {
		if (aCar != null) {
			cars.add(aCar);
		}
	}
	
	// FR-2: past transactions keep car reference so history stays intact
	public void removeCar(Car aCar) {
		cars.remove(aCar);
	}
	
	// FR-5: new car values are placed into oldCar. Past transactions are not affected,
	// because each PaymentInfo keeps its own copy of the car as it was when the deal was made.
	public boolean updateCar(Car oldCar, Car newCar) {
		if (newCar == null || !cars.contains(oldCar)) {
			return false;
		}
		// Status can only change from AVAILABLE to SOLD, RENTED, or LEASED through a transaction.
		if (oldCar.getStatus() == VehicleStatus.SOLD) {
			throw new IllegalArgumentException("Sold cars can't be edited.");
		}
		// Check if the car is currently rented or leased; if so,
		// it can only be returned to AVAILABLE status, not sold or rented/leased again.
		if (!isAllowedStatusChange(oldCar.getStatus(), newCar.getStatus())) {
			throw new IllegalArgumentException("Status can't be changed from " + oldCar.getStatus()
					+ " to " + newCar.getStatus()
					+ ". Cars are only sold, rented"
					+ " or leased through a transaction.");
		}
		oldCar.setMake(newCar.getMake());
		oldCar.setType(newCar.getType());
		oldCar.setYear(newCar.getYear());
		oldCar.setPrice(newCar.getPrice());
		oldCar.setMileage(newCar.getMileage());
		oldCar.setStatus(newCar.getStatus());
		return true;
	}
	
	// Only rented and leased cars can go back to AVAILABLE; all other changes need a transaction
	public static boolean isAllowedStatusChange(VehicleStatus from, VehicleStatus to) {
		if (from == to) {
			return true;
		}
		return (from == VehicleStatus.RENTED || from == VehicleStatus.LEASED)
				&& to == VehicleStatus.AVAILABLE;
	}
	
	// FR-4
	public String viewCarInfo(Car aCar) {
		if (aCar == null) {
			throw new IllegalArgumentException("Select a car first.");
		}
		return aCar.getDetails();
	}

	// FR-6
	public ArrayList<Car> filterCar(Make aMake, Type aType, VehicleStatus aStatus, double aPrice, int aYear) {
		ArrayList<Car> results = new ArrayList<>();
		for (Car c: cars) {
			if (aMake != null && c.getMake() != aMake) {
				continue;
			}
			if (aType != null && c.getType() != aType) {
				continue;
			}
			if (aStatus != null && c.getStatus() != aStatus) {
				continue;
			}
			if (aPrice != -1 && c.getPrice() != aPrice) {
				continue;
			}
			if (aYear != -1 && c.getYear() != aYear) {
				continue;
			}
			results.add(c);
		}
		return results;
	}

	// GUI addition: same filter plus a maximum mileage (-1 means any mileage), for the GUI's mileage slider
	public ArrayList<Car> filterCar(Make aMake, Type aType, VehicleStatus aStatus, double aPrice, int aYear, int aMaxMileage) {
		ArrayList<Car> results = new ArrayList<>();
		for (Car c : filterCar(aMake, aType, aStatus, aPrice, aYear)) {
			if (aMaxMileage == -1 || c.getMileage() <= aMaxMileage) {
				results.add(c);
			}
		}
		return results;
	}
	
	// transactions and payments
	// FR-3
	public PaymentInfo recordTransaction(Car aCar, Customer aCustomer, PurchaseType aType, double aAmount, int aTermMonths, int aDueDate) {
		if (aCar == null || aCustomer == null || aType == null) {
			throw new IllegalArgumentException("Pick a car, a customer and a purchase type.");
		}
		if (!cars.contains(aCar)) {
			throw new IllegalArgumentException("That car is not in the fleet.");
		}
		if (!customers.contains(aCustomer)) {
			throw new IllegalArgumentException("That customer is not in the customer list.");
		}
		if (aCar.getStatus() != VehicleStatus.AVAILABLE) {
			throw new IllegalArgumentException("That car is already " + aCar.getStatus() + ".");
		}
		
		PaymentInfo payment = new PaymentInfo(aCustomer, aCar, aAmount, aType, aTermMonths, aDueDate);
		if (aType == PurchaseType.RENTAL) {
			aCar.setStatus(VehicleStatus.RENTED);
		} else if (aType == PurchaseType.LEASE) {
			aCar.setStatus(VehicleStatus.LEASED);
		} else {
			aCar.setStatus(VehicleStatus.SOLD);
		}
		transactions.add(payment);
		return payment;
	}
	
	// FR-7
	public void updatePayment(PaymentInfo aPayment, double anAmount, int aTermMonths, int aDueDate) {
		if (aPayment == null || !transactions.contains(aPayment)) {
			throw new IllegalArgumentException("Select a recorded transaction first.");
		}
		aPayment.updatePayment(anAmount, aTermMonths, aDueDate);
	}

	// FR-8
	public double estimateMonthlyPayment(double anAmount, int aTermMonths) {
		return PaymentInfo.estimateMonthlyAmount(anAmount, aTermMonths);
	}
	
	// FR-9
	public String generateTranscript(PaymentInfo aPayment) {
		if (aPayment == null || !transactions.contains(aPayment)) {
			throw new IllegalArgumentException("Select a recorded transaction first.");
		}
		return aPayment.getTranscript();
	}
	
	// customers
	// FR-10
	public boolean addCustomer(Customer aCustomer) {
		if (aCustomer == null) {
			throw new IllegalArgumentException("No customer given.");
		}
		for (Customer c : customers) {
			if (c.getPhoneNumber().equals(aCustomer.getPhoneNumber())
					|| c.getEmail().equalsIgnoreCase(aCustomer.getEmail())) {
				return false;
			}
		}
		customers.add(aCustomer);
		return true;
	}
	
	// GUI addition: FR-11 Remove Customer
	public boolean removeCustomer(Customer aCustomer) {
		return customers.remove(aCustomer);
	}

	// GUI addition: the GUI needs read access to show the fleet and customer list
	public ArrayList<Car> getCars() {
		return new ArrayList<>(cars);
	}

	public ArrayList<Customer> getCustomers() {
		return new ArrayList<>(customers);
	}	
	
	public ArrayList<PaymentInfo> getTransactions() {
		return new ArrayList<>(transactions);
	}
}
