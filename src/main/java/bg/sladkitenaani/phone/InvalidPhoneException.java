package bg.sladkitenaani.phone;

public class InvalidPhoneException extends RuntimeException {

	public InvalidPhoneException() {
		super("Въведете български номер с водеща нула или с код за България.");
	}
}
