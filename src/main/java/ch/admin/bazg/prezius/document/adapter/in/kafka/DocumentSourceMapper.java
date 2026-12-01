package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface DocumentSourceMapper {

    DocumentSource toValueObject(final String avroDocumentSource);
}
