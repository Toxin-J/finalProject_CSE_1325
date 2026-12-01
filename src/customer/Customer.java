package customer;

import car.Car;
import payments.PaymentInfo;
import java.util.ArrayList;
import java.util.List;

public class Customer {
	public static final int PHONE_DIGITS = 10;
	
	private String name;
	private String phoneNumber;
	private String email;
	
	
	public Customer(String name, String phoneNumber, String email) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Name can't be empty.");
		}
		this.name = name.trim();
		updateContactInfo(phoneNumber, email);
	}
	
	// Changed backend logic to check if phone and email is formatted correctly
	public void updateContactInfo(String phoneNumber, String email) {
		String digits = phoneNumber == null ? "" : phoneNumber.replaceAll("[^0-9]", "");
		if (digits.length() != PHONE_DIGITS) {
			throw new IllegalArgumentException("Phone number must have " + PHONE_DIGITS + " digits.");
		}
		String trimmed = email == null ? "" : email.trim();
		if (!trimmed.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			throw new IllegalArgumentException("Email must look like name@example.com.");
		}
		this.phoneNumber = digits;
		this.email = trimmed;
	}
	
	public String getName() {
		return name;
	}
	
	public String getPhoneNumber() {
		return phoneNumber;
	}
	
	// Phone is stored as 10 digits; this shows it as (817) 555-0102
	public String getFormattedPhoneNumber() {
		return "(" + phoneNumber.substring(0, 3) + ") " + phoneNumber.substring(3, 6) + "-"
				+ phoneNumber.substring(6);
	}

	public String getEmail() {
		return email;
	}
		
	@Override
	public String toString() {
		return "Name: " + name
				+ "\nPhone number: " + getFormattedPhoneNumber()
				+ "\nEmail: " + email;
	}

}
