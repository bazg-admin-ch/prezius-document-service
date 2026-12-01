package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Archive;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.ArchiveIndexType;
import ch.admin.bazg.prezius.document.generators.dto.ArchiveGenerator;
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

class ArchiveTest {

    private Validator validator;

    @BeforeEach
    public void setUp() {
        final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Test
    void whenValidArchive_thenNoValidationError() {
        final Archive dto = ArchiveGenerator.generate();

        final Set<ConstraintViolation<Archive>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest(name = "invalid Archive: {1}")
    @MethodSource("invalidArchive")
    void whenInvalidArchive_thenValidationError(final Archive archive, final String error) {
        final Set<ConstraintViolation<Archive>> violations = validator.validate(archive);

        assertThat(violations).hasSize(1);
        assertThat(violations).extracting( "message" ).containsOnly(error);
    }

    private static Stream<Arguments> invalidArchive() {
        return Stream.of(
                Arguments.of(Archive.builder().docClass("").indexType(ArchiveIndexType.STANDARD).build(), "must not be empty"),
                Arguments.of(Archive.builder().docClass("PREZIUS_APKZK").indexType(null).build(), "must not be null")
                        );
    }
}
