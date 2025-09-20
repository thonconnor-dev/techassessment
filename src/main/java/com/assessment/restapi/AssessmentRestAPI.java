package com.assessment.restapi;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonReader;

public class AssessmentRestAPI {

    public static void main(String[] args) {
        System.out.println(
                "top rated food outlet(s) in Seattle : " + getTopRatedFoodOutlets("Seattle"));
        // [Cafe Juanita, Cafe Munir, Asia Kitchen By Mainland China, AB's - Absolute Barbecues]

        System.out.println(
                "top rated food outlet(s) in Houston : " + getTopRatedFoodOutlets("Houston"));
        // [Barbeque Nation]
    }

    // method to return list of outlet name with top rating
    public static List<String> getTopRatedFoodOutlets(String city) {
        if (city == null || city.isEmpty()) {
            return new ArrayList<>();
        }
        OutletInfo outletInfo = getOutletInfo(city);
        // filter only outlet with highest rating
        return outletInfo.outlets().stream()
                .filter(outlet -> outlet.userRating().averageRating() == outletInfo.maxRating())
                .map(Outlet::name).collect(Collectors.toList());
    }

    public static OutletInfo getOutletInfo(String city) {
        HttpClient httpClient = HttpClient.newBuilder().build();
        try {

            int totalPage = 1;
            int currentPage = 0;
            double maxRating = Double.MIN_VALUE;
            List<Outlet> outlets = new ArrayList<>();
            do {
                currentPage++;
                String uri = String.format(
                        "https://jsonmock.hackerrank.com/api/food_outlets?city=%s&page=%d", city,
                        currentPage);
                HttpResponse<String> response = callGetAPI(httpClient, uri);
                String jsonResponse = response.body();


                // require following dependencies
                // <dependency>
                // <groupId>javax.json</groupId>
                // <artifactId>javax.json-api</artifactId>
                // <version>1.1.4</version>
                // </dependency>
                // <dependency>
                // <groupId>org.glassfish</groupId>
                // <artifactId>javax.json</artifactId>
                // <version>1.1.4</version>
                // </dependency>

                // extract json to dto
                try (JsonReader reader = Json.createReader(new StringReader(jsonResponse))) {
                    JsonObject jsonObject = reader.readObject();
                    totalPage = jsonObject.getInt("total_pages");
                    JsonArray dataJsonArr = jsonObject.getJsonArray("data");

                    for (JsonObject outletJson : dataJsonArr.getValuesAs(JsonObject.class)) {
                        Outlet outlet = mapOutlet(outletJson);
                        outlets.add(outlet);
                        // find max rating from each outlet
                        maxRating = Math.max(maxRating, outlet.userRating().averageRating());

                    }

                }

            } while (totalPage > currentPage); // use pagination to get all outlets
            return new OutletInfo(outlets, maxRating);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    // mapper method to map json to Outlet object
    public static Outlet mapOutlet(JsonObject outletJson) {
        String outletCity = outletJson.getString("city");
        String outletName = outletJson.getString("name");
        int estimatedCost = outletJson.getInt("estimated_cost");
        int outletId = outletJson.getInt("id");
        JsonObject ratingJson = outletJson.getJsonObject("user_rating");
        int votes = ratingJson.getInt("votes");
        double avgRating = ratingJson.getJsonNumber("average_rating").doubleValue();
        return new Outlet(outletCity, outletName, estimatedCost, outletId,
                new Rating(avgRating, votes));
    }

    // utility method to make http get request
    public static HttpResponse<String> callGetAPI(HttpClient httpClient, String uri)
            throws IOException, InterruptedException {
        return httpClient.send(HttpRequest.newBuilder().GET().uri(URI.create(uri)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

}


/* DTO */
record OutletInfo(List<Outlet> outlets, double maxRating) {
}


record Outlet(String city, String name, int estimatedCost, int id, Rating userRating) {
}


record Rating(double averageRating, int votes) {
}
