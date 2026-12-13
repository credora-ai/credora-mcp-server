package io.credora.credoramcpserver.tool;

import java.util.HashMap;
import java.util.Map;

import io.credora.credoramcpserver.config.BearerTokenInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
class CredoraClient {

    private final RestClient rest;
    private final String baseUrl;

    public CredoraClient(RestClient.Builder builder,
                         BearerTokenInterceptor bearerTokenInterceptor,
                         @Value("${credora.core.base-url}") String baseUrl) {
        this.rest = builder.requestInterceptor(bearerTokenInterceptor).build();
        this.baseUrl = baseUrl;
    }

    public Request request(String path) {
        return new Request(UriComponentsBuilder.fromUriString(baseUrl).path("/api/v1").path(path));
    }

    public Request request(String path, long id) {
        Request request = request(path);
        request.values.put("id", id);
        return request;
    }

    public class Request {
        private final UriComponentsBuilder uri;
        private final Map<String, Object> values = new HashMap<>();

        Request(UriComponentsBuilder uri) {
            this.uri = uri;
        }

        Request param(String name, Object value) {
            if (value != null) {
                uri.queryParam(name, "{" + name + "}");
                values.put(name, value);
            }
            return this;
        }

        String get() {

            var url = uri.encode().buildAndExpand(values).toUri();
            try {
                return rest.get().uri(url)
                        .retrieve()
                        .body(String.class);
            } catch (RestClientResponseException ex) {
                throw new IllegalStateException("Credora Core returned HTTP " + ex.getStatusCode().value());
            } catch (RestClientException ex) {
                throw new IllegalStateException("Could not retrieve data from Credora Core");
            }
        }
    }
}
