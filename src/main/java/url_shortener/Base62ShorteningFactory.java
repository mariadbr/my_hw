package url_shortener;

public class Base62ShorteningFactory extends ShortenerFactory{
    @Override
    ShorteningStrategy createStrategy() {
        return new Base62ShorteningStrategy();
    }
}
