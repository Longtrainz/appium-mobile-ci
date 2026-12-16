package qa.mobile.data;

/** Users, a shipping address and a card for the checkout. */
public final class TestData {

    /** The app checks only that both fields are filled; any user except the locked one logs in. */
    public static final String USERNAME = "bob@example.com";
    public static final String PASSWORD = "10203040";

    /** Android only: the iOS app has no locked user. */
    public static final String LOCKED_USERNAME = "alice@example.com";

    public static final Address ADDRESS =
            new Address("Rebecca Winter", "Mandorley 112", "Truro", "89750", "United Kingdom");

    public static final Card CARD = new Card("Rebecca Winter", "3258125675687891", "0325", "123");

    private TestData() {
    }

    public record Address(String fullName, String line1, String city, String zip, String country) {
    }

    /** Digits only: the card fields insert spaces and "/" themselves while you type. */
    public record Card(String holder, String number, String expiry, String securityCode) {
    }
}
