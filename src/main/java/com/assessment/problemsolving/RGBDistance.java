package com.assessment.problemsolving;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RGBDistance {

    public static void main(String[] args) {
        String[] result = closetColor(new String[] {"000000001111111100000110"});
        for (String color : result) {
            System.out.println(color);
        }
    }

    // method to find closet color by Euclidean distance
    static String[] closetColor(String[] pixels) {
        if (pixels == null) {
            return new String[0];
        }
        mapColor = new HashMap<>();
        String[] result = new String[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            String pixel = pixels[i];
            String rBinaryColor = pixel.substring(0, 8);
            String gBinaryColor = pixel.substring(8, 16);
            String bBinaryColor = pixel.substring(16);
            int rDecimalColor = parseColor(rBinaryColor);
            int gDecimalColor = parseColor(gBinaryColor);
            int bDecimalColor = parseColor(bBinaryColor);
            double minDistance = Double.MAX_VALUE;
            int minIndex = -1;
            boolean isMultiple = false;
            for (int j = 0; j < PURE_COLORS.size(); j++) {
                double distance = Math.sqrt(Math.pow(rDecimalColor - PURE_COLORS.get(j).r, 2)
                        + Math.pow(gDecimalColor - PURE_COLORS.get(j).g, 2)
                        + Math.pow(bDecimalColor - PURE_COLORS.get(j).b, 2));
                if (distance < minDistance) {
                    minDistance = distance;
                    minIndex = j;
                    if (isMultiple)
                        isMultiple = false;
                } else if (distance == minDistance) {
                    isMultiple = true;
                }
            }
            result[i] = isMultiple ? "Ambiguous" : PURE_COLORS.get(minIndex).colorLabel;
        }

        return result;
    }

    static Integer parseColor(String binaryColor) {
        // check caching to avoid parsing operation
        if (mapColor.containsKey(binaryColor)) {
            return mapColor.get(binaryColor);
        }
        int decimalColor = Integer.parseInt(binaryColor, 2);
        mapColor.put(binaryColor, decimalColor);
        return decimalColor;
    }

    static Map<String, Integer> mapColor;

    static List<PureColor> PURE_COLORS = List.of(new PureColor("Black", 0, 0, 0),
            new PureColor("White", 255, 255, 255), new PureColor("Red", 255, 0, 0),
            new PureColor("Green", 0, 255, 0), new PureColor("Blue", 0, 0, 255));

    public record PureColor(String colorLabel, int r, int g, int b) {
    }

}
