package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPosition;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.HallmarkingOrderType;
import ch.admin.bazg.prezius.document.external.docucom.IdentificationType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.List;
import java.util.Locale;

public class PreziusHallmarkingOrderIdentificationDocumentCreationFactory extends AbstractDocumentCreationFactory {

    private final HallmarkingOrder order;
    private final BusinessPartner businessPartner;
    private final BusinessPartner intermediaryBusinessPartner;
    private final PreziusDocumentTypeEnum docTypeId;
    private final String sourceEnvironment;
    private final ResourceBundleMessageSource messageSource;
    private final String language;


    public PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
            final PreziusDocumentTypeEnum docTypeId,
            final HallmarkingOrder order,
            final BusinessPartner businessPartner,
            final BusinessPartner intermediaryBusinessPartner,
            final DocucomSourceEnvironmentEnum sourceEnvironment,
            final String language
                                                                       ) {
        if (!docTypeId.equals(PreziusDocumentTypeEnum.APBGB) && !docTypeId.equals(PreziusDocumentTypeEnum.APBGK)) {
            throw new IllegalArgumentException("DocTypeId must be APBGB or APBGK");
        }
        this.docTypeId = docTypeId;
        this.sourceEnvironment = sourceEnvironment.name();
        this.order = order;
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
        return order.orderBusinessId();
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
        identificationType.getHallmarkingOrder().addAll(buildHallmarkingOrderTypeList());
        return identificationType;
    }

    protected List<HallmarkingOrderType> buildHallmarkingOrderTypeList() {
        return this.order.positions().stream().map(position -> {
            final HallmarkingOrderType hallmarkingOrderType = new HallmarkingOrderType();
            hallmarkingOrderType.setBusinessId(order.orderBusinessId());
            hallmarkingOrderType.setPosition(String.valueOf(position.number()));
            hallmarkingOrderType.setClient(businessPartner != null ? getBusinessPartnerName(businessPartner) : "");
            hallmarkingOrderType.setOffice(getLocalizedLabel("control-office." + order.office().getName()));
            hallmarkingOrderType.setAuthorisedMandator(intermediaryBusinessPartner != null ? getBusinessPartnerName(intermediaryBusinessPartner) : "");
            fillOrderTypeWithPositionData(hallmarkingOrderType, position);
            return hallmarkingOrderType;
        }).toList();
    }

    private String getPreciousMetals(HallmarkingPosition hallmarkingPosition) {
        String preciousMetals = "";
        if (hallmarkingPosition.ag()) {
            preciousMetals += "Ag ";
        }
        if (hallmarkingPosition.au()) {
            preciousMetals += "Au ";
        }
        if (hallmarkingPosition.pd()) {
            preciousMetals += "Pd ";
        }
        if (hallmarkingPosition.pt()) {
            preciousMetals += "Pt ";
        }
        return preciousMetals;
    }

    private void fillOrderTypeWithPositionData(final HallmarkingOrderType hallmarkingOrderType, final HallmarkingPosition position){
        hallmarkingOrderType.setPositionCount(String.valueOf(order.positions().size()));
        hallmarkingOrderType.setBatchCount(String.valueOf(position.batchCount()));
        hallmarkingOrderType.setPieceCount(String.valueOf(position.pieceCount()));
        hallmarkingOrderType.setClientReference(position.clientReference() != null ? position.clientReference() : "");
        hallmarkingOrderType.setCertifiedMaterial(getLocalizedLabel("label.certified-material." + order.certifiedMaterial()));
        hallmarkingOrderType.setHallmarking(getLocalizedLabel("label.hallmarking-location." + order.hallmarkingLocation().name()));
        hallmarkingOrderType.setGoodsType(getLocalizedLabel("label.goods-type." + position.goodsType().name()));
        hallmarkingOrderType.setInternationalPunching((order.swissPunching() ? getLocalizedLabel("label.swiss-punching") : "") +
                                                              (order.internationalPunching() && order.swissPunching() ? " / " : "") +
                                                              (order.internationalPunching() ? getLocalizedLabel("label.international-punching") : ""));
        hallmarkingOrderType.setHallmarkingMethod(getLocalizedLabel("label.hallmarking-method." + order.hallmarkingMethod().name()));
        hallmarkingOrderType.setMetals(getPreciousMetals(position));
        hallmarkingOrderType.setTool(position.tool() != null ? position.tool() : "");
    }

    protected String getLocalizedLabel(final String code) {
        return messageSource.getMessage(code, null, Locale.of(language.toLowerCase()));
    }
}
