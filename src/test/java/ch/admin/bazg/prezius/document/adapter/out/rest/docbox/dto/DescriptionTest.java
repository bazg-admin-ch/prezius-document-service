package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Description;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Language;
import ch.admin.bazg.prezius.document.generators.dto.DescriptionGenerator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DescriptionTest {

    private Validator validator;

    @BeforeEach
    public void setUp() {
        final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Test
    void whenValidDescription_thenNoValidationError() {
        final Description dto = DescriptionGenerator.generate();

        final Set<ConstraintViolation<Description>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest(name = "invalid description: {1}")
    @MethodSource("invalidDescription")
    void whenInvalidDescription_thenValidationError(final Description description, final String error) {
        final Set<ConstraintViolation<Description>> violations = validator.validate(description);

        assertThat(violations).hasSize(1);
        assertThat(violations).extracting( "message" ).containsOnly(error);
    }

    private static Stream<Arguments> invalidDescription() {
        return Stream.of(
                Arguments.of(Description.builder().lang(null).name("name").abbreviation("Abbreviation").build(), "must not be null"),
                Arguments.of(Description.builder().lang(Language.DE).name("").abbreviation("Abbreviation").build(), "must not be empty"),
                Arguments.of(Description.builder().lang(Language.DE).name(longString()).abbreviation("Abbreviation").build(), "size must be between 0 and 255"),
                Arguments.of(Description.builder().lang(Language.DE).name("name").abbreviation("").build(), "must not be empty"),
                Arguments.of(Description.builder().lang(Language.DE).name("name").abbreviation(longString()).build(), "size must be between 0 and 255")
                        );
    }

    private static String longString() {
        return "x".repeat(256);
    }
}
