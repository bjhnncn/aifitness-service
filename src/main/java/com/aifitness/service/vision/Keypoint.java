package com.aifitness.service.vision;

/**
 * A single body landmark in the normalized [0,1] coordinate space returned
 * by the pose-estimation model (e.g. MoveNet), where {@code y}/{@code x} are
 * fractions of the frame height/width.
 */
public record Keypoint(float y, float x, float score) {
}

