package com.aifitness.service.controller;

import com.aifitness.service.dto.common.MessageResponse;
import com.aifitness.service.dto.vision.VisionStatusResponse;
import com.aifitness.service.vision.VisionSessionService;
import com.aifitness.service.vision.VisionStreamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

/**
 * Vision / pose-detection endpoints, replacing the old Flask
 * {@code /video_feed} and {@code /reset} routes. Only {@code aifitness-bff}
 * (same machine) calls these.
 */
@RestController
@RequestMapping("/internal/vision")
public class VisionController {

    private static final String MJPEG_CONTENT_TYPE = "multipart/x-mixed-replace; boundary=frame";

    private final VisionStreamService visionStreamService;
    private final VisionSessionService visionSessionService;

    public VisionController(VisionStreamService visionStreamService, VisionSessionService visionSessionService) {
        this.visionStreamService = visionStreamService;
        this.visionSessionService = visionSessionService;
    }

    @GetMapping("/video-feed")
    public ResponseEntity<StreamingResponseBody> videoFeed() {
        StreamingResponseBody body = visionStreamService::stream;
        return ResponseEntity.ok()
                .header("Content-Type", MJPEG_CONTENT_TYPE)
                .body(body);
    }

    @PostMapping("/reset")
    public MessageResponse reset() {
        visionSessionService.reset();
        return new MessageResponse("Session reset.");
    }

    @GetMapping("/status")
    public VisionStatusResponse status() {
        return visionSessionService.getStatus();
    }
}

