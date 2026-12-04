package com.kartify.api.payment.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.kartify.api.payment.dto.LinkPaidEvent;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class PSPSimEventParser {

  private final ObjectMapper objectMapper;

  public PSPSimEventParser(ObjectMapper objectMapper){
    this.objectMapper = objectMapper;
  }

  public Optional<LinkPaidEvent> parseLinkPaid(String rawBody){
    try {
      
      JsonNode event = objectMapper.readTree(rawBody);

      if(!"payment.succeeded".equals(event.path("type").asString())){
        return Optional.empty();
      }

      JsonNode data = event.path("data");

      String linkId = data.path("id").asString();
      if(linkId.isBlank()){
        return Optional.empty();
      }

      int amount = data.path("amount").asInt();

      long paidAtEpoch = data.path("paidAt").asLong(0);

      Instant paidAt = paidAtEpoch > 0 ? Instant.ofEpochSecond(paidAtEpoch) : Instant.now();

      return Optional.of(new LinkPaidEvent(linkId, amount, paidAt));

    } catch (JacksonException e) {
      return Optional.empty();
    }

  }
}
