package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.ArchiveStrategy;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Description;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.DocTypeRegistrationDto;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Language;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PreziusDocumentTypeDtoFactoryTest {

    private PreziusDocumentTypeDtoFactory factory;

    @BeforeEach
    void setUp() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("lang/messages");
        messageSource.setDefaultEncoding("UTF-8");
        factory = new PreziusDocumentTypeDtoFactory(messageSource);
    }

    @ParameterizedTest
    @EnumSource(PreziusDocumentTypeEnum.class)
    void createDto_forAllDocTypes_containsFourLanguageDescriptions(final PreziusDocumentTypeEnum docType) {
        final DocTypeRegistrationDto dto = factory.createDto(docType);

        assertThat(dto.getDocument().getDescriptions()).hasSize(4);
        assertThat(dto.getDocument().getDescriptions())
                .extracting(Description::getLang)
                .containsExactly(Language.DE, Language.FR, Language.IT, Language.EN);
        assertThat(dto.getDocument().getDescriptions())
                .allSatisfy(desc -> {
                    assertThat(desc.getName()).isNotBlank();
                    assertThat(desc.getAbbreviation()).isNotBlank();
                });
    }

    @ParameterizedTest
    @EnumSource(PreziusDocumentTypeEnum.class)
    void createDto_forAllDocTypes_preservesDocTypeAndConfig(final PreziusDocumentTypeEnum docType) {
        final DocTypeRegistrationDto dto = factory.createDto(docType);

        assertThat(dto.getDocument().getDocType()).isEqualTo(docType.getDocType());
        assertThat(dto.getDocument().getTemplateConfigName()).isEqualTo(docType.getTemplateConfigName());
        assertThat(dto.getArchiveStrategy()).isEqualTo(docType.getArchiveStrategy());
    }

    @Test
    void createDto_forAPKZK_resolvesGermanDescriptionFromProperties() {
        final DocTypeRegistrationDto dto = factory.createDto(PreziusDocumentTypeEnum.APKZK);

        final List<Description> descriptions = dto.getDocument().getDescriptions();
        final Description de = descriptions.stream()
                .filter(d -> d.getLang() == Language.DE)
                .findFirst().orElseThrow();

        assertThat(de.getName()).isEqualTo("EMK - Kostenzusammenstellung Leistungen Kantonalamt NE");
        assertThat(de.getAbbreviation()).isEqualTo("EMK - Kostenzusammenstellung Leistungen Kantonalamt NE");
    }

    @Test
    void createDto_forPLRGK_resolvesDifferentNameAndAbbreviation() {
        final DocTypeRegistrationDto dto = factory.createDto(PreziusDocumentTypeEnum.PLRGK);

        final Description de = dto.getDocument().getDescriptions().stream()
                .filter(d -> d.getLang() == Language.DE)
                .findFirst().orElseThrow();

        assertThat(de.getName()).contains("Rechnung");
        assertThat(de.getAbbreviation()).isEqualTo("Rechnung EMKA NE");
    }

    @Test
    void createDto_forMBBLB_includesArchiveConfig() {
        final DocTypeRegistrationDto dto = factory.createDto(PreziusDocumentTypeEnum.MBBLB);

        assertThat(dto.getArchive()).isNotNull();
        assertThat(dto.getArchive().getDocClass()).isEqualTo("PREZIUS_MBBLB");
    }

    @Test
    void createDto_forAPBGK_hasNoArchive() {
        final DocTypeRegistrationDto dto = factory.createDto(PreziusDocumentTypeEnum.APBGK);

        assertThat(dto.getArchive()).isNull();
    }

    @Test
    void createDto_whenRegistrationDocument_thenUseRegistrationWithoutTemplateOrArchive() {
        final DocTypeRegistrationDto dto = factory.createDto(PreziusDocumentTypeEnum.MBAAB);

        assertThat(dto.getDocument().getDocType()).isEqualTo("registration");
        assertThat(dto.getDocument().getTemplateConfigName()).isEqualTo("-");
        assertThat(dto.getArchiveStrategy()).isEqualTo(ArchiveStrategy.NONE);
        assertThat(dto.getArchive()).isNull();
    }
}
