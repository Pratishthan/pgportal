package com.fonepaisa.portal.common;

import static org.junit.Assert.*;

import org.junit.Test;

public class StringManipulationTest {

	@Test
	public void test() {
		String payment_type = "NB";
		if(payment_type.matches("NB|UP|TA|IP")){
			System.out.println("Matches");
		}
		else {
			System.out.println("Does not Match");
		}
	}

}
