package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Description;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Document;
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

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentTest {

    private Validator validator;

    @BeforeEach
    public void setUp() {
        final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Test
    void whenDocumentValid_thenNoValidationError() {
        final Document dto = Document.builder()
                                     .docType("document")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build();

        final Set<ConstraintViolation<Document>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest(name = "invalid document: {1}")
    @MethodSource("invalidDocument")
    void whenDocumentInvalid_thenValidationError(final Document document, final List<String> errors) {
        final Set<ConstraintViolation<Document>> violations = validator.validate(document);

        assertThat(violations).extracting("message").containsExactlyInAnyOrderElementsOf(errors);
    }

    private static Stream<Arguments> invalidDocument() {
        return Stream.of(
                Arguments.of(Document.builder()
                                     .docType(null)
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("must not be null")),
                Arguments.of(Document.builder()
                                     .docType("")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("must match \"^[a-z]{4,}$\"")),
                Arguments.of(Document.builder()
                                     .docType("docType")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("must match \"^[a-z]{4,}$\"")),
                Arguments.of(Document.builder()
                                     .docType(longString())
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("size must be between 0 and 255")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName("")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("must not be empty")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName(longString())
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("size must be between 0 and 255")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(List.of(DescriptionGenerator.generate()))
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("size must be between 4 and 4")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(List.of(DescriptionGenerator.generate(), DescriptionGenerator.generate(), DescriptionGenerator.generate(),
                                                           DescriptionGenerator.generate(), DescriptionGenerator.generate()))
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .build(), List.of("size must be between 4 and 4")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .sourceSystem(longString())
                                     .build(), List.of("size must be between 0 and 255")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .displayNameFormat(longString())
                                     .build(), List.of("size must be between 0 and 255")),
                Arguments.of(Document.builder()
                                     .docType("document")
                                     .templateConfigName("PREZIUS_COSTSSUMMARY")
                                     .descriptions(getDescriptionList())
                                     .retentionTimeMeta(PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                                     .fileNameFormat(longString())
                                     .build(), List.of("size must be between 0 and 255"))
                        );
    }

    private static List<Description> getDescriptionList() {
        return List.of(
                DescriptionGenerator.generate(),
                DescriptionGenerator.generate(),
                DescriptionGenerator.generate(),
                DescriptionGenerator.generate()
                      );
    }

    private static String longString() {
        return "x".repeat(256);
    }
}
