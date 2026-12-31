package com.facevault.events.dto;
import java.util.List;

public record DetectedFaces(List<Integer> box, double score, float[] embedding) {
}
