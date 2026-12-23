package com.aifitness.service.vision;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "vision")
public class VisionProperties {

    /** Webcam device index, equivalent to Python's {@code cv2.VideoCapture(0)}. */
    private int cameraDeviceIndex = 0;

    private int frameWidth = 640;

    private int frameHeight = 480;

    /**
     * Classpath or filesystem path to a pretrained pose-estimation ONNX model
     * (e.g. a MoveNet Lightning/Thunder export). If the file cannot be found
     * or loaded, pose estimation is skipped gracefully: the raw webcam frame
     * (with calorie/time overlay only, no skeleton) is still streamed.
     */
    private String poseModelPath = "models/movenet-lightning.onnx";

    /** Square input resolution expected by the ONNX model (e.g. 192 for MoveNet Lightning). */
    private int modelInputSize = 192;

    /** Minimum per-keypoint confidence score to draw/consider a landmark. */
    private double keypointConfidenceThreshold = 0.3;

    /** Same threshold as the original Python implementation. */
    private double motionThreshold = 0.1;

    /** Same constant as the original Python implementation. */
    private double caloriesPerMinute = 0.01;

    /** Same constant as the original Python implementation. */
    private double bodyWeightKg = 70;

    public int getCameraDeviceIndex() {
        return cameraDeviceIndex;
    }

    public void setCameraDeviceIndex(int cameraDeviceIndex) {
        this.cameraDeviceIndex = cameraDeviceIndex;
    }

    public int getFrameWidth() {
        return frameWidth;
    }

    public void setFrameWidth(int frameWidth) {
        this.frameWidth = frameWidth;
    }

    public int getFrameHeight() {
        return frameHeight;
    }

    public void setFrameHeight(int frameHeight) {
        this.frameHeight = frameHeight;
    }

    public String getPoseModelPath() {
        return poseModelPath;
    }

    public void setPoseModelPath(String poseModelPath) {
        this.poseModelPath = poseModelPath;
    }

    public int getModelInputSize() {
        return modelInputSize;
    }

    public void setModelInputSize(int modelInputSize) {
        this.modelInputSize = modelInputSize;
    }

    public double getKeypointConfidenceThreshold() {
        return keypointConfidenceThreshold;
    }

    public void setKeypointConfidenceThreshold(double keypointConfidenceThreshold) {
        this.keypointConfidenceThreshold = keypointConfidenceThreshold;
    }

    public double getMotionThreshold() {
        return motionThreshold;
    }

    public void setMotionThreshold(double motionThreshold) {
        this.motionThreshold = motionThreshold;
    }

    public double getCaloriesPerMinute() {
        return caloriesPerMinute;
    }

    public void setCaloriesPerMinute(double caloriesPerMinute) {
        this.caloriesPerMinute = caloriesPerMinute;
    }

    public double getBodyWeightKg() {
        return bodyWeightKg;
    }

    public void setBodyWeightKg(double bodyWeightKg) {
        this.bodyWeightKg = bodyWeightKg;
    }
}

