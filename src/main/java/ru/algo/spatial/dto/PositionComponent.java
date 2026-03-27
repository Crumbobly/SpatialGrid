package ru.algo.spatial.dto;

public record PositionComponent(int x, int y) {

    public static double distance(PositionComponent a, PositionComponent b) {
        double dx = b.x - a.x;
        double dy = b.y - a.y;
        return Math.sqrt(dx * dx + dy * dy);     }

}
