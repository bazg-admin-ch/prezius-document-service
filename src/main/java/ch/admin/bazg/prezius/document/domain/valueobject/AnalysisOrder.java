package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record AnalysisOrder(
        UUID id,
        String orderBusinessId,
        ControlOffice office,
        String businessPartnerId,
        String intermediaryBusinessPartnerId,
        List<AnalysisPosition> positions,
        String clientReference,
        AnalysisType analysisType,
        AnalysisOption analysisOption,
        OrderStatus status,
        boolean ag,
        boolean au,
        boolean pd,
        boolean pt
) {

    public String metalsString() {
        String preciousMetals = "";
        if (au()) {
            preciousMetals += "Au ";
        }
        if (ag()) {
            preciousMetals += "Ag ";
        }
        if (pt()) {
            preciousMetals += "Pt ";
        }
        if (pd()) {
            preciousMetals += "Pd ";
        }
        if (!preciousMetals.isEmpty()) {
            preciousMetals = preciousMetals.substring(0, preciousMetals.length() - 1);
        }
        return preciousMetals;
    }
}
