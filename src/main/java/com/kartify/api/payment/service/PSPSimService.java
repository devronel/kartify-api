package com.kartify.api.payment.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.kartify.api.exception.FieldValidationException;
import com.kartify.api.exception.PaymentCreationRejectedException;
import com.kartify.api.exception.PaymentCreationUnknownException;
import com.kartify.api.payment.contracts.PaymentProvider;
import com.kartify.api.payment.dto.PaymentLink;
import com.kartify.api.payment.dto.PaymentLinkRequest;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@Primary
public class PSPSimService implements PaymentProvider {

  private static final Logger log = LoggerFactory.getLogger(PSPSimService.class);

  private final String secretKey;
  private final ObjectMapper objectMapper;

  public PSPSimService(
    @Value("${pspsim.secret-key}") String secretKey,
    ObjectMapper objectMapper
  ){
    this.secretKey = secretKey;
    this.objectMapper = objectMapper;
  }

  @Override
  public PaymentLink process(PaymentLinkRequest data) {
    
    String successUrl = data.options().get("successUrl");

    if(successUrl == null || successUrl.isBlank()){
      throw new FieldValidationException("successUrl", "Success Url is required");
    }

    HttpResponse<String> response;

    try {

      int amount = data.amount().movePointRight(2).intValueExact();

      String payload = """
        {
          "amount": %d,
          "currency": "PHP",
          "description": "%s",
          "successUrl": "%s",
          "reference": "%s"
        }
      """.formatted(
        amount, 
        data.description(),
        successUrl,
        data.options().get("reference")
      );
      
      HttpRequest request = HttpRequest.newBuilder()
      .uri(URI.create("http://localhost:8081/api/payment"))
      .header("accept", "application/json")
      .header("content-type", "application/json")
      .header("X-API-KEY", secretKey)
      .header("Idempotency-Key", data.idempotencyKey())
      .method("POST", HttpRequest.BodyPublishers.ofString(payload))
      .build();
  
      response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());  

    } catch (IOException e) {
      throw new RuntimeException("PSPSim request failed", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Request interrupted", e);
    }

    int status = response.statusCode();

    if (status == 201) {
      try {

        JsonNode pmResponse = objectMapper.readTree(response.body());

        String paymentId = pmResponse.path("id").asString();
        String checkoutUrl = pmResponse.path("checkoutUrl").asString();

        if (paymentId.isBlank() || checkoutUrl.isBlank()) {
          log.warn("PSPSim returned an incomplete response.");
          throw new PaymentCreationUnknownException(
            "PSPSim returned an incomplete response."
          );
        }

        return new PaymentLink(
          paymentId,
          checkoutUrl,
          response.body()
        );

      } catch (JacksonException e) {
        // PSPSim may have created the link, but couldn't parse the response.
        log.error("Unable to parse PayMongo's response {}", e);
        throw new PaymentCreationUnknownException(
          "Unable to parse PSPSim's response.",
          e
        );
      }
    }

    if (status >= 400 && status < 500) {
      log.warn("PSPSim rejected the request {}", response.body());
      throw new PaymentCreationRejectedException(
        "PSPSim rejected the request: " + response.body()
      );
    }

    // Treat unexpected responses, especially 5xx, conservatively.
    log.warn("Unexpected PSPSim response {}", response.body());
    throw new PaymentCreationUnknownException(
      "Unexpected PSPSim response: HTTP " + status
    );
  }

  @Override
  public void archiveLinks(List<String> paymentLinkId) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'archiveLinks'");
  }

}
