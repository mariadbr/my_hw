package streaming_service;

public class WmvVideoAdapter implements VideoConverter {
    private final WmvConverter wmvConverter = new WmvConverter();

    @Override
    public void convertToMp4(Video video) {
        wmvConverter.convertWmv(video);
    }

    @Override
    public VideoFormat getSupportedVideoFormat() {
        return VideoFormat.WMV;
    }
}
