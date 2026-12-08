package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
import lombok.Builder;

import java.time.LocalDate;
import java.util.Locale;

@SuppressWarnings("java:S6218") /* warning says that equals method might not work with byte[], but we do not need it for Port Inputs */
public interface RenderAndUploadDocumentPort {

    void forRegistrationDocument(RegistrationDocumentInput input);

    void forCertificateDocument(CertificateDocumentInput input);

    void forHallmarkingCostSummaryDocument(HallmarkingCostSummaryDocumentInput input);

    void forAnalysisCostSummaryDocument(AnalysisCostSummaryDocumentInput input);

    void forHallmarkingIdentificationDocument(HallmarkingIdentificationDocumentInput input);

    void forAnalysisIdentificationDocument(AnalysisIdentificationDocumentInput input);

    @Builder
    record AnalysisCostSummaryDocumentInput(
            AnalysisBilling billingDetails,
            BusinessPartner businessPartner,
            BusinessPartner intermediaryBusinessPartner
    ) {}

    @Builder
    record HallmarkingCostSummaryDocumentInput(
            HallmarkingBilling billingDetails,
            BusinessPartner businessPartner,
            BusinessPartner intermediaryBusinessPartner
    ) {}

    @Builder
    record RegistrationDocumentInput(
            Registration registration,
            BusinessPartner businessPartner,
            byte[] registrationImageAsBase64Bytes,
            Locale locale,
            ApplicationType applicationType
    ) {
    }

    @Builder
    record CertificateDocumentInput(
            Registration registration,
            BusinessPartner businessPartner,
            byte[] registrationImageAsBase64Bytes,
            Locale locale,
            String sourceId,
            ApplicationType applicationType,
            RegistrationChangeType changeType,
            LocalDate changeDate
    ) {}

    record HallmarkingIdentificationDocumentInput(
            HallmarkingOrder order,
            BusinessPartner businessPartner,
            BusinessPartner intermediaryBusinessPartner
    ) {
    }

    record AnalysisIdentificationDocumentInput(
            AnalysisOrder order,
            BusinessPartner businessPartner,
            BusinessPartner intermediaryBusinessPartner
    ) {
    }
}
