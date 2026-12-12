package url_shortener;

public abstract class ShortenerFactory {
    abstract ShorteningStrategy createStrategy();
}
