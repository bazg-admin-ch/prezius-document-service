package ch.admin.bazg.prezius.document.domain.valueobject;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class AnalysisOrderTest {
    AnalysisOrderGenerator orderGenerator = new AnalysisOrderGenerator();

    @ParameterizedTest
    @CsvSource(useHeadersInDisplayName = true, value = {
            "AU,    AG,     PT,     PD,     EXPECTED",
            "true,  false,  false,  false,  'Au'",
            "false, false,  true,   true,   'Pt Pd'",
            "true,  true,   true,   true,   'Au Ag Pt Pd'",
            "false, false,  false,  false,  ''"
    })
    void whenMetalsIsNotEmpty_thenReturnSpaceDelimitedString(boolean au, boolean ag, boolean pt, boolean pd, String expected) {
        final var order = orderGenerator.generate(o -> o.au(au).ag(ag).pt(pt).pd(pd));
        assertThat(order.metalsString()).isEqualTo(expected);
    }
}
