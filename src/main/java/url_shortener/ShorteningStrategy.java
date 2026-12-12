package url_shortener;

public interface ShorteningStrategy {
    String shortenUrl(String longUrl);
}
