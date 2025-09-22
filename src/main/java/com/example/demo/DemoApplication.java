package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

	private final RestTemplate restTemplate = new RestTemplate();

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

		String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

		Map<String, String> body = new HashMap<>();
		body.put("name", "Mritunjay Kumar");
		body.put("regNo", "0105CS221111");
		body.put("email", "mkj219778@gmail.com");

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

		ResponseEntity<Map> response = restTemplate.exchange(
				generateUrl,
				HttpMethod.POST,
				request,
				Map.class
		);

		System.out.println("Webhook Response: " + response.getBody());

		String webhookUrl = (String) response.getBody().get("webhook");
		String accessToken = (String) response.getBody().get("accessToken");


		String finalQuery = solveSQL("REG12347");


		headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(accessToken);

		Map<String, String> answerBody = new HashMap<>();
		answerBody.put("finalQuery", finalQuery);

		HttpEntity<Map<String, String>> answerRequest = new HttpEntity<>(answerBody, headers);

		ResponseEntity<String> finalResponse = restTemplate.exchange(
				webhookUrl,
				HttpMethod.POST,
				answerRequest,
				String.class
		);

		System.out.println("Final Submission Response: " + finalResponse.getBody());
	}


	private String solveSQL(String regNo) {
		int lastDigit = Character.getNumericValue(regNo.charAt(regNo.length() - 1));
		if (lastDigit % 2 == 0) {

			return "SELECT column1, column2 FROM your_table WHERE condition2;";
		} else {

			return "SELECT column1, column2 FROM your_table WHERE condition1;";
		}
	}
}