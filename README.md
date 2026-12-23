# aifitness-service

Core persistence + business logic service for AI Fitness. Owns MySQL
persistence (Spring Data JPA) and all business rules: auth, diet plans,
contact messages, workout session tracking, and the webcam pose-detection /
calorie-tracking vision module.

Only `aifitness-bff` (same machine) calls this project, at
`http://localhost:8081/internal`. The static UI never calls it directly.

## Run

Requires a MySQL server reachable at `jdbc:mysql://localhost:3306` (schema
`aifitness_db` is auto-created). Override credentials via
`spring.datasource.username` / `spring.datasource.password` if needed.

```bash
mvn spring-boot:run
```

Runs on port `8081`. Seeds three diet plans (`beginner-diet`,
`intermediate-diet`, `professional-diet`) on first startup.

## Vision / pose-detection module

Ports the original Python `generate_frames()` (OpenCV + MediaPipe Pose) to
the JVM:

- **Webcam capture**: `WebcamCaptureService` wraps JavaCV's
  `OpenCVFrameGrabber` (device index configurable via
  `vision.camera-device-index`), lazily opened on the first `/video-feed`
  request so missing hardware never fails app startup.
- **Pose estimation**: `PoseEstimator` runs a pretrained pose model (e.g. a
  MoveNet Lightning/Thunder ONNX export — MediaPipe Pose has no official
  JVM/desktop API) via ONNX Runtime. Point `vision.pose-model-path` at your
  `.onnx` file (classpath or filesystem). **No model is bundled** — if it
  can't be loaded, the feed still streams (skeleton overlay just skipped);
  see the javadoc on `PoseEstimator` for the assumed input/output tensor
  shapes and how to adjust them for your actual export.
- **Motion/calorie logic**: `VisionSessionService` ports the exact thresholds
  from the Python version (`intensity > 0.1` starts/stops a motion timer;
  `caloriesBurned += motionSeconds * 0.01 * 70 / 60`).
- **Overlay + streaming**: `FrameRenderer` draws the skeleton and the
  "Calories Burned" / "Elapsed Time" text (same red/green color gradient
  over the first minute); `VisionStreamService` JPEG-encodes each frame and
  `VisionController` streams it via `StreamingResponseBody` as
  `multipart/x-mixed-replace; boundary=frame`.

> The keypoint count/ordering from a MoveNet/ONNX model differs from
> MediaPipe's 33-point format; re-validate the `0.1` intensity threshold
> against your model's coordinate scale.

## Endpoints (`/internal/**`)

| Method | Path                         | Notes                                    |
|--------|------------------------------|-------------------------------------------|
| POST   | `/internal/auth/register`   | 201, 409 on duplicate email                |
| POST   | `/internal/auth/login`      | 200, 401 on bad credentials                |
| POST   | `/internal/auth/reset-password` | 200, 404 on unknown email              |
| GET    | `/internal/diet-plans`      | lists all seeded plans                     |
| GET    | `/internal/diet-plans/{planCode}` | 404 on unknown code                  |
| POST   | `/internal/contact`         | persists a `ContactMessage`                |
| GET    | `/internal/vision/video-feed` | MJPEG stream                             |
| POST   | `/internal/vision/reset`    | resets calorie/elapsed-time counters       |
| GET    | `/internal/vision/status`   | `{ caloriesBurned, elapsedSeconds }`       |
| POST   | `/internal/workouts`        | persists a finished `WorkoutSession`       |

Passwords are hashed with BCrypt (`spring-security-crypto`) and never stored
or returned in plaintext.

