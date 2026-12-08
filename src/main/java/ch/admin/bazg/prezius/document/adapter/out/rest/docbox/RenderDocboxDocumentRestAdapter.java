package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DistributionChannel;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DocDto;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.AnalysisCostsSummaryDocumentCreationFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.CertificateDocumentCreationFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.HallmarkingCostsSummaryDocumentCreationFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.PreziusAnalysisOrderIdentificationDocumentCreationFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.PreziusHallmarkingOrderIdentificationDocumentCreationFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.RegistrationDocumentCreationFactory;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.services.DocumentUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;

@Profile("!chartera-mock")
@Component
@RequiredArgsConstructor
@Slf4j
class RenderDocboxDocumentRestAdapter implements RenderAndUploadDocumentPort {

    @Qualifier("docboxAdapterServiceRestClient")
    private final RestClient restClient;

    private final DocboxRestProperties docboxRestProperties;

    private final ObjectMapper objectMapper;

    private static final String DOCUMENT_CREATION_ENDPOINT_PATH = "/docbox-adapter-service/api/v1/documents/{doc-type-id}/{source-id}";

    @Override
    public void forHallmarkingCostSummaryDocument(final HallmarkingCostSummaryDocumentInput input) {
        final var docBoxDocumentTypeId = this.extractDocBoxDocumentTypeId(DocumentType.COST_SUMMARY, input.billingDetails().office());
        final String documentLanguage = this.extractLanguage(input.businessPartner());
        final var documentFactory = new HallmarkingCostsSummaryDocumentCreationFactory(
                docBoxDocumentTypeId,
                input.billingDetails(),
                input.businessPartner(),
                input.intermediaryBusinessPartner(),
                docboxRestProperties.sourceEnvironment(),
                documentLanguage
        );

        final var docDto = DocDto.builder()
                                 .authorizationKeys(this.extractAuthorizationKeys(input.businessPartner(), input.intermediaryBusinessPartner()))
                                 .correlationId(input.billingDetails().orderBusinessId())
                                 .distributionChannel(DistributionChannel.ONLINE)
                                 .rawDocument(DocumentUtils.getBase64EncodedRawDocument(documentFactory.createDocucomType()))
                                 .language(documentLanguage)
                                 .sourceCreatedAt(ZonedDateTime.now())
                                 .build();

        createDocument(docDto, docBoxDocumentTypeId, input.billingDetails().orderBusinessId());
    }

    @Override
    public void forAnalysisCostSummaryDocument(final AnalysisCostSummaryDocumentInput input) {
        final var docBoxDocumentTypeId = this.extractDocBoxDocumentTypeId(DocumentType.COST_SUMMARY, input.billingDetails().office());
        final String documentLanguage = this.extractLanguage(input.businessPartner());
        final var documentFactory = new AnalysisCostsSummaryDocumentCreationFactory(
                docBoxDocumentTypeId,
                input.billingDetails(),
                input.businessPartner(),
                input.intermediaryBusinessPartner(),
                docboxRestProperties.sourceEnvironment(),
                documentLanguage
        );
        final var docDto = DocDto.builder()
                                 .authorizationKeys(this.extractAuthorizationKeys(input.businessPartner(), input.intermediaryBusinessPartner()))
                                 .correlationId(input.billingDetails().orderBusinessId())
                                 .distributionChannel(DistributionChannel.ONLINE)
                                 .rawDocument(DocumentUtils.getBase64EncodedRawDocument(documentFactory.createDocucomType()))
                                 .language(documentLanguage)
                                 .sourceCreatedAt(ZonedDateTime.now())
                                 .build();

        createDocument(docDto, docBoxDocumentTypeId, input.billingDetails().orderBusinessId());
    }

