package th.or.bdi.fund.service.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;
import th.or.bdi.fund.service.external.dto.DBDApiDtos.ProfileRequest;
import th.or.bdi.fund.service.external.dto.DBDApiDtos.ValidateTokenResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class DBDApiService {

    private final RestTemplate restTemplate;
    private final DBDTokenCacheService tokenCacheService;
    private final ObjectMapper objectMapper;

    @Value("${external.dbd.api.base-url}")
    private String baseUrl;

    @Value("${external.dbd.api.consumer-key}")
    private String consumerKey;

    @Value("${external.dbd.api.consumer-secret}")
    private String consumerSecret;

    @Value("${external.dbd.api.agent-id}")
    private String agentId;

    @Value("${external.dbd.api.auth.endpoint}")
    private String authEndpoint;

    @Value("${external.dbd.api.profile.endpoint}")
    private String profileEndpoint;

    /**
     * ดึง token จาก external API และ cache ไว้
     * จะเรียก endpoint นี้เมื่อ token หมดอายุหรือไม่มี token
     * 
     * @return token ที่ได้จาก external API
     */
    public String getToken() {
        // ตรวจสอบว่า token ยังใช้ได้หรือไม่
        String cachedToken = tokenCacheService.getToken();
        if (cachedToken != null) {
            log.debug("Using cached token");
            return cachedToken;
        }

        // ถ้า token หมดอายุหรือไม่มี ให้เรียก endpoint เพื่อขอ token ใหม่
        log.info("Token expired or not available. Requesting new token from external API");
        return fetchNewToken();
    }

    /**
     * เรียก external API เพื่อขอ token ใหม่
     * 
     * @return token ที่ได้จาก external API
     */
    private String fetchNewToken() {
        try {
            String url = baseUrl + authEndpoint;
            log.info("Calling external API for token: {}", url);

            HttpHeaders headers = new HttpHeaders();
            // application/x-www-form-urlencoded; charset=utf-8
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.add("Consumer-Key", consumerKey);

            String urlWithQueryParams = UriComponentsBuilder.fromUriString(url)
                    .queryParam("ConsumerSecret", consumerSecret)
                    .queryParam("AgentID", agentId)
                    .toUriString();

            log.info("URL with query params: {}", urlWithQueryParams);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<ValidateTokenResponse> response = restTemplate.exchange(
                    urlWithQueryParams,
                    HttpMethod.GET,
                    entity,
                    ValidateTokenResponse.class);

            ValidateTokenResponse responseBody = response.getBody();
            if (responseBody == null || responseBody.getResult() == null) {
                throw new BaseInternalServerErrorException(
                        "Failed to get token from external API: Response body is null or token is missing");
            }

            String token = responseBody.getResult();
            // Cache token
            tokenCacheService.setToken(token);

            log.info("Successfully obtained token from external API");
            return token;

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("Error calling external API for token: {}", e.getMessage(), e);
            throw new BaseInternalServerErrorException(
                    "Failed to get token from external API: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error calling external API for token", e);
            throw new BaseInternalServerErrorException(
                    "Unexpected error calling external API for token: " + e.getMessage());
        }
    }

    /**
     * ดึงข้อมูล profile จาก external API
     * จะใช้ token ที่ cached ไว้อัตโนมัติ
     * 
     * @return ProfileResponse จาก external API (response ตามที่ external API ส่งมา)
     */
    public Object getProfile(String organizationJuristicID) {
        try {
            String url = baseUrl + profileEndpoint;
            log.info("Calling external API for profile: {}", url);

            // ดึง token (จะ cache อัตโนมัติ)
            String token = getToken();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Consumer-Key", consumerKey);
            headers.add("Token", token);

            ProfileRequest requestBody = ProfileRequest.builder()
                    .organizationJuristicID(organizationJuristicID)
                    .build();

            HttpEntity<ProfileRequest> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Object> response = restTemplate.exchange(
                    url, HttpMethod.POST, requestEntity, Object.class);

            log.info("Successfully obtained profile from external API. Status: {}", response.getStatusCode());
            return response.getBody();

        } catch (HttpClientErrorException e) {
            // ถ้าได้รับ 401 Unauthorized อาจเป็นเพราะ token หมดอายุ
            if (e.getStatusCode().value() == 401) {
                log.warn("Received 401 Unauthorized. Clearing token cache and retrying...");
                tokenCacheService.clearToken();
                // Retry once
                return getProfile(organizationJuristicID);
            }

            // ถ้า external API ส่ง error response body มาก็ parse และ return
            log.warn("Received error response from external API: {} - {}", e.getStatusCode(), e.getMessage());
            try {
                String responseBody = e.getResponseBodyAsString();
                if (responseBody != null && !responseBody.isEmpty()) {
                    Object errorResponse = objectMapper.readValue(responseBody, Object.class);
                    if (errorResponse != null) {
                        log.info("Returning error response from external API");
                        return errorResponse;
                    }
                }
            } catch (Exception parseException) {
                log.debug("Could not parse error response body: {}", parseException.getMessage());
            }

            // ถ้า parse ไม่ได้ ให้ return null หรือ empty response
            log.warn("Returning null response as external API error could not be parsed");
            return null;

        } catch (HttpServerErrorException e) {
            // ถ้า external API ส่ง error response body มาก็ parse และ return
            log.warn("Received server error response from external API: {} - {}", e.getStatusCode(), e.getMessage());
            try {
                String responseBody = e.getResponseBodyAsString();
                if (responseBody != null && !responseBody.isEmpty()) {
                    Object errorResponse = objectMapper.readValue(responseBody, Object.class);
                    if (errorResponse != null) {
                        log.info("Returning error response from external API");
                        return errorResponse;
                    }
                }
            } catch (Exception parseException) {
                log.debug("Could not parse error response body: {}", parseException.getMessage());
            }

            // ถ้า parse ไม่ได้ ให้ return null หรือ empty response
            log.warn("Returning null response as external API error could not be parsed");
            return null;

        } catch (Exception e) {
            log.error("Unexpected error calling external API for profile: {}", e.getMessage(), e);
            return null;
        }
    }
}
