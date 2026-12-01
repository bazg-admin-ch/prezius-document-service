package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.Metal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class AnalysisBillingTest {

    AnalysisBillingGenerator billingGenerator = new AnalysisBillingGenerator();

    @ParameterizedTest
    @MethodSource("metalsAndMetalsStringProvider")
    void whenMetalsIsNotEmpty_thenReturnSpaceDelimitedString(List<Metal> metals, String expected) {
        final var billing = billingGenerator.generate(b -> b.metals(metals));
        assertThat(billing.metalsString()).isEqualTo(expected);
    }

    static Stream<Arguments> metalsAndMetalsStringProvider() {
        return Stream.of(
                Arguments.of(List.of(Metal.GOLD), "Au"),
                Arguments.of(List.of(Metal.PLATINUM, Metal.PALLADIUM), "Pt Pd"),
                Arguments.of(List.of(Metal.GOLD, Metal.SILVER, Metal.PLATINUM, Metal.PALLADIUM), "Au Ag Pt Pd"),
                Arguments.of(List.of(), "")
        );
    }
}
