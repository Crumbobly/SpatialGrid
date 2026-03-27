package ru.algo.spatial;

import ru.algo.spatial.dto.PositionComponent;
import ru.algo.spatial.type.SpatialGrid;

import java.util.HashSet;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        Set<String> s = new HashSet<String>();
        s.add("a");
        s.add(null);

        System.out.println(s.contains(null));

    }
}
