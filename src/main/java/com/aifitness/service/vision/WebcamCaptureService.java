package com.aifitness.service.vision;

import jakarta.annotation.PreDestroy;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.javacv.OpenCVFrameGrabber;
import org.bytedeco.opencv.opencv_core.Mat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Wraps JavaCV's {@link OpenCVFrameGrabber}, the equivalent of Python's
 * {@code cv2.VideoCapture(0)}, lazily opening the local webcam on first use
 * so application startup never fails just because no camera is attached
 * (e.g. in CI or on a headless build server).
 */
@Component
public class WebcamCaptureService {

    private static final Logger log = LoggerFactory.getLogger(WebcamCaptureService.class);

    private final VisionProperties properties;

    private volatile OpenCVFrameGrabber grabber;
    private volatile OpenCVFrameConverter.ToMat converter;

    public WebcamCaptureService(VisionProperties properties) {
        this.properties = properties;
    }

    /**
     * Grabs a single frame as a BGR {@link Mat}, opening the camera on first
     * call. Returns {@code null} if the camera is unavailable or a frame
     * couldn't be read.
     */
    public synchronized Mat grabFrame() {
        try {
            ensureOpen();
            Frame frame = grabber.grab();
            if (frame == null) {
                return null;
            }
            return converter.convert(frame);
        } catch (FrameGrabber.Exception ex) {
            log.warn("Failed to grab webcam frame: {}", ex.getMessage());
            return null;
        }
    }

    private void ensureOpen() throws FrameGrabber.Exception {
        if (grabber != null) {
            return;
        }
        // Deferred until first use: merely referencing these OpenCV/JavaCV
        // types as field types does not trigger native library loading, but
        // *instantiating* them does. Keeping that out of the constructor
        // means a missing/incompatible native OpenCV stack only breaks the
        // video feed request, not the whole application context.
        converter = new OpenCVFrameConverter.ToMat();
        OpenCVFrameGrabber newGrabber = new OpenCVFrameGrabber(properties.getCameraDeviceIndex());
        newGrabber.setImageWidth(properties.getFrameWidth());
        newGrabber.setImageHeight(properties.getFrameHeight());
        newGrabber.start();
        grabber = newGrabber;
        log.info("Opened webcam device index {}.", properties.getCameraDeviceIndex());
    }

    @PreDestroy
    public synchronized void close() {
        if (grabber != null) {
            try {
                grabber.stop();
                grabber.release();
            } catch (FrameGrabber.Exception ex) {
                log.warn("Failed to release webcam: {}", ex.getMessage());
            } finally {
                grabber = null;
            }
        }
    }
}


