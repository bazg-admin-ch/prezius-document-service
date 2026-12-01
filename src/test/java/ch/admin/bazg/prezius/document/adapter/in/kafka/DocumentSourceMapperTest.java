package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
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
@SpringBootTest(classes = {DocumentSourceMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DocumentSourceMapperTest {

    private final DocumentSourceMapper mapperUnderTest;

    @ParameterizedTest
    @MethodSource("knownDocumentSources")
    void givenKnownDocumentSource_whenToValueObject_thenMapByName(final DocumentSource documentSource) {
        final DocumentSource mappedDocumentSource = mapperUnderTest.toValueObject(documentSource.name());

        assertThat(mappedDocumentSource).isEqualTo(documentSource);
    }

    @Test
    void givenNullDocumentSource_whenToValueObject_thenReturnNull() {
        assertThat(mapperUnderTest.toValueObject(null)).isNull();
    }

    @Test
    void givenUnknownDocumentSource_whenToValueObject_thenThrowException() {
        assertThatThrownBy(() -> mapperUnderTest.toValueObject("UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Stream<DocumentSource> knownDocumentSources() {
        return Arrays.stream(DocumentSource.values());
    }
}
