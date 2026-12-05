package bg.sladkitenaani.phone;

public class InvalidPhoneException extends RuntimeException {

	public InvalidPhoneException() {
		super("Въведете български номер като 0898410034 или +359898410034.");
	}
}
