package com.ecommerce.api;

import org.openqa.selenium.json.Json;

import com.ecommerce.utils.ConfigReader;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

public class ApiSpecFactory {
	private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

  public static RequestSpecification getBaseRequestSpec() {
	  											
	  return new RequestSpecBuilder()
			  .setBaseUri(ConfigReader.get("apiBaseUrl"))
			  .addHeader("User-Agent", USER_AGENT)
			  .addHeader("Accept","application/json,text/plain,*/*")
			  .addHeader("Referer", ConfigReader.get("baseUrl"))
			  .log(LogDetail.URI)
			  .build();
  }
}
