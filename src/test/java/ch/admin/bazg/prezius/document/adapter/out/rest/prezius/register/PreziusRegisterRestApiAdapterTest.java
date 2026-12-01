package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.register;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.register.publicapi.client.api.GetRegistrationPublicApiApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusRegisterRestApiAdapterTest {

    @Mock
    private RestClient restClient;
    @Mock
    private GetRegistrationPublicApiApi getRegistrationPublicApiApi;
    @Mock
    private PreziusRegisterRegistrationMapper mapper;
    @Mock
    @SuppressWarnings("rawtypes")
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    @SuppressWarnings("rawtypes")
    private RestClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private RestClient.ResponseSpec responseSpec;

    @Test
    void getById_whenApiReturns404_thenThrowPreziusNotFoundException() {
        final PreziusRegisterRestApiAdapter adapterUnderTest = new PreziusRegisterRestApiAdapter(restClient, getRegistrationPublicApiApi, mapper);
        final String registrationId = UUID.randomUUID().toString();
        when(getRegistrationPublicApiApi.getRegistrationById(UUID.fromString(registrationId))).thenThrow(
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", new HttpHeaders(), null, null)
        );

        assertThatThrownBy(() -> adapterUnderTest.getById(registrationId))
                .isInstanceOf(PreziusNotFoundException.class)
                .hasMessageContaining("Registration with id %s could not be found".formatted(registrationId));
        verifyNoInteractions(mapper);
    }

    @Test
    void getById_whenApiReturnsOtherError_thenRethrow() {
        final PreziusRegisterRestApiAdapter adapterUnderTest = new PreziusRegisterRestApiAdapter(restClient, getRegistrationPublicApiApi, mapper);
        final String registrationId = UUID.randomUUID().toString();
        final RestClientResponseException exception = HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                new HttpHeaders(),
                null,
                null
        );
        when(getRegistrationPublicApiApi.getRegistrationById(UUID.fromString(registrationId))).thenThrow(exception);

        assertThatThrownBy(() -> adapterUnderTest.getById(registrationId))
                .isInstanceOf(RestClientResponseException.class)
                .isSameAs(exception);
        verifyNoInteractions(mapper);
    }

    @Test
    @SuppressWarnings("unchecked")
    void downloadImage_whenSuccessful_thenReturnImageBytes() {
        final PreziusRegisterRestApiAdapter adapterUnderTest = new PreziusRegisterRestApiAdapter(restClient, getRegistrationPublicApiApi, mapper);
        final String url = "http://localhost:8690/prezius-register/public-api/mark-images/RESPONSIBILITY_MARK/368";
        final byte[] expectedBytes = new byte[]{1, 2, 3};
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(url)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(byte[].class)).thenReturn(expectedBytes);

        final byte[] result = adapterUnderTest.downloadImage(url);

        assertThat(result).isSameAs(expectedBytes);
    }

    @Test
    @SuppressWarnings("unchecked")
    void downloadImage_whenRestClientThrows_thenPropagateException() {
        final PreziusRegisterRestApiAdapter adapterUnderTest = new PreziusRegisterRestApiAdapter(restClient, getRegistrationPublicApiApi, mapper);
        final String url = "http://localhost:8690/prezius-register/public-api/mark-images/RESPONSIBILITY_MARK/368";
        final RestClientResponseException exception = HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", new HttpHeaders(), null, null
        );
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(url)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(byte[].class)).thenThrow(exception);

        assertThatThrownBy(() -> adapterUnderTest.downloadImage(url))
                .isInstanceOf(RestClientResponseException.class)
                .isSameAs(exception);
    }
}
