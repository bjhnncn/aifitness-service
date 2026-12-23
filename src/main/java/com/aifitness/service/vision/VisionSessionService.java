package com.aifitness.service.vision;

import com.aifitness.service.dto.vision.VisionStatusResponse;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Tracks the in-memory pose/calorie session state: start time, total
 * calories burned and motion state, ported from the original Python
 * {@code generate_frames}/{@code /reset} logic. Not persisted — a finished
 * session can optionally be saved via {@code POST /internal/workouts}.
 */
@Component
public class VisionSessionService {

    private final VisionProperties properties;

    private volatile Instant sessionStart;
    private volatile boolean inMotion;
    private volatile Instant motionStart;
    private volatile double totalCaloriesBurned;
    private volatile Keypoint[] lastKeypoints;

    public VisionSessionService(VisionProperties properties) {
        this.properties = properties;
        reset();
    }

    public synchronized void reset() {
        sessionStart = Instant.now();
        inMotion = false;
        motionStart = null;
        totalCaloriesBurned = 0;
        lastKeypoints = null;
    }

    /**
     * Feeds a new frame's keypoints into the motion/calorie state machine.
     * Same thresholds as the original Python implementation:
     * {@code intensity > 0.1} starts a motion timer, dropping back to/below
     * the threshold stops it and accrues
     * {@code motionSeconds * caloriesPerMinute * bodyWeightKg / 60}.
     */
    public synchronized void processKeypoints(Keypoint[] current) {
        if (lastKeypoints == null) {
            lastKeypoints = current;
            return;
        }
        double intensity = euclideanNorm(current, lastKeypoints);
        Instant now = Instant.now();
        if (intensity > properties.getMotionThreshold() && !inMotion) {
            inMotion = true;
            motionStart = now;
        } else if (intensity <= properties.getMotionThreshold() && inMotion) {
            inMotion = false;
            totalCaloriesBurned += caloriesFor(Duration.between(motionStart, now));
            motionStart = null;
        }
        lastKeypoints = current;
    }

    private double euclideanNorm(Keypoint[] a, Keypoint[] b) {
        double sumSquares = 0;
        int n = Math.min(a.length, b.length);
        for (int i = 0; i < n; i++) {
            double dy = a[i].y() - b[i].y();
            double dx = a[i].x() - b[i].x();
            sumSquares += dy * dy + dx * dx;
        }
        return Math.sqrt(sumSquares);
    }

    private double caloriesFor(Duration motionDuration) {
        double motionSeconds = motionDuration.toMillis() / 1000.0;
        return motionSeconds * properties.getCaloriesPerMinute() * properties.getBodyWeightKg() / 60.0;
    }

    public synchronized double getCaloriesBurned() {
        double total = totalCaloriesBurned;
        if (inMotion && motionStart != null) {
            total += caloriesFor(Duration.between(motionStart, Instant.now()));
        }
        return total;
    }

    public synchronized long getElapsedSeconds() {
        return Duration.between(sessionStart, Instant.now()).getSeconds();
    }

    public VisionStatusResponse getStatus() {
        return new VisionStatusResponse(getCaloriesBurned(), getElapsedSeconds());
    }
}

