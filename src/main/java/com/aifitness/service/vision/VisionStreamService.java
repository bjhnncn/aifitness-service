package com.aifitness.service.vision;

import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.Mat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Orchestrates the webcam-capture -> pose-estimation -> drawing -> JPEG
 * encode -> multipart write loop, porting the original Python
 * {@code generate_frames()} frame-by-frame.
 */
@Component
public class VisionStreamService {

    private static final Logger log = LoggerFactory.getLogger(VisionStreamService.class);
    private static final byte[] BOUNDARY_HEADER =
            "--frame\r\nContent-Type: image/jpeg\r\n\r\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] FRAME_TRAILER = "\r\n".getBytes(StandardCharsets.US_ASCII);

    private final WebcamCaptureService webcamCaptureService;
    private final PoseEstimator poseEstimator;
    private final FrameRenderer frameRenderer;
    private final VisionSessionService sessionService;

    public VisionStreamService(WebcamCaptureService webcamCaptureService, PoseEstimator poseEstimator,
                                FrameRenderer frameRenderer, VisionSessionService sessionService) {
        this.webcamCaptureService = webcamCaptureService;
        this.poseEstimator = poseEstimator;
        this.frameRenderer = frameRenderer;
        this.sessionService = sessionService;
    }

    /**
     * Continuously captures/processes/encodes webcam frames and writes them
     * as an MJPEG {@code multipart/x-mixed-replace} stream, flushing after
     * every frame, until the client disconnects (the output stream write
     * throws {@link IOException}, e.g. broken pipe).
     */
    public void stream(OutputStream outputStream) {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Mat frame = webcamCaptureService.grabFrame();
                if (frame == null || frame.empty()) {
                    sleepQuietly(100);
                    continue;
                }
                try {
                    processAndWriteFrame(frame, outputStream);
                } finally {
                    frame.release();
                }
            }
        } catch (IOException ex) {
            // Client disconnected (e.g. browser navigated away / BFF closed the
            // proxied connection) - end the stream quietly, nothing to clean up
            // beyond what the finally blocks above already handled.
            log.debug("Video feed client disconnected: {}", ex.getMessage());
        }
    }

    private void processAndWriteFrame(Mat frame, OutputStream outputStream) throws IOException {
        Optional<Keypoint[]> keypoints = poseEstimator.estimate(frame);
        keypoints.ifPresent(sessionService::processKeypoints);

        frameRenderer.drawSkeleton(frame, keypoints.orElse(null));
        frameRenderer.drawOverlay(frame, sessionService.getCaloriesBurned(), sessionService.getElapsedSeconds());

        byte[] jpeg = encodeJpeg(frame);
        outputStream.write(BOUNDARY_HEADER);
        outputStream.write(jpeg);
        outputStream.write(FRAME_TRAILER);
        outputStream.flush();
    }

    private byte[] encodeJpeg(Mat frame) {
        try (BytePointer buffer = new BytePointer()) {
            opencv_imgcodecs.imencode(".jpg", frame, buffer);
            byte[] bytes = new byte[(int) buffer.limit()];
            buffer.get(bytes);
            return bytes;
        }
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}

