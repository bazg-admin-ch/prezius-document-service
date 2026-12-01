package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("chartera-mock")
@Service
@Slf4j
public class MockDocboxDocumentCreationRestAdapter implements RenderAndUploadDocumentPort, UploadDocumentPort {

    @Override
    public void forHallmarkingCostSummaryDocument(final HallmarkingCostSummaryDocumentInput input) {
        log.info("Mock 'forHallmarkingCostSummaryDocument' for order {}", input.billingDetails().orderBusinessId());
    }

    @Override
    public void forAnalysisCostSummaryDocument(final AnalysisCostSummaryDocumentInput input) {
        log.info("Mock 'forAnalysisCostSummaryDocument' for order {}", input.billingDetails().orderBusinessId());

    }

    @Override
    public void forHallmarkingIdentificationDocument(final HallmarkingIdentificationDocumentInput input) {
        log.info("Mock 'forHallmarkingIdentificationDocument' for order {}", input.order().orderBusinessId());
    }

    @Override
    public void forAnalysisIdentificationDocument(final AnalysisIdentificationDocumentInput input) {
        log.info("Mock 'forAnalysisIdentificationDocument' for order {}", input.order().orderBusinessId());
    }

    @Override
    public void forRegistrationDocument(final RegistrationDocumentInput input) {
        log.info("Mock 'forRegistrationDocument' with technicalId {} and businessId {} in language {}",
                 input.registration().id(), input.registration().businessId(), input.locale().getLanguage());
    }

    @Override
    public void forCertificateDocument(final CertificateDocumentInput input) {
        log.info("Mock 'forCertificateDocument' with technicalId {} and businessId {} in language {}",
                 input.registration().id(), input.registration().businessId(), input.locale().getLanguage());
    }

    @Override
    public void upload(final UploadDocumentPort.Input input) {
        log.info("Mock publish document of type {} and sourceId {}", input.documentType(), input.sourceId());
    }
}
