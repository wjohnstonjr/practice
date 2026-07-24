package com.practice.controller;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.model.Address;

@Service
public class LocationService {
	private static final String GEOCODE_URL = "https://nominatim.openstreetmap.org/search?q=";

	public Point getLocation(Address address) {
		String addressString = address.getStreet() + ", " + address.getCity() + ", " + address.getState();
		return getLocation(addressString);
	}

	public Point getLocation(String address) {
		ObjectMapper mapper = new ObjectMapper();
		GeometryFactory geometryFactory = new GeometryFactory();
		Point point = geometryFactory.createPoint(new Coordinate(0, 0));
		boolean done = false;
		try {
			String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
			String url = GEOCODE_URL + encodedAddress + "&format=json&limit=1";

			HttpClient client = HttpClient.newHttpClient();
			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url))
					.header("User-Agent", "LocationService/1.0").GET().build();
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			String responseBody = response.body();
			if (responseBody.startsWith("[")) {
				List<Map<String, Object>> map = mapper.readValue(responseBody,
						new TypeReference<List<Map<String, Object>>>() {
						});
				if (map.size() > 0) {
					point = geometryFactory
							.createPoint(new Coordinate(Double.parseDouble(map.get(0).get("lon").toString()),
									Double.parseDouble(map.get(0).get("lat").toString())));
					done = true;
				} else {
					System.out.println("No coordinates found for the given address:\n" + address);
				}
			}
			if (!done) {
				String[] parts = address.split(",");
				switch (parts.length) {
				case 3:
					return getLocation(parts[1] + ", " + parts[2]);
				case 2:
					return getLocation(parts[1]);
				default:
					done = true;
					break;
				}
			}
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
		return point;
	}

}
