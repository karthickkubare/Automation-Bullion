package Mobile;

/**
 * DeviceProfile - Predefined mobile device profiles for responsive view testing.
 * Each profile holds screen dimensions, pixel ratio, and user-agent string.
 */
public enum DeviceProfile {

    IPHONE_SE(
        "iPhone SE", 375, 667, 2.0,
        "Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) "
        + "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1"
    ),
    IPHONE_12_PRO(
        "iPhone 12 Pro", 390, 844, 3.0,
        "Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) "
        + "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1"
    ),
    SAMSUNG_GALAXY(
        "Samsung Galaxy S20 Ultra", 412, 915, 3.5,
        "Mozilla/5.0 (Linux; Android 10; SM-G988B) "
        + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.120 Mobile Safari/537.36"
    ),
    PIXEL_5(
        "Google Pixel 5", 393, 851, 2.75,
        "Mozilla/5.0 (Linux; Android 11; Pixel 5) "
        + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.120 Mobile Safari/537.36"
    ),
    IPAD(
        "iPad", 768, 1024, 2.0,
        "Mozilla/5.0 (iPad; CPU OS 15_0 like Mac OS X) "
        + "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1"
    ),
    IPAD_PRO(
        "iPad Pro 12.9", 1024, 1366, 2.0,
        "Mozilla/5.0 (iPad; CPU OS 15_0 like Mac OS X) "
        + "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1"
    );

    private final String displayName;
    private final int    width;
    private final int    height;
    private final double pixelRatio;
    private final String userAgent;

    DeviceProfile(String displayName, int width, int height, double pixelRatio, String userAgent) {
        this.displayName = displayName;
        this.width       = width;
        this.height      = height;
        this.pixelRatio  = pixelRatio;
        this.userAgent   = userAgent;
    }

    public String getDisplayName() { return displayName; }
    public int    getWidth()       { return width; }
    public int    getHeight()      { return height; }
    public double getPixelRatio()  { return pixelRatio; }
    public String getUserAgent()   { return userAgent; }

    /** Human-readable summary for logging. */
    public String getSummary() {
        return displayName + " (" + width + "x" + height + " @" + pixelRatio + "x)";
    }
}
