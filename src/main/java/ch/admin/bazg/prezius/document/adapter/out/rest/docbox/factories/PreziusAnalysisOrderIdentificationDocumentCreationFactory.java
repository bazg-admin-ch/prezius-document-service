package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.IdentificationType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.List;
import java.util.Locale;

public class PreziusAnalysisOrderIdentificationDocumentCreationFactory extends AbstractDocumentCreationFactory {

    private final AnalysisOrder analysisOrder;
    private final BusinessPartner businessPartner;
    private final BusinessPartner intermediaryBusinessPartner;
    private final PreziusDocumentTypeEnum docTypeId;
    private final String sourceEnvironment;
    private final ResourceBundleMessageSource messageSource;
    private final String language;


    public PreziusAnalysisOrderIdentificationDocumentCreationFactory(
            final PreziusDocumentTypeEnum docTypeId,
            final AnalysisOrder analysisOrder,
            final BusinessPartner businessPartner,
            final BusinessPartner intermediaryBusinessPartner,
            final DocucomSourceEnvironmentEnum sourceEnvironment,
            final String language
                                                                    ) {
        if (!docTypeId.equals(PreziusDocumentTypeEnum.ANBGB) && !docTypeId.equals(PreziusDocumentTypeEnum.ANBGK)) {
            throw new IllegalArgumentException("DocTypeId must be ANBGB or ANBGK");
        }
        this.docTypeId = docTypeId;
        this.sourceEnvironment = sourceEnvironment.name();
        this.analysisOrder = analysisOrder;
        this.businessPartner = businessPartner;
        this.intermediaryBusinessPartner = intermediaryBusinessPartner;

        this.messageSource = new ResourceBundleMessageSource();
        this.messageSource.setBasename("lang/messages");
        this.language = language;
    }

    @Override
    public PreziusDocumentTypeEnum getDocTypeId() {
        return docTypeId;
    }

    @Override
    public String getSourceEnvironment() {
        return sourceEnvironment;
    }

    @Override
    public String getSourceId() {
        return analysisOrder.orderBusinessId();
    }

    public DocucomType createDocucomType() {
        return buildDocucomType(buildMetadataType(), buildDocumentType(this.businessPartner, this.language));
    }

    @Override
    protected TopicsType buildTopicsType() {
        final TopicsType topicsType = new TopicsType();
        topicsType.setPrezius(buildPreziusType());
        return topicsType;
    }

    protected PreziusType buildPreziusType() {
        final PreziusType preziusType = new PreziusType();
        preziusType.setIdentification(buildIdentificationType());
        return preziusType;
    }

    protected IdentificationType buildIdentificationType() {
        final IdentificationType identificationType = new IdentificationType();
        identificationType.getAnalysis().addAll(buildAnalysisTypeList());
        return identificationType;
    }

    protected List<AnalysisType> buildAnalysisTypeList() {
        final AnalysisType analysisType = new AnalysisType();
        analysisType.setBusinessId(analysisOrder.orderBusinessId());
        analysisType.setClientReference(analysisOrder.clientReference() != null ? analysisOrder.clientReference() : "");
        analysisType.setType(getLocalizedLabel("label.analysis-type." + analysisOrder.analysisType().name()));
        analysisType.setPreciousMetals(analysisOrder.metalsString());
        analysisType.setClient(getBusinessPartnerName(businessPartner));

        analysisType.setAuthorisedMandator(intermediaryBusinessPartner != null ? getBusinessPartnerName(intermediaryBusinessPartner) : "");
        analysisType.setOffice(getLocalizedLabel("control-office." + analysisOrder.office()));
        analysisType.setAnalysisPositions(buildAnalysisPositionsTypeList());

        return List.of(analysisType);
    }

    protected AnalysisPositionsType buildAnalysisPositionsTypeList() {
        final AnalysisPositionsType analysisPositionsType = new AnalysisPositionsType();
        analysisPositionsType.getAnalysisPosition().addAll(analysisOrder.positions().stream().map(position -> {
            final AnalysisPositionType analysisPositionType = new AnalysisPositionType();
            analysisPositionType.setPositionNumber(String.valueOf(position.number()));
            analysisPositionType.setDescription(position.description());
            analysisPositionType.setAnalysisType(getLocalizedLabel("label.analysis-type." + analysisOrder.analysisType().name()));
            analysisPositionType.setPreciousMetals(analysisOrder.metalsString());
            analysisPositionType.setAnalysisOptions(analysisOrder.analysisOption() != null ?
                                                            getLocalizedLabel("label.analysis-option." + analysisOrder.analysisOption().name()) : "-");
            analysisPositionType.setClientReference(analysisOrder.clientReference() != null ? analysisOrder.clientReference() : "");
            analysisPositionType.setAnalysisBililngPos("");
            return analysisPositionType;
        }).toList());

        return analysisPositionsType;
    }

    protected String getLocalizedLabel(final String code) {
        return messageSource.getMessage(code, null, Locale.of(language.toLowerCase()));
    }
}
