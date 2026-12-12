package streaming_service;

public class AviVideoAdapter implements VideoConverter {
    private AviConverter aviConverter = new AviConverter();

    @Override
    public void convertToMp4(Video video) {
        aviConverter.convertAvi(video);
    }

    @Override
    public VideoFormat getSupportedVideoFormat() {
        return VideoFormat.AVI;
    }
}
