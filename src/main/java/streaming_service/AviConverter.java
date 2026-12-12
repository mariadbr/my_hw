package streaming_service;

public class AviConverter {
    public void convertAvi(Video video) {
        video.setVideoFormat(VideoFormat.MP4);
        System.out.println("Converting video from AVI format into MP4 format");
    }
}
