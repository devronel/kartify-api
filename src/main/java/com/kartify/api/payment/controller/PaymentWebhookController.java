package com.kartify.api.payment.controller;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kartify.api.order.service.PaymentService;
import com.kartify.api.payment.service.PSPSimEventParser;
import com.kartify.api.payment.service.PSPSimWebhookVerifier;
import com.kartify.api.payment.service.PaymongoEventParser;
import com.kartify.api.payment.service.PaymongoWebhookVerifier;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

  private static final Logger log = LoggerFactory.getLogger(PaymentWebhookController.class);

  private final PaymongoWebhookVerifier verifier;
  private final PaymongoEventParser parser;
  private final PaymentService paymentService;
  private final PSPSimEventParser pspSimEventParser;
  private final PSPSimWebhookVerifier pspSimWebhookVerifier;

  public PaymentWebhookController(
    PaymongoWebhookVerifier verifier,
    PaymongoEventParser parser,
    PaymentService paymentService,
    PSPSimEventParser pspSimEventParser,
    PSPSimWebhookVerifier pspSimWebhookVerifier
  ) {
    this.verifier = verifier;
    this.parser = parser;
    this.paymentService = paymentService;
    this.pspSimEventParser = pspSimEventParser;
    this.pspSimWebhookVerifier = pspSimWebhookVerifier;
  }


  @PostMapping("/paymongo")
  public ResponseEntity<Void> handle(@RequestBody String rawBody, @RequestHeader(value = "Paymongo-Signature", required = false) String signature) {

    if (!verifier.isValid(rawBody, signature)) {
      log.warn("PayMongo webhook invalid: {}", rawBody);
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    parser.parseLinkPaid(rawBody).ifPresent(event -> {
      paymentService.markPaid(
        event.paymentLinkId(), 
        BigDecimal.valueOf(event.amountCentavos(), 2), 
        event.paidAt(), 
        rawBody
      );
    });

    log.info("PayMongo webhook received: {}", rawBody);   // temporary
    return ResponseEntity.ok().build();
  }


  @PostMapping("/pspsim")
  public ResponseEntity<Void> handlePspsim(@RequestBody String rawBody, @RequestHeader(value = "X-Webhook-Signature", required = false) String signature) {

    if (!pspSimWebhookVerifier.isValid(rawBody, signature)) {
      log.warn("PSPSim webhook invalid: {}", rawBody);
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    pspSimEventParser.parseLinkPaid(rawBody).ifPresent(event -> {
      paymentService.markPaid(
        event.paymentLinkId(), 
        BigDecimal.valueOf(event.amountCentavos(), 2), 
        event.paidAt(), 
        rawBody
      );
    });

    log.info("PSPSim webhook received: {}", rawBody);   // temporary
    return ResponseEntity.ok().build();
  }

}
