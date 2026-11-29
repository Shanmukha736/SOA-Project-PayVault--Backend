
package com.wallet.transaction.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class LedgerClient {

    private final RestTemplate restTemplate;

    public LedgerClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String createEntry(
            Long transactionId,
            Long senderWalletId,
            Long receiverWalletId,
            BigDecimal amount,
            String currency,
            String description) {

        String transactionReference = transactionId.toString();

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("transactionId", transactionReference);
        request.put("idempotencyKey", "TRANSFER-" + transactionReference);
        request.put("senderWalletId", senderWalletId);
        request.put("receiverWalletId", receiverWalletId);
        request.put("amount", amount);
        request.put("currency", currency);
        request.put("description", description);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        "http://SOA-PROJECT-LEDGER-SERVICE/ledger/transactions",
                        entity,
                        String.class
                );

        return response.getBody();
    }
}
