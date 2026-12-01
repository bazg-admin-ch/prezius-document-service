package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.ArchiveStrategy;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.DocTypeRegistrationDto;
import ch.admin.bazg.prezius.document.generators.dto.ArchiveGenerator;
import ch.admin.bazg.prezius.document.generators.dto.DocumentGenerator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocTypeRegistrationDtoTest {

    private Validator validator;

    @BeforeEach
    public void setUp() {
        final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @ParameterizedTest(name = "valid DocTypeRegistrationDto")
    @MethodSource("validDocTypeRegistrationDto")
    void whenValidDocTypeRegistrationDto_thenNoValidationError(final DocTypeRegistrationDto docTypeRegistrationDto) {
        final Set<ConstraintViolation<DocTypeRegistrationDto>> violations = validator.validate(docTypeRegistrationDto);
        assertTrue(violations.isEmpty());
    }

    private static Stream<Arguments> validDocTypeRegistrationDto() {
        return Stream.of(
                Arguments.of(DocTypeRegistrationDto.builder().document(DocumentGenerator.generate()).archiveStrategy(ArchiveStrategy.NONE).archive(null).build()),
                Arguments.of(DocTypeRegistrationDto.builder().document(DocumentGenerator.generate()).archiveStrategy(ArchiveStrategy.NONE).archive(ArchiveGenerator.generate()).build()),
                Arguments.of(DocTypeRegistrationDto.builder().document(DocumentGenerator.generate()).archiveStrategy(ArchiveStrategy.IMMEDIATELY).archive(ArchiveGenerator.generate()).build())
                        );
    }

    @ParameterizedTest(name = "invalid description: {1}")
    @MethodSource("invalidDocTypeRegistrationDto")
    void whenInvalidDocTypeRegistrationDto_thenValidationError(final DocTypeRegistrationDto docTypeRegistrationDto, final List<String> errors) {
        final Set<ConstraintViolation<DocTypeRegistrationDto>> violations = validator.validate(docTypeRegistrationDto);
        assertThat(violations).extracting("message").containsExactlyInAnyOrderElementsOf(errors);
    }

    private static Stream<Arguments> invalidDocTypeRegistrationDto() {
        return Stream.of(
                Arguments.of(DocTypeRegistrationDto.builder()
                                                   .document(null)
                                                   .archiveStrategy(ArchiveStrategy.IMMEDIATELY)
                                                   .archive(ArchiveGenerator.generate())
                                                   .build(), List.of("must not be null")),
                Arguments.of(DocTypeRegistrationDto.builder()
                                                   .document(DocumentGenerator.generate())
                                                   .archiveStrategy(null)
                                                   .archive(ArchiveGenerator.generate())
                                                   .build(), List.of("must not be null")),
                Arguments.of(DocTypeRegistrationDto.builder()
                                                   .document(DocumentGenerator.generate())
                                                   .archiveStrategy(ArchiveStrategy.IMMEDIATELY)
                                                   .archive(null)
                                                   .build(), List.of("archive must be not null if archive strategy is IMMEDIATELY"))
                        );
    }

}
