package ch.admin.bazg.prezius.document.adapter.out.rest.chartera;

import ch.admin.bazg.prezius.document.application.ports.out.GetCharteraOutputDeeplinkPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Profile("!chartera-mock")
@RequiredArgsConstructor
class CharteraOutputDeeplinkAdapter implements GetCharteraOutputDeeplinkPort {

    private final CharteraOutputProperties charteraOutputProperties;

    @Override
    public String getDocumentDeeplink(final String sourceId, final String documentTypeId) {
        return UriComponentsBuilder.fromUriString(charteraOutputProperties.uiBaseUrl())
                                   .path("/output/deeplink/documents")
                                   .queryParam("sourceId", sourceId)
                                   .queryParam("docTypeId", documentTypeId)
                                   .build()
                                   .toUriString();
    }
}
