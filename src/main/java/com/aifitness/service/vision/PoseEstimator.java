package com.aifitness.service.vision;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import jakarta.annotation.PreDestroy;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.Collections;
import java.util.Optional;

/**
 * Runs a pretrained pose-estimation ONNX model (e.g. a MoveNet
 * Lightning/Thunder export) over a single video frame to obtain body
 * keypoints, as the closest practical substitute for MediaPipe Pose on the
 * JVM (MediaPipe has no official desktop/JVM Pose Landmarker API).
 *
 * <p>If the model file cannot be found or fails to load, this component
 * degrades gracefully: {@link #estimate(Mat)} simply returns
 * {@link Optional#empty()} so the video feed still streams (without a
 * skeleton overlay) instead of failing application startup or the stream.
 *
 * <p>Assumes a single-pose model with NHWC float32 input of shape
 * {@code [1, size, size, 3]} (pixel values normalized to [0,1]) and output of
 * shape {@code [1, 1, 17, 3]} (y, x, score per keypoint, COCO ordering) as
 * produced by the standard MoveNet ONNX exports. Re-validate against your
 * actual model export and adjust {@link #preprocess(Mat, int)} /
 * {@link #parseOutput(Object)} if the shapes differ.
 */
@Component
public class PoseEstimator {

    private static final Logger log = LoggerFactory.getLogger(PoseEstimator.class);
    private static final int EXPECTED_KEYPOINTS = 17;

    private final VisionProperties properties;
    private final ResourceLoader resourceLoader = new DefaultResourceLoader();

    private OrtEnvironment environment;
    private OrtSession session;
    private String inputName;
    private volatile boolean modelUnavailable;

    public PoseEstimator(VisionProperties properties) {
        this.properties = properties;
    }

    private synchronized void ensureSessionLoaded() {
        if (session != null || modelUnavailable) {
            return;
        }
        try {
            Resource resource = resolveModelResource(properties.getPoseModelPath());
            if (resource == null || !resource.exists()) {
                log.warn("Pose model not found at '{}'. Streaming without pose estimation/skeleton overlay.",
                        properties.getPoseModelPath());
                modelUnavailable = true;
                return;
            }
            environment = OrtEnvironment.getEnvironment();
            try (InputStream in = resource.getInputStream()) {
                session = environment.createSession(in.readAllBytes(), new OrtSession.SessionOptions());
            }
            inputName = session.getInputNames().iterator().next();
            log.info("Loaded pose-estimation model from '{}'.", properties.getPoseModelPath());
        } catch (Exception ex) {
            log.warn("Failed to load pose model ('{}'): {}. Streaming without pose estimation/skeleton overlay.",
                    properties.getPoseModelPath(), ex.getMessage());
            modelUnavailable = true;
            session = null;
        }
    }

    private Resource resolveModelResource(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        if (path.startsWith("classpath:") || path.startsWith("file:")) {
            return resourceLoader.getResource(path);
        }
        // Try classpath first (e.g. src/main/resources/models/...), then plain filesystem path.
        Resource classpathResource = resourceLoader.getResource("classpath:" + path);
        if (classpathResource.exists()) {
            return classpathResource;
        }
        return resourceLoader.getResource("file:" + path);
    }

    /**
     * Estimates body keypoints for the given BGR frame. Returns
     * {@link Optional#empty()} if no model is available or inference fails
     * for this frame (logged at debug level to avoid flooding logs for every
     * frame of a continuous stream).
     */
    public Optional<Keypoint[]> estimate(Mat frameBgr) {
        ensureSessionLoaded();
        if (session == null) {
            return Optional.empty();
        }
        int size = properties.getModelInputSize();
        try (Mat resized = new Mat(); Mat rgb = new Mat()) {
            opencv_imgproc.resize(frameBgr, resized, new Size(size, size));
            opencv_imgproc.cvtColor(resized, rgb, opencv_imgproc.COLOR_BGR2RGB);
            float[] input = preprocess(rgb, size);

            try (OnnxTensor inputTensor = OnnxTensor.createTensor(
                    environment, FloatBuffer.wrap(input), new long[]{1, size, size, 3});
                 OrtSession.Result result = session.run(Collections.singletonMap(inputName, inputTensor))) {
                return parseOutput(result.get(0).getValue());
            }
        } catch (Exception ex) {
            log.debug("Pose inference failed for this frame: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    private float[] preprocess(Mat rgb, int size) {
        org.bytedeco.javacpp.indexer.UByteIndexer idx = rgb.createIndexer();
        float[] data = new float[size * size * 3];
        int p = 0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                for (int c = 0; c < 3; c++) {
                    data[p++] = idx.get(y, x, c) / 255f;
                }
            }
        }
        idx.release();
        return data;
    }

    @SuppressWarnings("unchecked")
    private Optional<Keypoint[]> parseOutput(Object rawOutput) {
        // Expected shape: float[1][1][17][3] -> [y, x, score]
        try {
            Object batch = ((Object[]) rawOutput)[0];
            Object pose = ((Object[]) batch)[0];
            Object[] points = (Object[]) pose;
            if (points.length < EXPECTED_KEYPOINTS) {
                log.warn("Pose model returned {} keypoints, expected {}. Ignoring frame.",
                        points.length, EXPECTED_KEYPOINTS);
                return Optional.empty();
            }
            Keypoint[] keypoints = new Keypoint[EXPECTED_KEYPOINTS];
            for (int i = 0; i < EXPECTED_KEYPOINTS; i++) {
                float[] triple = (float[]) points[i];
                keypoints[i] = new Keypoint(triple[0], triple[1], triple[2]);
            }
            return Optional.of(keypoints);
        } catch (ClassCastException ex) {
            log.warn("Unexpected pose model output shape ({}): {}. Re-check the model export.",
                    rawOutput.getClass(), ex.getMessage());
            return Optional.empty();
        }
    }

    @PreDestroy
    public void close() {
        try {
            if (session != null) {
                session.close();
            }
        } catch (OrtException ignored) {
            // Best-effort cleanup on shutdown.
        }
    }
}




