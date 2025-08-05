package Evercare_CafeteriaApp.Config;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class PaystackConfig {

    @Value("${paystack.secretKey}")
    private String paystackSecretKey;

    @Value("${paystack.publicKey}")
    private String paystackPublicKey;

    @Value("${paystack.baseUrl:https://api.paystack.co}") // Default value provided
    private String paystackBaseUrl;

    public String getPaystackSecretKey() {
        return paystackSecretKey;
    }

    public void setPaystackSecretKey(String paystackSecretKey) {
        this.paystackSecretKey = paystackSecretKey;
    }

    public String getPaystackPublicKey() {
        return paystackPublicKey;
    }


    public String getPaystackBaseUrl() {
        return paystackBaseUrl;
    }



    @Bean
    public RestTemplate paystackRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add(new ClientHttpRequestInterceptor() {
            @Override
            public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
                request.getHeaders().set("Authorization", "Bearer " + paystackSecretKey);
                request.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                return execution.execute(request, body);
            }
        });
        return restTemplate;
    }

    @Bean
    public WebClient paystackWebClient() {
        return WebClient.builder()
                .baseUrl(paystackBaseUrl)
                .defaultHeader("Authorization", "Bearer " + paystackSecretKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}