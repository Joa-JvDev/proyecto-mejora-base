package com.maczanita.sb_mzct.client;

import com.maczanita.sb_mzct.dto.response.DniResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class DniApiClient {

    private final WebClient dniWebClient;

    public DniResponse consultar(String dni) {
        return dniWebClient.get()
                .uri(uri -> uri.path("/dni")
                        .queryParam("numero", dni)
                        .build())
                .retrieve()
                .bodyToMono(DniResponse.class)
                .block();
    }
}

