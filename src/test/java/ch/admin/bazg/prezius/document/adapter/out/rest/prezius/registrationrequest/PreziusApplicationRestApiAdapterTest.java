package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.registrationrequest;

import ch.admin.bazg.prezius.application.publicapi.client.api.GetApplicationApi;
import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationApplicationDto;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationRestApiAdapterTest {

    @Mock
    private GetApplicationApi getApplicationApi;

    @Test
    void getApplicationType_whenApplicationTypeIsPresentInDto_thenMapToDomainEnum() {
        final PreziusApplicationRestApiAdapter adapterUnderTest = new PreziusApplicationRestApiAdapter(getApplicationApi);
        final UUID applicationId = UUID.randomUUID();
        final RegistrationApplicationDto dto = new RegistrationApplicationDto();
        dto.setApplicationType(ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationType.NEW_REGISTRATION);
        when(getApplicationApi.getApplication(applicationId)).thenReturn(dto);

        assertThat(adapterUnderTest.getApplicationType(applicationId)).isEqualTo(ApplicationType.NEW_REGISTRATION);
    }

    @Test
    void getApplicationType_whenApplicationTypeIsNull_thenReturnNull() {
        final PreziusApplicationRestApiAdapter adapterUnderTest = new PreziusApplicationRestApiAdapter(getApplicationApi);
        final UUID applicationId = UUID.randomUUID();
        final RegistrationApplicationDto dto = new RegistrationApplicationDto();
        dto.setApplicationType(null);
        when(getApplicationApi.getApplication(applicationId)).thenReturn(dto);

        assertThat(adapterUnderTest.getApplicationType(applicationId)).isNull();
    }

    @Test
    void getApplicationType_whenApiReturns404_thenThrowPreziusNotFoundException() {
        final PreziusApplicationRestApiAdapter adapterUnderTest = new PreziusApplicationRestApiAdapter(getApplicationApi);
        final UUID applicationId = UUID.randomUUID();
        when(getApplicationApi.getApplication(applicationId)).thenThrow(
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", new HttpHeaders(), null, null)
        );

        assertThatThrownBy(() -> adapterUnderTest.getApplicationType(applicationId))
                .isInstanceOf(PreziusNotFoundException.class)
                .hasMessageContaining("Application %s not found".formatted(applicationId));
    }

    @Test
    void getApplicationType_whenApiReturnsOtherError_thenRethrow() {
        final PreziusApplicationRestApiAdapter adapterUnderTest = new PreziusApplicationRestApiAdapter(getApplicationApi);
        final UUID applicationId = UUID.randomUUID();
        final RestClientResponseException exception = HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                new HttpHeaders(),
                null,
                null
        );
        when(getApplicationApi.getApplication(applicationId)).thenThrow(exception);

        assertThatThrownBy(() -> adapterUnderTest.getApplicationType(applicationId))
                .isInstanceOf(RestClientResponseException.class)
                .isSameAs(exception);
    }

    @Test
    void mapApplicationType_whenApiTypeUsesKnownNames_thenMapToDomainEnum() {
        final PreziusApplicationRestApiAdapter adapterUnderTest = new PreziusApplicationRestApiAdapter(getApplicationApi);

        assertThat(adapterUnderTest.mapApplicationType(ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationType.NEW_REGISTRATION)).isEqualTo(ApplicationType.NEW_REGISTRATION);
        assertThat(adapterUnderTest.mapApplicationType(ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationType.RENEWAL)).isEqualTo(ApplicationType.RENEWAL);
        assertThat(adapterUnderTest.mapApplicationType(ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationType.DELETION)).isEqualTo(ApplicationType.DELETION);
    }

    @Test
    void mapApplicationType_whenApiTypeIsNull_thenReturnNull() {
        final PreziusApplicationRestApiAdapter adapterUnderTest = new PreziusApplicationRestApiAdapter(getApplicationApi);

        assertThat(adapterUnderTest.mapApplicationType(null)).isNull();
    }
}
