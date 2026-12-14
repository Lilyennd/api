package cl.liquidadora.api.service;

import cl.transbank.webpay.webpayplus.WebpayPlus;
import cl.transbank.webpay.webpayplus.responses.WebpayPlusTransactionCommitResponse;
import cl.transbank.webpay.webpayplus.responses.WebpayPlusTransactionCreateResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WebpayService {

    @Value("${webpay.commerce-code}")
    private String commerceCode;

    @Value("${webpay.api-key}")
    private String apiKey;

    @Value("${webpay.return-url}")
    private String returnUrl;

    private WebpayPlus.Transaction transaction;

    @PostConstruct
    public void init() {
        // Configura el SDK en modo pruebas (Integración)
        this.transaction = WebpayPlus.Transaction.buildForIntegration(commerceCode, apiKey);
    }

    // 1. Pide a Transbank un token y la URL del formulario de pago
    public WebpayPlusTransactionCreateResponse iniciarPago(String buyOrder, String sessionId, double amount) throws Exception {
        return transaction.create(buyOrder, sessionId, amount, returnUrl);
    }

    // 2. Confirma con Transbank el resultado final del pago
    public WebpayPlusTransactionCommitResponse confirmarPago(String token) throws Exception {
        return transaction.commit(token);
    }
}