    @Override
    public void forHallmarkingIdentificationDocument(final HallmarkingIdentificationDocumentInput input) {
        final var docBoxDocumentTypeId = this.extractDocBoxDocumentTypeId(DocumentType.HALLMARKING_IDENTIFICATION_DOCUMENT, input.order().office());
        final String documentLanguage = this.extractLanguage(input.businessPartner());
        final var documentFactory = new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                docBoxDocumentTypeId, input.order(), input.businessPartner(), input.intermediaryBusinessPartner(),
                docboxRestProperties.sourceEnvironment(), documentLanguage);
        final var sourceId = input.order().orderBusinessId();
        final var docDto = DocDto.builder()
                                 .authorizationKeys(this.extractAuthorizationKeys(input.businessPartner(), input.intermediaryBusinessPartner()))
                                 .correlationId(sourceId)
                                 .distributionChannel(DistributionChannel.ONLINE)
                                 .rawDocument(DocumentUtils.getBase64EncodedRawDocument(documentFactory.createDocucomType()))
                                 .language(documentLanguage)
                                 .sourceCreatedAt(ZonedDateTime.now())
                                 .build();
        this.createDocument(docDto, docBoxDocumentTypeId, sourceId);
    }

    @Override
    public void forAnalysisIdentificationDocument(final AnalysisIdentificationDocumentInput input) {
        final var docBoxDocumentTypeId = this.extractDocBoxDocumentTypeId(DocumentType.ANALYSIS_IDENTIFICATION_DOCUMENT, input.order().office());
        final String documentLanguage = this.extractLanguage(input.businessPartner());
        final var documentFactory = new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                docBoxDocumentTypeId, input.order(), input.businessPartner(), input.intermediaryBusinessPartner(),
                docboxRestProperties.sourceEnvironment(), documentLanguage);
        final DocucomType docucomType = documentFactory.createDocucomType();
        final var sourceId = input.order().orderBusinessId();
        final var docDto = DocDto.builder()
                                 .authorizationKeys(this.extractAuthorizationKeys(input.businessPartner(), input.intermediaryBusinessPartner()))
                                 .correlationId(sourceId)
                                 .distributionChannel(DistributionChannel.ONLINE)
                                 .rawDocument(DocumentUtils.getBase64EncodedRawDocument(docucomType))
                                 .language(documentLanguage)
                                 .sourceCreatedAt(ZonedDateTime.now())
                                 .build();
        this.createDocument(docDto, docBoxDocumentTypeId, sourceId);
    }

    @Override
    public void forRegistrationDocument(final RegistrationDocumentInput input) {
        final var docTyp = PreziusDocumentTypeEnum.IPMBB;
        final var documentFactory = new RegistrationDocumentCreationFactory(
                input.registration(),
                input.applicationType(),
                input.businessPartner(),
                input.registrationImageAsBase64Bytes(),
                input.locale(),
                docboxRestProperties.sourceEnvironment()
        );
        final var docDto = DocDto.builder()
                                 .authorizationKeys(Set.of(input.registration().businessId()))
                                 .correlationId(input.registration().businessId())
                                 .accessCode(input.registration().businessId())
                                 .distributionChannel(DistributionChannel.ONLINE)
                                 .rawDocument(DocumentUtils.getBase64EncodedRawDocument(documentFactory.createDocucomType()))
                                 .language(input.locale().getLanguage().toUpperCase())
                                 .sourceCreatedAt(ZonedDateTime.now())
                                 .build();

        createDocument(docDto, docTyp, input.registration().getDocumentId(input.locale()));
    }

    @Override
    public void forCertificateDocument(final CertificateDocumentInput input) {
        final var documentFactory = new CertificateDocumentCreationFactory(
                input.registration(),
                input.businessPartner(),
                input.applicationType(),
                input.registrationImageAsBase64Bytes(),
                input.locale(),
                input.sourceId(),
                docboxRestProperties.sourceEnvironment(),
                input.changeType(),
                input.changeDate()
        );
        final var docDto = DocDto.builder()
                                 .authorizationKeys(Set.of(input.businessPartner().id()))
                                 .correlationId(input.registration().businessId())
                                 .distributionChannel(DistributionChannel.ONLINE)
                                 .rawDocument(DocumentUtils.getBase64EncodedRawDocument(documentFactory.createDocucomType()))
                                 .language(input.locale().getLanguage().toUpperCase())
                                 .sourceCreatedAt(ZonedDateTime.now())
                                 .build();
        createDocument(docDto, PreziusDocumentTypeEnum.MBBLB, input.sourceId());
    }

    @Retryable
    private void createDocument(final DocDto docDto, final PreziusDocumentTypeEnum docType, final String sourceId) {
        if (log.isDebugEnabled()) {
            log.debug(objectMapper.writeValueAsString(docDto));
        }
        restClient
                .put()
                .uri(DOCUMENT_CREATION_ENDPOINT_PATH, docType.name(), sourceId)
                .body(docDto)
                .retrieve()
                .body(Void.class);

        log.info("Document created for sourceId {} and docType {}", sourceId, docType);

    }

    private Set<String> extractAuthorizationKeys(final BusinessPartner businessPartner, final BusinessPartner intermediaryBusinessPartner) {
        final Set<String> authorizationKeys = new HashSet<>();
        authorizationKeys.add(businessPartner.id());
        if (intermediaryBusinessPartner != null && intermediaryBusinessPartner.id() != null) {
            authorizationKeys.add(intermediaryBusinessPartner.id());
        }
        return authorizationKeys;
    }

    private String extractLanguage(final BusinessPartner businessPartner) {
        return businessPartner.correspondenceLanguage() != null ? businessPartner.correspondenceLanguage() : "DE";
    }

    private PreziusDocumentTypeEnum extractDocBoxDocumentTypeId(final DocumentType documentType, final ControlOffice controlOffice) {
        final String documentTypeCode = controlOffice.getTenant() == Tenant.NE ? documentType.getNeCode() : documentType.getBazgCode();
        return PreziusDocumentTypeEnum.valueOf(documentTypeCode);
    }
}
