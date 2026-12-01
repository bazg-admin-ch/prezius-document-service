package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.CustomerDocDto;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DistributionChannel;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

@Profile("!chartera-mock")
@Component
@RequiredArgsConstructor
@Slf4j
class UploadDocboxDocumentRestAdapter implements UploadDocumentPort {

    @Qualifier("docboxAdapterServiceRestClient")
    private final RestClient restClient;

    private static final String CUSTOMER_DOCUMENT_CREATION_ENDPOINT_PATH = "/docbox-adapter-service/api/v1/customer-documents/{doc-type-id}/{source-id}";

    @Override
    @Retryable
    public void upload(final UploadDocumentPort.Input input) {
        final String documentTypeCode = input.office().getTenant().equals(Tenant.NE) ? input.documentType().getNeCode() : input.documentType().getBazgCode();
        final PreziusDocumentTypeEnum docType = PreziusDocumentTypeEnum.valueOf(documentTypeCode);
        final CustomerDocDto docDto = CustomerDocDto.builder()
                                                    .authorizationKeys(getAuthorizationKeys(input.businessPartnerId(), input.intermediaryBusinessPartnerId()))
                                                    .correlationId(input.groupCorrelationId())
                                                    .distributionChannel(DistributionChannel.ONLINE)
                                                    .customerDocument(Base64.getEncoder().encodeToString(input.fileContent()))
                                                    .language(input.language())
                                                    .sourceCreatedAt(ZonedDateTime.now())
                                                    .build();
        createCustomerDocument(docDto, docType, input.sourceId());
    }

    private void createCustomerDocument(final CustomerDocDto document, final PreziusDocumentTypeEnum docType, final String sourceId) {
        restClient
                .put()
                .uri(CUSTOMER_DOCUMENT_CREATION_ENDPOINT_PATH, docType.name(), sourceId)
                .body(document)
                .retrieve()
                .body(Void.class);

        log.info("Customer document created for sourceId {} and docType {}", sourceId, docType);
    }

    private Set<String> getAuthorizationKeys(final String businessPartnerId, final String intermediaryBusinessPartnerId) {
        final Set<String> authorizationKeys = new HashSet<>();
        authorizationKeys.add(businessPartnerId);
        if (intermediaryBusinessPartnerId != null) {
            authorizationKeys.add(intermediaryBusinessPartnerId);
        }
        return authorizationKeys;
    }
}
