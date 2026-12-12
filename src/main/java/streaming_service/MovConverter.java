package streaming_service;

public class MovConverter {
    public void convertMov(Video video) {
        video.setVideoFormat(VideoFormat.MP4);
        System.out.println("Converting video from MOV format into MP4 format");
    }
}
