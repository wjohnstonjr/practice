package com.practice.model;

import org.locationtech.jts.geom.Point;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString
@EqualsAndHashCode
public class Address {

	private Long id;
	private String street;
	private String city;
	private String state;
	private String zip;
	private Point coordinates;
	
	protected Address() {
	}

	public Address(String street, String city, String state, String zip) {
		this.street = street;
		this.city = city;
		this.state = state;
		this.zip = zip;
	}
}
