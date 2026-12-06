package bg.sladkitenaani.phone;

public class InvalidPhoneException extends RuntimeException {

	public InvalidPhoneException() {
		super("Въведете мобилен номер с 087, 088 или 089, или с код +359.");
	}
}
