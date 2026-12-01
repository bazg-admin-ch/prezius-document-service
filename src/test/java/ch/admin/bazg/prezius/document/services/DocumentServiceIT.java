package ch.admin.bazg.prezius.document.services;

import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.MockDocboxDocumentCreationRestAdapter;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingOrdersPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrderGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.testenvironment.mocks.ITMockConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_DOCBOX;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_NOTIFICATION;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.TEST_PROFIL;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ActiveProfiles({TEST_PROFIL, MOCK_JEAPRESTCLIENT, MOCK_DOCBOX, MOCK_NOTIFICATION})
@SpringBootTest(classes = ITMockConfiguration.class, properties = {"kafka.enable=false"})
class DocumentServiceIT {

    @MockitoBean
    private GetHallmarkingOrdersPort preziusOrderApiService;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @MockitoBean
    private MockDocboxDocumentCreationRestAdapter mockDocboxDocumentCreationRestAdapter;
    @MockitoBean
    private GetAnalysisOrderPort getAnalysisOrderPort;

    @Autowired
    private DocumentService serviceUnderTest;

    @Test
    void createPreziusIdentificationDocument() {
        final HallmarkingOrderGenerator hallmarkingOrderGenerator = new HallmarkingOrderGenerator();
        final HallmarkingOrder hallmarkingOrder = hallmarkingOrderGenerator.generate();
        when(preziusOrderApiService.getOrderById(any(UUID.class))).thenReturn(hallmarkingOrder);

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(any(String.class))).thenReturn(Optional.of(businessPartner));

        assertDoesNotThrow(() -> this.serviceUnderTest.createPreziusIdentificationDocument(UUID.randomUUID(), OrderType.HALLMARKING));
    }

    @Test
    void whenOrderIsAnalysis_thenCreateAnalysisPreziusIdentificationDocument() {
        final AnalysisOrderGenerator analysisOrderGenerator = new AnalysisOrderGenerator();
        final AnalysisOrder analysisOrder = analysisOrderGenerator.generate();
        when(getAnalysisOrderPort.getById(any(UUID.class))).thenReturn(analysisOrder);

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();

        when(getBusinessPartnerPort.getById(any(String.class))).thenReturn(Optional.of(businessPartner));

        assertDoesNotThrow(() -> this.serviceUnderTest.createPreziusIdentificationDocument(UUID.randomUUID(), OrderType.ANALYSIS));
    }

}
