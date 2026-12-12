package streaming_service;

public class MovVideoAdapter implements VideoConverter {
    private MovConverter movConverter = new MovConverter();

    @Override
    public void convertToMp4(Video video) {
        movConverter.convertMov(video);
    }

    @Override
    public VideoFormat getSupportedVideoFormat() {
        return VideoFormat.MOV;
    }
}
