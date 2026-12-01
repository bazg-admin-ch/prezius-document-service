package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@SpringBootTest(classes = {DocumentTypeMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DocumentTypeMapperTest {

    private final DocumentTypeMapper mapperUnderTest;

    @ParameterizedTest
    @MethodSource("knownDocumentTypes")
    void toValueObject_whenKnownValue_thenMapByName(final DocumentType documentType) {
        final DocumentType mapped = mapperUnderTest.toValueObject(documentType.name());

        assertThat(mapped).isEqualTo(documentType);
    }

    @Test
    void toValueObject_whenValueNull_thenReturnNull() {
        assertThat(mapperUnderTest.toValueObject(null)).isNull();
    }

    @Test
    void toValueObject_whenValueUnknown_thenThrowException() {
        assertThatThrownBy(() -> mapperUnderTest.toValueObject("UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Stream<DocumentType> knownDocumentTypes() {
        return Arrays.stream(DocumentType.values());
    }
}
