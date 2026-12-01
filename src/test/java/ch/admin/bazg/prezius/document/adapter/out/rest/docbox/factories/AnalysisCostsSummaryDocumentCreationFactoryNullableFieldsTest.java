package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBillingGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBillingPositionGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.services.DocumentUtils;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class AnalysisCostsSummaryDocumentCreationFactoryNullableFieldsTest {

    private final AnalysisBillingGenerator billingGenerator = new AnalysisBillingGenerator();
    private final AnalysisBillingPositionGenerator billingPositionGenerator = new AnalysisBillingPositionGenerator();

    @Test
    void createDocucomType_whenClientReferenceIsNull_thenXmlMarshallingSucceeds() {
        final var billing = billingGenerator.generate(b -> b
                .clientReference(null)
                .billingPositions(List.of(billingPositionGenerator.generate())));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();

        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        final DocucomType docucomType = factory.createDocucomType();

        assertThat(docucomType).isNotNull();
        final List<AnalysisPositionType> positions = docucomType.getOrder().getDocument().getTopics()
                .getPrezius().getCostsSummary().getAnalysisPositions().getAnalysisPosition();
        assertThat(positions).isNotEmpty();
        positions.forEach(pos -> assertThat(pos.getClientReference()).isEqualTo(""));

        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void createDocucomType_whenClientReferenceIsNotNull_thenOriginalValueIsPreserved() {
        final var billing = billingGenerator.generate(b -> b
                .clientReference("REF-ABC-123")
                .billingPositions(List.of(billingPositionGenerator.generate())));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();

        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        final DocucomType docucomType = factory.createDocucomType();

        final List<AnalysisPositionType> positions = docucomType.getOrder().getDocument().getTopics()
                .getPrezius().getCostsSummary().getAnalysisPositions().getAnalysisPosition();
        assertThat(positions).isNotEmpty();
        positions.forEach(pos -> assertThat(pos.getClientReference()).isEqualTo("REF-ABC-123"));

        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void getBase64EncodedRawDocument_whenClientReferenceIsNull_thenSucceeds() throws DocumentException {
        final var billing = billingGenerator.generate(b -> b
                .clientReference(null)
                .billingPositions(List.of(billingPositionGenerator.generate(), billingPositionGenerator.generate())));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();

        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZK,
                billing,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        final DocucomType docucomType = factory.createDocucomType();
        final String base64EncodedDocument = DocumentUtils.getBase64EncodedRawDocument(docucomType);

        assertThat(base64EncodedDocument).isNotNull().isNotEmpty();
    }
}
