package com.aifitness.service.vision;

import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Point;
import org.bytedeco.opencv.opencv_core.Scalar;
import org.springframework.stereotype.Component;

/**
 * Draws the pose skeleton and the "Calories Burned"/"Elapsed Time" text
 * overlays onto a captured frame, porting the original Python drawing logic
 * (same color gradient: red ramps up and green ramps down over the first
 * minute of elapsed time).
 */
@Component
public class FrameRenderer {

    // COCO/MoveNet 17-keypoint skeleton connections (index pairs).
    private static final int[][] SKELETON_EDGES = {
            {0, 1}, {0, 2}, {1, 3}, {2, 4}, {0, 5}, {0, 6}, {5, 6},
            {5, 7}, {7, 9}, {6, 8}, {8, 10},
            {5, 11}, {6, 12}, {11, 12},
            {11, 13}, {13, 15}, {12, 14}, {14, 16}
    };

    private final VisionProperties properties;

    public FrameRenderer(VisionProperties properties) {
        this.properties = properties;
    }

    public void drawSkeleton(Mat frame, Keypoint[] keypoints) {
        if (keypoints == null) {
            return;
        }
        double threshold = properties.getKeypointConfidenceThreshold();
        int width = frame.cols();
        int height = frame.rows();
        Scalar lineColor = new Scalar(0, 255, 0, 0);
        Scalar pointColor = new Scalar(0, 0, 255, 0);

        for (int[] edge : SKELETON_EDGES) {
            Keypoint a = keypoints[edge[0]];
            Keypoint b = keypoints[edge[1]];
            if (a.score() < threshold || b.score() < threshold) {
                continue;
            }
            Point p1 = new Point((int) (a.x() * width), (int) (a.y() * height));
            Point p2 = new Point((int) (b.x() * width), (int) (b.y() * height));
            opencv_imgproc.line(frame, p1, p2, lineColor, 2, opencv_imgproc.LINE_AA, 0);
        }
        for (Keypoint keypoint : keypoints) {
            if (keypoint.score() < threshold) {
                continue;
            }
            Point center = new Point((int) (keypoint.x() * width), (int) (keypoint.y() * height));
            opencv_imgproc.circle(frame, center, 4, pointColor, -1, opencv_imgproc.LINE_AA, 0);
        }
    }

    public void drawOverlay(Mat frame, double caloriesBurned, long elapsedSeconds) {
        double fraction = Math.min(elapsedSeconds / 60.0, 1.0);
        int red = (int) (255 * fraction);
        int green = (int) (255 * (1 - fraction));
        Scalar color = new Scalar(0, green, red, 0); // OpenCV is BGR.

        String caloriesText = String.format("Calories Burned: %.2f kcal", caloriesBurned);
        String timeText = String.format("Elapsed Time: %02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60);

        opencv_imgproc.putText(frame, caloriesText, new Point(10, 30),
                opencv_imgproc.FONT_HERSHEY_SIMPLEX, 0.8, color, 2, opencv_imgproc.LINE_AA, false);
        opencv_imgproc.putText(frame, timeText, new Point(10, 60),
                opencv_imgproc.FONT_HERSHEY_SIMPLEX, 0.8, color, 2, opencv_imgproc.LINE_AA, false);
    }
}

