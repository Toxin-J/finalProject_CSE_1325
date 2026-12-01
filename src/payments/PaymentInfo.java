package payments;

import customer.PurchaseType;
import customer.Customer;
import car.Car;

public class PaymentInfo {
	public static final int MIN_DUE_DATE = 1;
	public static final int MAX_DUE_DATE = 28; // caps at 28 so the day exists in every month
	public static final int MIN_TERM = 1;
	public static final int MAX_TERM = 120;

	private final Customer customer;
	private final Car car;
	private final Car carAtTransaction;
	private double amount;
	private PurchaseType paymentType;
	private int termMonths;
	private double monthlyAmount;
	private int dueDate;
	
	public PaymentInfo(Customer aCustomer, Car aCar, double aAmount, PurchaseType aType, int aTermMonths, int aDueDate) {
		if (aCustomer == null || aCar == null || aType == null) {
			throw new IllegalArgumentException("A transaction needs a customer, a car, and a purchase type");
		}
		validateTerms(aAmount, aTermMonths, aDueDate);
		this.customer = aCustomer;
		this.car = aCar;
		this.carAtTransaction = new Car(aCar);
		this.paymentType = aType;
		this.amount = aAmount;
		this.termMonths = aTermMonths;
		this.dueDate = aDueDate;
		this.monthlyAmount = calculateMonthlyAmount();
	}
	
	// backend check
	public static void validateTerms(double aAmount, int aTermMonths, int aDueDate) {
		estimateMonthlyAmount(aAmount, aTermMonths);
		if (aDueDate < MIN_DUE_DATE || aDueDate > MAX_DUE_DATE) {
			throw new IllegalArgumentException("Due date must be between " + MIN_DUE_DATE + " and " + MAX_DUE_DATE + ".");
		}
	}
	
	// FR-8 estimate
	public static double estimateMonthlyAmount(double anAmount, int aTermMonths) {
		if (Double.isNaN(anAmount)) {
			throw new IllegalArgumentException("Amount must not be NaN.");
		}
		if (!Double.isFinite(anAmount)) {
			throw new IllegalArgumentException("Amount must be a finite number.");
		}
		if (anAmount <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero.");
		}
		if (aTermMonths < MIN_TERM || aTermMonths > MAX_TERM) {
			throw new IllegalArgumentException(
					"Term must be between " + MIN_TERM + " and " + MAX_TERM + " months.");
		}
		return anAmount / aTermMonths;
	}
	
	private double calculateMonthlyAmount() {
		return estimateMonthlyAmount(amount, termMonths);
	}
	
	// FR-7 replaces payment terms, changes nothing if new values are invalid
	public void updatePayment(double aAmount, int aTermMonths, int aDueDate) {
		validateTerms(aAmount, aTermMonths, aDueDate);
		this.amount = aAmount;
		this.termMonths = aTermMonths;
		this.dueDate = aDueDate;
		this.monthlyAmount = calculateMonthlyAmount();
	}
	
	// This is never called
	public Customer getCustomer() {
		return customer;
	}

	// This is never called
	public Car getCar() {
		return car;
	}

	// A copy of the car as it was when the transaction was recorded
	public Car getCarAtTransaction() {
		return new Car(carAtTransaction);
	}

	// Vehicle details are snapshotted before its status changes;
	// the transcript's Type line records the deal.
	private String vehicleSummary() {
		return String.format("%d %s %s | $%,.2f | %,d mi", carAtTransaction.getYear(), carAtTransaction.getMake(),
				carAtTransaction.getType(), carAtTransaction.getPrice(), carAtTransaction.getMileage());
	}

	// This is never called
	public PurchaseType getPaymentType() {
		return paymentType;
	}

	public double getAmount() {
		return amount;
	}

	public int getTermMonths() {
		return termMonths;
	}

	// This is never called
	public double getMonthlyAmount() {
		return monthlyAmount;
	}

	public int getDueDate() {
		return dueDate;
	}
	
	// FR-9, multi-line summary of transaction
	public String getTranscript() {
		return String.format("TRANSACTION TRANSCRIPT%n" + "----------------------%n" + "Type: %s%n%n" + "Customer%n  Name: %s%n  Phone: %s%n  Email: %s%n%n"
		+ "Vehicle%n  %s%n%n" + "Payment%n  Total amount: $%,.2f%n  Term: %d month(s)%n  Monthly payment: $%,.2f%n" + "  Due on day %d of each month",
		paymentType, customer.getName(), customer.getFormattedPhoneNumber(), customer.getEmail(), vehicleSummary(), amount, termMonths, monthlyAmount, dueDate);
	}
	
	@Override
	public String toString() {
		return String.format("%s: %s -> %s | $%,.2f/mo x %d", paymentType, carAtTransaction.getYear() + " " + carAtTransaction.getMake() + " " + carAtTransaction.getType(), customer.getName(), monthlyAmount, termMonths);
	}
}