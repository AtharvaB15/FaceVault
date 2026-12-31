package com.facevault.events.service;

import com.facevault.events.dto.DetectedFaces;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;

@Component
public class FaceClient {
        private record FacesResult(int count, List<DetectedFaces> faces){}

        private final RestClient restClient;

        public FaceClient(@Value("${app.face-service.url}") String url){
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(Duration.ofSeconds(2));
            factory.setReadTimeout(Duration.ofSeconds(30));
            this.restClient = RestClient.builder().baseUrl(url).requestFactory(factory).build();
        }
        public List<DetectedFaces> detectedFaces(Resource image){
            LinkedMultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
            form.add("file", image);
            try {
                return restClient.post()
                        .uri("/faces")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(form)
                        .retrieve()
                        .body(FacesResult.class)
                        .faces();
            } catch (ResourceAccessException e){
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Face service is unavailable", e);
            } catch (RestClientException e){
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Photo could not be processed", e);
            }
        }
    }

