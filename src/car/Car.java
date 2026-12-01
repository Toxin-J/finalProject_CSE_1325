package car;

public class Car {
	// The first modern car was invented in 1886.
	public static final int MIN_YEAR = 1886;
	public static final int MAX_YEAR = 2100;
	
	private Make make;
	private Type type;
	private int year;
	private double price;
	private int mileage;
	private VehicleStatus status;
	
	public Car(Make aMake, Type aType, int aYear, double aPrice, int aMileage, VehicleStatus aStatus) {
		this.setMake(aMake);
		this.setType(aType);
		this.setYear(aYear);
		this.setPrice(aPrice);
		this.setMileage(aMileage);
		this.setStatus(aStatus);
	}

	// Copy constructor: used to keep a fixed record of the car at the moment of a transaction
	public Car(Car other) {
		this(other.make, other.type, other.year, other.price, other.mileage, other.status);
	}
	
	public Make getMake() {
		return make;
	}
	
	public Type getType() {
		return type;
	}
	
	public int getYear() {
		return year;
	}
	
	public double getPrice() {
		return price;
	}
	
	public int getMileage() {
		return mileage;
	}
	
	public VehicleStatus getStatus() {
		return status;
	}
	
	public void setMake(Make aMake) {
		if (aMake == null) {
			throw new IllegalArgumentException("Make is required.");
		}
		this.make = aMake;
	}
	
	public void setType(Type aType) {
		if (aType == null) {
			throw new IllegalArgumentException("Type is required.");
		}
		this.type = aType;
	}
	
	public void setYear(int aYear) {
		if (aYear < MIN_YEAR || aYear > MAX_YEAR) {
			throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + MAX_YEAR + ".");
		}
		this.year = aYear;
	}
	
	public void setPrice(double aPrice) {
		if (aPrice <= 0 || Double.isNaN(aPrice) || Double.isInfinite(aPrice)) {
    		throw new IllegalArgumentException("Price must be a positive number.");
		}
		this.price = aPrice;
	}
	
	public void setMileage(int aMileage) {
		if (aMileage < 0) {
			throw new IllegalArgumentException("Mileage can't be negative.");
		}
		this.mileage = aMileage;
	}
	
	public void setStatus(VehicleStatus aStatus) {
		if (aStatus == null) {
			throw new IllegalArgumentException("Status is required.");
		}
		this.status = aStatus;
	} 
	
	// details used by FR-4
	public String getDetails() {
		return String.format("Make: %s%nType: %s%nYear: %d%nPrice: $%,.2f%nMileage: %,d%nStatus: %s",
				make, type, year, price, mileage, status);
	}
	
	@Override
	public String toString() {
		return String.format("%d %s %s | $%,.2f | %,d mi | %s",
					year, make, type, price, mileage, status);
	}

}
