package streaming_service;

public class WmvConverter {
    public void convertWmv(Video video) {
        video.setVideoFormat(VideoFormat.MP4);
        System.out.println("Converting video from WMV format into MP4 format");
    }
}
