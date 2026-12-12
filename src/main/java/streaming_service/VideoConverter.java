package streaming_service;

public interface VideoConverter {
    void convertToMp4(Video video);
    VideoFormat getSupportedVideoFormat();
}
